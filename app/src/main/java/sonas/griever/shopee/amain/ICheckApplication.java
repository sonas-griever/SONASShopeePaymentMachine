package sonas.griever.shopee.amain;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.util.Log;

import androidx.multidex.MultiDex;

import com.amplifyframework.AmplifyException;
import com.amplifyframework.auth.cognito.AWSCognitoAuthPlugin;
import com.amplifyframework.core.Amplify;
import com.amplifyframework.storage.s3.AWSS3StoragePlugin;

import org.acra.ACRA;
import org.acra.annotation.ReportsCrashes;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.SoftReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import griever.app.tools.GDate;
import griever.app.tools.GFile;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import sonas.griever.shopee.core.CkeyBoardManager;
import sonas.griever.shopee.listener.LanguageChangeListener;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.sql.IPDataDB;
import sonas.griever.shopee.sql.MainDB;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.sonas.obj.account.SettleAccountData;
import sonas.griever.soyal.standard.obj.KioskSys;

@ReportsCrashes(
        formUri = "https://ihotelhub.sonas.systems/icheck_box/setICheckBoxCrashLog"
)
public class ICheckApplication extends Application {

    public static ExecutorService saveLogThreadPool = Executors.newCachedThreadPool();

    public static final String PackName = "sonas.griever.shopee";
    // public static boolean isChinese = true;
    public static final int LANGUAGE_ZH = 0;
    public static final int LANGUAGE_EN = 1;
    public static final int LANGUAGE_JP = 2;
    public static final int LANGUAGE_KR = 3;
    public static final int LANGUAGE_CN = 4;
    public static int NowLanguage = LANGUAGE_ZH;

    public static List<LanguageChangeListener> langChangeList = new ArrayList<LanguageChangeListener>();

    public static synchronized void addLanguageChangeListener(LanguageChangeListener listener) {
        if (!langChangeList.contains(listener)) {
            langChangeList.add(listener);
        }
    }

    public static synchronized void removeLanguageChangeListener(LanguageChangeListener listener) {
        if (langChangeList.contains(listener)) {
            langChangeList.remove(listener);
        }
    }

