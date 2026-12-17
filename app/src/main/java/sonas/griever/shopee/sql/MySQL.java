package sonas.griever.shopee.sql;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.tsccm.ThreadSafeClientConnManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.util.ArrayList;
import java.util.HashMap;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import griever.app.tools.GTools;
import sonas.griever.ac.obj.ACShowList;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.sql.MainDB.ColName;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.sonas.WriteCardTools.MsgResult;
import sonas.griever.sonas.obj.pms.PMSTransactionLog;
import sonas.griever.soyal.standard.obj.KioskSys;

public class MySQL {

    // public static final String GCM_SERVER = "210.61.8.175";
    // public static final String GCM_SERVER = "192.168.1.88";
    // public static final boolean isTestFunc = true;

    public static final boolean is21Pad = false;

    public static final boolean isTest = true;
    public static final boolean isTestFinish = false;
    private static final boolean isDebug = true; /**/
    public static final boolean isTestCash = false;
    public static final boolean isLongTimeOut = true;

    static {
    }

    public static final int UIMode = KioskSys.KIOSK_UI_MODE_DEF;//

    private static final Integer CONNECT_TIMEOUT = isLongTimeOut ? 2 * 60 * 1000 : 30 * 1000;
    private static final Integer SO_TIMEOUT = isLongTimeOut ? 60 * 1000 : 30 * 1000;

    public static String getGCMIP() {
        switch (ICheckApplication.Param_ServerType) {
            case KioskSys.SERVER_CUSTOM:// Custom
            case KioskSys.SERVER_SPACERENT://
                return ICheckApplication.Param_CustomServerIP;
            default:
                // return "210.61.8.175";//
                return "18.141.125.83";//
        }
    }

    public static int getGCMPort() {
        switch (ICheckApplication.Param_ServerType) {
            case KioskSys.SERVER_AMAZON:// Amazon
            case KioskSys.SERVER_SPACERENT:// Amazon
                return isTest ? 2809 : 2709;
            case KioskSys.SERVER_CUSTOM:// Custom
                return isTest ? 2809 : 2709;
            default:
                return 2209;//
        }
    }

    public static String getOfficialIP() throws Exception {
        return "ihotelhub.sonas.systems/sks_spacerent";
    }

    public static String getTestIP() throws Exception {
        return "ihotelhub.sonas.systems/sks_spacerent";
    }

    public static String getMiddleWareAddress() throws Exception {
        if (ICheckApplication.Param_GCMServerIP == null)
            throw new Exception("GCMServerIP NULL");
        return "http://" + ICheckApplication.Param_GCMServerIP + ":8090";
    }

    public static String getiCheckAddress() throws Exception {
        String pre = ICheckApplication.Param_EnableHttps ? "https" : "http";
        if (isTest)
            return pre + "://" + getTestIP() + "/icheck_kiosk";
        else
            return pre + "://" + getOfficialIP() + "/icheck_kiosk";
    }


    public static String getMachineCode() {
        return ICheckApplication.Param_MachineCode;
    }

    private static String sendHttp(HttpPost httppost) {
        return sendHttp(httppost, false);
    }

    private static String sendHttp(HttpPost httppost, boolean save_Log) {
        return sendHttp(httppost, SO_TIMEOUT, CONNECT_TIMEOUT, save_Log);
    }

