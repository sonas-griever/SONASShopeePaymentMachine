package sonas.griever.other.tools;


import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.tsccm.ThreadSafeClientConnManager;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import griever.app.tools.GTools;
import sonas.griever.listener.TransActionListener;
import sonas.griever.onetscb.OneTSCB.SSLSocketFactoryEx;

public class ShopeeTools {

    public static boolean isDebug = true;

    public static final String CONTENT_TYPE_X_WWW_FORM = "application/x-www-form-urlencoded";
    public static final String CONTENT_TYPE_JSON = "application/json";

    private static final int CONNECT_TIMEOUT = 10000;
    private static final int SO_TIMEOUT = 60 * 1000;

    private static TransActionListener mTransActionListener = null;

    public static void setTransActionListener(TransActionListener lis) {
        mTransActionListener = lis;
    }

    public static void main(String[] args) throws Exception {
        String url = "https://openapi.uat.spx.tw";
        // String appKey = "uat-vendor-app";
        // String appSecret = "ede4d572e6c795a8bbedb5ad0278b18f";
        // String privateSecret = "07e6761dd9bdfad53e5574de168b3f94";
        String appKey = "uat-vendor-2510888888880";
        String appSecret = "51886b03496a04389f730d7d3ad2b2bb";
        String privateSecret = "b8ad07d2040442f82e6e69d7797dccff";
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhcHBfa2V5IjoidWF0LXZlbmRvci0yNTEwODg4ODg4ODgwIiwiZXhwIjoxNzYwNDk5MTk1fQ.8DsZgAM5wWUrEM73MbrwQxr_jXBbvRIx_F89UnjbBSQ";
        String refresh_token = "56555a51-322c-48fe-9b36-9244f6354c0d";
        int point_id = 3255;

        ShopeeHeader header_o = new ShopeeHeader();
        header_o.appKey = appKey;
        header_o.privateSecret = privateSecret;
        header_o.accessToken = token;
        header_o.timestamp = System.currentTimeMillis();
        header_o.randomNum = 1;
        header_o.apiVersion = "v1";
        //
        // initMachine(url, header_o, "00A00A00A00A","uat-vendor",point_id);
        queryBooking(url, header_o, "0936101664", point_id);

        // if (!GTools.hasStringValue(token)
        // || !GTools.hasStringValue(refresh_token)) {
        // ShopeeToken token_obj = getToken(url, appKey, appSecret);
        // if (token_obj != null && token_obj.isSuccess()) {
        // token = token_obj.access_token;
        // refresh_token = token_obj.refresh_token;
        // }
        // }

        // ShopeeToken token_obj = refreshToken(url, appKey, refresh_token);
        // if (token_obj != null && token_obj.isSuccess()) {
        // System.out.println(token_obj.access_token);
        // System.out.println(token_obj.refresh_token);
        // }

    }

