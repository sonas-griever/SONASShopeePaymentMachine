package sonas.griever.shopee.protocol;

import com.amazonaws.mobileconnectors.iot.AWSIotMqttMessageDeliveryCallback;

import org.json.JSONObject;

import sonas.griever.cash.obj.MoneyObj;
import sonas.griever.crf.device.DCS0003;
import sonas.griever.shopee.core.AwsIotMqttService;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.listener.OnMoneyListener;
import sonas.griever.soyal.standard.obj.DeviceReserveStatus;
import sonas.griever.soyal.standard.obj.DeviceStatus;
import sonas.griever.soyal.standard.obj.MQTTSys;
import sonas.griever.soyal.tool.HotelModuleTools;
import sonas.griever.soyal.tool.ReaderTools;

public class ZENCashModuleTools {

    public interface ZENCashModuleListener {

        void onConnectFail(int code);

        void onStatSuccess(DeviceStatus bill_stat, DeviceStatus coin_stat);

    }

    public static final int FLOW_TYPE_PAYMENT = 0;
    public static final int FLOW_TYPE_RECEIVE_COIN_ONLY = 1;
    public static final int FLOW_TYPE_RECEIVE_BILL_ONLY = 2;
    public static final int FLOW_TYPE_DISPENSE_COIN = 3;
    public static final int FLOW_TYPE_DISPENSE_BILL = 4;

    public int FlowType;
    public OnMoneyListener mOnMoneyListener;
    public ZENCashModuleListener mZENCashModuleListener;
    private ZENCashModuleFlowThread mZenCMFlowThread;

    public ZENCashModuleTools(int type, ZENCashModuleListener listener1, OnMoneyListener listener2) {
        mZENCashModuleListener = listener1;
        mOnMoneyListener = listener2;
        FlowType = type;
    }

    public void start() {
        if (mZenCMFlowThread == null) {
            mZenCMFlowThread = new ZENCashModuleFlowThread();
            mZenCMFlowThread.start();
        }
    }

    public void stop() {
        if (mZenCMFlowThread != null) {
            mZenCMFlowThread.setStop();
        }
        mZenCMFlowThread = null;
    }

    public void setBackMoney(int back_action, int coin, int[] bill_csts) {
        if (mZenCMFlowThread != null) {
            mZenCMFlowThread.setBackMoney(back_action, coin, bill_csts);
        }
    }

    public void setOnReceiveEnd() {
        if (mZenCMFlowThread != null) {
            mZenCMFlowThread.setOnReceiveEnd();
        }
    }

    public static final int NOW_FOW_FLAG_CHECK_STAT = 0;
    public static final int NOW_FOW_FLAG_WAIT_STAT_RES = 1;
    public static final int NOW_FOW_FLAG_SEND_RECEIVE_MONEY = 2;
    public static final int NOW_FOW_FLAG_WAIT_RECEIVE_MONEY = 3;
    public static final int NOW_FOW_FLAG_STOP_RECEIVE_MONEY = 4;
    public static final int NOW_FOW_FLAG_WAIT_STOP_RECEIVE_MONEY = 5;
    public static final int NOW_FOW_FLAG_SEND_BACK_COINS = 6;
    public static final int NOW_FOW_FLAG_WAIT_BACK_COINS = 7;
    public static final int NOW_FOW_FLAG_SEND_BACK_COINS_NEXT = 8;
    public static final int NOW_FOW_FLAG_SEND_BACK_BILLS = 9;
    public static final int NOW_FOW_FLAG_WAIT_BACK_BILLS = 10;
    public static final int NOW_FOW_FLAG_SEND_BACK_BILLS_NEXT = 11;
    public static final int NOW_FOW_FLAG_WAIT_BACK_FINISH = 12;

    public static final int NOW_FOW_FLAG_WAIT_STAT_NOT_CONNECT = 101;
    public static final int NOW_FOW_FLAG_WAIT_STAT_NO_RES = 102;