    private static String sendHttp(HttpPost httppost, int conn_to, int so_to, boolean save_Log) {
        HttpClient httpclient = null;
        try {
            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null, null);

            SSLSocketFactory sf = new SSLSocketFactoryEx(trustStore);
            sf.setHostnameVerifier(SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);

            /** DNS處理 */

            /**-------- 原方式 ---------*/
            HttpParams params = new BasicHttpParams();
            HttpProtocolParams.setVersion(params, HttpVersion.HTTP_1_1);
            HttpProtocolParams.setContentCharset(params, HTTP.UTF_8);
            SchemeRegistry registry = new SchemeRegistry();
            registry.register(new Scheme("http", PlainSocketFactory.getSocketFactory(), 80));
            registry.register(new Scheme("https", sf, 443));
            ClientConnectionManager ccm = new ThreadSafeClientConnManager(params, registry);

            httpclient = new DefaultHttpClient(ccm, params);
//            httpclient = HttpClientBuilder.create().build();
            httpclient.getParams().setParameter(HttpConnectionParams.SO_TIMEOUT, so_to);
            httpclient.getParams().setParameter(HttpConnectionParams.CONNECTION_TIMEOUT, conn_to);

            /**-------- 準備開始 ---------*/
            if (save_Log) {
                try {
                    String send_value = EntityUtils.toString(httppost.getEntity());
                    DefFragment.insertPMSTransactionLog("SendUrl:"
                                    + httppost.getURI().toString() + "\n" + send_value,
                            PMSTransactionLog.TYPE_SEND);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            System.out.println("prepare connect " + httppost.getURI().toString());

            HttpResponse response = httpclient.execute(httppost);
            if (isDebug)
                System.out.println(httppost.getURI().toString()
                        + " > sendHttp:"
                        + response.getStatusLine().getStatusCode());
            // if (response.getStatusLine().getStatusCode() == 200) {
            HttpEntity entity = response.getEntity();
            InputStream is = entity.getContent();
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    is, "UTF-8"), 8);
            StringBuilder sb = new StringBuilder();
            String line = null;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            is.close();
            String result = sb.toString();
            if (save_Log) {
                try {
                    DefFragment.insertPMSTransactionLog("ReceiveUrl:"
                                    + httppost.getURI().toString() + "\n" + result,
                            PMSTransactionLog.TYPE_RECEIVE);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            // System.out.println(result);
            return result;
            // }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (save_Log) {
                    DefFragment.insertPMSTransactionLog("ReceiveUrl:"
                                    + httppost.getURI().toString() + "\n" + MyPath.e(e),
                            PMSTransactionLog.TYPE_RECEIVE);
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        } finally {
            if (httpclient != null) {
                try {
                    httpclient.getConnectionManager().shutdown();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }

    public static String getJSONString(JSONObject json_obj, String col, boolean decrypt) throws Exception {
        if (json_obj.isNull(col)) {
            return null;
        }
        if (decrypt)
            return SysParam.p_ase_itw(json_obj.getString(col));
        else
            return json_obj.getString(col);
    }

    public static String getJSONStringEx(JSONObject json_obj, String col, boolean decrypt) throws Exception {
        if (json_obj.isNull(col)) {
            return null;
        }
        String data = json_obj.getString(col);
        if (!data.isEmpty() && decrypt)
            return SysParam.p_ase_itw(data);
        else
            return data;
    }

    public static String getJSONStringEx2(JSONObject json_obj, String col, boolean decrypt, String... exv) throws Exception {
        if (json_obj.isNull(col)) {
            return null;
        }
        String data = json_obj.getString(col);
        if (!data.isEmpty() && decrypt) {
            for (String ev : exv) {
                if (data.equals(ev)) {
                    return data;
                }
            }
            return SysParam.p_ase_itw(data);
        } else
            return data;
    }

    public static int getJSONInt(JSONObject json_obj, String col, boolean decrypt) throws Exception {
        return getJSONInt(json_obj, col, decrypt, 0);
    }

    public static int getJSONInt(JSONObject json_obj, String col, boolean decrypt, int def) throws Exception {
        if (json_obj.isNull(col)) {
            return def;
        }
        if (decrypt)
            return Integer.parseInt(SysParam.p_ase_itw(json_obj.getString(col)));
        else
            return json_obj.getInt(col);
    }

    public static class SSLSocketFactoryEx extends SSLSocketFactory {

        SSLContext sslContext = SSLContext.getInstance("TLS");

        public SSLSocketFactoryEx(KeyStore truststore)
                throws NoSuchAlgorithmException, KeyManagementException,
                KeyStoreException, UnrecoverableKeyException {
            super(truststore);

            TrustManager tm = new X509TrustManager() {

                @Override
                public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                    return null;
                }

                @Override
                public void checkClientTrusted(
                        java.security.cert.X509Certificate[] chain,
                        String authType)
                        throws java.security.cert.CertificateException {
                }

                @Override
                public void checkServerTrusted(
                        java.security.cert.X509Certificate[] chain,
                        String authType)
                        throws java.security.cert.CertificateException {
                }
            };

            sslContext.init(null, new TrustManager[]{tm}, null);
        }

        @Override
        public Socket createSocket(Socket socket, String host, int port,
                                   boolean autoClose) throws IOException, UnknownHostException {
            return sslContext.getSocketFactory().createSocket(socket, host,
                    port, autoClose);
        }

        @Override
        public Socket createSocket() throws IOException {
            return sslContext.getSocketFactory().createSocket();
        }
    }

    /**
     * SysParam
     */
    public static HashMap<Integer, SysParam> JSONConvSysParam(String data) {
        if (data == null) {
            return null;
        }
        HashMap<Integer, SysParam> list = new HashMap<Integer, SysParam>();
        try {
            JSONArray jArray = new JSONArray(data);
            for (int i = 0; i < jArray.length(); i++) {
                try {
                    JSONObject json_data = jArray.getJSONObject(i);
                    SysParam obj = JSONConvSysParam(json_data);
                    if (obj != null) {
                        list.put(obj.ID, obj);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    continue;
                }
            }
            return list;
        } catch (JSONException e1) {
            e1.printStackTrace();
            return null;
        }
    }

    private static SysParam JSONConvSysParam(JSONObject json_data) {
        try {
            SysParam obj = new SysParam();
            obj.ID = json_data.getInt(ColName.XAO_ID);
            obj.iValue1 = json_data.getInt(ColName.XAO_iValue1);
            obj.sValue1 = json_data.getString(ColName.XAO_sValue1);
            return obj;
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static ACShowList JSONConvACShowList(JSONObject c)
            throws JSONException {
        ACShowList obj = new ACShowList();
        obj.ID = c.getInt(ACDB.ColName.XSB_ID);
        obj.ACGroupParamID = c.getInt(ACDB.ColName.XSB_ACGroupParamID);
        obj.Name = c.getString(ACDB.ColName.XSB_Name);
        obj.Type = c.getInt(ACDB.ColName.XSB_Type);
        obj.Sec = c.getInt(ACDB.ColName.XSB_Sec);
        obj.FileName = c.getString(ACDB.ColName.XSB_FileName);
        obj.Priority = c.getInt(ACDB.ColName.XSB_Priority);
        obj.CreateDT = c.getString(ACDB.ColName.XSB_CreateDT);
        obj.LastEditDT = c.getString(ACDB.ColName.XSB_LastEditDT);
        obj.isDelete = c.getInt(ACDB.ColName.XSB_IsDelete) == 1;
        obj.FileSize = c.getLong("file_size");
        return obj;
    }

    public static boolean dlImageFile(String image_url, String savePath)
            throws Exception {
        URL url;
        InputStream is = null;
        OutputStream os = null;
        try {
            url = new URL(image_url);
            URLConnection con = url.openConnection();
            con.setConnectTimeout(30000);
            con.setReadTimeout(30000);
            // is = url.openStream();
            is = con.getInputStream();
            os = new FileOutputStream(savePath);

            byte[] b = new byte[2048];
            int length;
            while ((length = is.read(b)) != -1) {
                os.write(b, 0, length);
            }
            // is.close();
            // os.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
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

    /* App Version */
    public static int getAPPVersion() throws Exception {
        try {
            HttpPost httppost = new HttpPost(getiCheckAddress()
                    + "/getClassicHVersion");
            // HttpPost httppost = new HttpPost(
            // "http://192.168.1.119/itwbooking/sync/getACShowVer");
            ArrayList<NameValuePair> postValues = new ArrayList<NameValuePair>();
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            String res = sendHttp(httppost, false);
            // System.out.println(res);
            if (res != null) {
                JSONObject json_obj = new JSONObject(res);
                int version = json_obj.getInt("ICS02");
                return version;
            }
            // return parseDTCount(res, false);
            return -1;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception();
        }
    }

    /* 匯入卡片 */
    public static MsgResult parseMsgResult(String response) throws JSONException {
        return parseMsgResult(response, false);
    }

    public static MsgResult parseMsgResult(JSONObject jobj, boolean parse_exdata) throws JSONException {
        MsgResult mr = new MsgResult();
        mr.TempJSONObj = jobj;
        mr.Status = jobj.getInt("status");
        if (!jobj.isNull("msg")) {
            mr.Msg = jobj.getString("msg");
        }
        if (parse_exdata) {
            if (mr.Status == 0) {
                mr.ExtraData = jobj.getString("data");
            }
        }
        return mr;
    }

    public static MsgResult parseMsgResult(String response, boolean parse_exdata) throws JSONException {
        JSONObject jobj = new JSONObject(response);
        return parseMsgResult(jobj, parse_exdata);
    }

    /**
     * 送出並解析為MsgResult
     */
    private static MsgResult sendHttpMsgResult(HttpPost httppost) throws JSONException {
        String res = sendHttp(httppost, 30 * 1000, 60 * 1000, true);
        if (isDebug)
            if (res != null) {
                int size = res.length();
                int size_of_one = 1000;
                for (int i = 0; i < size; i += size_of_one) {
                    int end;
                    if (i + size_of_one > size) {
                        end = size;
                    } else {
                        end = i + size_of_one;
                    }
                    System.out.println(res.substring(i, end));
                }
            }
        if (res != null) {
            JSONObject jobj = new JSONObject(res);
            MsgResult mr = new MsgResult();
            mr.Status = jobj.getInt("status");
            if (!jobj.isNull("msg")) {
                mr.Msg = jobj.getString("msg");
            }
            return mr;
        }
        return null;
    }

    /* 查詢顯示資料 */
    public static void dumpRes(String res) {
        if (res != null) {
            int size = res.length();
            int size_of_one = 1000;
            for (int i = 0; i < size; i += size_of_one) {
                int end;
                if (i + size_of_one > size) {
                    end = size;
                } else {
                    end = i + size_of_one;
                }
                System.out.println(res.substring(i, end));
            }
        }
    }
    /**
     * 取得HotelID
     */
    public static MsgResult GetHotelID() {
        try {
            String url = getiCheckAddress() + "/get_kiosk_hotel_data";
            System.out.println(url + " '" + getMachineCode() + "'");
            HttpPost httppost = new HttpPost(url);
            ArrayList<NameValuePair> postValues = new ArrayList<NameValuePair>();
            postValues.add(new BasicNameValuePair("icheck_kiosk_code", KioskSys
                    .e_aes_itw(getMachineCode())));
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            String res = sendHttp(httppost);
            if (isDebug)
                dumpRes(url + "\n" + res);
            if (res != null) {
                JSONObject res_jobj = new JSONObject(res);
                MsgResult mr = MsgResult.parseJSONObj(res_jobj);
                if (mr.Status == 0) {
                    mr.ExtraObj = res_jobj.getJSONObject("data").getInt("hotel_id");
                }
                return mr;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 取得雲端盒資料
     */
    public static MsgResult getBoxIPConfig() {
        try {
            String url = getiCheckAddress() + "/get_kiosk_box_ipconfig";
            HttpPost httppost = new HttpPost(url);
            ArrayList<NameValuePair> postValues = new ArrayList<NameValuePair>();
            postValues.add(new BasicNameValuePair("icheck_kiosk_code", KioskSys
                    .e_aes_itw(getMachineCode())));
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            String res = sendHttp(httppost);
            if (isDebug)
                dumpRes(url + "\n" + res);
            if (res != null) {
                JSONObject res_jobj = new JSONObject(res);
                MsgResult mr = MsgResult.parseJSONObj(res_jobj);
                if (mr.Status == 0) {
                    JSONObject data_jobj = res_jobj.getJSONObject("data");
                    mr.ExtraParam1 = GTools.parseJSONStr(data_jobj, "ip_addr");
                    mr.ExtraParam2 = GTools.parseJSONStr(data_jobj, "icheck_box_code");
                }
                return mr;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 取得雲端盒資料
     */
    public static MsgResult setKioskIPConfig(String ip, String ver) {
        try {
            String url = getiCheckAddress() + "/set_kiosk_ipconfig";
            HttpPost httppost = new HttpPost(url);
            ArrayList<NameValuePair> postValues = new ArrayList<NameValuePair>();
            postValues.add(new BasicNameValuePair("icheck_kiosk_code", KioskSys
                    .e_aes_itw(getMachineCode())));
            postValues.add(new BasicNameValuePair("now_ip_addr", SysParam.e_aes_itw(ip)));
            postValues.add(new BasicNameValuePair("software_version", SysParam.e_aes_itw(ver)));
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            String res = sendHttp(httppost);
            if (isDebug)
                dumpRes(url + "\n" + res);
            if (res != null) {
                return parseMsgResult(res);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    public static boolean dlFile(String save_path, String url_path) throws IOException {
        File f = new File(save_path);
        long local_file_size = 0;
        if (f.exists()) {
            local_file_size = f.length();
        }
        System.out.println("local_file_size:" + local_file_size);
        URLConnection urlConnection = null;
        URL url = new URL(url_path);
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
                System.out.println("dl start:" + f.getPath() + " > "
                        + url.toString());
                while ((length = is.read(b)) != -1) {
                    os.write(b, 0, length);
                }
                System.out.println("dl end");
                // is.close();
                // os.close();
            } catch (Exception e) {
                e.printStackTrace();
                return false;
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

    public static String test(String u) throws Exception {
        try {
            String url = u;
            HttpPost httppost = new HttpPost(url);
            ArrayList<NameValuePair> postValues = new ArrayList<NameValuePair>();
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            postValues.add(new BasicNameValuePair("icheck_kiosk_code", KioskSys
                    .e_aes_itw(getMachineCode())));
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            String response = sendHttp(httppost, CONNECT_TIMEOUT, 30 * 1000,
                    true);
            if (response != null) {
                return response;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception();
        }
        return null;
    }

    public static String parseTest() throws Exception {
        try {
            String url = "http://192.168.2.38:81/parseTest";
            HttpPost httppost = new HttpPost(url);
            ArrayList<NameValuePair> postValues = new ArrayList<NameValuePair>();
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            postValues.add(new BasicNameValuePair("icheck_kiosk_code", KioskSys
                    .e_aes_itw(getMachineCode())));
            httppost.setEntity(new UrlEncodedFormEntity(postValues, HTTP.UTF_8));
            String response = sendHttp(httppost, CONNECT_TIMEOUT, 60 * 1000,
                    true);
            if (response != null) {
                System.out.println(response);
                JSONObject json_obj = new JSONObject(response);
                return json_obj.getString("receipt_file");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception();
        }
        return null;
    }
}
