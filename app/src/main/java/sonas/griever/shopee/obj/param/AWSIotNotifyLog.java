package sonas.griever.shopee.obj.param;


import sonas.griever.shopee.core.AwsIotMqttService;

public class AWSIotNotifyLog {

    public static final int ACTION_LEVEL_LOW = 0;
    public static final int ACTION_LEVEL_MEDIUM = 1;
    public static final int ACTION_LEVEL_HIGH = 2;

    public static final int ACTION_LEVEL_TYPE_CLOUD_BOX = 0;//
    public static final int ACTION_LEVEL_TYPE_KIOSK = 1;//
    public static final int ACTION_LEVEL_TYPE_USER = 2;//
    public static final int ACTION_LEVEL_TYPE_CASH_BOX = 3;//


    public int NotifyType;
    public int ActionLevel;
    public int ActionType;
    public String ActionDescription;
    public String ActionDescriptionEN;

    public AWSIotNotifyLog() {
    }


    public AWSIotNotifyLog(int notify, int level, int type, String desc) {
        NotifyType = notify;
        ActionLevel = level;
        ActionType = type;
        ActionDescription = desc;
    }

    public String getActionType() {
        switch (ActionType) {
            case ACTION_LEVEL_TYPE_CASH_BOX:
                return "Cash Box";
            case ACTION_LEVEL_TYPE_USER:
                return "User";
            case ACTION_LEVEL_TYPE_KIOSK:
                return "Kiosk";
            case ACTION_LEVEL_TYPE_CLOUD_BOX:
            default:
                return "Cloud Box";
        }
    }

    public String getActionLevel() {
        switch (ActionLevel) {
            case ACTION_LEVEL_MEDIUM:
                return "Medium";
            case ACTION_LEVEL_HIGH:
                return "High";
            case ACTION_LEVEL_LOW:
            default:
                return "Low";
        }
    }

    public static void addUserLowNotify(String desc) {
        addUserNotify(AWSIotNotifyLog.ACTION_LEVEL_LOW, desc);
    }

    public static void addUserMediumNotify(String desc) {
        addUserNotify(AWSIotNotifyLog.ACTION_LEVEL_MEDIUM, desc);
    }

    public static void addUserHighNotify(String desc) {
        addUserNotify(AWSIotNotifyLog.ACTION_LEVEL_HIGH, desc);
    }

    public static void addUserNotify(int level, String desc) {
        AwsIotMqttService.addAWSIotNotifyLog(new AWSIotNotifyLog(0, level
                , AWSIotNotifyLog.ACTION_LEVEL_TYPE_USER, desc));
    }


    public static void addKioskLowNotify(String desc) {
        addKioskNotify(AWSIotNotifyLog.ACTION_LEVEL_LOW, desc);
    }

    public static void addKioskMediumNotify(String desc) {
        addKioskNotify(AWSIotNotifyLog.ACTION_LEVEL_MEDIUM, desc);
    }

    public static void addKioskHighNotify(String desc) {
        addKioskNotify(AWSIotNotifyLog.ACTION_LEVEL_HIGH, desc);
    }

    public static void addKioskNotify(int level, String desc) {
        AwsIotMqttService.addAWSIotNotifyLog(new AWSIotNotifyLog(0, level, AWSIotNotifyLog.ACTION_LEVEL_TYPE_KIOSK, desc));
    }


}
