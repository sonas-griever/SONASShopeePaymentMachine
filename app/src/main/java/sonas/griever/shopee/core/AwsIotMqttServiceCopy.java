package sonas.griever.shopee.core;

public class AwsIotMqttServiceCopy {
//
//    private static AwsIotMqttServiceCopy instance;
//
//    private UpdateSyncDataThread UDThread;
//
//    public static AwsIotMqttServiceCopy instance() {
//        return instance;
//    }
//
//    public static synchronized boolean isReady() {
//        return instance != null;
//    }
//
//    public static synchronized void create(Context context) {
//        if (instance == null) {
//            instance = new AwsIotMqttServiceCopy(context);
//            instance.start();
//        }
//    }
//
//    public synchronized static void destroy() {
//        if (instance != null) {
//            instance.stop();
//            instance = null;
//        }
//    }
//
//    private Context mContext;
//
//    public AwsIotMqttServiceCopy(Context context) {
//        mContext = context;
//    }
//
//    public void start() {
//        if (UDThread == null) {
//            UDThread = new UpdateSyncDataThread();
//            UDThread.start();
//        }
//    }
//
//    public void stop() {
//        if (UDThread != null) {
//            UDThread.setStop();
//            while (!UDThread.isOver) {
//                try {
//                    Thread.sleep(100);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//            UDThread = null;
//        }
//    }
//
//    public static synchronized void CheckDataNow() {
//        try {
//            if (instance != null && instance.UDThread != null) {
//                instance.UDThread.CheckDataNow();
//            }
//        } catch (Exception e) {
//        }
//    }
//
//    public static synchronized void reSubscribeCashModuleZen() {
//        try {
//            if (instance != null && instance.UDThread != null) {
//                instance.UDThread.reSubscribeCashModuleZen();
//            }
//        } catch (Exception e) {
//        }
//    }
//
//    public static synchronized boolean publishCashModuleZen(String content, AWSIotMqttMessageDeliveryCallback callback) {
//        try {
//            if (instance != null && instance.UDThread != null) {
//                String topic = String.format(UpdateSyncDataThread.TOPIC_CASH_MODULE_ZEN_ACTION, ICheckApplication.Param_ZenCashModuleMCode);
//                instance.UDThread.mqttPublish(content, topic, callback);
//                return true;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return false;
//    }
//
//    public static final String LOG_TAG = "AWS IOT";
//    public static final String POLICY_NAME = "androidiottest";
//    public static final String POOL_ID = "us-east-1:a78051c9-c870-42cf-ad27-4993adedc8e7";
//    public static final Regions REGION = Regions.US_EAST_1;
//    public static final String END_POINT = "a2iqu2bwi7cwif-ats.iot.us-east-1.amazonaws.com";
//
//    // AWS IoT資訊
////    private static final String AWS_IOT_ENDPOINT = "a2iqu2bwi7cwif-ats.iot.us-east-1.amazonaws.com";
////    private static final String AWS_ACCESS_KEY = "<removed - do not hardcode secrets>";
////    private static final String AWS_SECRET_KEY = "<removed - do not hardcode secrets>";
////    private static final String AWS_IOT_THING_NAME = "sonas_test_android";
//
//    public static Lock MQTTLock = new ReentrantLock();
//
//    class UpdateSyncDataThread extends Thread {
//
//        private boolean Stop = false;
//        private boolean isOver = false;
//        private boolean checkDataNow = false;
//        public boolean reSubscribeCashModuleZen = false;
//
//
//        private final int PRate = 60 * 10;
//        private final int DataCRate = 10 * 60 * 10;
//
//        // AWS IoT MQTT客戶端
//        private AWSIotMqttManager mqttManager;
//
//        public UpdateSyncDataThread() {
//
//        }
//
//        @Override
//        public void run() {
////            if (true) return;
//
//            int flag = PRate;
//            DataCheckFlag = DataCRate;
//
//            while (!Stop) {
//                if (ICheckApplication.Param_EnableAWSIOT != 1) {
//                    ReaderTools.Sleep(1000);
//                    continue;
//                }
//
//                if (checkDataNow) {
//                    checkDataNow = false;
//                    DataCheckFlag = DataCRate;
//                }
//
//                try {
//                    Polling();
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//                try {
//                    sleep(100);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//
//            }
//
//            disconnectMQTT();
//
//            isOver = true;
//
//        }
//
//        public static final int CONNECT_STATUS_NONE = 0;
//        public static final int CONNECT_STATUS_CONNECTING = 1;
//        public static final int CONNECT_STATUS_CONNECTED = 2;
//        public static final int CONNECT_STATUS_DISCONNECT = 3;
//        public static final int CONNECT_STATUS_WAIT_DISCONNECT = 4;
//
//        private int ConnectStatus;
//        private int NowFlag = 0;
//        private int DataCheckFlag = 0;
//
//        private List<AWSIotNotifyLog> DataList = new ArrayList<AWSIotNotifyLog>();
//        private List<AWSIotPublishLog> PushList = new ArrayList<AWSIotPublishLog>();
//
//        private Lock PushLock = new ReentrantLock();
//
//        private void Polling() {
//            try {
//
//                switch (ICheckApplication.Param_ServerType) {
//                    case KioskSys.SERVER_AMAZON:// Amazon
//                    case KioskSys.SERVER_SPACERENT://
//                        break;
//                    default:
//                        return;
//                }
//
//                switch (getNowStatus()) {
//                    case CONNECT_STATUS_WAIT_DISCONNECT:
//                        disconnectMQTT();
////                        setNowStatus(CONNECT_STATUS_DISCONNECT);
//                        break;
//                    case CONNECT_STATUS_DISCONNECT:
//                        setNowStatus(CONNECT_STATUS_NONE);
//                        break;
//                    case CONNECT_STATUS_NONE:
//                        setNowStatus(CONNECT_STATUS_CONNECTING);
//                        connect();
//                        break;
//                    case CONNECT_STATUS_CONNECTING:
//                        break;
//                    case CONNECT_STATUS_CONNECTED:
//                        if (NowFlag >= PRate) {
//                            NowFlag = 0;
//                            publishToTopic();
//                        } else {
//                            NowFlag++;
//                        }
//                        try {
//                            if (reSubscribeCashModuleZen) {
//                                reSubscribeCashModuleZen = false;
//                                subscribeToCashModuleZen();
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                        break;
//                }
//
//
//                while (!DataList.isEmpty()) {
//                    if (getNowStatus() == CONNECT_STATUS_CONNECTED) {
//                        AWSIotNotifyLog log = DataList.get(0);
//                        Log.d(LOG_TAG, "MQTT publishNotify AWSIotNotifyLog: " + log.ActionDescription);
//                        publishNotify(log);
//                        DataList.remove(0);
//                        NowFlag = 0;
//                        ReaderTools.Sleep(100);
//                    } else {
//                        break;
//                    }
//                }
//                if (getNowStatus() == CONNECT_STATUS_CONNECTED) {
//                    checkPushLog();
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//
//        public void checkPushLog() {
//            while (true) {
//                if (getNowStatus() != CONNECT_STATUS_CONNECTED) {
//                    break;
//                }
//                AWSIotPublishLog t_obj = null;
//                try {
//                    PushLock.lock();
//                    if (!PushList.isEmpty()) {
//                        t_obj = PushList.get(0);
//                        PushList.remove(0);
//                    }
//                } finally {
//                    PushLock.unlock();
//                }
//                if (t_obj == null) break;
//                String t_topic = null;
//                switch (ICheckApplication.Param_ServerType) {
//                    case KioskSys.SERVER_SPACERENT:
//                        t_topic = TOPIC_SPACERENT_KIOSK_STAT_NOTIFY;
//                        break;
//                    case KioskSys.SERVER_AMAZON:
//                    default:
//                        t_topic = TOPIC_KIOSK_STAT_NOTIFY;
//                        break;
//                }
//
//                final AWSIotPublishLog obj = t_obj;
//                final String topic = obj.ExtendStr1 == null ? String.format(t_topic, String.valueOf(ICheckApplication.Param_HotelID)) : obj.ExtendStr1;
//
//                try {
//                    mqttManager.publishString(obj.ExtendStr2, topic, AWSIotMqttQos.QOS0, new AWSIotMqttMessageDeliveryCallback() {
//                        @Override
//                        public void statusChanged(MessageDeliveryStatus status, Object userData) {
//                            try {
//                                switch (status) {
//                                    case Success:
//                                        break;
//                                    case Fail:
//                                        BaseFragment.saveICheckLog("AWS IOT推送訊息失敗 topic:" + topic + " content:" + obj.ExtendStr2);
//                                        break;
//                                }
//                            } catch (Exception e) {
//                                Log.e(LOG_TAG, "MQTT publishString error: ", e);
//                            }
//                        }
//                    }, null);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                    BaseFragment.saveICheckLog("AWS IOT推送訊息失敗 Ex topic:" + topic + " content:" + obj.ExtendStr2 + ":" + MyPath.e(e));
//                    Log.e(LOG_TAG, "MQTT Publish error: ", e);
//                }
//                ReaderTools.Sleep(10);
//            }
//        }
//
//        private Lock lock = new ReentrantLock();
//
//        public int getNowStatus() {
//            try {
//                lock.lock();
//                return ConnectStatus;
//            } finally {
//                lock.unlock();
//            }
//        }
//
//        public void setNowStatus(int status) {
//            try {
//                lock.lock();
//                if (ConnectStatus == CONNECT_STATUS_DISCONNECT && status == CONNECT_STATUS_WAIT_DISCONNECT) {
//                    return;
//                }
//                Log.d(LOG_TAG, "MQTT setNowStatus " + ConnectStatus + " > " + status);
//                ConnectStatus = status;
//            } finally {
//                lock.unlock();
//            }
//        }
//
//        public boolean isNowStatus(int... status) {
//            try {
//                lock.lock();
//                for (int s : status) {
//                    if (ConnectStatus == s) return true;
//                }
//                return false;
//            } finally {
//                lock.unlock();
//            }
//        }
//
//        private void connect() {
//            try {
//                AWSMobileClient.getInstance().initialize(mContext, new Callback<UserStateDetails>() {
//                    @Override
//                    public void onResult(UserStateDetails result) {
//                        Log.d(LOG_TAG, "onResult: " + result.getUserState());
//                        try {
////                            String id = AWSMobileClient.getInstance().getIdentityId();
////                            Log.d(LOG_TAG, "IdentityId: " + id);
//                            final CognitoCachingCredentialsProvider credentialsProvider = new CognitoCachingCredentialsProvider(
//                                    mContext, // context
//                                    POOL_ID, // Identity Pool ID
//                                    REGION// Region
//                            );
//                            AttachPolicyRequest attachPolicyReq = new AttachPolicyRequest();
//                            attachPolicyReq.setPolicyName(POLICY_NAME); // name of your IOT AWS policy
//                            attachPolicyReq.setTarget(AWSMobileClient.getInstance().getIdentityId());
//
//                            AWSIotClient mIotAndroidClient = new AWSIotClient(AWSMobileClient.getInstance());
//                            mIotAndroidClient.setRegion(Region.getRegion("us-east-1")); // name of your IoT Region such as "us-east-1"
//                            mIotAndroidClient.attachPolicy(attachPolicyReq);
//                            try {
//                                MQTTLock.lock();
//                                mqttManager = new AWSIotMqttManager(ICheckApplication.Param_MachineCode, END_POINT);
//                                mqttManager.setAutoResubscribe(true);
//                                mqttManager.setAutoReconnect(true);
//                                mqttManager.connect(credentialsProvider, new AWSIotMqttClientStatusCallback() {
//                                    @Override
//                                    public void onStatusChanged(final AWSIotMqttClientStatus status, final Throwable throwable) {
//                                        Log.d(LOG_TAG, "MQTT連接狀態: " + status);
//                                        try {
//                                            switch (status) {
//                                                case Connecting://連線中
//                                                    break;
//                                                case Connected:
//                                                    // MQTT連接成功
//                                                    setNowStatus(CONNECT_STATUS_CONNECTED);
//                                                    subscribeToTopic();
//                                                    subscribeCmd();
//                                                    subscribeRecvCmd();
//                                                    subscribeHotel();
//                                                    switch (ICheckApplication.Param_CashModule) {
//                                                        case KioskSys.CASH_MODULE_ZEN:
//                                                            subscribeToCashModuleZen();
//                                                            break;
//                                                    }
//                                                    BaseFragment.saveICheckLog("MQTT AWS IOT 已連線成功");
//
//                                                    break;
//                                                case ConnectionLost://斷線
////                                                disconnectMQTT();
//                                                    break;
//                                                case Reconnecting:
////                                                disconnectMQTT();
//                                                    break;
//                                                default:
//                                                    break;
//                                            }
//                                        } catch (Exception e) {
//                                            e.printStackTrace();
//                                        }
//
//                                    }
//                                });
//                            } finally {
//                                MQTTLock.unlock();
//                            }
//                        } catch (final Exception e) {
//                            Log.e(LOG_TAG, "MQTT 無法連接到AWS IoT", e);
//                            disconnectMQTT();
//                        }
//                    }
//
//                    @Override
//                    public void onError(Exception e) {
//                        Log.d(LOG_TAG, "MQTT onError: ", e);
//                        disconnectMQTT();
//                    }
//                });
//            } catch (Exception e) {
//                Log.e(LOG_TAG, "MQTT 無法連接到AWS IoT2", e);
//                e.printStackTrace();
//                disconnectMQTT();
//            }
//        }
//
//        private void disconnectMQTT() {
//            try {
//                if (isNowStatus(CONNECT_STATUS_DISCONNECT, CONNECT_STATUS_NONE)) {
//                    return;
//                }
//                try {
//                    MQTTLock.lock();
//                    if (mqttManager != null) {
//                        mqttManager.disconnect();
//                    }
//                } finally {
//                    MQTTLock.unlock();
//                }
//                setNowStatus(CONNECT_STATUS_DISCONNECT);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//
//        private static final String TOPIC = "sonas/test/1";
//        private static final String HB_TOPIC = "sonas/heartbeat";
//        private static final String TOPIC_KIOSK_CMD = "sonas/kiosk/%s/action";
//        private static final String TOPIC_KIOSK_NOTIFY = "sonas/kiosk/%s/notify";
//        private static final String TOPIC_SPACERENT_KIOSK_CMD = "sonas/spacerent/kiosk/%s/action";
//        private static final String TOPIC_SPACERENT_KIOSK_NOTIFY = "sonas/spacerent/kiosk/%s/notify";
//        public static final String TOPIC_CASH_MODULE_ZEN_STAT = "sonas/zen/cm/%s/stat";
//        public static final String TOPIC_CASH_MODULE_ZEN_ACTION = "sonas/zen/cm/%s/action";
//        private static final String TOPIC_KIOSK_STAT_NOTIFY = "sonas/kiosk/%s/stat/notify";
//        private static final String TOPIC_SPACERENT_KIOSK_STAT_NOTIFY = "sonas/spacerent/kiosk/%s/stat/notify";
//        private static final String TOPIC_KIOSK_RECV = "sonas/kiosk/%s/recv";
//        private static final String TOPIC_SPACERENT_KIOSK_RECV = "sonas/spacerent/kiosk/%s/recv";
//        public static final String TOPIC_HOTEL_STAT_NOTIFY = "sonas/hotel/%s/stat/notify";
//        public static final String TOPIC_SPACERENT_HOTEL_STAT_NOTIFY = "sonas/spacerent/hotel/%s/stat/notify";
//
//        private String TEMP_TOPIC_CASH_MODULE_ZEN = null;
//
//        private void mqttPublish(String content, String topic, AWSIotMqttMessageDeliveryCallback callback) {
//            try {
//                MQTTLock.lock();
//                if (mqttManager != null) {
//                    mqttManager.publishString(content, topic, AWSIotMqttQos.QOS0, callback, null);
//                }
//            } finally {
//                MQTTLock.unlock();
//            }
//        }
//
//        private void mqttSubscribe(String topic, AWSIotMqttSubscriptionStatusCallback status_cb, AWSIotMqttNewMessageCallback msg_cb) {
//            try {
//                MQTTLock.lock();
//                if (mqttManager != null) {
//                    mqttManager.subscribeToTopic(topic, AWSIotMqttQos.QOS0, status_cb, msg_cb);
//                }
//            } finally {
//                MQTTLock.unlock();
//            }
//        }
//
//        private void publishNotify(AWSIotNotifyLog log) {
//            try {
//                JSONObject jobj = new JSONObject();
//                jobj.put("NotifyType", log.NotifyType);
//                jobj.put("ActionLevel", log.getActionLevel());
//                jobj.put("ActionType", log.getActionType());
//                jobj.put("ActionDescription", log.ActionDescription);
//
//                String t_topic = null;
//                switch (ICheckApplication.Param_ServerType) {
//                    case KioskSys.SERVER_SPACERENT:
//                        t_topic = TOPIC_SPACERENT_KIOSK_NOTIFY;
//                        break;
//                    case KioskSys.SERVER_AMAZON:
//                    default:
//                        t_topic = TOPIC_KIOSK_NOTIFY;
//                        break;
//                }
//                final String topic = String.format(t_topic, ICheckApplication.Param_MachineCode);
////                final String topic = String.format(TOPIC_KIOSK_NOTIFY, ICheckApplication.Param_MachineCode);
//                mqttPublish(jobj.toString(), topic, new AWSIotMqttMessageDeliveryCallback() {
//                    @Override
//                    public void statusChanged(MessageDeliveryStatus status, Object userData) {
//                        try {
//                            switch (status) {
//                                case Success:
//                                    break;
//                                case Fail:
//                                    setNowStatus(CONNECT_STATUS_WAIT_DISCONNECT);
//                                    break;
//                            }
////                            if(status.name())
//                            Log.d(LOG_TAG, "MQTT publishString status: " + status.name());
//                        } catch (Exception e) {
//                            Log.e(LOG_TAG, "MQTT publishString error: ", e);
//                        }
//                    }
//                });
////                mqttManager.publishString(jobj.toString(), topic, AWSIotMqttQos.QOS0, , null);
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "MQTT Publish error: ", e);
//            }
//        }
//
//        private void subscribeCmd() {
//            try {
//                String t_topic = null;
//                switch (ICheckApplication.Param_ServerType) {
//                    case KioskSys.SERVER_SPACERENT:
//                        t_topic = TOPIC_SPACERENT_KIOSK_CMD;
//                        break;
//                    case KioskSys.SERVER_AMAZON:
//                    default:
//                        t_topic = TOPIC_KIOSK_CMD;
//                        break;
//                }
//                final String topic = String.format(t_topic, ICheckApplication.Param_MachineCode);
////                final String topic = String.format(TOPIC_KIOSK_CMD, ICheckApplication.Param_MachineCode);
//                mqttSubscribe(topic,
//                        new AWSIotMqttSubscriptionStatusCallback() {
//                            @Override
//                            public void onSuccess() {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Success");
//                            }
//
//                            @Override
//                            public void onFailure(Throwable exception) {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Failure");
//                            }
//                        },
//                        new AWSIotMqttNewMessageCallback() {
//                            @Override
//                            public void onMessageArrived(final String topic, final byte[] data) {
//                                try {
//                                    String message = new String(data, "UTF-8");
//                                    JSONObject jobj = new JSONObject(message);
//                                    dealKioskJSON(jobj, mContext);
//                                    Log.d(LOG_TAG, "MQTT TOPIC_KIOSK_CMD received: " + message);
//                                } catch (Exception e) {
//                                    Log.e(LOG_TAG, "MQTT TOPIC_KIOSK_CMD encoding error: ", e);
//                                }
//                            }
//                        });
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "MQTT Subscription error: ", e);
//            }
//        }
//
//        private void subscribeHotel() {
//            try {
//                try {
//                    int hotel_id = ICheckApplication.Param_HotelID;
//                    if (hotel_id <= 0) {
//                        WriteCardTools.MsgResult mr_obj = MySQL.GetHotelID();
//                        if (mr_obj.isSuccess()) {
//                            hotel_id = (int) mr_obj.ExtraObj;
//                            ICheckApplication.Param_HotelID = hotel_id;
//                            switch (ICheckApplication.Param_ServerType) {
//                                case KioskSys.SERVER_SPACERENT:// sksbnb
//                                    break;
//                                default:
//                                    if (hotel_id <= 0) {
//                                        throw new Exception();
//                                    }
//                                    break;
//                            }
//                        }
//                    }
//                } catch (Exception e) {
//                    return;
//                }
//
//                String t_topic = null;
//                switch (ICheckApplication.Param_ServerType) {
//                    case KioskSys.SERVER_SPACERENT:
//                        t_topic = TOPIC_SPACERENT_HOTEL_STAT_NOTIFY;
//                        break;
//                    case KioskSys.SERVER_AMAZON:
//                    default:
//                        t_topic = TOPIC_HOTEL_STAT_NOTIFY;
//                        break;
//                }
//                final String topic = String.format(t_topic, String.valueOf(ICheckApplication.Param_HotelID));
//
//                mqttSubscribe(topic,
//                        new AWSIotMqttSubscriptionStatusCallback() {
//                            @Override
//                            public void onSuccess() {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Success");
//                            }
//
//                            @Override
//                            public void onFailure(Throwable exception) {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Failure");
//                            }
//                        },
//                        new AWSIotMqttNewMessageCallback() {
//                            @Override
//                            public void onMessageArrived(final String topic, final byte[] data) {
//                                try {
//                                    String message = new String(data, "UTF-8");
//                                    dealHotelNotify(message, mContext);
//                                    Log.d(LOG_TAG, "MQTT " + topic + " received: " + message);
//                                } catch (Exception e) {
//                                    Log.e(LOG_TAG, "MQTT " + topic + " encoding error: ", e);
//                                }
//                            }
//                        });
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "MQTT Subscription error: ", e);
//            }
//        }
//
//        private void subscribeRecvCmd() {
//            try {
//                String t_topic = null;
//                switch (ICheckApplication.Param_ServerType) {
//                    case KioskSys.SERVER_SPACERENT:
//                        t_topic = TOPIC_SPACERENT_KIOSK_RECV;
//                        break;
//                    case KioskSys.SERVER_AMAZON:
//                    default:
//                        t_topic = TOPIC_KIOSK_RECV;
//                        break;
//                }
//                final String topic = String.format(t_topic, ICheckApplication.Param_MachineCode);
////                final String topic = String.format(TOPIC_KIOSK_CMD, ICheckApplication.Param_MachineCode);
//                mqttSubscribe(topic,
//                        new AWSIotMqttSubscriptionStatusCallback() {
//                            @Override
//                            public void onSuccess() {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Success");
//                            }
//
//                            @Override
//                            public void onFailure(Throwable exception) {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Failure");
//                            }
//                        },
//                        new AWSIotMqttNewMessageCallback() {
//                            @Override
//                            public void onMessageArrived(final String topic, final byte[] data) {
//                                try {
//                                    String message = new String(data, "UTF-8");
//                                    JSONObject jobj = new JSONObject(message);
//                                    GCMBoxManager.dealJSON(jobj, mContext);
//                                    Log.d(LOG_TAG, "MQTT TOPIC_KIOSK_RECV received: " + message);
//                                } catch (Exception e) {
//                                    Log.e(LOG_TAG, "MQTT TOPIC_KIOSK_RECV encoding error: ", e);
//                                }
//                            }
//                        });
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "MQTT Subscription error: ", e);
//            }
//        }
//
//        private void subscribeToTopic() {
//            try {
//                mqttSubscribe(TOPIC,
//                        new AWSIotMqttSubscriptionStatusCallback() {
//                            @Override
//                            public void onSuccess() {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + TOPIC + " Success");
//                            }
//
//                            @Override
//                            public void onFailure(Throwable exception) {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + TOPIC + " Failure");
//                            }
//                        },
//                        new AWSIotMqttNewMessageCallback() {
//                            @Override
//                            public void onMessageArrived(final String topic, final byte[] data) {
//                                try {
//                                    String message = new String(data, "UTF-8");
//                                    Log.d(LOG_TAG, "MQTT Message received: " + message);
//                                } catch (UnsupportedEncodingException e) {
//                                    Log.e(LOG_TAG, "MQTT Message encoding error: ", e);
//                                }
//                            }
//                        });
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "MQTT Subscription error: ", e);
//            }
//        }
//
//        private void publishToTopic() {
//            try {
//                JSONObject jobj = new JSONObject();
//                jobj.put("Event", 100);
//                jobj.put("Msg", "Hello");
//                jobj.put("MCode", ICheckApplication.Param_MachineCode);
//
//                mqttPublish(jobj.toString(), HB_TOPIC, new AWSIotMqttMessageDeliveryCallback() {
//                    @Override
//                    public void statusChanged(MessageDeliveryStatus status, Object userData) {
//                        try {
////                            disconnectMQTT();
//                            switch (status) {
//                                case Success:
//                                    break;
//                                case Fail:
//                                    setNowStatus(CONNECT_STATUS_WAIT_DISCONNECT);
//                                    break;
//                            }
////                            if(status.name())
//                            Log.d(LOG_TAG, "MQTT publishString status: " + status.name());
//                        } catch (Exception e) {
//                            Log.e(LOG_TAG, "MQTT publishString error: ", e);
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "MQTT Publish error: ", e);
//            }
//        }
//
//        private void unsubscribeTopic() {
//            unsubscribeTopic(TOPIC);
//        }
//
//        private void unsubscribeTopic(String topic) {
//            try {
//                MQTTLock.lock();
//                mqttManager.unsubscribeTopic(topic);
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "UnSubscribe " + topic + " error: ", e);
//            } finally {
//                MQTTLock.unlock();
//            }
//        }
//
//        private void subscribeToCashModuleZen() {
//            if (TEMP_TOPIC_CASH_MODULE_ZEN != null) {
//                unsubscribeTopic(TEMP_TOPIC_CASH_MODULE_ZEN);
//                TEMP_TOPIC_CASH_MODULE_ZEN = null;
//            }
//            switch (ICheckApplication.Param_CashModule) {
//                case KioskSys.CASH_MODULE_ZEN:
//                    break;
//                default:
//                    return;
//            }
//            if (!GTools.hasStringValue(ICheckApplication.Param_ZenCashModuleMCode)) {
//                return;
//            }
//            try {
//                final String topic = String.format(TOPIC_CASH_MODULE_ZEN_STAT, ICheckApplication.Param_ZenCashModuleMCode);
//                mqttSubscribe(topic,
//                        new AWSIotMqttSubscriptionStatusCallback() {
//                            @Override
//                            public void onSuccess() {
//                                TEMP_TOPIC_CASH_MODULE_ZEN = topic;
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Success");
//                            }
//
//                            @Override
//                            public void onFailure(Throwable exception) {
//                                Log.d(LOG_TAG, "MQTT subscribeToTopic " + topic + " Failure");
//                            }
//                        },
//                        new AWSIotMqttNewMessageCallback() {
//                            @Override
//                            public void onMessageArrived(final String topic, final byte[] data) {
//                                try {
//                                    String message = new String(data, "UTF-8");
//                                    dealCashModuleZenStat(message);
//                                    Log.d(LOG_TAG, "MQTT TOPIC_CASH_MODULE_ZEN_STAT received: " + message);
//                                } catch (Exception e) {
//                                    Log.e(LOG_TAG, "MQTT TOPIC_CASH_MODULE_ZEN_STAT encoding error: ", e);
//                                }
//                            }
//                        });
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, "MQTT Subscription error: ", e);
//            }
//        }
//
//        public boolean isOver() {
//            return isOver;
//        }
//
//        public void setStop() {
//            Stop = true;
//        }
//
//        public void CheckDataNow() {
//            checkDataNow = true;
//        }
//
//        public void reSubscribeCashModuleZen() {
//            reSubscribeCashModuleZen = true;
//        }
//
//        public void addAWSIotNotifyLog(AWSIotNotifyLog obj) {
//            DataList.add(obj);
//        }
//
//        public void addPush(AWSIotPublishLog obj) {
//            try {
//                PushLock.lock();
//                PushList.add(obj);
//            } finally {
//                PushLock.unlock();
//            }
//        }
//
//    }
//
//    public static void dealKioskJSON(JSONObject c, Context ctxt) {
//        try {
//            int action = c.getInt(MQTTSys.ACTION);
//            switch (action) {
//                case MQTTSys.ACTION_KIOSK_SYNC_VIEW: {
//                    Intent it = new Intent(ViewAction.ACTION_SHOW_IOT);
//                    JSONObject d = c.getJSONObject(MQTTSys.DATA);
//                    it.putExtra(MQTTSys.DATA, d.toString());
//                    ctxt.sendBroadcast(it);
//                    break;
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
////        new Thread() {
////            @Override
////            public void run() {
////                super.run();
////            }
////        }.start();
//    }
//
//    public static synchronized void addAWSIotNotifyLog(AWSIotNotifyLog obj) {
//        try {
//            if (ICheckApplication.Param_EnableAWSIOT != 1) return;
//            if (instance != null && instance.UDThread != null) {
//                Log.d(LOG_TAG, "MQTT addAWSIotNotifyLog AWSIotNotifyLog: " + obj.ActionDescription);
//                instance.UDThread.addAWSIotNotifyLog(obj);
//            }
//        } catch (Exception e) {
//        }
//    }
//
//    public static synchronized void addPushLog(AWSIotPublishLog obj) {
//        try {
//            if (instance != null && instance.UDThread != null) {
//                instance.UDThread.addPush(obj);
//            }
//        } catch (Exception e) {
//        }
//    }
//
//    public static void dealHotelNotify(String msg, Context ctxt) {
//        try {
//            JSONObject c = new JSONObject(msg);
//            int stat = c.getInt(MQTTSys.STAT);
//            switch (stat) {
//                case MQTTSys.STAT_BOX_IP_UPDATE:
//                case MQTTSys.STAT_BOX_IP_START_UP_NOTIFY: {
//                    if (ICheckApplication.Param_AutoUpdateCloudBoxMode == 1) {
////                        if (GTools.hasStringValue(ICheckApplication.Param_CloudBoxMCode)) {
////                            String mcode = c.getString(MQTTSys.MCODE);
////                            if (ICheckApplication.Param_CloudBoxMCode.equals(mcode)) {
////                                String ip = c.getJSONObject(MQTTSys.DATA).getString(MQTTSys.IP);
////                                ICheckApplication.checkCloudBoxIPChange(ip, ctxt);
////                            }
////                        }
//                    }
//                    break;
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public static void checkDeviceStatus(DeviceStatus o) {
//        switch (o.ID) {
//            case KioskDevice.DeviceBillReceive:
////                SerialCoreManager.instance().checkConnect(SerialCoreManager.instance().DeviceBillReceiveStatus, o.ConnectStatus, 1);
////                SerialCoreManager.instance().checkConnect(SerialCoreManager.instance().DeviceBillDispenseStatus, o.ConnectStatus, 1);
//                break;
//            case KioskDevice.DeviceCRFCoinModule:
////                SerialCoreManager.instance().checkConnect(SerialCoreManager.instance().DeviceCoinReceiveStatus, o.ConnectStatus, 1);
////                SerialCoreManager.instance().checkConnect(SerialCoreManager.instance().DeviceBackOutStatus, o.ConnectStatus, 1);
//                break;
//        }
//    }
//
//    public static void dealCashModuleZenStat(String msg) {
//        try {
//            JSONObject c = new JSONObject(msg);
//            int stat = c.getInt(MQTTSys.STAT);
//            switch (stat) {
//                case MQTTSys.STAT_DEVICE_STATUS: {
//                    DeviceStatus o = new DeviceStatus();
//                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    checkDeviceStatus(o);
//                    break;
//                }
//                case MQTTSys.STAT_JCM_CST_COUNT: {
//                    JSONArray jary = c.getJSONArray(MQTTSys.DATA);
//                    int[] csts = new int[4];
//                    for (int i = 0; i < 4; i++) {
//                        csts[i] = jary.getInt(i);
//                    }
//                    SerialCoreManager.instance().checkCstCount(csts);
//                    break;
//                }
//                case MQTTSys.STAT_JCM_NOW_RECEIVE_BILL: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_CRF_NOW_RECEIVE_COIN: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_SET_JCM_CST_CURRENCY_RES: {
////                    int res = c.getJSONObject(MQTTSys.DATA).getInt(MQTTSys.RES);
//                    break;
//                }
//                case MQTTSys.STAT_SET_JCM_CST_COUNT_RES: {
////                    int res = c.getJSONObject(MQTTSys.DATA).getInt(MQTTSys.RES);
//                    break;
//                }
//                case MQTTSys.STAT_QUERY_ZEN_CM_STAT_RES: {
//                    JSONObject d_jobj = c.getJSONObject(MQTTSys.DATA);
//                    int res = d_jobj.getInt(MQTTSys.SERVICE);
//                    if (res == 1) {
//                        int money_stat = d_jobj.getInt(MQTTSys.MONEY_STAT);
//                        DeviceStatus o = new DeviceStatus();
//                        o.parseJSON(d_jobj.getJSONObject(MQTTSys.BILL_STAT));
//                        checkDeviceStatus(o);
//                        o = new DeviceStatus();
//                        o.parseJSON(d_jobj.getJSONObject(MQTTSys.COIN_STAT));
//                        checkDeviceStatus(o);
//                    }
//                    break;
//                }
//                case MQTTSys.STAT_JCM_NOW_RECEIVE_BILL_END: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_CRF_NOW_RECEIVE_COIN_END: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_JCM_NOW_BACK_BILL: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_CRF_NOW_BACK_COIN: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_JCM_NOW_BACK_BILL_END: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_CRF_NOW_BACK_COIN_END: {
////                    MoneyObj o = new MoneyObj();
////                    o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                    // 推送目前已收
//                    break;
//                }
//                case MQTTSys.STAT_CRF_ALL_STATUS: {
//                    DCS0003.CRFAllStatus o = DCS0003.parseCRFAllStatus(c.getJSONObject(MQTTSys.DATA));
//                    SerialCoreManager.instance().checkState(o);
//                    break;
//                }
//            }
//            sendOnStat(c);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public interface ZENCashModuleStatListener {
//        void onStat(JSONObject c);
//    }
//
//    // ZENCashModuleStatListener
//    private static List<ZENCashModuleStatListener> ZENCashModuleStatListenerList = new ArrayList<ZENCashModuleStatListener>();
//    private static Lock zcms_lis_lock = new ReentrantLock();
//
//    public static void setZENCashModuleStatListener(ZENCashModuleStatListener listener) {
//        try {
//            zcms_lis_lock.lock();
//            if (!ZENCashModuleStatListenerList.contains(listener)) {
//                ZENCashModuleStatListenerList.add(listener);
//            }
//        } catch (Exception e) {
//        } finally {
//            zcms_lis_lock.unlock();
//        }
//    }
//
//    public static void removeZENCashModuleStatListener(ZENCashModuleStatListener listener) {
//        try {
//            zcms_lis_lock.lock();
//            if (ZENCashModuleStatListenerList.contains(listener)) {
//                ZENCashModuleStatListenerList.remove(listener);
//            }
//        } catch (Exception e) {
//        } finally {
//            zcms_lis_lock.unlock();
//        }
//    }
//
//    public static void sendOnStat(JSONObject obj) {
//        try {
//            zcms_lis_lock.lock();
//            for (ZENCashModuleStatListener lis : ZENCashModuleStatListenerList) {
//                lis.onStat(obj);
//            }
//        } catch (Exception e) {
//        } finally {
//            zcms_lis_lock.unlock();
//        }
//    }


}
