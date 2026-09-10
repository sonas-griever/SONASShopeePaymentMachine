package sonas.griever.shopee.sys;

import sonas.griever.shopee.amain.ICheckApplication;

public class AudioParam {

    public static final String HOME_WELCOME_CHASE = "a00_0_1";
    public static final String HOME_ITEM_1 = "a00_1";
    public static final String HOME_ITEM_2 = "a00_2";
    public static final String HOME_ITEM_3 = "a00_3";
    public static final String HOME_ITEM_4 = "a00_4";
    public static final String HOME_ITEM_5 = "a00_5";
    public static final String HOME_LANGUAGE_1 = "a00_6";

    public static final String HOME_WALKIN = "a00_7";
    public static final String HOME_CHECKIN = "a00_8";
    public static final String HOME_INSERT_CARD = "a00_9";

    public static final String CHOICE_SERVICE_ITEM = "a01";// 01-請選擇服務項目
    public static final String CHOICE_BOOKING_DAYS = "a02";// 02-請輸入入住天數
    public static final String CHOICE_ROOM_TYPE = "a03";// 03-請選擇房型
    public static final String CONFIRM_BOOKING = "a04";// 04-請確認您的訂單並勾選我同意
    public static final String INPUT_BOOKING_DATA = "a05";// 05-請輸入您的行動電話和Email
    public static final String CHOICE_SCAN_TYPE = "a06";// 06-請選擇掃描證件類型
    public static final String PLACE_ON_CAPTURE_AREA = "a07";// 07-請將證件放置於掃描區域後，點選拍照
    public static final String SCANNING = "a08";// 08-掃描中
    public static final String TURN_OVER_ID_CARD_AND_CAPTURE = "a09";// 09-請將證件翻面後，點選拍照
    public static final String CHOICE_PAYMENT_TYPE = "a10";// 10-請選擇付款方式
    public static final String CHECK_IN_FINISH = "a11";// 11-Checkin完成，請領取房卡並妥善保管
    public static final String INPUT_CREDIT_CARD = "a11_1";// 11-1-請輸入信用卡付款資料
    public static final String INPUT_SMS_CODE = "a11_2";// 11-2-請輸入簡訊驗證碼
    public static final String PUT_BOOKING_MONEY = "a12";// 12-請依金額放入紙鈔和硬幣
    public static final String IS_PRINT_INVOICE = "a13";// 13-是否列印發票
    public static final String HAVE_COMPANY_TAX_ID_NUMBER = "a14";// 14-是否需要統一編號，如不需要請直接按下一步
    public static final String INVOICE_PRINTING = "a15";// 15-發票列印中，請稍候
    public static final String RECEIVE_INVOICE = "a16";// 16-請領取發票，祝您旅途愉快！
    public static final String INPUT_CHECK_IN_CODE = "a17";// 17-請輸入Check-in號碼
    public static final String PLEASE_INSERT_CARD = "a18";// 18-請插入房卡
    public static final String SERVICE_ONLY_CASH = "a19";// 19-本服務僅接受現金交易，請閱讀注意事項並勾選我同意
    public static final String INPUT_PHONE_POINT = "a20";// 20-請輸入購買的點數金額
    public static final String PUT_PHONE_MONEY = "a21";// 21-請投入顯示金額
    public static final String CONFIRM_PHONE_DETAIL = "a22";// 22-請確認明細內容
    public static final String BUY_PHONE_POINT_SUCCESS = "a23";// 23-購買成功，請取回房卡並妥善保管
    public static final String SETTING_MORNING_CALL = "a24";// 24-請設定時間與日期
    public static final String MORNING_CALL_SUCCESS = "a25";// 25-您的晨呼已設定，請取回房卡並妥善保管

    public static final String PRINTING_CARD = "a26";// 26-發卡中，請稍候
    public static final String CHECK_OUT_FINISH = "a27";// 27-退房完成，感謝您的使用，期待您再次光臨
    public static final String PATCH_SCAN_FINISH = "a28";// 28-補登完成，請取回房卡並妥善保管
    public static final String SCAN_QRCODE = "a29";// 29-請將QR-Code放置於掃描區域

    public static final String CHOOSE_CARD_COUNT = "a30";// 30-請選擇房卡數量
    public static final String PRE_CHECKIN_MORE_CARD = "a31";// 31-是否需要多領取一張房卡

    public static final String ON_DAILING = "a32";// 32-通話中請稍候
    public static final String HANG_UP = "a33";// 33-通話中斷