    class ZENCashModuleFlowThread extends Thread {

        public boolean Stop = false;
        public int NowFlowFlag = 0;
        public int Error = 0;
        public MQTTPublishRes TempObj;
        public int BackAction;
        public int BackCoin;
        public int[] BackBill;

        public void setBackMoney(int back_action, int coin, int[] bill_csts) {
            BackAction = back_action;
            BackCoin = coin;
            BackBill = bill_csts;
            if (BackCoin > 0) {
                System.out.println("ZNE setBackMoney NOW_FOW_FLAG_SEND_BACK_COINS");
                NowFlowFlag = NOW_FOW_FLAG_SEND_BACK_COINS;
            } else {
                System.out.println("ZNE setBackMoney NOW_FOW_FLAG_SEND_BACK_BILLS");
                NowFlowFlag = NOW_FOW_FLAG_SEND_BACK_BILLS;
            }
        }

        public void setStop() {
            Stop = true;
        }

        public void setOnReceiveEnd() {
            NowFlowFlag = NOW_FOW_FLAG_STOP_RECEIVE_MONEY;
            System.out.println("ZNE setOnReceiveEnd NOW_FOW_FLAG_STOP_RECEIVE_MONEY");
        }

        public ZENCashModuleFlowThread() {

        }

        public void showConnectFail() {
            mZENCashModuleListener.onConnectFail(1);
            Stop = true;
        }

