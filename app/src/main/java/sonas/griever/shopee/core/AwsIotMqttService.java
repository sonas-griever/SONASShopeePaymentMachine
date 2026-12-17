package sonas.griever.shopee.core;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.amazonaws.regions.Regions;
import com.innohi.YNHAPI;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import software.amazon.awssdk.crt.mqtt.MqttClientConnection;
import software.amazon.awssdk.crt.mqtt.MqttClientConnectionEvents;
import software.amazon.awssdk.crt.mqtt.MqttMessage;
import software.amazon.awssdk.crt.mqtt.OnConnectionFailureReturn;
import software.amazon.awssdk.crt.mqtt.OnConnectionSuccessReturn;
import software.amazon.awssdk.crt.mqtt.QualityOfService;
import software.amazon.awssdk.iot.AwsIotMqttConnectionBuilder;
import sonas.griever.crf.device.DCS0003;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.listener.MqttOperateListener;
import sonas.griever.shopee.obj.AWSIotPublishLog;
import sonas.griever.shopee.obj.param.AWSIotNotifyLog;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.protocol.HilleverMachineIo;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.soyal.standard.obj.DeviceStatus;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.standard.obj.MQTTSys;
import sonas.griever.soyal.standard.obj.SCMParam;
import sonas.griever.soyal.standard.obj.ViewAction;
import sonas.griever.soyal.tool.ReaderTools;

public class AwsIotMqttService {

    private static AwsIotMqttService instance;

    public UpdateSyncDataThread UDThread;

    public static AwsIotMqttService instance() {
        return instance;
    }

    public static synchronized boolean isReady() {
        return instance != null;
    }

    public static synchronized void create(Context context) {
        if (instance == null) {
            instance = new AwsIotMqttService(context);
            instance.start();
        }
    }

    public synchronized static void destroy() {
        if (instance != null) {
            instance.stop();
            instance = null;
        }
    }

    private Context mContext;

    public AwsIotMqttService(Context context) {
        mContext = context;
    }

    public void start() {
        if (UDThread == null) {
            UDThread = new UpdateSyncDataThread();
            UDThread.start();
        }
    }

    public void stop() {
        if (UDThread != null) {
            UDThread.setStop();
            while (!UDThread.isOver) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            UDThread = null;
        }
    }

    public static synchronized void CheckDataNow() {
        try {
            if (instance != null && instance.UDThread != null) {
                instance.UDThread.CheckDataNow();
            }
        } catch (Exception e) {
        }
    }

    public static final String LOG_TAG = "AWS IOT";
    public static final Regions REGION = Regions.AP_SOUTHEAST_1;
    public static final String END_POINT = "d04417903dilwr0amhjgp-ats.iot.ap-southeast-1.amazonaws.com";

    // AWS IoT資訊
//    private static final String AWS_IOT_ENDPOINT = "a2iqu2bwi7cwif-ats.iot.us-east-1.amazonaws.com";
//    private static final String AWS_ACCESS_KEY = "<removed - do not hardcode secrets>";
//    private static final String AWS_SECRET_KEY = "<removed - do not hardcode secrets>";
//    private static final String AWS_IOT_THING_NAME = "sonas_test_android";

    private static final String HB_TOPIC = "sonas/shopee/heartbeat";
    private static final String TOPIC_KIOSK_CMD = "sonas/shopee/kiosk/%s/action";
    private static final String TOPIC_KIOSK_NOTIFY = "sonas/shopee/kiosk/%s/notify";
    private static final String TOPIC_KIOSK_STAT_NOTIFY = "sonas/shopee/kiosk/%s/stat/notify";
    private static final String TOPIC_KIOSK_RECV = "sonas/shopee/kiosk/%s/recv";

    /**
     * [即時]各門市機台狀態
     */
    private static final String TOPIC_KIOSK_DEVICE_STATUS_DEV = "sonas/shopee/kiosk/%s/stat/dev";
    private static final String TOPIC_KIOSK_DEVICE_STATUS_PRD = "sonas/shopee/kiosk/%s/stat/prd";