    public static final String CHOOSE_PRODUCT = "a34";// 34-請選擇產品
    // public static final String PLACE_ID_CARD_ON_SCAN_AREA = "a35";//
    // 35-請將證件放置於掃描區域
    public static final String PLACE_ID_CARD_ON_SCAN_AREA = "a59";// 59-請將證件緊靠掃描區左上的位置
    public static final String PLACE_PASSPORT_ON_SCAN_AREA = "a36";// 36-請將護照放置於掃描區域
    public static final String TURN_OVER_ID_CARD = "a37";// 37-請將證件翻面緊靠掃描區左上的位置
    public static final String CONFIRM_SCAN_DATA = "a38";// 38-請確認掃描資料
    public static final String SWIPE_CC_OR_INSERT_CC_OR_TAG_CC = "a39";// 39-請刷卡或插卡或感應卡片
    public static final String PURCHASE_EARLY_CI_AND_LATE_CO = "a40";// 40-加購早入住和晚退房
    public static final String PLEASE_RECEIVE_ROOM_CARD_AND_KEEP = "a41";// 41-請領取房卡並妥善保管
    public static final String CHOOSE_SEAT = "a42";// 42-請選擇座位
    public static final String CHOOSE_MEAL = "a43";// 43-請選擇餐點
    public static final String FOR_HERE_OR_TAKE_OUT = "a44";// 44-請選擇用餐類型
    public static final String INPUT_BOOKING_NO = "a45";// 45-請輸入訂單號碼
    public static final String PRINTING_ORDERLIST = "a46";// 46-列印出餐單中
    public static final String CHOOSE_GENDER = "a47";// 47-請選擇您的性別
    public static final String CHOOSE_REST_TIME = "a48";// 48-請選擇休息時數
    public static final String CONFIRM_BOOKING_AND_SIGNATURE = "a49";// 49-請確認您的訂單並簽名
    public static final String INPUT_EMAIL = "a50";// 50-請輸入您的EMail
    public static final String PROCESSING_PLEASE_WAIT = "a51";// 51-處理中，請稍候
    public static final String CONFIRM_YOUR_CONTACT_INFORMATION = "a52";// 52-請確認您的聯絡資訊
    public static final String ENTER_YOUR_CONTACT_INFORMATION = "a53";// 53-請輸入您的聯絡資訊
    public static final String CI_DETAIL_PRINT = "a54";// 54-入住明細列印中，請稍候
    public static final String PLEASE_COLLECT_CI_DETAILS = "a55";// 55-請領取入住明細

    public static final String PLEASE_ENTER_YOUR_NAME_WHEN_BOOKING = "a56";//
    public static final String PLEASE_INPUT_LAST_3_DIGITS_OF_MOBILE_NUMBER = "a57";//
    public static final String PLEASE_SELECT_VERIFICATION_METHOD = "a58";//
    public static final String PLEASE_PLEASE_PROCEED_TO_THE_COUNTER_FOR_CO = "a60";// 60-請洽大廳櫃辦理退房手續謝謝

    public static final String PLACE_PASSPORT_ON_SCAN_AREA_DIRECT = "a61";// 61-請將護照放入並推到最底
    public static final String PLACE_ID_CARD_ON_SCAN_AREA_DIRECT = "a62";// 62-請將證件放入並推到最底
    public static final String TURN_OVER_ID_CARD_DIRECT = "a63";// 63-請將證件翻面,放入並推到最底


