package sonas.griever.shopee.core;

import android.content.Context;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import android_serialport_api.SerialPort;
import griever.app.tools.GPref;
import sonas.griever.cash.obj.MoneyObj;
import sonas.griever.crf.device.DCS0003;
import sonas.griever.jcm.device.F53;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.listener.OnMoneyListener;
import sonas.griever.shopee.listener.OnQRCodeScanListener;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.obj.param.KioskErrorRecord;
import sonas.griever.shopee.obj.param.ShopeeErrorRecord;
import sonas.griever.soyal.standard.obj.CRFChange;
import sonas.griever.soyal.standard.obj.DeviceEventCode;
import sonas.griever.soyal.standard.obj.DeviceReserveStatus;
import sonas.griever.soyal.standard.obj.DeviceStatus;
import sonas.griever.soyal.standard.obj.F53Change;
import sonas.griever.soyal.tool.HotelModuleTools;

public class SerialCoreManagerBase {

    /* */
    public static final Lock PrinterLock = new ReentrantLock();

    public boolean initSuccess;

    //
    protected Context mContext;

    protected ReentrantLock CoinDispenseHopper1RS232Lock = new ReentrantLock();
    protected ReentrantLock CoinDispenseHopper5RS232Lock = new ReentrantLock();
    protected ReentrantLock CoinDispenseHopper10RS232Lock = new ReentrantLock();
    protected ReentrantLock CoinDispenseHopper50RS232Lock = new ReentrantLock();

    protected ReentrantLock MainBillModuleRS232Lock = new ReentrantLock();


    protected ReentrantLock CoinDispenseRS232Lock = new ReentrantLock();
    protected ReentrantLock CoinReceiveRS232Lock = new ReentrantLock();
    protected ReentrantLock QRCodeRS232Lock = new ReentrantLock();
    protected ReentrantLock LockCtrlRS485Lock = new ReentrantLock();
    protected ReentrantLock BillReceiveRS232Lock = new ReentrantLock();
    protected ReentrantLock BillDispenseRS232Lock = new ReentrantLock();

    protected SerialPort LockCtrlRS485SP;
    protected SerialPort QRCodeRS232SP;
    protected SerialPort BillReceiveRS232SP;
    protected SerialPort BillDispenseRS232SP;
    protected SerialPort CoinReceiveRS232SP;
    protected SerialPort MainBillModuleRS232SP;
    protected SerialPort CoinDispenseHopper1RS232SP;
    protected SerialPort CoinDispenseHopper2RS232SP;
    protected SerialPort CoinDispenseHopper3RS232SP;
    protected SerialPort CoinDispenseHopper4RS232SP;

    protected GPIOManager gpioCtrlManager;// GPIO控制LED
    public SerialCoreManager.SerialPortThread lockCtrlThread;// LockCtrlRS485SP
    protected SerialCoreManager.SerialPortThread qrCodeThread;// QRCodeRS232
    public SerialCoreManager.SerialPortThread printThread;// Printer
    public SerialCoreManager.SerialPortThread coinReceiveThread;// 收幣機
    public SerialCoreManager.SerialPortThread mainBillModuleThread;// 主收鈔機
    public SerialCoreManager.SerialPortThread billReceiveThread;// 收鈔機
    public SerialCoreManager.SerialPortThread billDispenseThread;// 找鈔機

    public SerialCoreManager.SerialPortThread coinDispenseHopper1Thread;// 退幣機1
    public SerialCoreManager.SerialPortThread coinDispenseHopper5Thread;// 退幣機5
    public SerialCoreManager.SerialPortThread coinDispenseHopper10Thread;// 退幣機10
    public SerialCoreManager.SerialPortThread coinDispenseHopper50Thread;// 退幣機50

    //
    public KioskDeviceStatus DevicePrinterStatus;
    public DeviceStatus DevicePatchNoticeStatus;
    public KioskDeviceStatus DeviceCoinReceiveStatus;
    public KioskDeviceStatus DeviceBillReceiveStatus;
    public KioskDeviceStatus DeviceBillDispenseStatus;
    public KioskDeviceStatus DeviceQRCodeModuleStatus;
    public KioskDeviceStatus DeviceLEDModuleStatus;
    public KioskDeviceStatus DeviceDetectDeviceStatus;

    public KioskDeviceStatus DeviceMainBillModuleStatus;
    public KioskDeviceStatus DeviceBackCoin1Status;
    public KioskDeviceStatus DeviceBackCoin5Status;
    public KioskDeviceStatus DeviceBackCoin10Status;
    public KioskDeviceStatus DeviceBackCoin50Status;
    public KioskDeviceStatus DeviceLockCtrlStatus;

    public DCS0003.CRFAllStatus NowCRFStatus;
    protected F53.F53Status NowF53Status;
    public int[] NowF53Csts;
//    public int[] NowJCMCsts;