    public static String getKioskDeviceStatusTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_DEVICE_STATUS_DEV : TOPIC_KIOSK_DEVICE_STATUS_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * [即時]各門市現金水位
     */
    private static final String TOPIC_KIOSK_CASH_STOCK_DEV = "sonas/shopee/kiosk/%s/stock/dev";
    private static final String TOPIC_KIOSK_CASH_STOCK_PRD = "sonas/shopee/kiosk/%s/stock/prd";

    public static String getKioskCashStockTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_CASH_STOCK_DEV : TOPIC_KIOSK_CASH_STOCK_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 每日門市各面額零錢/鈔票數量
     */
    private static final String TOPIC_KIOSK_CASH_DAILY_STOCK_DEV = "sonas/shopee/kiosk/%s/daily/stock/dev";
    private static final String TOPIC_KIOSK_CASH_DAILY_STOCK_PRD = "sonas/shopee/kiosk/%s/daily/stock/prd";

    public static String getKioskCashDailyStockTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_CASH_DAILY_STOCK_DEV : TOPIC_KIOSK_CASH_DAILY_STOCK_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 門市物流交易資料
     */
    private static final String TOPIC_KIOSK_TRANSLOG_DEV = "sonas/shopee/kiosk/%s/translog/dev";
    private static final String TOPIC_KIOSK_TRANSLOG_PRD = "sonas/shopee/kiosk/%s/translog/prd";

    public static String getKioskTranslogTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_TRANSLOG_DEV : TOPIC_KIOSK_TRANSLOG_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 門市物流交易明細
     */
    private static final String TOPIC_KIOSK_TRANSLOG_DETAIL_DEV = "sonas/shopee/kiosk/%s/translog/detail/dev";
    private static final String TOPIC_KIOSK_TRANSLOG_DETAIL_PRD = "sonas/shopee/kiosk/%s/translog/detail/prd";

    public static String getKioskTranslogDetailTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_TRANSLOG_DETAIL_DEV : TOPIC_KIOSK_TRANSLOG_DETAIL_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 門市日營業報表
     */
    private static final String TOPIC_KIOSK_DAILY_REPORT_DEV = "sonas/shopee/kiosk/%s/daily/report/dev";
    private static final String TOPIC_KIOSK_DAILY_REPORT_PRD = "sonas/shopee/kiosk/%s/daily/report/prd";

