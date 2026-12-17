package sonas.griever.shopee.core;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.event.ProgressEvent;
import com.amazonaws.event.ProgressListener;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectResult;

import org.json.JSONException;
import org.json.JSONObject;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import javax.xml.parsers.SAXParserFactory;

import griever.app.tools.GFile;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.protocol.SonasProtocol;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.ColorDataHandler;
import sonas.griever.shopee.sys.DrawablePack;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.ProgressObj;
import sonas.griever.shopee.sys.StringDataHandler;
import sonas.griever.shopee.sys.StringPack;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.sonas.WriteCardTools;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.obj.MQTTSys;
import sonas.griever.soyal.standard.obj.SCMParam;
import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.standby.dstv.DSTVFile;
import sonas.griever.xml.core.XMLObject;
import sonas.griever.xml.core.XMLParserHandler;

public class GCMBoxManager {

    private static final int AliveTimeOut = 66 * 1000;
    private static GCMBoxManager instance;

    public static GCMBoxManager instance() {
        return instance;
    }

    public static boolean isReady() {
        return instance != null;
    }

    public static GCMBoxManager create(Context context) {
        if (instance == null) {
            instance = new GCMBoxManager(context);
        }
        return instance;
    }

    public static void destroy() {
        if (instance != null) {
            instance.release();
            instance = null;
        }
    }

    public static synchronized void reStart() {
        if (instance != null) {
            instance.restart();
        }
    }

