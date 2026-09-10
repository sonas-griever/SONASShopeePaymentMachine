package sonas.griever.shopee.core;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.net.NetworkInterface;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import griever.app.tools.GPatch;
import sonas.griever.shopee.listener.MqttOperateListener;
import sonas.griever.shopee.obj.ResPack;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.soyal.tool.ReaderTools;

public class HeartbeatIOTService {

    private static HeartbeatIOTService instance;

    private CheckThread mCheckThread;

    public static HeartbeatIOTService instance() {
        return instance;
    }

    public static synchronized boolean isReady() {
        return instance != null;
    }

    public static synchronized void create() {
        if (instance == null) {
            instance = new HeartbeatIOTService();
            instance.start();
        }
    }

    public synchronized static void destroy() {
        if (instance != null) {
            instance.stop();
            instance = null;
        }
    }

    public HeartbeatIOTService() {

    }

    public void start() {
        if (mCheckThread == null) {
            mCheckThread = new CheckThread();
            mCheckThread.start();
        }
    }

    public void stop() {
        if (mCheckThread != null) {
            mCheckThread.setStop();
            while (!mCheckThread.isOver) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            mCheckThread = null;
        }
    }

    public static synchronized void CheckDataNow() {
        try {
            if (instance != null && instance.mCheckThread != null) {
                instance.mCheckThread.CheckDataNow();
            }
        } catch (Exception e) {
        }
    }

    private static final String[] MAC_PREFER_IFACES = {"eth0", "wlan0"};

    /**
     * 取得設備 MAC 位址（優先 eth0，其次 wlan0，最後取第一個有效網卡）。
     * Android 6.0(API23)+ 對非系統 App 呼叫 NetworkInterface.getHardwareAddress() 會回傳
     * 假值(如 02:00:00:00:00:00)，Android 10(API29)+ 甚至直接回傳 null，
     * 因此加上讀取 /sys/class/net/&lt;iface&gt;/address 的方式作為備援。
     */
    public static String getMacAddress() {
        String mac = getMacAddressByNetworkInterface();
        if (isValidMac(mac)) {
            return mac;
        }
        mac = getMacAddressBySysFile();
        return isValidMac(mac) ? mac : "";
    }

    private static boolean isValidMac(String mac) {
        return mac != null && mac.length() > 0
                && !"00:00:00:00:00:00".equalsIgnoreCase(mac)
                && !"02:00:00:00:00:00".equalsIgnoreCase(mac);
    }

    private static String getMacAddressByNetworkInterface() {
        try {
            List<NetworkInterface> interfaces = Collections
                    .list(NetworkInterface.getNetworkInterfaces());
            String ethMac = null;
            String wlanMac = null;
            String otherMac = null;
            for (NetworkInterface intf : interfaces) {
                if (intf == null || intf.isLoopback()) {
                    continue;
                }
                byte[] mac = intf.getHardwareAddress();
                if (mac == null || mac.length == 0) {
                    continue;
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < mac.length; i++) {
                    sb.append(String.format("%02X%s", mac[i],
                            (i < mac.length - 1) ? ":" : ""));
                }
                String macStr = sb.toString();
                if (!isValidMac(macStr)) {
                    continue;
                }
                String name = intf.getName();
                if (name != null && "eth0".equalsIgnoreCase(name)) {
                    ethMac = macStr;
                } else if (name != null && "wlan0".equalsIgnoreCase(name)) {
                    wlanMac = macStr;
                } else if (otherMac == null) {
                    otherMac = macStr;
                }
            }
            if (ethMac != null) {
                return ethMac;
            }
            if (wlanMac != null) {
                return wlanMac;
            }
            return otherMac != null ? otherMac : "";
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private static String getMacAddressBySysFile() {
        try {
            for (String iface : MAC_PREFER_IFACES) {
                String mac = readMacFromSysFile(iface);
                if (isValidMac(mac)) {
                    return mac;
                }
            }
            File netDir = new File("/sys/class/net/");
            File[] files = netDir.exists() ? netDir.listFiles() : null;
            if (files != null) {
                for (File f : files) {
                    if ("lo".equalsIgnoreCase(f.getName())) {
                        continue;
                    }
                    String mac = readMacFromSysFile(f.getName());
                    if (isValidMac(mac)) {
                        return mac;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private static String readMacFromSysFile(String iface) {
        BufferedReader br = null;
        try {
            File file = new File("/sys/class/net/" + iface + "/address");
            if (!file.exists()) {
                return null;
            }
            br = new BufferedReader(new FileReader(file));
            String line = br.readLine();
            return line == null ? null : line.trim().toUpperCase();
        } catch (Exception e) {
            return null;
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (Exception ignore) {
                }
            }
        }
    }

    class CheckThread extends Thread {

        private boolean Stop = false;
        private boolean isOver = false;
        private boolean checkDataNow = true;

        private int Min = -1;
        private final int PRate = 10;

        public CheckThread() {

        }

        @Override
        public void run() {
            int flag = 10;
            boolean need_push = false;
            while (!Stop) {
                try {
                    if (checkDataNow) {
                        checkDataNow = false;
                        checkDataNow();
                    } else {
                        if (flag >= PRate) {
                            Date date = new Date();
                            MyTime mt = GetIntTime(date);
                            if (Min != mt.Min) {
                                Min = mt.Min;
                                need_push = true;
                                flag = -1;
                            }
                            flag = 0;
                        } else {
                            flag++;
                        }
                        if (need_push) {
                            if (Polling()) {
                                need_push = false;
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                try {
                    sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            isOver = true;
        }

        private boolean Polling() {
            try {
                KioskDeviceStatus o = new KioskDeviceStatus();
                o.ConnectStatus = true;
                o.OtherStatus1 = getMacAddress();
                JSONObject jobj = o.convIOTJSON();
                jobj.put("DeviceName", "繳費機");
                return publishData(AwsIotMqttService.getKioskDeviceStatusTopic(), jobj.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }

        public void checkDataNow() {
            try {

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public MyTime GetIntTime(Date date) {
            SimpleDateFormat h_sdf = new SimpleDateFormat("HH");
            SimpleDateFormat m_sdf = new SimpleDateFormat("mm");
            return new MyTime(Integer.parseInt(h_sdf.format(date)),
                    Integer.parseInt(m_sdf.format(date)));
        }

        public boolean isOver() {
            return isOver;
        }

        public void setStop() {
            Stop = true;
        }

        public void CheckDataNow() {
            checkDataNow = true;
        }

        public boolean publishData(String topic, String content) {
            final ResPack res_o = new ResPack();
            try {
                boolean res = AwsIotMqttService.instance().UDThread.mqttPublish(content, topic, new MqttOperateListener() {
                    @Override
                    public void onResult(String topic, int result, boolean success) {
                        res_o.Result = success;
                        res_o.isFinish = true;
                        System.out.println("mqttPublish publishData onResult " + success);
                    }
                });
                if (res) {
                    long st = System.currentTimeMillis();
                    while (!res_o.isFinish) {
                        ReaderTools.Sleep(10);
                        if (System.currentTimeMillis() - st > 60 * 1000) {
                            break;
                        }
                    }
                }
                System.out.println("mqttPublish publishData finish");
            } catch (Exception e) {
                e.printStackTrace();
            }
            return res_o.Result;
        }
    }

    class MyTime {

        public int Hour;
        public int Min;

        public MyTime() {
        }

        public MyTime(int h, int m) {
            Hour = h;
            Min = m;
        }

        public String toTime() {
            return GPatch.patchZero(Hour, 2) + ":" + GPatch.patchZero(Min, 2);
        }

    }

}