    public static synchronized void changeLanguage(int language) {
        NowLanguage = language;
        try {
            for (LanguageChangeListener listener : langChangeList) {
                try {
                    listener.OnLanguageChange(NowLanguage);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String Param_S3BucketName = "uspaddriver145732-dev";// SYS_PARAM_S3_BUCKET_NAME
    public static String Param_S3AccessKey = BuildConfig.S3_ACCESS_KEY;// SYS_PARAM_S3_ACCESS_KEY，實際值請設定於 local.properties (s3.accessKey)，勿寫死於原始碼
    public static String Param_S3SecretKey = BuildConfig.S3_SECRET_KEY;// SYS_PARAM_S3_SECRET_KEY，實際值請設定於 local.properties (s3.secretKey)，勿寫死於原始碼

    public static boolean isDebugMode = false;
    public static boolean syncView = false;
    public static boolean alreadyLoadSys = false;
    public static boolean Param_EnableHttps = true;
    public static int Param_EnableAWSIOT = 1;
    public static int Param_HomePageDefLanguage = LANGUAGE_ZH;//機台預設語系,SYS_PARAM_HOME_PAGE_DEF_LANGUAGE

    public static String Param_LastUploadIP = null;// 最後上傳IP,SYS_PARAM_LAST_UPLOAD_IP
    public static String Param_LastUploadVersion = null;// 最後上傳版本號,SYS_PARAM_LAST_UPLOAD_VERSION

    public static int Param_HotelID;// 旅店ID,SYS_PARAM_HOTEL_ID

    public static String Param_ShopeeURL = "https://openapi.uat.spx.tw";// 蝦皮URL,SYS_PARAM_SHOPEE_URL
//    public static String Param_ShopeeAppKey;// 蝦皮AppKey,SYS_PARAM_SHOPEE_APP_KEY
//    public static String Param_ShopeeAppSecret;// 蝦皮AppSecret,SYS_PARAM_SHOPEE_APP_SECRET
//    public static int Param_ShopeePointID = 3255;// 蝦皮PointID,SYS_PARAM_SHOPEE_POINT_ID
//    public static String Param_ShopeeAccAppKey = "uat-vendor-2510888888880";// 蝦皮AccAppKey,SYS_PARAM_SHOPEE_ACC_APP_KEY
//    public static String Param_ShopeeAccAppSecret = "51886b03496a04389f730d7d3ad2b2bb";// 蝦皮AccAppSecret,SYS_PARAM_SHOPEE_ACC_APP_SECRET
//    public static String Param_ShopeeAccPrivateSecret = "b8ad07d2040442f82e6e69d7797dccff";// 蝦皮AccPrivateSecret,SYS_PARAM_SHOPEE_ACC_PRIVATE_SECRET

    public static int Param_ShopeePointID = 361;// 蝦皮PointID,SYS_PARAM_SHOPEE_POINT_ID
    public static String Param_ShopeeAccAppKey = "uat-vendor-2511888888880";// 蝦皮AccAppKey,SYS_PARAM_SHOPEE_ACC_APP_KEY
    public static String Param_ShopeeAccAppSecret = "9726d12560cb0cc97ab119584e618cf0";// 蝦皮AccAppSecret,SYS_PARAM_SHOPEE_ACC_APP_SECRET
    public static String Param_ShopeeAccPrivateSecret = "36b54608e98d91223eda7b1f8c9d543f";// 蝦皮AccPrivateSecret,SYS_PARAM_SHOPEE_ACC_PRIVATE_SECRET


    public static String Param_ShopeeRegistAppKey = "uat-vendor-app";//
    public static String Param_ShopeeRegistAppSecret = "ede4d572e6c795a8bbedb5ad0278b18f";// 蝦皮註冊AccAppKey,
    public static String Param_ShopeeRegistAppPrivateSecret = "07e6761dd9bdfad53e5574de168b3f94";// 蝦皮註冊AccAppKey,

    public static int Param_SaveSysDebugLog = 0;// 儲存系統除錯紀錄,SYS_PARAM_SAVE_SYS_DEBUG_LOG
    public static int Param_ToastGravity = 0;// 氣泡訊息位置,SYS_PARAM_TOAST_GRAVITY
    public static int Param_AutoOpenCloseAccount = 0;// 自動開關帳,SYS_PARAM_AUTO_OPEN_CLOSE_ACCOUNT
    public static int Param_EnableHomeBtnShowTip = 0;// 回首頁確認提示,SYS_PARAM_ENABLE_HOME_BTN_SHOW_TIP
    public static int Param_RemoteJudgeIsIdle = 1;// 執行遠端指令時判斷是否待機,SYS_PARAM_REMOTE_JUDGE_IS_IDLE
    public static int Param_EnableReceiveCoin = 1;//
    public static int[] Param_CRFHopperSettings = KioskSys.CRF_HOPPER_SETTINGS_MODE1;// SYS_PARAM_CRF_HOPPER_SETTINGS


    public static final int Param_KioskUIMode = MySQL.UIMode;
    public static final int Param_F3Addr = 2;
    public static int Param_EnableRecovery = 1;//復原機制,SYS_PARAM_KIOSK_CORE_MODE

    public static String Param_MachineCode = null;// 機碼,SYS_PARAM_MCODE
    public static String Param_IDNum = "1";// 機台編號,SYS_PARAM_ID_NUM
    public static String Param_HotelName = null;// 旅店名稱,SYS_PARAM_HOTEL_NAME
    public static String Param_HotelCurrency = "TWD";// 幣別,SYS_PARAM_HOTEL_CURRENCY

    /**
     *
     */
    public static int Param_PrintCustomMsgReceipt = 0;//
    public static int Param_NameSearchByPinYinMode = 0;//
    public static int Param_ShowKeyBoardMode = 0;//
    public static int Param_QRCodeModule = 0;//
    public static int Param_StandByModule = 0;//
    public static int Param_StandbyMode = 0;//
    public static int Param_PrinterModule = 0;//
    public static int Param_PageIdleSec = 60;//
    public static int Param_PageIdleDelaySec = 60;//
    public static int Param_PageIdleMethod = KioskSys.PAGE_IDLE_METHOD_COUNT_DOWN_AND_SHOW_CONIFRM_GO_TO_PAGE;//
    public static int Param_CRFHopperMode = KioskSys.CRF_HOPPER_MODE_MODE1;//
    public static int Param_CashModule = 0;//
    public static int Param_EDCPaymentShowLEDMode = 0;//
    public static int Param_PrinterPaperWidth = 0;//

    public static String Param_ZenCashModuleMCode = null;//
    public static String Param_DSTVContent = null;//

    public static int Param_CIDetailInfoPrintTitleSize = 44;//住房資訊單標題字體大小,SYS_PARAM_CI_DETAIL_INFO_PRINT_TITLE_SIZE
    public static int Param_CIDetailInfoPrintContentSize = 24;//住房資訊單內容字體大小,SYS_PARAM_CI_DETAIL_INFO_PRINT_CONTENT_SIZE

    /**
     * 系統
     */
    public static int Param_MachineType = 0;// 螢幕方向,pref_machine_type
    public static int Param_KioskType = 0;// 機台型號,
    public static int Param_ScreenOrientation = 0;// 畫面正反,SYS_PARAM_SCREEN_ORIENTATION
    public static int Param_ServerType = SysParam.SERVER_AMAZON;// 伺服器,SYS_PARAM_SERVER_TYPE
    public static String Param_CustomServerIP = null;// SYS_PARAM_CUSTOM_SERVER_IP
    public static String Param_CustomSubUrl = "/aqservice";
    public static int Param_TwoScreenMode = 0;// SYS_PARAM_TWO_SCREEN_MODE
    public static int Param_EnableRGBLed = 0;// SYS_PARAM_ENABLE_RGB_LED

    public static int Param_LoadingAnimationMode = KioskSys.LOADING_ANIMATION_MODE_V3;//
    public static int Param_EnableRGBDevice = KioskSys.ENABLE_RGB_DEVICE_GPIO;// LED 設備,SYS_PARAM_ENABLE_RGB_DEVICE

    /**
     * 系統參數
     */
    public static String Param_GCMServerIP = null;// 雲端盒IP,GCMServerIP
    public static String Param_CloudBoxMCode = null;// 雲端盒機碼,SYS_PARAM_CLOUD_BOX_MCODE
    public static int Param_AutoUpdateCloudBoxMode = 0;// 自動取得雲端盒機制,SYS_PARAM_AUTO_UPDATE_CLOUD_BOX_MODE
    public static String Param_ttyPrinterRS232Name = "/dev/ttyUSB1";//SYS_PARAM_TTY_PRINTER_RS232_NAME
    public static String Param_ttyQRCodeRS232Name = "/dev/ttyS1";//SYS_PARAM_TTY_QRCODE_RS232_NAME
    public static String Param_ttyCreditCardRS232Name = "/dev/ttyACM0";// SYS_PARAM_TTY_CREDIT_CARD_RS232_NAME,預設/dev/ttyS2
    public static String Param_ttyLockCtrlRS485Name = "/dev/ttyS5";// 鎖控制板RS485,預設/dev/ttyS5,SYS_PARAM_TTY_LOCK_CTRL_RS485_NAME


    /**
     *
     */
    public static String Param_ttyBillReceiveRS232Name = "/dev/ttyS3";// 收鈔機RS232,預設/dev/ttyS3,SYS_PARAM_TTY_BILL_RECEIVE_RS232_NAME
    public static String Param_ttyBillDispenseRS232Name = "/dev/ttyS4";// 找鈔模組RS232,預設/dev/ttyS4,SYS_PARAM_TTY_BILL_DISPENSE_RS232_NAME
    public static String Param_ttyCoinReceiveRS232Name = "/dev/ttyS7";// 投幣模組RS232,預設/dev/ttyS7,SYS_PARAM_TTY_COIN_RECEIVE_RS232_NAME
    public static String Param_ttyMainBillModuleRS232Name = "/dev/ttyS9";// 退幣模組RS232,預設/dev/ttyS9,SYS_PARAM_TTY_MAIN_BILL_MODULE_RS232_NAME

    public static String Param_ttyBackCoinHopper1RS232Name = "/dev/ttyS0";// SYS_PARAM_TTY_BACK_COIN_HOPPER_1_RS232_NAME,預設/dev/ttyS2
    public static String Param_ttyBackCoinHopper2RS232Name = "/dev/ttyS8";// SYS_PARAM_TTY_BACK_COIN_HOPPER_2_RS232_NAME,預設/dev/ttyS2
    public static String Param_ttyBackCoinHopper3RS232Name = "/dev/ttyACM0";// SYS_PARAM_TTY_BACK_COIN_HOPPER_3_RS232_NAME,預設/dev/ttyS2
    public static String Param_ttyBackCoinHopper4RS232Name = "/dev/ttyACM1";// SYS_PARAM_TTY_BACK_COIN_HOPPER_4_RS232_NAME,預設/dev/ttyS2


    /***/
    public static String Param_NowCloseDate = null;// 結帳日
    public static int Param_CloseDateTimeMins = 5 * 60;// 結帳時間

    public static String Param_SettleAccountNo = null;// 帳序號
    public static String Param_SettleDate = null;// 開帳日

    public static int Param_SettleAccountStatus = 0;// 帳狀態
    public static int Param_SettleAccountSerialNo = 0;// 帳明細流水號

    public static int Param_BackOneCoinNewAmount = 300;// SYS_PARAM_BACK_ONE_COIN_NEW_AMOUNT
    public static int Param_BackFiveCoinNewAmount = 100;// SYS_PARAM_BACK_FIVE_COIN_NEW_AMOUNT
    public static int Param_BackTenCoinNewAmount = 300;// SYS_PARAM_BACK_TEN_COIN_NEW_AMOUNT
    public static int Param_BackFiftyCoinNewAmount = 100;// SYS_PARAM_BACK_FIFTY_COIN_NEW_AMOUNT
    public static int Param_BillDispenseCst1 = 300;// SYS_PARAM_BILL_DISPENSE_CST1
    public static int Param_BillDispenseCst2 = 150;// SYS_PARAM_BILL_DISPENSE_CST2

    public static int OldMode = 0;
    public static final int NetDHCP = 1;
    public static final int NetStaticIP = 2;

    public static int NetModel = NetStaticIP;
    public static String IP = "192.168.1.150";
    public static String SubnetMask = "255.255.255.0";
    public static String Gatway = "192.168.1.1";
    public static String DNS1 = null;
    public static String DNS2 = null;

    // public static int SMTPPort = 0;
    // public static String SMTPServer = null;
    // public static String SMTPAcc = null;
    // public static String SMTPPwd = null;

    public void resetSysParam() {
        resetSysParam(this);
    }

    public void resetIPParam() {
        resetIPParam(this);
    }

    public static synchronized void reloadMCode() {
        Param_MachineCode = getMainDB().getSysParamMCode();
    }

    public static synchronized void resetSysParam(Context ctxt) {
        List<SysParam> list = getMainDB().getAllSysParam(null);
        for (SysParam obj : list) {
            switch (obj.ID) {
                case SysParam.SYS_PARAM_TTY_LOCK_CTRL_RS485_NAME:
                    Param_ttyLockCtrlRS485Name = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_BACK_ONE_COIN_NEW_AMOUNT:
                    Param_BackOneCoinNewAmount = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_BACK_FIVE_COIN_NEW_AMOUNT:
                    Param_BackFiveCoinNewAmount = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_BACK_TEN_COIN_NEW_AMOUNT:
                    Param_BackTenCoinNewAmount = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_BACK_FIFTY_COIN_NEW_AMOUNT:
                    Param_BackFiftyCoinNewAmount = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_BILL_DISPENSE_CST1:
                    Param_BillDispenseCst1 = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_BILL_DISPENSE_CST2:
                    Param_BillDispenseCst2 = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_SHOPEE_ACC_APP_KEY:
                    Param_ShopeeAccAppKey = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_SHOPEE_ACC_APP_SECRET:
                    Param_ShopeeAccAppSecret = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_SHOPEE_ACC_PRIVATE_SECRET:
                    Param_ShopeeAccPrivateSecret = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_SHOPEE_POINT_ID:
                    Param_ShopeePointID = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_TTY_MAIN_BILL_MODULE_RS232_NAME:
                    Param_ttyMainBillModuleRS232Name = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_NOW_CLOSE_DATE:
                    Param_NowCloseDate = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_NOW_CLOSE_DATE_TIME_MINS:
                    Param_CloseDateTimeMins = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_SAVE_SYS_DEBUG_LOG:
                    Param_SaveSysDebugLog = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_SCREEN_ORIENTATION:
                    Param_ScreenOrientation = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_REMOTE_JUDGE_IS_IDLE:
                    Param_RemoteJudgeIsIdle = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_ENABLE_HOME_BTN_SHOW_TIP:
                    Param_EnableHomeBtnShowTip = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_AUTO_OPEN_CLOSE_ACCOUNT:
                    Param_AutoOpenCloseAccount = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_AUTO_UPDATE_CLOUD_BOX_MODE:
                    Param_AutoUpdateCloudBoxMode = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_CLOUD_BOX_MCODE:
                    Param_CloudBoxMCode = obj.sValue1;
                    break;
                case KioskSys.SYS_PARAM_LAST_UPLOAD_VERSION:
                    Param_LastUploadVersion = obj.sValue1;
                    break;
                case KioskSys.SYS_PARAM_LAST_UPLOAD_IP:
                    Param_LastUploadIP = obj.sValue1;
                    break;
                case KioskSys.SYS_PARAM_ENABLE_AWS_IOT:
                    Param_EnableAWSIOT = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_ENABLE_RGB_DEVICE:
                    Param_EnableRGBDevice = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_HOME_PAGE_DEF_LANGUAGE:
                    Param_HomePageDefLanguage = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_TTY_CREDIT_CARD_RS232_NAME:
                    Param_ttyCreditCardRS232Name = obj.sValue1;
                    break;
                case KioskSys.SYS_PARAM_HOTEL_ID:
                    Param_HotelID = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_TOAST_GRAVITY:
                    Param_ToastGravity = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_ENABLE_RECOVERY:
                    Param_EnableRecovery = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_ENABLE_RGB_LED:
                    Param_EnableRGBLed = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_TWO_SCREEN_MODE:
                    Param_TwoScreenMode = obj.iValue1;
                    break;
                case KioskSys.SYS_PARAM_TTY_PRINTER_RS232_NAME:
                    Param_ttyPrinterRS232Name = obj.sValue1;
                    break;
                case KioskSys.SYS_PARAM_TTY_QRCODE_RS232_NAME:
                    Param_ttyQRCodeRS232Name = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_SERVER_TYPE:
                    Param_ServerType = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_MCODE:
                    Param_MachineCode = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_ID_NUM:
                    Param_IDNum = getNumStr(obj.iValue1);
                    break;
                case SysParam.SYS_PARAM_HOTEL_NAME:
                    Param_HotelName = obj.sValue1;
                    break;
            }
        }

        System.out.println("Param_IDNum:" + Param_IDNum);
        System.out.println("Param_MachineCode:" + Param_MachineCode);
        isDebugMode = GPref.getPrefInt(ctxt, R.string.pref_debug_mode, 0) == 1;
        Param_MachineType = GPref.getPrefInt(ctxt, R.string.pref_machine_type, 0);

        Param_KioskType = GPref.getPrefInt(ctxt, R.string.pref_kiosk_type, 0);
        Param_GCMServerIP = GPref.getPrefString(ctxt, R.string.pref_middleware_ip, null);
        Param_SettleAccountNo = GPref.getPrefString(ctxt, R.string.pref_settle_account_number, null);
        Param_SettleDate = GPref.getPrefString(ctxt, R.string.pref_settle_date, null);
        Param_SettleAccountStatus = GPref.getPrefInt(ctxt, R.string.pref_settle_account_status, 0);
        Param_SettleAccountSerialNo = GPref.getPrefInt(ctxt, R.string.pref_settle_account_serial_no, 1);

        Param_EnableHttps = GPref.getPrefInt(ctxt, R.string.pref_enable_https, 1) == 1;

        Param_CustomSubUrl = GPref.getPrefString(ctxt, R.string.pref_aq_server_sub_dir, "/aqservice");

        if (Param_SettleDate == null) {
            Param_SettleDate = GDate.GetDateTime();
            GPref.putStr(ctxt, R.string.pref_settle_date, Param_SettleDate);
        }

        if (Param_SettleAccountNo == null) {
            Param_SettleAccountNo = createSettleAccount();
            Param_SettleAccountStatus = SettleAccountData.CHANGE_ACCOUNT;
            Param_SettleAccountSerialNo = 1;
            GPref.putStr(ctxt, R.string.pref_settle_account_number, Param_SettleAccountNo);
            GPref.putInt(ctxt, R.string.pref_settle_account_status, Param_SettleAccountStatus);
            GPref.putInt(ctxt, R.string.pref_settle_account_serial_no, Param_SettleAccountSerialNo);
        }

        initDNSParams();

        System.out.println("load Sysparam finish");
    }

    // 初始化DNS資訊
    private static boolean initDNSParams() {
        BufferedReader br = null;

        System.out.println("initDNSParams");
        try {
            File file = new File(MyPath.getParams("dns.txt"));
            if (file.exists()) {
                StringBuilder text = new StringBuilder();
                br = new BufferedReader(new FileReader(file));
                String line;
                while ((line = br.readLine()) != null) {
                    text.append(line);
                }
                String res = text.toString();
                System.out.println("load DNS:" + res);
                JSONObject jobj = new JSONObject(res);
                try {
                    if (!jobj.isNull("DNS1")) {
                        DNS1 = jobj.getString("DNS1");
                    }
                    if (!jobj.isNull("DNS2")) {
                        DNS2 = jobj.getString("DNS2");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (br != null)
                    br.close();
                br = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
            System.out.println("load DNSParams " + DNS1 + " " + DNS2);
        }
        return true;
    }

    public static String createSettleAccount() {
        Calendar cl = Calendar.getInstance();
        SimpleDateFormat dateformatter = new SimpleDateFormat("yyMMdd");
        SimpleDateFormat timeformatter = new SimpleDateFormat("HHmmss");

        String account_number = ICheckApplication.Param_IDNum
                + dateformatter.format(cl.getTime())
                + timeformatter.format(cl.getTime());
        return account_number;
    }

    public static synchronized void resetIPParam(Context ctxt) {
        List<SysParam> list = getIPDataDB().getAllSysParam(null);
        for (SysParam obj : list) {
            switch (obj.ID) {
                case SysParam.SYS_PARAM_NET_MODEL:
                    NetModel = obj.iValue1;
                    break;
                case SysParam.SYS_PARAM_STATIC_IP:
                    IP = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_SUBNET_MASK:
                    SubnetMask = obj.sValue1;
                    break;
                case SysParam.SYS_PARAM_GATWAY:
                    Gatway = obj.sValue1;
                    break;
            }
        }
    }

    public static int getPrefTime(Context ctxt, int v, int defv) {
        return GPref.getPrefInt(ctxt, getPrefTimeName(ctxt, v), defv) * 1000;
    }

    public static String getPrefTimeName(Context ctxt, int v) {
        return ctxt.getString(R.string.pref_param_time) + v;
    }

    public static ExecutorService cachedThreadPool = Executors.newCachedThreadPool();

    public static ExecutorService fixThreadPool = Executors.newFixedThreadPool(2);

    private static ICheckApplication instance;

    private static SoftReference<Bitmap> softBG;

    public static int getMachineType() {
        return Param_MachineType;
    }

    public static int getKioskType() {
        return Param_KioskType;
    }

    public static ICheckApplication instance() {
        return instance;
    }

    public static boolean isReady() {
        return instance != null;
    }

    private MainDB mMainDB;

    public MainDB MainDB() {
        if (mMainDB == null) {
            mMainDB = new MainDB(this);
            mMainDB.init();
            // throw new Exception("DB not init");
        }
        return mMainDB;
    }

    public static MainDB getMainDB() {
        if (instance != null) {
            return instance.MainDB();
        }
        return null;
    }

    private IPDataDB mIPDataDB;

    public IPDataDB IPDataDB() {
        if (mIPDataDB == null) {
            mIPDataDB = new IPDataDB(this);
            mIPDataDB.init();
            // throw new Exception("DB not init");
        }
        return mIPDataDB;
    }

    public static IPDataDB getIPDataDB() {
        if (instance != null) {
            return instance.IPDataDB();
        }
        return null;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(base);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ACRA.init(this);

        try {
            Amplify.addPlugin(new AWSCognitoAuthPlugin());
            Amplify.addPlugin(new AWSS3StoragePlugin());
            Amplify.configure(getApplicationContext());
            Log.i("MyAmplifyApp", "Initialized Amplify");
        } catch (AmplifyException error) {
            Log.e("MyAmplifyApp", "Could not initialize Amplify", error);
        }

        if (MySQL.is21Pad) {
            CkeyBoardManager.create(this);
            instance = this;
            Log.e("", "start resetSysParam");
            System.out.println("onCreate end");
        } else {
            GFile.createDir(MyPath.RootPath);
            GFile.createDir(MyPath.UpdateDirectory);
            GFile.createDir(MyPath.TempDirectory);
            GFile.createDir(MyPath.CerDirectory);
            GFile.createDir(MyPath.PhotoDirectory);
            GFile.createDir(MyPath.VideoDirectory);
            GFile.createDir(MyPath.ImageDirectory);
            GFile.createDir(MyPath.PPTDirectory);
            GFile.clearFile(MyPath.TempDirectory);
            GFile.clearFile(MyPath.UpdateDirectory);
            GFile.createDir(MyPath.ACVideoDirectory);
            GFile.createDir(MyPath.ACImageDirectory);
            GFile.createDir(MyPath.OCRDirectory);
            GFile.createDir(MyPath.DrawableDirectory);
            GFile.createDir(MyPath.TessdataDirectory);
            GFile.createDir(MyPath.SIPDirectory);
            GFile.createDir(MyPath.WebDBPath);
            GFile.createDir(MyPath.WebIPDBPath);
            GFile.createDir(MyPath.AudioDirectory);
            GFile.createDir(MyPath.MAudioDirectory);
            GFile.createDir(MyPath.DSTVFileDirectory);
            GFile.createDir(MyPath.ParamsDirectory);
            GFile.createDir(MyPath.FloorMapPhotoDirectory);

            // cachedThreadPool.execute(initTessdata);
            CkeyBoardManager.create(this);
            mMainDB = new MainDB(this);
            mMainDB.init();
            mIPDataDB = new IPDataDB(this);
            mIPDataDB.init();
            instance = this;
            Log.e("", "start resetSysParam");
            try {
                if (Build.VERSION.SDK_INT >= 26) {
                    boolean is_set = GPref.getPrefBool(this,
                            R.string.pref_init_rs232_settings, false);
                    if (!is_set) {
                        initActivity.saveSysParamStr(
                                KioskSys.SYS_PARAM_TTY_RS232_NAME, "/dev/ttyS4");
                        initActivity
                                .saveSysParamStr(KioskSys.SYS_PARAM_TTY_RS485_NAME,
                                        "/dev/ttyXRUSB2");
                        initActivity.saveSysParamStr(
                                KioskSys.SYS_PARAM_TTY_BILL_RS232_NAME,
                                "/dev/ttyS2");
                        initActivity.saveSysParamStr(
                                KioskSys.SYS_PARAM_TTY_PRINTER_RS232_NAME,
                                "/dev/ttyUSB0");
                        initActivity.saveSysParamStr(
                                KioskSys.SYS_PARAM_TTY_QRCODE_RS232_NAME,
                                "/dev/ttyXRUSB1");
                        GPref.putBool(this, R.string.pref_init_rs232_settings, true);

                        GPref.putFloat(this, R.string.pref_temperature_contrast_x,
                                120.859375f);
                        GPref.putFloat(this, R.string.pref_temperature_contrast_y,
                                133.95442f);
                        GPref.putFloat(this, R.string.pref_camera_take_x,
                                181.28906f);
                        GPref.putFloat(this, R.string.pref_camera_take_y,
                                200.93164f);
                        GPref.putFloat(this,
                                R.string.pref_body_temperature_adjust_degree, 1.5f);
                        GPref.putFloat(this,
                                R.string.pref_body_temperature_low_degree, 34f);
                        GPref.putInt(this, R.string.pref_audio_volume, 2);
                        GPref.putStr(this, R.string.pref_face_camera_no1, "2");
                        GPref.putStr(this, R.string.pref_face_camera_no2, "1");
                    }
                } else {
                    initActivity.saveSysParamInt(
                            KioskSys.SYS_PARAM_ENABLE_SIP, 0);
                    initActivity.saveSysParamStr(
                            KioskSys.SYS_PARAM_SIP_NUMBER, "");
                    initActivity.saveSysParamStr(
                            KioskSys.SYS_PARAM_SIP_PASSWORD, "");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            resetSysParam(this);
            resetIPParam(this);

            NowLanguage = Param_HomePageDefLanguage;

            ICheckLog.insertICheckLog(getInitInfo(), ICheckLog.TYPE_NORMAL);
            checkWeb();
            if (Build.VERSION.SDK_INT >= 23) {
                ICheckApplication.cachedThreadPool.execute(initAudiodata);
            }
            ICheckApplication.cachedThreadPool.execute(initMAudiodata);
            ICheckApplication.cachedThreadPool.execute(initTessdata);

            alreadyLoadSys = true;
            System.out.println("onCreate end");
        }

    }

    public void init() {
        GFile.createDir(MyPath.RootPath);
        GFile.createDir(MyPath.UpdateDirectory);
        GFile.createDir(MyPath.TempDirectory);
        GFile.createDir(MyPath.CerDirectory);
        GFile.createDir(MyPath.PhotoDirectory);
        GFile.createDir(MyPath.VideoDirectory);
        GFile.createDir(MyPath.ImageDirectory);
        GFile.createDir(MyPath.PPTDirectory);
        GFile.clearFile(MyPath.TempDirectory);
        GFile.createDir(MyPath.ACVideoDirectory);
        GFile.createDir(MyPath.ACImageDirectory);
        GFile.createDir(MyPath.OCRDirectory);
        GFile.createDir(MyPath.DrawableDirectory);
        GFile.createDir(MyPath.TessdataDirectory);
        GFile.createDir(MyPath.SIPDirectory);
        GFile.createDir(MyPath.WebDBPath);
        GFile.createDir(MyPath.WebIPDBPath);
        GFile.createDir(MyPath.AudioDirectory);
        GFile.createDir(MyPath.MAudioDirectory);
        GFile.createDir(MyPath.DSTVFileDirectory);
        GFile.createDir(MyPath.ParamsDirectory);
        GFile.createDir(MyPath.FloorMapPhotoDirectory);

        mMainDB = new MainDB(this);
        mMainDB.init();
        mIPDataDB = new IPDataDB(this);
        mIPDataDB.init();

        try {
//            if (Build.VERSION.SDK_INT >= 26) {
//                GPref.putFloat(this, R.string.pref_temperature_contrast_x,
//                        120.859375f);
//                GPref.putFloat(this, R.string.pref_temperature_contrast_y,
//                        133.95442f);
//                GPref.putFloat(this, R.string.pref_camera_take_x,
//                        181.28906f);
//                GPref.putFloat(this, R.string.pref_camera_take_y,
//                        200.93164f);
//            }
            if (Build.VERSION.SDK_INT >= 26) {
                boolean is_set = GPref.getPrefBool(this,
                        R.string.pref_init_rs232_settings, false);
                if (!is_set) {
                    initActivity.saveSysParamStr(
                            KioskSys.SYS_PARAM_TTY_RS232_NAME, "/dev/ttyS4");
                    initActivity
                            .saveSysParamStr(KioskSys.SYS_PARAM_TTY_RS485_NAME,
                                    "/dev/ttyXRUSB2");
                    initActivity.saveSysParamStr(
                            KioskSys.SYS_PARAM_TTY_BILL_RS232_NAME,
                            "/dev/ttyS2");
                    initActivity.saveSysParamStr(
                            KioskSys.SYS_PARAM_TTY_PRINTER_RS232_NAME,
                            "/dev/ttyUSB0");
                    initActivity.saveSysParamStr(
                            KioskSys.SYS_PARAM_TTY_QRCODE_RS232_NAME,
                            "/dev/ttyXRUSB1");
                    GPref.putBool(this, R.string.pref_init_rs232_settings, true);

                    GPref.putFloat(this, R.string.pref_temperature_contrast_x,
                            120.859375f);
                    GPref.putFloat(this, R.string.pref_temperature_contrast_y,
                            133.95442f);
                    GPref.putFloat(this, R.string.pref_camera_take_x,
                            181.28906f);
                    GPref.putFloat(this, R.string.pref_camera_take_y,
                            200.93164f);
                    GPref.putFloat(this,
                            R.string.pref_body_temperature_adjust_degree, 1.5f);
                    GPref.putFloat(this,
                            R.string.pref_body_temperature_low_degree, 34f);
                    GPref.putInt(this, R.string.pref_audio_volume, 2);

                    GPref.putStr(this, R.string.pref_face_camera_no1, "2");
                    GPref.putStr(this, R.string.pref_face_camera_no2, "1");
                }
            } else {
                initActivity.saveSysParamInt(
                        KioskSys.SYS_PARAM_ENABLE_SIP, 0);
                initActivity.saveSysParamStr(
                        KioskSys.SYS_PARAM_SIP_NUMBER, "");
                initActivity.saveSysParamStr(
                        KioskSys.SYS_PARAM_SIP_PASSWORD, "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        resetSysParam(this);
        resetIPParam(this);

        checkWeb();
        if (Build.VERSION.SDK_INT >= 23) {
            ICheckApplication.cachedThreadPool.execute(initAudiodata);
        }
        ICheckApplication.cachedThreadPool.execute(initMAudiodata);
        ICheckApplication.cachedThreadPool.execute(initTessdata);
        alreadyLoadSys = true;
    }

    public String getInitInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("開機軟體啟動 版本:");
        sb.append(SysParam.NOW_APP_VERSION_NAME);
        sb.append("(");
        sb.append(SysParam.NOW_APP_VERSION);
        sb.append(")");
        sb.append(" 參數:");
        sb.append(MySQL.isTest ? "測試系統" : "正式系統");
        sb.append(",");
        sb.append(MySQL.isTestCash ? "測試現金" : "正式現金");
        return sb.toString();
    }

    private void versionChange(int v) {
        if (v == 38) {
        }
    }

    public void saveSysParamInt(int param_id, int value) {
        try {
            SysParam obj = new SysParam(param_id);
            obj.iValue1 = value;
            ICheckApplication.getMainDB().replaceSysParam(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void checkWeb() {
        int version = GPref.getPrefInt(this, R.string.pref_db_version, 0);
        if (version != SysParam.NOW_APP_VERSION) {
            boolean res = initWebData();
            try {
                mMainDB.checkVersionFix(version);
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                versionChange(version);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (res) {
                GPref.putInt(this, R.string.pref_db_version, SysParam.NOW_APP_VERSION);
            }
        }
    }

    public static boolean zipFileToPath(File zip_file, String to_path) {
        FileInputStream is = null;
        ZipInputStream zipInputStream = null;
        try {
            is = new FileInputStream(zip_file);
            zipInputStream = new ZipInputStream(is);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (zipInputStream != null) {
            ZipEntry zipEntry = null;
            try {
                while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                    if (zipEntry.isDirectory()) {
                        GFile.createDir(to_path + "/" + zipEntry.getName());
                    } else {
                        FileOutputStream fout = null;
                        fout = new FileOutputStream(to_path + "/" + zipEntry.getName());
                        try {
                            byte[] buffer = new byte[4096 * 10];
                            int length = 0;
                            while ((length = zipInputStream.read(buffer)) != -1) {
                                fout.write(buffer, 0, length);
                            }
                            zipInputStream.closeEntry();
                        } finally {
                            fout.close();
                        }
                    }
                }
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (is != null) {
                        is.close();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try {
                    if (zipInputStream != null) {
                        zipInputStream.close();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    private boolean initWebData() {
        FileInputStream is = null;
        ZipInputStream zipInputStream = null;
        try {
            // update from external repository (from
            // `/mnt/sdcard/droidphp/repository/update.zip`)

            // if (new File(EXTERNAL_REPOSITORY).exists()) {
            // zipInputStream = new ZipInputStream(new FileInputStream(
            // EXTERNAL_REPOSITORY));
            // } else {
            // // use internal repository
            // }
            zipInputStream = new ZipInputStream(getAssets()
                    .open("dstv_wot.zip"));
        } catch (Exception e) {
        }
        ZipEntry zipEntry = null;

        try {

            while ((zipEntry = zipInputStream.getNextEntry()) != null) {

                if (zipEntry.isDirectory()) {
                    // System.out.println("Dir:" + zipEntry.getName());
                    GFile.createDir(MyPath.WebPath + "/" + zipEntry.getName());
                } else {
                    FileOutputStream fout = null;
                    // System.out.println("File:" + zipEntry.getName());
                    fout = new FileOutputStream(MyPath.WebPath + "/"
                            + zipEntry.getName());

                    // publishProgress(zipEntry.getName());

                    byte[] buffer = new byte[4096 * 10];
                    int length = 0;

                    while ((length = zipInputStream.read(buffer)) != -1) {

                        fout.write(buffer, 0, length);
                    }

                    zipInputStream.closeEntry();
                    fout.close();
                }

            }
            zipInputStream.close();

            System.out.println("initWebData:OK");

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            // isInstalled = false;
        }
        return false;
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        CkeyBoardManager.destroy();
    }

    private Runnable initAudiodata = new Runnable() {

        @Override
        public void run() {
            try {
                String dir = "audio";
                AssetManager assetManager = getAssets();
                String[] file_names = assetManager.list(dir);
                for (String file_name : file_names) {
                    String file_path = dir + "/" + file_name;
                    InputStream in = null;
                    OutputStream out = null;
                    File outFile = new File(MyPath.AudioDirectory, file_name);
                    if (!outFile.exists()) {
                        try {
                            in = assetManager.open(file_path);
                            out = new FileOutputStream(outFile);
                            GFile.copyFile(in, out);
                            out.flush();
                        } catch (IOException e) {
                            e.printStackTrace();
                            Log.e("tag", "Failed to copy asset file: "
                                    + file_name, e);
                        } finally {
                            try {
                                if (in != null) {
                                    in.close();
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            try {
                                if (out != null) {
                                    out.close();
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    private Runnable initMAudiodata = new Runnable() {

        @Override
        public void run() {
            try {
                String dir = "maudio";
                AssetManager assetManager = getAssets();
                String[] file_names = assetManager.list(dir);
                for (String file_name : file_names) {
                    String file_path = dir + "/" + file_name;
                    InputStream in = null;
                    OutputStream out = null;
                    File outFile = new File(MyPath.MAudioDirectory, file_name);
                    if (!outFile.exists()) {
                        try {
                            in = assetManager.open(file_path);
                            out = new FileOutputStream(outFile);
                            GFile.copyFile(in, out);
                            out.flush();
                        } catch (IOException e) {
                            e.printStackTrace();
                            Log.e("tag", "Failed to copy asset file: "
                                    + file_name, e);
                        } finally {
                            try {
                                if (in != null) {
                                    in.close();
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            try {
                                if (out != null) {
                                    out.close();
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    private Runnable initTessdata = new Runnable() {

        @Override
        public void run() {
            try {
                // OpenCVLoader.initDebug();
                String dir = "tessdata";
                AssetManager assetManager = getAssets();
                String[] file_names = assetManager.list(dir);
                for (String file_name : file_names) {
                    String file_path = dir + "/" + file_name;
                    InputStream in = null;
                    OutputStream out = null;
                    File outFile = new File(MyPath.TessdataDirectory, file_name);
                    if (!outFile.exists()) {
                        try {
                            in = assetManager.open(file_path);
                            out = new FileOutputStream(outFile);
                            GFile.copyFile(in, out);
                            out.flush();
                        } catch (IOException e) {
                            e.printStackTrace();
                            Log.e("tag", "Failed to copy asset file: "
                                    + file_name, e);
                        } finally {
                            try {
                                if (in != null) {
                                    in.close();
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            try {
                                if (out != null) {
                                    out.close();
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    };

    public boolean hasNetWork() {
        ConnectivityManager mConnectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo mNetworkInfo = mConnectivityManager.getActiveNetworkInfo();

        // 如果未連線的話，mNetworkInfo會等於null
        if (mNetworkInfo != null && mNetworkInfo.isAvailable()) {
            // // 網路是否已連線(true or false)
            // mNetworkInfo.isConnected();
            // // 網路連線方式名稱(WIFI or mobile)
            // mNetworkInfo.getTypeName();
            // // 網路連線狀態
            // mNetworkInfo.getState();
            // // 網路是否可使用
            // mNetworkInfo.isAvailable();
            // // 網路是否已連接or連線中
            // mNetworkInfo.isConnectedOrConnecting();
            // // 網路是否故障有問題
            // mNetworkInfo.isFailover();
            // // 網路是否在漫遊模式
            // mNetworkInfo.isRoaming();
            return true;
        }
        return false;
    }

    public static String getLangStr() {
        if (Locale.getDefault().getLanguage().contains("zh")) {
            return "zh-TW";
        } else {
            return "en";
        }
    }

    public static String getLangStr(boolean is_zh) {
        return is_zh ? "zh-TW" : "en";
    }

    private static byte[] NetLock = new byte[0];

    private static void sendCmd(String cmd) {
        try {
            Process proc = Runtime.getRuntime().exec(
                    new String[]{"su", "-c", cmd});
            proc.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* MerchantTradeNo */
    @SuppressLint("SimpleDateFormat")
    public static String getMerchantTradeNoDef() {
        java.util.Date now = new java.util.Date();
        return new java.text.SimpleDateFormat("yyMMddHHmmssSSS").format(now);
    }

    @SuppressLint("SimpleDateFormat")
    public static String getMerchantTradeNo6S() {
        java.util.Date now = new java.util.Date();
        return new java.text.SimpleDateFormat("HHmmss").format(now);
    }

    public static String getMerchantTradeNo() {
        String num = "0";
        if (Param_IDNum != null) {
            num = Param_IDNum;
        }
        return getMerchantTradeNoDef() + num;
    }

    public static String getATMorMarketMerchantTradeNo(String type) {
        return getMerchantTradeNoDef() + Param_IDNum + type;
    }

    public static String getNumStr(int num) {
        if (num > 0 && num < 10) {
            return String.valueOf(num);
        } else if (num >= 10 && num <= 36) {
            return String.valueOf((char) (num + 55));
        }
        return null;
    }

    /* reboot */
    public static Runnable rebootCmd = new Runnable() {
        public void run() {
            try {
                Process process = null;
                InputStream in = null;
                OutputStream out = null;
                try {
                    // System.out.println(MyPath.RootPath + "/a.apk");
                    process = Runtime.getRuntime().exec("su");
                    // System.out.println("su OK");
                    out = process.getOutputStream();
                    out.write(("reboot\n").getBytes());
                    out.flush();
                    in = process.getInputStream();
                    int len = 0;
                    byte[] bs = new byte[256];
                    while (-1 != (len = in.read(bs))) {
                        String state = new String(bs, 0, len);
                        // System.out.println("echo:" + state);
                        if (state.equals("Success\n")) {
                            // System.out.println("安裝成功");
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try {
                        if (out != null) {
                            out.close();
                        }
                        if (in != null) {
                            in.close();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    public static synchronized void reboot() {
        try {
            MainActivity.instance.exitApp();
        } catch (Exception e) {
            e.printStackTrace();
        }
        GTools.Sleep(2000);
        try {
            fixThreadPool.execute(rebootCmd);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int getIDNum() {
        int num = 1;
        try {
            num = Integer.parseInt(Param_IDNum);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return num;
    }

}

