package sonas.griever.shopee.core;

import android.content.Context;

import com.pos.serialportsdk.SerialPortFunctions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import android_serialport_api.SerialPort;
import griever.app.obj.ActionPackage;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import sonas.griever.cash.obj.MoneyObj;
import sonas.griever.crf.device.DCS0003;
import sonas.griever.fengchen.device.FCKC01Tools;
import sonas.griever.jcm.device.F53;
import sonas.griever.jcm.device.F53.F53Status;
import sonas.griever.jcm.device.JCMID003;
import sonas.griever.jcm.device.JCMSH410;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.fm.PosiflexDeviceManager;
import sonas.griever.shopee.obj.AWSIotPublishLog;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.obj.param.KioskErrorRecord;
import sonas.griever.shopee.obj.param.ModuleLog;
import sonas.griever.shopee.obj.param.ShopeeErrorRecord;
import sonas.griever.shopee.protocol.HilleverMachineIo;
import sonas.griever.shopee.protocol.HilleverTools;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.sonas.paytool.obj.EDCMethod;
import sonas.griever.sonas.paytool.obj.TaishinS300RS232;
import sonas.griever.soyal.standard.obj.DeviceEventCode;
import sonas.griever.soyal.standard.obj.DeviceParam;
import sonas.griever.soyal.standard.obj.DeviceReserveStatus;
import sonas.griever.soyal.standard.obj.DeviceStatus;
import sonas.griever.soyal.standard.obj.F53Change;
import sonas.griever.soyal.standard.obj.HotelModule;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.obj.MQTTSys;
import sonas.griever.soyal.tool.HotelModuleTools;
import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.zxing.EPSONPrinter;

public class SerialCoreManager extends SerialCoreManagerBase {

    /* Line 881 Line 903 修改 */
    private static SerialCoreManager instance;

    public static SerialCoreManager instance() {
        return instance;
    }

    public static boolean isReady() {
        return instance != null;
    }

    public static boolean isInit() {
        if (isReady()) {
            return instance.initSuccess;
        }
        return false;
    }

    public static SerialCoreManager create(Context context) {
        if (instance == null) {
            instance = new SerialCoreManager(context);
        }
        return instance;
    }

    public static void destroy() {
        if (instance != null) {
            instance.stop();
            instance.releaseAll();
            instance = null;
        }
    }

    public static synchronized void reStart() {
        if (instance != null) {
            instance.stop();
            instance.init();
        }
    }

    public SerialCoreManager(Context context) {
        mContext = context;
        init();
    }

    static {
        DeviceReserveStatus.setDeviceReserveStatusListener(mDeviceReserveStatusListener);
    }

    public static GPIOManager getGPIOManager() {
        if (instance != null) {
            return instance.gpioCtrlManager;
        }
        return null;
    }