    // 取得Token
    public static ShopeeToken getToken(String url, String app_key, String app_secret) throws Exception {
        try {
            url = url + "/openservice/auth/token/get";
            HttpGet httpget = new HttpGet(url);
            httpget.addHeader("app-key", app_key);
            httpget.addHeader("app-secret", app_secret);
            ShopeeRes res = sendHttpJSON(httpget);
            if (res != null && res.isHttpSuccess()) {
                JSONObject res_jobj = new JSONObject(res.Result);
                res.parse(res_jobj);
                ShopeeToken o = new ShopeeToken();
                res.copyTo(o);
                o.parse(res_jobj);
                return o;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception();
        }
        return null;
    }

    // 更新Token
    public static ShopeeToken refreshToken(String url, String app_key, String refresh_token) throws Exception {
        try {
            url = url + "/openservice/auth/token/refresh";
            HttpPost httppost = new HttpPost(url);
            JSONObject json_obj = new JSONObject();
            json_obj.put("app_key", app_key);
            json_obj.put("refresh_token", refresh_token);
            httppost.setEntity(new StringEntity(json_obj.toString()));
            ShopeeRes res = sendHttpJSON(httppost);
            if (res != null && res.isHttpSuccess()) {
                JSONObject res_jobj = new JSONObject(res.Result);
                res.parse(res_jobj);
                ShopeeToken o = new ShopeeToken();
                res.copyTo(o);
                o.parse(res_jobj);
                return o;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception();
        }
        return null;
    }

    // 初始化設備
    public static ShopeeInit initMachine(String url, ShopeeHeader header_o, String device_id, String vendor_name, int point_id) throws Exception {
        String api_name = "sp.unmanned_service.device.payment_machine.init";
        header_o.apiName = api_name;
        JSONObject body = new JSONObject();
        JSONObject d_jobj = new JSONObject();
        d_jobj.put("device_id", device_id);
        d_jobj.put("vendor_name", vendor_name);
        body.put("device_info", d_jobj);
        body.put("point_id", point_id);
        ShopeeRes res = requestBusiness(url, header_o, body);
        if (res != null && res.isHttpSuccess()) {
            JSONObject res_jobj = new JSONObject(res.Result);
            res.parse(res_jobj);
            ShopeeInit o = new ShopeeInit();
            res.copyTo(o);
            o.parse(res_jobj);
            return o;
        }
        return null;
    }

    // 通過手機號查詢
    public static ShopeeBooking queryBooking(String url, ShopeeHeader header_o, String recipient_phone, int point_id) throws Exception {
        String api_name = "sp.unmanned_service.collection.check_in";
        header_o.apiName = api_name;
        JSONObject body = new JSONObject();
        body.put("recipient_phone", recipient_phone);
        body.put("point_id", point_id);
        ShopeeRes res = requestBusiness(url, header_o, body);
        if (res != null && res.isHttpSuccess()) {
            JSONObject res_jobj = new JSONObject(res.Result);
            res.parse(res_jobj);
            ShopeeBooking o = new ShopeeBooking();
            res.copyTo(o);
            o.parse(res_jobj);
            return o;
        }
        return null;
    }

    // 校驗PIN碼
    public static ShopeeVerifyPIN verifyPIN(String url, ShopeeHeader header_o, String outbound_task_id, String pin, int point_id) throws Exception {
        String api_name = "sp.unmanned_service.collection.verify_pin";
        header_o.apiName = api_name;
        JSONObject body = new JSONObject();
        body.put("outbound_task_id", outbound_task_id);
        body.put("pin", pin);
        body.put("point_id", point_id);
        ShopeeRes res = requestBusiness(url, header_o, body);
        if (res != null && res.isHttpSuccess()) {
            JSONObject res_jobj = new JSONObject(res.Result);
            res.parse(res_jobj);
            ShopeeVerifyPIN o = new ShopeeVerifyPIN();
            res.copyTo(o);
            o.parse(res_jobj);
            return o;
        }
        return null;
    }

    // 完成取件
    public static ShopeeComplete completeBooking(String url, ShopeeHeader header_o, String outbound_task_id, String paid_amount, int point_id) throws Exception {
        String api_name = "sp.unmanned_service.collection.outbound.complete_and_print";
        header_o.apiName = api_name;
        JSONObject body = new JSONObject();
        body.put("outbound_task_id", outbound_task_id);
        body.put("paid_amount", paid_amount);
        body.put("point_id", point_id);
        ShopeeRes res = requestBusiness(url, header_o, body);
        if (res != null && res.isHttpSuccess()) {
            JSONObject res_jobj = new JSONObject(res.Result);
            res.parse(res_jobj);
            ShopeeComplete o = new ShopeeComplete();
            res.copyTo(o);
            o.parse(res_jobj);
            return o;
        }
        return null;
    }

    // 重開櫃門
    public static ShopeeComplete reopenBox(String url, ShopeeHeader header_o, String outbound_task_id, int point_id) throws Exception {
        String api_name = "sp.unmanned_service.collection.outbound.reopen_shelf";
        header_o.apiName = api_name;
        JSONObject body = new JSONObject();
        body.put("outbound_task_id", outbound_task_id);
        body.put("point_id", point_id);
        ShopeeRes res = requestBusiness(url, header_o, body);
        if (res != null && res.isHttpSuccess()) {
            JSONObject res_jobj = new JSONObject(res.Result);
            res.parse(res_jobj);
            ShopeeComplete o = new ShopeeComplete();
            res.copyTo(o);
            o.parse(res_jobj);
            return o;
        }
        return null;
    }

    // 異常上傳
    public static ShopeeRes uploadError(String url, ShopeeHeader header_o, int point_id, ShopeeError err_o) throws Exception {
        String api_name = "sp.unmanned_service.collection.outbound.reopen_shelf";
        header_o.apiName = api_name;
        JSONObject body = new JSONObject();
        body.put("point_id", point_id);
        err_o.packJSON(body);
        ShopeeRes res = requestBusiness(url, header_o, body);
        if (res != null && res.isHttpSuccess()) {
            JSONObject res_jobj = new JSONObject(res.Result);
            res.parse(res_jobj);
            return res;
        }
        return null;
    }

    public static class ShopeeError {

        public static final int DEVICE_STATUS_ERROR = 1;
        public static final int DEVICE_STATUS_REPAIRING = 2;
        public static final int DEVICE_STATUS_NORMAL = 3;

        public static final int ERROR_TYPE_PAYMENT_JAM_BILL = 10001;// 付款異常(卡鈔)
        public static final int ERROR_TYPE_CASH_HIGH_LEVEL = 10002;// 特定面額超過水位
        public static final int ERROR_TYPE_CASH_LOW_LEVEL = 10003;// 特定面額低於水位
        public static final int ERROR_TYPE_OVERDUE_SETTLE = 10004;// 超過時未收款/補款
        public static final int ERROR_TYPE_DISCONNECT = 10005;// 離線
        public static final int ERROR_TYPE_API_ERROR = 10006;// API異常
        public static final int ERROR_TYPE_PRINTER_ERROR = 10007;// 印表機異常
        public static final int ERROR_TYPE_PAYMENT_COIN_JAM = 10008;// 付款異常(卡幣)
        public static final int ERROR_TYPE_OTHER = 10009;// 其他
        public static final int ERROR_TYPE_STORE_BILL = 10010;// 補鈔中
        public static final int ERROR_TYPE_OPERATE_UI_ERROR = 10011;// 操作畫面異常
        public static final int ERROR_TYPE_CRASH = 10012;// 操作畫面異常
        public static final int ERROR_TYPE_NETWORK_ERROR = 10013;// 網路異常

        public static final String DEVICE_ISSUE_CODE_NORMAL = "000";// 設備恢復正常
        public static final String DEVICE_ISSUE_CODE_REPAIRING = "009";// 設備狀態錯誤
        public static final String DEVICE_ISSUE_CODE_MAINTAIN = "999";// 設備處於維修中


        public int ID;
        public int device_type = 1;
        public String device_name;
        public String device_company;
        public int device_status;
        public int error_code;
        public String error_message;
        public int error_type;
        public String required_action;
        public String device_issue_code;
        public String CreateDT;

        public int DataStatus;//

        public void packJSON(JSONObject c) throws Exception {
            c.put("device_type", device_type);
            GTools.addJSON(c, "device_name", device_name);
            GTools.addJSON(c, "device_company", device_company);
            c.put("device_status", device_status);
            c.put("error_code", error_code);
            GTools.addJSON(c, "error_message", error_message);
            c.put("error_type", error_type);
            GTools.addJSON(c, "required_action", required_action);
            GTools.addJSON(c, "device_issue_code", device_issue_code);
        }
    }

    public static ShopeeRes requestBusiness(String url, ShopeeHeader header_o, JSONObject body_jobj) throws Exception {
        try {
            url = url + "/openservice/router/dispatch";
            HttpPost httppost = new HttpPost(url);
            header_o.checkSign = generateCheckSign(header_o.appKey, header_o.privateSecret, header_o.timestamp, header_o.randomNum, body_jobj.toString());
            JSONObject json_obj = body_jobj;
            addHeader(httppost, header_o);
            httppost.setEntity(new StringEntity(json_obj.toString()));
            ShopeeRes res = sendHttpJSON(httppost);
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception();
        }
    }

    public static void addHeader(HttpRequestBase httppost, ShopeeHeader header_o) {
        httppost.addHeader("app-key", header_o.appKey);
        httppost.addHeader("access-token", header_o.accessToken);
        httppost.addHeader("check-sign", header_o.checkSign);
        httppost.addHeader("timestamp", String.valueOf(header_o.timestamp));
        httppost.addHeader("random-num", String.valueOf(header_o.randomNum));
        httppost.addHeader("api-version", header_o.apiVersion);
        httppost.addHeader("api-name", header_o.apiName);
    }

    /****/
    public static class ShopeeDetail extends ShopeeRes {
        public String shipment_id;
        public String fee_amount;
        public String recipient_name;
        public int virtual_order_type;

        public static ShopeeDetail parseJSON(JSONObject jobj) throws Exception {
            ShopeeDetail o = new ShopeeDetail();
            o.shipment_id = jobj.getString("shipment_id");
            o.fee_amount = jobj.getString("fee_amount");
            o.recipient_name = jobj.getString("recipient_name");
            o.virtual_order_type = jobj.getInt("virtual_order_type");
            return o;
        }
    }

    // 手機查詢回傳物件
    public static class ShopeeBooking extends ShopeeRes {

        public static final int PAYMENT_FLAG_NON_COD = 1;
        public static final int PAYMENT_FLAG_COD = 2;

        public boolean need_verify_pin;
        public boolean new_task_created;
        public boolean has_uncompleted_task;
        public String recently_completed_task_id;

        public String outbound_task_id;
        public String total_amount;
        public int order_count;
        public int payment_flag;
        public String recipient_phone;
        public String recipient_name;
        public List<ShopeeDetail> DetailList;

        public void parse(JSONObject jobj) throws Exception {
            super.parse(jobj);
            if (isSuccess()) {
                JSONObject d_jobj = jobj.getJSONObject("data");
                need_verify_pin = d_jobj.getBoolean("need_verify_pin");
                new_task_created = d_jobj.getBoolean("new_task_created");
                has_uncompleted_task = d_jobj.getBoolean("has_uncompleted_task");
                recently_completed_task_id = d_jobj.getString("recently_completed_task_id");
                JSONObject ci_jobj = d_jobj.getJSONObject("check_in_data");
                outbound_task_id = ci_jobj.getString("outbound_task_id");
                total_amount = ci_jobj.getString("total_amount");
                order_count = ci_jobj.getInt("order_count");
                payment_flag = ci_jobj.getInt("payment_flag");
                recipient_phone = ci_jobj.getString("recipient_phone");
                recipient_name = ci_jobj.getString("recipient_name");
                DetailList = new ArrayList<ShopeeDetail>();
                JSONArray ci_jary = ci_jobj.getJSONArray("check_in_order_list");
                for (int i = 0; i < ci_jary.length(); i++) {
                    DetailList.add(ShopeeDetail.parseJSON(ci_jary.getJSONObject(i)));
                }
            }
        }
    }

    // 初始化設備註冊回傳物件
    public static class ShopeeInit extends ShopeeRes {
        public String app_key;
        public String app_secret;
        public String private_secret;

        public void parse(JSONObject jobj) throws Exception {
            super.parse(jobj);
            if (isSuccess()) {
                JSONObject d_jobj = jobj.getJSONObject("data");
                JSONObject acc_jobj = d_jobj.getJSONObject("device_app_account");
                app_key = acc_jobj.getString("app_key");
                app_secret = acc_jobj.getString("app_secret");
                private_secret = acc_jobj.getString("private_secret");
            }
        }
    }

    // 完成回傳物件
    public static class ShopeeComplete extends ShopeeRes {
        public String outbound_task_id;
        public List<String> print_info_list;
        public List<String> box_list;

        public void parse(JSONObject jobj) throws Exception {
            super.parse(jobj);
            if (isSuccess()) {
                JSONObject d_jobj = jobj.getJSONObject("data");
                outbound_task_id = GTools.parseJSONStr(d_jobj, "outbound_task_id");
                print_info_list = new ArrayList<String>();
                JSONArray f_jary = d_jobj.getJSONArray("print_info_list");
                for (int i = 0; i < f_jary.length(); i++) {
                    print_info_list.add(f_jary.getJSONObject(i).getString("receipt_file"));
                }
                box_list = new ArrayList<String>();
                JSONArray b_jary = d_jobj.getJSONArray("box_list");
                for (int i = 0; i < b_jary.length(); i++) {
                    box_list.add(b_jary.getString(i));
                }
            }
        }
    }

    // 驗證PIN碼回傳物件
    public static class ShopeeVerifyPIN extends ShopeeRes {

        public int result;

        public boolean isVerify() {
            return result == 1;
        }

        public void parse(JSONObject jobj) throws Exception {
            super.parse(jobj);
            if (isSuccess()) {
                JSONObject d_jobj = jobj.getJSONObject("data");
                result = d_jobj.getInt("result");
            }
        }

    }

    // Token回傳物件
    public static class ShopeeToken extends ShopeeRes {
        public String app_key;
        public String access_token;
        public String refresh_token;
        public long access_token_deadline;
        public long refresh_token_deadline;

        public void parse(JSONObject jobj) throws Exception {
            super.parse(jobj);
            if (isSuccess()) {
                JSONObject d_jobj = jobj.getJSONObject("data");
                app_key = d_jobj.getString("app_key");
                access_token = d_jobj.getString("access_token");
                refresh_token = d_jobj.getString("refresh_token");
                access_token_deadline = d_jobj.getLong("access_token_deadline");
                refresh_token_deadline = d_jobj.getLong("refresh_token_deadline");
            }
        }
    }

    public static class ShopeeRes {

        public int HttpCode = -1;
        public String Result;

        public int retcode = -1;
        public String message;

        public boolean isHttpSuccess() {
            return HttpCode == 200;
        }

        public boolean isSuccess() {
            return retcode == 0;
        }

        public void parse(JSONObject jobj) throws Exception {
            retcode = jobj.getInt("retcode");
            message = jobj.getString("message");
        }

        public void copyTo(ShopeeRes res) {
            res.HttpCode = HttpCode;
            res.Result = Result;
            res.retcode = retcode;
            res.message = message;
        }
    }

    public static class ShopeeHeader {
        public String appKey;
        public String privateSecret;
        public String accessToken;
        public String checkSign;
        public long timestamp;
        public int randomNum;
        public String apiVersion;
        public String apiName;
    }

    // FORM格式
    private static ShopeeRes sendHttpForm(HttpRequestBase httppost) {
        return sendHttp(httppost, CONTENT_TYPE_X_WWW_FORM);
    }

    // JSON格式
    private static ShopeeRes sendHttpJSON(HttpRequestBase httppost) {
        return sendHttp(httppost, CONTENT_TYPE_JSON);
    }

    private static ShopeeRes sendHttp(HttpRequestBase httppost, String type) {
        HttpClient httpclient = null;
        String url = null;
        ShopeeRes http_result = new ShopeeRes();
        try {
            try {
                url = httppost.getURI().toString();
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                String send_value = null;
                if (httppost instanceof HttpPost) {
                    send_value = EntityUtils.toString(((HttpPost) httppost).getEntity());
                } else if (httppost instanceof HttpPatch) {
                    send_value = EntityUtils.toString(((HttpPatch) httppost).getEntity());
                } else if (httppost instanceof HttpPut) {
                    send_value = EntityUtils.toString(((HttpPut) httppost).getEntity());
                } else {
                }


                try {
                    Header[] headers = httppost.getAllHeaders();
                    StringBuilder sb = new StringBuilder();
                    for (Header h_o : headers) {
                        GTools.appendStringBuilder(sb, "[" + h_o.getName() + ":" + h_o.getValue() + "]");
                    }
                    if (send_value != null) {
                        send_value = sb.toString() + "\n" + send_value;
                    } else {
                        send_value = sb.toString();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (mTransActionListener != null) {
                    mTransActionListener.OnSend(url, send_value);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            httppost.setHeader(HTTP.CONTENT_TYPE, type);

            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null, null);
            SSLSocketFactory sf = new SSLSocketFactoryEx(trustStore);
            sf.setHostnameVerifier(SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
            HttpParams params = new BasicHttpParams();
            HttpProtocolParams.setVersion(params, HttpVersion.HTTP_1_1);
            // HttpProtocolParams.setContentCharset(params, HTTP.UTF_8);
            HttpConnectionParams.setTcpNoDelay(params, true);
            // httppost.setHeader(HTTP.CONTENT_TYPE, "application/json");

            // httppost.setHeader(HTTP.CONTENT_TYPE, type);
            // if (token != null) {
            // httppost.addHeader("Authorization", "Bearer " + token);
            // System.out.println("set token");
            // }

            SchemeRegistry registry = new SchemeRegistry();
            registry.register(new Scheme("http", PlainSocketFactory.getSocketFactory(), 80));
            registry.register(new Scheme("https", sf, 443));

            ClientConnectionManager ccm = new ThreadSafeClientConnManager(
                    params, registry);

            System.out.println("send bef");
            httpclient = new DefaultHttpClient(ccm, params);
            httpclient.getParams().setParameter(HttpConnectionParams.SO_TIMEOUT, SO_TIMEOUT);
            httpclient.getParams().setParameter(HttpConnectionParams.CONNECTION_TIMEOUT, CONNECT_TIMEOUT);
            HttpResponse response = httpclient.execute(httppost);
            http_result.HttpCode = response.getStatusLine().getStatusCode();
            if (isDebug)
                System.out.println(httppost.getURI().toString() + ">sendHttp:" + http_result.HttpCode);
            // if (http_code == 200) {
            HttpEntity entity = response.getEntity();
            InputStream is = entity.getContent();
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"), 8);
            StringBuilder sb = new StringBuilder();
            String line = null;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            is.close();
            http_result.Result = sb.toString();

            if (isDebug)
                GTools.dumpRes(http_result.Result);

            return http_result;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (httpclient != null) {
                try {
                    httpclient.getConnectionManager().shutdown();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            try {
                if (mTransActionListener != null) {
                    mTransActionListener.OnReceive(url, http_result.Result);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return http_result;
    }

    /* 產生CheckSign */
    private static final String CHECK_SIGN_FORMAT = "%s_%d_%d_%s";

    public static String generateCheckSign(String appKey, String privateSecret,
                                           long timestamp, long randomNum, String requestBody) throws Exception {

        String originalValue = String.format(CHECK_SIGN_FORMAT, appKey, timestamp, randomNum, requestBody);

        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(privateSecret.getBytes(), "HmacSHA256");
        mac.init(secretKeySpec);

        byte[] hash = mac.doFinal(originalValue.getBytes());

        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }

        return hexString.toString();
    }
}
