package sonas.griever.shopee.core;

import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.sonas.WriteCardTools;
import sonas.griever.soyal.standard.obj.KioskSys;

public class CheckIPConfigService {

    private static CheckIPConfigService instance;

    private CheckThread mCheckThread;

    public static CheckIPConfigService instance() {
        return instance;
    }

    public static synchronized boolean isReady() {
        return instance != null;
    }

    public static synchronized void create() {
        if (instance == null) {
            instance = new CheckIPConfigService();
            instance.start();
        }
    }

    public synchronized static void destroy() {
        if (instance != null) {
            instance.stop();
            instance = null;
        }
    }

    public synchronized static void setStop(boolean c_over) {
        if (instance != null) {
            instance.stop(c_over);
        }
    }

    public synchronized static void checkIsStop() {
        if (instance != null) {
            instance.checkIsOver();
        }
    }

    public synchronized static void setStart() {
        if (instance != null) {
            instance.start();
        }
    }

    public CheckIPConfigService() {

    }

    public void start() {
        if (mCheckThread == null) {
            mCheckThread = new CheckThread();
            mCheckThread.start();
        }

    }

    public void stop() {
        stop(true);
    }

    public boolean checkIsOver() {
        while (!mCheckThread.isOver) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        mCheckThread = null;
        return true;
    }

    public void stop(boolean c_over) {
        if (mCheckThread != null) {
            mCheckThread.setStop();
            if (c_over) {
                checkIsOver();
            }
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

    class CheckThread extends Thread {

        private boolean Stop = false;
        private boolean isOver = false;
        private boolean checkDataNow = false;

        private int Min = -1;
        private final int PRate = 60 * 10;

        public CheckThread() {

        }

        @Override
        public void run() {
            int flag = PRate;
            while (!Stop) {
                try {
                    if (checkDataNow) {
                        checkDataNow = false;
//                        Polling();
                    } else {
                        if (flag >= PRate) {
//                            Polling();
                            flag = 0;
                        } else {
                            flag++;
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

        private void Polling() {
            try {
                String ip = GTools.getIPAddress(true);
                System.out.println("取得IP:" + ip);
                if (GTools.hasStringValue(ip) && GTools.isIPv4Address(ip)) {
                    String ver = SysParam.NOW_APP_VERSION_NAME + "(" + SysParam.NOW_APP_VERSION + ")";
                    boolean need_upload = false;
                    if (ICheckApplication.Param_LastUploadIP == null) {
                        need_upload = true;
                    } else {
                        need_upload = !ip.equals(ICheckApplication.Param_LastUploadIP)
                                || !ver.equals(ICheckApplication.Param_LastUploadVersion);
                    }
                    System.out.println("需上傳IP:" + need_upload);
                    if (need_upload) {
                        WriteCardTools.MsgResult res = MySQL.setKioskIPConfig(ip, ver);
                        if (res != null && res.isSuccess()) {
                            ICheckApplication.Param_LastUploadIP = ip;
                            SysParam obj = new SysParam(KioskSys.SYS_PARAM_LAST_UPLOAD_IP);
                            obj.sValue1 = ip;
                            ICheckApplication.getMainDB().replaceSysParam(obj);

                            ICheckApplication.Param_LastUploadVersion = ver;
                            obj = new SysParam(KioskSys.SYS_PARAM_LAST_UPLOAD_VERSION);
                            obj.sValue1 = ver;
                            ICheckApplication.getMainDB().replaceSysParam(obj);

//                            String t_topic = null;
//                            switch (ICheckApplication.Param_ServerType) {
//                                case KioskSys.SERVER_SPACERENT:
//                                    t_topic = AwsIotMqttService.UpdateSyncDataThread.TOPIC_SPACERENT_HOTEL_STAT_NOTIFY;
//                                    break;
//                                case KioskSys.SERVER_AMAZON:
//                                default:
//                                    t_topic = AwsIotMqttService.UpdateSyncDataThread.TOPIC_HOTEL_STAT_NOTIFY;
//                                    break;
//                            }
//                            JSONObject res_c = new JSONObject();
//                            res_c.put("IP", ip);
//                            res_c.put("Version", ver);
//                            AwsIotMqttService.addPublishLog(MQTTSys.STAT_KIOSK_IP_UPDATE, res_c, t_topic);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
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

    }


}