    public static String getKioskDailyReportTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_DAILY_REPORT_DEV : TOPIC_KIOSK_DAILY_REPORT_PRD, ICheckApplication.Param_MachineCode);
    }


    /**
     * 門市收款報表
     */
    private static final String TOPIC_KIOSK_SETTLE_REPORT_DEV = "sonas/shopee/kiosk/%s/settle/report/dev";
    private static final String TOPIC_KIOSK_SETTLE_REPORT_PRD = "sonas/shopee/kiosk/%s/settle/report/prd";

    public static String getKioskSettleReportTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_SETTLE_REPORT_DEV : TOPIC_KIOSK_SETTLE_REPORT_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 門市收款明細
     */
    private static final String TOPIC_KIOSK_SETTLE_DETAIL_DEV = "sonas/shopee/kiosk/%s/settle/detail/dev";
    private static final String TOPIC_KIOSK_SETTLE_DETAIL_PRD = "sonas/shopee/kiosk/%s/settle/detail/prd";

    public static String getKioskSettleDetailTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_SETTLE_DETAIL_DEV : TOPIC_KIOSK_SETTLE_DETAIL_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 機器異常報表
     */
    private static final String TOPIC_KIOSK_ERROR_RECORD_DEV = "sonas/shopee/kiosk/%s/error/record/dev";
    private static final String TOPIC_KIOSK_ERROR_RECORD_PRD = "sonas/shopee/kiosk/%s/error/record/prd";

    public static String getKioskErrorRecordTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_ERROR_RECORD_DEV : TOPIC_KIOSK_ERROR_RECORD_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 紀錄
     */
    private static final String TOPIC_KIOSK_LOG_DEV = "sonas/shopee/kiosk/%s/log/dev";
    private static final String TOPIC_KIOSK_LOG_PRD = "sonas/shopee/kiosk/%s/log/prd";

    public static String getKioskLogTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_LOG_DEV : TOPIC_KIOSK_LOG_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     * 紀錄
     */
    private static final String TOPIC_KIOSK_API_LOG_DEV = "sonas/shopee/kiosk/%s/api/log/dev";
    private static final String TOPIC_KIOSK_API_LOG_PRD = "sonas/shopee/kiosk/%s/api/log/prd";

    public static String getKioskAPILogTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_API_LOG_DEV : TOPIC_KIOSK_API_LOG_PRD, ICheckApplication.Param_MachineCode);
    }

    /**
     *
     */
    private static final String TOPIC_KIOSK_UPLOAD_PARAM_DEV = "sonas/shopee/kiosk/%s/param/dev";
    private static final String TOPIC_KIOSK_UPLOAD_PARAM_PRD = "sonas/shopee/kiosk/%s/param/prd";

    public static String getKioskUploadParamTopic() {
        return String.format(MySQL.isTest ? TOPIC_KIOSK_UPLOAD_PARAM_DEV : TOPIC_KIOSK_UPLOAD_PARAM_PRD, ICheckApplication.Param_MachineCode);
    }

    public static Lock MQTTLock = new ReentrantLock();

    public class UpdateSyncDataThread extends Thread {

        private boolean Stop = false;
        private boolean isOver = false;
        private boolean checkDataNow = false;

        private final int PRate = 60 * 10;
        private final int DataCRate = 10 * 60 * 10;

        // AWS IoT MQTT客戶端
//        private AWSIotMqttManager mqttManager;

        private MqttClientConnection connection;


        public UpdateSyncDataThread() {

        }

        @Override
        public void run() {
//            if (true) return;

            int flag = PRate;
            DataCheckFlag = DataCRate;

            while (!Stop) {

                if (ICheckApplication.Param_EnableAWSIOT != 1) {
                    ReaderTools.Sleep(1000);
                    continue;
                }

                if (checkDataNow) {
                    checkDataNow = false;
                    DataCheckFlag = DataCRate;
                }

                try {
                    Polling();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                try {
                    sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

            }

            disconnectMQTT();

            isOver = true;

        }

        public static final int CONNECT_STATUS_NONE = 0;
        public static final int CONNECT_STATUS_CONNECTING = 1;
        public static final int CONNECT_STATUS_CONNECTED = 2;
        public static final int CONNECT_STATUS_DISCONNECT = 3;
        public static final int CONNECT_STATUS_WAIT_DISCONNECT = 4;

        private int ConnectStatus;
        private int NowFlag = 0;
        private int DataCheckFlag = 0;

        private List<AWSIotNotifyLog> DataList = new ArrayList<AWSIotNotifyLog>();
        private List<AWSIotPublishLog> PushList = new ArrayList<AWSIotPublishLog>();

        private Lock PushLock = new ReentrantLock();

        private void Polling() {
            try {
                switch (getNowStatus()) {
                    case CONNECT_STATUS_WAIT_DISCONNECT:
                        disconnectMQTT();
//                        setNowStatus(CONNECT_STATUS_DISCONNECT);
                        break;
                    case CONNECT_STATUS_DISCONNECT:
                        setNowStatus(CONNECT_STATUS_NONE);
                        break;
                    case CONNECT_STATUS_NONE:
                        setNowStatus(CONNECT_STATUS_CONNECTING);
                        connect();
                        break;
                    case CONNECT_STATUS_CONNECTING:
                        break;
                    case CONNECT_STATUS_CONNECTED:
                        if (NowFlag >= PRate) {
                            NowFlag = 0;
                            publishToTopic();
                        } else {
                            NowFlag++;
                        }
                        break;
                }


                while (!DataList.isEmpty()) {
                    if (getNowStatus() == CONNECT_STATUS_CONNECTED) {
                        AWSIotNotifyLog log = DataList.get(0);
                        Log.d(LOG_TAG, "MQTT publishNotify AWSIotNotifyLog: " + log.ActionDescription);
                        publishNotify(log);
                        DataList.remove(0);
                        NowFlag = 0;
                        ReaderTools.Sleep(100);
                    } else {
                        break;
                    }
                }

                if (getNowStatus() == CONNECT_STATUS_CONNECTED) {
                    checkPushLog();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public boolean checkCertificate() {
            File f = new File(MyPath.getCer("certificate.pem.crt"));
            if (!f.exists()) {
                if (!copyAssetToInternalStorage(mContext, "certificate.pem.crt", f.getPath()))
                    return false;
            }
            f = new File(MyPath.getCer("private.pem.key"));
            if (!f.exists()) {
                if (!copyAssetToInternalStorage(mContext, "private.pem.key", f.getPath()))
                    return false;
            }
            return true;
        }

        private boolean copyAssetToInternalStorage(Context ctxt, String assetFileName, String path) {
            try {
                InputStream inputStream = ctxt.getAssets().open(assetFileName);
                File outputFile = new File(path);

                FileOutputStream outputStream = new FileOutputStream(outputFile);
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }

                inputStream.close();
                outputStream.close();

                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }

        public void checkPushLog() {
            while (true) {
                if (getNowStatus() != CONNECT_STATUS_CONNECTED) {
                    break;
                }
                AWSIotPublishLog t_obj = null;
                try {
                    PushLock.lock();
                    if (!PushList.isEmpty()) {
                        t_obj = PushList.get(0);
                        PushList.remove(0);
                    }
                } finally {
                    PushLock.unlock();
                }
                if (t_obj == null) break;

                System.out.println("準備推送:" + t_obj.Topic);

                final AWSIotPublishLog obj = t_obj;
                final String topic = obj.Topic;
                try {
                    mqttPublish(obj.JSONObj.toString(), topic, new MqttOperateListener() {
                        @Override
                        public void onResult(String topic, int result, boolean success) {
                            try {
                                if (!success) {
                                    BaseFragment.saveICheckLog("AWS IOT推送訊息失敗 topic:" + topic + " content:" + obj.JSONObj);
                                } else {
                                    System.out.println("AWS IOT推送訊息 topic:" + topic + " content:" + obj.JSONObj);
                                }
                            } catch (Exception e) {
                                Log.e(LOG_TAG, "MQTT publishString error: ", e);
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    BaseFragment.saveICheckLog("AWS IOT推送訊息失敗 Ex topic:" + topic + " content:" + obj.JSONObj + ":" + MyPath.e(e));
                    Log.e(LOG_TAG, "MQTT Publish error: ", e);
                }
                ReaderTools.Sleep(10);
            }
        }

        private Lock lock = new ReentrantLock();

        public int getNowStatus() {
            try {
                lock.lock();
                return ConnectStatus;
            } finally {
                lock.unlock();
            }
        }

        public void setNowStatus(int status) {
            try {
                lock.lock();
                if (ConnectStatus == CONNECT_STATUS_DISCONNECT && status == CONNECT_STATUS_WAIT_DISCONNECT) {
                    return;
                }
                Log.d(LOG_TAG, "MQTT setNowStatus " + ConnectStatus + " > " + status);
                ConnectStatus = status;
            } finally {
                lock.unlock();
            }
        }

        public boolean isNowStatus(int... status) {
            try {
                lock.lock();
                for (int s : status) {
                    if (ConnectStatus == s) return true;
                }
                return false;
            } finally {
                lock.unlock();
            }
        }

        private void connect() {
            try {
                if (!checkCertificate()) {
                    return;
                }
                try {
                    MQTTLock.lock();

                    String certPath = MyPath.getCer("certificate.pem.crt");
                    String keyPath = MyPath.getCer("private.pem.key");
                    connection = AwsIotMqttConnectionBuilder.newMtlsBuilderFromPath(certPath, keyPath)
                            .withClientId(ICheckApplication.Param_MachineCode)
                            .withEndpoint(END_POINT)
                            .withCleanSession(true)
                            .withConnectionEventCallbacks(new MqttClientConnectionEvents() {
                                @Override
                                public void onConnectionFailure(OnConnectionFailureReturn data) {
                                    MqttClientConnectionEvents.super.onConnectionFailure(data);
                                    System.out.println("MQTT onConnectionFailure，错误码: " + data.getErrorCode());
                                }

                                @Override
                                public void onConnectionSuccess(OnConnectionSuccessReturn data) {
                                    MqttClientConnectionEvents.super.onConnectionSuccess(data);
                                    System.out.println("MQTT onConnectionSuccess");
                                }

                                @Override
                                public void onConnectionInterrupted(int errorCode) {
                                    System.out.println("MQTT 连接中断，错误码: " + errorCode);
                                }

                                @Override
                                public void onConnectionResumed(boolean sessionPresent) {
                                    System.out.println("MQTT 连接恢复，sessionPresent: " + sessionPresent);
                                    if (sessionPresent) {
                                        BaseFragment.saveICheckLog("MQTT 連線恢復，訂閱仍在");
                                        return;
                                    }
                                    BaseFragment.saveICheckLog("MQTT 連線恢復，重新訂閱");
                                    subscribeCmd();
                                    subscribeRecvCmd();
                                }
                            })
                            .build();

                    System.out.println("正在設定 onMessage 處理器...");
                    connection.onMessage((message) -> {
                        try {
                            String topic = message.getTopic();
                            byte[] payload = message.getPayload();
                            String content = new String(payload, StandardCharsets.UTF_8);
                            System.out.println(">>>>> 收到訊息! 主題(Topic): " + topic + " | 內容(Content): " + content);
                            if (topic.equals(String.format(TOPIC_KIOSK_RECV, ICheckApplication.Param_MachineCode))) {
                                dealKioskJSON(new JSONObject(content), mContext);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });

                    System.out.println("正在執行 MQTT 連線...");
                    connection.connect().whenComplete((connAck, throwable) -> {
                        if (throwable != null) {
                            System.out.println("MQTT whenComplete 连接失败: " + throwable.getMessage());
                            disconnectMQTT();
                        } else {
                            System.out.println("MQTT whenComplete 连接成功，sessionPresent: " + connAck);
                            BaseFragment.saveICheckLog("MQTT AWS IOT 已連線成功");
                            // **連線成功後，直接訂閱主題**
                            setNowStatus(CONNECT_STATUS_CONNECTED);
                            subscribeCmd();
                            subscribeRecvCmd();
                        }
                    });
                } finally {
                    MQTTLock.unlock();
                }
            } catch (Exception e) {
                Log.e(LOG_TAG, "MQTT 無法連接到AWS IoT2", e);
                e.printStackTrace();
                disconnectMQTT();
            }
        }

        private void disconnectMQTT() {
            try {
                if (isNowStatus(CONNECT_STATUS_DISCONNECT, CONNECT_STATUS_NONE)) {
                    return;
                }
                try {
                    MQTTLock.lock();
                    if (connection != null) {
                        connection.disconnect();
                        connection = null;
                    }
                } finally {
                    MQTTLock.unlock();
                }
                setNowStatus(CONNECT_STATUS_DISCONNECT);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public boolean mqttPublish(String content, final String topic, MqttOperateListener listener) {
            try {
                MQTTLock.lock();
                if (connection != null && ConnectStatus == CONNECT_STATUS_CONNECTED) {
                    MqttMessage message = new MqttMessage(topic, content.getBytes(), QualityOfService.AT_LEAST_ONCE);
                    connection.publish(message).whenComplete((result, throwable) -> {
                        listener.onResult(topic, result, throwable == null);
                        if (throwable != null) {
                            Log.e("MQTT", "发布失败", throwable);
                        } else {
                            Log.d("MQTT", topic + " 消息发布成功");
                        }
                    });
                    return true;
                }
            } finally {
                MQTTLock.unlock();
            }
            return false;
        }

        private void mqttSubscribe(final String topic, MqttOperateListener listener) {
            try {
                MQTTLock.lock();
                if (connection != null) {
                    connection.subscribe(topic, QualityOfService.AT_LEAST_ONCE)
                            .whenComplete((result, throwable2) -> {
                                listener.onResult(topic, result, throwable2 == null);
                                if (throwable2 != null) {
                                    System.out.println("MQTT subscribe 失敗: " + throwable2.getMessage());
                                } else {
                                    System.out.println("MQTT subscribe 成功: " + result.toString());
                                }
                            });
                }
            } finally {
                MQTTLock.unlock();
            }
        }

        private void publishNotify(AWSIotNotifyLog log) {
            try {
                JSONObject jobj = new JSONObject();
                jobj.put("NotifyType", log.NotifyType);
                jobj.put("ActionLevel", log.getActionLevel());
                jobj.put("ActionType", log.getActionType());
                jobj.put("ActionDescription", log.ActionDescription);

                String t_topic = TOPIC_KIOSK_NOTIFY;
                final String topic = String.format(t_topic, ICheckApplication.Param_MachineCode);
//                final String topic = String.format(TOPIC_KIOSK_NOTIFY, ICheckApplication.Param_MachineCode);
                mqttPublish(jobj.toString(), topic, new MqttOperateListener() {
                    @Override
                    public void onResult(String topic, int result, boolean success) {
                        try {
                            if (success) {
                            } else {
                                setNowStatus(CONNECT_STATUS_WAIT_DISCONNECT);
                            }
                        } catch (Exception e) {
                        }
                    }
                });
//                mqttManager.publishString(jobj.toString(), topic, AWSIotMqttQos.QOS0, , null);
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(LOG_TAG, "MQTT Publish error: ", e);
            }
        }

        private void subscribeCmd() {
            try {
                String t_topic = TOPIC_KIOSK_CMD;
                final String topic = String.format(t_topic, ICheckApplication.Param_MachineCode);
                mqttSubscribe(topic, new MqttOperateListener() {
                    @Override
                    public void onResult(String topic, int result, boolean success) {
                        try {
                            if (success) {
                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Success");
                            } else {
                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Fail");
                            }
                        } catch (Exception e) {
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(LOG_TAG, "MQTT Subscription error: ", e);
            }
        }

        private void subscribeRecvCmd() {
            try {
                String t_topic = TOPIC_KIOSK_RECV;
                final String topic = String.format(t_topic, ICheckApplication.Param_MachineCode);
//                final String topic = String.format(TOPIC_KIOSK_CMD, ICheckApplication.Param_MachineCode);
                mqttSubscribe(topic, new MqttOperateListener() {
                    @Override
                    public void onResult(String topic, int result, boolean success) {
                        try {
                            if (success) {
                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Success");
                            } else {
                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Fail");
                            }
                        } catch (Exception e) {
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(LOG_TAG, "MQTT Subscription error: ", e);
            }
        }

        private void publishToTopic() {
            try {
                JSONObject jobj = new JSONObject();
                jobj.put("Event", 100);
                jobj.put("Msg", "Hello");
                jobj.put("MCode", ICheckApplication.Param_MachineCode);

                mqttPublish(jobj.toString(), HB_TOPIC, new MqttOperateListener() {
                    @Override
                    public void onResult(String topic, int result, boolean success) {
                        try {
                            if (success) {
                            } else {
                                setNowStatus(CONNECT_STATUS_WAIT_DISCONNECT);
                            }
                        } catch (Exception e) {
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(LOG_TAG, "MQTT Publish error: ", e);
            }
        }


        private void unsubscribeTopic(String topic) {
            try {
                MQTTLock.lock();
                connection.unsubscribe(topic);
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(LOG_TAG, "UnSubscribe " + topic + " error: ", e);
            } finally {
                MQTTLock.unlock();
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

        public void addAWSIotNotifyLog(AWSIotNotifyLog obj) {
            DataList.add(obj);
        }

        public void addPush(AWSIotPublishLog obj) {
            try {
                PushLock.lock();
                System.out.println("新增推送:" + obj.Topic);
                PushList.add(obj);
            } finally {
                PushLock.unlock();
            }
        }

    }

    public static void dealKioskJSON(JSONObject c, Context ctxt) {
        try {
            int action = c.getInt("Action");
            switch (action) {
                case SCMParam.iHotelHubCheckVersion: {
                    ICheckLog.insertICheckLog("接收系統指令:檢查軟體更新", ICheckLog.TYPE_NORMAL);
                    Intent it = new Intent(ViewAction.ACTION_KIOSK_S3_CHECK_VERSION);
                    ctxt.sendBroadcast(it);
                    break;
                }
                case SCMParam.iHotelHubSetParams: {
                    GCMBoxManager.saveSysParam(ctxt, c);
                    ICheckLog.insertICheckLog("接收指令:設定參數", ICheckLog.TYPE_NORMAL);
                    break;
                }
                case SCMParam.KioskReboot: {
                    ICheckLog.insertICheckLog("接收指令:重新開機", ICheckLog.TYPE_NORMAL);
                    try {
                        YNHAPI mAPI = YNHAPI.getInstance();
                        if (mAPI != null) {
                            mAPI.reboot();
                        }
                    } catch (NoClassDefFoundError e) {
                    }
                    break;
                }
                case SCMParam.KioskShutDown: {
                    ICheckLog.insertICheckLog("接收指令:關機", ICheckLog.TYPE_NORMAL);
                    try {
                        YNHAPI mAPI = YNHAPI.getInstance();
                        if (mAPI != null) {
                            mAPI.shutdown();
                        }
                    } catch (NoClassDefFoundError e) {
                    }
                    break;
                }
                case SCMParam.KioskLogChuteStatus: {
                    // ICheckLog.insertICheckLog("接收指令:紀錄流道狀態", ICheckLog.TYPE_NORMAL);
                    HilleverMachineIo.SensorInputs inputs = null;
                    if (SerialCoreManager.isReady() && SerialCoreManager.instance().lockCtrlThread != null) {
                        inputs = SerialCoreManager.instance().lockCtrlThread.queryCurrentChuteInputs();
                    }
                    if (inputs == null && SerialCoreManager.isReady()
                            && SerialCoreManager.instance().DeviceLockCtrlStatus != null) {
                        inputs = HilleverMachineIo.fromStatusJson(
                                SerialCoreManager.instance().DeviceLockCtrlStatus.OtherStatus1);
                    }
                    ICheckLog.insertICheckLog("當下流道狀態 " + HilleverMachineIo.describeChuteSwitches(inputs),
                            ICheckLog.TYPE_NORMAL);
                    break;
                }
                case SCMParam.KioskCtrlPowerOff: {
                    ICheckLog.insertICheckLog("接收指令:斷電", ICheckLog.TYPE_NORMAL);
                    boolean cutOk = false;
                    if (SerialCoreManager.isReady() && SerialCoreManager.instance().lockCtrlThread != null) {
                        cutOk = SerialCoreManager.instance().lockCtrlThread.remotePowerCut();
                    }
                    ICheckLog.insertICheckLog(cutOk ? "斷電指令已送出" : "斷電指令失敗", ICheckLog.TYPE_NORMAL);
                    break;
                }
                case SCMParam.iHotelHubUploadParams: {
                    JSONObject rc = GCMBoxManager.packIOTParam(ctxt);
                    AWSIotPublishLog obj = new AWSIotPublishLog();
                    obj.Topic = AwsIotMqttService.getKioskUploadParamTopic();
                    obj.JSONObj = rc;
                    AwsIotMqttService.addPushLog(obj);
                    ICheckLog.insertICheckLog("接收指令:回傳參數", ICheckLog.TYPE_NORMAL);
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized void addAWSIotNotifyLog(AWSIotNotifyLog obj) {
        try {
            if (ICheckApplication.Param_EnableAWSIOT != 1) return;
            if (instance != null && instance.UDThread != null) {
                Log.d(LOG_TAG, "MQTT addAWSIotNotifyLog AWSIotNotifyLog: " + obj.ActionDescription);
                instance.UDThread.addAWSIotNotifyLog(obj);
            }
        } catch (Exception e) {
        }
    }

    public static synchronized void addPushLog(AWSIotPublishLog obj) {
        try {
            if (instance != null && instance.UDThread != null) {
                instance.UDThread.addPush(obj);
            }
        } catch (Exception e) {
        }
    }

    public static void dealHotelNotify(String msg, Context ctxt) {
        try {
            JSONObject c = new JSONObject(msg);
            int stat = c.getInt(MQTTSys.STAT);
            switch (stat) {
                case MQTTSys.STAT_BOX_IP_UPDATE:
                case MQTTSys.STAT_BOX_IP_START_UP_NOTIFY: {
                    if (ICheckApplication.Param_AutoUpdateCloudBoxMode == 1) {
//                        if (GTools.hasStringValue(ICheckApplication.Param_CloudBoxMCode)) {
//                            String mcode = c.getString(MQTTSys.MCODE);
//                            if (ICheckApplication.Param_CloudBoxMCode.equals(mcode)) {
//                                String ip = c.getJSONObject(MQTTSys.DATA).getString(MQTTSys.IP);
//                                ICheckApplication.checkCloudBoxIPChange(ip, ctxt);
//                            }
//                        }
                    }
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void checkDeviceStatus(DeviceStatus o) {
        switch (o.ID) {
            case KioskDevice.DeviceBillReceive:
                break;
            case KioskDevice.DeviceCRFCoinModule:
                break;
        }
    }

    public static void dealCashModuleZenStat(String msg) {
        try {
            JSONObject c = new JSONObject(msg);
            int stat = c.getInt(MQTTSys.STAT);
            switch (stat) {
                case MQTTSys.STAT_DEVICE_STATUS: {
                    DeviceStatus o = new DeviceStatus();
                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    checkDeviceStatus(o);
                    break;
                }
                case MQTTSys.STAT_JCM_CST_COUNT: {
                    JSONArray jary = c.getJSONArray(MQTTSys.DATA);
                    int[] csts = new int[4];
                    for (int i = 0; i < 4; i++) {
                        csts[i] = jary.getInt(i);
                    }
                    SerialCoreManager.instance().checkCstCount(csts);
                    break;
                }
                case MQTTSys.STAT_JCM_NOW_RECEIVE_BILL: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_CRF_NOW_RECEIVE_COIN: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_SET_JCM_CST_CURRENCY_RES: {
//                    int res = c.getJSONObject(MQTTSys.DATA).getInt(MQTTSys.RES);
                    break;
                }
                case MQTTSys.STAT_SET_JCM_CST_COUNT_RES: {
//                    int res = c.getJSONObject(MQTTSys.DATA).getInt(MQTTSys.RES);
                    break;
                }
                case MQTTSys.STAT_QUERY_ZEN_CM_STAT_RES: {
                    JSONObject d_jobj = c.getJSONObject(MQTTSys.DATA);
                    int res = d_jobj.getInt(MQTTSys.SERVICE);
                    if (res == 1) {
                        int money_stat = d_jobj.getInt(MQTTSys.MONEY_STAT);
                        DeviceStatus o = new DeviceStatus();
                        o.parseJSON(d_jobj.getJSONObject(MQTTSys.BILL_STAT));
                        checkDeviceStatus(o);
                        o = new DeviceStatus();
                        o.parseJSON(d_jobj.getJSONObject(MQTTSys.COIN_STAT));
                        checkDeviceStatus(o);
                    }
                    break;
                }
                case MQTTSys.STAT_JCM_NOW_RECEIVE_BILL_END: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_CRF_NOW_RECEIVE_COIN_END: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_JCM_NOW_BACK_BILL: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_CRF_NOW_BACK_COIN: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_JCM_NOW_BACK_BILL_END: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_CRF_NOW_BACK_COIN_END: {
//                    MoneyObj o = new MoneyObj();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                    // 推送目前已收
                    break;
                }
                case MQTTSys.STAT_CRF_ALL_STATUS: {
                    DCS0003.CRFAllStatus o = DCS0003.parseCRFAllStatus(c.getJSONObject(MQTTSys.DATA));
                    SerialCoreManager.instance().checkState(o);
                    break;
                }
            }
            sendOnStat(c);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public interface ZENCashModuleStatListener {
        void onStat(JSONObject c);
    }

    // ZENCashModuleStatListener
    private static List<ZENCashModuleStatListener> ZENCashModuleStatListenerList = new ArrayList<ZENCashModuleStatListener>();
    private static Lock zcms_lis_lock = new ReentrantLock();

    public static void setZENCashModuleStatListener(ZENCashModuleStatListener listener) {
        try {
            zcms_lis_lock.lock();
            if (!ZENCashModuleStatListenerList.contains(listener)) {
                ZENCashModuleStatListenerList.add(listener);
            }
        } catch (Exception e) {
        } finally {
            zcms_lis_lock.unlock();
        }
    }

    public static void removeZENCashModuleStatListener(ZENCashModuleStatListener listener) {
        try {
            zcms_lis_lock.lock();
            if (ZENCashModuleStatListenerList.contains(listener)) {
                ZENCashModuleStatListenerList.remove(listener);
            }
        } catch (Exception e) {
        } finally {
            zcms_lis_lock.unlock();
        }
    }

    public static void sendOnStat(JSONObject obj) {
        try {
            zcms_lis_lock.lock();
            for (ZENCashModuleStatListener lis : ZENCashModuleStatListenerList) {
                lis.onStat(obj);
            }
        } catch (Exception e) {
        } finally {
            zcms_lis_lock.unlock();
        }
    }


}