    public static String getAudioLocal(String audio, String custom_lang) {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_ZH:
            case ICheckApplication.LANGUAGE_CN:
                return audio;
            case ICheckApplication.LANGUAGE_JP:
                return audio + "_jp";
            case ICheckApplication.LANGUAGE_KR:
                return audio + "_kr";
            default:
                if (ICheckApplication.NowLanguage > 4) {
                    return audio + "_" + custom_lang;
                } else {
                    return audio + "_en";
                }
        }
    }

    public static String getText(String audio) {
        switch (audio) {
            case CHOICE_SERVICE_ITEM:
                return "請選擇服務項目";
            case CHOICE_BOOKING_DAYS:
                return "請輸入入住天數";
            case CHOICE_ROOM_TYPE:
                return "請選擇房型";
            case CONFIRM_BOOKING:
                return "請確認您的訂單並勾選我同意";
            case INPUT_BOOKING_DATA:
                return "請輸入您的行動電話和Email";
            case CHOICE_SCAN_TYPE:
                return "請選擇掃描證件類型";
            case PLACE_ON_CAPTURE_AREA:
                return "請將證件放置於掃描區域後，點選拍照";
            case SCANNING:
                return "掃描中";
            case TURN_OVER_ID_CARD_AND_CAPTURE:
                return "請將證件翻面後，點選拍照";
            case CHOICE_PAYMENT_TYPE:
                return "請選擇付款方式";
            case CHECK_IN_FINISH:
                return "Checkin完成，請領取房卡並妥善保管";
            case INPUT_CREDIT_CARD:
                return "請輸入信用卡付款資料";
            case INPUT_SMS_CODE:
                return "請輸入簡訊驗證碼";
            case PUT_BOOKING_MONEY:
                return "請依金額放入紙鈔和硬幣";
            case IS_PRINT_INVOICE:
                return "是否列印發票";
            case HAVE_COMPANY_TAX_ID_NUMBER:
                return "是否需要統一編號，如不需要請直接按下一步";
            case INVOICE_PRINTING:
                return "發票列印中，請稍候";
            case RECEIVE_INVOICE:
                return "請領取發票，祝您旅途愉快！";
            case INPUT_CHECK_IN_CODE:
                return "請輸入Check-in號碼";
            case PLEASE_INSERT_CARD:
                return "請插入房卡";
            case SERVICE_ONLY_CASH:
                return "本服務僅接受現金交易，請閱讀注意事項並勾選我同意";
            case INPUT_PHONE_POINT:
                return "請輸入購買的點數金額";
            case PUT_PHONE_MONEY:
                return "請投入顯示金額";
            case CONFIRM_PHONE_DETAIL:
                return "請確認明細內容";
            case BUY_PHONE_POINT_SUCCESS:
                return "購買成功，請取回房卡並妥善保管";
            case SETTING_MORNING_CALL:
                return "請設定時間與日期";
            case MORNING_CALL_SUCCESS:
                return "您的晨呼已設定，請取回房卡並妥善保管";
            case PRINTING_CARD:
                return "發卡中，請稍候";
            case CHECK_OUT_FINISH:
                return "退房完成，感謝您的使用，期待您再次光臨";
            case PATCH_SCAN_FINISH:
                return "補登完成，請取回房卡並妥善保管";
            case SCAN_QRCODE:
                return "請將QR-Code放置於掃描區域";
            case CHOOSE_CARD_COUNT:
                return "請選擇房卡數量";
            case PRE_CHECKIN_MORE_CARD:
                return "是否需要多領取一張房卡";
            case ON_DAILING:
                return "通話中請稍候";
            case HANG_UP:
                return "通話中斷";
            case CHOOSE_PRODUCT:
                return "請選擇產品";
            case PLACE_ID_CARD_ON_SCAN_AREA:
                return "請將證件緊靠掃描區左上的位置";
            case PLACE_PASSPORT_ON_SCAN_AREA:
                return "請將護照放置於掃描區域";
            case TURN_OVER_ID_CARD:
                return "請將證件翻面緊靠掃描區左上的位置";
            case CONFIRM_SCAN_DATA:
                return "請確認掃描資料";
            case SWIPE_CC_OR_INSERT_CC_OR_TAG_CC:
                return "請刷卡或插卡或感應卡片";
            case PURCHASE_EARLY_CI_AND_LATE_CO:
                return "加購早入住和晚退房";
            case PLEASE_RECEIVE_ROOM_CARD_AND_KEEP:
                return "請領取房卡並妥善保管";
            case CHOOSE_SEAT:
                return "請選擇座位";
            case CHOOSE_MEAL:
                return "請選擇餐點";
            case FOR_HERE_OR_TAKE_OUT:
                return "請選擇用餐類型";
            case INPUT_BOOKING_NO:
                return "請輸入訂單號碼";
            case PRINTING_ORDERLIST:
                return "列印出餐單中";
            case CHOOSE_GENDER:
                return "請選擇您的性別";
            case CHOOSE_REST_TIME:
                return "請選擇休息時數";
            case CONFIRM_BOOKING_AND_SIGNATURE:
                return "請確認您的訂單並簽名";
            case INPUT_EMAIL:
                return "請輸入您的EMail";
            case PROCESSING_PLEASE_WAIT:
                return "處理中，請稍候";
            case CONFIRM_YOUR_CONTACT_INFORMATION:
                return "請確認您的聯絡資訊";
            case ENTER_YOUR_CONTACT_INFORMATION:
                return "請輸入您的聯絡資訊";
            case CI_DETAIL_PRINT:
                return "入住明細列印中，請稍候";
            case PLEASE_COLLECT_CI_DETAILS:
                return "請領取入住明細";
            case PLEASE_ENTER_YOUR_NAME_WHEN_BOOKING:
                return "請輸入您訂房時的姓名";
            case PLEASE_INPUT_LAST_3_DIGITS_OF_MOBILE_NUMBER:
                return "請輸入手機後三碼";
            case PLEASE_SELECT_VERIFICATION_METHOD:
                return "請選擇驗證類型";
            case PLEASE_PLEASE_PROCEED_TO_THE_COUNTER_FOR_CO:
                return "請洽大廳櫃辦理退房手續";
            default:
                return null;
        }
    }
}