    private void restart() {
        try {
            if (mSCMThread != null) {
                release();
                init();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Context mContext;
    private SCMThread mSCMThread;

    public GCMBoxManager(Context context) {
        mContext = context;
        init();
    }

    private void init() {
        mSCMThread = new SCMThread();
        mSCMThread.start();
    }

    public void release() {
        try {
            mSCMThread.interrupt();
        } catch (Exception e) {
            e.printStackTrace();
        }
        mSCMThread.setStop();
        mSCMThread = null;
    }

    class SCMThread extends Thread {

        private String Key;
        private Socket mSocket;

        private boolean Stop = false;

        public SCMThread() {
            // MCode = GPref.getPrefString(mContext,
            // R.string.pref_icheck_machine_code, null);
        }

        @Override
        public void run() {
            super.run();
            switch (ICheckApplication.Param_ServerType) {
                case KioskSys.SERVER_AMAZON:// Amazon
                case KioskSys.SERVER_CUSTOM://
                    break;
                case KioskSys.SERVER_SPACERENT://
                default:
                    return;
            }
            System.out.println("SCMThread Box Start");
            while (!Stop) {
                // System.out.println("SCMThread running " + (mSocket == null));
                if (ICheckApplication.Param_GCMServerIP == null) {
                    GTools.Sleep(1000);
                    continue;
                }
                String ip = null;
                try {
                    InetAddress ipaddress = InetAddress.getByName(ICheckApplication.Param_GCMServerIP);
                    ip = ipaddress.getHostAddress();
                    if (ip == null) {
                        new UnknownHostException();
                    }
                    // System.out.println("IP address: " + ip);
                } catch (UnknownHostException e) {
                    System.out.println("Could not find IP address for: "
                            + ICheckApplication.Param_GCMServerIP);
                    GTools.Sleep(1000);
                    continue;
                }

                if (mSocket == null) {
                    if (connectSCM(ip)) {
                        readSCM();
                    }
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            releaseSocket();
            System.out.println("SCMThread Box Stop");
        }

        public void setStop() {
            Stop = true;
            closeSocket();
        }

        public void releaseSocket() {
            closeSocket();
            mSocket = null;
        }

        public void closeSocket() {
            if (mSocket != null) {
                try {
                    mSocket.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }

        private boolean connectSCM(String ip) {
            if (mSocket == null && ICheckApplication.Param_MachineCode != null) {
                mSocket = SonasProtocol.CreateSocket(ip, 4311);
                if (mSocket != null) {
                    String key = "CIOV2GRIEVERSCMS";
                    try {
                        // mSocket.setKeepAlive(true);
                        JSONObject json = new JSONObject();
                        json.put("MCode", ICheckApplication.Param_MachineCode);
                        // json.put("MCode", "00A00A00A01A");
                        String e_json = SCMParam.e_aes(json.toString(), key);
                        System.out.println(e_json);
                        byte[] cmd = SonasProtocol.CreateSonasCmdFormat(
                                SonasProtocol.RegistSCM, e_json.getBytes());
                        byte[] result = SonasProtocol.SendCmd(mSocket, cmd);
                        // if (result != null) {
                        // result = SonasProtocol.ExtractEchoMessage(result);
                        if (result != null) {
                            Key = SCMParam.p_ase(
                                    new String(Arrays.copyOfRange(result, 5,
                                            result.length - 2)), key);
                            cmd = SonasProtocol.CreateSonasCmdFormat(
                                    SonasProtocol.HandShake,
                                    SCMParam.e_aes("HELLO", Key).getBytes());
                            // SonasProtocol.SendCmdOnly(mSocket, cmd);
                            if (SonasProtocol.SendCmdBool(mSocket, cmd)) {
                                System.out.println("Connect BOX SCM OK");
                                return true;
                            }
                            // }
                            System.out.println("connectSCM BOX NO OK");
                        } else {
                            throw new Exception("error");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        releaseSocket();
                    }
                }
            }
            return false;
        }

        private void readSCM() {
            Socket client = mSocket;
            if (client != null) {
                System.out.println("readSCM Start");
                try {
                    client.setSoTimeout(AliveTimeOut);
                } catch (SocketException e) {
                    e.printStackTrace();
                }
                try {
                    InputStream read = client.getInputStream();
                    // read.available();
                    byte[] buffer = new byte[64];
                    while (true) {
                        int len = read.read(buffer);
                        if (len == -1) {
                            break;
                        }
                        byte[] echo = Arrays.copyOfRange(buffer, 0, len);
                        // System.out.println(ReaderTools.ConvHex(echo));
                        switch (echo[4]) {
                            case SonasProtocol.SCMLen:
                                int total_len = ReaderTools.BytesConvInt(echo[5],
                                        echo[6], echo[7], echo[8]);
                                // System.out.println("total_len:" + total_len);
                                SonasProtocol.SendCmdOnly(client,
                                        SonasProtocol.AckOKPackage);
                                echo = readCmd(client, total_len);
                                parseJSON(echo);
                                break;
                            case SonasProtocol.SCMCmd:
                                parseJSON(echo);
                                break;
                        }
                        SonasProtocol.SendCmdOnly(client,
                                SonasProtocol.AckOKPackage);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                releaseSocket();
                System.out.println("readSCM End");
            }
        }

        private void parseJSON(byte[] echo) throws Exception {
            String json = SCMParam.p_ase(
                    new String(Arrays.copyOfRange(echo, 5, echo.length - 2)),
                    Key);
            try {
                System.out.println(json);
                if (json != null) {
                    int size = json.length();
                    int size_of_one = 1000;
                    for (int i = 0; i < size; i += size_of_one) {
                        int end;
                        if (i + size_of_one > size) {
                            end = size;
                        } else {
                            end = i + size_of_one;
                        }
                        System.out.println(json.substring(i, end));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                final JSONObject json_obj = new JSONObject(json);
                new Thread() {
                    public void run() {
                        try {
                            dealJSON(json_obj, mContext);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }.start();
                // System.out.println("Action:"
                // + json_obj.getString("Action"));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private byte[] readCmd(Socket client, int total_len) throws IOException {
            try {
                client.setSoTimeout(15000);
            } catch (Exception e) {
                e.printStackTrace();
            }
            int now_len = 0;
            InputStream read = client.getInputStream();
            byte[] buffer = new byte[64];
            byte[] total_byte = new byte[total_len];

            while (now_len < total_len) {
                int len = read.read(buffer);
                if (len == -1) {
                    throw new IOException();
                }
                for (int i = 0; i < len; i++) {
                    total_byte[now_len + i] = buffer[i];
                }
                now_len += len;
            }

            try {
                client.setSoTimeout(AliveTimeOut);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return total_byte;
        }

    }

    public static synchronized void dealJSON(final JSONObject json_obj, final Context context) {
        try {
            String action = json_obj.getString("Action");
            if (action != null) {
                int cmd = Integer.parseInt(action);
                switch (cmd) {

                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean putExtraInt(JSONObject json_obj, Intent it, String key) throws JSONException {
        if (!json_obj.isNull(key)) {
            it.putExtra(key, json_obj.getInt(key));
            return true;
        }
        return false;
    }

    public static boolean putExtraStr(JSONObject json_obj, Intent it, String key) throws JSONException {
        if (!json_obj.isNull(key)) {
            it.putExtra(key, json_obj.getString(key));
            return true;
        }
        return false;
    }

    private static boolean saveGCMInt(Context context, JSONObject json_obj,
                                      String col, int param_id) {
        return saveGCMInt(context, json_obj, col, param_id, 0);
    }

    private static boolean saveGCMInt(Context context, JSONObject json_obj,
                                      String col, int param_id, int now_v) {
        try {
            if (!json_obj.isNull(col)) {
                int v = parseGCMInt(json_obj.get(col));
                // GPref.putInt(context,
                // ICheckApplication.getPrefTimeName(context, param_id), v);
                SysParam obj = new SysParam(param_id);
                obj.iValue1 = v;
                ICheckApplication.getMainDB().replaceSysParam(obj);
                return v != now_v;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private static int parseGCMInt(Object raw) {
        if (raw instanceof Number) {
            return ((Number) raw).intValue();
        }
        return Integer.parseInt(String.valueOf(raw).trim());
    }

    private static void saveGCMStr(Context context, JSONObject json_obj,
                                   String col, int param_id) {
        try {
            if (!json_obj.isNull(col)) {
                String v = json_obj.getString(col);
                // GPref.putStr(context,
                // ICheckApplication.getPrefTimeName(context, param_id), v);
                SysParam obj = new SysParam(param_id);
                obj.sValue1 = v;
                ICheckApplication.getMainDB().replaceSysParam(obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveSysParam(Context context, JSONObject json_obj) {
        saveGCMInt(context, json_obj, "ID_NUM", SysParam.SYS_PARAM_ID_NUM);
        System.out.println("saveSysParam");

        saveGCMInt(context, json_obj, "BILL_DISPENSE_CST2", SysParam.SYS_PARAM_BILL_DISPENSE_CST2);
        saveGCMInt(context, json_obj, "BILL_DISPENSE_CST1", SysParam.SYS_PARAM_BILL_DISPENSE_CST1);
        saveGCMInt(context, json_obj, "BACK_FIFTY_COIN_NEW_AMOUNT", SysParam.SYS_PARAM_BACK_FIFTY_COIN_NEW_AMOUNT);
        saveGCMInt(context, json_obj, "BACK_TEN_COIN_NEW_AMOUNT", SysParam.SYS_PARAM_BACK_TEN_COIN_NEW_AMOUNT);
        saveGCMInt(context, json_obj, "BACK_FIVE_COIN_NEW_AMOUNT", SysParam.SYS_PARAM_BACK_FIVE_COIN_NEW_AMOUNT);
        saveGCMInt(context, json_obj, "BACK_ONE_COIN_NEW_AMOUNT", SysParam.SYS_PARAM_BACK_ONE_COIN_NEW_AMOUNT);
        saveGCMStr(context, json_obj, "SHOPEE_ACC_APP_KEY", SysParam.SYS_PARAM_SHOPEE_ACC_APP_KEY);
        saveGCMStr(context, json_obj, "SHOPEE_ACC_PRIVATE_SECRET", SysParam.SYS_PARAM_SHOPEE_ACC_PRIVATE_SECRET);
        saveGCMStr(context, json_obj, "SHOPEE_ACC_APP_SECRET", SysParam.SYS_PARAM_SHOPEE_ACC_APP_SECRET);
        saveGCMInt(context, json_obj, "SHOPEE_POINT_ID", SysParam.SYS_PARAM_SHOPEE_POINT_ID);
        savePrefStr(context, json_obj, "pref_edit_password", R.string.pref_edit_password);

//        saveGCMStr(context, json_obj, "TTY_BACK_COIN_HOPPER_4_RS232_NAME", SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_4_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_BACK_COIN_HOPPER_3_RS232_NAME", SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_3_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_BACK_COIN_HOPPER_2_RS232_NAME", SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_2_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_BACK_COIN_HOPPER_1_RS232_NAME", SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_1_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_PRINTER_RS232_NAME", SysParam.SYS_PARAM_TTY_PRINTER_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_QRCODE_RS232_NAME", SysParam.SYS_PARAM_TTY_QRCODE_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_MAIN_BILL_MODULE_RS232_NAME", SysParam.SYS_PARAM_TTY_MAIN_BILL_MODULE_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_COIN_RECEIVE_RS232_NAME", SysParam.SYS_PARAM_TTY_COIN_RECEIVE_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_BILL_DISPENSE_RS232_NAME", SysParam.SYS_PARAM_TTY_BILL_DISPENSE_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_BILL_RECEIVE_RS232_NAME", SysParam.SYS_PARAM_TTY_BILL_RECEIVE_RS232_NAME);
//        saveGCMStr(context, json_obj, "TTY_LOCK_CTRL_RS485_NAME", SysParam.SYS_PARAM_TTY_LOCK_CTRL_RS485_NAME);

        checkMainMenuChange(context);
        ICheckApplication.resetSysParam(context);
    }

    private static boolean savePrefFloat(Context context, JSONObject json_obj,
                                         String col, int pref_key) {
        return savePrefFloat(context, json_obj, col, pref_key, 0);
    }

    private static boolean savePrefFloat(Context context, JSONObject json_obj,
                                         String col, int pref_key, float now_v) {
        try {
            if (!json_obj.isNull(col)) {
                float v = Float.parseFloat(json_obj.getString(col));
                GPref.putFloat(context, pref_key, v);
                return now_v != v;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private static boolean savePrefInt(Context context, JSONObject json_obj,
                                       String col, int pref_key) {
        return savePrefInt(context, json_obj, col, pref_key, 0);
    }

    private static boolean savePrefInt(Context context, JSONObject json_obj,
                                       String col, int pref_key, int now_v) {
        try {
            if (!json_obj.isNull(col)) {
                int v = Integer.parseInt(json_obj.getString(col));
                GPref.putInt(context, pref_key, v);
                return now_v != v;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private static void savePrefStr(Context context, JSONObject json_obj,
                                    String col, int pref_key) {
        try {
            if (!json_obj.isNull(col)) {
                GPref.putStr(context, pref_key, json_obj.getString(col));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 機台文字檔
     */
    private static synchronized void checkStringXML() {
        try {
            String xml = null;
//            MySQL.queryKioskStringData();
            StringPack sp = parseStringXML(xml);
            if (sp != null) {
                boolean save_file = false;
                OutputStreamWriter myOutWriter = null;
                FileOutputStream fOut = null;
                try {
                    File file = new File(MyPath.DrawableDirectory, "string_data.xml");
                    fOut = new FileOutputStream(file);
                    myOutWriter = new OutputStreamWriter(fOut);
                    myOutWriter.write(xml);
                    myOutWriter.close();
                    fOut.flush();
                    save_file = true;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try {
                        if (myOutWriter != null) {
                            myOutWriter.close();
                        }
                    } catch (Exception e) {
                    }
                    try {
                        if (fOut != null) {
                            fOut.close();
                        }
                    } catch (Exception e) {
                    }
                }
//                ICheckLog.insertICheckLog("同步文字檔:" + (save_file ? "成功" : "失敗"),                        ICheckLog.TYPE_NORMAL);
                if (true) {
                    try {
                        MainActivity.instance.mStringPack = sp;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } else {
//                ICheckLog.insertICheckLog("同步文字檔，無法解析文字檔",                        ICheckLog.TYPE_NORMAL);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static StringPack parseStringXML(String xml) {
        try {
            if (xml != null && !xml.isEmpty()) {
                StringDataHandler xmlHandler = new StringDataHandler(null);
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser().getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new StringReader(xml)));
                StringPack pack = xmlHandler.getData();
                if (pack != null && pack.dataHM.size() > 0) {
                    return pack;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 同步機台UI檔
     */
    public static synchronized boolean checkKioskUIXML() {
        boolean save_file = false;
        try {
            String xml = null;
//            MySQL.queryKioskUIData();
            DrawablePack sp = parseUIXML(xml);
            if (sp != null) {
                OutputStreamWriter myOutWriter = null;
                FileOutputStream fOut = null;
                try {
                    File file = new File(MyPath.getDrawable("color_data.xml"));
                    fOut = new FileOutputStream(file);
                    myOutWriter = new OutputStreamWriter(fOut);
                    myOutWriter.write(xml);
                    myOutWriter.close();
                    fOut.flush();
                    save_file = true;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try {
                        if (myOutWriter != null) {
                            myOutWriter.close();
                        }
                    } catch (Exception e) {
                    }
                    try {
                        if (fOut != null) {
                            fOut.close();
                        }
                    } catch (Exception e) {
                    }
                }
//                ICheckLog.insertICheckLog("同步機台UI檔:"                        + (save_file ? "成功" : "失敗"), ICheckLog.TYPE_NORMAL);
                try {
                    WriteCardTools.MsgResult res = null;
//                    MySQL.sendKioskSyncUI(true);
                    String msg = "";
                    if (res != null) {
                        if (res.isSuccess()) {
                            msg += ":成功";
                        } else {
                            msg += ":失敗," + res.Msg;
                        }
                    } else {
                        msg += ":失敗 無回傳";
                    }
//                    ICheckLog.insertICheckLog("回傳 同步機台UI檔完畢" + msg, ICheckLog.TYPE_NORMAL);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return save_file;
            } else {
//                ICheckLog.insertICheckLog("同步機台UI檔，無法解析", ICheckLog.TYPE_NORMAL);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            MainActivity.addPublishDLUIXML(save_file ? 0 : 1, null);
        }
        return false;
    }

    public static DrawablePack parseUIXML(String xml) {
        try {
            if (xml != null && !xml.isEmpty()) {
                ColorDataHandler xmlHandler = new ColorDataHandler(null);
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser()
                        .getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new StringReader(xml)));
                DrawablePack pack = xmlHandler.getData();
                if (pack != null) {
                    return pack;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 上傳機台UI檔
     */
    public static synchronized boolean uploadUIXML() {
        boolean r_ = false;
        try {
            String xml = MainActivity.instance.mDrawablePack.generateDrawablePackXML();
            if (xml != null) {
                WriteCardTools.MsgResult res = null;
//                MySQL.uploadKioskUIXML(xml);
                if (res != null) {
                    System.out.println("uploadKioskUIXML " + res.isSuccess() + " " + res.Msg);
//                    ICheckLog.insertICheckLog("上傳機台UI檔案 " + (res.isSuccess() ? "成功" : "失敗," + res.Msg), ICheckLog.TYPE_ERROR);
                    r_ = res.isSuccess();
                } else {
                    System.out.println("uploadKioskUIXML null");
//                    ICheckLog.insertICheckLog("上傳機台UI檔案 無回應", ICheckLog.TYPE_ERROR);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
//            ICheckLog.insertICheckLog("上傳機台UI檔案例外失敗", ICheckLog.TYPE_ERROR);
        } finally {
            try {
                MainActivity.addPublishUploadUIXML(r_ ? 0 : 1, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * 上傳機台數位看板XML
     */
    public static synchronized boolean uploadDSTVXML() {
        boolean r_ = false;
        try {
//            if (GTools.hasStringValue(ICheckApplication.Param_DSTVContent)) {
//                WriteCardTools.MsgResult res = MySQL.uploadKioskDSTVXML(ICheckApplication.Param_StandByModule,
//                        ICheckApplication.Param_StandbyMode, ICheckApplication.Param_DSTVContent);
//                if (res != null) {
//                    System.out.println("uploadDSTVXML " + res.isSuccess() + " " + res.Msg);
//                    ICheckLog.insertICheckLog("上傳機台數位看板XML " + (res.isSuccess() ? "成功" : "失敗," + res.Msg), ICheckLog.TYPE_ERROR);
//                    r_ = res.isSuccess();
//                } else {
//                    System.out.println("uploadDSTVXML null");
//                    ICheckLog.insertICheckLog("上傳機台數位看板XML 無回應", ICheckLog.TYPE_ERROR);
//                }
//            } else {
//                ICheckLog.insertICheckLog("上傳機台數位看板XML 無資料可上傳", ICheckLog.TYPE_ERROR);
//            }
        } catch (Exception e) {
            e.printStackTrace();
//            ICheckLog.insertICheckLog("上傳機台數位看板XML例外失敗", ICheckLog.TYPE_ERROR);
        } finally {
            try {
                JSONObject jobj = new JSONObject();
                jobj.put(MQTTSys.RES, r_ ? 0 : 1);
                MainActivity.addPublishUploadDSTVXML(MQTTSys.STAT_STEP_UP_DSTV_XML_FINISH, jobj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * 上傳機台Icon圖片
     */
    public static synchronized boolean uploadUIIcon() {
        boolean up = false;
        int total = 0;
        int r_success = 0;
        int r_fail = 0;
        int now_p = 0;
        try {
            File icon_file = null;

            List<String> f_list = new ArrayList<String>();
            f_list.add("main_bg");
            f_list.add("def_hotel_logo");
            f_list.add("welcome_page");
            f_list.add("printer_logo");
            f_list.add("no_smoking_policy");
            f_list.add("co_check_carry_on_baggage");

            total = f_list.size();

            for (int i = 0; i < f_list.size(); i++) {
                String name = f_list.get(i);
                icon_file = getIconFile(name);
                if (icon_file != null && icon_file.exists()) {
                    boolean b = uploadKioskIcon(icon_file, name, 1);
                    if (b) {
                        r_success++;
                    } else {
                        r_fail++;
                    }
                }
                now_p++;
                MainActivity.addPublishUploadUIIconProgress(MQTTSys.STAT_STEP_UP_UI_ICON_PROGRESS, total, r_success, r_fail, now_p, null);
            }

//            icon_file = getIconFile("def_hotel_logo");
//            if (icon_file != null && icon_file.exists()) {
//                uploadKioskIcon(icon_file, "def_hotel_logo", 1);
//            }
//
//            icon_file = getIconFile("welcome_page");
//            if (icon_file != null && icon_file.exists()) {
//                uploadKioskIcon(icon_file, "welcome_page", 1);
//            }
//
//            icon_file = getIconFile("printer_logo");
//            if (icon_file != null && icon_file.exists()) {
//                uploadKioskIcon(icon_file, "printer_logo", 1);
//            }

        } catch (Exception e) {
            e.printStackTrace();
//            ICheckLog.insertICheckLog("上傳機台Icon圖片 例外失敗", ICheckLog.TYPE_ERROR);
        } finally {
            try {
//                JSONObject jobj = new JSONObject();
//                jobj.put(MQTTSys.RES, dl ? 1 : 0);
                MainActivity.addPublishUploadUIIconProgress(MQTTSys.STAT_STEP_UP_UI_ICON_FINISH, total, r_success, r_fail, now_p, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * 上傳機台數位看板檔案
     */
    public static synchronized boolean uploadDSTVIcon() {
        boolean up = false;
        int total = 0;
        int r_success = 0;
        int r_fail = 0;
        int now_p = 0;
        try {
//            if (GTools.hasStringValue(ICheckApplication.Param_DSTVContent)) {
//                XMLObject xml_obj = parseDSTVXML(ICheckApplication.Param_DSTVContent);
//                if (xml_obj != null) {
//                    List<DSTVFile> list = DSTVFile.parseAllDSTVFile(xml_obj);
//                    if (list != null) {
//                        total = list.size();
//                        for (DSTVFile f : list) {
//                            File o_f = f.getFile();
//                            try {
//                                if (o_f.exists()) {
//                                    if (o_f.length() / 1024 / 1024 > 30) { // 大於30MB不上傳
//                                        System.out.println(o_f.getName() + "檔案大於30MB不上傳");
//                                        continue;
//                                    }
//                                    int type = 1;
//                                    if (o_f.getName().toUpperCase().endsWith("MP4")) {
//                                        type = 2;
//                                    }
//                                    boolean b = uploadKioskIcon(o_f, "dstv_display_file", type);
//                                    if (b) {
//                                        r_success++;
//                                    } else {
//                                        r_fail++;
//                                    }
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                            now_p++;
//                            MainActivity.addPublishUploadDSTVProgress(MQTTSys.STAT_STEP_UP_DSTV_FILE_PROGRESS, total, r_success, r_fail, now_p, null);
//                        }
//                    }
//                }
//            }
        } catch (Exception e) {
            e.printStackTrace();
//            ICheckLog.insertICheckLog("上傳機台數位看板檔案 例外失敗", ICheckLog.TYPE_ERROR);
        } finally {
            try {
//                JSONObject jobj = new JSONObject();
//                jobj.put(MQTTSys.RES, dl ? 1 : 0);
                MainActivity.addPublishUploadDSTVProgress(MQTTSys.STAT_STEP_UP_DSTV_FINISH, total, r_success, r_fail, now_p, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public static synchronized boolean uploadKioskIcon(File f, String f_class, int type) {
        try {
            String base64 = SysParam.e64(GFile.readFileBytes(f));
            String f_name = f.getName();
            String f_c = f_class;
            System.out.println("f_name:" + f_name + " f_c:" + f_c + " type:" + type);
            WriteCardTools.MsgResult res = null;
//            MySQL.uploadKioskDSTVFile(f_name, f_c, type, base64);
            if (res != null) {
                System.out.println("uploadKioskIcon " + res.isSuccess() + " " + res.Msg);
//                ICheckLog.insertICheckLog("上傳機台檔案 " + f_name + " " + (res.isSuccess() ? "成功" : "失敗," + res.Msg), ICheckLog.TYPE_ERROR);
            } else {
                System.out.println("uploadKioskIcon null");
//                ICheckLog.insertICheckLog("上傳機台檔案 " + f_name + "無回應", ICheckLog.TYPE_ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
//            ICheckLog.insertICheckLog("上傳機台檔案 " + f.getName() + " 例外失敗", ICheckLog.TYPE_ERROR);
        }
        return false;
    }

    public static File getIconFile(String file_name) {
        File icon_file = null;
        icon_file = new File(MyPath.getDrawable(file_name + ".png"));
        if (icon_file.exists()) {
            return icon_file;
        }
        icon_file = new File(MyPath.getDrawable(file_name + ".jpg"));
        if (icon_file.exists()) {
            return icon_file;
        }
        return null;
    }

    /**
     * 機台ICON檔
     */
    public static synchronized boolean checkKioskIcon() {
        boolean dl = false;
        int total = 0;
        int r_success = 0;
        int r_fail = 0;
        int now_p = 0;
        try {
//            String json = MySQL.queryKioskIconData();
//            KioskIconParamPackage pack = KioskIconParamPackage.parseJSONData(json);
//            if (pack != null && pack.Status == 0) {
//                boolean is_first = true;
//                total = pack.mList.size();
//                for (KioskIconParam obj : pack.mList) {
//                    boolean b = false;
//                    try {
//                        String sub_name = ".png";
//                        switch (obj.Name) {
//                            case "printer_logo":
//                                sub_name = ".jpg";
//                                break;
//                        }
//                        b = MySQL.dlImageFile(obj.PictureUrl, MyPath.getDrawable(obj.Name + sub_name));
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                    try {
//                        if (b) {
//                            String sub_name = ".jpg";
//                            switch (obj.Name) {
//                                case "printer_logo":
//                                    sub_name = ".png";
//                                    break;
//                            }
//                            File f = new File(MyPath.getDrawable(obj.Name + sub_name));
//                            if (f.exists())
//                                f.delete();
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                    if (is_first) {
//                        dl = b;
//                        is_first = false;
//                    } else {
//                        dl &= b;
//                    }
//                    if (b) {
//                        r_success++;
//                    } else {
//                        r_fail++;
//                    }
//                    now_p++;
//                    MainActivity.addPublishDLUIIconProgress(MQTTSys.STAT_STEP_DL_UI_ICON_PROGRESS, total, r_success, r_fail, now_p, null);
//                }
////                ICheckLog.insertICheckLog("同步機台ICON檔:" + (dl ? "成功" : "失敗"), ICheckLog.TYPE_NORMAL);
//                return dl;
//            } else {
////                ICheckLog.insertICheckLog("同步機台ICON檔，無法解析", ICheckLog.TYPE_NORMAL);
//            }
        } catch (Exception e) {
            e.printStackTrace();
//            ICheckLog.insertICheckLog("同步機台ICON檔失敗:" + e.toString(), ICheckLog.TYPE_NORMAL);
        } finally {
            try {
                JSONObject jobj = new JSONObject();
                jobj.put(MQTTSys.RES, dl ? 0 : 1);
                MainActivity.addPublishDLUIIconProgress(MQTTSys.STAT_STEP_DL_UI_ICON_FINISH, total, r_success, r_fail, now_p, jobj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * 廣告撥放 維護畫面
     */
    private static synchronized void checkDSTV() {
        boolean dl = false;
        int total = 0;
        int r_success = 0;
        int r_fail = 0;
        int now_p = 0;
        try {
            boolean is_first = true;
//            XMLObject xml_obj = parseDSTVXML(ICheckApplication.Param_DSTVContent);
//            if (xml_obj != null) {
//                List<DSTVFile> list = DSTVFile.parseAllDSTVFile(xml_obj);
//                List<String> fname_list = new ArrayList<String>();
//                if (list != null) {
//                    total = list.size();
//                    for (DSTVFile f : list) {
//                        boolean b = false;
//                        try {
//                            b = dlDSTVFile(f);
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                        if (f.FileName != null && !fname_list.contains(f.FileName)) {
//                            fname_list.add(f.FileName);
//                        }
//                        if (is_first) {
//                            dl = b;
//                            is_first = false;
//                        } else {
//                            dl &= b;
//                        }
//                        if (b) {
//                            r_success++;
//                        } else {
//                            r_fail++;
//                        }
//                        now_p++;
//                        MainActivity.addPublishDLDSTVProgress(MQTTSys.STAT_STEP_DL_DSTV_PROGRESS, total, r_success, r_fail, now_p, null);
//                    }
//                }
//
//                try {
//                    File df = new File(MyPath.DSTVFileDirectory);
//                    File[] f_list = df.listFiles();
//                    for (File f : f_list) {
//                        String fname = f.getName();
//                        if (!fname_list.contains(fname)) {
//                            boolean r = f.delete();
////                            ICheckLog.insertICheckLog("刪除檔案" + fname + " 結果:"                                    + (r ? "成功" : "失敗"), ICheckLog.TYPE_NORMAL);
//                        }
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                JSONObject jobj = new JSONObject();
                jobj.put(MQTTSys.RES, dl ? 0 : 1);
                MainActivity.addPublishDLDSTVProgress(MQTTSys.STAT_STEP_DL_DSTV_FINISH, total, r_success, r_fail, now_p, jobj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean dlDSTVFile(DSTVFile obj) throws IOException {
        File f = obj.getFile();
        long local_file_size = 0;
        if (f.exists()) {
            local_file_size = f.length();
        }
        System.out.println("local_file_size:" + local_file_size);
        URLConnection urlConnection = null;
        URL url = new URL(obj.UrlPath);
        urlConnection = url.openConnection();
        urlConnection.setConnectTimeout(30000);
        urlConnection.setReadTimeout(30000);
        urlConnection.connect();
        int file_size = urlConnection.getContentLength();
        System.out.println("file_size:" + file_size);
        boolean need_dl = true;
        if (local_file_size != 0) {
            if (local_file_size == file_size) {
                need_dl = false;
            }
        }
        System.out.println("need_dl:" + need_dl);
        if (need_dl) {
            InputStream is = null;
            OutputStream os = null;
            try {
                is = urlConnection.getInputStream();
                os = new FileOutputStream(f.getPath());
                byte[] b = new byte[2048];
                int length;
                System.out.println("dl start:" + f.getPath() + " > " + url.toString());
                while ((length = is.read(b)) != -1) {
                    os.write(b, 0, length);
                }
                System.out.println("dl end");
                // is.close();
                // os.close();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (is != null) {
                    try {
                        is.close();
                    } catch (IOException e) {
                    }
                }
                if (os != null) {
                    try {
                        os.close();
                    } catch (IOException e) {
                    }
                }
            }
        }
        return true;
    }

    public static XMLObject parseDSTVXML(String xml) {
        try {
            if (xml != null && !xml.isEmpty()) {
                XMLParserHandler xmlHandler = new XMLParserHandler();
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser()
                        .getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new StringReader(xml)));
                XMLObject pack = xmlHandler.getData();
                if (pack != null && pack.NodeList != null
                        && pack.NodeList.size() > 0) {
                    return pack;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     *
     */
    public static void saveIOTParam(Context context, JSONObject json_obj) {
        saveSysParam(context, json_obj);
    }

    public static void checkMainMenuChange(Context context) {

    }

    public static Lock iot_lock = new ReentrantLock();
    public static Lock sys_lock = new ReentrantLock();

    public static void startSaveIOTParam(final Context context, String token) {
        new Thread() {
            @Override
            public void run() {
                super.run();
                try {
//                    saveIOTParam(context, token);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();
    }

    public static int getHotelID() {
        int hotel_id = ICheckApplication.Param_HotelID;
        try {
            if (hotel_id <= 0) {
                WriteCardTools.MsgResult mr_obj = MySQL.GetHotelID();
                if (mr_obj.isSuccess()) {
                    hotel_id = (int) mr_obj.ExtraObj;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return hotel_id;
    }

    public static class IOTLock {

        public boolean lock;

        public boolean isLock() {
            return lock;
        }

        public void lock() {
            lock = true;
        }

        public void unlock() {
            lock = false;
        }

    }

    public static AmazonS3Client getAmazonS3Client() {
        String accessKey = ICheckApplication.Param_S3AccessKey;
        String secretKey = ICheckApplication.Param_S3SecretKey;
        BasicAWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
        AmazonS3Client s3Client = new AmazonS3Client(credentials);
        return s3Client;
    }

    public static void dlIOT(String file_name, String dl_path, final S3DLListener lis) {
        Log.e("AmazonS3Client", "AmazonS3Client dlIOT");
        try {
            sys_lock.lock();
            try {
//                String file_name = "version.txt";
                File f = new File(MyPath.getUpdate(file_name));
                final IOTLock lock = new IOTLock();
                lock.lock();
                Log.e("AmazonS3Client", "AmazonS3Client pre dl");

                String key = dl_path + file_name;
                String ConfigTempS3Path = "public/" + key;

                System.out.println("dl:" + ConfigTempS3Path);

                ObjectMetadata res = null;

                final ProgressObj po = new ProgressObj();

                try {
                    AmazonS3Client s3_client = getAmazonS3Client();
                    ObjectMetadata metadata = s3_client.getObjectMetadata(ICheckApplication.Param_S3BucketName, ConfigTempS3Path);
                    final long totalSize = metadata.getContentLength();
                    GetObjectRequest request = new GetObjectRequest(ICheckApplication.Param_S3BucketName, ConfigTempS3Path);
                    request.setGeneralProgressListener(new ProgressListener() {
                        @Override
                        public void progressChanged(ProgressEvent progressEvent) {

                            po.Transferred += progressEvent.getBytesTransferred();
                            long bytesTransferred = po.Transferred;
                            if (totalSize > 0) {
                                int progress = (int) ((bytesTransferred * 100d) / totalSize);
                                double p = (double) (bytesTransferred) / totalSize;
//                                Log.i("AmazonS3Client", "Download progress: " + totalSize
//                                        + ">" + bytesTransferred + ">" + progress + "%");
                                try {
                                    if (lis != null) {
                                        lis.onProgress(p);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    });
                    res = s3_client.getObject(request, f);
                } catch (Exception e) {
                    e.printStackTrace();
                    try {
                        lock.unlock();
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                    lis.onFailure(e);
                    Log.e("AmazonS3Client", "AmazonS3Client Download Failure", e);
                }
                if (res != null) {
                    Log.i("AmazonS3Client", "AmazonS3Client Successfully downloaded: " + f.getName());
                    try {
                        lis.onSuccess(f);
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        try {
                            lock.unlock();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    sys_lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e("MyAmplifyApp", "MyAmplifyApp amplifyTest end");
    }

    public static final String getIOTConfigPath() {
        switch (ICheckApplication.Param_ServerType) {
            case KioskSys.SERVER_AMAZON:
            default:
                if (MySQL.isTest) {
                    return "param_config_test/"; //測試環境連payment
                } else {
                    return "param_config/";
                }
        }
    }

    public static boolean uploadIOTParam(Context ctxt, String token) {
        try {
            int hotel_id = ICheckApplication.Param_HotelID;
            if (hotel_id <= 0) {
                WriteCardTools.MsgResult mr_obj = MySQL.GetHotelID();
                if (mr_obj.isSuccess()) {
                    hotel_id = (int) mr_obj.ExtraObj;
                }
            }
            if (hotel_id > 0) {
                iot_lock.lock();
                try {
                    JSONObject jobj = packIOTParam(ctxt);
                    Log.e("AmazonS3Client", "AmazonS3Client Get Hotel ID:" + hotel_id);
                    final IOTLock lock = new IOTLock();
                    lock.lock();
                    String file_name = "up_cash_config.json";
                    if (GTools.hasStringValue(token)) {
                        file_name = token;
                    }
                    String key = getIOTConfigPath() + hotel_id + "/" + ICheckApplication.Param_MachineCode + "/" + file_name;
                    String ConfigTempS3Path = "public/" + key;
                    String ConfigTempPath = MyPath.getTemp(file_name);

                    Log.e("AmazonS3Client", "AmazonS3Client ConfigTempS3Path:" + ConfigTempS3Path);
                    if (GFile.writeTxtToFile(jobj.toString(), ConfigTempPath)) {
                        File file = new File(ConfigTempPath);
//                        s3Client.setRegion(Region.getRegion(Regions.US_EAST_1));
                        String bucketName = ICheckApplication.Param_S3BucketName;
                        PutObjectResult res = null;
                        try {
                            res = getAmazonS3Client().putObject(bucketName, ConfigTempS3Path, file);
                        } catch (Exception e) {
                            e.printStackTrace();
                            ICheckLog.insertICheckLog("上傳現金模組設定失敗:" + MyPath.e(e), ICheckLog.TYPE_NORMAL);
                        }
//                        ObjectMetadata res = s3Client.getObject(new GetObjectRequest(bucketName, key), file);
                        if (res != null && res.getETag() != null && !res.getETag().isEmpty()) {
                            try {
                                ICheckLog.insertICheckLog("上傳現金模組設定成功", ICheckLog.TYPE_NORMAL);
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                try {
//                                            MainActivity.addPublishUploadConfig(0, token, null);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                try {
//                                            MQTTActionLog.insert(MQTTActionLog.ACTION_UPLOAD_IOT_PARAM, token, 0);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                try {
                                    lock.unlock();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            return true;
                        } else {
                            try {
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                try {
//                                            MainActivity.addPublishUploadConfig(1, token, null);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                try {
//                                            MQTTActionLog.insert(MQTTActionLog.ACTION_UPLOAD_IOT_PARAM, token, 2);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                try {
                                    lock.unlock();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            return false;
                        }
                    } else {
                        Log.e("AmazonS3Client", "AmazonS3Client save fail");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    releaseIOTLock();
                }
            } else {
                try {
//                    MQTTActionLog.insert(MQTTActionLog.ACTION_UPLOAD_IOT_PARAM, token, 1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Log.e("AmazonS3Client", "AmazonS3Client Get Hotel ID Failure");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e("AmazonS3Client", "AmazonS3Client end");
        return false;
    }

    public static void releaseIOTLock() {
        try {
            iot_lock.unlock();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public interface S3DLListener {

        void onSuccess(File dl_file);

        void onFailure(Exception e);

        void onProgress(double p);

    }

    public static JSONObject packIOTParam(Context ctxt) throws JSONException {
        JSONObject c = new JSONObject();
        c.put("ID_NUM", ICheckApplication.Param_IDNum);
        c.put("BILL_DISPENSE_CST1", ICheckApplication.Param_BillDispenseCst1);
        c.put("BILL_DISPENSE_CST2", ICheckApplication.Param_BillDispenseCst2);
        c.put("BACK_FIFTY_COIN_NEW_AMOUNT", ICheckApplication.Param_BackFiftyCoinNewAmount);
        c.put("BACK_TEN_COIN_NEW_AMOUNT", ICheckApplication.Param_BackTenCoinNewAmount);
        c.put("BACK_FIVE_COIN_NEW_AMOUNT", ICheckApplication.Param_BackFiveCoinNewAmount);
        c.put("BACK_ONE_COIN_NEW_AMOUNT", ICheckApplication.Param_BackOneCoinNewAmount);
        GTools.putJSONStr(c, "SHOPEE_ACC_APP_KEY", ICheckApplication.Param_ShopeeAccAppKey);
        GTools.putJSONStr(c, "SHOPEE_ACC_PRIVATE_SECRET", ICheckApplication.Param_ShopeeAccPrivateSecret);
        GTools.putJSONStr(c, "SHOPEE_ACC_APP_SECRET", ICheckApplication.Param_ShopeeAccAppSecret);
        c.put("SHOPEE_POINT_ID", ICheckApplication.Param_ShopeePointID);

        GTools.putJSONStr(c, "pref_edit_password", GPref.getPrefString(ctxt, R.string.pref_edit_password, R.string.pref_default_edit_password));
//        GTools.putJSONStr(c, "pref_cash_info_edit_password", GPref.getPrefString(ctxt, R.string.pref_cash_info_edit_password, R.string.pref_default_edit_password));
        GTools.putJSONStr(c, "pref_printer_door_qrcode", GPref.getPrefString(ctxt, R.string.pref_printer_door_qrcode, ""));
        GTools.putJSONStr(c, "pref_alarm_main_bill_count", GPref.getPrefString(ctxt, R.string.pref_alarm_main_bill_count, String.valueOf(PatchManager.DEFAULT_MAIN_BILL_FULL_COUNT)));
        GTools.putJSONStr(c, "pref_alarm_bill_count", GPref.getPrefString(ctxt, R.string.pref_alarm_bill_count, String.valueOf(PatchManager.DEFAULT_BILL_FULL_COUNT)));
        GTools.putJSONStr(c, "pref_alarm_bill_dispense_cassette_count", GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0"));
        GTools.putJSONStr(c, "pref_alarm_one_coin_count", GPref.getPrefString(ctxt, R.string.pref_alarm_one_coin_count, "0"));
        GTools.putJSONStr(c, "pref_alarm_one_coin_full_notify_count", GPref.getPrefString(ctxt, R.string.pref_alarm_one_coin_full_notify_count, String.valueOf(PatchManager.DEFAULT_ONE_COIN_FULL_NOTIFY)));
        GTools.putJSONStr(c, "pref_one_coin_full_stop_count", GPref.getPrefString(ctxt, R.string.pref_one_coin_full_stop_count, String.valueOf(PatchManager.DEFAULT_ONE_COIN_FULL_STOP)));
        GTools.putJSONStr(c, "pref_alarm_five_coin_count", GPref.getPrefString(ctxt, R.string.pref_alarm_five_coin_count, "0"));
        GTools.putJSONStr(c, "pref_alarm_five_coin_full_notify_count", GPref.getPrefString(ctxt, R.string.pref_alarm_five_coin_full_notify_count, String.valueOf(PatchManager.DEFAULT_FIVE_COIN_FULL_NOTIFY)));
        GTools.putJSONStr(c, "pref_five_coin_full_stop_count", GPref.getPrefString(ctxt, R.string.pref_five_coin_full_stop_count, String.valueOf(PatchManager.DEFAULT_FIVE_COIN_FULL_STOP)));
        GTools.putJSONStr(c, "pref_alarm_ten_coin_count", GPref.getPrefString(ctxt, R.string.pref_alarm_ten_coin_count, "0"));
        GTools.putJSONStr(c, "pref_alarm_ten_coin_full_notify_count", GPref.getPrefString(ctxt, R.string.pref_alarm_ten_coin_full_notify_count, "1100"));
        GTools.putJSONStr(c, "pref_ten_coin_full_stop_count", GPref.getPrefString(ctxt, R.string.pref_ten_coin_full_stop_count, "1400"));
        GTools.putJSONStr(c, "pref_alarm_fifty_coin_count", GPref.getPrefString(ctxt, R.string.pref_alarm_fifty_coin_count, "0"));
        GTools.putJSONStr(c, "pref_alarm_fifty_coin_full_notify_count", GPref.getPrefString(ctxt, R.string.pref_alarm_fifty_coin_full_notify_count, String.valueOf(PatchManager.DEFAULT_FIFTY_COIN_FULL_NOTIFY)));
        GTools.putJSONStr(c, "pref_fifty_coin_full_stop_count", GPref.getPrefString(ctxt, R.string.pref_fifty_coin_full_stop_count, String.valueOf(PatchManager.DEFAULT_FIFTY_COIN_FULL_STOP)));
        GTools.putJSONStr(c, "pref_main_bill_100_count", GPref.getPrefString(ctxt, R.string.pref_main_bill_100_count, "0"));
        GTools.putJSONStr(c, "pref_main_bill_500_count", GPref.getPrefString(ctxt, R.string.pref_main_bill_500_count, "0"));
        GTools.putJSONStr(c, "pref_main_bill_1000_count", GPref.getPrefString(ctxt, R.string.pref_main_bill_1000_count, "0"));
        GTools.putJSONStr(c, "pref_bill_100_count", GPref.getPrefString(ctxt, R.string.pref_bill_100_count, "0"));
        GTools.putJSONStr(c, "pref_bill_500_count", GPref.getPrefString(ctxt, R.string.pref_bill_500_count, "0"));
        GTools.putJSONStr(c, "pref_bill_1000_count", GPref.getPrefString(ctxt, R.string.pref_bill_1000_count, "0"));
        GTools.putJSONStr(c, "pref_one_coin_count", GPref.getPrefString(ctxt, R.string.pref_one_coin_count, "0"));
        GTools.putJSONStr(c, "pref_five_coin_count", GPref.getPrefString(ctxt, R.string.pref_five_coin_count, "0"));
        GTools.putJSONStr(c, "pref_ten_coin_count", GPref.getPrefString(ctxt, R.string.pref_ten_coin_count, "0"));
        GTools.putJSONStr(c, "pref_fifty_coin_count", GPref.getPrefString(ctxt, R.string.pref_fifty_coin_count, "0"));
        GTools.putJSONStr(c, "pref_bill_dispense_cassette_1_count", GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_1_count, "0"));
        GTools.putJSONStr(c, "pref_bill_dispense_cassette_2_count", GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_2_count, "0"));
        GTools.putJSONStr(c, "pref_main_bill_dispense_cassette_1_count", GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_1_count, "0"));
        GTools.putJSONStr(c, "pref_main_bill_dispense_cassette_2_count", GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_2_count, "0"));
        GTools.putJSONStr(c, "pref_main_bill_dispense_cassette_3_count", GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_3_count, "0"));
        GTools.putJSONStr(c, "pref_main_bill_dispense_cassette_4_count", GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_4_count, "0"));


//        GTools.putJSONStr(c, "TTY_BACK_COIN_HOPPER_4_RS232_NAME", ICheckApplication.Param_ttyBackCoinHopper4RS232Name);
//        GTools.putJSONStr(c, "TTY_BACK_COIN_HOPPER_3_RS232_NAME", ICheckApplication.Param_ttyBackCoinHopper3RS232Name);
//        GTools.putJSONStr(c, "TTY_BACK_COIN_HOPPER_2_RS232_NAME", ICheckApplication.Param_ttyBackCoinHopper2RS232Name);
//        GTools.putJSONStr(c, "TTY_BACK_COIN_HOPPER_1_RS232_NAME", ICheckApplication.Param_ttyBackCoinHopper1RS232Name);
//        GTools.putJSONStr(c, "TTY_PRINTER_RS232_NAME", ICheckApplication.Param_ttyPrinterRS232Name);
//        GTools.putJSONStr(c, "TTY_QRCODE_RS232_NAME", ICheckApplication.Param_ttyQRCodeRS232Name);
//        GTools.putJSONStr(c, "TTY_MAIN_BILL_MODULE_RS232_NAME", ICheckApplication.Param_ttyMainBillModuleRS232Name);
//        GTools.putJSONStr(c, "TTY_COIN_RECEIVE_RS232_NAME", ICheckApplication.Param_ttyCoinReceiveRS232Name);
//        GTools.putJSONStr(c, "TTY_BILL_DISPENSE_RS232_NAME", ICheckApplication.Param_ttyBillDispenseRS232Name);
//        GTools.putJSONStr(c, "TTY_BILL_RECEIVE_RS232_NAME", ICheckApplication.Param_ttyBillReceiveRS232Name);
//        GTools.putJSONStr(c, "TTY_LOCK_CTRL_RS485_NAME", ICheckApplication.Param_ttyLockCtrlRS485Name);
        System.out.println("saveSysParam");
        return c;
    }

}