    public static DeviceReserveStatus.DeviceReserveStatusListener mDeviceReserveStatusListener = new DeviceReserveStatus.DeviceReserveStatusListener() {

        @Override
        public void onDeviceReserveStatusSave(DeviceReserveStatus obj) {
            try {
                System.out.println("onDeviceReserveStatusSave:" + obj.DeviceID);
//                ICheckApplication.getMainDB().updateDeviceReserveStatus(obj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    public static final int MONEY_RECEIVE_FLAG_NONE = 0;// 無
    public static final int MONEY_RECEIVE_FLAG_ING = 1;// 收錢中
    public static final int MONEY_RECEIVE_FLAG_END = 2;// 結束
    // 收幣.投幣.收鈔
    protected int MoneyStatus;
    protected int BackupMoneyStatus;

    protected int BackCoinStatus;
    protected int BackBillStatus;
    protected int MainBackBillStatus;

    protected int BillMoneyCollectFlag;//
    protected int CollectBillStatus;//
    protected MoneyObj NowCoinMoneyObj;
    protected MoneyObj NowBillMoneyObj;
    protected MoneyObj NowMainBillMoneyObj;
    protected MoneyObj NowBackCoinMoneyObj;
    protected MoneyObj NowBackBillMoneyObj;
    protected MoneyObj NowMainBackBillMoneyObj;
    protected MoneyObj NowCollectBillMoneyObj;
    protected int CoinMoneyReceiveFlag;// 收錢
    protected int BillMoneyReceiveFlag;// 收錢
    protected int MainBillMoneyReceiveFlag;// 收錢
    public MoneyObj LastCoinMoneyObj;// 暫存用
    public MoneyObj LastBillMoneyObj;// 暫存用
    public MoneyObj LastMainBillMoneyObj;// 暫存用

    public void clearLastMoneyObj() {
        LastMainBillMoneyObj.clearMoney();
        LastCoinMoneyObj.clearMoney();
        LastBillMoneyObj.clearMoney();
        CoinMoneyReceiveFlag = MONEY_RECEIVE_FLAG_NONE;
        BillMoneyReceiveFlag = MONEY_RECEIVE_FLAG_NONE;
        MainBillMoneyReceiveFlag = MONEY_RECEIVE_FLAG_NONE;
    }

    protected int[] NowJCMCstCount = new int[4];
    //    private int[] NowJCMCstSettings = new int[4];
    protected int[] NowF53CstLenSettings = new int[8];
    protected int[] NowF53CstThicknessSettings = new int[4];

    public static final int MONEY_STATUS_NORMAL = 0;// 無
    public static final int MONEY_STATUS_RECEIVE_MONEY = 1;// 收錢
    public static final int MONEY_STATUS_BACK_MONEY = 2;// 退錢
    public static final int MONEY_STATUS_WAIT_INVOICES = 3;// 等待發票
    public static final int MONEY_STATUS_RECEIVE_COIN_ONLY = 4;// 只收硬幣
    public static final int MONEY_STATUS_RECEIVE_BILL_ONLY = 5;// 只收鈔票

    protected final int TenCoinNode = 0;
    protected final int FiftyCoinNode = 1;

    private void applyCoinFullNotice(boolean status, String coinName) {
        if (DevicePatchNoticeStatus == null) {
            return;
        }
        ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
        if (status) {
            ShopeeErrorRecord.insertError(coinName, ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                    DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_NEAR_FULL, "超過通知水位"
                    , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_HIGH_LEVEL, "清幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
            KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_HIGH_LEVEL, coinName + "超過通知水位");
        } else {
            ShopeeErrorRecord.insertError(coinName, ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                    DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_NEAR_FULL, "水位正常"
                    , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_HIGH_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
        }
    }

    /**
     * 硬幣 發票 補給狀況
     */
    public void setDevicePatchNotice(int id, boolean status) {
        try {
            if (DevicePatchNoticeStatus != null) {
                switch (id) {
                    case PatchManager.DEVICE_BACK_ONE_COIN:// 1元
                        if (DevicePatchNoticeStatus.DI06 != status) {
                            DevicePatchNoticeStatus.DI06 = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
//                            int err_status = status ? ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR : ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL;
                            if (status) {
                                ShopeeErrorRecord.insertError("1元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "低於水位"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, "補幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_LOW_LEVEL, "1元數量低於水位");
                            } else {
                                ShopeeErrorRecord.insertError("1元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "水位正常"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
//                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CONNECT_ERROR, "1元數量低於水位");
                            }
////                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Hopper 1]" + "coin low level");
//                                AWSIotNotifyLog.addKioskHighNotify("1元零錢箱低幣位");
//                            }
                        }
                        break;
                    case PatchManager.DEVICE_BACK_FIVE_COIN:// 5元
                        if (DevicePatchNoticeStatus.DI05 != status) {
                            DevicePatchNoticeStatus.DI05 = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
                            if (status) {
                                ShopeeErrorRecord.insertError("5元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "低於水位"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, "補幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_LOW_LEVEL, "5元數量低於水位");
                            } else {
                                ShopeeErrorRecord.insertError("5元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "水位正常"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
                            }
//                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Hopper 5]" + "coin low level");
//                                AWSIotNotifyLog.addKioskHighNotify("5元零錢箱低幣位");
//                            }
                        }
                        break;
                    case PatchManager.DEVICE_BACK_TEN_COIN:// 10元
                        if (DevicePatchNoticeStatus.MainKeypadLockStatus != status) {
                            DevicePatchNoticeStatus.MainKeypadLockStatus = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
                            if (status) {
                                ShopeeErrorRecord.insertError("10元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "低於水位"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, "補幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_LOW_LEVEL, "10元數量低於水位");
                            } else {
                                ShopeeErrorRecord.insertError("10元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "水位正常"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
                            }

//                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Hopper 10]" + "coin low level");
//                                AWSIotNotifyLog.addKioskHighNotify("10元零錢箱低幣位");
//                            }
                        }
                        break;
                    case PatchManager.DEVICE_BACK_ONE_COIN_FULL_NOTIFY:
                        if (DevicePatchNoticeStatus.DI07 != status) {
                            DevicePatchNoticeStatus.DI07 = status;
                            applyCoinFullNotice(status, "1元數量");
                        }
                        break;
                    case PatchManager.DEVICE_BACK_FIVE_COIN_FULL_NOTIFY:
                        if (DevicePatchNoticeStatus.DI03 != status) {
                            DevicePatchNoticeStatus.DI03 = status;
                            applyCoinFullNotice(status, "5元數量");
                        }
                        break;
                    case PatchManager.DEVICE_BACK_TEN_COIN_FULL_NOTIFY:// 10元滿幣通知
                        if (DevicePatchNoticeStatus.DI04 != status) {
                            DevicePatchNoticeStatus.DI04 = status;
                            applyCoinFullNotice(status, "10元數量");
                        }
                        break;
                    case PatchManager.DEVICE_BACK_FIFTY_COIN_FULL_NOTIFY:
                        if (DevicePatchNoticeStatus.DI02 != status) {
                            DevicePatchNoticeStatus.DI02 = status;
                            applyCoinFullNotice(status, "50元數量");
                        }
                        break;
                    case PatchManager.DEVICE_BACK_FIFTY_COIN:// 50元
                        if (DevicePatchNoticeStatus.MainDoorRelayStatus != status) {
                            DevicePatchNoticeStatus.MainDoorRelayStatus = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
                            if (status) {
                                ShopeeErrorRecord.insertError("50元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "低於水位"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, "補幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_LOW_LEVEL, "50元數量低於水位");
                            } else {
                                ShopeeErrorRecord.insertError("50元數量", ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "水位正常"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
                            }
//                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Hopper 50]" + "coin low level");
//                                AWSIotNotifyLog.addKioskHighNotify("50元零錢箱低幣位");
//                            }
                        }
                        break;
                    case PatchManager.DEVICE_PRINT_PAPER:// 發票
//                        switch (ICheckApplication.Param_PrinterModule) {
//                            case KioskSys.PRINTER_MODULE_RS232LIB:
//                            case KioskSys.PRINTER_MODULE_USBLIB:
//                            case KioskSys.PRINTER_MODULE_POSIFLEX:
//                                break;
//                            default:
                        if (DevicePatchNoticeStatus.MainAlarmRelayStatus != status) {
                            DevicePatchNoticeStatus.MainAlarmRelayStatus = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
////                                    UpdateReaderStatusService.CheckDataNow();
//                                    if (status) {
////                                        DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_PRINT_NEAR_EMPTY, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Printer]" + "paper low level");
//                                        AWSIotNotifyLog.addKioskHighNotify("熱感紙張快用完");
//                                    }
//                                    sendOnStatusChange(KioskDevice.DevicePrinter, DevicePatchNoticeStatus);
                        }
//                                break;
//                        }
                        break;
                    case PatchManager.DEVICE_BILL_100:// 紙鈔
                    case PatchManager.DEVICE_BILL_200:// 紙鈔
                    case PatchManager.DEVICE_BILL_500:// 紙鈔
                    case PatchManager.DEVICE_BILL_1000:// 紙鈔
                    case PatchManager.DEVICE_BILL_2000:// 紙鈔
                    case PatchManager.DEVICE_BILL_5000:// 紙鈔
                    case PatchManager.DEVICE_BILL_10000:// 紙鈔
                        if (DevicePatchNoticeStatus.MainArmingStatus != status) {
                            DevicePatchNoticeStatus.MainArmingStatus = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
                            if (status) {
                                ShopeeErrorRecord.insertError("鈔票數量", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_NEAR_FULL, "超過水位"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_HIGH_LEVEL, "補幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_HIGH_LEVEL, "鈔票數量超過水位");
                            } else {
                                ShopeeErrorRecord.insertError("鈔票數量", ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_NEAR_FULL, "水位正常"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_HIGH_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
                            }
//                            UpdateReaderStatusService.CheckDataNow();
                            if (status) {
//                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_BILL_RECEIVE_NEAR_FULL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Bill Acceptor]" + "bills near full");
//                                AWSIotNotifyLog.addKioskHighNotify("收鈔錢箱快滿了");
                            }
                        }
                        break;
                    case PatchManager.DEVICE_BILL_DISPENSE_CST1:// 錢箱1
                        if (DevicePatchNoticeStatus.MainAlarmActiveStatus != status) {
                            DevicePatchNoticeStatus.MainAlarmActiveStatus = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
                            if (status) {
                                ShopeeErrorRecord.insertError("找鈔錢箱1", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "低於水位"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, "補幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_LOW_LEVEL, "找鈔錢箱1低於水位");
                            } else {
                                ShopeeErrorRecord.insertError("找鈔錢箱1", ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "水位正常"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
                            }
//                            UpdateReaderStatusService.CheckDataNow();
                            if (status) {
//                                addBillDispenserLowLevel(1);
//                                AWSIotNotifyLog.addKioskHighNotify("找鈔錢箱1快沒了");
                            }
                        }
                        break;
                    case PatchManager.DEVICE_BILL_DISPENSE_CST2:// 錢箱2
                        if (DevicePatchNoticeStatus.MainReservedStatus != status) {
                            DevicePatchNoticeStatus.MainReservedStatus = status;
                            ICheckApplication.getMainDB().updateDeviceStatusRelayStatus(DevicePatchNoticeStatus);
                            if (status) {
                                ShopeeErrorRecord.insertError("找鈔錢箱2", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "低於水位"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, "補幣", ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_CASH_LOW_LEVEL, "找鈔錢箱2低於水位");
                            } else {
                                ShopeeErrorRecord.insertError("找鈔錢箱2", ShopeeTools.ShopeeError.DEVICE_STATUS_NORMAL,
                                        DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, "水位正常"
                                        , ShopeeTools.ShopeeError.ERROR_TYPE_CASH_LOW_LEVEL, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_NORMAL);
                            }
//                            UpdateReaderStatusService.CheckDataNow();
                            if (status) {
//                                addBillDispenserLowLevel(2);
//                                AWSIotNotifyLog.addKioskHighNotify("找鈔錢箱2快沒了");
                            }
                        }
                        break;
                    case PatchManager.DEVICE_BILL_DISPENSE_CST3:// 錢箱3
//                        if (DevicePatchNoticeStatus.MainEgressStatus != status) {
//                            DevicePatchNoticeStatus.MainEgressStatus = status;
////                            ICheckApplication.getMainDB().updateReaderParamRelayStatus(DevicePatchNoticeStatus);
////                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
//                                addBillDispenserLowLevel(3);
//                                AWSIotNotifyLog.addKioskHighNotify("找鈔錢箱3快沒了");
//                            }
//                        }
                        break;
                    case PatchManager.DEVICE_BILL_DISPENSE_CST4:// 錢箱4
//                        if (DevicePatchNoticeStatus.MainDoorSensorStatus != status) {
//                            DevicePatchNoticeStatus.MainDoorSensorStatus = status;
////                            ICheckApplication.getMainDB().updateReaderParamRelayStatus(DevicePatchNoticeStatus);
////                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
//                                addBillDispenserLowLevel(4);
//                                AWSIotNotifyLog.addKioskHighNotify("找鈔錢箱4快沒了");
//                            }
//                        }
                        break;
                    case PatchManager.DEVICE_CARD_OUT_COUNT:
//                        if (DevicePatchNoticeStatus.MainForceOpenAlarmStatus != status) {
//                            DevicePatchNoticeStatus.MainForceOpenAlarmStatus = status;
////                            ICheckApplication.getMainDB().updateReaderParamRelayStatus(DevicePatchNoticeStatus);
////                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_ISSUE_CARD_NEED_CLEAN, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[IssueCard]" + "need clean device");
//                            }
//                        }
                        break;
                    case PatchManager.DEVICE_CARD_STOCK_COUNT:
                    case PatchManager.DEVICE_CARD_STOCK_2_COUNT:
//                        if (DevicePatchNoticeStatus.DI07 != status) {
//                            System.out.println("DEVICE_CARD_STOCK_COUNT:" + " change to " + status);
//                            DevicePatchNoticeStatus.DI07 = status;
////                            ICheckApplication.getMainDB().updateReaderParamRelayStatus(DevicePatchNoticeStatus);
////                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_ISSUE_CARD_STOCK_LOW_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[IssueCard]" + "card stock low level");
//                                AWSIotNotifyLog.addKioskHighNotify("卡片低庫存通知");
//                            }
//                            sendOnStatusChange(KioskDevice.DevicePatchNotice, DevicePatchNoticeStatus);
//                        }
                        break;
                    case PatchManager.DEVICE_CARD_STOCK_FULL_COUNT:
//                        if (DevicePatchNoticeStatus.DI04 != status) {
//                            System.out.println("DEVICE_CARD_STOCK_FULL_COUNT:" + " change to " + status);
//                            DevicePatchNoticeStatus.DI04 = status;
////                            ICheckApplication.getMainDB().updateReaderParamRelayStatus(DevicePatchNoticeStatus);
////                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_ISSUE_CARD_STOCK_FULL_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[IssueCard]" + "card stock full level");
//                                AWSIotNotifyLog.addKioskHighNotify("卡片高庫存通知");
//                            }
//                            sendOnStatusChange(KioskDevice.DevicePatchNotice, DevicePatchNoticeStatus);
//                        }
                        break;
                    case PatchManager.DEVICE_CARD_CAPTURE_COUNT:
//                        if (DevicePatchNoticeStatus.DI03 != status) {
//                            System.out.println("DEVICE_CARD_CAPTURE_COUNT:" + " change to " + status);
//                            DevicePatchNoticeStatus.DI03 = status;
////                            ICheckApplication.getMainDB().updateReaderParamRelayStatus(DevicePatchNoticeStatus);
////                            UpdateReaderStatusService.CheckDataNow();
//                            if (status) {
////                                DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_ISSUE_CARD_CAPTURE_FULL_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[IssueCard]" + "card capture full level");
//                                AWSIotNotifyLog.addKioskHighNotify("收卡槽即滿通知");
//                            }
//                            sendOnStatusChange(KioskDevice.DevicePatchNotice, DevicePatchNoticeStatus);
//                        }
                        break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addBillDispenserLowLevel(int num) {
        try {
//            DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_BILL_DISPENSE_LOW_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[Bill Dispenser]" + "cst" + num + " bills low level", "cst:" + num);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void addCardOutCount() {
        addCardOutCount(1);
    }

    protected void addCardOutCount(int stock) {
        try {
            PatchManager.addPatch(mContext, PatchManager.DEVICE_CARD_OUT_COUNT, 1);
            switch (stock) {
                case 2:
                    PatchManager.subDispense(mContext, PatchManager.DEVICE_CARD_STOCK_2_COUNT, 1);
                    break;
                case 1:
                default:
                    PatchManager.subDispense(mContext, PatchManager.DEVICE_CARD_STOCK_COUNT, 1);
                    break;
            }
            PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_CARD_OUT_COUNT, Integer.parseInt(GPref.getPrefString(mContext, R.string.pref_card_out_count, "0")), PatchManager.ACTION_SET);
            switch (stock) {
                case 2:
                    PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_CARD_STOCK_2_COUNT, Integer.parseInt(GPref.getPrefString(mContext, R.string.pref_card_out_stock_2_count, "0")), PatchManager.ACTION_SET);
                    break;
                case 1:
                default:
                    PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_CARD_STOCK_COUNT, Integer.parseInt(GPref.getPrefString(mContext, R.string.pref_card_out_stock_count, "0")), PatchManager.ACTION_SET);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void addCardStockCount() {
        try {
            PatchManager.addPatch(mContext, PatchManager.DEVICE_CARD_STOCK_COUNT, 1);
            PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_CARD_STOCK_COUNT, Integer.parseInt(GPref.getPrefString(mContext, R.string.pref_card_out_stock_count, "0")), PatchManager.ACTION_SET);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void addCardCaptureCount() {
        try {
            PatchManager.addPatch(mContext, PatchManager.DEVICE_CARD_CAPTURE_COUNT, 1);
            PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_CARD_CAPTURE_COUNT, Integer.parseInt(GPref.getPrefString(mContext, R.string.pref_card_out_capture_stock_count, "0")), PatchManager.ACTION_SET);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setCstCount(int cst, int count) {
        try {
            int device = 0;
            int space = 0;
            int id = 0;
            switch (cst) {
                case 0:
                    device = PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST1;
                    id = R.string.pref_main_bill_dispense_cassette_1_count;
                    break;
                case 1:
                    device = PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST2;
                    id = R.string.pref_main_bill_dispense_cassette_2_count;
                    break;
                case 2:
                    device = PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST3;
                    id = R.string.pref_main_bill_dispense_cassette_3_count;
                    break;
                case 3:
                    device = PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST4;
                    id = R.string.pref_main_bill_dispense_cassette_4_count;
                    break;
                default:
                    return;
            }
            PatchManager.setReserve(mContext, device, count);
            PatchManager.addDeviceReserve(mContext, device, count, PatchManager.ACTION_SET);
            // GPref.putStr(mContext, id, String.valueOf(count));
            System.out.println("update cst:" + cst + " count:" + count);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected int MainBackMoneyStatusFlag;
    protected int BackMoneyStatusFlag;
    protected int BackCoin1StatusFlag;
    protected int BackCoin5StatusFlag;
    protected int BackCoin10StatusFlag;
    protected int BackCoin50StatusFlag;
    protected MoneyObj NowBackMoneyObj;
    protected MoneyObj NowBackCoin1Obj;
    protected MoneyObj NowBackCoin5Obj;
    protected MoneyObj NowBackCoin10Obj;
    protected MoneyObj NowBackCoin50Obj;

    public static final int BACK_MONEY_STATUS_NORMAL = 0;// 無
    public static final int BACK_MONEY_STATUS_START = 1;// 開始執行
    public static final int BACK_MONEY_STATUS_DISPENSE = 2;// 開始退錢
    public static final int BACK_MONEY_STATUS_END = 3;// 結束退錢
    public static final int BACK_MONEY_STATUS_STOP = 4;// 停止
    public static final int BACK_MONEY_STATUS_SUCCESS_AND_END = 5;// 成功結束
    public static final int BACK_MONEY_STATUS_FAIL_AND_END = 6;// 失敗結束

    public static final int COLLECT_MONEY_STATUS_NORMAL = 0;// 無
    public static final int COLLECT_MONEY_STATUS_START = 1;// 開始執行
    public static final int COLLECT_MONEY_STATUS_COLLECTING = 2;// 開始
    public static final int COLLECT_MONEY_STATUS_END = 3;// 結束退錢
    public static final int COLLECT_MONEY_STATUS_STOP = 4;// 停止
    public static final int COLLECT_MONEY_STATUS_SUCCESS_AND_END = 5;// 成功結束
    public static final int COLLECT_MONEY_STATUS_FAIL_AND_END = 6;// 失敗結束

    public static HotelModuleTools.PayOutStatusCRF convToPayOutStatusCRF(int flag, MoneyObj obj) {
        HotelModuleTools.PayOutStatusCRF r_obj = new HotelModuleTools.PayOutStatusCRF();
        r_obj.BackMoneyStatus = flag;
        r_obj.PayoutTotal = obj.TotalMoney;
        r_obj.mMoneyStatus = convToMoneyStatus(obj);
        return r_obj;
    }

    public static HotelModuleTools.MoneyStatus convToMoneyStatus(MoneyObj obj) {
        HotelModuleTools.MoneyStatus r_obj = new HotelModuleTools.MoneyStatus();
        r_obj.TotalMoney = obj.TotalMoney;
        r_obj.Bill_100_Count = obj.Bill_100_Count;
        r_obj.Bill_200_Count = obj.Bill_200_Count;
        r_obj.Bill_500_Count = obj.Bill_500_Count;
        r_obj.Bill_1000_Count = obj.Bill_1000_Count;
        r_obj.Bill_2000_Count = obj.Bill_2000_Count;
        r_obj.Bill_5000_Count = obj.Bill_5000_Count;
        r_obj.Bill_10000_Count = obj.Bill_10000_Count;
        r_obj.Coin_500_Count = obj.Coin_500_Count;
        r_obj.Coin_100_Count = obj.Coin_100_Count;
        r_obj.Coin_50_Count = obj.Coin_50_Count;
        r_obj.Coin_10_Count = obj.Coin_10_Count;
        r_obj.Coin_5_Count = obj.Coin_5_Count;
        r_obj.Coin_1_Count = obj.Coin_1_Count;
        r_obj.Cst1_Count = obj.Cst1_Count;
        r_obj.Cst2_Count = obj.Cst2_Count;
        r_obj.Cst1_Collection_Count = obj.Cst1_Collection_Count;
        r_obj.Cst2_Collection_Count = obj.Cst2_Collection_Count;
        r_obj.Cst3_Collection_Count = obj.Cst3_Collection_Count;
        r_obj.Cst4_Collection_Count = obj.Cst4_Collection_Count;
        return r_obj;
    }

    public void checkCstCount(int[] cst_count) {
        if (cst_count != null && cst_count.length > 0) {
            if (NowJCMCstCount == null || NowJCMCstCount.length != cst_count.length) {
                NowJCMCstCount = cst_count;
                for (int i = 0; i < NowJCMCstCount.length; i++) {
                    setCstCount(i, NowJCMCstCount[i]);
                }
                return;
            }
            for (int i = 0; i < NowJCMCstCount.length; i++) {
                if (NowJCMCstCount[i] != cst_count[i]) {
                    NowJCMCstCount[i] = cst_count[i];
                    setCstCount(i, NowJCMCstCount[i]);
                }
            }
        }
    }

    protected F53Change checkState(F53.F53Status rios) {
        boolean is_status_change = false;
        F53Change obj = new F53Change();
        try {
            if (NowF53Status == null) {
                NowF53Status = rios;
                is_status_change = true;
                System.out.println("New F53Status");
            } else {
                if (NowF53Status.DH0 != rios.DH0) {
                    NowF53Status.DH0 = rios.DH0;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (NowF53Status.DH1 != rios.DH1) {
                    NowF53Status.DH1 = rios.DH1;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowF53Status.ErrorCode, rios.ErrorCode)) {
                    NowF53Status.ErrorCode = rios.ErrorCode;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowF53Status.ErrorAddress, rios.ErrorAddress)) {
                    NowF53Status.ErrorAddress = rios.ErrorAddress;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowF53Status.Version, rios.Version)) {
                    NowF53Status.Version = rios.Version;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowF53Status.ErrorRegister, rios.ErrorRegister)) {
                    NowF53Status.ErrorRegister = rios.ErrorRegister;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowF53Status.SensorRegister, rios.SensorRegister)) {
                    NowF53Status.SensorRegister = rios.SensorRegister;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowF53Status.CassetteRegister, rios.CassetteRegister)) {
                    NowF53Status.CassetteRegister = rios.CassetteRegister;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowF53Status.DFCS, rios.DFCS)) {
                    NowF53Status.DFCS = rios.DFCS;
                    // is_status_change = true;
                    // obj.OtherChange = true;
                }
                if (checkCstLen(rios)) {
                    is_status_change = true;
                    obj.CstLenChange = true;
                }
                if (checkCstThickness(rios)) {
                    is_status_change = true;
                    obj.CstThicknessChange = true;
                }
            }
            if (is_status_change) {
                System.out.println("Save F53 Status");
                try {
                    JSONObject json_obj = new JSONObject();
                    F53.packF53Status(json_obj, NowF53Status);
                    GPref.putStr(mContext, R.string.pref_f53_status, json_obj.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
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

        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    protected boolean checkCstThickness(F53.F53Status rios) {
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

    protected boolean checkCstLen(F53.F53Status rios) {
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

    /* CRF收退幣機 , boolean check_alarm */
    public CRFChange checkState(DCS0003.CRFShortStatus rios) {
        CRFChange obj = new CRFChange();
        try {
            boolean is_status_change = false;
            if (NowCRFStatus == null) {
                if (rios instanceof DCS0003.CRFAllStatus) {
                    NowCRFStatus = (DCS0003.CRFAllStatus) rios;
                    obj.setAllChange();
                    is_status_change = true;
                    System.out.println("New CRFAllStatus");
                }
            } else {
                if (checkStrChange(NowCRFStatus.ErrCode, rios.ErrCode)) {
                    NowCRFStatus.ErrCode = rios.ErrCode;
                    is_status_change = true;
                    obj.ErrorChange = true;
                    obj.OtherChange = true;
                }

                // try {
                // if (NowCRFStatus.getError() ==
                // DCS0003.ERROR_CODE_TOP_TRAY_HAVE_MONEY) {
                // if (isAlarmCRFTopTray
                // && !DeviceCoinReceiveStatus.MainKeypadLockStatus) {// 通知有異物
                // try {
                // DeviceCoinReceiveStatus.MainKeypadLockStatus = true;
                // ICheckApplication.getMainDB()
                // .updateReaderParamRelayStatus(
                // DeviceCoinReceiveStatus);
                // } catch (Exception e) {
                // e.printStackTrace();
                // }
                // try {
                // DeviceEventLog
                // .insertDeviceEventLog(
                // DeviceEventCode.EVENT_CODE_CRF_TOP_TRAY_HAVE_MONEY,
                // DeviceEventLog.EVENT_TYPE_ERROR,
                // "desc:Coin Module Top Tray Detect");
                // } catch (Exception e) {
                // e.printStackTrace();
                // }
                // sendOnStatusChange(KioskDevice.DeviceCRFCoinModule,
                // DeviceCoinReceiveStatus);
                // }
                // } else {
                // if (DeviceCoinReceiveStatus.MainKeypadLockStatus) {// 解除通知
                // try {
                // DeviceCoinReceiveStatus.MainKeypadLockStatus = false;
                // ICheckApplication.getMainDB()
                // .updateReaderParamRelayStatus(
                // DeviceCoinReceiveStatus);
                // } catch (Exception e) {
                // e.printStackTrace();
                // }
                // sendOnStatusChange(KioskDevice.DeviceCRFCoinModule,
                // DeviceCoinReceiveStatus);
                // }
                // }
                // } catch (Exception e) {
                // e.printStackTrace();
                // }

                if (checkStrChange(NowCRFStatus.Info, rios.Info)) {
                    NowCRFStatus.Info = rios.Info;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkStrChange(NowCRFStatus.StateNumber, rios.StateNumber)) {
                    NowCRFStatus.StateNumber = rios.StateNumber;
                    is_status_change = true;
                    obj.StateChange = true;
                    obj.OtherChange = true;
                }
                if (NowCRFStatus.DepositCancelCount != rios.DepositCancelCount) {
                    NowCRFStatus.DepositCancelCount = rios.DepositCancelCount;
                    is_status_change = true;
                    obj.OtherChange = true;
                }
                if (checkDepositChange(rios)) {
                    is_status_change = true;
                    obj.DepoistChange = true;
                }
                if (checkDispenseChange(rios)) {
                    is_status_change = true;
                    obj.DispenseChange = true;
                }
                if (rios instanceof DCS0003.CRFAllStatus) {
                    try {
                        DCS0003.CRFAllStatus a_rios = (DCS0003.CRFAllStatus) rios;
                        if (checkCashChange(a_rios)) {
                            is_status_change = true;
                            obj.CashChange = true;
                        }
                        if (checkOverflowBoxChange(a_rios)) {
                            is_status_change = true;
                            obj.OverflowBoxChange = true;
                        }
                        if (checkPassSensorChange(a_rios)) {
                            is_status_change = true;
                            obj.PassSensorChange = true;
                        }
                        if (checkCountSensorChange(a_rios)) {
                            is_status_change = true;
                            obj.CountSensorChange = true;
                        }
                        if (checkCorrectedChange(a_rios)) {
                            is_status_change = true;
                            obj.CorrectedChange = true;
                        }
                        if (checkCashLevelChange(a_rios)) {
                            is_status_change = true;
                            obj.CashLevelChange = true;
                        }
                        if (checkStrChange(NowCRFStatus.FinalExecStatus, a_rios.FinalExecStatus)) {
                            NowCRFStatus.FinalExecStatus = a_rios.FinalExecStatus;
                            is_status_change = true;
                            obj.OtherChange = true;
                        }
                        if (NowCRFStatus.NGCoinCount != a_rios.NGCoinCount) {
                            NowCRFStatus.NGCoinCount = a_rios.NGCoinCount;
                            is_status_change = true;
                            obj.OtherChange = true;
                        }
                        if (NowCRFStatus.OptionCassetteStatus != a_rios.OptionCassetteStatus) {
                            NowCRFStatus.OptionCassetteStatus = a_rios.OptionCassetteStatus;
                            is_status_change = true;
                            obj.OtherChange = true;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            if (is_status_change) {
                // System.out.println("Save CRF Status");
                try {
                    JSONObject json_obj = new JSONObject();
                    DCS0003.packCRFAllStatus(json_obj, NowCRFStatus);
                    GPref.putStr(mContext, R.string.pref_crf_status, json_obj.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (obj.isOtherChange()) {
                DeviceReserveStatus.CRFOtherChange(NowCRFStatus);
            }
            if (obj.isCashChange()) {
                DeviceReserveStatus.CRFCashChange(NowCRFStatus);
            }
            if (obj.isDepoistChange()) {
                DeviceReserveStatus.CRFDepoistChange(NowCRFStatus);
            }
            if (obj.isDispenseChange()) {
                DeviceReserveStatus.CRFDispenseChange(NowCRFStatus);
            }
            if (obj.isOverflowBoxChange()) {
                DeviceReserveStatus.CRFOverflowBoxChange(NowCRFStatus);
            }
            if (obj.isCorrectedChange()) {
                DeviceReserveStatus.CRFCorrectedChange(NowCRFStatus);
            }
            if (obj.isPassSensorChange()) {
                DeviceReserveStatus.CRFPassSensorChange(NowCRFStatus);
            }
            if (obj.isCountSensorChange()) {
                DeviceReserveStatus.CRFCountSensorChange(NowCRFStatus);
            }
            if (obj.isCashLevelChange()) {
                DeviceReserveStatus.CRFCashLevelChange(NowCRFStatus);
            }

            if (is_status_change) {
//                UpdateReaderStatusService.CheckDataNow();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    protected boolean checkDepositChange(DCS0003.CRFShortStatus rios) {
        boolean is_status_change = false;
        if (NowCRFStatus.DepositACount != rios.DepositACount) {
            NowCRFStatus.DepositACount = rios.DepositACount;
            is_status_change = true;
        }
        if (NowCRFStatus.DepositBCount != rios.DepositBCount) {
            NowCRFStatus.DepositBCount = rios.DepositBCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DepositCCount != rios.DepositCCount) {
            NowCRFStatus.DepositCCount = rios.DepositCCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DepositDCount != rios.DepositDCount) {
            NowCRFStatus.DepositDCount = rios.DepositDCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DepositECount != rios.DepositECount) {
            NowCRFStatus.DepositECount = rios.DepositECount;
            is_status_change = true;
        }
        if (NowCRFStatus.DepositFCount != rios.DepositFCount) {
            NowCRFStatus.DepositFCount = rios.DepositFCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DepositGCount != rios.DepositGCount) {
            NowCRFStatus.DepositGCount = rios.DepositGCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DepositHCount != rios.DepositHCount) {
            NowCRFStatus.DepositHCount = rios.DepositHCount;
            is_status_change = true;
        }
        return is_status_change;
    }

    protected boolean checkDispenseChange(DCS0003.CRFShortStatus rios) {
        boolean is_status_change = false;
        if (NowCRFStatus.DispenseACount != rios.DispenseACount) {
            NowCRFStatus.DispenseACount = rios.DispenseACount;
            is_status_change = true;
        }
        if (NowCRFStatus.DispenseBCount != rios.DispenseBCount) {
            NowCRFStatus.DispenseBCount = rios.DispenseBCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DispenseCCount != rios.DispenseCCount) {
            NowCRFStatus.DispenseCCount = rios.DispenseCCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DispenseDCount != rios.DispenseDCount) {
            NowCRFStatus.DispenseDCount = rios.DispenseDCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DispenseECount != rios.DispenseECount) {
            NowCRFStatus.DispenseECount = rios.DispenseECount;
            is_status_change = true;
        }
        if (NowCRFStatus.DispenseFCount != rios.DispenseFCount) {
            NowCRFStatus.DispenseFCount = rios.DispenseFCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DispenseGCount != rios.DispenseGCount) {
            NowCRFStatus.DispenseGCount = rios.DispenseGCount;
            is_status_change = true;
        }
        if (NowCRFStatus.DispenseHCount != rios.DispenseHCount) {
            NowCRFStatus.DispenseHCount = rios.DispenseHCount;
            is_status_change = true;
        }
        return is_status_change;
    }

    protected boolean checkCashChange(DCS0003.CRFAllStatus rios) {
        boolean is_status_change = false;
        if (NowCRFStatus.CashACount != rios.CashACount) {
            is_status_change = true;
        }
        if (NowCRFStatus.CashBCount != rios.CashBCount) {
            is_status_change = true;
        }
        if (NowCRFStatus.CashCCount != rios.CashCCount) {
            is_status_change = true;
        }
        if (NowCRFStatus.CashDCount != rios.CashDCount) {
            is_status_change = true;
        }
        if (NowCRFStatus.CashECount != rios.CashECount) {
            is_status_change = true;
        }
        if (NowCRFStatus.CashFCount != rios.CashFCount) {
            is_status_change = true;
        }
        if (NowCRFStatus.CashGCount != rios.CashGCount) {
            is_status_change = true;
        }
        if (NowCRFStatus.CashHCount != rios.CashHCount) {
            is_status_change = true;
        }

        if (is_status_change) {
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("CRF Hopper Count Change:");
                sb.append("[HoperA]" + NowCRFStatus.CashACount + ">" + rios.CashACount);
                sb.append(",");
                sb.append("[HoperB]" + NowCRFStatus.CashBCount + ">" + rios.CashBCount);
                sb.append(",");
                sb.append("[HoperC]" + NowCRFStatus.CashCCount + ">" + rios.CashCCount);
                sb.append(",");
                sb.append("[HoperD]" + NowCRFStatus.CashDCount + ">" + rios.CashDCount);
                sb.append(",");
                sb.append("[HoperE]" + NowCRFStatus.CashECount + ">" + rios.CashECount);
                sb.append(",");
                sb.append("[HoperF]" + NowCRFStatus.CashFCount + ">" + rios.CashFCount);
                sb.append(",");
                sb.append("[HoperG]" + NowCRFStatus.CashGCount + ">" + rios.CashGCount);
                sb.append(",");
                sb.append("[HoperH]" + NowCRFStatus.CashHCount + ">" + rios.CashHCount);
                BaseFragment.saveICheckLog(sb.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
            NowCRFStatus.CashACount = rios.CashACount;
            NowCRFStatus.CashBCount = rios.CashBCount;
            NowCRFStatus.CashCCount = rios.CashCCount;
            NowCRFStatus.CashDCount = rios.CashDCount;
            NowCRFStatus.CashECount = rios.CashECount;
            NowCRFStatus.CashFCount = rios.CashFCount;
            NowCRFStatus.CashGCount = rios.CashGCount;
            NowCRFStatus.CashHCount = rios.CashHCount;
        }
        return is_status_change;
    }

    protected boolean checkOverflowBoxChange(DCS0003.CRFAllStatus rios) {
        boolean is_status_change = false;
        if (NowCRFStatus.OverflowBoxACount != rios.OverflowBoxACount) {
            NowCRFStatus.OverflowBoxACount = rios.OverflowBoxACount;
            is_status_change = true;
        }
        if (NowCRFStatus.OverflowBoxBCount != rios.OverflowBoxBCount) {
            NowCRFStatus.OverflowBoxBCount = rios.OverflowBoxBCount;
            is_status_change = true;
        }
        if (NowCRFStatus.OverflowBoxCCount != rios.OverflowBoxCCount) {
            NowCRFStatus.OverflowBoxCCount = rios.OverflowBoxCCount;
            is_status_change = true;
        }
        if (NowCRFStatus.OverflowBoxDCount != rios.OverflowBoxDCount) {
            NowCRFStatus.OverflowBoxDCount = rios.OverflowBoxDCount;
            is_status_change = true;
        }
        if (NowCRFStatus.OverflowBoxECount != rios.OverflowBoxECount) {
            NowCRFStatus.OverflowBoxECount = rios.OverflowBoxECount;
            is_status_change = true;
        }
        if (NowCRFStatus.OverflowBoxFCount != rios.OverflowBoxFCount) {
            NowCRFStatus.OverflowBoxFCount = rios.OverflowBoxFCount;
            is_status_change = true;
        }
        if (NowCRFStatus.OverflowBoxGCount != rios.OverflowBoxGCount) {
            NowCRFStatus.OverflowBoxGCount = rios.OverflowBoxGCount;
            is_status_change = true;
        }
        if (NowCRFStatus.OverflowBoxHCount != rios.OverflowBoxHCount) {
            NowCRFStatus.OverflowBoxHCount = rios.OverflowBoxHCount;
            is_status_change = true;
        }
        return is_status_change;
    }

    protected boolean checkCorrectedChange(DCS0003.CRFAllStatus rios) {
        boolean is_status_change = false;
        if (NowCRFStatus.CorrectedACount != rios.CorrectedACount) {
            NowCRFStatus.CorrectedACount = rios.CorrectedACount;
            is_status_change = true;
        }
        if (NowCRFStatus.CorrectedBCount != rios.CorrectedBCount) {
            NowCRFStatus.CorrectedBCount = rios.CorrectedBCount;
            is_status_change = true;
        }
        if (NowCRFStatus.CorrectedCCount != rios.CorrectedCCount) {
            NowCRFStatus.CorrectedCCount = rios.CorrectedCCount;
            is_status_change = true;
        }
        if (NowCRFStatus.CorrectedDCount != rios.CorrectedDCount) {
            NowCRFStatus.CorrectedDCount = rios.CorrectedDCount;
            is_status_change = true;
        }
        if (NowCRFStatus.CorrectedECount != rios.CorrectedECount) {
            NowCRFStatus.CorrectedECount = rios.CorrectedECount;
            is_status_change = true;
        }
        if (NowCRFStatus.CorrectedFCount != rios.CorrectedFCount) {
            NowCRFStatus.CorrectedFCount = rios.CorrectedFCount;
            is_status_change = true;
        }
        if (NowCRFStatus.CorrectedGCount != rios.CorrectedGCount) {
            NowCRFStatus.CorrectedGCount = rios.CorrectedGCount;
            is_status_change = true;
        }
        if (NowCRFStatus.CorrectedHCount != rios.CorrectedHCount) {
            NowCRFStatus.CorrectedHCount = rios.CorrectedHCount;
            is_status_change = true;
        }
        return is_status_change;
    }

    protected boolean checkPassSensorChange(DCS0003.CRFAllStatus rios) {
        boolean is_status_change = false;
        if (NowCRFStatus.PassSensor1 != rios.PassSensor1) {
            NowCRFStatus.PassSensor1 = rios.PassSensor1;
            is_status_change = true;
        }
        if (NowCRFStatus.PassSensor2 != rios.PassSensor2) {
            NowCRFStatus.PassSensor2 = rios.PassSensor2;
            is_status_change = true;
        }
        if (NowCRFStatus.PassSensor3 != rios.PassSensor3) {
            NowCRFStatus.PassSensor3 = rios.PassSensor3;
            is_status_change = true;
        }
        if (NowCRFStatus.PassSensor4 != rios.PassSensor4) {
            NowCRFStatus.PassSensor4 = rios.PassSensor4;
            is_status_change = true;
        }
        if (NowCRFStatus.PassSensor5 != rios.PassSensor5) {
            NowCRFStatus.PassSensor5 = rios.PassSensor5;
            is_status_change = true;
        }
        if (NowCRFStatus.PassSensor6 != rios.PassSensor6) {
            NowCRFStatus.PassSensor6 = rios.PassSensor6;
            is_status_change = true;
        }
        return is_status_change;
    }

    protected boolean checkCountSensorChange(DCS0003.CRFAllStatus rios) {
        boolean is_status_change = false;
        if (NowCRFStatus.CountSensor1 != rios.CountSensor1) {
            NowCRFStatus.CountSensor1 = rios.CountSensor1;
            is_status_change = true;
        }
        if (NowCRFStatus.CountSensor2 != rios.CountSensor2) {
            NowCRFStatus.CountSensor2 = rios.CountSensor2;
            is_status_change = true;
        }
        if (NowCRFStatus.CountSensor3 != rios.CountSensor3) {
            NowCRFStatus.CountSensor3 = rios.CountSensor3;
            is_status_change = true;
        }
        if (NowCRFStatus.CountSensor4 != rios.CountSensor4) {
            NowCRFStatus.CountSensor4 = rios.CountSensor4;
            is_status_change = true;
        }
        if (NowCRFStatus.CountSensor5 != rios.CountSensor5) {
            NowCRFStatus.CountSensor5 = rios.CountSensor5;
            is_status_change = true;
        }
        return is_status_change;
    }

    protected boolean checkCashLevelChange(DCS0003.CRFAllStatus rios) {
        boolean is_status_change = false;
        if (checkStrChange(NowCRFStatus.CashLevelA, rios.CashLevelA)) {
            checkLevelChangeEvent(0, NowCRFStatus.CashLevelA, rios.CashLevelA, rios.CashACount);
            NowCRFStatus.CashLevelA = rios.CashLevelA;
            is_status_change = true;
        }
        if (checkStrChange(NowCRFStatus.CashLevelB, rios.CashLevelB)) {
            checkLevelChangeEvent(1, NowCRFStatus.CashLevelB, rios.CashLevelB, rios.CashBCount);
            NowCRFStatus.CashLevelB = rios.CashLevelB;
            is_status_change = true;
        }
        if (checkStrChange(NowCRFStatus.CashLevelC, rios.CashLevelC)) {
            checkLevelChangeEvent(2, NowCRFStatus.CashLevelC, rios.CashLevelC, rios.CashCCount);
            NowCRFStatus.CashLevelC = rios.CashLevelC;
            is_status_change = true;
        }
        if (checkStrChange(NowCRFStatus.CashLevelD, rios.CashLevelD)) {
            checkLevelChangeEvent(3, NowCRFStatus.CashLevelD, rios.CashLevelD, rios.CashDCount);
            NowCRFStatus.CashLevelD = rios.CashLevelD;
            is_status_change = true;
        }
        if (checkStrChange(NowCRFStatus.CashLevelE, rios.CashLevelE)) {
            checkLevelChangeEvent(4, NowCRFStatus.CashLevelE, rios.CashLevelE, rios.CashECount);
            NowCRFStatus.CashLevelE = rios.CashLevelE;
            is_status_change = true;
        }
        if (checkStrChange(NowCRFStatus.CashLevelF, rios.CashLevelF)) {
            checkLevelChangeEvent(5, NowCRFStatus.CashLevelF, rios.CashLevelF, rios.CashFCount);
            NowCRFStatus.CashLevelF = rios.CashLevelF;
            is_status_change = true;
        }
        if (checkStrChange(NowCRFStatus.CashLevelG, rios.CashLevelG)) {
            checkLevelChangeEvent(6, NowCRFStatus.CashLevelG, rios.CashLevelG, rios.CashGCount);
            NowCRFStatus.CashLevelG = rios.CashLevelG;
            is_status_change = true;
        }
        if (checkStrChange(NowCRFStatus.CashLevelH, rios.CashLevelH)) {
            checkLevelChangeEvent(7, NowCRFStatus.CashLevelH, rios.CashLevelH, rios.CashHCount);
            NowCRFStatus.CashLevelH = rios.CashLevelH;
            is_status_change = true;
        }
        return is_status_change;
    }

    protected void checkLevelChangeEvent(int hopper, String old_level, String new_level, int now_count) {
        try {
            int old_l = DCS0003.getCashLevel(old_level);
            int new_l = DCS0003.getCashLevel(new_level);
            String hopper_name = "Hopper" + (String.valueOf((char) (hopper + 65)));
            switch (new_l) {
                case DCS0003.CASH_LEVEL_NEAR_EMPTY:// 快空
                    if (old_l != DCS0003.CASH_LEVEL_EMPTY) {// 空的到快空為補錢不需發報
//                        DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_LOW_LEVEL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[" + hopper_name + "]" + "cash level near empty, now count:" + now_count, "hopper:" + (hopper + 1));
                    }
                    break;
                case DCS0003.CASH_LEVEL_EMPTY:// 空
                    if (old_l != DCS0003.CASH_LEVEL_NEAR_EMPTY) {// 快空到空，不需重複發報
//                        DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_EMPTY, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[" + hopper_name + "]" + "cash level empty", "hopper:" + (hopper + 1));
                    }
                    break;
                case DCS0003.CASH_LEVEL_NEAR_FULL:// 快滿
                case DCS0003.CASH_LEVEL_FULL:// 滿
                    if (old_l != DCS0003.CASH_LEVEL_FULL && old_l != DCS0003.CASH_LEVEL_NEAR_FULL) {// 滿變為快滿不需發報
//                        DeviceEventLog.insertDeviceEventLog(DeviceEventCode.EVENT_CODE_DEVICE_HOPPER_NEAR_FULL, DeviceEventLog.EVENT_TYPE_NOTIFY, "desc:[" + hopper_name + "]" + "cash level near full, now count:" + now_count, "hopper:" + (hopper + 1));
                    }
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * Hopper代號從0開始,Log從1開始
     */

    protected boolean checkStrChange(String str1, String str2) {
        boolean change = false;
        if (str1 != null && str2 != null) {
            change = !str1.equals(str2);
        } else if (str1 != null || str2 != null) {
            change = true;
        }
        return change;
    }

    // OnMoneyListener
    protected static OnMoneyListener mOnMoneyListener;

    public static void setOnMoneyListener(OnMoneyListener listener) {
        mOnMoneyListener = listener;
    }

    public static void removeOnMoneyListener() {
        mOnMoneyListener = null;
    }

    public void setMoneyStatus(int status) {
        MoneyStatus = status;
    }

    public void setBackupMoneyStatus(int status) {
        BackupMoneyStatus = status;
    }


    // OnStatusChangeListener
    protected static List<OnStatusChangeListener> mOnStatusChangeListenerList = new ArrayList<OnStatusChangeListener>();
    protected static Lock lock = new ReentrantLock();

    public static void setOnStatusChangeListener(OnStatusChangeListener listener) {
        try {
            lock.lock();
            if (!mOnStatusChangeListenerList.contains(listener)) {
                mOnStatusChangeListenerList.add(listener);
            }
        } catch (Exception e) {
        } finally {
            lock.unlock();
        }
    }

    public static void removeOnStatusChangeListener(OnStatusChangeListener listener) {
        try {
            lock.lock();
            if (mOnStatusChangeListenerList.contains(listener)) {
                mOnStatusChangeListenerList.remove(listener);
            }
        } catch (Exception e) {
        } finally {
            lock.unlock();
        }
    }

    public static void sendOnStatusChange(int device, KioskDeviceStatus obj) {
        try {
            lock.lock();
            for (OnStatusChangeListener lis : mOnStatusChangeListenerList) {
                lis.onStatusChange(device, obj);
            }
        } catch (Exception e) {
        } finally {
            lock.unlock();
        }
    }


    // OnQRCodeScanListener
    protected static OnQRCodeScanListener mOnQRCodeScanListener;

    public static void setOnQRCodeScanListener(OnQRCodeScanListener listener) {
        mOnQRCodeScanListener = listener;
    }

    public static void removeOnQRCodeScanListener() {
        mOnQRCodeScanListener = null;
    }

}
