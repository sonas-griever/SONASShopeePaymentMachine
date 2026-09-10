package sonas.griever.shopee.sys;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.soyal.standard.obj.KioskSys;

public class MLangPack {

    public static String getParamsManage() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "參數管理";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Params Manage";
        }
    }

    public static String getBack() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "返回";
            case ICheckApplication.LANGUAGE_JP:
                return "戻る";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Back";
        }
    }

    public static String getPrintTest() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "列印\n測試";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Printer\nTesting";
        }
    }

    public static String getRoomKeyTest() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "離線\n發卡";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Room\nKey Test";
        }
    }

    public static String getIDScanTest() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "掃描證件\n測試";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "ID Scan\nTest";
        }
    }

    public static String getBodyTpTest() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "體溫\n測試";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Body Tp\nTest";
        }
    }

    public static String getCoinDeposit() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "補充硬幣";
            case ICheckApplication.LANGUAGE_JP:
                return "硬貨補充";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Coin Deposit";
        }
    }

    public static String getCoinDispense() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退出硬幣";
            case ICheckApplication.LANGUAGE_JP:
                return "硬貨払出";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Coin Dispense";
        }
    }

    public static String getCoinModuleReboot() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "零錢模組\n功能";
            case ICheckApplication.LANGUAGE_JP:
                return "コインモジュール・リブート";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Coin Module Reboot";
        }
    }

    public static String getBillDispenseCstSetting() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "找鈔錢箱\n設定";
            case ICheckApplication.LANGUAGE_JP:
                return "紙幣銭箱\n設定";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill Dispense\nCst Setting";
        }
    }

    public static String getMainBillDispenseCstSetting() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "循環錢箱\n設定";
            case ICheckApplication.LANGUAGE_JP:
                return "循環銭箱\n設定";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main Bill Dispense\nCst Setting";
        }
    }

    public static String getInitShopee() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "蝦皮設備\n初始化";
            case ICheckApplication.LANGUAGE_JP:
                return "蝦皮設備\n初始化";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Shopee\nInit";
        }
    }

    public static String getDeviceSettings() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "機台設定";
            case ICheckApplication.LANGUAGE_JP:
                return "自動精算機設定";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Device Settings";
        }
    }

    public static String getNotifySetting() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "通知設定";
            case ICheckApplication.LANGUAGE_JP:
                return "お知らせ設定";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Notify Setting";
        }
    }

    public static String getPrintPaperLength() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "熱感機紙張長度";
            case ICheckApplication.LANGUAGE_JP:
                return "用紙長さ";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Print Paper Length";
        }
    }

    public static String getAlarmBillReceiverAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "找鈔錢箱缺鈔通知數量";
            case ICheckApplication.LANGUAGE_JP:
                return "紙幣回収アラート";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Alarm Bill Receiver Amount";
        }
    }

    public static String getCashSetting() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "現金設定";
            case ICheckApplication.LANGUAGE_JP:
                return "現金設定";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Cash Setting";
        }
    }

    public static String getPrintPaperUsed() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "熱感機紙張使用長度";
            case ICheckApplication.LANGUAGE_JP:
                return "用紙使用された長さ";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Print Paper Used";
        }
    }


    public static String getBill100() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "100元";
            case ICheckApplication.LANGUAGE_JP:
                return "100円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill 100";
        }
    }

    public static String getBill500() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "500元";
            case ICheckApplication.LANGUAGE_JP:
                return "500円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill 500";
        }
    }

    public static String getBill1000() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "1000元";
            case ICheckApplication.LANGUAGE_JP:
                return "1000円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill 1000";
        }
    }

    public static String getBill2000() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "2000元";
            case ICheckApplication.LANGUAGE_JP:
                return "2000円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill 2000";
        }
    }

    public static String getBill5000() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "5000元";
            case ICheckApplication.LANGUAGE_JP:
                return "5000円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill 5000";
        }
    }

    public static String getBill10000() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "10000元";
            case ICheckApplication.LANGUAGE_JP:
                return "10000円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill 10000";
        }
    }

    public static String getScreenOrientation() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "螢幕翻轉";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱1";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "1st Cassette";
        }
    }

    public static String get1stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱1";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱1";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "1st Cassette";
        }
    }

    public static String get1stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱1庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱1在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "1st Cst Amount";
        }
    }

    public static String get2stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱2";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱2";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "2st Cassette";
        }
    }

    public static String get2stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱2庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱2在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "2st Cst Amount";
        }
    }

    public static String get3stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱3";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱3";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "3st Cassette";
        }
    }

    public static String get3stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱3庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱3在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "3st Cst Amount";
        }
    }

    public static String get4stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱4";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱4";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "4st Cassette";
        }
    }

    public static String get4stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "錢箱4庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "銭箱4在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "4st Cst Amount";
        }
    }

    public static String getMain1stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱1";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱1";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 1st Cassette";
        }
    }

    public static String getMain1stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱1庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱1在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 1st Cst Amount";
        }
    }

    public static String getMain2stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱2";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱2";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 2st Cassette";
        }
    }

    public static String getMain2stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱2庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱2在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 2st Cst Amount";
        }
    }

    public static String getMain3stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱3";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱3";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 3st Cassette";
        }
    }

    public static String getMain3stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱3庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱3在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 3st Cst Amount";
        }
    }

    public static String getMain4stCassette() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱4";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱4";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 4st Cassette";
        }
    }

    public static String getMain4stCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "主錢箱4庫存";
            case ICheckApplication.LANGUAGE_JP:
                return "主銭箱4在庫";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Main 4st Cst Amount";
        }
    }



    public static String getHopperA() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperA(" + getCRFHopperValue(0) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパA（" + getCRFHopperValue(0) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperA(" + getCRFHopperValue(0) + ")";
        }
    }

    public static String getHopperAValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(0) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(0) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(0) + "";
        }
    }

    public static String getHopperB() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperB(" + getCRFHopperValue(1) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパB（" + getCRFHopperValue(1) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperB(" + getCRFHopperValue(1) + ")";
        }
    }

    public static String getHopperBValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(1) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(1) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(1) + "";
        }
    }

    public static String getHopperC() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperC(" + getCRFHopperValue(2) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパC（" + getCRFHopperValue(2) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperC(" + getCRFHopperValue(2) + ")";
        }
    }

    public static String getHopperCValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(2) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(2) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(2) + "";
        }
    }

    public static String getHopperD() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperD(" + getCRFHopperValue(3) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパD（" + getCRFHopperValue(3) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperD(" + getCRFHopperValue(3) + ")";
        }
    }

    public static String getHopperDValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(3) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(3) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(3) + "";
        }
    }

    public static String getHopperE() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperE(" + getCRFHopperValue(4) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパE（" + getCRFHopperValue(4) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperE(" + getCRFHopperValue(4) + ")";
        }
    }

    public static String getHopperEValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(4) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(4) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(4) + "";
        }
    }

    public static String getHopperF() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperF(" + getCRFHopperValue(5) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパF（" + getCRFHopperValue(5) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperF(" + getCRFHopperValue(5) + ")";
        }
    }

    public static String getHopperFValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(5) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(5) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(5) + "";
        }
    }

    public static String getHopperG() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperG(" + getCRFHopperValue(6) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパG（" + getCRFHopperValue(6) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperG(" + getCRFHopperValue(6) + ")";
        }
    }

    public static String getHopperGValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(6) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(6) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(6) + "";
        }
    }

    public static String getHopperH() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "HopperH(" + getCRFHopperValue(7) + "元)";
            case ICheckApplication.LANGUAGE_JP:
                return "ホッパH（" + getCRFHopperValue(7) + "円）";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "HopperH(" + getCRFHopperValue(7) + ")";
        }
    }

    public static String getHopperHValue() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return getCRFHopperValue(7) + "元";
            case ICheckApplication.LANGUAGE_JP:
                return getCRFHopperValue(7) + "円";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return getCRFHopperValue(7) + "";
        }
    }

    public static int getCRFHopperValue(int hopper) {
        switch (ICheckApplication.Param_CRFHopperMode) {
            case KioskSys.CRF_HOPPER_MODE_MODE1:
                return KioskSys.CRF_HOPPER_SETTINGS_MODE1[hopper];
            case KioskSys.CRF_HOPPER_MODE_DEFAULT:
            default:
                return KioskSys.CRF_HOPPER_SETTINGS_DEFAULT[hopper];
        }
    }

    public static String getCashInfoPassword() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "補給資訊密碼";
            case ICheckApplication.LANGUAGE_JP:
                return "補給データパスワード";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Supervisor Password";
        }
    }

    public static String getALL() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "全部";
            case ICheckApplication.LANGUAGE_JP:
                return "全部";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "ALL";
        }
    }

    public static String getConfirm() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "確認";
            case ICheckApplication.LANGUAGE_JP:
                return "確認";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Confirm";
        }
    }

    public static String getCancel() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "取消";
            case ICheckApplication.LANGUAGE_JP:
                return "キャンセル";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Cancel";
        }
    }

    public static String getCoinModuleRebootMode() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "零錢模組功能";
            case ICheckApplication.LANGUAGE_JP:
                return "コインモジュール・リブートモード";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Coin Module Reboot Mode";
        }
    }

    public static String getNoWorkingMode() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "No Working Mode";
            case ICheckApplication.LANGUAGE_JP:
                return "ノンワーキング・モード";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "No Working Mode";
        }
    }

    public static String getRejectingMode() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "Rejecting Mode";
            case ICheckApplication.LANGUAGE_JP:
                return "リジェクトモード";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Rejecting Mode";
        }
    }

    public static String getCollectingMode() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "Collecting Mode";
            case ICheckApplication.LANGUAGE_JP:
                return "コレクトモード";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Collecting Mode";
        }
    }

    public static String getMachineNo() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "機台編號";
            case ICheckApplication.LANGUAGE_JP:
                return "自動精算機番号";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Machine No.";
        }
    }

    public static String getAQWIServerIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "AQWI Server IP";
            case ICheckApplication.LANGUAGE_JP:
                return "AQWIサーバーIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "AQWI Server IP";
        }
    }

    public static String getPMSServerIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "PMS Server IP";
            case ICheckApplication.LANGUAGE_JP:
                return "PMSサーバーIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "PMS Server IP";
        }
    }

    public static String getAQServerIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "AQ Server IP";
            case ICheckApplication.LANGUAGE_JP:
                return "AQサーバーIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "AQ Server IP";
        }
    }

    public static String getCloudBOXIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "Cloud BOX IP";
            case ICheckApplication.LANGUAGE_JP:
                return "クラウドボックスIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Cloud BOX IP";
        }
    }

    public static String getCITime() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "C/I Time";
            case ICheckApplication.LANGUAGE_JP:
                return "チェックイン時間";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "C/I Time";
        }
    }

    public static String getCOTime() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "C/O Time";
            case ICheckApplication.LANGUAGE_JP:
                return "チェックアウト時間";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "C/O Time";
        }
    }

    public static String getCardValidTime() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡片有效時間";
            case ICheckApplication.LANGUAGE_JP:
                return "カード有効期間";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Card Valid Time";
        }
    }

    public static String getBillDispenserIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "找鈔機IP";
            case ICheckApplication.LANGUAGE_JP:
                return "紙幣払出機IP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill Dispenser IP";
        }
    }

    public static String getCRFHopperMode() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "CRF Hopper模式";
            case ICheckApplication.LANGUAGE_JP:
                return "CRF Hopper Mode";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "CRF Hopper";
        }
    }

    public static String getCreditCardModuleIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "信用卡模組IP";
            case ICheckApplication.LANGUAGE_JP:
                return "クレジットカードモジュール・IP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Credit Card Module IP";
        }
    }

    public static String getCreditCardModulePort() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "信用卡模組Port";
            case ICheckApplication.LANGUAGE_JP:
                return "クレジットカードモジュール・ポート";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Credit Card Module Port";
        }
    }

    public static String getIssueCardMode() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "發卡模式";
            case ICheckApplication.LANGUAGE_JP:
                return "カード発行モード";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Issue Card Mode";
        }
    }

    public static String getCardModuleIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡片模組IP";
            case ICheckApplication.LANGUAGE_JP:
                return "カードモジュールIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Card Module IP";
        }
    }

    public static String getCardModulePort() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡片模組Port";
            case ICheckApplication.LANGUAGE_JP:
                return "カードモジュール・ポート";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Card Module Port";
        }
    }

    public static String getPrinterIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "熱感機IP";
            case ICheckApplication.LANGUAGE_JP:
                return "プリンターIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Printer IP";
        }
    }


    public static String getScannerIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "掃描機IP";
            case ICheckApplication.LANGUAGE_JP:
                return "スキャンIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Scanner IP";
        }
    }

    public static String getAudioEnable() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "語音功能";
            case ICheckApplication.LANGUAGE_JP:
                return "音声功能";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Audio Enable";
        }
    }

    public static String getAudioVolume() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "語音音量";
            case ICheckApplication.LANGUAGE_JP:
                return "音声調整";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Audio Volume";
        }
    }

    public static String getBillReceiverIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "收鈔機IP";
            case ICheckApplication.LANGUAGE_JP:
                return "紙幣回収機IP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Bill Receiver IP";
        }
    }

    public static String getCoinModuleIP() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "零錢模組IP";
            case ICheckApplication.LANGUAGE_JP:
                return "硬貨モジュールIP";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Coin Module IP";
        }
    }

    public static String getAlarmBillDispenserCstAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "找鈔機錢箱通知數量";
            case ICheckApplication.LANGUAGE_JP:
                return "紙幣払出アラート";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Alarm Bill Dispenser Cst Amount";
        }
    }

    public static String getRobotModuleNo() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "Robot Module No";
            case ICheckApplication.LANGUAGE_JP:
                return "ロボット・モジュールNo.";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Robot Module No";
        }
    }

    public static String getOpenAccount() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "開帳";
            case ICheckApplication.LANGUAGE_JP:
                return "開帳";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Service On";
        }
    }

    public static String getCloseAccount() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳";
            case ICheckApplication.LANGUAGE_JP:
                return "關帳";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Service Off";
        }
    }

    public static String getRePrintOpenAccount() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "重印\n開帳項目";
            // case ICheckApplication.LANGUAGE_JP:
            // return "開帳";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Reprint Service On Summary";
        }
    }

    public static String getRePrintCloseAccount() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "重印\n關帳項目";
            // case ICheckApplication.LANGUAGE_JP:
            // return "關帳";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Reprint Service Off Summary";
        }
    }

    public static String getRandomAccount() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "隨機產生\n帳務";
            case ICheckApplication.LANGUAGE_JP:
                return "隨機產生\n帳務";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Random Account";
        }
    }

    public static String getCoinModuleClearOverFlowBoxCounts() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "清除零錢\n溢出數量";
            case ICheckApplication.LANGUAGE_JP:
                return "オーバーフロー・クリア";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Overflow clear";
        }
    }

    public static String getAlarmBackCoin1() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "1元缺幣通知數量";
            case ICheckApplication.LANGUAGE_JP:
                return "1元缺幣通知數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "1 dollar low level";
        }
    }

    public static String getAlarmBackCoin5() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "5元缺幣通知數量";
            case ICheckApplication.LANGUAGE_JP:
                return "5元缺幣通知數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "5 dollar low level";
        }
    }

    public static String getReceiveCoin1() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "1元收取數量";
            case ICheckApplication.LANGUAGE_JP:
                return "1元收取數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "1 Coin Amount";
        }
    }

    public static String getReceiveCoin5() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "5元收取數量";
            case ICheckApplication.LANGUAGE_JP:
                return "5元收取數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "5 Coin Amount";
        }
    }

    public static String getReceiveCoin10() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "10元收取數量";
            case ICheckApplication.LANGUAGE_JP:
                return "10元收取數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "10 Coin Amount";
        }
    }

    public static String getReceiveCoin50() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "50元收取數量";
            case ICheckApplication.LANGUAGE_JP:
                return "50元收取數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "50 Coin Amount";
        }
    }

    public static String getBackCoinModule1() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退幣機模組1";
            case ICheckApplication.LANGUAGE_JP:
                return "退幣機模組1";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Dispense Coin Module 1";
        }
    }

    public static String getBackCoinModule2() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退幣機模組2";
            case ICheckApplication.LANGUAGE_JP:
                return "退幣機模組2";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Dispense Coin Module 2";
        }
    }

    public static String getM117DispenseCoinCompose() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退幣機組合";
            case ICheckApplication.LANGUAGE_JP:
                return "退幣機組合";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "Dispense Coin Compose";
        }
    }

    public static String getBackCoin1() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "1元退幣機數量";
            case ICheckApplication.LANGUAGE_JP:
                return "1元退幣機數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "1 Coin Stock";
        }
    }

    public static String getBackCoin5() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "5元退幣機數量";
            case ICheckApplication.LANGUAGE_JP:
                return "5元退幣機數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "5 Coin Stock";
        }
    }

    public static String getBackCoin10() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "10元退幣機數量";
            case ICheckApplication.LANGUAGE_JP:
                return "10元退幣機數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "10 Coin Stock";
        }
    }

    public static String getBackCoin50() {
        switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_CN:
            // return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "50元退幣機數量";
            case ICheckApplication.LANGUAGE_JP:
                return "50元退幣機數量";
            // case ICheckApplication.LANGUAGE_KR:
            // return "";
            default:
                return "50 Coin Stock";
        }
    }

    public static String getBillDispense() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退出鈔票";
            default:
                return "Bill Dispense";
        }
    }

    public static String getBillPatch() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "補充鈔票";
            default:
                return "Bill Add";
        }
    }

    public static String getBillDispenseMethod() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "鈔票相關";
            default:
                return "Bill Method";
        }
    }

    public static String getInitCardOutModule() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "初始化發卡機";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Reset Key Card Dispensor";
        }
    }

    public static String getStoreCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡片補給";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Replenish\nKey Cards";
        }
    }

    public static String getStoreCardTitle() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡片補給";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Key Card Complementary";
        }
    }

    public static String getDispenseCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡片退出";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Dispense\nKey Cards";
        }
    }

    public static String getDispensingCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡片退出";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Dispensing Key Cards";
        }
    }

    public static String getDispenseCardAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退出張數";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Dispense Amount";
        }
    }

    public static String getDispensingCardAmount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退出張數";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Dispensing Amount";
        }
    }

    public static String getPreIssueCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "预先制卡";
            case ICheckApplication.LANGUAGE_ZH:
                return "預先製卡";
            case ICheckApplication.LANGUAGE_JP:
                return "事前発行のカード";
            case ICheckApplication.LANGUAGE_KR:
                return "사전 발행 카드";
            default:
                return "Pre-issued card";
        }
    }

    public static String getMultiCI() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "批次入住";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Multi C/I";
        }
    }

    public static String getPay() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "協助繳費";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Pay by room no.";
        }
    }

    public static String getOtherCIMethod() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "入住相關";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "C/I Related";
        }
    }

    public static String getScanCloudCIQRCode() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "请扫描领房卡QR-Code入住";
            case ICheckApplication.LANGUAGE_ZH:
                return "請掃描領房卡QR-Code入住";
            case ICheckApplication.LANGUAGE_JP:
                return "QRコードをスキャンしてチェックインしてください";
            case ICheckApplication.LANGUAGE_KR:
                return "체크인하려면 QR 코드를 스캔하세요.";
            default:
                return "Please scan the QR-Code to check in";
        }
    }

    public static String getShift4TransObjQuery() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "金流查詢";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Query Payment";
        }
    }

    public static String getKioskAccountStatus() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "機台帳務狀態";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Kiosk's status";
        }
    }

    public static String getLogin() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "输入帐密";
            case ICheckApplication.LANGUAGE_ZH:
                return "輸入帳密";
            case ICheckApplication.LANGUAGE_JP:
                return "Account and Password";
            case ICheckApplication.LANGUAGE_KR:
                return "Account and Password";
            default:
                return "Account and Password";
        }
    }

    public static String getAccount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "帐号";
            case ICheckApplication.LANGUAGE_ZH:
                return "帳號";
            case ICheckApplication.LANGUAGE_JP:
                return "Account";
            case ICheckApplication.LANGUAGE_KR:
                return "Account";
            default:
                return "Account";
        }
    }

    public static String getPassword() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "密码";
            case ICheckApplication.LANGUAGE_ZH:
                return "密碼";
            case ICheckApplication.LANGUAGE_JP:
                return "パスワード";
            case ICheckApplication.LANGUAGE_KR:
                return "Password";
            default:
                return "Password";
        }
    }

    public static String getPatchNotify() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "补给资讯";
            case ICheckApplication.LANGUAGE_ZH:
                return "補給資訊";
            case ICheckApplication.LANGUAGE_JP:
                return "Kiosk info";
            case ICheckApplication.LANGUAGE_KR:
                return "Kiosk info";
            default:
                return "Kiosk info";
        }
    }

    public static String getKioskSetting() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "机台设定";
            case ICheckApplication.LANGUAGE_ZH:
                return "機台設定";
            case ICheckApplication.LANGUAGE_JP:
                return "Kiosk Settings";
            case ICheckApplication.LANGUAGE_KR:
                return "Kiosk Settings";
            default:
                return "Kiosk Settings";
        }
    }

    public static String getOpenAccountPrintTitle() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "开帐总表列印";
            case ICheckApplication.LANGUAGE_ZH:
                return "開帳總表列印";
            case ICheckApplication.LANGUAGE_JP:
                return "Printing Service On Summary and Details";
            case ICheckApplication.LANGUAGE_KR:
                return "Printing Service On Summary and Details";
            default:
                return "Printing Service On Summary and Details";
        }
    }

    public static String getCloseAccountPrintTitle() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "关帐总表列印";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳總表列印";
            case ICheckApplication.LANGUAGE_JP:
                return "Printing Service Off Summary and Details";
            case ICheckApplication.LANGUAGE_KR:
                return "Printing Service Off Summary and Details";
            default:
                return "Printing Service Off Summary and Details";
        }
    }

    public static String getPrintFail() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "列印失败，请确认热感机后再试";
            case ICheckApplication.LANGUAGE_ZH:
                return "列印失敗，請確認熱感機後再試";
            case ICheckApplication.LANGUAGE_JP:
                return "Failed to print.Please check the printer and try again.";
            case ICheckApplication.LANGUAGE_KR:
                return "Failed to print.Please check the printer and try again.";
            default:
                return "Failed to print.Please check the printer and try again.";
        }
    }

    public static String getTakeOpenAccountReceipt() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "请领取开帐总表";
            case ICheckApplication.LANGUAGE_ZH:
                return "請領取開帳總表";
            case ICheckApplication.LANGUAGE_JP:
                return "Please get the receipt";
            case ICheckApplication.LANGUAGE_KR:
                return "Please get the receipt";
            default:
                return "Please get the receipt";
        }
    }

    public static String getTakeCloseAccountReceipt() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "请领取关帐总表";
            case ICheckApplication.LANGUAGE_ZH:
                return "請領取關帳總表";
            case ICheckApplication.LANGUAGE_JP:
                return "Please get the receipt";
            case ICheckApplication.LANGUAGE_KR:
                return "Please get the receipt";
            default:
                return "Please get the receipt";
        }
    }

    public static String getPrinted() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "已列印";
            case ICheckApplication.LANGUAGE_ZH:
                return "已列印";
            case ICheckApplication.LANGUAGE_JP:
                return "Printed";
            case ICheckApplication.LANGUAGE_KR:
                return "Printed";
            default:
                return "Printed";
        }
    }

    public static String getWaitPrint() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "等待列印";
            case ICheckApplication.LANGUAGE_ZH:
                return "等待列印";
            case ICheckApplication.LANGUAGE_JP:
                return "Waiting";
            case ICheckApplication.LANGUAGE_KR:
                return "Waiting";
            default:
                return "Waiting";
        }
    }

    public static String getCCSettleReceipt() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "信用卡结帐单";
            case ICheckApplication.LANGUAGE_ZH:
                return "信用卡結帳單";
            case ICheckApplication.LANGUAGE_JP:
                return "Credit Card Settle Receipt";
            case ICheckApplication.LANGUAGE_KR:
                return "Credit Card Settle Receipt";
            default:
                return "Credit Card Settle Receipt";
        }
    }

    public static String getTotalReceipt() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "关帐单";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳單";
            case ICheckApplication.LANGUAGE_JP:
                return "Summary Only";
            case ICheckApplication.LANGUAGE_KR:
                return "Summary Only";
            default:
                return "Summary Only";
        }
    }

    public static String getDetailReceipt() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "明细单";
            case ICheckApplication.LANGUAGE_ZH:
                return "明細單";
            case ICheckApplication.LANGUAGE_JP:
                return "Detail Receipt";
            case ICheckApplication.LANGUAGE_KR:
                return "Detail Receipt";
            default:
                return "Detail Receipt";
        }
    }

    public static String getTotalAndDetailReceipt() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "关帐单和明细单";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳單和明細單";
            case ICheckApplication.LANGUAGE_JP:
                return "Summary and Details";
            case ICheckApplication.LANGUAGE_KR:
                return "Summary and Details";
            default:
                return "Summary and Details";
        }
    }

    public static String getCardOutCount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "出卡數量";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Dispensed amount";
        }
    }

    public static String getCardOutStockCount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡槽庫存量";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Key card in stock";
        }
    }

    public static String getCardOutStock1Count() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡槽1庫存量";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Key card in stock 1";
        }
    }

    public static String getCardOutStock2Count() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡槽2庫存量";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Key card in stock 2";
        }
    }

    public static String getCardOutCaptureCount() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "收卡槽數量";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Key card in capture";
        }
    }

    public static String getReset() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "歸零";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Reset";
        }
    }

    public static String getCardSlotEmpty() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡槽已無卡片，退出完成";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Card Slot Empty";
        }
    }

    public static String getDispenseFinish() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "退出完成";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Finish";
        }
    }

    public static String getReceiving() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "收卡中...請稍候...";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "in progress...";
        }
    }

    public static String getCardSlotFull() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡槽已滿";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Card slot full";
        }
    }

    public static String getReceiveCardError() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "收入卡片失敗";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Receive failure";
        }
    }

    public static String getAllChoose() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "全選";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "All";
        }
    }

    public static String getTotalReceipt2() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "关帐總表";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳總表";
            case ICheckApplication.LANGUAGE_JP:
                return "Summary";
            case ICheckApplication.LANGUAGE_KR:
                return "Summary";
            default:
                return "Summary";
        }
    }

    public static String getInitializing() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "初始化中...";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Initializing...";
        }
    }

    public static String getInitFinish() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "初始化完畢";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Finish";
        }
    }

    public static String getInitFail() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "初始化失敗，請稍後再重試";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "initialization failed,please try later.";
        }
    }

    public static String getResetAmountToZero() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "是否要歸零?";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Reset amount to zero?";
        }
    }

    public static String getPrintServiceOnSummary() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "開帳報告";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Service ON Summary";
        }
    }

    public static String getPrintServiceOffSummary() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳報告";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Service OFF Summary";
        }
    }

    public static String getPrintServiceOnSeq() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "開帳序號";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Seq. No.";
        }
    }

    public static String getPrintServiceOffSeq() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳序號";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Seq. No.";
        }
    }

    public static String getPrintServiceOnDate() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "開帳日期";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Date";
        }
    }

    public static String getPrintServiceOffDate() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳日期";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Date";
        }
    }

    public static String getPrintServiceOnTime() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "開帳時間";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Time";
        }
    }

    public static String getPrintServiceOffTime() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "關帳時間";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Time";
        }
    }

    public static String getPrintKioskNo() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "機器編號";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "KIOSK no.";
        }
    }

    public static String getPrintCCModule() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "信用卡模組";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Credit Card";
        }
    }

    public static String getPrintCCPayment() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "收單";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Payment";
        }
    }

    public static String getPrintUnit() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "筆";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Records";
        }
    }

    public static String getPrintDollar() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "元";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "";
        }
    }

    public static String getPrintTotal() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "總計";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Total";
        }
    }

    public static String getPrintCreditCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "信用卡";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Credit Card";
        }
    }

    public static String getPrintCCType() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "卡別";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Card Type";
        }
    }

    public static String getInitializeCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "初始化卡片";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Initialize Card";
        }
    }

    public static String getInProgress() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "執行中...請稍候...";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "in progress...";
        }
    }

    public static String getImportCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "匯入卡片";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Import Card";
        }
    }

    public static String getSaveSDCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "儲存參數";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Save Params";
        }
    }

    public static String getLoadSDCard() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "讀取參數";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "Load Params";
        }
    }

    public static String getEDCOperation() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "刷卡機操作";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "EDC Operation";
        }
    }

    public static String get() {
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                return "";
            case ICheckApplication.LANGUAGE_ZH:
                return "";
            case ICheckApplication.LANGUAGE_JP:
                return "";
            case ICheckApplication.LANGUAGE_KR:
                return "";
            default:
                return "";
        }
    }

}
