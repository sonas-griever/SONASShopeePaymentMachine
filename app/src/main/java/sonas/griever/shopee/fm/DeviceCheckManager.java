package sonas.griever.shopee.fm;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.net.Socket;

import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.fengchen.device.FCKC01Tools;
import sonas.griever.jcm.device.F53;
import sonas.griever.jcm.device.JCMID003;
import sonas.griever.jcm.device.JCMSH410;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.GCMBoxManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.obj.S3DLPack;
import sonas.griever.shopee.protocol.SonasProtocol;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.reader.SoyalReader;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.zxing.EPSONPrinter;

public class DeviceCheckManager {

    private Handler mHandler = null;
    private MainActivity mActivity;
    private DeviceInitListener mListener;

    public DeviceCheckManager(MainActivity activity, Handler handler, DeviceInitListener lis) {
        mActivity = activity;
        mHandler = handler;
        mListener = lis;
        initCheckDeviceStatus();
    }

    //
    public DefaultDialog01 initDeviceDialog;

    private final int ERR_MSG_TV_ID = 1000;
    private final int RECEIVE_COIN_TV_ID = 1001;
    private final int COIN_1_DISPENSE_TV_ID = 1002;
    private final int COIN_5_DISPENSE_TV_ID = 1003;
    private final int COIN_10_DISPENSE_TV_ID = 1004;
    private final int COIN_50_DISPENSE_TV_ID = 1005;
    private final int DBV500_TV_ID = 1006;
    private final int F53_TV_ID = 1007;
    private final int UBA_PRO_TV_ID = 1008;
    private final int PRINTER_TV_ID = 1009;
    private final int QRCODE_TV_ID = 1010;
    private final int SHOPEE_SERVER_TV_ID = 1011;
    private final int BUTTON_LAYOUT_ID = 2001;

    private static final int DEVICE_STATUS_NOT_NEED_CHECK = 0;
    private static final int DEVICE_STATUS_WAIT_CHECK = 1;
    private static final int DEVICE_STATUS_CHECK_OK = 2;
    private static final int DEVICE_STATUS_CHECK_ERROR = 3;
    private static final int DEVICE_STATUS_IGNORE = 4;

    private int CheckReceiveCoinStatus;
    private int CheckCoin1DispenseStatus;
    private int CheckCoin5DispenseStatus;
    private int CheckCoin10DispenseStatus;
    private int CheckCoin50DispenseStatus;
    private int CheckDBV500Status;
    private int CheckF53Status;
    private int CheckUBAProStatus;
    private int CheckPrinterStatus;
    private int CheckQRCodeStatus;
    private int CheckShopeeServerStatus;

    private int NowDeviceCheck = RECEIVE_COIN_TV_ID;

    // 初始化檢測設備狀態
    public void initCheckDeviceStatus() {

        CheckReceiveCoinStatus = ICheckApplication.Param_EnableReceiveCoin == 1 ? DEVICE_STATUS_WAIT_CHECK : DEVICE_STATUS_NOT_NEED_CHECK;
        CheckCoin1DispenseStatus = DEVICE_STATUS_WAIT_CHECK;
        CheckCoin5DispenseStatus = DEVICE_STATUS_WAIT_CHECK;
        CheckCoin10DispenseStatus = DEVICE_STATUS_WAIT_CHECK;
        CheckCoin50DispenseStatus = DEVICE_STATUS_WAIT_CHECK;
        CheckDBV500Status = DEVICE_STATUS_WAIT_CHECK;
        CheckF53Status = DEVICE_STATUS_WAIT_CHECK;
        CheckUBAProStatus = DEVICE_STATUS_WAIT_CHECK;
        CheckShopeeServerStatus = DEVICE_STATUS_WAIT_CHECK;

        switch (ICheckApplication.Param_PrinterModule) {
            case KioskSys.PRINTER_MODULE_RS232LIB:
            case KioskSys.PRINTER_MODULE_USBLIB:
            case KioskSys.PRINTER_MODULE_POSIFLEX:
            default:
                CheckPrinterStatus = DEVICE_STATUS_WAIT_CHECK;
                break;
        }

        switch (ICheckApplication.Param_QRCodeModule) {
            case KioskSys.QRCODE_MODULE_POSIFLEX_VCOM:
                CheckQRCodeStatus = DEVICE_STATUS_WAIT_CHECK;
                break;
        }


    }