    protected void init() {

        NowMainBillMoneyObj = new MoneyObj();
        NowCoinMoneyObj = new MoneyObj();
        NowBillMoneyObj = new MoneyObj();
        LastCoinMoneyObj = new MoneyObj();
        LastBillMoneyObj = new MoneyObj();
        LastMainBillMoneyObj = new MoneyObj();
        NowBackCoinMoneyObj = new MoneyObj();
        NowBackBillMoneyObj = new MoneyObj();
        NowMainBackBillMoneyObj = new MoneyObj();
        NowCollectBillMoneyObj = new MoneyObj();
        NowBackCoin1Obj = new MoneyObj();
        NowBackCoin5Obj = new MoneyObj();
        NowBackCoin10Obj = new MoneyObj();
        NowBackCoin50Obj = new MoneyObj();

        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_crf_status, null);
            if (status_str != null) {
                NowCRFStatus = DCS0003.parseCRFAllStatus(new JSONObject(status_str));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_f53_status, null);
            if (status_str != null) {
                F53Status temp_ = new F53Status();
                NowF53Status = F53.parseF53Status(new JSONObject(status_str), temp_);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_f53_csts_count, null);
            if (status_str != null) {
                JSONArray jary = new JSONArray(status_str);
                if (jary != null && jary.length() > 0) {
                    NowF53Csts = new int[jary.length()];
                    for (int i = 0; i < jary.length(); i++) {
                        NowF53Csts[i] = jary.getInt(i);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_jcm_csts_count, null);
            if (status_str != null) {
                System.out.println("init jcm cst count:" + status_str);
                JSONArray jary = new JSONArray(status_str);
                if (jary != null && jary.length() > 0) {
                    NowJCMCstCount = new int[jary.length()];
                    for (int i = 0; i < jary.length(); i++) {
                        NowJCMCstCount[i] = jary.getInt(i);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        reloadF53Csts();

        ICheckApplication.getMainDB().updateAllKioskDeviceStatus();

        int module = KioskDevice.DeviceBillReceive;
        module = KioskDevice.DeviceCoin;
        DeviceCoinReceiveStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceCoinReceiveStatus == null) {
            DeviceCoinReceiveStatus = new KioskDeviceStatus(module);
        }
        module = KioskDevice.DeviceBillReceive;
        DeviceBillReceiveStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceBillReceiveStatus == null) {
            DeviceBillReceiveStatus = new KioskDeviceStatus(module);
        }
        module = KioskDevice.DeviceBackBill;
        DeviceBillDispenseStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceBillDispenseStatus == null) {
            DeviceBillDispenseStatus = new KioskDeviceStatus(module);
        }
        module = KioskDevice.DeviceQRCodeModule;
        DeviceQRCodeModuleStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceQRCodeModuleStatus == null) {
            DeviceQRCodeModuleStatus = new KioskDeviceStatus(module);
        }
        module = KioskDevice.DeviceLEDCtrl;
        DeviceLEDModuleStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceLEDModuleStatus == null) {
            DeviceLEDModuleStatus = new KioskDeviceStatus(module);
        }
        module = KioskDevice.DeviceDetectDevice;
        DeviceDetectDeviceStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceDetectDeviceStatus == null) {
            DeviceDetectDeviceStatus = new KioskDeviceStatus(module);
        }
        module = KioskDevice.DevicePatchNotice;
        DevicePatchNoticeStatus = ICheckApplication.getMainDB().getDeviceStatusByID(module);
        if (DevicePatchNoticeStatus == null) {
            DevicePatchNoticeStatus = new DeviceStatus(module);
        }

        module = KioskDevice.DeviceMainBillModule;
        DeviceMainBillModuleStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceMainBillModuleStatus == null) {
            DeviceMainBillModuleStatus = new KioskDeviceStatus(module);
        }

        module = KioskDevice.DeviceBackCoin1;
        DeviceBackCoin1Status = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceBackCoin1Status == null) {
            DeviceBackCoin1Status = new KioskDeviceStatus(module);
        }

        module = KioskDevice.DeviceBackCoin5;
        DeviceBackCoin5Status = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceBackCoin5Status == null) {
            DeviceBackCoin5Status = new KioskDeviceStatus(module);
        }

        module = KioskDevice.DeviceBackCoin10;
        DeviceBackCoin10Status = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceBackCoin10Status == null) {
            DeviceBackCoin10Status = new KioskDeviceStatus(module);
        }

        module = KioskDevice.DeviceBackCoin50;
        DeviceBackCoin50Status = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceBackCoin50Status == null) {
            DeviceBackCoin50Status = new KioskDeviceStatus(module);
        }

        module = KioskDevice.DeviceLockCtrl;
        DeviceLockCtrlStatus = ICheckApplication.getMainDB().getKioskDeviceStatusByID(module);
        if (DeviceLockCtrlStatus == null) {
            DeviceLockCtrlStatus = new KioskDeviceStatus(module);
        }

        initSuccess = true;

        {
            int err = 0;
            do {
                CoinReceiveRS232SP = isSerialOpen(CoinReceiveRS232SP, ICheckApplication.Param_ttyCoinReceiveRS232Name, SerialPort.PARITY_NONE);
                if (CoinReceiveRS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (CoinReceiveRS232SP == null && err < 4);

            err = 0;
            do {
                BillReceiveRS232SP = isSerialOpen(BillReceiveRS232SP, ICheckApplication.Param_ttyBillReceiveRS232Name, SerialPort.PARITY_EVEN);
                if (BillReceiveRS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (BillReceiveRS232SP == null && err < 4);

            err = 0;
            do {
                MainBillModuleRS232SP = isSerialOpen(MainBillModuleRS232SP, ICheckApplication.Param_ttyMainBillModuleRS232Name, SerialPort.PARITY_EVEN);
                if (MainBillModuleRS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (MainBillModuleRS232SP == null && err < 4);

            err = 0;
            do {
                BillDispenseRS232SP = isSerialOpen(BillDispenseRS232SP, ICheckApplication.Param_ttyBillDispenseRS232Name, 9600, SerialPort.PARITY_EVEN);
                if (BillDispenseRS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (BillDispenseRS232SP == null && err < 4);

            err = 0;
            do {
                CoinDispenseHopper1RS232SP = isSerialOpen(CoinDispenseHopper1RS232SP, ICheckApplication.Param_ttyBackCoinHopper1RS232Name, 9600, SerialPort.PARITY_NONE);
                if (CoinDispenseHopper1RS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (CoinDispenseHopper1RS232SP == null && err < 4);
            err = 0;
            do {
                CoinDispenseHopper2RS232SP = isSerialOpen(CoinDispenseHopper2RS232SP, ICheckApplication.Param_ttyBackCoinHopper2RS232Name, 9600, SerialPort.PARITY_NONE);
                if (CoinDispenseHopper2RS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (CoinDispenseHopper2RS232SP == null && err < 4);
            err = 0;
            do {
                CoinDispenseHopper3RS232SP = isSerialOpen(CoinDispenseHopper3RS232SP, ICheckApplication.Param_ttyBackCoinHopper3RS232Name, 9600, SerialPort.PARITY_NONE);
                if (CoinDispenseHopper3RS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (CoinDispenseHopper3RS232SP == null && err < 4);
            err = 0;
            do {
                CoinDispenseHopper4RS232SP = isSerialOpen(CoinDispenseHopper4RS232SP, ICheckApplication.Param_ttyBackCoinHopper4RS232Name, 9600, SerialPort.PARITY_NONE);
                if (CoinDispenseHopper4RS232SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (CoinDispenseHopper4RS232SP == null && err < 4);

            err = 0;
            do {
                switch (ICheckApplication.Param_QRCodeModule) {
                    case KioskSys.QRCODE_MODULE_RS232_NL:
                    case KioskSys.QRCODE_MODULE_BY_SCANNER:
                        QRCodeRS232SP = isSerialOpen(QRCodeRS232SP, ICheckApplication.Param_ttyQRCodeRS232Name, SerialPort.PARITY_NONE);
                        if (QRCodeRS232SP != null) break;
                        ReaderTools.Sleep(1000);
                        break;
                    case KioskSys.QRCODE_MODULE_POSIFLEX_VCOM:
                        break;
                }
                err++;
            } while (QRCodeRS232SP == null && err < 4);

            err = 0;
            do {
                LockCtrlRS485SP = isSerialOpen(LockCtrlRS485SP, ICheckApplication.Param_ttyLockCtrlRS485Name, 115200, SerialPort.PARITY_NONE);
                if (LockCtrlRS485SP != null) break;
                ReaderTools.Sleep(1000);
                err++;
            } while (LockCtrlRS485SP == null && err < 4);

        }


        SerialPort[] coin_sp_list = new SerialPort[4]; // 1,5,10,50
        checkBackCoinType(coin_sp_list, CoinDispenseHopper1RS232SP);
        checkBackCoinType(coin_sp_list, CoinDispenseHopper2RS232SP);
        checkBackCoinType(coin_sp_list, CoinDispenseHopper3RS232SP);
        checkBackCoinType(coin_sp_list, CoinDispenseHopper4RS232SP);

        System.out.println("init core CoinReceiveRS232SP:" + ICheckApplication.Param_ttyCoinReceiveRS232Name + ">" + (CoinReceiveRS232SP == null) + ",BillDispenseRS232SP:" + ICheckApplication.Param_ttyBillDispenseRS232Name + ">" + (BillDispenseRS232SP == null) + ",QRCodeRS232:" + ICheckApplication.Param_ttyQRCodeRS232Name + ">" + (QRCodeRS232SP == null));

        if (coinReceiveThread == null) {
            GTools.Sleep(10);
            coinReceiveThread = new SerialPortThread(KioskDevice.DeviceCoin);
            coinReceiveThread.start();
        }

        if (billReceiveThread == null) {
            GTools.Sleep(10);
            billReceiveThread = new SerialPortThread(KioskDevice.DeviceBillReceive);
            billReceiveThread.start();
        }

        if (billDispenseThread == null) {
            GTools.Sleep(10);
            billDispenseThread = new SerialPortThread(KioskDevice.DeviceBackBill);
            billDispenseThread.start();
        }

        if (mainBillModuleThread == null) {
            GTools.Sleep(10);
            mainBillModuleThread = new SerialPortThread(KioskDevice.DeviceMainBillModule);
            mainBillModuleThread.start();
        }

        if (coinDispenseHopper1Thread == null) {
            GTools.Sleep(10);
            coinDispenseHopper1Thread = new SerialPortThread(KioskDevice.DeviceBackCoin1, coin_sp_list[0]);
            coinDispenseHopper1Thread.start();
        }
        if (coinDispenseHopper5Thread == null) {
            GTools.Sleep(10);
            coinDispenseHopper5Thread = new SerialPortThread(KioskDevice.DeviceBackCoin5, coin_sp_list[1]);
            coinDispenseHopper5Thread.start();
        }
        if (coinDispenseHopper10Thread == null) {
            GTools.Sleep(10);
            coinDispenseHopper10Thread = new SerialPortThread(KioskDevice.DeviceBackCoin10, coin_sp_list[2]);
            coinDispenseHopper10Thread.start();
        }
        if (coinDispenseHopper50Thread == null) {
            GTools.Sleep(10);
            coinDispenseHopper50Thread = new SerialPortThread(KioskDevice.DeviceBackCoin50, coin_sp_list[3]);
            coinDispenseHopper50Thread.start();
        }

        if (qrCodeThread == null) {
            GTools.Sleep(10);
            qrCodeThread = new SerialPortThread(KioskDevice.DeviceQRCodeModule);
            qrCodeThread.start();
        }

        if (printThread == null) {
            GTools.Sleep(10);
            printThread = new SerialPortThread(KioskDevice.DevicePrinter);
            printThread.start();
        }

        if (lockCtrlThread == null) {
            GTools.Sleep(10);
            lockCtrlThread = new SerialPortThread(KioskDevice.DeviceLockCtrl);
            lockCtrlThread.start();
        }

        if (gpioCtrlManager == null) {
            gpioCtrlManager = new GPIOManager(mContext);
        }

        PatchManager.checkStatus(mContext, PatchManager.DEVICE_BACK_ONE_COIN);
        PatchManager.checkStatus(mContext, PatchManager.DEVICE_BACK_FIVE_COIN);
        PatchManager.checkStatus(mContext, PatchManager.DEVICE_BACK_TEN_COIN);
        PatchManager.checkStatus(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN);
        System.out.println("SerialCoreManager init end");
    }

    private int checkBackCoinType(SerialPort[] coin_sp_list, SerialPort sp) {
        int type = -1;
        try {
            if (sp != null) {
                JCMSH410.JCMSH410Echo o = JCMSH410.QueryHopperCoin(sp, 3);
                if (o != null && o.isSuccess()) {
                    if (o.Data != null) {
                        String name = new String(o.Data);
                        if (name.startsWith("TW050")) {
                            coin_sp_list[3] = sp;
//                            type = KioskDevice.DeviceBackCoin50;
                        } else if (name.startsWith("TW010")) {
                            coin_sp_list[2] = sp;
//                            type = KioskDevice.DeviceBackCoin10;
                        } else if (name.startsWith("TW005")) {
                            coin_sp_list[1] = sp;
//                            type = KioskDevice.DeviceBackCoin5;
                        } else if (name.startsWith("TW001")) {
                            coin_sp_list[0] = sp;
//                            type = KioskDevice.DeviceBackCoin1;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return type;
    }

    public void stop() {

        if (gpioCtrlManager != null) {
            gpioCtrlManager.destroy();
            gpioCtrlManager = null;
        }

        stopSerialPortThread(lockCtrlThread);
        lockCtrlThread = null;
        stopSerialPortThread(printThread);
        printThread = null;
        stopSerialPortThread(qrCodeThread);
        qrCodeThread = null;
        stopSerialPortThread(coinReceiveThread);
        coinReceiveThread = null;
        stopSerialPortThread(billReceiveThread);
        billReceiveThread = null;
        stopSerialPortThread(billDispenseThread);
        billDispenseThread = null;
        stopSerialPortThread(mainBillModuleThread);
        mainBillModuleThread = null;
        stopSerialPortThread(coinDispenseHopper1Thread);
        coinDispenseHopper1Thread = null;
        stopSerialPortThread(coinDispenseHopper5Thread);
        coinDispenseHopper5Thread = null;
        stopSerialPortThread(coinDispenseHopper10Thread);
        coinDispenseHopper10Thread = null;
        stopSerialPortThread(coinDispenseHopper50Thread);
        coinDispenseHopper50Thread = null;

        closePort(CoinReceiveRS232SP);
        closePort(BillReceiveRS232SP);
        closePort(BillDispenseRS232SP);
        closePort(MainBillModuleRS232SP);
        closePort(CoinDispenseHopper1RS232SP);
        closePort(CoinDispenseHopper2RS232SP);
        closePort(CoinDispenseHopper3RS232SP);
        closePort(CoinDispenseHopper4RS232SP);
        closePort(QRCodeRS232SP);

        CoinReceiveRS232SP = null;
        BillReceiveRS232SP = null;
        BillDispenseRS232SP = null;
        MainBillModuleRS232SP = null;
        CoinDispenseHopper1RS232SP = null;
        CoinDispenseHopper2RS232SP = null;
        CoinDispenseHopper3RS232SP = null;
        CoinDispenseHopper4RS232SP = null;
        QRCodeRS232SP = null;
    }

    private void stopSerialPortThread(SerialPortThread thread) {
        if (thread != null) {
            try {
                thread.setStop();
            } catch (Exception e) {
                e.printStackTrace();
            }
            thread = null;
        }
    }

    public void reloadF53Csts() {
        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_f53_cst_len_settings, null);
            if (status_str != null) {
                System.out.println("init cst len:" + status_str);
                JSONArray jary = new JSONArray(status_str);
                for (int i = 0; i < NowF53CstLenSettings.length && i < jary.length(); i++) {
                    NowF53CstLenSettings[i] = jary.getInt(i);
                }
            } else {
                {
                    int cst_num = 0;
                    int[] cst_settings = F53.getCstSettings(F53.CST_TYPE_TWD_100);
                    NowF53CstLenSettings[cst_num * 2] = cst_settings[0];
                    NowF53CstLenSettings[cst_num * 2 + 1] = cst_settings[1];
                }
                {
                    int cst_num = 1;
                    int[] cst_settings = F53.getCstSettings(F53.CST_TYPE_TWD_500);
                    NowF53CstLenSettings[cst_num * 2] = cst_settings[0];
                    NowF53CstLenSettings[cst_num * 2 + 1] = cst_settings[1];
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_f53_cst_thickness_settings, null);
            if (status_str != null) {
                System.out.println("init cst thickness:" + status_str);
                JSONArray jary = new JSONArray(status_str);
                for (int i = 0; i < NowF53CstThicknessSettings.length && i < jary.length(); i++) {
                    NowF53CstThicknessSettings[i] = jary.getInt(i);
                }
            } else {
                {
                    int cst_num = 0;
                    int[] cst_settings = F53.getCstSettings(F53.CST_TYPE_TWD_100);
                    NowF53CstThicknessSettings[cst_num] = cst_settings[2];
                }
                {
                    int cst_num = 1;
                    int[] cst_settings = F53.getCstSettings(F53.CST_TYPE_TWD_500);
                    NowF53CstThicknessSettings[cst_num] = cst_settings[2];
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void resetCoinReceiveRS232() {
        try {
            CoinReceiveRS232Lock.lock();
            if (CoinReceiveRS232SP != null) {
                try {
                    byte[] data = null;
                    do {
                        data = CoinReceiveRS232SP.readByte(512, 100);
                        if (data != null) {
                            System.out.println("clear:" + ReaderTools.ConvHex(data));
                        }
                    } while (data != null);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try {
                    closePort(CoinReceiveRS232SP);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                CoinReceiveRS232SP = null;
                ReaderTools.Sleep(500);
                CoinReceiveRS232SP = isSerialOpen(CoinReceiveRS232SP, ICheckApplication.Param_ttyCoinReceiveRS232Name, SerialPort.PARITY_NONE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                CoinReceiveRS232Lock.unlock();
            } catch (Exception e) {
            }
        }
    }

    public void resetBillReceiveRS232() {
        try {
            BillReceiveRS232Lock.lock();
            if (BillReceiveRS232SP != null) {
                try {
                    byte[] data = null;
                    do {
                        data = BillReceiveRS232SP.readByte(512, 100);
                        if (data != null) {
                            System.out.println("clear:" + ReaderTools.ConvHex(data));
                        }
                    } while (data != null);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try {
                    closePort(BillReceiveRS232SP);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                BillReceiveRS232SP = null;
                ReaderTools.Sleep(500);
                BillReceiveRS232SP = isSerialOpen(BillReceiveRS232SP, ICheckApplication.Param_ttyBillReceiveRS232Name, SerialPort.PARITY_EVEN);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                BillReceiveRS232Lock.unlock();
            } catch (Exception e) {
            }
        }
    }

    public void resetRS232BillDispense() {
        try {
            BillDispenseRS232Lock.lock();
            if (BillDispenseRS232SP != null) {
                try {
                    byte[] data = null;
                    do {
                        data = BillDispenseRS232SP.readByte(512, 100);
                        if (data != null) {
                            System.out.println("clear:" + ReaderTools.ConvHex(data));
                        }
                    } while (data != null);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try {
                    closePort(BillDispenseRS232SP);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                BillDispenseRS232SP = null;
                ReaderTools.Sleep(500);
                BillDispenseRS232SP = isSerialOpen(BillDispenseRS232SP, ICheckApplication.Param_ttyBillDispenseRS232Name, SerialPort.PARITY_EVEN);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                BillDispenseRS232Lock.unlock();
            } catch (Exception e) {
            }
        }
    }

    /* Serial G3 */
    public void releaseAll() {

    }

    public enum SerialAction {
        CardOut, CardOutTest, BackCoin, BackCoinCRF, CardReceive, CardLock, SetRTC, CheckVersion, //
        ResetBackCoin, RemainCoin, RejectCard, ReceiveCard, CtrlQRCodeModule, ImportCardOut, BillDispenseF53, //
        BackCoinCRFCustom, ResetHopperCRF, CheckFinishCRF, SetJPRobotVoice, StoreCard, DispenseCard, InitCardModule, //
        BillDispenseJCM, SetDisableReceiveCard, InitCardData, JCMSetCstCurrency, BillCollectJCM
    }

    public class SerialPortThread extends Thread {
        private int PRate = 5;

        /** 淹水、市電斷電要持續超過這段時間才發報 */
        private static final long LOCK_HOLD_ALARM_MS = 6000L;
        /** 有下開門或關門指令後，這段時間內的回饋變化不算異常開啟 */
        private static final long DOOR_COMMAND_IGNORE_MS = 10000L;
        private static final int LOCK_EVENT_WATER = 1201;
        private static final int LOCK_EVENT_MAINS = 1202;
        private static final int LOCK_EVENT_UPPER_DOOR = 1203;
        private static final int LOCK_EVENT_LOWER_DOOR = 1204;

        private long waterSince;
        private boolean waterAlarmed;
        private long mainsSince;
        private boolean mainsAlarmed;
        /** null 表示還沒有第一筆基準，不拿來判斷異常開啟 */
        private Boolean upperDoorWasOpen;
        private Boolean lowerDoorWasOpen;
        private boolean upperDoorAbnormal;
        private boolean lowerDoorAbnormal;
        private volatile long upperDoorCommandUntil;
        private volatile long lowerDoorCommandUntil;

        private boolean Stop = false;
        private boolean isOver = false;
        private JCMID003 jcmid003;// JCM收鈔機
        private int DeviceType;
        private String SerialPortName;
        private SerialPort mSerialPort;
        private List<ThreadAction> ActionList = new ArrayList<ThreadAction>();
        private List<DeviceParam> RPList = new ArrayList<DeviceParam>();

        private int NowState;

        class ThreadAction {

            public SerialAction Action;
            public Object Obj;

            public ThreadAction(SerialAction action, Object obj) {
                Action = action;
                Obj = obj;
            }

        }

        public SerialPortThread(int device_type) {
            this(device_type, null);
        }

        public SerialPortThread(int device_type, SerialPort sp) {
            DeviceType = device_type;
            jcmid003 = new JCMID003();
            mSerialPort = sp;
            if (sp != null)
                SerialPortName = sp.getPortName();
        }

        @Override
        public void run() {
            super.run();
            int flag = PRate;
            while (!Stop) {
                while (ActionList.size() > 0) {
                    ThreadAction ta_obj = null;
                    try {
                        ac_lock.lock();
                        ta_obj = ActionList.get(0);
                    } finally {
                        try {
                            ac_lock.unlock();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    try {
                        Object obj = ta_obj.Obj;
                        switch (ta_obj.Action) {
                            case BackCoinCRF:
//                                backCoinCRF(obj);
                                break;
                            case BackCoinCRFCustom:
//                                backCoinCRFCustom(obj);
                                break;
                            case BackCoin:
                                System.out.println("BackCoin");
                                switch (DeviceType) {
                                    case KioskDevice.DeviceBackCoin1:
                                        backCoin(obj, 1);
                                        break;
                                    case KioskDevice.DeviceBackCoin5:
                                        backCoin(obj, 5);
                                        break;
                                    case KioskDevice.DeviceBackCoin10:
                                        backCoin(obj, 10);
                                        break;
                                    case KioskDevice.DeviceBackCoin50:
                                        backCoin(obj, 50);
                                        break;
                                }
                                break;
//                            case BackCoinCRFCustomNew:
//                                backCoinCRFCustomNew(obj);
//                                break;
//                            case BackCashRCR8300:
//                                backCashRCR8300(obj);
//                                break;
//                            case BackCoinFCH6:
//                            case ClearCoinFCH6:
//                                backCoinFCH6(obj);
//                                break;
//                            case ResetHopperCRF:
//                                resetHopperCRF(obj);
//                                break;
//                            case SetCRFCashCount:
//                                setCRFCashCount(obj);
//                                break;
//                            case SetCRFOverFlowBoxCount:
//                                setCRFOverFlowBoxCount(obj);
//                                break;
//                            case QueryCRFEntryStatus:
//                                queryCRFEntryStatus(obj);
//                                break;
                            case JCMSetCstCurrency:
                                jcmSetCstCurrency(obj);
                                break;
//                            case JCMSetCstCount:
//                                jcmSetCstCount(obj);
//                                break;
//                            case JCMQueryCstCount:
//                                jcmQueryCstCount(obj);
//                                break;
                            case BillDispenseJCM:
                                billDispenseJCM(obj);
                                break;
                            case BillCollectJCM:
                                billCollectJCM(obj);
                                break;
                            case BillDispenseF53:
                                billDispenseF53(obj);
                                break;
                            default:
                                break;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    try {
                        ac_lock.lock();
                        ActionList.remove(0);
                    } finally {
                        try {
                            ac_lock.unlock();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                if (flag >= PRate) {
                    polling();
                    flag = 0;
                } else {
                    flag++;
                }
                GTools.Sleep(100);
            }
            isOver = true;
        }

        private void polling() {
            try {
                switch (DeviceType) {
                    case KioskDevice.DeviceCRFCoinModule:// 找投幣機
//                        backCoinFCH6Polling();
                        break;
                    case KioskDevice.DeviceCoin:// 投幣器
                        receiveCoinFCKC01Polling();
                        break;
                    case KioskDevice.DeviceBillReceive:// JCM紙鈔機ID003
                        receiveBillJCMPolling();
                        break;
                    case KioskDevice.DeviceMainBillModule:// JCM紙鈔機ID003
                        receiveMainBillJCMPolling();
                        break;
                    case KioskDevice.DeviceBackBill://
                        backBillF53Polling();
                        break;
                    case KioskDevice.DeviceQRCodeModule:// QRCode
                        qrCodePolling();
                        break;
                    case KioskDevice.DeviceBackCoin1://
                    case KioskDevice.DeviceBackCoin5://
                    case KioskDevice.DeviceBackCoin10://
                    case KioskDevice.DeviceBackCoin50://
                        pollingBackCoin();
                        break;
                    case KioskDevice.DevicePrinter:// Printer
//                        printerLibPolling();
                        break;
                    case KioskDevice.DeviceLockCtrl:// LockCtrl
                        pollingLockCtrl();
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private List<Byte> qrCodeDataList = new ArrayList<Byte>();
        private long lastQrCodeTime;

        /**
         * 讀取掃碼機序列埠。一筆資料以 0x0D 結尾，交給目前的掃描監聽。
         */
        private void qrCodePolling() {
            if (QRCodeRS232SP == null) {
                return;
            }
            QRCodeRS232Lock.lock();
            try {
                byte[] data = null;
                try {
                    data = QRCodeRS232SP.readByte(200);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (data != null) {
                    lastQrCodeTime = System.currentTimeMillis();
                    for (byte b : data) {
                        if (b == (byte) 0x0A) {
                            continue;
                        }
                        qrCodeDataList.add(b);
                    }
                    deliverQrCodeLine();
                }
                if (!qrCodeDataList.isEmpty() && System.currentTimeMillis() - lastQrCodeTime > 1000) {
                    qrCodeDataList.clear();
                }
            } finally {
                QRCodeRS232Lock.unlock();
            }
        }

        private void deliverQrCodeLine() {
            int end = -1;
            int size = qrCodeDataList.size();
            for (int i = 0; i < size; i++) {
                if (qrCodeDataList.get(i) == (byte) 0x0D) {
                    end = i;
                    break;
                }
            }
            if (end < 0) {
                return;
            }
            byte[] line = new byte[end];
            for (int i = 0; i < end; i++) {
                line[i] = qrCodeDataList.get(i);
            }
            List<Byte> remain = new ArrayList<Byte>();
            for (int i = end + 1; i < size; i++) {
                remain.add(qrCodeDataList.get(i));
            }
            qrCodeDataList = remain;
            String text = new String(line).trim();
            if (text.length() > 0 && mOnQRCodeScanListener != null) {
                mOnQRCodeScanListener.onScanned(text);
            }
        }

        /**
         * 門鎖
         */
        public HilleverTools.HilleverPack pollingLockCtrl() {
            HilleverTools.HilleverPack rios = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP != null) {
                    try {
                        rios = HilleverTools.heartbeat(LockCtrlRS485SP, 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
//                System.out.println("F53 checkConnect :"+connect);

                boolean is_need_push = false;

                boolean connect = rios != null && rios.isFormatOk();
                is_need_push = checkConnect(DeviceLockCtrlStatus, connect);

                if (connect) {
                    is_need_push |= refreshLockCtrlIoStatus();
                }

                if (is_need_push) {
                    pushLockCtrlStatus(DeviceLockCtrlStatus);
                }

            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        /**
         * 讀取接點狀態，有變化時寫入 DeviceLockCtrlStatus.OtherStatus1。
         * 呼叫端需已持有 LockCtrlRS485Lock。
         */
        private boolean refreshLockCtrlIoStatus() {
            if (LockCtrlRS485SP == null) {
                return false;
            }
            try {
                HilleverMachineIo.SensorInputs inputs = HilleverMachineIo.querySensorInputs(LockCtrlRS485SP, 0);
                int printerLock = HilleverMachineIo.queryPrinterLock(LockCtrlRS485SP, 0);
                if (inputs == null || printerLock < 0) {
                    return false;
                }
                evaluateLockCtrlAlarms(inputs);
                String json = HilleverMachineIo.toStatusJson(inputs, printerLock);
                if (!ReaderTools.isStringChange(DeviceLockCtrlStatus.OtherStatus1, json)) {
                    return false;
                }
                DeviceLockCtrlStatus.OtherStatus1 = json;
                ICheckApplication.getMainDB().updateKioskDeviceStatus(DeviceLockCtrlStatus);
                sendOnStatusChange(KioskDevice.DeviceLockCtrl, DeviceLockCtrlStatus);
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        /**
         * 淹水、市電斷電要持續超過 6 秒才發報。
         * 上門、下門沒有開或關指令時，由關變成開才發異常開啟。
         * 回饋位元 1 視為開。
         */
        private void evaluateLockCtrlAlarms(HilleverMachineIo.SensorInputs inputs) {
            long now = System.currentTimeMillis();
            if (inputs.waterIntrusion) {
                if (waterSince == 0) {
                    waterSince = now;
                } else if (!waterAlarmed && now - waterSince >= LOCK_HOLD_ALARM_MS) {
                    waterAlarmed = true;
                    reportLockAlarm(true, LOCK_EVENT_WATER, "淹水", "淹水警報", "檢查進水");
                }
            } else {
                waterSince = 0;
                if (waterAlarmed) {
                    waterAlarmed = false;
                    reportLockAlarm(false, LOCK_EVENT_WATER, "淹水", "水位恢復", null);
                }
            }
            if (inputs.powerCutNotify) {
                if (mainsSince == 0) {
                    mainsSince = now;
                } else if (!mainsAlarmed && now - mainsSince >= LOCK_HOLD_ALARM_MS) {
                    mainsAlarmed = true;
                    reportLockAlarm(true, LOCK_EVENT_MAINS, "市電", "市電斷電", "檢查市電");
                }
            } else {
                mainsSince = 0;
                if (mainsAlarmed) {
                    mainsAlarmed = false;
                    reportLockAlarm(false, LOCK_EVENT_MAINS, "市電", "市電恢復", null);
                }
            }
            upperDoorAbnormal = evaluateDoorOpen(inputs.upperElectricLock, upperDoorWasOpen,
                    upperDoorAbnormal, upperDoorCommandUntil, now, LOCK_EVENT_UPPER_DOOR, "上門");
            upperDoorWasOpen = inputs.upperElectricLock;
            lowerDoorAbnormal = evaluateDoorOpen(inputs.lowerElectricLock, lowerDoorWasOpen,
                    lowerDoorAbnormal, lowerDoorCommandUntil, now, LOCK_EVENT_LOWER_DOOR, "下門");
            lowerDoorWasOpen = inputs.lowerElectricLock;
        }

        private boolean evaluateDoorOpen(boolean open, Boolean wasOpen, boolean alarmed, long commandUntil,
                                         long now, int eventCode, String doorName) {
            if (wasOpen == null) {
                return alarmed;
            }
            if (!wasOpen && open && now >= commandUntil) {
                if (!alarmed) {
                    reportLockAlarm(true, eventCode, doorName, doorName + "異常開啟", "檢查門");
                    return true;
                }
            } else if (!open && alarmed) {
                reportLockAlarm(false, eventCode, doorName, doorName + "已關閉", null);
                return false;
            }
            return alarmed;
        }

        private void markUpperDoorCommand() {
            upperDoorCommandUntil = System.currentTimeMillis() + DOOR_COMMAND_IGNORE_MS;
        }

        private void markLowerDoorCommand() {
            lowerDoorCommandUntil = System.currentTimeMillis() + DOOR_COMMAND_IGNORE_MS;
        }

        private void reportLockAlarm(boolean error, int eventCode, String name, String message, String action) {
            BaseFragment.saveICheckLog(name + " " + message);
            if (error) {
                ShopeeErrorRecord.insertError(name, ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                        eventCode, message, ShopeeTools.ShopeeError.ERROR_TYPE_OTHER,
                        action, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_OTHER_ERROR, message);
            } else {
                ShopeeErrorRecord.insertError(name, ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                        eventCode, message, ShopeeTools.ShopeeError.ERROR_TYPE_OTHER,
                        null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_OTHER_ERROR, message);
            }
        }

        /**
         * 遠端斷電。送到 Port 3 的斷電控制，沒有對應的遠端復電。
         *
         * @return 控制板回應成功時為 true
         */
        public boolean remotePowerCut() {
            HilleverTools.HilleverPack rios = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP != null) {
                    try {
                        rios = HilleverMachineIo.remotePowerCut(LockCtrlRS485SP, 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios != null && HilleverTools.isOperationSuccess(rios);
        }

        public HilleverTools.HilleverPack ctrlManualDoor() {
            HilleverTools.HilleverPack rios = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP != null) {
                    try {
                        rios = HilleverTools.openManualDoor(LockCtrlRS485SP, 0, 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        public HilleverTools.HilleverPack ctrlCellLight(boolean ctrl) {
            markUpperDoorCommand();
            HilleverTools.HilleverPack rios = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP != null) {
                    try {
                        rios = HilleverTools.controlCellLight(LockCtrlRS485SP, 0, 0, ctrl ? 1 : 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        public HilleverTools.HilleverPack ctrlKitchenLight(boolean ctrl) {
            markLowerDoorCommand();
            HilleverTools.HilleverPack rios = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP != null) {
                    try {
                        rios = HilleverTools.controlKitchenLight(LockCtrlRS485SP, 0, 0, ctrl ? 1 : 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        /** 熱感機門鎖。協議只有開。 */
        public HilleverTools.HilleverPack ctrlPrinterLock() {
            return ctrlManualDoor();
        }

        /** 上門電插鎖。 */
        public HilleverTools.HilleverPack ctrlUpperElectricLock(boolean open) {
            return ctrlCellLight(open);
        }

        /** 下門電插鎖。 */
        public HilleverTools.HilleverPack ctrlLowerElectricLock(boolean open) {
            return ctrlKitchenLight(open);
        }

        /** 當場讀一次流道微動開關。 */
        public HilleverMachineIo.SensorInputs queryCurrentChuteInputs() {
            HilleverMachineIo.SensorInputs inputs = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP != null) {
                    try {
                        inputs = HilleverMachineIo.querySensorInputs(LockCtrlRS485SP, 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return inputs;
        }

        /** 上門磁吸鎖。 */
        public HilleverTools.HilleverPack ctrlUpperMagneticLock(boolean open) {
            HilleverTools.HilleverPack rios = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP != null) {
                    try {
                        rios = HilleverMachineIo.setUpperMagneticLock(LockCtrlRS485SP, 0, open);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        /**
         * 換補門鎖：同時開或關上門電插鎖、下門電插鎖、上門磁吸鎖。
         *
         * @return 三道都成功才是 true
         */
        public boolean ctrlPatchDoorLocks(boolean open) {
            markUpperDoorCommand();
            markLowerDoorCommand();
            HilleverTools.HilleverPack upper = null;
            HilleverTools.HilleverPack lower = null;
            HilleverTools.HilleverPack magnetic = null;
            try {
                LockCtrlRS485Lock.lock();
                if (LockCtrlRS485SP == null) {
                    return false;
                }
                try {
                    upper = HilleverMachineIo.setUpperElectricLock(LockCtrlRS485SP, 0, open);
                    lower = HilleverMachineIo.setLowerElectricLock(LockCtrlRS485SP, 0, open);
                    magnetic = HilleverMachineIo.setUpperMagneticLock(LockCtrlRS485SP, 0, open);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } finally {
                try {
                    LockCtrlRS485Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return lockCommandOk(upper) && lockCommandOk(lower) && lockCommandOk(magnetic);
        }

        private boolean lockCommandOk(HilleverTools.HilleverPack pack) {
            return pack != null && HilleverTools.isOperationSuccess(pack);
        }


        /**
         * JCM主收鈔機
         */
        public JCMID003.ID003Echo receiveMainBillJCMPolling() {
            return receiveMainBillJCMPolling(true);
        }

        public JCMID003.ID003Echo mainBillJCMQueryStatus() {
            JCMID003.ID003Echo rios = null;
            try {
                MainBillModuleRS232Lock.lock();
                if (MainBillModuleRS232SP != null) {
                    try {
                        rios = jcmid003.QueryStatus(MainBillModuleRS232SP);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    MainBillModuleRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        public JCMID003.ID003Echo receiveMainBillJCMPolling(boolean check_money_status) {
            JCMID003.ID003Echo rios = null;
            try {
                MainBillModuleRS232Lock.lock();

                if (MainBillModuleRS232SP != null) {
                    try {
                        rios = jcmid003.QueryStatus(MainBillModuleRS232SP);
                    } catch (Exception e) {
//                        e.printStackTrace();
                        System.out.println("MainBillModule Polling QueryStatus null");
                    }
                }

                boolean is_need_push = false;
                if (rios != null) {
                    is_need_push |= isJCMStatusChange(DeviceMainBillModuleStatus, rios);
                }
                boolean connect = rios != null;
                is_need_push |= checkConnect(DeviceMainBillModuleStatus, connect);

//                System.out.println("JCM checkConnect :"+connect);
                if (is_need_push) {
                    pushDeviceStatus(DeviceMainBillModuleStatus);
                }

                if (connect) {
                    try {
                        ReaderTools.Sleep(100);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                if (rios != null) {
                    boolean cmd_change = NowResCmd != rios.ResCmd;
                    if (cmd_change) {
                        NowResCmd = rios.ResCmd;
                        System.out.println("Polling Main ResCmd Change:" + ReaderTools.ByteToHexString(NowResCmd));
                        try {
                            ModuleLog.insertModuleLog("Main Bill Receiver QueryStatus change ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd) + ",Raw:" + ReaderTools.ConvHex(rios.RawData), DeviceType);
                        } catch (Exception e) {
                        }
                    }
                    boolean res = false;
                    switch (rios.ResCmd) {
                        case JCMID003.RES_CMD_POWER_UP:
                        case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                        case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                            try {
                                res = jcmid003.InitAcceptor(MainBillModuleRS232SP);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            if (cmd_change) {
                                switch (rios.ResCmd) {
                                    case JCMID003.RES_CMD_POWER_UP:
                                        ModuleLog.insertModuleLog("POWER UP SEND INIT:" + res, DeviceType);
                                        break;
                                    case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                                        ModuleLog.insertModuleLog("POWER UP BILL IN ACCEPTOR SEND INIT:" + res, DeviceType);
                                        break;
                                    case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                                        ModuleLog.insertModuleLog("POWER UP BILL IN STACKER SEND INIT:" + res, DeviceType);
                                        break;
                                }
                            }
                            break;
                        case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
                            try {
                                res = jcmid003.SetAcceptor(MainBillModuleRS232SP, false);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        case JCMID003.RES_CMD_VEND_VALID:
                            try {
                                jcmid003.SendAck(MainBillModuleRS232SP);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                            if (cmd_change) {
                                checkJCMCstsCount();
                            }
                            break;
                        default:
                            if (cmd_change) {
                                String data = "Main Bill QueryStatus ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd);
                                if (rios.ResData != null && rios.ResData.length > 0) {
                                    data += ",Data:" + ReaderTools.ConvHex(rios.ResData);
                                }
                                System.out.println(data);
                            }
                            break;
                    }
                }
                if (check_money_status && MoneyStatus == MONEY_STATUS_RECEIVE_MONEY || MoneyStatus == MONEY_STATUS_RECEIVE_BILL_ONLY) {
                    if (rios != null) {
                        switch (rios.ResCmd) {
                            case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                                try {
                                    jcmid003.SetAcceptor(MainBillModuleRS232SP, true);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;
                        }
                    }
                    receiveMainJCMBill();
                }
            } finally {
                try {
                    MainBillModuleRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        // 收鈔
        private void receiveMainJCMBill() {
            // System.out.println("receiveBill");
            try {
                ICheckLog.insertICheckLog("進入執行等待收鈔", ICheckLog.TYPE_NORMAL);
            } catch (Exception e) {
            }
            MainBillMoneyReceiveFlag = MONEY_RECEIVE_FLAG_ING;
            try {
                NowMainBillMoneyObj.clearMoney();
                pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_RECEIVE_BILL, NowMainBillMoneyObj);
            } catch (Exception e) {
                e.printStackTrace();
            }
            byte vend_valid_byte = 0;
            boolean is_over = false;
            boolean first_cmd_check = false;
            byte last_cmd = 0x00;
            while (!is_over && !Stop) {
                try {
                    JCMID003.ID003Echo rios = null;
                    try {
                        rios = jcmid003.QueryStatus(MainBillModuleRS232SP);
                    } catch (Exception e) {
//                        e.printStackTrace();
                        System.out.println("MainBillModule receive QueryStatus null");
                    }
                    if (!first_cmd_check) {
                        first_cmd_check = true;
                        String msg = null;
                        try {
                            if (rios == null) {
                                msg = "無回傳";
                            } else {
                                msg = ReaderTools.ByteToHexString(rios.ResCmd) + ",Raw:" + ReaderTools.ConvHex(rios.RawData);
                            }
                        } catch (Exception e) {
                        }
                        try {
                            ICheckLog.insertICheckLog("首次主收鈔查詢狀態:" + msg, ICheckLog.TYPE_NORMAL);
                        } catch (Exception e) {
                        }
                    } else {
                        try {
                            if (rios != null && rios.ResCmd != last_cmd) {
                                last_cmd = rios.ResCmd;
                                ICheckLog.insertICheckLog("主收鈔查詢狀態改變:" + ReaderTools.ByteToHexString(rios.ResCmd) + ",Raw:" + ReaderTools.ConvHex(rios.RawData), ICheckLog.TYPE_NORMAL);
                            }
                        } catch (Exception e) {
                        }
                    }
                    if (rios != null) {
                        if (isJCMStatusChange(DeviceMainBillModuleStatus, rios)) {
                            pushDeviceStatus(DeviceMainBillModuleStatus);
                        }
                        System.out.println("Main ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd));
                        switch (rios.ResCmd) {
                            case JCMID003.RES_CMD_POWER_UP:
                            case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                            case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                                try {
                                    jcmid003.InitAcceptor(MainBillModuleRS232SP);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;
                            case JCMID003.RES_CMD_VEND_VALID:
                                try {
                                    jcmid003.SendAck(MainBillModuleRS232SP);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;
                            case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                                try {
                                    jcmid003.SetAcceptor(MainBillModuleRS232SP, true);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                                    is_over = true;
                                }
                                break;
                            case JCMID003.RES_CMD_ESCROW: {
                                System.out.println("ESCROW:" + ReaderTools.ByteToHexString(rios.ResData[0]));
                                switch (rios.ResData[0]) {
                                    case (byte) 0x61:// TWD100
                                    case (byte) 0x62:// TWD200
                                    case (byte) 0x63:// TWD500
                                    case (byte) 0x64:// TWD/100
                                    case (byte) 0x65:// TWD/200
                                    case (byte) 0x66:// TWD/500
                                    case (byte) 0x67:// TWD/1000
                                    case (byte) 0x68:// TWD/2000
                                        try {
                                            boolean need_rcv_bill = needReceiveBillBy002E(rios.ResData[0]);
                                            if (need_rcv_bill && mOnMoneyListener != null) {
                                                try {
                                                    need_rcv_bill = mOnMoneyListener.needReceiveMainBill(convJCMMoney002E(rios.ResData[0]));
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                            if (need_rcv_bill) {
                                                boolean res = jcmid003.SendBillStack(MainBillModuleRS232SP);
                                                System.out.println("SendMainBillStack:" + res);
                                                ModuleLog.insertModuleLog("SEND MAIN BILL STACK:" + ReaderTools.ByteToHexString(rios.ResData[0])
                                                        + " " + res, DeviceType);
                                                if (res) {
                                                    vend_valid_byte = rios.ResData[0];
                                                }
                                            } else {
                                                boolean res = jcmid003.SendBillReturn(MainBillModuleRS232SP);
                                                System.out.println("SendMainBillReturn:" + res);
                                                ModuleLog.insertModuleLog("SEND MAIN BILL RETURN:" + ReaderTools.ByteToHexString(rios.ResData[0])
                                                        + " " + res, DeviceType);
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        break;
                                    default:
                                        break;
                                }
                                break;
                            }
                            case JCMID003.RES_CMD_STACKED: {
                                if (vend_valid_byte != 0) {
                                    int m_type = convJCMMoney002E(vend_valid_byte);
                                    checkJCMCstsCount();
                                    if (rios.ResData != null) {
                                        System.out.println("Main RC-bin Space No:"
                                                + ReaderTools.ByteToHexString(rios.ResData[0]));
                                    }
                                    switch (m_type) {
                                        case MoneyObj.BILL_100:
                                        case MoneyObj.BILL_200:
                                        case MoneyObj.BILL_500:
                                        case MoneyObj.BILL_1000:
                                        case MoneyObj.BILL_2000:
                                        case MoneyObj.BILL_5000:
                                        case MoneyObj.BILL_10000:
                                            if (rios.ResData != null) {
                                                switch (rios.ResData[0]) {
                                                    case 0x01:
                                                        NowMainBillMoneyObj.Cst1_Count++;
                                                        NowMainBillMoneyObj.subMoneyCountOnly(m_type, 1);
                                                        break;
                                                    case 0x02:
                                                        NowMainBillMoneyObj.Cst2_Count++;
                                                        NowMainBillMoneyObj.subMoneyCountOnly(m_type, 1);
                                                        break;
                                                    case 0x03:
                                                        NowMainBillMoneyObj.Cst3_Count++;
                                                        NowMainBillMoneyObj.subMoneyCountOnly(m_type, 1);
                                                        break;
                                                    case 0x04:
                                                        NowMainBillMoneyObj.Cst4_Count++;
                                                        NowMainBillMoneyObj.subMoneyCountOnly(m_type, 1);
                                                        break;
                                                }
                                            }
                                            NowMainBillMoneyObj.addMoney(m_type, 1);
                                            pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_RECEIVE_BILL, NowMainBillMoneyObj);
                                            try {
                                                if (mOnMoneyListener != null) {
                                                    mOnMoneyListener.onMainReceiveBill(convMoneyObj(NowMainBillMoneyObj));
                                                }
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            break;
                                        default:
                                            ModuleLog.insertModuleLog("MAIN BILL STACKED UNKNOW:" + ReaderTools.ByteToHexString(vend_valid_byte), DeviceType);
                                            break;
                                    }
                                    ModuleLog.insertModuleLog("MAIN BILL STACKED:" + ReaderTools.ByteToHexString(vend_valid_byte), DeviceType);
                                    System.out.println("Get Main Bill:" + ReaderTools.ByteToHexString(vend_valid_byte));
                                    vend_valid_byte = 0;
                                }
                                break;
                            }
                            case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
                                if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                                    is_over = true;
                                }
                                break;
                            default: {
                                boolean cmd_change = NowResCmd != rios.ResCmd;
                                if (cmd_change) {
                                    NowResCmd = rios.ResCmd;
                                }
                                if (cmd_change) {
                                    String data = null;
                                    if (rios.ResData != null) {
                                        data = ReaderTools.ConvHex(rios.ResData);
                                    }
                                    if (JCMID003.isJam(rios.ResCmd)) {
                                        KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_MODULE_JAM, "主收鈔卡鈔:" + data);
                                    }
                                    switch (rios.ResCmd) {
                                        case JCMID003.RES_CMD_REJECTING: {
                                            String data_str = null;
                                            if (data != null) {
                                                try {
                                                    data_str = JCMID003.getRejectingDataMsg(rios.ResData[0]);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                            String log_msg = "MAIN BILL REJECTING:"
                                                    + JCMID003.getErrorMsg(rios.ResCmd)
                                                    + ((data != null ? " > " + data : ""))
                                                    + ((data_str != null ? " > " + data_str : ""));
                                            ModuleLog.insertModuleLog(log_msg, DeviceType);
                                            ICheckLog.insertICheckLog(log_msg, ICheckLog.TYPE_NORMAL);
                                            break;
                                        }
                                        default: {
                                            if (JCMID003.isError(rios.ResCmd)) {
                                                if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                                                    is_over = true;
                                                }
                                                String log_msg = "MAIN RESPONSE ERROR CMD:" + JCMID003
                                                        .getErrorMsg(rios.ResCmd) + ((data != null ? " > " + data : ""));
                                                ModuleLog.insertModuleLog(log_msg, DeviceType);
                                                ICheckLog.insertICheckLog(log_msg, ICheckLog.TYPE_NORMAL);
                                            }
                                            break;
                                        }
                                    }
                                }
                                break;
                            }
                        }
                    } else {
                        if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                            is_over = true;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                GTools.Sleep(100);
            }
            try {
                jcmid003.SetAcceptor(MainBillModuleRS232SP, false);
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                LastMainBillMoneyObj = NowMainBillMoneyObj.getCopyMoneyObj();
                pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_RECEIVE_BILL_END, LastMainBillMoneyObj);
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                LastMainBillMoneyObj = NowMainBillMoneyObj.getCopyMoneyObj();
                ICheckLog.insertICheckLog("結束執行等待收鈔," + LastMainBillMoneyObj.getDumpStr(), ICheckLog.TYPE_NORMAL);
            } catch (Exception e) {
            }
//            try {
//                if (mOnMoneyListener != null) {
//                    mOnMoneyListener.onReceiveBill(convMoneyObj(LastBillMoneyObj));
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
            try {
                if (mOnMoneyListener != null) {
                    mOnMoneyListener.onMainReceiveBillEnd();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            MainBillMoneyReceiveFlag = MONEY_RECEIVE_FLAG_END;
            try {
                NowMainBillMoneyObj.clearMoney();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void billDispenseJCM(Object obj) {

            ActionPackage ap = (ActionPackage) obj;
            int[] csts_c = (int[]) ap.Obj1;
            int action = (Integer) ap.Obj3;
            HotelModuleTools.PayOutStatusCRF pos = null;
            StringBuilder sb = new StringBuilder();
            sb.append("billDispenseJCM ");
            sb.append("Cst1:");
            sb.append(csts_c[0]);
            sb.append(",");
            sb.append("Cst2:");
            sb.append(csts_c[1]);
            sb.append(",");
            sb.append("Cst3:");
            sb.append(csts_c[2]);
            sb.append(",");
            sb.append("Cst4:");
            sb.append(csts_c[3]);
            System.out.println(sb.toString());

            NowMainBackBillMoneyObj.clearMoney();

            int now_cst = 0;
            boolean payout_stop = false;
            while (now_cst < csts_c.length && !Stop && !payout_stop) {
                if (csts_c[now_cst] <= 0) {
                    now_cst++;
                    continue;
                }
                billDispenseJCM002ESP(now_cst + 1, csts_c[now_cst]);
                switch (MainBackMoneyStatusFlag) {
                    case HotelModuleTools.BackMoneyStatus.BACK_MONEY_STATUS_START:
                    case HotelModuleTools.BackMoneyStatus.BACK_MONEY_STATUS_DISPENSE:
                        break;
                    case HotelModuleTools.BackMoneyStatus.BACK_MONEY_STATUS_SUCCESS_AND_END:
                        break;
                    case HotelModuleTools.BackMoneyStatus.BACK_MONEY_STATUS_FAIL_AND_END:
                        payout_stop = true;
                        break;
                }
                now_cst++;
            }

            pos = convToPayOutStatusCRF(MainBackMoneyStatusFlag, NowMainBackBillMoneyObj);

            MainBackMoneyStatusFlag = HotelModuleTools.BackMoneyStatus.BACK_MONEY_STATUS_NORMAL;

            if (mOnMoneyListener != null) {
                mOnMoneyListener.onMainBillDispense(pos, action);
            }
        }

        private void billDispenseJCM002ESP(int space, int count) {
            System.out.println("Start billDispenseJCM002E");
            MainBackMoneyStatusFlag = BACK_MONEY_STATUS_START;
            boolean success = false;
            boolean stop = false;
            boolean is_send_dispense = false;

            int[] NowJCMCstSettings = new int[4];
            try {
                String status_str = GPref.getPrefString(mContext, R.string.pref_jcm_cst_type_settings, null);
                if (status_str != null) {
                    JSONArray jary = new JSONArray(status_str);
                    for (int i = 0; i < NowJCMCstSettings.length && i < jary.length(); i++) {
                        NowJCMCstSettings[i] = F53.getCstAmount(jary.getInt(i));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                // RS232Lock.lock();
                long now_time = System.currentTimeMillis();
                byte res_cmd = 0;
                int err_c = 0;
                while (!stop && !Stop && MainBackMoneyStatusFlag != BACK_MONEY_STATUS_STOP) {
                    try {
                        JCMID003.ID003Echo rios = null;
                        try {
                            rios = jcmid003.QueryStatus(MainBillModuleRS232SP);
                        } catch (ReaderTools.SerialException e) {
//                            e.printStackTrace();
                            System.out.println("MainBillModule Dispense QueryStatus null");
                        }
                        if (rios != null) {
                            err_c = 0;
                            boolean cmd_change = false;
                            if (res_cmd != rios.ResCmd) {
                                res_cmd = rios.ResCmd;
                                cmd_change = true;
                                String e_msg = "billDispenseJCM002E QueryStatus change:" + ReaderTools.ByteToHexString(rios.ResCmd);
                                try {
                                    e_msg += ",raw:" + ReaderTools.ConvHex(rios.RawData);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                if (rios.ResData != null && rios.ResData.length > 0) {
                                    e_msg += "," + ReaderTools.ConvHex(rios.ResData);
                                }
                                System.out.println(e_msg);
                                try {
//                                    addModuleLog(e_msg, KioskDevice.DeviceBackBill);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            // stop = true;
                            switch (rios.ResCmd) {
                                case JCMID003.RES_CMD_POWER_UP:
                                case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                                case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                                    try {
                                        jcmid003.InitAcceptor(MainBillModuleRS232SP);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
                                    try {
                                        jcmid003.SetAcceptor(MainBillModuleRS232SP, false);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                                    if (cmd_change) {
                                        checkJCMCstsCount();
                                    }
                                    if (!is_send_dispense) {
                                        JCMID003.ID003Echo t_res = null;
                                        switch (space) {
                                            case 1:
                                                try {
                                                    t_res = jcmid003.Payout(MainBillModuleRS232SP, count, 0);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                                break;
                                            case 2:
                                                try {
                                                    t_res = jcmid003.Payout(MainBillModuleRS232SP, 0, count);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                                break;
                                        }
                                        if (t_res != null && t_res.ResCmd == JCMID003.RES_CMD_RESPONSE_ACK) {
                                            is_send_dispense = true;
                                            try {
//                                                addModuleLog("Send Payout cst:" + space + " count:" + count, KioskDevice.DeviceBackBill);
                                                System.out.println("Send Payout cst:" + space + " count:" + count);
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        } else {
                                            stop = true;
                                            if (t_res != null) {
                                                String e_msg = "Main Send Payout ResCmd:" + ReaderTools.ByteToHexString(t_res.ResCmd);
                                                try {
                                                    e_msg += ",raw:" + ReaderTools.ConvHex(t_res.RawData);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                                if (t_res.ResData != null && t_res.ResData.length > 0) {
                                                    e_msg += "," + ReaderTools.ConvHex(t_res.ResData);
                                                }
                                                System.out.println(e_msg);
                                                BaseFragment.saveICheckLog(e_msg);
                                            } else {
                                                System.out.println("Send Payout null");
                                            }
                                        }
                                    } else {
                                        stop = true;
                                        System.out.println("ACCEPTOR_DISABLE is_send_dispense true stop");
                                    }
                                    break;
                                case JCMID003.RES_CMD_PAY_VALID:
                                    try {
                                        if (cmd_change) {
                                            int money = NowJCMCstSettings[space - 1];
                                            switch (space) {
                                                case 1:
                                                    NowMainBackBillMoneyObj.Cst1_Count++;
                                                    break;
                                                case 2:
                                                    NowMainBackBillMoneyObj.Cst2_Count++;
                                                    break;
                                            }
                                            NowMainBackBillMoneyObj.subMoneyCountOnly(MoneyObj.convMoneyType(money), 1);
                                            NowMainBackBillMoneyObj.addMoney(MoneyObj.convMoneyType(money), 1);
                                            try {
//                                                addModuleLog("PAY VALID", KioskDevice.DeviceBackBill);
                                                System.out.println("PAY VALID");
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        }
                                        jcmid003.SendAck(MainBillModuleRS232SP);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    if (mOnMoneyListener != null) {// 目前退鈔數量
                                        mOnMoneyListener.onBillDispensing(convToPayOutStatusCRF(MainBackMoneyStatusFlag, NowMainBackBillMoneyObj));
                                    }
                                    break;
                                case JCMID003.RES_CMD_PAY_STAY:
                                    try {
                                        success = true;
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case JCMID003.RES_CMD_PAYING:
                                    MainBackMoneyStatusFlag = BACK_MONEY_STATUS_DISPENSE;
                                    break;
                                case JCMID003.RES_CMD_COLLECTED:// 無法吐出將錢箱N壓入錢箱
                                    try {
                                        if (cmd_change) {
                                            if (rios.ResData != null) {
                                                switch (rios.ResData[0]) {
                                                    case 0x01:
                                                        NowMainBackBillMoneyObj.Cst1_Collection_Count++;
                                                        break;
                                                    case 0x02:
                                                        NowMainBackBillMoneyObj.Cst2_Collection_Count++;
                                                        break;
                                                    case 0x03:
                                                        NowMainBackBillMoneyObj.Cst3_Collection_Count++;
                                                        break;
                                                    case 0x04:
                                                        NowMainBackBillMoneyObj.Cst4_Collection_Count++;
                                                        break;
                                                }
                                            }
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                default: {
                                    if (cmd_change) {
                                        String data = null;
                                        if (rios.ResData != null) {
                                            data = ReaderTools.ConvHex(rios.ResData);
                                        }
                                        switch (rios.ResCmd) {
                                            case JCMID003.RES_CMD_COLLECTED: {
//                                                addModuleLog("DISPENSE BILL FAIL COLLECTED:" + ReaderTools.ByteToHexString(rios.ResCmd) + ((data != null ? " > " + data : "")), KioskDevice.DeviceBackBill);
                                                System.out.println("DISPENSE BILL FAIL COLLECTED:" + ReaderTools.ByteToHexString(rios.ResCmd) + ((data != null ? " > " + data : "")));
                                                break;
                                            }
                                            default: {
                                                if (JCMID003.isError(rios.ResCmd)) {
                                                    String ee_msg = "DISPENSE ERROR CMD:" + ReaderTools.ByteToHexString(rios.ResCmd) + ((data != null ? " > " + data : ""));
                                                    System.out.println(ee_msg);
//                                                    addModuleLog(ee_msg, KioskDevice.DeviceBackBill);
                                                    BaseFragment.saveICheckLog(ee_msg);
                                                    if (rios.ResCmd == JCMID003.RES_CMD_ERROR_RECYCLE_ERROR) {
                                                        JCMID003.ID003Echo e_res = null;
                                                        String e_msg = "Main RES_CMD 4C check QueryStatusEx";
                                                        try {
                                                            e_res = jcmid003.QueryStatusEx(MainBillModuleRS232SP);
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        try {
                                                            if (e_res != null) {
                                                                e_msg += " ResCmd:" + ReaderTools.ByteToHexString(e_res.ResCmd);
                                                                if (e_res.ResData != null && e_res.ResData.length > 0) {
                                                                    e_msg += "," + ReaderTools.ConvHex(e_res.ResData);
                                                                }
                                                                if (e_res.RawData != null && e_res.RawData.length > 0) {
                                                                    e_msg += ",Raw:" + ReaderTools.ConvHex(e_res.RawData);
                                                                }
                                                            } else {
                                                                e_msg += " res null";
                                                            }
                                                            if (e_res.ResData != null && e_res.ResData.length > 0) {
                                                                e_msg += "," + JCMID003.getRecyclerErrMsg(e_res.ResData[0]);
                                                            }
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        BaseFragment.saveICheckLog(e_msg);
                                                        System.out.println(e_msg);
//                                                        addModuleLog(e_msg, KioskDevice.DeviceBackBill);
                                                        stop = true;
                                                    } else if (rios.ResCmd == JCMID003.RES_CMD_ERROR_FAILURE) {
                                                        String e_msg = "RES_CMD 49 FAILURE";
                                                        try {
                                                            e_msg += " ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd);
                                                            if (rios.ResData != null && rios.ResData.length > 0) {
                                                                e_msg += "," + ReaderTools.ConvHex(rios.ResData);
                                                            }
                                                            if (rios.RawData != null && rios.RawData.length > 0) {
                                                                e_msg += ",Raw:" + ReaderTools.ConvHex(rios.RawData);
                                                            }
                                                            e_msg += "," + JCMID003.getFAILURE(rios.ResData[0]);
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        BaseFragment.saveICheckLog(e_msg);
                                                        System.out.println(e_msg);
//                                                        addModuleLog(e_msg, KioskDevice.DeviceBackBill);
                                                        stop = true;
                                                    } else if (rios.ResCmd == JCMID003.RES_CMD_ERROR_CHEATED) {
                                                        String e_msg = "RES_CMD " + ReaderTools.ByteToHexString(rios.ResCmd) + " FAILURE";
                                                        try {
                                                            e_msg += " ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd);
                                                            if (rios.ResData != null && rios.ResData.length > 0) {
                                                                e_msg += "," + ReaderTools.ConvHex(rios.ResData);
                                                            }
                                                            if (rios.RawData != null && rios.RawData.length > 0) {
                                                                e_msg += ",Raw:" + ReaderTools.ConvHex(rios.RawData);
                                                            }
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        BaseFragment.saveICheckLog(e_msg);
                                                        System.out.println(e_msg);
//                                                        addModuleLog(e_msg, KioskDevice.DeviceBackBill);
                                                        stop = true;
                                                    }
                                                }
                                                break;
                                            }
                                        }
                                    }
                                    break;
                                }
                            }
                        } else {
                            err_c++;
                            if (err_c > 3) {
                                stop = true;
                            }
//                            resetBillRS232();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (stop) {
                        break;
                    }
                    GTools.Sleep(100);
                }
            } finally {
                System.out.println("total out:" + NowMainBackBillMoneyObj.TotalMoney);
            }
            MainBackMoneyStatusFlag = success ? BACK_MONEY_STATUS_SUCCESS_AND_END : BACK_MONEY_STATUS_FAIL_AND_END;
            // NowBackMoneyObj.clearMoney();
        }

        // JCM設定錢箱幣別
        public int jcmSetCstCurrency(Object obj) {
            ActionPackage ap = (ActionPackage) obj;
            int[] currency = (int[]) ap.Obj1;

            int status = -1;
            byte[] conv_sp = new byte[currency.length];
            for (int i = 0; i < conv_sp.length; i++) {
                switch (currency[i]) {
                    case 100:
                        conv_sp[i] = JCMID003.CURRENCY_TW_100;
                        break;
                    case 200:
                        conv_sp[i] = JCMID003.CURRENCY_TW_200;
                        break;
                    case 500:
                        conv_sp[i] = JCMID003.CURRENCY_TW_500;
                        break;
                    case 1000:
                        conv_sp[i] = JCMID003.CURRENCY_TW_1000;
                        break;
                    case 2000:
                        conv_sp[i] = JCMID003.CURRENCY_TW_2000;
                        break;
                    default:
                        break;
                }
            }
            try {
                MainBillModuleRS232Lock.lock();
                JCMID003.ID003Echo rios = null;
                if (MainBillModuleRS232SP != null) {
                    try {
                        rios = jcmid003.QueryStatus(MainBillModuleRS232SP);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                try {
                    ReaderTools.Sleep(100);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (rios != null) {
                    switch (rios.ResCmd) {
                        case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                            try {
//                                byte sp1 = (byte) conv_sp[0];
//                                byte sp2 = (byte) conv_sp[1];
                                JCMID003.ID003Echo t_res = jcmid003.SetRecycleCurrency(MainBillModuleRS232SP, conv_sp);
                                if (t_res != null && t_res.isExSuccess()) {
                                    status = 0;
                                }
                                ModuleLog.insertModuleLog(
                                        "Main Csts SetRecycleCurrency "
                                                + ReaderTools.ConvHex(conv_sp)
                                                + " res:" + status, DeviceType);
                                System.out.println("Main Csts SetRecycleCurrency "
                                        + ReaderTools.ConvHex(conv_sp) + " res:"
                                        + status);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        default:
                            status = 2;
                            break;
                    }
                } else {
                    status = 1;
                }
            } finally {
                try {
                    MainBillModuleRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
//                try {
//                    pushStatRes(MQTTSys.STAT_SET_JCM_CST_CURRENCY_RES, status);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//                try {
//                    if (listener != null) {
//                        listener.doAction(status);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
            }
            return status;
        }

        private void billCollectJCM(Object obj) {
            ActionPackage ap = (ActionPackage) obj;
//            int space = (int) ap.Obj1;

            for (int i = 0; i < 4; i++) {
                int space = i + 1;

                StringBuilder sb = new StringBuilder();
                sb.append("CollectJCM ");
                sb.append("space:");
//            sb.append(space);
                System.out.println(sb.toString());

                CollectBillStatus = COLLECT_MONEY_STATUS_START;
                NowCollectBillMoneyObj.clearMoney();

                billCollectJCM002E(space);

                try {
//                pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_BACK_BILL_END, NowBackBillMoneyObj);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (mOnMoneyListener != null) {
                    try {
                        HotelModuleTools.PayOutStatusCRF r_obj = new HotelModuleTools.PayOutStatusCRF();
                        r_obj.BackMoneyStatus = CollectBillStatus;
                        r_obj.PayoutTotal = NowCollectBillMoneyObj.TotalMoney;
                        r_obj.mMoneyStatus = convToMoneyStatus(NowCollectBillMoneyObj);
                        mOnMoneyListener.onBillCollect(space, r_obj);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                ReaderTools.Sleep(10);
            }
        }

        private void billCollectJCM002E(int space) {
            System.out.println("Start billCollectJCM002E");
            boolean success = false;
            boolean stop = false;
            boolean is_send_collect = false;
            int[] NowJCMCstSettings = new int[4];
            int send_err = 0;
            int err_c = 0;
            try {
                String status_str = GPref.getPrefString(mContext, R.string.pref_jcm_cst_type_settings, null);
                if (status_str != null) {
                    JSONArray jary = new JSONArray(status_str);
                    for (int i = 0; i < NowJCMCstSettings.length && i < jary.length(); i++) {
                        NowJCMCstSettings[i] = F53.getCstAmount(jary.getInt(i));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                MainBillModuleRS232Lock.lock();
                long now_time = System.currentTimeMillis();
                byte res_cmd = 0;
                boolean is_retry = false; // 重試送出退款
                while (!stop && !Stop && CollectBillStatus != COLLECT_MONEY_STATUS_STOP) {
                    try {
                        JCMID003.ID003Echo rios = null;
                        try {
                            rios = jcmid003.QueryStatus(MainBillModuleRS232SP);
                        } catch (ReaderTools.SerialException e) {
//                            e.printStackTrace();
                            System.out.println("MainBillModule Collect QueryStatus null");
                        }
                        if (rios != null) {
                            err_c = 0;
                            boolean cmd_change = false;
                            if (res_cmd != rios.ResCmd) {
                                res_cmd = rios.ResCmd;
                                cmd_change = true;
                                String e_msg = "billCollectJCM002E QueryStatus change:"
                                        + ReaderTools.ByteToHexString(rios.ResCmd);
                                try {
                                    e_msg += ",raw:" + ReaderTools.ConvHex(rios.RawData);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                if (rios.ResData != null && rios.ResData.length > 0) {
                                    e_msg += "," + ReaderTools.ConvHex(rios.ResData);
                                }
                                System.out.println(e_msg);
                            }
                            if (isJCMStatusChange(DeviceMainBillModuleStatus, rios)) {
                                pushDeviceStatus(DeviceMainBillModuleStatus);
                            }
                            // stop = true;
                            switch (rios.ResCmd) {
                                case JCMID003.RES_CMD_POWER_UP:
                                case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                                case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                                    try {
                                        jcmid003.InitAcceptor(MainBillModuleRS232SP);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
                                    try {
                                        jcmid003.SetAcceptor(MainBillModuleRS232SP, false);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                                    if (cmd_change) {
                                        checkJCMCstsCount();
                                    }
                                    if (!is_send_collect) {
                                        JCMID003.ID003Echo t_res = null;
                                        try {
                                            t_res = jcmid003.CollectAll(MainBillModuleRS232SP, space);
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }

                                        if (t_res != null && t_res.ResCmd == JCMID003.RES_CMD_RESPONSE_ACK) {
                                            is_send_collect = true;
                                            try {
                                                ModuleLog.insertModuleLog("Main Send CollectAll cst:" + space, DeviceType);
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        } else {
                                            stop = true;
                                            try {
                                                ModuleLog.insertModuleLog("Main Send CollectAll Fail cst:" + space, DeviceType);
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            if (t_res != null) {
                                                String e_msg = "Main Send CollectAll ResCmd:" + ReaderTools.ByteToHexString(t_res.ResCmd);
                                                try {
                                                    e_msg += ",raw:" + ReaderTools.ConvHex(t_res.RawData);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                                if (t_res.ResData != null && t_res.ResData.length > 0) {
                                                    e_msg += "," + ReaderTools.ConvHex(t_res.ResData);
                                                }
                                                System.out.println(e_msg);
                                                ICheckLog.insertICheckLog(e_msg);
                                            } else {
                                                System.out.println("Main Send CollectAll null");
                                            }
                                        }
                                    } else {
                                        stop = true;
                                        System.out.println("ACCEPTOR_DISABLE is_send_collect true stop");
                                    }
                                    break;
                                case JCMID003.RES_CMD_PAY_VALID:
                                    break;
                                case JCMID003.RES_CMD_PAY_STAY:
                                    try {
                                        success = true;
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case JCMID003.RES_CMD_COLLECTING:
                                    BackBillStatus = COLLECT_MONEY_STATUS_COLLECTING;
                                    break;
                                case JCMID003.RES_CMD_COLLECTED:// 無法吐出將錢箱N壓入錢箱
                                    try {
                                        if (cmd_change) {
                                            int money = NowJCMCstSettings[space - 1];
                                            System.out.println("COLLECTED:" + money);
                                            if (rios.ResData != null) {
                                                System.out.println("COLLECTED ResData:" + ReaderTools.ByteToHexString(rios.ResData[0]));
                                                switch (rios.ResData[0]) {
                                                    case 0x01:
                                                        NowCollectBillMoneyObj.Cst1_Collection_Count++;
                                                        break;
                                                    case 0x02:
                                                        NowCollectBillMoneyObj.Cst2_Collection_Count++;
                                                        break;
                                                    case 0x03:
                                                        NowCollectBillMoneyObj.Cst3_Collection_Count++;
                                                        break;
                                                    case 0x04:
                                                        NowCollectBillMoneyObj.Cst4_Collection_Count++;
                                                        break;
                                                }
                                                NowCollectBillMoneyObj.subMoneyCountOnly(MoneyObj.convMoneyType(money), 1);
                                                NowCollectBillMoneyObj.addMoney(MoneyObj.convMoneyType(money), 1);
                                                try {
                                                    ModuleLog.insertModuleLog("PAY VALID", DeviceType);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                                if (cmd_change) {
                                                    checkJCMCstsCount();
                                                }
                                            }
//                                            pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_BACK_BILL, NowBackBillMoneyObj);
                                            sendBillCollecting(space, NowCollectBillMoneyObj);
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                default: {
                                    if (cmd_change) {
                                        String data = null;
                                        if (rios.ResData != null) {
                                            data = ReaderTools.ConvHex(rios.ResData);
                                        }
                                        switch (rios.ResCmd) {
                                            case JCMID003.RES_CMD_COLLECTED: {
                                                ModuleLog.insertModuleLog(
                                                        "BILL FAIL COLLECTED:"
                                                                + ReaderTools.ByteToHexString(rios.ResCmd)
                                                                + ((data != null ? " > " + data : "")),
                                                        DeviceType);
                                                break;
                                            }
                                            default: {
                                                if (JCMID003.isError(rios.ResCmd)) {
                                                    String ee_msg = "Main COLLECTED ERROR CMD:" + ReaderTools.ByteToHexString(rios.ResCmd) + ((data != null ? " > " + data : ""));
                                                    ModuleLog.insertModuleLog(ee_msg, DeviceType);
                                                    ICheckLog.insertICheckLog(ee_msg);
                                                    if (rios.ResCmd == JCMID003.RES_CMD_ERROR_RECYCLE_ERROR) {
                                                        JCMID003.ID003Echo e_res = null;
                                                        String e_msg = "Main RES_CMD 4C check QueryStatusEx";
                                                        try {
                                                            e_res = jcmid003.QueryStatusEx(MainBillModuleRS232SP);
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        try {
                                                            if (e_res != null) {
                                                                e_msg += " ResCmd:" + ReaderTools.ByteToHexString(e_res.ResCmd);
                                                                if (e_res.ResData != null && e_res.ResData.length > 0) {
                                                                    e_msg += "," + ReaderTools.ConvHex(e_res.ResData);
                                                                }
                                                                if (e_res.RawData != null && e_res.RawData.length > 0) {
                                                                    e_msg += ",Raw:" + ReaderTools.ConvHex(e_res.RawData);
                                                                }
                                                            } else {
                                                                e_msg += " res null";
                                                            }
                                                            if (e_res.ResData != null && e_res.ResData.length > 0) {
                                                                e_msg += "," + JCMID003.getRecyclerErrMsg(e_res.ResData[0]);
                                                            }
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        System.out.println(e_msg);
                                                        ICheckLog.insertICheckLog(e_msg);
                                                        ModuleLog.insertModuleLog(e_msg, DeviceType);
                                                        stop = true;
                                                    } else if (rios.ResCmd == JCMID003.RES_CMD_ERROR_FAILURE) {
                                                        String e_msg = "RES_CMD 49 FAILURE";
                                                        try {
                                                            e_msg += " ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd);
                                                            if (rios.ResData != null && rios.ResData.length > 0) {
                                                                e_msg += "," + ReaderTools.ConvHex(rios.ResData);
                                                            }
                                                            if (rios.RawData != null && rios.RawData.length > 0) {
                                                                e_msg += ",Raw:" + ReaderTools.ConvHex(rios.RawData);
                                                            }
                                                            e_msg += "," + JCMID003.getFAILURE(rios.ResData[0]);
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        ICheckLog.insertICheckLog(e_msg);
                                                        ModuleLog.insertModuleLog(e_msg, DeviceType);
                                                        stop = true;
                                                    } else if (rios.ResCmd == JCMID003.RES_CMD_ERROR_CHEATED) {
                                                        String e_msg = "RES_CMD " + ReaderTools.ByteToHexString(rios.ResCmd) + " FAILURE";
                                                        try {
                                                            e_msg += " ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd);
                                                            if (rios.ResData != null && rios.ResData.length > 0) {
                                                                e_msg += "," + ReaderTools.ConvHex(rios.ResData);
                                                            }
                                                            if (rios.RawData != null && rios.RawData.length > 0) {
                                                                e_msg += ",Raw:" + ReaderTools.ConvHex(rios.RawData);
                                                            }
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                        ICheckLog.insertICheckLog(e_msg);
                                                        ModuleLog.insertModuleLog(e_msg, DeviceType);
                                                        stop = true;
                                                    }
                                                }
                                                break;
                                            }
                                        }
                                    }
                                    break;
                                }
                            }
                        } else {
                            err_c++;
                            if (err_c > 3) {
                                stop = true;
                            }
//                            resetRS232JCM();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (stop) {
                        break;
                    }
                    GTools.Sleep(300);
                }
            } finally {
                System.out.println("total out:" + NowCollectBillMoneyObj.TotalMoney);
                try {
                    MainBillModuleRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            CollectBillStatus = is_send_collect ? COLLECT_MONEY_STATUS_SUCCESS_AND_END
                    : COLLECT_MONEY_STATUS_FAIL_AND_END;
        }

        public void sendBillCollecting(int space, MoneyObj o) {
            try {
                if (mOnMoneyListener != null) {
                    HotelModuleTools.PayOutStatusCRF r_obj = new HotelModuleTools.PayOutStatusCRF();
                    r_obj.BackMoneyStatus = CollectBillStatus;
                    r_obj.PayoutTotal = NowCollectBillMoneyObj.TotalMoney;
                    r_obj.mMoneyStatus = convToMoneyStatus(o);
                    mOnMoneyListener.onBillCollecting(space, r_obj);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        /**
         * Posiflex熱感機狀態
         */
        public void printerPosiflexPolling() {
            EPSONPrinter.PrinterStatus res = null;
            byte[] r_bytes = null;
            boolean alarm_status = false;
            boolean conn = false;
            SerialPort mSP = null;
            try {
                PrinterLock.lock();
                try {
                    mSP = BaseFragment.openRS232Printer();
                    if (mSP != null) {
                        try {
                            r_bytes = EPSONPrinter.queryPrinterStatus(mSP);
                            if (r_bytes != null) {
                                res = EPSONPrinter.PrinterStatus.parse(r_bytes);
                                conn = res != null;
                            }
                        } catch (Exception e) {
                            throw e;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
                GTools.Sleep(100);
            } finally {
                try {
                    if (mSP != null) {
                        mSP.close();
                        mSP = null;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                PrinterLock.unlock();
            }

            if (checkConnect(DevicePrinterStatus, conn) && !conn) {
            }


            if (!conn) {
                System.out.println(System.currentTimeMillis() + " queryPrinterStatus res null :" + (r_bytes == null ? "byte null" : ReaderTools.ConvHex(r_bytes)));
            } else {

            }

            if (res != null && res.isOnline) {
                if (!res.isPaperOut) {
                    alarm_status = true;
                } else {
                    alarm_status = false;
                }
            }


            if (GTools.checkIsSameStr(DevicePrinterStatus.OtherStatus1, String.valueOf(alarm_status), false)) {
                DevicePrinterStatus.OtherStatus1 = String.valueOf(alarm_status);
                ICheckApplication.getMainDB().updateKioskDeviceStatus(DevicePrinterStatus);
                UploadIOTDataService.CheckDataNow();
                if (alarm_status) {
//                    DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_PRINT_NEAR_EMPTY, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Printer]" + "paper empty or not connect");
//                    AWSIotNotifyLog.addKioskHighNotify("熱感機沒紙或未連線");
                }
                sendOnStatusChange(KioskDevice.DevicePrinter, DevicePrinterStatus);
            }
        }

        public int convInt(boolean b) {
            return b ? 1 : 0;
        }

        /**
         * 退幣
         */
        // 取得退幣Lock
        public Lock getCoinLock() {
            switch (DeviceType) {
                case KioskDevice.DeviceBackCoin1:
                    return CoinDispenseHopper1RS232Lock;
                case KioskDevice.DeviceBackCoin5:
                    return CoinDispenseHopper5RS232Lock;
                case KioskDevice.DeviceBackCoin10:
                    return CoinDispenseHopper10RS232Lock;
                case KioskDevice.DeviceBackCoin50:
                    return CoinDispenseHopper50RS232Lock;
                default:
                    return null;
            }
        }

        // 取得退幣狀態物件
        public KioskDeviceStatus getCoinKioskDeviceStatus() {
            switch (DeviceType) {
                case KioskDevice.DeviceBackCoin1:
                    return DeviceBackCoin1Status;
                case KioskDevice.DeviceBackCoin5:
                    return DeviceBackCoin5Status;
                case KioskDevice.DeviceBackCoin10:
                    return DeviceBackCoin10Status;
                case KioskDevice.DeviceBackCoin50:
                    return DeviceBackCoin50Status;
                default:
                    return null;
            }
        }

        // 取得退幣幣別
        public int getCoinCurrency() {
            switch (DeviceType) {
                case KioskDevice.DeviceBackCoin1:
                    return 1;
                case KioskDevice.DeviceBackCoin5:
                    return 5;
                case KioskDevice.DeviceBackCoin10:
                    return 10;
                case KioskDevice.DeviceBackCoin50:
                    return 50;
                default:
                    return 0;
            }
        }

        // 取得目前退幣數量
        public MoneyObj getBackCoinMoneyObj() {
            switch (DeviceType) {
                case KioskDevice.DeviceBackCoin1:
                    return NowBackCoin1Obj;
                case KioskDevice.DeviceBackCoin5:
                    return NowBackCoin5Obj;
                case KioskDevice.DeviceBackCoin10:
                    return NowBackCoin10Obj;
                case KioskDevice.DeviceBackCoin50:
                    return NowBackCoin50Obj;
                default:
                    return null;
            }
        }

        // 取得退幣Flag
        public int getBackCoinStatusFlag() {
            switch (DeviceType) {
                case KioskDevice.DeviceBackCoin1:
                    return BackCoin1StatusFlag;
                case KioskDevice.DeviceBackCoin5:
                    return BackCoin5StatusFlag;
                case KioskDevice.DeviceBackCoin10:
                    return BackCoin10StatusFlag;
                case KioskDevice.DeviceBackCoin50:
                    return BackCoin50StatusFlag;
                default:
                    return -1;
            }
        }

        // 設定退幣Flag
        public void setBackCoinStatusFlag(int stauts) {
            switch (DeviceType) {
                case KioskDevice.DeviceBackCoin1:
                    BackCoin1StatusFlag = stauts;
                    break;
                case KioskDevice.DeviceBackCoin5:
                    BackCoin5StatusFlag = stauts;
                    break;
                case KioskDevice.DeviceBackCoin10:
                    BackCoin10StatusFlag = stauts;
                    break;
                case KioskDevice.DeviceBackCoin50:
                    BackCoin50StatusFlag = stauts;
                    break;
            }
        }

        // 取得退幣名稱
        public String getCoinDeviceName() {
            return "Coin" + getCoinCurrency();
        }

        /**
         * 退幣機
         */
        public int CoinDispenseAddr = 3;
        public byte CoinDispenseError = 0;
        public byte CoinDispenseStatus = 0;
        public byte[] CoinSerialNumber;

        public JCMSH410.JCMSH410Echo backCoinQuerySet() {
            JCMSH410.JCMSH410Echo rios = null;
            Lock lock = getCoinLock();
            try {
                lock.lock();
                if (mSerialPort != null) {
                    try {
                        rios = JCMSH410.QueryVariableSet(mSerialPort, CoinDispenseAddr);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        // 輪詢退幣機
        public JCMSH410.JCMSH410Echo pollingBackCoin() {
//            System.out.println(getCoinDeviceName() + " pollingBackCoin " +(mSerialPort != null));

            JCMSH410.JCMSH410Echo rios = null;
            Lock lock = getCoinLock();
            KioskDeviceStatus ds_obj = getCoinKioskDeviceStatus();
            try {
                lock.lock();
                if (mSerialPort != null) {
                    try {
                        rios = JCMSH410.QueryVariableSet(mSerialPort, CoinDispenseAddr);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                boolean is_need_push = false;
                if (rios != null && rios.isSuccess()) {
                    is_need_push |= isCoinDispenseStatusChange(ds_obj, rios);
                }
                boolean connect = rios != null;
                is_need_push |= checkConnect(ds_obj, connect);

//                System.out.println("JCM checkConnect :"+connect);
                if (is_need_push) {
                    pushDeviceStatus(ds_obj);
                }

                if (connect) {
                    try {
                        ReaderTools.Sleep(100);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                if (rios != null && rios.isSuccess()) {
                    boolean err_change = CoinDispenseError != rios.getError();
                    boolean statue_change = CoinDispenseStatus != rios.getStatus();
                    if (err_change || statue_change) {
                        System.out.println("Polling " + getCoinDeviceName() + " Change Err:"
                                + ReaderTools.ByteToHexString(CoinDispenseError) + ">" + ReaderTools.ByteToHexString(rios.getError()) + " Status:"
                                + ReaderTools.ByteToHexString(CoinDispenseStatus) + ">" + ReaderTools.ByteToHexString(rios.getStatus()));
                        CoinDispenseError = rios.getError();
                        CoinDispenseStatus = rios.getStatus();
                        try {
                            ModuleLog.insertModuleLog(getCoinDeviceName() + " Dispense QueryStatus change Err:"
                                    + ReaderTools.ByteToHexString(CoinDispenseError) + ">" + ReaderTools.ByteToHexString(rios.getError()) + " Status:"
                                    + ReaderTools.ByteToHexString(CoinDispenseStatus) + ">" + ReaderTools.ByteToHexString(rios.getStatus())
                                    + ",Raw:" + ReaderTools.ConvHex(rios.ResData), DeviceType);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    boolean res = false;
                    switch (rios.getStatus()) {
                        case JCMSH410.STATUS_STOP:
                            try {
                                JCMSH410.JCMSH410Echo r_o = JCMSH410.Reset(mSerialPort, CoinDispenseAddr);
                                System.out.println(getCoinDeviceName() + " Reset " + r_o.isSuccess());
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        case JCMSH410.STATUS_INITIALIZATION:
                        case JCMSH410.STATUS_BUSY:
                        case JCMSH410.STATUS_STAND_BY_FOR_ENABLE:
                            if (CoinSerialNumber == null) {
                                try {
                                    JCMSH410.JCMSH410Echo r_o = JCMSH410.QuerySerialNumber(mSerialPort, CoinDispenseAddr);
                                    if (r_o != null && r_o.isSuccess() && r_o.Data != null) {
                                        System.out.println(getCoinDeviceName() + " SerialNumber:" + ReaderTools.ConvHex(r_o.Data));
                                        CoinSerialNumber = r_o.Data;
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            break;
                        case JCMSH410.STATUS_EEPROM_YET_TO_BE_INITIALIZED: // err
                        case JCMSH410.STATUS_INTERNAL_RESET:// err
                        case JCMSH410.STATUS_SHIPMENT_MODE:// err
                            break;
                        default:
//                            if (err_change || statue_change) {
//                                String data = "QueryStatus ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd);
//                                if (rios.ResData != null && rios.ResData.length > 0) {
//                                    data += ",Data:" + ReaderTools.ConvHex(rios.ResData);
//                                }
//                                System.out.println(data);
//                            }
                            break;
                    }
                }
            } finally {
                try {
                    lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        // 退幣
        private void backCoin(Object obj, int currency) {
            ActionPackage ap = (ActionPackage) obj;
            int count = (Integer) ap.Obj1;
            int action = (Integer) ap.Obj3;

            HotelModuleTools.PayOutStatus pos = null;
            System.out.println("Dispense " + getCoinDeviceName() + ":" + count);
            JCMSH410.JCMSH410Payout last_o = backCoin(count);

            if (last_o != null && last_o.isSuccess()) {
                setBackCoinStatusFlag(HotelModuleTools.BackMoneyStatus.BACK_MONEY_STATUS_SUCCESS_AND_END);
            } else {
                setBackCoinStatusFlag(HotelModuleTools.BackMoneyStatus.BACK_MONEY_STATUS_FAIL_AND_END);
            }

            HotelModuleTools.MoneyStatus m_obj = convMoneyObj(getBackCoinStatusFlag(), getBackCoinMoneyObj());
            m_obj.ExtraObj = last_o;

            if (mOnMoneyListener != null) {
                mOnMoneyListener.onCoinDispense(DeviceType, m_obj, action);
            }

        }

        // 退幣
        private JCMSH410.JCMSH410Payout backCoin(int amount) {
            System.out.println("Start " + getCoinDeviceName());
            MoneyObj moneyObj = getBackCoinMoneyObj();
            moneyObj.clearMoney();
            setBackCoinStatusFlag(BACK_MONEY_STATUS_START);

            boolean success = false;
            boolean stop = false;
//            boolean is_send_payout = false;
            boolean is_send_payout = false;
            int serial_number_err = 0;
            JCMSH410.JCMSH410Payout last_payout_obj = null;

            try {
                long last_change_time = System.currentTimeMillis();
                while (!stop && !Stop && getBackCoinStatusFlag() != BACK_MONEY_STATUS_STOP) {
                    try {
                        JCMSH410.JCMSH410Echo rios = JCMSH410.QueryVariableSet(mSerialPort, CoinDispenseAddr);
                        if (rios != null && rios.isSuccess()) {
                            boolean err_change = CoinDispenseError != rios.getError();
                            boolean statue_change = CoinDispenseStatus != rios.getStatus();
                            if (err_change || statue_change) {
                                last_change_time = System.currentTimeMillis();
                                System.out.println("Dispense " + getCoinDeviceName() + " Change Err:"
                                        + ReaderTools.ByteToHexString(CoinDispenseError) + ">" + ReaderTools.ByteToHexString(rios.getError()) + " Status:"
                                        + ReaderTools.ByteToHexString(CoinDispenseStatus) + ">" + ReaderTools.ByteToHexString(rios.getStatus()));
                                CoinDispenseError = rios.getError();
                                CoinDispenseStatus = rios.getStatus();
                                try {
                                    ModuleLog.insertModuleLog(getCoinDeviceName() + " Dispense QueryStatus change Err:"
                                            + ReaderTools.ByteToHexString(CoinDispenseError) + ">" + ReaderTools.ByteToHexString(rios.getError()) + " Status:"
                                            + ReaderTools.ByteToHexString(CoinDispenseStatus) + ">" + ReaderTools.ByteToHexString(rios.getStatus())
                                            + ",Raw:" + ReaderTools.ConvHex(rios.ResData), DeviceType);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            JCMSH410.JCMSH410Payout payout_rios = null;
                            if (is_send_payout) {
                                ReaderTools.Sleep(100);
                                try {
                                    payout_rios = JCMSH410.QueryHopperDispense(mSerialPort, CoinDispenseAddr);
                                    if (payout_rios != null && payout_rios.isSuccess()) {
                                        if (JCMSH410.JCMSH410Payout.isChange(last_payout_obj, payout_rios)) {
                                            last_payout_obj = payout_rios;
                                            moneyObj.setMoney(MoneyObj.convMoneyType(getCoinCurrency()), payout_rios.CoinsPaid);
                                            System.out.println("payout_rios:" + payout_rios.Index + " " + payout_rios.RemainingCoins
                                                    + " " + payout_rios.CoinsPaid + " " + payout_rios.CoinsUnpaid + " total:" + moneyObj.TotalMoney
                                                    + " Res:" + ReaderTools.ConvHex(payout_rios.ResData));
                                            if (mOnMoneyListener != null) {// 目前退幣數量
                                                HotelModuleTools.MoneyStatus m_obj = convMoneyObj(moneyObj);
                                                m_obj.ExtraObj = payout_rios;
                                                mOnMoneyListener.onCoinDispensing(DeviceType, m_obj);
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            // stop = true;
                            switch (rios.getStatus()) {
                                case JCMSH410.STATUS_STAND_BY_FOR_ENABLE:
                                    try {
                                        JCMSH410.JCMSH410Echo res_o = JCMSH410.EnableHopper(mSerialPort, CoinDispenseAddr);
                                        if (res_o != null && res_o.isSuccess()) {
                                            System.out.println(getCoinDeviceName() + " EnableHopper");
                                        } else {// 啟用失敗
                                            stop = true;
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case JCMSH410.STATUS_STOP:
                                    if (CoinSerialNumber == null) {
                                        try {
                                            JCMSH410.JCMSH410Echo r_o = JCMSH410.QuerySerialNumber(mSerialPort, CoinDispenseAddr);
                                            if (r_o != null && r_o.isSuccess() && r_o.Data != null) {
                                                System.out.println(getCoinDeviceName() + " SerialNumber:" + ReaderTools.ConvHex(r_o.Data));
                                                CoinSerialNumber = r_o.Data;
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        if (CoinSerialNumber == null)
                                            serial_number_err++;
                                        if (serial_number_err > 3) {
                                            System.out.println(getCoinDeviceName() + " 取不到序號 結束");
                                            stop = true;
                                        }
                                    } else {
                                        if (!is_send_payout) {
                                            try {
                                                JCMSH410.JCMSH410Echo res_o = JCMSH410.DispenseCoin(mSerialPort, CoinDispenseAddr, CoinSerialNumber, amount);
                                                if (res_o != null && res_o.isSuccess()) {
                                                    System.out.println(getCoinDeviceName() + " DispenseCoin " + amount);
                                                    is_send_payout = true;
                                                } else {// 退幣失敗
                                                    System.out.println(getCoinDeviceName() + " 退幣失敗 結束");
                                                    stop = true;
                                                }
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        } else { // 退幣結束
                                            if (last_payout_obj != null) {
                                                System.out.println(getCoinDeviceName() + " 退幣結束");
                                                success = true;
                                                stop = true;
                                            } else {
                                                System.out.println(getCoinDeviceName() + " 無退幣 結束");
                                                stop = true;
                                            }
                                        }
                                    }
                                    break;
                                case JCMSH410.STATUS_BUSY: // 退幣中
                                    setBackCoinStatusFlag(BACK_MONEY_STATUS_DISPENSE);
                                    break;
                                case JCMSH410.STATUS_EEPROM_YET_TO_BE_INITIALIZED: // err
                                case JCMSH410.STATUS_INTERNAL_RESET:// err
                                case JCMSH410.STATUS_SHIPMENT_MODE:// err
                                case JCMSH410.STATUS_INITIALIZATION:
                                default: {
                                    if (System.currentTimeMillis() - last_change_time > 30 * 1000) {
                                        System.out.println(getCoinDeviceName() + " 其他狀態且退幣逾時 結束");
                                        stop = true;
                                    }
                                    break;
                                }
                            }
                        } else {
                            if (System.currentTimeMillis() - last_change_time > 30 * 1000) {
                                System.out.println(getCoinDeviceName() + " 其他狀態且退幣逾時 結束");
                                stop = true;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (stop) {
                        break;
                    }
                    GTools.Sleep(100);
                }
            } finally {
                System.out.println("total out:" + moneyObj.TotalMoney);
            }

//            if (mOnMoneyListener != null) {// 目前退幣數量
//                mOnMoneyListener.onCoinDispense(DeviceType, convMoneyObj(moneyObj));
//            }

            setBackCoinStatusFlag(success ? BACK_MONEY_STATUS_SUCCESS_AND_END : BACK_MONEY_STATUS_FAIL_AND_END);

            return last_payout_obj;
        }

        public FCKC01Tools.FCKC01Pack coinFCKC01RequestStatus() {
            FCKC01Tools.FCKC01Pack rios = null;
            try {
                CoinReceiveRS232Lock.lock();
                if (CoinReceiveRS232SP != null) {
                    try {
                        rios = FCKC01Tools.RequestStatus(CoinReceiveRS232SP, 1);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    CoinReceiveRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        /**
         * FCKC01投幣器
         */
        public void receiveCoinFCKC01Polling() {
            try {
                CoinReceiveRS232Lock.lock();
                FCKC01Tools.FCKC01Pack rios = null;
                // boolean error = false;
                if (CoinReceiveRS232SP != null) {
                    try {
                        if (ICheckApplication.Param_EnableReceiveCoin == 1)
                            rios = FCKC01Tools.RequestStatus(CoinReceiveRS232SP, 1);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                boolean is_need_push = false;
                boolean connect = rios != null && rios.isSuccess() || ICheckApplication.Param_EnableReceiveCoin == 0;

                is_need_push |= checkConnect(DeviceCoinReceiveStatus, connect);

                if (is_need_push) {
                    pushDeviceStatus(DeviceCoinReceiveStatus);
                }

                if (rios != null) {
                    try {
                        ReaderTools.Sleep(50);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (rios.Res != null && rios.Res.length > 4) {
                        String code = ReaderTools.ByteToHexString(rios.Res[4]);
                        if (checkStrChange(DeviceCoinReceiveStatus.ErrorStatus, code)) {
                            DeviceCoinReceiveStatus.ErrorStatus = code;
                            DeviceCoinReceiveStatus.ErrorMsg = rios.getStatusMsg();
                            pushDeviceStatus(DeviceCoinReceiveStatus);
                        }
                    }
                }

                if (MoneyStatus == MONEY_STATUS_RECEIVE_MONEY || MoneyStatus == MONEY_STATUS_RECEIVE_COIN_ONLY ||
                        BackupMoneyStatus == MONEY_STATUS_RECEIVE_MONEY || BackupMoneyStatus == MONEY_STATUS_RECEIVE_COIN_ONLY) {
                    System.out.println("ReceiveCoin IN MONEY_STATUS_RECEIVE_MONEY");
                    if (rios != null || ICheckApplication.Param_EnableReceiveCoin == 0) {
                        receiveCoinFCKC01();
                    }
                }
            } finally {
                try {
                    CoinReceiveRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public FCKC01Tools.FCKC01Pack queryFCKC01Status() {
            FCKC01Tools.FCKC01Pack rios = null;
            try {
                CoinReceiveRS232Lock.lock();
                if (CoinReceiveRS232SP != null) {
                    try {
                        rios = FCKC01Tools.RequestStatus(CoinReceiveRS232SP, 1);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    CoinReceiveRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        private void logCoinAcceptMask(int previous, int mask) {
            logCoinAcceptBit(previous, mask, FCKC01Tools.INHIBIT_ONE_YUAN_BIT, "1元");
            logCoinAcceptBit(previous, mask, FCKC01Tools.INHIBIT_FIVE_YUAN_BIT, "5元");
            logCoinAcceptBit(previous, mask, FCKC01Tools.INHIBIT_TEN_YUAN_BIT, "10元");
            logCoinAcceptBit(previous, mask, FCKC01Tools.INHIBIT_FIFTY_YUAN_BIT, "50元");
        }

        private void logCoinAcceptBit(int previous, int mask, int bit, String name) {
            boolean nowStopped = (mask & bit) == 0;
            boolean wasStopped = previous >= 0 && (previous & bit) == 0;
            if (nowStopped && !wasStopped) {
                BaseFragment.saveICheckLog(name + "已滿，停止收取" + name);
            } else if (!nowStopped && wasStopped) {
                BaseFragment.saveICheckLog(name + "未滿，恢復收取" + name);
            }
        }

        private void receiveCoinFCKC01() {
            CoinMoneyReceiveFlag = MONEY_RECEIVE_FLAG_ING;
            try {
                NowCoinMoneyObj.clearMoney();
            } catch (Exception e) {
                e.printStackTrace();
            }
            boolean is_over = false;
            boolean is_conn = false;
            boolean is_start_deposit = false;
            int appliedCoinMask = -1;
            boolean check_last_cmd = false;
            boolean last_cmd_end = false;
            long last_end_time = 0;
            int now_addr = -1;
            int save_coin_path_log = 0;
            while (!is_over && !Stop) {
                if (ICheckApplication.Param_EnableReceiveCoin == 1) {
                    try {
                        FCKC01Tools.FCKC01Pack rios = null;
                        if (!is_start_deposit) {
                            try {
                                FCKC01Tools.FCKC01Pack o = FCKC01Tools.Reset(CoinReceiveRS232SP, 1);
                                if (FCKC01Tools.isSuccess(o)) {
                                    FCKC01Tools.FCKC01Pack pack1_1 = FCKC01Tools.ModifySorterPaths(CoinReceiveRS232SP, 1, 1, 4);// 1元
                                    if (!FCKC01Tools.isSuccess(pack1_1)) {
                                        if ((save_coin_path_log & (1 << 1)) == 0) {
                                            save_coin_path_log |= 1 << 1;
                                            saveFCKC01Pack("設定1元硬幣路徑失敗", pack1_1);
                                        }
                                        ReaderTools.Sleep(200);
                                        continue;
                                    }
                                    FCKC01Tools.FCKC01Pack pack2_1 = FCKC01Tools.ModifySorterPaths(CoinReceiveRS232SP, 1, 2, 2);// 5元
                                    if (!FCKC01Tools.isSuccess(pack2_1)) {
                                        if ((save_coin_path_log & (1 << 2)) == 0) {
                                            save_coin_path_log |= 1 << 2;
                                            saveFCKC01Pack("設定5元硬幣路徑失敗", pack2_1);
                                        }
                                        ReaderTools.Sleep(200);
                                        continue;
                                    }
                                    FCKC01Tools.FCKC01Pack pack3_1 = FCKC01Tools.ModifySorterPaths(CoinReceiveRS232SP, 1, 3, 3);// 10元
                                    if (!FCKC01Tools.isSuccess(pack3_1)) {
                                        if ((save_coin_path_log & (1 << 3)) == 0) {
                                            save_coin_path_log |= 1 << 3;
                                            saveFCKC01Pack("設定10元硬幣路徑失敗", pack3_1);
                                        }
                                        ReaderTools.Sleep(200);
                                        continue;
                                    }
                                    FCKC01Tools.FCKC01Pack pack4_1 = FCKC01Tools.ModifySorterPaths(CoinReceiveRS232SP, 1, 5, 5);// 50元
                                    if (!FCKC01Tools.isSuccess(pack4_1)) {
                                        if ((save_coin_path_log & (1 << 4)) == 0) {
                                            save_coin_path_log |= 1 << 4;
                                            saveFCKC01Pack("設定50元A硬幣路徑失敗", pack4_1);
                                        }
                                        ReaderTools.Sleep(200);
                                        continue;
                                    }
                                    FCKC01Tools.FCKC01Pack pack5_1 = FCKC01Tools.ModifySorterPaths(CoinReceiveRS232SP, 1, 6, 5);// 50元
                                    if (!FCKC01Tools.isSuccess(pack5_1)) {
                                        if ((save_coin_path_log & (1 << 5)) == 0) {
                                            save_coin_path_log |= 1 << 5;
                                            saveFCKC01Pack("設定50元B硬幣路徑失敗", pack5_1);
                                        }
                                        ReaderTools.Sleep(200);
                                        continue;
                                    }
                                    FCKC01Tools.FCKC01Pack pack6_1 = FCKC01Tools.ModifySorterPaths(CoinReceiveRS232SP, 1, 7, 5);// 50元
                                    if (!FCKC01Tools.isSuccess(pack6_1)) {
                                        if ((save_coin_path_log & (1 << 6)) == 0) {
                                            save_coin_path_log |= 1 << 6;
                                            saveFCKC01Pack("設定50元C硬幣路徑失敗", pack6_1);
                                        }
                                        ReaderTools.Sleep(200);
                                        continue;
                                    }

                                    ReaderTools.Sleep(300);
                                    int mask = PatchManager.coinAcceptMask(mContext);
                                    o = FCKC01Tools.ModifyInhibitStatus(CoinReceiveRS232SP, 1, mask);
                                    if (FCKC01Tools.isSuccess(o)) {
                                        is_start_deposit = true;
                                        logCoinAcceptMask(-1, mask);
                                        appliedCoinMask = mask;
                                    } else {
                                        saveFCKC01Pack("啟用投幣", o);
                                    }
                                } else {
                                    saveFCKC01Pack("重置", o);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                saveException("重置啟用投幣流程", e);
                            }
                            if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY &&
                                    BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY) {
                                if (!is_start_deposit) {
                                    is_over = true;
                                }
                            }
                        } else {
                            if (last_cmd_end || (check_last_cmd && System.currentTimeMillis() - last_end_time > 3000)) {
                                is_over = true;
                                break;
                            }
                            if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY &&
                                    BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY) {
                                if (!check_last_cmd) {
                                    check_last_cmd = true;
                                    last_end_time = System.currentTimeMillis();
                                }
                            }

                            if (!check_last_cmd) {
                                try {
                                    int mask = PatchManager.coinAcceptMask(mContext);
                                    if (mask != appliedCoinMask) {
                                        FCKC01Tools.FCKC01Pack maskPack = FCKC01Tools.ModifyInhibitStatus(CoinReceiveRS232SP, 1, mask);
                                        if (FCKC01Tools.isSuccess(maskPack)) {
                                            logCoinAcceptMask(appliedCoinMask, mask);
                                            appliedCoinMask = mask;
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            if (check_last_cmd) {
                                try {
                                    FCKC01Tools.FCKC01Pack o = FCKC01Tools.ModifyInhibit(CoinReceiveRS232SP, 1, false);
                                    if (FCKC01Tools.isSuccess(o)) {
                                        is_start_deposit = true;
                                    } else {
                                        saveFCKC01Pack("停止投幣", o);
                                    }
                                    ReaderTools.Sleep(50);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    saveException("停止投幣", e);
                                }
                            }

                            try {
                                rios = FCKC01Tools.ReadBufferCredit(CoinReceiveRS232SP, 1);
                            } catch (Exception e) {
                                e.printStackTrace();
                                rios = null;
                            }

                            if (check_last_cmd && rios != null) {
                                try {
                                    BaseFragment.saveICheckLog("投幣最後讀取:" + (ReaderTools.ConvHex(rios.Res)));
                                } catch (Exception e) {
                                }
                                last_cmd_end = true;
                            }

                        }

                        if (rios != null && rios.isSuccess()) {
                            is_conn = true;

                            int len = rios.getCreditBufLen();

                            if (len > 0 && now_addr != len) {
                                int amount = 0;
                                if (now_addr < 0) {
                                    amount = len;
                                } else {
                                    int c_len = len;
                                    if (c_len < now_addr) {
                                        c_len += 255;
                                    }
                                    amount = c_len - now_addr;
                                }
                                try {
                                    BaseFragment.saveICheckLog("投幣紀錄讀取 目前位址:" + now_addr + " 新位址:" + len + " 新紀錄數量:" + amount + " Res:" + (ReaderTools.ConvHex(rios.Res)));
                                } catch (Exception e) {
                                }
                                System.out.println("新紀錄數量:" + amount);
                                if (amount > 0) {
                                    List<FCKC01Tools.CreditLog> list = rios.getCreditLogList(amount);
                                    if (list != null) {
                                        boolean ch = false;
                                        for (FCKC01Tools.CreditLog l_o : list) {
                                            System.out.println(l_o.getDesc());
                                            try {
                                                if (l_o.isError()) {
                                                    ModuleLog.insertModuleLog("FCKC01 Desc:" + l_o.getDesc(), HotelModule.MODULE_CRF_DCS00_03);
                                                    if (l_o.Data1 == FCKC01Tools.ERROR_COIN_JAM_IN_EXIT_DETECTOR) {
                                                        KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_MODULE_JAM, "投幣器卡幣:" + l_o.getDesc());
                                                    }
                                                } else {
                                                    addBackMoney(l_o);
                                                    ch |= setDepositMoney(NowCoinMoneyObj, l_o);
                                                }
                                            } catch (Exception e) {
                                            }
                                        }
                                        if (ch) {
                                            pushCoinMoneyObj(MQTTSys.STAT_CRF_NOW_RECEIVE_COIN, NowCoinMoneyObj);
                                            try {
                                                if (mOnMoneyListener != null) {
                                                    HotelModuleTools.MoneyStatus t_o = convMoneyObj(NowCoinMoneyObj);
                                                    mOnMoneyListener.onReceiveCoin(t_o);
                                                }
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        }
                                    }
                                    now_addr = len;
                                }
                            }
                        } else {
                            if (!is_conn) {
                                if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY &&
                                        BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY) {
                                    is_over = true;
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        saveException("接收投幣流程Ex", e);
                    }
                } else {
                    if (MoneyStatus != MONEY_STATUS_RECEIVE_MONEY && MoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY &&
                            BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_COIN_ONLY) {
                        is_over = true;
                    }
                }
                GTools.Sleep(50);
            }

            try {
                LastCoinMoneyObj = NowCoinMoneyObj.getCopyMoneyObj();
                pushCoinMoneyObj(MQTTSys.STAT_CRF_NOW_RECEIVE_COIN_END, LastCoinMoneyObj);
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                if (mOnMoneyListener != null)
                    mOnMoneyListener.onReceiveCoinEnd();
            } catch (Exception e) {
                e.printStackTrace();
            }
            CoinMoneyReceiveFlag = MONEY_RECEIVE_FLAG_END;
            try {
                NowCoinMoneyObj.clearMoney();
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

        private boolean setDepositMoney(MoneyObj mobj, FCKC01Tools.CreditLog rios) {
            return mobj.addTWMoney(rios);
        }

        private void addBackMoney(FCKC01Tools.CreditLog rios) {
            if (rios.isCredit()) {
                int m = rios.getTWD();
                if (m > 0) {
                    switch (m) {
                        case 1:
                            PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_ONE_COIN, 1);
                            break;
                        case 5:
                            PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, 1);
                            break;
                        case 10:
                            PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_TEN_COIN, 1);
                            break;
                        case 50:
                            PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, 1);
                            break;
                    }
                }
            }
        }

        private HotelModuleTools.MoneyStatus convMoneyObj(MoneyObj c) {
            return convMoneyObj(0, c);
        }

        private HotelModuleTools.MoneyStatus convMoneyObj(int flag, MoneyObj c) {
//            MoneyObj  o = new MoneyObj();
            HotelModuleTools.MoneyStatus o = new HotelModuleTools.MoneyStatus();
            o.MoneyStatus = flag;
            o.TotalMoney = c.TotalMoney;
            o.Bill_100_Count = c.Bill_100_Count;
            o.Bill_200_Count = c.Bill_200_Count;
            o.Bill_500_Count = c.Bill_500_Count;
            o.Bill_1000_Count = c.Bill_1000_Count;
            o.Bill_2000_Count = c.Bill_2000_Count;
            o.Bill_5000_Count = c.Bill_5000_Count;
            o.Bill_10000_Count = c.Bill_10000_Count;

            o.Coin_1_Count = c.Coin_1_Count;
            o.Coin_5_Count = c.Coin_5_Count;
            o.Coin_10_Count = c.Coin_10_Count;
            o.Coin_50_Count = c.Coin_50_Count;
            o.Coin_100_Count = c.Coin_100_Count;
            o.Coin_500_Count = c.Coin_500_Count;

            o.Cst1_Count = c.Cst1_Count;
            o.Cst2_Count = c.Cst2_Count;
            o.Cst3_Count = c.Cst3_Count;
            o.Cst4_Count = c.Cst4_Count;
            o.Cst1_Collection_Count = c.Cst1_Collection_Count;
            o.Cst2_Collection_Count = c.Cst2_Collection_Count;
            o.Cst3_Collection_Count = c.Cst3_Collection_Count;
            o.Cst4_Collection_Count = c.Cst4_Collection_Count;

            return o;
        }

        public void saveFCKC01Pack(String pre_t, FCKC01Tools.FCKC01Pack pack) {
            try {
                StringBuilder sb = new StringBuilder();
                if (pre_t != null) {
                    sb.append(pre_t);
                    sb.append(" ");
                }
                sb.append("FCKC01 失敗");
                if (pack != null && pack.Res != null) {
                    sb.append(",");
                    sb.append(ReaderTools.ConvHex(pack.Res));
                } else {
                    sb.append(",");
                    sb.append("無回傳");
                }
                BaseFragment.saveICheckLog(sb.toString());
            } catch (Exception e) {

            }
        }

        /**
         * JCM收鈔機
         */
        private byte NowResCmd = 0;

        public JCMID003.ID003Echo receiveBillJCMPolling() {
            return receiveBillJCMPolling(true);
        }

        public JCMID003.ID003Echo billJCMQueryStatus() {
            JCMID003.ID003Echo rios = null;
            try {
                BillReceiveRS232Lock.lock();
                if (BillReceiveRS232SP != null) {
                    try {
                        rios = jcmid003.QueryStatus(BillReceiveRS232SP);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    BillReceiveRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        public JCMID003.ID003Echo receiveBillJCMPolling(boolean check_money_status) {
            JCMID003.ID003Echo rios = null;
            try {
                BillReceiveRS232Lock.lock();

                if (BillReceiveRS232SP != null) {
                    try {
                        rios = jcmid003.QueryStatus(BillReceiveRS232SP);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                boolean is_need_push = false;
                if (rios != null) {
                    is_need_push |= isJCMStatusChange(DeviceBillReceiveStatus, rios);
                }
                boolean connect = rios != null;
                is_need_push |= checkConnect(DeviceBillReceiveStatus, connect);

//                System.out.println("JCM checkConnect :"+connect);
                if (is_need_push) {
                    pushDeviceStatus(DeviceBillReceiveStatus);
                }

                if (connect) {
                    try {
                        ReaderTools.Sleep(100);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                if (rios != null) {
                    boolean cmd_change = NowResCmd != rios.ResCmd;
                    if (cmd_change) {
                        NowResCmd = rios.ResCmd;
                        System.out.println("Polling ResCmd Change:" + ReaderTools.ByteToHexString(NowResCmd));
                        try {
                            ModuleLog.insertModuleLog("Backup Bill Receiver QueryStatus change ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd) + ",Raw:" + ReaderTools.ConvHex(rios.RawData), DeviceType);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    boolean res = false;
                    switch (rios.ResCmd) {
                        case JCMID003.RES_CMD_POWER_UP:
                        case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                        case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                            try {
                                res = jcmid003.InitAcceptor(BillReceiveRS232SP);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            if (cmd_change) {
                                switch (rios.ResCmd) {
                                    case JCMID003.RES_CMD_POWER_UP:
                                        ModuleLog.insertModuleLog("POWER UP SEND INIT:" + res, DeviceType);
                                        break;
                                    case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                                        ModuleLog.insertModuleLog("POWER UP BILL IN ACCEPTOR SEND INIT:" + res, DeviceType);
                                        break;
                                    case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                                        ModuleLog.insertModuleLog("POWER UP BILL IN STACKER SEND INIT:" + res, DeviceType);
                                        break;
                                }
                            }
                            break;
                        case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
                            try {
                                res = jcmid003.SetAcceptor(BillReceiveRS232SP, false);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        case JCMID003.RES_CMD_VEND_VALID:
                            try {
                                jcmid003.SendAck(BillReceiveRS232SP);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                            if (cmd_change) {
//                                checkJCMCstsCount();
                            }
                            break;
                        default:
                            if (cmd_change) {
                                String data = "Backup QueryStatus ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd);
                                if (rios.ResData != null && rios.ResData.length > 0) {
                                    data += ",Data:" + ReaderTools.ConvHex(rios.ResData);
                                }
                                System.out.println(data);
                            }
                            break;
                    }
                }
                if (check_money_status && BackupMoneyStatus == MONEY_STATUS_RECEIVE_MONEY || BackupMoneyStatus == MONEY_STATUS_RECEIVE_BILL_ONLY) {
                    if (rios != null) {
                        switch (rios.ResCmd) {
                            case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                                try {
                                    jcmid003.SetAcceptor(BillReceiveRS232SP, true);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;
                        }
                    }
                    receiveJCMBill();
                }
            } finally {
                try {
                    BillReceiveRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        private boolean isJCMStatusChange(KioskDeviceStatus o, JCMID003.ID003Echo status) {
            boolean ischange = false;

            if (ReaderTools.isStringChange(o.OtherStatus1, ReaderTools.ByteToHexString(status.ResCmd))) {
                o.OtherStatus1 = ReaderTools.ByteToHexString(status.ResCmd);
                ischange |= true;
            }
            if (ReaderTools.isStringChange(o.OtherStatus2, status.getStatusStr())) {
                o.OtherStatus2 = status.getStatusStr();
                ischange |= true;
            }

            if (ischange) {
                ICheckApplication.getMainDB().updateKioskDeviceStatus(o);
//                UpdateReaderStatusService.CheckDataNow();
            }
            return ischange;
        }

        private boolean isCoinDispenseStatusChange(KioskDeviceStatus s_obj, JCMSH410.JCMSH410Echo status) {
            boolean ischange = false;

            if (ReaderTools.isStringChange(s_obj.OtherStatus1, ReaderTools.ByteToHexString(status.getError()))) {
                s_obj.OtherStatus1 = ReaderTools.ByteToHexString(status.getError());
                ischange |= true;
            }
            if (ReaderTools.isStringChange(s_obj.OtherStatus2, ReaderTools.ByteToHexString(status.getStatus()))) {
                s_obj.OtherStatus2 = ReaderTools.ByteToHexString(status.getStatus());
                ischange |= true;
            }

            if (ischange) {
                ICheckApplication.getMainDB().updateKioskDeviceStatus(s_obj);
            }
            return ischange;
        }

        private int[] checkJCMCstsCount() {
            int[] cs = null;
            try {
                switch (DeviceType) {
                    case KioskDevice.DeviceMainBillModule://
                        JCMID003.ID003Echo t_rios = jcmid003.QueryCurrentCount(MainBillModuleRS232SP);
                        if (t_rios != null && t_rios.isExSuccess()) {
                            cs = t_rios.getCount();
                            if (cs != null) {
                                checkJCMCstsCount(cs);
                            }
                        }
                        ReaderTools.Sleep(100);
                        break;
                    default:
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return cs;
        }

        private boolean checkJCMCstsCount(int[] cs) {
            boolean change = false;
            try {
                if (cs != null) {
                    for (int i = 0; i < cs.length && i < NowJCMCstCount.length; i++) {
                        if (NowJCMCstCount[i] != cs[i]) {
                            NowJCMCstCount[i] = cs[i];
                            setCstCount(i, NowJCMCstCount[i]);
                            change = true;
                        }
                    }
                    if (change) {
                        try {
                            JSONArray cst_jary = new JSONArray();
                            for (int i = 0; i < NowJCMCstCount.length; i++) {
                                cst_jary.put(NowJCMCstCount[i]);
                            }
                            GPref.putStr(mContext, R.string.pref_jcm_csts_count, cst_jary.toString());
                            ModuleLog.insertModuleLog("Csts count change " + cst_jary.toString(), DeviceType);
                            System.out.println("Csts count change " + cst_jary.toString());
                            pushNowJCMCstCount(cst_jary);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (Exception e) {
            }
            return change;
        }

        private void receiveJCMBill() {
            // System.out.println("receiveBill");
            try {
                BaseFragment.saveICheckLog("進入執行等待收鈔");
            } catch (Exception e) {
            }
            BillMoneyReceiveFlag = MONEY_RECEIVE_FLAG_ING;
            try {
                NowBillMoneyObj.clearMoney();
                pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_RECEIVE_BILL, NowBillMoneyObj);
            } catch (Exception e) {
                e.printStackTrace();
            }
            byte vend_valid_byte = 0;
            boolean is_over = false;
            boolean first_cmd_check = false;
            byte last_cmd = 0x00;
            while (!is_over && !Stop) {
                try {
                    JCMID003.ID003Echo rios = null;
                    try {
                        rios = jcmid003.QueryStatus(BillReceiveRS232SP);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (!first_cmd_check) {
                        first_cmd_check = true;
                        String msg = null;
                        try {
                            if (rios == null) {
                                msg = "無回傳";
                            } else {
                                msg = ReaderTools.ByteToHexString(rios.ResCmd) + ",Raw:" + ReaderTools.ConvHex(rios.RawData);
                            }
                        } catch (Exception e) {
                        }
                        try {
                            BaseFragment.saveICheckLog("首次收鈔查詢狀態:" + msg);
                        } catch (Exception e) {
                        }
                    } else {
                        try {
                            if (rios != null && rios.ResCmd != last_cmd) {
                                last_cmd = rios.ResCmd;
                                BaseFragment.saveICheckLog("收鈔查詢狀態改變:" + ReaderTools.ByteToHexString(rios.ResCmd) + ",Raw:" + ReaderTools.ConvHex(rios.RawData));
                            }
                        } catch (Exception e) {
                        }
                    }
                    if (rios != null) {
                        if (isJCMStatusChange(DeviceBillReceiveStatus, rios)) {
                            pushDeviceStatus(DeviceBillReceiveStatus);
                        }
                        System.out.println("Backup ResCmd:" + ReaderTools.ByteToHexString(rios.ResCmd));
                        switch (rios.ResCmd) {
                            case JCMID003.RES_CMD_POWER_UP:
                            case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
                            case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
                                try {
                                    jcmid003.InitAcceptor(BillReceiveRS232SP);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;
                            case JCMID003.RES_CMD_VEND_VALID:
                                try {
                                    jcmid003.SendAck(BillReceiveRS232SP);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;
                            case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                                try {
                                    jcmid003.SetAcceptor(BillReceiveRS232SP, true);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                if (BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                                    is_over = true;
                                }
                                break;
                            case JCMID003.RES_CMD_ESCROW: {
                                System.out.println("ESCROW:" + ReaderTools.ByteToHexString(rios.ResData[0]));
                                switch (rios.ResData[0]) {
                                    case (byte) 0x61:// TWD100
                                    case (byte) 0x62:// TWD200
                                    case (byte) 0x63:// TWD500
                                    case (byte) 0x64:// TWD/100
                                    case (byte) 0x65:// TWD/200
                                    case (byte) 0x66:// TWD/500
                                    case (byte) 0x67:// TWD/1000
                                    case (byte) 0x68:// TWD/2000
                                        try {
                                            boolean need_rcv_bill = false;
                                            need_rcv_bill = needReceiveBill(rios.ResData[0]);
                                            if (need_rcv_bill && mOnMoneyListener != null) {
                                                try {
                                                    need_rcv_bill = mOnMoneyListener.needReceiveBackupBill(convJCMMoney(rios.ResData[0]));
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                            if (need_rcv_bill) {
                                                boolean res = jcmid003.SendBillStack(BillReceiveRS232SP);
                                                System.out.println("SendBillStack:" + res);
                                                ModuleLog.insertModuleLog("SEND BILL STACK:" + ReaderTools.ByteToHexString(rios.ResData[0])
                                                        + " " + res, DeviceType);
                                                if (res) {
                                                    vend_valid_byte = rios.ResData[0];
                                                }
                                            } else {
                                                boolean res = jcmid003.SendBillReturn(BillReceiveRS232SP);
                                                System.out.println("SendBillReturn:" + res);
                                                ModuleLog.insertModuleLog("SEND BILL RETURN:" + ReaderTools.ByteToHexString(rios.ResData[0])
                                                        + " " + res, DeviceType);
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        break;
                                    default:
                                        break;
                                }
                                break;
                            }
                            case JCMID003.RES_CMD_STACKED: {
                                if (vend_valid_byte != 0) {
                                    int m_type = 0;
                                    m_type = convJCMMoney(vend_valid_byte);
//                                            checkJCMCstsCount();

                                    if (rios.ResData != null) {
                                        System.out.println("RC-bin Space No:"
                                                + ReaderTools.ByteToHexString(rios.ResData[0]));
                                    }
                                    switch (m_type) {
                                        case MoneyObj.BILL_100:
                                        case MoneyObj.BILL_200:
                                        case MoneyObj.BILL_500:
                                        case MoneyObj.BILL_1000:
                                        case MoneyObj.BILL_2000:
                                        case MoneyObj.BILL_5000:
                                        case MoneyObj.BILL_10000:
                                            NowBillMoneyObj.addMoney(m_type, 1);
                                            pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_RECEIVE_BILL, NowBillMoneyObj);
                                            try {
                                                if (mOnMoneyListener != null) {
                                                    mOnMoneyListener.onReceiveBill(convMoneyObj(NowBillMoneyObj));
                                                }
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            break;
                                        default:
                                            ModuleLog.insertModuleLog("BILL STACKED UNKNOW:" + ReaderTools.ByteToHexString(vend_valid_byte), DeviceType);
                                            break;
                                    }
                                    ModuleLog.insertModuleLog("BILL STACKED:" + ReaderTools.ByteToHexString(vend_valid_byte), DeviceType);
                                    System.out.println("Get Bill:" + ReaderTools.ByteToHexString(vend_valid_byte));
                                    vend_valid_byte = 0;
                                }
                                break;
                            }
                            case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
                                if (BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                                    is_over = true;
                                }
                                break;
                            default: {
                                boolean cmd_change = NowResCmd != rios.ResCmd;
                                if (cmd_change) {
                                    NowResCmd = rios.ResCmd;
                                }
                                if (cmd_change) {
                                    String data = null;
                                    if (rios.ResData != null) {
                                        data = ReaderTools.ConvHex(rios.ResData);
                                    }
                                    if (JCMID003.isJam(rios.ResCmd)) {
                                        KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_MODULE_JAM, "備用收鈔卡鈔:" + data);
                                    }
                                    switch (rios.ResCmd) {
                                        case JCMID003.RES_CMD_REJECTING: {
                                            String data_str = null;
                                            if (data != null) {
                                                try {
                                                    data_str = JCMID003.getRejectingDataMsg(rios.ResData[0]);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                            String log_msg = "BILL REJECTING:"
                                                    + JCMID003.getErrorMsg(rios.ResCmd)
                                                    + ((data != null ? " > " + data
                                                    : ""))
                                                    + ((data_str != null ? " > " + data_str
                                                    : ""));
                                            ModuleLog.insertModuleLog(log_msg, DeviceType);
                                            BaseFragment.saveICheckLog(log_msg);
                                            break;
                                        }
                                        default: {
                                            if (JCMID003.isError(rios.ResCmd)) {
                                                if (BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                                                    is_over = true;
                                                }
                                                String log_msg =
                                                        "RESPONSE ERROR CMD:"
                                                                + JCMID003
                                                                .getErrorMsg(rios.ResCmd)
                                                                + ((data != null ? " > "
                                                                + data
                                                                : ""));
                                                ModuleLog.insertModuleLog(log_msg, DeviceType);
                                                BaseFragment.saveICheckLog(log_msg);
                                            }
                                            break;
                                        }
                                    }
                                }
                                break;
                            }
                        }
                    } else {
                        if (BackupMoneyStatus != MONEY_STATUS_RECEIVE_MONEY && BackupMoneyStatus != MONEY_STATUS_RECEIVE_BILL_ONLY) {
                            is_over = true;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                GTools.Sleep(100);
            }
            try {
                jcmid003.SetAcceptor(BillReceiveRS232SP, false);
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                LastBillMoneyObj = NowBillMoneyObj.getCopyMoneyObj();
                pushBillMoneyObj(MQTTSys.STAT_JCM_NOW_RECEIVE_BILL_END, LastBillMoneyObj);
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                LastBillMoneyObj = NowBillMoneyObj.getCopyMoneyObj();
                BaseFragment.saveICheckLog("結束執行等待收鈔," + LastBillMoneyObj.getDumpStr());
            } catch (Exception e) {
            }
//            try {
//                if (mOnMoneyListener != null) {
//                    mOnMoneyListener.onReceiveBill(convMoneyObj(LastBillMoneyObj));
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
            try {
                if (mOnMoneyListener != null) {
                    mOnMoneyListener.onReceiveBillEnd();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            BillMoneyReceiveFlag = MONEY_RECEIVE_FLAG_END;
            try {
                NowBillMoneyObj.clearMoney();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private int convJCMMoney002E(byte vend_valid_byte) {
            switch (vend_valid_byte) {
                case (byte) 0x64:// TWD100
                    return MoneyObj.BILL_100;
                case (byte) 0x65:// TWD200
                    return MoneyObj.BILL_200;
                case (byte) 0x66:// TWD500
                    return MoneyObj.BILL_500;
                case (byte) 0x67:// TWD1000
                    return MoneyObj.BILL_1000;
                case (byte) 0x68:// TWD2000
                    return MoneyObj.BILL_2000;
                default:
                    return 0;
            }
        }

        private int convJCMMoney(byte vend_valid_byte) {
            switch (vend_valid_byte) {
                case (byte) 0x61:// TWD100
                    return MoneyObj.BILL_100;
                case (byte) 0x62:// TWD200
                    return MoneyObj.BILL_200;
                case (byte) 0x63:// TWD500
                    return MoneyObj.BILL_500;
                case (byte) 0x64:// TWD/JPY1000
                    return MoneyObj.BILL_1000;
                case (byte) 0x65:// TWD/JPY2000
                    return MoneyObj.BILL_2000;
                case (byte) 0x66:// JPY5000
                    return MoneyObj.BILL_5000;
                case (byte) 0x67:// JPY10000
                    return MoneyObj.BILL_10000;
                default:
                    return 0;
            }
        }

        private boolean needReceiveBillBy002E(byte bill_type) {
            try {
                switch (bill_type) {
                    case (byte) 0x64:// TWD100
                        return true;
                    case (byte) 0x65:// TWD200
                        return false;
                    case (byte) 0x66:// TWD500
                        return true;
                    case (byte) 0x67:// TWD1000
                        return true;
                    case (byte) 0x68:// TWD2000
                        return false;
                    default:
                        break;
                }
                return false;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }

        private boolean needReceiveBill(byte bill_type) {
            try {
//                switch (bill_type) {
//                    case (byte) 0x61:// TWD100
//                        return NowBillReceiveStatus.Bill_100;
//                    case (byte) 0x62:// TWD200
//                        // return NowBillReceiveStatus.Bill_200;
//                        return false;
//                    case (byte) 0x63:// TWD500
//                        return NowBillReceiveStatus.Bill_500;
//                    case (byte) 0x64:// TWD/JPY1000
//                        return NowBillReceiveStatus.Bill_1000;
//                    case (byte) 0x65:// TWD/JPY2000
//                        return false;
//                    case (byte) 0x66:// TWD/JPY5000
//                        return NowBillReceiveStatus.Bill_5000;
//                    case (byte) 0x67:// TWD/JPY10000
//                        return NowBillReceiveStatus.Bill_10000;
//                    default:
//                        break;
//                }
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }

        /**
         * 吐鈔機
         */

        public F53.F53Status backBillF53QueryStatus() {
            F53.F53Status rios = null;
            try {
//                F53.isDebug=true;
                BillDispenseRS232Lock.lock();
                if (BillDispenseRS232SP != null) {
                    try {
//                        F53.isDebug = true;
                        rios = F53.QueryF53Status(BillDispenseRS232SP);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    BillDispenseRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }


        public F53.F53Status backBillF53Polling() {
            F53.F53Status rios = null;
            try {
//                F53.isDebug=true;
                BillDispenseRS232Lock.lock();
                if (BillDispenseRS232SP != null) {
                    try {
//                        F53.isDebug = true;
                        rios = F53.QueryF53Status(BillDispenseRS232SP);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
//                System.out.println("F53 checkConnect :"+connect);

                boolean is_need_push = false;
                F53Change change = null;
                if (rios != null) {
                    change = checkState(rios);
                    is_need_push |= change.isOtherChange();
//                    is_need_push |= isJCMStatusChange(rios);
                }
                boolean connect = rios != null;
                is_need_push |= checkConnect(DeviceBillDispenseStatus, connect);

                if (is_need_push) {
                    pushDeviceStatus(DeviceBillDispenseStatus);
                }

                if (connect) {
                    try {
//                        JSONObject jobj = new JSONObject();
//                        F53.packF53Status(jobj, rios);
//                        System.out.println(jobj.toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (change.isCstSettingChange()) {
                        try {
                            rios = F53.MechaReset(BillDispenseRS232SP,
                                    NowF53CstLenSettings,
                                    NowF53CstThicknessSettings);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (rios != null) {
                            String msg = "MechaReset DH0/1:"
                                    + rios.getDH0_DH1() + ",EC:"
                                    + rios.ErrorCode + ",EA:"
                                    + rios.ErrorAddress;
//                            System.out.println("MechaReset DH0/1:"
//                                    + rios.getDH0_DH1() + ",EC:"
//                                    + rios.ErrorCode + ",EA:"
//                                    + rios.ErrorAddress);
                            ModuleLog.insertModuleLog(msg, DeviceType);
                        }
                    }
                } else {
//                    resetRS232BillDispense();
                }
            } finally {
                try {
                    BillDispenseRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios;
        }

        public boolean resetF53Csts() {
            F53.F53Status rios = null;
            try {
                BillDispenseRS232Lock.lock();
                rios = F53.MechaReset(BillDispenseRS232SP,
                        NowF53CstLenSettings,
                        NowF53CstThicknessSettings);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    BillDispenseRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return rios != null;
        }

        private void billDispenseF53(Object obj) {
            ActionPackage ap = (ActionPackage) obj;
            int[] csts_c = (int[]) ap.Obj1;

            int action = -1;
            if (ap.Obj3 != null) {
                action = (Integer) ap.Obj3;
            }

            String mer_no = null;
            if (ap.Obj15 != null) {
                mer_no = (String) ap.Obj15;
            }

            String pre_msg = "";
            if (GTools.hasStringValue(mer_no)) {
                pre_msg = "付款任務:" + mer_no + " ";
            }

            StringBuilder sb = new StringBuilder();
//            sb.append("prepare out ");
            sb.append("Cst1:");
            sb.append(csts_c[0]);
            sb.append(",");
            sb.append("Cst2:");
            sb.append(csts_c[1]);
            sb.append(",");
            sb.append("Cst3:");
            sb.append(csts_c[2]);
            sb.append(",");
            sb.append("Cst4:");
            sb.append(csts_c[3]);
            System.out.println(sb.toString());

            BackBillStatus = BACK_MONEY_STATUS_START;
            NowBackBillMoneyObj.clearMoney();

            F53.F53DispenseStatus dp_status = null;
            boolean send = false;
            int[] out_count = new int[4];
            try {
                try {
                    BaseFragment.saveICheckLog(pre_msg + "準備執行退鈔指令:" + sb.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                BillDispenseRS232Lock.lock();
                F53.isDebug = true;
                if (BillDispenseRS232SP != null) {
                    try {
                        send = true;
                        dp_status = F53.BillDispense(BillDispenseRS232SP, csts_c);
                        if (dp_status != null) {
                            if (dp_status.isSuccess() && dp_status.ParseISOError) {
                                String e_msg = "ParseISO失敗 自動填入退鈔數量";
                                try {
                                    e_msg += " " + ReaderTools.ConvHex(dp_status.Res);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                try {
                                    dp_status.Cst1BillCounted = csts_c[0];
                                    dp_status.Cst2BillCounted = csts_c[1];
                                    dp_status.Cst3BillCounted = csts_c[2];
                                    dp_status.Cst4BillCounted = csts_c[3];
                                    dp_status.Cst1StatisticalInfo = "";
                                    dp_status.Cst2StatisticalInfo = "";
                                    dp_status.Cst3StatisticalInfo = "";
                                    dp_status.Cst4StatisticalInfo = "";
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                BaseFragment.saveICheckLog(e_msg);
                                System.out.println(e_msg);
                            }
                            try {
                                StringBuilder cmd_sb = new StringBuilder();
                                try {
                                    cmd_sb.append("BillDispense");
                                    cmd_sb.append(" ERROR_CODE:" + dp_status.ErrorCode);
                                    cmd_sb.append(" ErrorAddress:" + dp_status.ErrorAddress);
                                    cmd_sb.append(" DH:" + dp_status.getDH0_DH1_DH2());
                                    cmd_sb.append(" DFCS:" + dp_status.DFCS);
                                    cmd_sb.append(" Cst1 Info:" + dp_status.Cst1StatisticalInfo);
                                    cmd_sb.append(" Cst2 Info:" + dp_status.Cst2StatisticalInfo);
                                    cmd_sb.append(" Cst3 Info:" + dp_status.Cst3StatisticalInfo);
                                    cmd_sb.append(" Cst4 Info:" + dp_status.Cst4StatisticalInfo);
                                    ModuleLog.insertModuleLog(cmd_sb.toString(), DeviceType);
                                    sb = new StringBuilder();
                                    sb.append("RES_CODE:" + dp_status.ErrorCode);
                                    sb.append(" Cst1:" + dp_status.Cst1BillCounted);
                                    sb.append(" Cst2:" + dp_status.Cst2BillCounted);
                                    sb.append(" Cst3:" + dp_status.Cst3BillCounted);
                                    sb.append(" Cst4:" + dp_status.Cst4BillCounted);
                                    BaseFragment.saveICheckLog(pre_msg + "執行退鈔指令結果 " + sb.toString());
                                    System.out.println(sb.toString());
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            switch (DeviceType) {
                                case HotelModule.MODULE_F56:// 吐鈔機
                                    break;
                                case HotelModule.MODULE_F53:// 吐鈔機
                                default:
                                    break;
                            }
                            out_count[0] = dp_status.Cst1BillCounted;
                            out_count[1] = dp_status.Cst2BillCounted;
                            out_count[2] = dp_status.Cst3BillCounted;
                            out_count[3] = dp_status.Cst4BillCounted;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                try {
                    F53.isDebug = false;
                    BillDispenseRS232Lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                sb = new StringBuilder();
                sb.append("total out ");
                sb.append("Cst1:");
                sb.append(out_count[0]);
                sb.append(",");
                sb.append("Cst2:");
                sb.append(out_count[1]);
                sb.append(",");
                sb.append("Cst3:");
                sb.append(out_count[2]);
                sb.append(",");
                sb.append("Cst4:");
                sb.append(out_count[3]);
                System.out.println(sb.toString());
                try {
                    int[] out_csts_c = out_count;
                    int is_send = send ? 1 : 0;
                    F53.F53DispenseStatus rios = dp_status;
                    JSONArray json_ary = new JSONArray();
                    json_ary.put(out_csts_c[0]);
                    json_ary.put(out_csts_c[1]);
                    json_ary.put(out_csts_c[2]);
                    json_ary.put(out_csts_c[3]);
                    JSONObject json_obj = new JSONObject();
                    json_obj.put("PayoutCounts", json_ary);
                    if (rios != null) {
                        JSONObject f53_json_obj = new JSONObject();
                        F53.packF53DispenseStatus(f53_json_obj, rios);
                        json_obj.put("F53DispenseStatus", f53_json_obj);
                    }
                    json_obj.put("IsSend", is_send);
                    pushF53BillDispense(MQTTSys.STAT_F53_NOW_BACK_BILL_END, json_obj);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try {
                    sb = new StringBuilder();
                    sb.append("prepare bill dispense ");
                    if (dp_status != null) {
                        sb.append("DH0/1:");
                        sb.append(dp_status.getDH0_DH1());
                        sb.append(",ErrorCode:");
                        sb.append(dp_status.ErrorCode);
                        sb.append(",ErrorAddress:");
                        sb.append(dp_status.ErrorAddress);
                        sb.append(",result:");
                    }
                    if (dp_status != null && dp_status.isStandard()) {
                        sb.append("success");
                        sb.append(",");
                        sb.append("Cst1:");
                        sb.append(csts_c[0]);
                        sb.append(",");
                        sb.append("Cst2:");
                        sb.append(csts_c[1]);
                        sb.append(",");
                        sb.append("Cst3:");
                        sb.append(csts_c[2]);
                        sb.append(",");
                        sb.append("Cst4:");
                        sb.append(csts_c[3]);
                        sb.append(",already bill dispense ");
                        sb.append("Cst1:");
                        sb.append(out_count[0]);
                        sb.append(",");
                        sb.append("Cst2:");
                        sb.append(out_count[1]);
                        sb.append(",");
                        sb.append("Cst3:");
                        sb.append(out_count[2]);
                        sb.append(",");
                        sb.append("Cst4:");
                        sb.append(out_count[3]);
                    } else {
                        sb.append("failure");
                        sb.append(",");
                        sb.append("Cst1:");
                        sb.append(csts_c[0]);
                        sb.append(",");
                        sb.append("Cst2:");
                        sb.append(csts_c[1]);
                        sb.append(",");
                        sb.append("Cst3:");
                        sb.append(csts_c[2]);
                        sb.append(",");
                        sb.append("Cst4:");
                        sb.append(csts_c[3]);
                    }
                    ModuleLog.insertModuleLog(sb.toString(), DeviceType);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (mOnMoneyListener != null) {
                try {
                    HotelModuleTools.BillDispenseStatusF53 o = new HotelModuleTools.BillDispenseStatusF53();
                    o.IsSend = send ? 1 : 0;
                    o.mF53DispenseStatus = dp_status;
                    o.PayoutCounts = out_count;
                    mOnMoneyListener.onBillDispense(o, action);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public F53.F53Status F56Transport(SerialPort sp, byte operation_type) throws Exception {
            byte[] cmds = F53.CreateF56TransportCmd(operation_type);
            byte[] res = F53.sendF53Cmds(sp, cmds, 5 * 1000);
            if (res != null) {
                try {
                    ModuleLog.insertModuleLog("F56 Transport result :" + ReaderTools.ConvHex(res), DeviceType);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    ModuleLog.insertModuleLog("F56 Transport result null", DeviceType);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (res != null && res.length >= 40) {
                F53.F53Status obj = new F53.F53Status();
                obj.parse(res);
                return obj;
            }
            return null;
        }

        private F53Change checkState(F53.F53Status rios) {
            F53Change obj = new F53Change();
            boolean is_status_change = false;

            if (NowF53Status == null) {
                NowF53Status = rios;
                is_status_change = true;
                obj.OtherChange = true;
                obj.CstLenChange = true;
                obj.CstThicknessChange = true;
//                obj.CstSettingChange = true;
                System.out.println("New F53Status");
            } else {
                if (NowF53Status.DH0 != rios.DH0) {
                    NowF53Status.DH0 = rios.DH0;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("DH0 :"
                            + ReaderTools.ByteToHexString(NowF53Status.DH0)
                            + ">" + ReaderTools.ByteToHexString(rios.DH0));
                }
                if (NowF53Status.DH1 != rios.DH1) {
                    NowF53Status.DH1 = rios.DH1;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("DH1 :"
                            + ReaderTools.ByteToHexString(NowF53Status.DH1)
                            + ">" + ReaderTools.ByteToHexString(rios.DH1));
                }
                if (checkStrChange(NowF53Status.ErrorCode, rios.ErrorCode)) {
                    NowF53Status.ErrorCode = rios.ErrorCode;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("ErrorCode :" + NowF53Status.ErrorCode
                            + ">" + rios.ErrorCode);
                    DeviceBillDispenseStatus.ErrorStatus = rios.ErrorCode;
                }
                if (checkStrChange(NowF53Status.ErrorAddress, rios.ErrorAddress)) {
                    NowF53Status.ErrorAddress = rios.ErrorAddress;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("ErrorAddress :"
                            + NowF53Status.ErrorAddress + ">"
                            + rios.ErrorAddress);
                    DeviceBillDispenseStatus.ErrorMsg = rios.ErrorAddress;
                }

                if (checkStrChange(NowF53Status.Version, rios.Version)) {
                    NowF53Status.Version = rios.Version;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("Version :" + NowF53Status.Version + ">"
                            + rios.Version);
                }
                if (checkStrChange(NowF53Status.ErrorRegister, rios.ErrorRegister)) {
                    NowF53Status.ErrorRegister = rios.ErrorRegister;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("ErrorRegister :"
                            + NowF53Status.ErrorRegister + ">"
                            + rios.ErrorRegister);
                    DeviceBillDispenseStatus.OtherStatus1 = rios.ErrorRegister;
                }

                if (checkStrChange(NowF53Status.SensorRegister,
                        rios.SensorRegister)) {
                    NowF53Status.SensorRegister = rios.SensorRegister;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("SensorRegister :"
                            + NowF53Status.SensorRegister + ">"
                            + rios.SensorRegister);
                    DeviceBillDispenseStatus.OtherStatus2 = rios.SensorRegister;

                }
                if (checkStrChange(NowF53Status.CassetteRegister, rios.CassetteRegister)) {
                    NowF53Status.CassetteRegister = rios.CassetteRegister;
                    is_status_change = true;
                    obj.OtherChange = true;
                    System.out.println("CassetteRegister :"
                            + NowF53Status.CassetteRegister + ">"
                            + rios.CassetteRegister);

                }
                if (checkStrChange(NowF53Status.DFCS, rios.DFCS)) {
                    NowF53Status.DFCS = rios.DFCS;
//                    is_status_change = true;
//                    obj.OtherChange = true;

//                    System.out.println("DFCS :" + NowF53Status.DFCS + ">" + rios.DFCS);
                }
                if (checkCstLen(rios)) {
                    is_status_change = true;
                    obj.CstLenChange = true;
                }
                if (checkCstThickness(rios)) {
                    is_status_change = true;
                    obj.CstThicknessChange = true;
                }
                if (is_status_change) {
                    System.out.println("Save F53 Status");
                    try {
                        JSONObject json_obj = new JSONObject();
                        F53.packF53Status(json_obj, NowF53Status);
                        GPref.putStr(mContext, R.string.pref_f53_status, json_obj.toString());
                        pushF53Status(json_obj);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            boolean is_iot_change = false;
            if (checkStrChange(DeviceBillDispenseStatus.ErrorStatus, rios.ErrorCode)) {
                is_iot_change = true;
                DeviceBillDispenseStatus.ErrorStatus = rios.ErrorCode;
            }
            if (checkStrChange(DeviceBillDispenseStatus.ErrorMsg, rios.ErrorAddress)) {
                is_iot_change = true;
                DeviceBillDispenseStatus.ErrorMsg = rios.ErrorAddress;
            }
            if (checkStrChange(DeviceBillDispenseStatus.OtherStatus1, rios.ErrorRegister)) {
                is_iot_change = true;
                DeviceBillDispenseStatus.OtherStatus1 = rios.ErrorRegister;
            }
            if (checkStrChange(DeviceBillDispenseStatus.OtherStatus2, rios.SensorRegister)) {
                is_iot_change = true;
                DeviceBillDispenseStatus.OtherStatus2 = rios.SensorRegister;
            }
            if (checkStrChange(DeviceBillDispenseStatus.OtherStatus3, rios.CassetteRegister)) {
                is_iot_change = true;
                DeviceBillDispenseStatus.OtherStatus3 = rios.CassetteRegister;
            }
            if (checkStrChange(DeviceBillDispenseStatus.OtherStatus4, rios.getDH0_DH1_DH2())) {
                is_iot_change = true;
                DeviceBillDispenseStatus.OtherStatus4 = rios.getDH0_DH1_DH2();
            }

            if (is_iot_change) {
                ICheckApplication.getMainDB().updateKioskDeviceStatus(DeviceBillDispenseStatus);
                pushDeviceStatus(DeviceBillDispenseStatus);
            }

            if (obj.isOtherChange()) {
                DeviceReserveStatus.F53OtherChange(NowF53Status);
            }
            if (obj.isCstLenChange()) {
                DeviceReserveStatus.F53CstLenChange(NowF53Status);
            }
            if (obj.isCstThicknessChange()) {
                DeviceReserveStatus.F53CstThicknessChange(NowF53Status);
            }

            if (is_status_change) {
//                UpdateReaderStatusService.CheckDataNow();
            }

            if (checkCstSettings(rios)) {
                obj.CstSettingChange = true;
            }

            return obj;
        }

        private boolean checkCstThickness(F53.F53Status rios) {
            boolean is_status_change = false;
            if (NowF53Status.Cst1Thickness != rios.Cst1Thickness) {
                NowF53Status.Cst1Thickness = rios.Cst1Thickness;
                is_status_change = true;
            }
            if (NowF53Status.Cst2Thickness != rios.Cst2Thickness) {
                NowF53Status.Cst2Thickness = rios.Cst2Thickness;
                is_status_change = true;
            }
            if (NowF53Status.Cst3Thickness != rios.Cst3Thickness) {
                NowF53Status.Cst3Thickness = rios.Cst3Thickness;
                is_status_change = true;
            }
            if (NowF53Status.Cst4Thickness != rios.Cst4Thickness) {
                NowF53Status.Cst4Thickness = rios.Cst4Thickness;
                is_status_change = true;
            }

            if (NowF53Status.Cst1Status != rios.Cst1Status) {
                NowF53Status.Cst1Status = rios.Cst1Status;
                is_status_change = true;
            }
            if (NowF53Status.Cst2Status != rios.Cst2Status) {
                NowF53Status.Cst2Status = rios.Cst2Status;
                is_status_change = true;
            }
            if (NowF53Status.Cst3Status != rios.Cst3Status) {
                NowF53Status.Cst3Status = rios.Cst3Status;
                is_status_change = true;
            }
            if (NowF53Status.Cst4Status != rios.Cst4Status) {
                NowF53Status.Cst4Status = rios.Cst4Status;
                is_status_change = true;
            }
            return is_status_change;
        }

        private boolean checkCstLen(F53.F53Status rios) {
            boolean is_status_change = false;
            if (NowF53Status.Cst1LenH != rios.Cst1LenH) {
                NowF53Status.Cst1LenH = rios.Cst1LenH;
                is_status_change = true;
            }
            if (NowF53Status.Cst1LenL != rios.Cst1LenL) {
                NowF53Status.Cst1LenL = rios.Cst1LenL;
                is_status_change = true;
            }

            if (NowF53Status.Cst2LenH != rios.Cst2LenH) {
                NowF53Status.Cst2LenH = rios.Cst2LenH;
                is_status_change = true;
            }
            if (NowF53Status.Cst2LenL != rios.Cst2LenL) {
                NowF53Status.Cst2LenL = rios.Cst2LenL;
                is_status_change = true;
            }

            if (NowF53Status.Cst3LenH != rios.Cst3LenH) {
                NowF53Status.Cst3LenH = rios.Cst3LenH;
                is_status_change = true;
            }
            if (NowF53Status.Cst3LenL != rios.Cst3LenL) {
                NowF53Status.Cst3LenL = rios.Cst3LenL;
                is_status_change = true;
            }

            if (NowF53Status.Cst4LenH != rios.Cst4LenH) {
                NowF53Status.Cst4LenH = rios.Cst4LenH;
                is_status_change = true;
            }
            if (NowF53Status.Cst4LenL != rios.Cst4LenL) {
                NowF53Status.Cst4LenL = rios.Cst4LenL;
                is_status_change = true;
            }
            return is_status_change;
        }

        private boolean checkCstSettings(F53.F53Status rios) {
            boolean is_status_change = false;
            if (NowF53CstLenSettings[0] != rios.Cst1LenH) {
                is_status_change = true;
            }
            if (NowF53CstLenSettings[1] != rios.Cst1LenL) {
                is_status_change = true;
            }
            if (NowF53CstLenSettings[2] != rios.Cst2LenH) {
                is_status_change = true;
            }
            if (NowF53CstLenSettings[3] != rios.Cst2LenL) {
                is_status_change = true;
            }
            if (NowF53CstLenSettings[4] != rios.Cst3LenH) {
                is_status_change = true;
            }
            if (NowF53CstLenSettings[5] != rios.Cst3LenL) {
                is_status_change = true;
            }
            if (NowF53CstLenSettings[6] != rios.Cst4LenH) {
                is_status_change = true;
            }
            if (NowF53CstLenSettings[7] != rios.Cst4LenL) {
                is_status_change = true;
            }

            if (NowF53CstThicknessSettings[0] != rios.Cst1Thickness) {
                is_status_change = true;
            }
            if (NowF53CstThicknessSettings[1] != rios.Cst2Thickness) {
                is_status_change = true;
            }
            if (NowF53CstThicknessSettings[2] != rios.Cst3Thickness) {
                is_status_change = true;
            }
            if (NowF53CstThicknessSettings[3] != rios.Cst4Thickness) {
                is_status_change = true;
            }
            return is_status_change;
        }

        //
        public void saveException(String pre_t, Exception e) {
            try {
                StringBuilder sb = new StringBuilder();
                if (pre_t != null) {
                    sb.append(pre_t);
                    sb.append(" ");
                }
                sb.append(MyPath.e(e));
//                ICheckLog.insertICheckLog(sb.toString(), ICheckLog.TYPE_NORMAL);
                BaseFragment.saveICheckLog(sb.toString());
            } catch (Exception e2) {
            }
        }

        public void addReader(DeviceParam rp) {
            RPList.add(rp);
        }

        private void setStop() {
            Stop = true;
        }

        public boolean isOver() {
            return isOver;
        }

        public void addSerialPortAction(SerialAction action, Object obj) {
            ActionList.add(new ThreadAction(action, obj));
        }

        public Lock ac_lock = new ReentrantLock();

        private boolean checkConnect(KioskDeviceStatus G3RStatus, boolean connect) {
            if (!connect) {
                if (G3RStatus.ConnectStatus) {
                    G3RStatus.ConnCount++;
                    if (G3RStatus.ConnCount >= 3) {
                        G3RStatus.ConnectStatus = false;
                        ICheckApplication.getMainDB().updateKioskDeviceStatusConnectStatus(G3RStatus);
                        System.out.println(DeviceType + ":" + G3RStatus.ConnectStatus);
                        sendOnStatusChange(DeviceType, G3RStatus);
                        BaseFragment.saveICheckLog(KioskDevice.getString(DeviceType) + "連線中斷");
                        ShopeeErrorRecord.insertError(KioskDevice.getString(DeviceType), ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                DeviceEventCode.EVENT_CODE_DEVICE_DISCONNECT, "連線中斷", ShopeeTools.ShopeeError.ERROR_TYPE_NETWORK_ERROR,
                                "檢查線路或重開設備", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                        KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CONNECT_ERROR, KioskDevice.getString(DeviceType) + "連線中斷");

//                        try {
//                            DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_DISCONNECT, DeviceEventLog.EVENT_TYPE_ERROR, "desc:[" + KioskDevice.getString(G3RStatus.ID) + "]" + "device disconnect (" + G3RStatus.DeviceParamID + ")", "device_type:" + G3RStatus.DeviceParamID);
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }

//                        try {
//                            String msg = "Hotel Module " + KioskDevice.getString(G3RStatus.ID) + "連線中斷(HotelModule:" + G3RStatus.ID + ")";
//                            System.out.println("save log " + msg);
//                            ModuleLog.insertModuleLog(msg, 0);
//                            UpdateReaderStatusService.CheckDataNow();
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }

                        return true;
                    }
                } else {
                    G3RStatus.ConnCount = 0;
                }
            } else {
                if (!G3RStatus.ConnectStatus) {
                    G3RStatus.ConnectStatus = connect;
                    ICheckApplication.getMainDB().updateKioskDeviceStatusConnectStatus(G3RStatus);
                    System.out.println(DeviceType + ":" + G3RStatus.ConnectStatus);
                    sendOnStatusChange(DeviceType, G3RStatus);
                    BaseFragment.saveICheckLog(KioskDevice.getString(DeviceType) + "連線恢復");
                    ShopeeErrorRecord.insertError(KioskDevice.getString(DeviceType), ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                            0, "連線恢復", 0, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
//                    try {
//                        DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_DISCONNECT, DeviceEventLog.EVENT_TYPE_ERROR, "desc:[" + KioskDevice.getString(G3RStatus.DeviceParamID) + "]" + "device connect (" + G3RStatus.DeviceParamID + ")", "device_type:" + G3RStatus.DeviceParamID);
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                    try {
//                        String msg = "Hotel Module " + KioskDevice.getString(G3RStatus.ID) + "重新連線(HotelModule:" + G3RStatus.ID + ")";
//                        System.out.println("save log " + msg);
//                        ModuleLog.insertModuleLog(msg, 0);
//                        UpdateReaderStatusService.CheckDataNow();
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
                    return true;
                }
                G3RStatus.ConnCount = 0;
            }
            return false;
        }

    }


    public void pushBackCoinMoneyObj(int stat, MoneyObj o, DCS0003.CRFShortStatus o2, boolean is_send_success) {
        try {
            AWSIotPublishLog obj = new AWSIotPublishLog();
//            JSONObject c = new JSONObject();
//            JSONObject d = new JSONObject();
//            JSONObject crf_d = new JSONObject();
//            if (o2 != null)
//                DCS0003.packCRFShortStatus(crf_d, o2);
//            d.put(MQTTSys.CRF_SHORT_STATUS, crf_d);
//            d.put(MQTTSys.COIN_STAT, o.convJSON());
//            d.put(MQTTSys.IS_SEND_SUCCESS, is_send_success ? 1 : 0);
//            c.put(MQTTSys.STAT, stat);
//            c.put(MQTTSys.DATA, d);
//            obj.ExtendStr2 = c.toString();
            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    public void pushCoinMoneyObj(int stat, MoneyObj o) {
        try {
//            AWSIotPublishLog obj = new AWSIotPublishLog();
//            JSONObject c = new JSONObject();
//            c.put(MQTTSys.STAT, stat);
//            c.put(MQTTSys.DATA, o.convJSON());
//            obj.ExtendStr2 = c.toString();
//            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pushBillMoneyObj(int stat, MoneyObj o) {
        try {
//            AWSIotPublishLog obj = new AWSIotPublishLog();
//            JSONObject c = new JSONObject();
//            c.put(MQTTSys.STAT, stat);
//            c.put(MQTTSys.DATA, o.convJSON());
//            obj.ExtendStr2 = c.toString();
//            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pushF53BillDispense(int stat, JSONObject o) {
        try {
//            AWSIotPublishLog obj = new AWSIotPublishLog();
//            JSONObject c = new JSONObject();
//            c.put(MQTTSys.STAT, stat);
//            c.put(MQTTSys.DATA, o);
//            obj.ExtendStr2 = c.toString();
//            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pushNowJCMCstCount(JSONArray jary) {
        try {
//            AWSIotPublishLog obj = new AWSIotPublishLog();
//            JSONObject c = new JSONObject();
//            c.put(MQTTSys.STAT, MQTTSys.STAT_JCM_CST_COUNT);
//            c.put(MQTTSys.DATA, jary);
//            obj.ExtendStr2 = c.toString();
//            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pushDeviceStatus(KioskDeviceStatus status) {
        try {
            AWSIotPublishLog obj = new AWSIotPublishLog();
            obj.Topic = AwsIotMqttService.getKioskDeviceStatusTopic();
            JSONObject c = status.convIOTJSON();
            obj.JSONObj = c;
            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 鎖控板狀態。OtherStatus1 為接點 JSON，展開成同層欄位一併送到設備狀態 topic。
     */
    public void pushLockCtrlStatus(KioskDeviceStatus status) {
        try {
            AWSIotPublishLog obj = new AWSIotPublishLog();
            obj.Topic = AwsIotMqttService.getKioskDeviceStatusTopic();
            JSONObject c = status.convIOTJSON();
            if (status.OtherStatus1 != null && status.OtherStatus1.startsWith("{")) {
                JSONObject io = new JSONObject(status.OtherStatus1);
                java.util.Iterator<String> keys = io.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    c.put(key, io.get(key));
                }
            }
            obj.JSONObj = c;
            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pushF53Status(JSONObject status) {
        try {
//            AWSIotPublishLog obj = new AWSIotPublishLog();
//            JSONObject c = new JSONObject();
//            c.put(MQTTSys.STAT, MQTTSys.STAT_53_STATUS);
//            c.put(MQTTSys.DATA, status);
//            obj.ExtendStr2 = c.toString();
//            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // 新增退鈔動作
    public static void addBillDispenseAction(SerialAction action, Object obj) {
        try {
            if (instance != null && instance.billDispenseThread != null) {
                instance.billDispenseThread.addSerialPortAction(action, obj);
            }
        } catch (Exception e) {
        }
    }

    // 新增退鈔動作
    public static void addMainBillDispenseAction(SerialAction action, Object obj) {
        try {
            if (instance != null && instance.mainBillModuleThread != null) {
                instance.mainBillModuleThread.addSerialPortAction(action, obj);
            }
        } catch (Exception e) {
        }
    }

    // 新增1元退幣動作
    public static void addCoin1DispenseAction(SerialAction action, Object obj) {
        try {
            if (instance != null && instance.coinDispenseHopper1Thread != null) {
                instance.coinDispenseHopper1Thread.addSerialPortAction(action, obj);
            }
        } catch (Exception e) {
        }
    }

    // 新增5元退幣動作
    public static void addCoin5DispenseAction(SerialAction action, Object obj) {
        try {
            if (instance != null && instance.coinDispenseHopper5Thread != null) {
                instance.coinDispenseHopper5Thread.addSerialPortAction(action, obj);
            }
        } catch (Exception e) {
        }
    }

    // 新增10元退幣動作
    public static void addCoin10DispenseAction(SerialAction action, Object obj) {
        try {
            if (instance != null && instance.coinDispenseHopper10Thread != null) {
                instance.coinDispenseHopper10Thread.addSerialPortAction(action, obj);
            }
        } catch (Exception e) {
        }
    }

    // 新增50元退幣動作
    public static void addCoin50DispenseAction(SerialAction action, Object obj) {
        try {
            if (instance != null && instance.coinDispenseHopper50Thread != null) {
                instance.coinDispenseHopper50Thread.addSerialPortAction(action, obj);
            }
        } catch (Exception e) {
        }
    }

    /* 共用 */
    private synchronized SerialPort isSerialOpen(SerialPort sp, String port_name, int parity) {
        return isSerialOpen(sp, port_name, 9600, parity);
    }

    public static synchronized SerialPort isSerialOpen(SerialPort sp, String port_name, int baudrate, int parity) {
        if (sp != null) {
            return sp;
        }
        try {
            sp = new SerialPort(new File(port_name), baudrate, 8, 1, parity, 0);
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sp;
    }

    public static synchronized SerialPort isSerialOpen(SerialPort sp, String port_name, int baudrate, int databits, int stopbits, int parity) {
        if (sp != null) {
            return sp;
        }
        try {
            sp = new SerialPort(new File(port_name), baudrate, databits, stopbits, parity, 0);
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sp;
    }

    public static synchronized void closePort(SerialPort sp) {
        try {
            if (sp == null) {
                return;
            }
            sp.close();
            sp = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void clearRS232(SerialPort sp) {
        try {
            long st = System.currentTimeMillis();
            while (System.currentTimeMillis() - st < 10 * 1000) {
                byte[] temp = sp.readByteByLen(64);
                if (temp != null) {
                    System.out.println("clear 232 bytes:" + ReaderTools.ConvHex(temp));
                    try {
                        BaseFragment.saveICheckLog("清除Port:" + sp.getPortName() + "資料 len:" + temp.length + " res:" + ReaderTools.ConvHex(temp));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (temp.length < 64) break;
                } else {
                    break;
                }
                ReaderTools.Sleep(100);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 刷卡機232
     */
    public static byte[] sendEDC232(EDCMethod obj, int baudrate, int parity, int res_total_len, int res_timeout) {
        return sendEDC232(obj, baudrate, 8, 1, parity, res_total_len, res_timeout);
    }

    public static byte[] sendEDC232(EDCMethod obj, int baudrate, int databits, int stopbits, int parity, int res_total_len, int res_timeout) {
        SerialPort sp = null;
        try {
            String edc_name = obj.getEDCName();

            sp = SerialCoreManager.isSerialOpen(null, ICheckApplication.Param_ttyCreditCardRS232Name, baudrate, databits, stopbits, parity);
            if (sp != null) {
                clearRS232(sp);
                byte[] cmds = obj.getCmds();
                try {
                    BaseFragment.saveICheckLog("送出" + edc_name + ":" + new String(cmds));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                sp.writeCmdNoR(cmds);
                long st = System.currentTimeMillis();
                List<Byte> echo_list = new ArrayList<Byte>();
                //兩秒內讀取0x06
                while (System.currentTimeMillis() - st < 2 * 1000) {
                    byte[] temp = sp.readByteByLen(1);
                    if (temp != null) {
                        echo_list.add(temp[0]);
                        if (echo_list.size() >= 2) {
                            break;
                        }
                    }
                    ReaderTools.Sleep(100);
                }
                System.out.println("232 echo cost:" + (System.currentTimeMillis() - st));
                byte[] echo = null;
                if (!echo_list.isEmpty()) {
                    echo = new byte[echo_list.size()];
                    for (int i = 0; i < echo_list.size(); i++) {
                        echo[i] = echo_list.get(i);
                    }
                }
                try {
                    if (!echo_list.isEmpty()) {
                        byte[] temp = new byte[echo_list.size()];
                        for (int i = 0; i < temp.length; i++) {
                            temp[i] = echo_list.get(i);
                        }
                        BaseFragment.saveICheckLog("接收" + edc_name + " len:" + temp.length + " res:" + ReaderTools.ConvHex(temp));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (echo != null && echo.length >= 2 && echo[0] == 0x06 && echo[1] == 0x06) {
                    List<Byte> list = new ArrayList<Byte>();
                    long st_time = System.currentTimeMillis();
                    while (System.currentTimeMillis() - st_time < res_timeout * 1000 && list.size() < (res_total_len + 3)) {
//                        echo = sp.readByte(64, 200);
                        echo = sp.readByteByLen(64);
                        if (echo != null) {
                            System.out.println("len:" + echo.length + " read:" + ReaderTools.ConvHex(echo));
                            for (byte a : echo) {
                                list.add(a);
                            }
                            continue;
                        }
                        ReaderTools.Sleep(100);
                    }
                    try {
                        if (!list.isEmpty()) {
                            byte[] temp = new byte[list.size()];
                            for (int i = 0; i < temp.length; i++) {
                                temp[i] = list.get(i);
                            }
                            BaseFragment.saveICheckLog("接收" + edc_name + " len:" + temp.length + " res:" + ReaderTools.ConvHex(temp));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    if (list.size() >= (res_total_len + 3) && list.get(0) == 0x02) {
                        sp.writeCmdNoR(new byte[]{0x06, 0x06});
                        ReaderTools.Sleep(500);
                        System.out.println("OK");
                        System.out.println("-----------------");
                        byte[] temp = new byte[res_total_len];
                        for (int i = 0; i < res_total_len; i++) {
                            temp[i] = list.get(i + 1);
                        }
                        System.out.println(ReaderTools.ConvHex(temp));
                        System.out.println(new String(temp));
                        return temp;
                    } else {
                        System.out.println("false " + list.size());
                    }
                } else {
                    if (echo != null) {
                        System.out.println("echo format err:" + ReaderTools.ConvHex(echo));
                    } else {
                        System.out.println("echo null");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            SerialCoreManager.closePort(sp);
        }
        return null;
    }

    public interface TaishinS300RS232Listener {
        void onResult(TaishinS300RS232 obj);
    }

    /**
     * Posiflex 接刷卡機232
     */
    public static byte[] sendEDC232Posiflex(EDCMethod obj, int baudrate, int parity, int res_total_len, int res_timeout) {
        return sendEDC232Posiflex(obj, baudrate, 8, 1, parity, res_total_len, res_timeout);
    }

    public static byte[] sendEDC232Posiflex(EDCMethod obj, int baudrate, int databits, int stopbits, int parity, int res_total_len, int res_timeout) {
        String com = ICheckApplication.Param_ttyCreditCardRS232Name;
        PosiflexDeviceManager.SerialQueue queue = null;
        try {
            String edc_name = obj.getEDCName();
            boolean is_open = PosiflexDeviceManager.OpenSerialCOM(com, baudrate, databits, stopbits, parity, 0);
            if (!is_open) {
                return null;
            }
            queue = new PosiflexDeviceManager.SerialQueue(com);
            ReaderTools.Sleep(1000);
            queue.clearQueue();

            byte[] cmds = obj.getCmds();
            try {
                BaseFragment.saveICheckLog("Posiflex送出" + edc_name + ":" + new String(cmds));
            } catch (Exception e) {
                e.printStackTrace();
            }
            SerialPortFunctions.Write(com, cmds);
            long st = System.currentTimeMillis();
            List<Byte> echo_list = new ArrayList<Byte>();
            //兩秒內讀取0x06
            while (System.currentTimeMillis() - st < 5 * 1000) {
                byte[] temp = queue.readQueue(2);
                if (temp != null) {
//                    echo_list.add(temp[0]);
                    for (int i = 0; i < temp.length; i++) {
                        echo_list.add(temp[i]);
                    }
                    if (echo_list.size() >= 2) {
                        break;
                    }
                }
                ReaderTools.Sleep(100);
            }
            System.out.println("232 echo cost:" + (System.currentTimeMillis() - st));
            byte[] echo = null;
            if (!echo_list.isEmpty()) {
                echo = new byte[echo_list.size()];
                for (int i = 0; i < echo_list.size(); i++) {
                    echo[i] = echo_list.get(i);
                }
            }
            try {
                if (!echo_list.isEmpty()) {
                    byte[] temp = new byte[echo_list.size()];
                    for (int i = 0; i < temp.length; i++) {
                        temp[i] = echo_list.get(i);
                    }
                    System.out.println("Posiflex接收 len:" + temp.length + " res:" + ReaderTools.ConvHex(temp));
                    BaseFragment.saveICheckLog("Posiflex接收" + edc_name + " len:" + temp.length + " res:" + ReaderTools.ConvHex(temp));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (echo != null && echo.length >= 2 && echo[0] == 0x06 && echo[1] == 0x06) {
                List<Byte> list = new ArrayList<Byte>();
                long st_time = System.currentTimeMillis();
                while (System.currentTimeMillis() - st_time < res_timeout * 1000 && list.size() < (res_total_len + 3)) {
                    echo = queue.readQueue(res_total_len + 3);
                    if (echo != null) {
                        System.out.println("Posiflex接收 len:" + echo.length + " read:" + ReaderTools.ConvHex(echo));
                        for (byte a : echo) {
                            list.add(a);
                        }
                        continue;
                    }
                    ReaderTools.Sleep(10);
                }
                try {
                    if (!list.isEmpty()) {
                        byte[] temp = new byte[list.size()];
                        for (int i = 0; i < temp.length; i++) {
                            temp[i] = list.get(i);
                        }
                        String msg = "Posiflex接收" + edc_name + " len:" + temp.length + " res:" + ReaderTools.ConvHex(temp);
                        ICheckApplication.saveLogThreadPool.execute(new Runnable() {
                            @Override
                            public void run() {
                                System.out.println(msg);
                                BaseFragment.saveICheckLog(msg);
                            }
                        });
//                        System.out.println(msg);
//                        ICheckLog.insertICheckLog(msg, ICheckLog.TYPE_NORMAL);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (list.size() >= (res_total_len + 3) && list.get(0) == 0x02) {
                    SerialPortFunctions.Write(com, new byte[]{0x06, 0x06});
                    System.out.println("OK");
                    System.out.println("-----------------");
                    byte[] temp = new byte[res_total_len];
                    for (int i = 0; i < res_total_len; i++) {
                        temp[i] = list.get(i + 1);
                    }
                    System.out.println(ReaderTools.ConvHex(temp));
                    System.out.println(new String(temp));
                    ReaderTools.Sleep(500);
                    return temp;
                } else {
                    System.out.println("false " + list.size());
                }
            } else {
                if (echo != null) {
                    System.out.println("echo format err:" + ReaderTools.ConvHex(echo));
                } else {
                    System.out.println("echo null");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (queue != null) {
                queue.setOver();
                queue = null;
//                ReaderTools.Sleep(500);
            }
//            PosiflexDeviceManager.CloseSerialCOM(com);
        }
        return null;
    }

}
