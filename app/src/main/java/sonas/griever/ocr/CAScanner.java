package sonas.griever.ocr;

import sonas.griever.aqwi.AQWITools;

public class CAScanner {

    public static final int SCAN_TYPE_ID_CARD = 1;
    public static final int SCAN_TYPE_HEALTH_ID_CARD = 2;
    public static final int SCAN_TYPE_PASSPORT = 3;
    public static final int SCAN_TYPE_DRIVERS_LICENSE = 4;
    public static final int SCAN_TYPE_UNKNOW = 5;
    public static final int SCAN_TYPE_TAIWAN_GREEN_CARD = 6;
    public static final int SCAN_TYPE_PASS_MAINLAND_RESIDENTS_TO_TAIWAN = 7;
    public static final int SCAN_TYPE_VISA = 8;
    public static final int SCAN_TYPE_HONG_KONG_ID_CARD = 9;
    public static final int SCAN_TYPE_US_DRIVERS_LICENSE = 10;
    public static final int SCAN_TYPE_HK_TO_CN_CARD = 11;
    public static final int SCAN_TYPE_CN_ID_CARD = 12;
    public static final int SCAN_TYPE_TWID_VERIFY = 13;
    public static final int SCAN_TYPE_MACAO_ID_CARD = 14;

//	public static final int VISA = 9;

    public static String getStr(int scan_type) {
        switch (scan_type) {
            case SCAN_TYPE_ID_CARD:
                return "身分證";
            case SCAN_TYPE_HEALTH_ID_CARD:
                return "健保卡";
            case SCAN_TYPE_PASSPORT:
                return "護照";
            case SCAN_TYPE_DRIVERS_LICENSE:
                return "駕照";
            case SCAN_TYPE_TAIWAN_GREEN_CARD:
                return "居留證";
            case SCAN_TYPE_PASS_MAINLAND_RESIDENTS_TO_TAIWAN:
                return "往來台灣通行證";
            case SCAN_TYPE_HONG_KONG_ID_CARD:
                return "香港身份證";
            case CAScanner.SCAN_TYPE_MACAO_ID_CARD:
                return "澳門身份證";
            case SCAN_TYPE_US_DRIVERS_LICENSE:
                return "美國駕照";
            case SCAN_TYPE_CN_ID_CARD:
                return "中國身分證";
            default:
                return "其他證件";
        }
    }
//     public static int convAQWIScanType(int aqwi_type) {
//         switch (aqwi_type) {
//             case AQWITools.AQWIScanData.SCAN_TYPE_ID_CARD:
//                 return SCAN_TYPE_ID_CARD;
//             case AQWITools.AQWIScanData.SCAN_TYPE_HEALTH_ID_CARD:
//                 return SCAN_TYPE_HEALTH_ID_CARD;
//             case AQWITools.AQWIScanData.SCAN_TYPE_PASSPORT:
//                 return SCAN_TYPE_PASSPORT;
//             case AQWITools.AQWIScanData.SCAN_TYPE_DRIVERS_LICENSE:
//                 return SCAN_TYPE_DRIVERS_LICENSE;
//             case AQWITools.AQWIScanData.SCAN_TYPE_TAIWAN_GREEN_CARD:
//                 return SCAN_TYPE_TAIWAN_GREEN_CARD;
//             case AQWITools.AQWIScanData.SCAN_TYPE_PASS_MAINLAND_RESIDENTS_TO_TAIWAN:
//                 return SCAN_TYPE_PASS_MAINLAND_RESIDENTS_TO_TAIWAN;
//             default:
//                 return -999;
//         }
//     }

    public static int toAQWIScanType(int type) {
        switch (type) {
            case SCAN_TYPE_ID_CARD:
                return AQWITools.AQWIScanData.SCAN_TYPE_ID_CARD;
            case SCAN_TYPE_HEALTH_ID_CARD:
                return AQWITools.AQWIScanData.SCAN_TYPE_HEALTH_ID_CARD;
            case SCAN_TYPE_PASSPORT:
                return AQWITools.AQWIScanData.SCAN_TYPE_PASSPORT;
            case SCAN_TYPE_DRIVERS_LICENSE:
                return AQWITools.AQWIScanData.SCAN_TYPE_DRIVERS_LICENSE;
            case SCAN_TYPE_TAIWAN_GREEN_CARD:
                return AQWITools.AQWIScanData.SCAN_TYPE_TAIWAN_GREEN_CARD;
            case SCAN_TYPE_PASS_MAINLAND_RESIDENTS_TO_TAIWAN:
                return AQWITools.AQWIScanData.SCAN_TYPE_PASS_MAINLAND_RESIDENTS_TO_TAIWAN;
            case SCAN_TYPE_HONG_KONG_ID_CARD:
                return AQWITools.AQWIScanData.SCAN_TYPE_HONG_KONG_ID_CARD;
            case CAScanner.SCAN_TYPE_MACAO_ID_CARD:
                return AQWITools.AQWIScanData.SCAN_TYPE_MACAO_ID_CARD;
            case SCAN_TYPE_US_DRIVERS_LICENSE:
                return AQWITools.AQWIScanData.SCAN_TYPE_US_DRIVERS_LICENSE;
            case SCAN_TYPE_CN_ID_CARD:
                return AQWITools.AQWIScanData.SCAN_TYPE_CN_ID_CARD;
            default:
                return -999;
        }
    }

}