    // 是否需檢查狀態
    private boolean isNeedCheckDeviceStatus(int s) {
        return s == DEVICE_STATUS_WAIT_CHECK;
    }

    // 是否已檢查完畢
    public boolean checkAllDeviceStatusDone() {
        if (isNeedCheckDeviceStatus(CheckReceiveCoinStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckCoin1DispenseStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckCoin5DispenseStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckCoin10DispenseStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckCoin50DispenseStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckDBV500Status)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckF53Status)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckUBAProStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckPrinterStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckQRCodeStatus)) {
            return false;
        }
        if (isNeedCheckDeviceStatus(CheckShopeeServerStatus)) {
            return false;
        }
        return true;
    }

    // 檢查設備狀態文字
    private void setDeviceStatusMsg(int id, String msg, int color) {
        try {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (initDeviceDialog != null) {
                            TextView tv = (TextView) initDeviceDialog.findView(id);
                            if (tv != null) {
                                tv.setText(msg);
                                tv.setTextColor(color);
                            }
                        }
                    } catch (Exception e) {
                    }
                }
            });
        } catch (Exception e) {
        }
    }

    // 顯示錯誤訊息
    private void setDeviceErrMsg(String msg) {
        try {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (initDeviceDialog != null) {
                            TextView tv = (TextView) initDeviceDialog.findView(ERR_MSG_TV_ID);
                            if (tv != null) {
                                if (msg != null) {
                                    tv.setText(msg);
                                    tv.setTextColor(mActivity.mDrawablePack.AlarmNoticeTextColor);
                                    tv.setVisibility(View.VISIBLE);
                                } else {
                                    tv.setVisibility(View.GONE);
                                }
                            }
                        }
                    } catch (Exception e) {
                    }
                }
            });
        } catch (Exception e) {
        }
    }

    // 更改設備檢測狀態
    private void setDeviceStatus(int status) {
        switch (NowDeviceCheck) {
            case RECEIVE_COIN_TV_ID:
                CheckReceiveCoinStatus = status;
                break;
            case COIN_1_DISPENSE_TV_ID:
                CheckCoin1DispenseStatus = status;
                break;
            case COIN_5_DISPENSE_TV_ID:
                CheckCoin5DispenseStatus = status;
                break;
            case COIN_10_DISPENSE_TV_ID:
                CheckCoin10DispenseStatus = status;
                break;
            case COIN_50_DISPENSE_TV_ID:
                CheckCoin50DispenseStatus = status;
                break;
            case DBV500_TV_ID:
                CheckDBV500Status = status;
                break;
            case F53_TV_ID:
                CheckF53Status = status;
                break;
            case UBA_PRO_TV_ID:
                CheckUBAProStatus = status;
                break;
            case PRINTER_TV_ID:
                CheckPrinterStatus = status;
                break;
            case QRCODE_TV_ID:
                CheckQRCodeStatus = status;
                break;
            case SHOPEE_SERVER_TV_ID:
                CheckShopeeServerStatus = status;
                break;
        }
    }

    // 顯示按紐列
    private void showDeviceStatusBtnLayout(boolean show) {
        try {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (initDeviceDialog != null) {
                            View v = initDeviceDialog.findView(BUTTON_LAYOUT_ID);
                            if (v != null) {
                                v.setVisibility(show ? View.VISIBLE : View.GONE);
                            }
                        }
                    } catch (Exception e) {
                    }
                }
            });
        } catch (Exception e) {
        }
    }


    private String getCoinDispenseStr(JCMSH410.JCMSH410Echo rios) {
        if (rios == null || !rios.isSuccess()) {
            return "偵測狀態失敗";
        }
        switch (rios.getError()) {
            case JCMSH410.ERROR_NORMAL:
                return null;
            case JCMSH410.ERROR_EMPTY_DETECTION:
                return "幣槽空了";
            case JCMSH410.ERROR_FULL_DETECTION:
                return "幣槽滿了";
            default:
                return JCMSH410.getErrorStr(rios.getError());
        }
//        return null;
    }

    public String getErrorType(JCMSH410.JCMSH410Echo rios) {
        if (rios != null && rios.isSuccess()) {
            return JCMSH410.getAlarmStatus(rios.getError());
        }
        return "ERROR";
    }

    public String getF53ErrorStr(String err_code) {
        if (err_code == null) {
            return "無回傳錯誤碼";
        }
        switch (err_code.substring(0, 2)) {
            case "03":
            case "04":
                return "Internal error";
            case "10":
                return "No 1st Cassette";
            case "14":
                return "No 5th Cassette";
            case "18":
                return "1st Cassette pick error";
            case "1C":
                return "5th Cassette pick error";
            case "20":
                return "No 2nd Cassette";
            case "24":
                return "No 6th Cassette";
            case "28":
                return "2nd Cassette pick error";
            case "2C":
                return "6th Cassette pick error";
            case "30":
                return "No 3rd Cassette";
            case "34":
                return "No 7th Cassette";
            case "38":
                return "3rd Cassette pick error";
            case "40":
                return "No 4th Cassette";
            case "44":
                return "No 8th Cassette";
            case "48":
                return "4th Cassette pick error";
            case "70":
                return "Medium remain";
            case "78":
                return "JAM (FDLSn～DFSS)";
            case "7A":
                return "JAM (DFSS～BPSx)";
            case "7B":
                return "JAM (DFSS～REJS)";
            case "82":
                return "Bill length error (long)";
            case "83":
                return "Bill length error (short)";
            case "84":
                return "Thickness error";
            case "85":
                return "Pick from another safe";
            case "86":
                return "Abnormal spacing";
            case "88":
                return "Count mismatch";
            case "89":
                return "Potentiometer error";
            case "B5":
                return "Reject box overflow";
            case "C0":
                return "Sequence error";
            case "C1":
                return "Download error";
            case "C2":
                return "Command received except RT, LD and LE";
            case "C3":
                return "Download error";
            case "E0":
                return "RAS command undefined";
            case "E1":
                return "Parameter not registered";
            case "E4":
                return "Bill information not provided";
            case "E5":
                return "Specification error";
            case "E6":
                return "Parameter ISO code error";
            case "E8":
                return "Bill length/ thickness information error";
            case "EA":
                return "Parameter error";
            case "EC":
                return "FS error";
            case "EE":
                return "Command format error";
            case "EF":
                return "Command execution is impossible.";
            case "F1":
                return "Over current error";
            case "F6":
                return "Log data check sum error";
            case "F8":
                return "Sensor error";
            case "FC":
                return "Illegal operation";
            case "FD":
                return "Power off during count ";
            default:
                return "其他錯誤(" + err_code + ")";
        }
    }

    // 執行檢查Flow
    private boolean checkDeviceStatusFlow() {
        if (isNeedCheckDeviceStatus(CheckReceiveCoinStatus)) {
            NowDeviceCheck = RECEIVE_COIN_TV_ID;
            if (!checkReceiveCoinStatus()) {
                CheckReceiveCoinStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, "ERROR", mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg("偵測狀態失敗");
                return false;
            }
            CheckReceiveCoinStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }

        if (isNeedCheckDeviceStatus(CheckCoin1DispenseStatus)) {
            NowDeviceCheck = COIN_1_DISPENSE_TV_ID;
            JCMSH410.JCMSH410Echo rios = checkCoinDispenseStatus(COIN_1_DISPENSE_TV_ID);
            String err = getCoinDispenseStr(rios);
            if (GTools.hasStringValue(err)) {
                CheckCoin1DispenseStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, getErrorType(rios), mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(err);
                return false;
            }
            CheckCoin1DispenseStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }

        if (isNeedCheckDeviceStatus(CheckCoin5DispenseStatus)) {
            NowDeviceCheck = COIN_5_DISPENSE_TV_ID;
            JCMSH410.JCMSH410Echo rios = checkCoinDispenseStatus(COIN_5_DISPENSE_TV_ID);
            String err = getCoinDispenseStr(rios);
            if (GTools.hasStringValue(err)) {
                CheckCoin5DispenseStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, getErrorType(rios), mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(err);
                return false;
            }
            CheckCoin5DispenseStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }

        if (isNeedCheckDeviceStatus(CheckCoin10DispenseStatus)) {
            NowDeviceCheck = COIN_10_DISPENSE_TV_ID;
            JCMSH410.JCMSH410Echo rios = checkCoinDispenseStatus(COIN_10_DISPENSE_TV_ID);
            String err = getCoinDispenseStr(rios);
            if (GTools.hasStringValue(err)) {
                CheckCoin10DispenseStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, getErrorType(rios), mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(err);
                return false;
            }

            CheckCoin10DispenseStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }

        if (isNeedCheckDeviceStatus(CheckCoin50DispenseStatus)) {
            NowDeviceCheck = COIN_50_DISPENSE_TV_ID;
            JCMSH410.JCMSH410Echo rios = checkCoinDispenseStatus(COIN_50_DISPENSE_TV_ID);
            String err = getCoinDispenseStr(rios);
            if (GTools.hasStringValue(err)) {
                CheckCoin50DispenseStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, getErrorType(rios), mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(err);
                return false;
            }

            CheckCoin50DispenseStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }

        if (isNeedCheckDeviceStatus(CheckUBAProStatus)) {
            NowDeviceCheck = UBA_PRO_TV_ID;
            JCMID003.ID003Echo rios = checkUBAProStatus();
            String error = rios != null ? rios.getErrorStr() : "偵測狀態失敗";

            if (GTools.hasStringValue(error)) {
                CheckUBAProStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, "ERROR", mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(error);
                return false;
            }
            CheckUBAProStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }

        if (isNeedCheckDeviceStatus(CheckDBV500Status)) {
            NowDeviceCheck = DBV500_TV_ID;
            JCMID003.ID003Echo rios = checkDBV500Status();
            String error = rios != null ? rios.getErrorStr() : "偵測狀態失敗";
            if (GTools.hasStringValue(error)) {
                CheckDBV500Status = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, "ERROR", mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(error);
                return false;
            }
            CheckDBV500Status = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }

        if (isNeedCheckDeviceStatus(CheckF53Status)) {
            NowDeviceCheck = F53_TV_ID;
            F53.F53Status rios = checkF53Status();
            String error = rios != null ? (rios.isSuccess() && !rios.isError() ? null : getF53ErrorStr(rios.ErrorCode)) : "偵測狀態失敗";
            if (GTools.hasStringValue(error)) {
                CheckF53Status = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, "ERROR", mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(error);
                return false;
            }
            CheckF53Status = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }


        if (isNeedCheckDeviceStatus(CheckPrinterStatus)) {
            NowDeviceCheck = PRINTER_TV_ID;
            int res = checkPrinterStatus();
            if (res != 0) {
                CheckPrinterStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, "ERROR", mActivity.mDrawablePack.AlarmNoticeTextColor);
                switch (res) {
                    case 2:
                        setDeviceErrMsg(mActivity.getLString("getPrinterNoPaper"));
                        break;
                    default:
                        setDeviceErrMsg("偵測狀態失敗");
                        break;
                }
                return false;
            }
            CheckPrinterStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }
        if (isNeedCheckDeviceStatus(CheckQRCodeStatus)) {
            NowDeviceCheck = QRCODE_TV_ID;
            if (!checkQRCodeStatus()) {
                CheckQRCodeStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                setDeviceStatusMsg(NowDeviceCheck, "ERROR", mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg("偵測狀態失敗");
                return false;
            }
            CheckQRCodeStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }
        if (isNeedCheckDeviceStatus(CheckShopeeServerStatus)) {
            NowDeviceCheck = SHOPEE_SERVER_TV_ID;
            ShopeeTools.ShopeeToken res_o = checkShopeeServerStatus();
            if (res_o == null || !res_o.isSuccess()) {
                CheckShopeeServerStatus = DEVICE_STATUS_CHECK_ERROR;
                showDeviceStatusBtnLayout(true);
                String err_msg = null;
                if (res_o != null) {
                    if (res_o.isHttpSuccess()) {
                        err_msg = "(" + res_o.retcode + ")";
                        if (GTools.hasStringValue(res_o.message)) {
                            err_msg += res_o.message;
                        }
                    } else {
                        err_msg = "(" + res_o.HttpCode + ")";
                        if (GTools.hasStringValue(res_o.Result)) {
                            err_msg += res_o.Result;
                        }
                    }
                } else {
                    err_msg = mActivity.getLString("getShopeeServerConnectFialed");
                }
                setDeviceStatusMsg(NowDeviceCheck, "ERROR", mActivity.mDrawablePack.AlarmNoticeTextColor);
                setDeviceErrMsg(err_msg);
                return false;
            }
            CheckShopeeServerStatus = DEVICE_STATUS_CHECK_OK;
            setDeviceStatusMsg(NowDeviceCheck, "OK", mActivity.mDrawablePack.NormalTextColor);
        }
        ReaderTools.Sleep(1000);
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                releaseInitDeviceDialog();
                initDeviceDialogDone();
            }
        });
        return true;
    }

    // 開始執行檢查Flow
    private void startCheckDeviceStatus() {
        showDeviceStatusBtnLayout(false);
        setDeviceErrMsg(null);
        new Thread() {
            @Override
            public void run() {
                super.run();
                try {
                    checkDeviceStatusFlow();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();
    }

    private S3DLPack mS3DLPack;

    private boolean unzipScannerUpdateFile(File dl_file) {
        try {
//            ICheckLog.insertICheckLog("下載完畢,準備清除舊檔案", ICheckLog.TYPE_NORMAL);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
//            setDeviceStatusMsg(NowDeviceCheck, "下載完畢,準備清除舊檔案", mActivity.mDrawablePack.NormalTextColor);
//            File dir = new File(KR160ScanService.kernalResourcePath);
//            if (!GFile.deleteFile(dir)) {
//                System.out.println("刪除舊檔案失敗");
//                setDeviceStatusMsg(NowDeviceCheck, "刪除舊檔案失敗", mActivity.mDrawablePack.AlarmNoticeTextColor);
//            }
//            dir = new File(KR160ScanService.kernalResourcePath);
//            if (!dir.exists()) {
//                dir.mkdirs();
//            }
//            setDeviceStatusMsg(NowDeviceCheck, "解壓檔案中", mActivity.mDrawablePack.NormalTextColor);
//            boolean zip_res = ICheckApplication.zipFileToPath(dl_file, KR160ScanService.kernalResourcePath);
//
//            try {
//                ICheckLog.insertICheckLog("解壓檔案:" + dl_file.getName() + " 結果:" + zip_res, ICheckLog.TYPE_NORMAL);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private GCMBoxManager.S3DLListener dlScanKernel_lis = new GCMBoxManager.S3DLListener() {

        @Override
        public void onSuccess(File dl_file) {

            mS3DLPack.DLStatus = true;
            mS3DLPack.DLFile = dl_file;
        }

        @Override
        public void onFailure(Exception e) {
            try {
                mS3DLPack.DLStatus = false;
//                ICheckLog.insertICheckLog("下載更新檔案失敗:" + e.getMessage(), ICheckLog.TYPE_NORMAL);
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }

        @Override
        public void onProgress(double p) {
            try {
                String p_str = ((((int) (p * 10000))) / 100f) + "";
                setDeviceStatusMsg(NowDeviceCheck, "下載更新檔案 " + (p_str + "%"), mActivity.mDrawablePack.NormalTextColor);
//                if (p < 1 && ProgressPosition > 10) {
//                    ProgressPosition = 0;
//                    JSONObject d_jobj = new JSONObject();
//                    d_jobj.put(MQTTSys.PROGRESS, p_str);
//                    addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_PROGRESS, d_jobj);
//                } else {
//                    ProgressPosition++;
//                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    };

    // 檢測投幣機
    private boolean checkReceiveCoinStatus() {
        try {
            FCKC01Tools.FCKC01Pack rios = SerialCoreManager.instance().coinReceiveThread.coinFCKC01RequestStatus();
            return rios != null && rios.isSuccess();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 檢測退幣機
    private JCMSH410.JCMSH410Echo checkCoinDispenseStatus(int id) {
        JCMSH410.JCMSH410Echo rios = null;
        try {
            switch (id) {
                case COIN_1_DISPENSE_TV_ID:
                    rios = SerialCoreManager.instance().coinDispenseHopper1Thread.backCoinQuerySet();
                    break;
                case COIN_5_DISPENSE_TV_ID:
                    rios = SerialCoreManager.instance().coinDispenseHopper5Thread.backCoinQuerySet();
                    break;
                case COIN_10_DISPENSE_TV_ID:
                    rios = SerialCoreManager.instance().coinDispenseHopper10Thread.backCoinQuerySet();
                    break;
                case COIN_50_DISPENSE_TV_ID:
                    rios = SerialCoreManager.instance().coinDispenseHopper50Thread.backCoinQuerySet();
                    break;
            }
//            if (rios != null) {
//                return rios.isSuccess();
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rios;
    }

    // 檢測UBAPro
    private JCMID003.ID003Echo checkUBAProStatus() {
        JCMID003.ID003Echo rios = null;
        try {
            rios = SerialCoreManager.instance().mainBillModuleThread.mainBillJCMQueryStatus();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rios;
    }

    // 檢測DBV500
    private JCMID003.ID003Echo checkDBV500Status() {
        JCMID003.ID003Echo rios = null;
        try {
            rios = SerialCoreManager.instance().billReceiveThread.billJCMQueryStatus();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rios;
    }

    // 檢測F53
    private F53.F53Status checkF53Status() {
        F53.F53Status rios = null;
        try {
            rios = SerialCoreManager.instance().billDispenseThread.backBillF53QueryStatus();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rios;
    }

    // 檢測QRCode
    private boolean checkQRCodeStatus() {
        try {
            switch (ICheckApplication.Param_QRCodeModule) {
                case KioskSys.QRCODE_MODULE_POSIFLEX_VCOM:
                    int res = mActivity.mPosiflexDeviceManager.checkQRCodePermission();
                    System.out.println("POSIFLEX checkQRCodeStatus:" + res);
                    return res == 0;
                default:
                    return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 檢測熱感機,0:正常,1:無連線,2:無紙,其他:異常
    private int checkPrinterStatus() {
        int res = 1;
        try {
            switch (ICheckApplication.Param_PrinterModule) {
                case KioskSys.PRINTER_MODULE_RS232LIB:
                case KioskSys.PRINTER_MODULE_USBLIB:
//                    break;
                case KioskSys.PRINTER_MODULE_POSIFLEX:
//                    res = mActivity.mPosiflexDeviceManager.checkPrinterPermission();
//                    if (ICheckApplication.Param_EnableRGBDevice == KioskSys.ENABLE_RGB_DEVICE_POSIFLEX) {
//                        if (res == 0)
//                            res = mActivity.mPosiflexDeviceManager.checkLEDDevicePermission();
//                    }
////                    res = SerialCoreManager.instance().printThread.queryPrinterStatus();
//                    break;
                default:
                    try {
                        SerialCoreManager.PrinterLock.lock();
                        try {
                            android_serialport_api.SerialPort sp = BaseFragment.openRS232Printer();
                            if (sp != null) {
                                try {
                                    int err = 0;
                                    while (err < 3) {
                                        byte[] r_bytes = EPSONPrinter.queryPrinterStatus(sp);
                                        if (r_bytes != null) {
                                            EPSONPrinter.PrinterStatus o = EPSONPrinter.PrinterStatus.parse(r_bytes);
                                            if (o != null && o.isOnline) {
                                                res = 0;
                                                break;
                                            }
                                        }
                                        err++;
                                        ReaderTools.Sleep(300);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                } finally {
//                                    if (sp != null && sp.isOpen()) {
//                                        sp.close();
//                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        GTools.Sleep(100);
                    } finally {
                        SerialCoreManager.PrinterLock.unlock();
                    }
//                    res = 0;
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            res = 1;
        }
        return res;
    }

    // 檢測PMSServer
    private ShopeeTools.ShopeeToken checkShopeeServerStatus() {
        ShopeeTools.ShopeeToken res_o = null;
        try {
            res_o = ShopeeTools.getToken(ICheckApplication.Param_ShopeeURL,
                    ICheckApplication.Param_ShopeeRegistAppKey,
                    ICheckApplication.Param_ShopeeRegistAppSecret);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return res_o;
    }

    // 檢測雲端盒
    private boolean checkCloudBoxStatus() {
        Socket client = null;
        boolean res = false;
        try {
            if (!GTools.hasStringValue(ICheckApplication.Param_GCMServerIP)) {
                return false;
            }
            try {
                client = SoyalReader.CreateSocket(ICheckApplication.Param_GCMServerIP, 2109);
                if (client != null) {
                    byte[] result = SonasProtocol.SendCmd(client, SonasProtocol.AckOKPackage);
                    if (result != null && result.length >= 7) {
                        res = true;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (client != null) {
                    client.close();
                    client = null;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return res;
    }

    // 顯示
    public void initDeviceDialog(boolean is_init) {
        System.out.println("initDeviceDialog");
        if (initDeviceDialog != null) {
            return;
        }

        final int CONFIRM = 100;
        final int CANCEL = 101;

        initDeviceDialog = new DefaultDialog01(mActivity);
//        initDeviceDialog.setOriginSize(-2, -2);
        initDeviceDialog.setDialogWidth(700);
        initDeviceDialog.MainLayout.setBackgroundResource(R.drawable.progress_dialog_bg);
        initDeviceDialog.MainLayout.setPadding(GSet.Margin50, GSet.Margin50, GSet.Margin50, GSet.Margin50);

        LinearLayout content_layout = new LinearLayout(mActivity);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.width = -1;
        content_layout.setLayoutParams(lparams);
        content_layout.setGravity(Gravity.CENTER);
        content_layout.setOrientation(LinearLayout.VERTICAL);
        initDeviceDialog.MainLayout.addView(content_layout);

        TextView title_tv = new TextView(mActivity);
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextSize(GSet.getScaleFloat(BaseFragment.BSubTitleSize));
        title_tv.setTextColor(Color.BLACK);
        title_tv.setText(mActivity.getLString(is_init ? "getSystemInitialization" : "getDeviceCheck"));
        content_layout.addView(title_tv);

        LinearLayout row_layout = null;
        TextView status_tv = null;

        if (isNeedCheckDeviceStatus(CheckReceiveCoinStatus)) {
            row_layout = getInitDeviceRow("投幣機偵測狀態中"
                    + "......", RECEIVE_COIN_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckCoin1DispenseStatus)) {
            row_layout = getInitDeviceRow("1元退幣機偵測狀態中"
                    + "......", COIN_1_DISPENSE_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckCoin5DispenseStatus)) {
            row_layout = getInitDeviceRow("5元退幣機偵測狀態中"
                    + "......", COIN_5_DISPENSE_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckCoin10DispenseStatus)) {
            row_layout = getInitDeviceRow("10元退幣機偵測狀態中"
                    + "......", COIN_10_DISPENSE_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckCoin50DispenseStatus)) {
            row_layout = getInitDeviceRow("50元退幣機偵測狀態中"
                    + "......", COIN_50_DISPENSE_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckUBAProStatus)) {
            row_layout = getInitDeviceRow("主鈔票模組偵測狀態中"
                    + "......", UBA_PRO_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckDBV500Status)) {
            row_layout = getInitDeviceRow("備用收鈔機偵測狀態中"
                    + "......", DBV500_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckF53Status)) {
            row_layout = getInitDeviceRow("備用找鈔機偵測狀態中"
                    + "......", F53_TV_ID);
            content_layout.addView(row_layout);
        }

        if (isNeedCheckDeviceStatus(CheckPrinterStatus)) {
            row_layout = getInitDeviceRow("熱感機偵測狀態中"
                    + "......", PRINTER_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckQRCodeStatus)) {
            row_layout = getInitDeviceRow("條碼掃描機偵測狀態中"
                    + "......", QRCODE_TV_ID);
            content_layout.addView(row_layout);
        }
        if (isNeedCheckDeviceStatus(CheckShopeeServerStatus)) {
            row_layout = getInitDeviceRow(mActivity.getLString("getShopeeServer")
                    + " " + mActivity.getLString("getDetecting") + "......", SHOPEE_SERVER_TV_ID);
            content_layout.addView(row_layout);
        }

        TextView msg_tv = new TextView(mActivity);
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        msg_tv.setLayoutParams(lparams);
        msg_tv.setTextSize(GSet.getScaleFloat(BaseFragment.MSubTitleSize));
        msg_tv.setTextColor(mActivity.mDrawablePack.AlarmNoticeTextColor);
        msg_tv.setMaxLines(5);
        msg_tv.setId(ERR_MSG_TV_ID);
        content_layout.addView(msg_tv);

        LinearLayout button_layout = new LinearLayout(mActivity);
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        button_layout.setLayoutParams(lparams);
        button_layout.setId(BUTTON_LAYOUT_ID);
        content_layout.addView(button_layout);
        button_layout.setVisibility(View.GONE);

        Button cancel_btn = BaseFragment.getDialogButton(mActivity, CANCEL, mActivity.getLString("getRetry"), 200, 6);
        lparams = (LinearLayout.LayoutParams) cancel_btn.getLayoutParams();
        lparams.setMargins(0, 0, GSet.Margin30, 0);
        cancel_btn.setOnClickListener(initDeviceDialog.BtnClickListener);
        cancel_btn.setTextSize(GSet.getScaleFloat(BaseFragment.MSubTitleSize));
        button_layout.addView(cancel_btn);

        Button comfirm_btn = BaseFragment.getDialogButton(mActivity, CONFIRM, mActivity.getLString("getIgnore"), 200, 6);
        lparams = (LinearLayout.LayoutParams) comfirm_btn.getLayoutParams();
        comfirm_btn.setOnClickListener(initDeviceDialog.BtnClickListener);
        comfirm_btn.setTextSize(GSet.getScaleFloat(BaseFragment.MSubTitleSize));
        button_layout.addView(comfirm_btn);

        initDeviceDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {

            @Override
            public void onClick(Dialog dialog, View v) {
                switch (v.getId()) {
                    case CONFIRM://忽略
                        setDeviceStatus(DEVICE_STATUS_IGNORE);
                        setDeviceStatusMsg(NowDeviceCheck, "IGNORE", mActivity.mDrawablePack.NormalTextColor);
                        if (!checkAllDeviceStatusDone()) {
                            startCheckDeviceStatus();
                            return;
                        }
                        break;
                    case CANCEL://重試
                        setDeviceStatus(DEVICE_STATUS_WAIT_CHECK);
                        setDeviceStatusMsg(NowDeviceCheck, "", mActivity.mDrawablePack.NormalTextColor);
                        startCheckDeviceStatus();
                        return;
                }
                initDeviceDialogDone();
                dialog.dismiss();
            }
        });

        initDeviceDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                initDeviceDialog = null;
            }
        });

        initDeviceDialog.setCanceledOnTouchOutside(false);
        initDeviceDialog.setCancelable(false);
        initDeviceDialog.show();

        startCheckDeviceStatus();
    }

    private void initDeviceDialogDone() {
//        mHandler.post(new Runnable() {
//            @Override
//            public void run() {
//
//            }
//        });
//        checkRecovery();
        if (mListener != null) {
            mListener.onEnd();
        }
    }

    private String getIPStr(String ip) {
        if (GTools.hasStringValue(ip)) {
            if (ip.length() > 15) {
                ip = ip.substring(0, 15) + "....";
            }
            return "(IP:" + ip + ")";
        }
        return "(IP:not set)";
    }

    private String getIPOnly(String ip) {
        try {
            if (GTools.hasStringValue(ip)) {
                if (ip.startsWith("http")) {
                    ip = ip.substring(ip.indexOf(":") + 3);
                }
                if (ip.indexOf("/") > 0) {
                    ip = ip.substring(0, ip.indexOf("/"));
                }
                if (ip.indexOf(":") > 0) {
                    return ip.substring(0, ip.indexOf(":"));
                }
                return ip;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private LinearLayout getInitDeviceRow(String title, int id) {
        LinearLayout row_layout = new LinearLayout(mActivity);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin20;
        row_layout.setLayoutParams(lparams);
        row_layout.setOrientation(LinearLayout.HORIZONTAL);
//        content_layout.addView(row_layout);

        TextView title_tv = new TextView(mActivity);
        lparams = GView.getLLParam();
        lparams.rightMargin = GSet.Margin30;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextSize(GSet.getScaleFloat(BaseFragment.MSubTitleSize));
        title_tv.setTextColor(mActivity.mDrawablePack.NormalTextColor);
        title_tv.setText(title);
        row_layout.addView(title_tv);

        TextView status_tv = new TextView(mActivity);
        lparams = GView.getLLParam();
        status_tv.setLayoutParams(lparams);
        status_tv.setTextSize(GSet.getScaleFloat(BaseFragment.MSubTitleSize));
        status_tv.setTextColor(mActivity.mDrawablePack.NormalTextColor);
        status_tv.setId(id);
        status_tv.setMaxLines(2);
        row_layout.addView(status_tv);

        return row_layout;
    }

    private void releaseInitDeviceDialog() {
        try {
            if (initDeviceDialog != null) {
                initDeviceDialog.dismiss();
                initDeviceDialog = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public interface DeviceInitListener {
        void onStart();

        void onEnd();
    }


}