        @Override
        public void run() {
            super.run();
            AwsIotMqttService.setZENCashModuleStatListener(listener);
            try {
                while (!Stop) {
                    switch (NowFlowFlag) {
//                        case NOW_FOW_FLAG_CHECK_STAT: {
//                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_CHECK_STAT);
//                            if (AwsIotMqttService.publishCashModuleZen(MQTTSys.getQueryStatCmd().toString(), TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    System.out.println("ZNE NOW_FOW_FLAG_CHECK_STAT change NOW_FOW_FLAG_WAIT_STAT_RES");
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_STAT_RES;
//                                    continue;
//                                }
//                            }
//                            Error++;
//                            System.out.println("ZNE NOW_FOW_FLAG_CHECK_STAT publish error " + Error);
//                            if (Error >= 3) {
//                                System.out.println("ZEN CASH ERROR BREAK");
//                                showConnectFail();
//                            }
//                            break;
//                        }
                        case NOW_FOW_FLAG_WAIT_STAT_RES: {
                            if (TempObj != null) {
                                if (TempObj.isTimeOut(5000)) {//5秒沒收到視為無連線
                                    System.out.println("ZNE NOW_FOW_FLAG_WAIT_STAT_RES 5秒沒收到視為無連線");
                                    showConnectFail();
                                }
                            } else {
                                System.out.println("ZNE NOW_FOW_FLAG_WAIT_STAT_RES TempObj null");
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_STAT_NOT_CONNECT:
                        case NOW_FOW_FLAG_WAIT_STAT_NO_RES: {
                            System.out.println("ZNE NOT_CONNECT OR NO_RES");
                            showConnectFail();
                            break;
                        }
                        case NOW_FOW_FLAG_SEND_RECEIVE_MONEY: {
                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_SEND_RECEIVE_MONEY);
                            String cmd = null;
                            switch (FlowType) {
                                case FLOW_TYPE_RECEIVE_BILL_ONLY:
                                    cmd = MQTTSys.getReceiveBillOnlyCmd().toString();
                                    break;
                                case FLOW_TYPE_RECEIVE_COIN_ONLY:
                                    cmd = MQTTSys.getReceiveCoinOnlyCmd().toString();
                                    break;
                                case FLOW_TYPE_PAYMENT:
                                default:
                                    cmd = MQTTSys.getReceiveMoneyCmd().toString();
                                    break;
                            }
//                            if (AwsIotMqttService.publishCashModuleZen(cmd, TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    System.out.println("ZNE NOW_FOW_FLAG_SEND_RECEIVE_MONEY change NOW_FOW_FLAG_WAIT_RECEIVE_MONEY");
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_RECEIVE_MONEY;
//                                    continue;
//                                }
//                            }
                            Error++;
                            System.out.println("ZNE NOW_FOW_FLAG_SEND_RECEIVE_MONEY publish error " + Error);
                            if (Error >= 3) {
                                System.out.println("ZEN NOW_FOW_FLAG_SEND_RECEIVE_MONEY CASH ERROR BREAK");
                                showConnectFail();
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_RECEIVE_MONEY:
                            break;
                        case NOW_FOW_FLAG_STOP_RECEIVE_MONEY: {
                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_STOP_RECEIVE_MONEY);
//                            if (AwsIotMqttService.publishCashModuleZen(MQTTSys.getStopReceiveMoneyCmd().toString(), TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    System.out.println("ZNE NOW_FOW_FLAG_STOP_RECEIVE_MONEY change NOW_FOW_FLAG_WAIT_STOP_RECEIVE_MONEY");
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_STOP_RECEIVE_MONEY;
//                                    continue;
//                                }
//                            }
                            System.out.println("ZNE NOW_FOW_FLAG_STOP_RECEIVE_MONEY publish error");
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_STOP_RECEIVE_MONEY:
                            break;
                        case NOW_FOW_FLAG_SEND_BACK_COINS: {
                            int[] hoppers = DCS0003
                                    .getTWDDispenseCustom(
                                            BaseFragment.getCRFHopperSettings(),
                                            BackCoin,
                                            getCRFHoppers());
                            if (hoppers == null) {
                                hoppers = new int[8];
                                hoppers[5] = 1;
                            }
                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_SEND_BACK_COINS);
//                            if (AwsIotMqttService.publishCashModuleZen(MQTTSys.getDispenseCoinCmd(hoppers).toString(), TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_COINS change NOW_FOW_FLAG_WAIT_BACK_COINS");
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_COINS;
//                                    continue;
//                                } else {
//                                    System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_COINS 失敗 change NOW_FOW_FLAG_WAIT_BACK_COINS");
////                                    ICheckLog.insertICheckLog("MQTT送出退出硬幣失敗", ICheckLog.TYPE_ERROR);
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_COINS;
//                                }
//                            } else {
//                                System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_COINS publish error");
//                            }
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_BACK_COINS: {
                            if (TempObj != null) {
                                if (TempObj.isTimeOut(5000)) {//5秒沒收到視為失敗
                                    if (BackBill != null) {
                                        NowFlowFlag = NOW_FOW_FLAG_SEND_BACK_BILLS;
                                        System.out.println("ZNE NOW_FOW_FLAG_WAIT_BACK_COINS change NOW_FOW_FLAG_SEND_BACK_BILLS");
                                    } else {
                                        NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_FINISH;
                                        System.out.println("ZNE NOW_FOW_FLAG_WAIT_BACK_COINS change NOW_FOW_FLAG_WAIT_BACK_FINISH");
                                    }
//                                    mOnMoneyListener.onBackCoinCRF((HotelModuleTools.PayOutStatusCRF) null, BackAction);
                                } else {
                                    System.out.println("ZNE NOW_FOW_FLAG_WAIT_BACK_COINS TimeOut");
                                }
                            } else {
                                System.out.println("ZNE NOW_FOW_FLAG_WAIT_BACK_COINS TempObj null");
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_SEND_BACK_COINS_NEXT: {
                            if (BackBill != null) {
                                NowFlowFlag = NOW_FOW_FLAG_SEND_BACK_BILLS;
                                System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_COINS_NEXT change NOW_FOW_FLAG_SEND_BACK_BILLS");
                            } else {
                                NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_FINISH;
                                System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_COINS_NEXT change NOW_FOW_FLAG_WAIT_BACK_FINISH");
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_SEND_BACK_BILLS: {
                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_SEND_BACK_BILLS);
//                            if (AwsIotMqttService.publishCashModuleZen(MQTTSys.getDispenseBillCmd(BackBill).toString(), TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_FINISH;
//                                    System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_BILLS change NOW_FOW_FLAG_WAIT_BACK_FINISH");
//                                    continue;
//                                } else {
//                                    System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_COINS 失敗 change NOW_FOW_FLAG_WAIT_BACK_FINISH");
////                                    ICheckLog.insertICheckLog("MQTT送出退出鈔票失敗", ICheckLog.TYPE_ERROR);
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_FINISH;
//                                }
//                            } else {
//                                System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_BILLS publish error");
//                            }
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_BACK_BILLS: {
                            if (TempObj != null) {
                                if (TempObj.isTimeOut(5000)) {// 5秒沒收到視為失敗
                                    System.out.println("ZNE NOW_FOW_FLAG_WAIT_BACK_BILLS change NOW_FOW_FLAG_WAIT_BACK_FINISH");
                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_FINISH;
//                                    mOnMoneyListener.onBillDispense((HotelModuleTools.PayOutStatusCRF) null, BackAction);
                                } else {
                                    System.out.println("ZNE NOW_FOW_FLAG_WAIT_BACK_BILLS TimeOut");
                                }
                            } else {
                                System.out.println("ZNE NOW_FOW_FLAG_WAIT_BACK_BILLS TempObj null");
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_SEND_BACK_BILLS_NEXT: {
                            NowFlowFlag = NOW_FOW_FLAG_WAIT_BACK_FINISH;
                            System.out.println("ZNE NOW_FOW_FLAG_SEND_BACK_BILLS_NEXT change NOW_FOW_FLAG_WAIT_BACK_FINISH");
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_BACK_FINISH:
                            break;
                    }
                    ReaderTools.Sleep(100);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            AwsIotMqttService.removeZENCashModuleStatListener(listener);
        }

        private AwsIotMqttService.ZENCashModuleStatListener listener = new AwsIotMqttService.ZENCashModuleStatListener() {
            @Override
            public void onStat(JSONObject c) {
                try {
                    int stat = c.getInt(MQTTSys.STAT);
                    switch (stat) {
                        case MQTTSys.STAT_BACK_BILL_RES: {
                            if (NowFlowFlag == NOW_FOW_FLAG_WAIT_BACK_BILLS) {
                                NowFlowFlag = NOW_FOW_FLAG_SEND_BACK_BILLS_NEXT;
                            }
                            break;
                        }
                        case MQTTSys.STAT_BACK_COIN_RES: {
                            if (NowFlowFlag == NOW_FOW_FLAG_WAIT_BACK_COINS) {
                                NowFlowFlag = NOW_FOW_FLAG_SEND_BACK_COINS_NEXT;
                            }
                            break;
                        }
                        case MQTTSys.STAT_DEVICE_STATUS: {
                            break;
                        }
                        case MQTTSys.STAT_JCM_NOW_RECEIVE_BILL: {
                            MoneyObj o = new MoneyObj();
                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                            // 推送目前已收
                            mOnMoneyListener.onReceiveBill(SerialCoreManager.convToMoneyStatus(o));
                            break;
                        }
                        case MQTTSys.STAT_CRF_NOW_RECEIVE_COIN: {
                            MoneyObj o = new MoneyObj();
                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                            // 推送目前已收
                            mOnMoneyListener.onReceiveCoin(SerialCoreManager.convToMoneyStatus(o));
                            break;
                        }
                        case MQTTSys.STAT_QUERY_ZEN_CM_STAT_RES: {
                            JSONObject d_jobj = c.getJSONObject(MQTTSys.DATA);
                            int res = d_jobj.getInt(MQTTSys.SERVICE);
                            boolean bill_conn = false;
                            boolean bill_d_conn = false;
                            boolean coin_conn = false;
                            DeviceStatus bill_stat = null;
                            DeviceStatus bill_d_stat = null;
                            DeviceStatus coin_stat = null;
                            int money_stat = -1;
                            if (res == 1) {
                                money_stat = d_jobj.getInt(MQTTSys.MONEY_STAT);
                                bill_stat = new DeviceStatus();
                                bill_stat.parseJSON(d_jobj.getJSONObject(MQTTSys.BILL_STAT));
                                bill_conn = bill_stat.ConnectStatus;
                                coin_stat = new DeviceStatus();
                                coin_stat.parseJSON(d_jobj.getJSONObject(MQTTSys.COIN_STAT));
                                coin_conn = coin_stat.ConnectStatus;
                                bill_d_stat = new DeviceStatus();
                                if (!d_jobj.isNull(MQTTSys.BILL_D_STAT)) {
                                    bill_d_stat.parseJSON(d_jobj.getJSONObject(MQTTSys.BILL_D_STAT));
                                    bill_d_conn = bill_d_stat.ConnectStatus;
                                }
                            }
                            System.out.println("ZEN MQTT RECEIVE STAT " + NowFlowFlag + " " + res + " " + money_stat + " " + bill_conn + " " + coin_conn + " " + bill_d_conn);
                            if (NowFlowFlag == NOW_FOW_FLAG_WAIT_STAT_RES) {
                                if (bill_conn && coin_conn && bill_d_conn) {
                                    switch (FlowType) {
                                        case FLOW_TYPE_PAYMENT:
                                        case FLOW_TYPE_RECEIVE_BILL_ONLY:
                                        case FLOW_TYPE_RECEIVE_COIN_ONLY:
                                            NowFlowFlag = NOW_FOW_FLAG_SEND_RECEIVE_MONEY;
                                            break;
                                        case FLOW_TYPE_DISPENSE_BILL:
                                        case FLOW_TYPE_DISPENSE_COIN:
                                        default:
                                            NowFlowFlag = NOW_FOW_FLAG_WAIT_STOP_RECEIVE_MONEY;
                                            break;
                                    }
                                    mZENCashModuleListener.onStatSuccess(bill_stat, coin_stat);
                                } else {
                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_STAT_NOT_CONNECT;
                                }
                            }
                            break;
                        }
                        case MQTTSys.STAT_JCM_NOW_RECEIVE_BILL_END: {
                            MoneyObj o = new MoneyObj();
                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                            mOnMoneyListener.onReceiveBill(SerialCoreManager.convToMoneyStatus(o));
                            // 推送目前已收
                            mOnMoneyListener.onReceiveBillEnd();
                            break;
                        }
                        case MQTTSys.STAT_CRF_NOW_RECEIVE_COIN_END: {
                            MoneyObj o = new MoneyObj();
                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                            // 推送目前已收
                            mOnMoneyListener.onReceiveCoin(SerialCoreManager.convToMoneyStatus(o));
                            mOnMoneyListener.onReceiveCoinEnd();
                            break;
                        }
                        case MQTTSys.STAT_JCM_NOW_BACK_BILL: {
//                            MoneyObj o = new MoneyObj();
//                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                            // 推送目前已收
                            break;
                        }
                        case MQTTSys.STAT_CRF_NOW_BACK_COIN: {
//                            MoneyObj o = new MoneyObj();
//                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
                            // 推送目前已收
                            break;
                        }
                        case MQTTSys.STAT_JCM_NOW_BACK_BILL_END: {
//                            MoneyObj o = new MoneyObj();
//                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                            // 推送目前已收
//                            System.out.println("MQTT CASH onBillDispense CALL " + BackAction);
//                            mOnMoneyListener.onBillDispense(SerialCoreManager.convToPayOutStatusCRF(0, o), BackAction);
                            break;
                        }
                        case MQTTSys.STAT_F53_NOW_BACK_BILL_END: {
                            JSONObject data_jobj = c.getJSONObject(MQTTSys.DATA);
                            HotelModuleTools.BillDispenseStatusF53 obj = HotelModuleTools.BillDispenseStatusF53.parse(data_jobj);
                            // 推送目前已收
                            System.out.println("MQTT CASH onBillDispense F53 CALL " + BackAction);
                            mOnMoneyListener.onBillDispense(obj, BackAction);
                            break;
                        }
                        case MQTTSys.STAT_CRF_NOW_BACK_COIN_END: {
//                            JSONObject d = c.getJSONObject(MQTTSys.DATA);
//                            MoneyObj o = new MoneyObj();
//                            o.parseJSON(d.getJSONObject(MQTTSys.COIN_STAT));
//                            HotelModuleTools.PayOutStatusCRF obj = SerialCoreManager.convToPayOutStatusCRF(0, o);
//                            if (!d.isNull(MQTTSys.CRF_SHORT_STATUS)) {
//                                boolean is_send = d.getInt(MQTTSys.IS_SEND_SUCCESS) == 1;
//                                DCS0003.CRFShortStatus t_o = new DCS0003.CRFShortStatus();
//                                DCS0003.parseCRFShortStatus(d.getJSONObject(MQTTSys.CRF_SHORT_STATUS), t_o);
//                                if (is_send) {
//                                    obj.mMoneyStatus.mCRFStatus = t_o;
//                                } else {
//                                    obj.mMoneyStatus.mCRFStatus = new DCS0003.CRFShortStatus();
//                                    obj.mMoneyStatus.mCRFStatus.ErrCode = t_o.ErrCode;
//                                    obj.mMoneyStatus.mCRFStatus.Info = t_o.Info;
//                                    obj.mMoneyStatus.mCRFStatus.StateNumber = t_o.StateNumber;
//                                }
//                            }
//                            // 推送目前已收
//                            System.out.println("MQTT CASH onBackCoinCRF CALL " + BackAction);
//                            mOnMoneyListener.onBackCoinCRF(obj, BackAction);
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

    }

    public int[] getCRFHoppers() {
        DeviceReserveStatus drs = null;
//        ICheckApplication.getMainDB().getDeviceReserveStatusByID(DeviceReserveStatus.CRF_COIN_CASH);
        int[] hoppers = new int[8];
        if (drs != null) {
            try {
                hoppers[0] = Integer.parseInt(drs.StatusA);
                hoppers[1] = Integer.parseInt(drs.StatusB);
                hoppers[2] = Integer.parseInt(drs.StatusC);
                hoppers[3] = Integer.parseInt(drs.StatusD);
                hoppers[4] = Integer.parseInt(drs.StatusE);
                hoppers[5] = Integer.parseInt(drs.StatusF);
                hoppers[6] = Integer.parseInt(drs.StatusG);
                hoppers[7] = Integer.parseInt(drs.StatusH);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return hoppers;
    }

    public static class MQTTPublishRes {

        public int Action;

        public int Status = -1;
        public long StartTime;

        public MQTTPublishRes(int action) {
            Action = action;
            StartTime = System.currentTimeMillis();
        }

        public boolean isTimeOut(long t) {
            return System.currentTimeMillis() - StartTime >= t;
        }

        public boolean checkSuccess() {
            return checkSuccess(1000);
        }

        public boolean checkSuccess(long wait) {
            long st = System.currentTimeMillis();
            while ((System.currentTimeMillis() - st) < wait) {
                if (isCallBack()) {
                    break;
                }
                ReaderTools.Sleep(1);
            }
            return isSuccess();
        }

        public boolean isSuccess() {
            return Status == 0;
        }

        public boolean isCallBack() {
            return Status != -1;
        }

        public AWSIotMqttMessageDeliveryCallback callback = new AWSIotMqttMessageDeliveryCallback() {
            @Override
            public void statusChanged(AWSIotMqttMessageDeliveryCallback.MessageDeliveryStatus status, Object userData) {
                try {
                    switch (status) {
                        case Success:
                            Status = 0;
                            break;
                        case Fail:
                            Status = 2;
                            break;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Status = 1;
                }
            }
        };

    }

}
