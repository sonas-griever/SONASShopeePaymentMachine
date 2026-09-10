package sonas.griever.shopee.protocol;

import com.amazonaws.mobileconnectors.iot.AWSIotMqttMessageDeliveryCallback;

import org.json.JSONException;
import org.json.JSONObject;

import sonas.griever.cash.obj.MoneyObj;
import sonas.griever.shopee.core.AwsIotMqttService;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.listener.OnMoneyListener;
import sonas.griever.soyal.standard.obj.DeviceReserveStatus;
import sonas.griever.soyal.standard.obj.DeviceStatus;
import sonas.griever.soyal.standard.obj.MQTTSys;
import sonas.griever.soyal.tool.HotelModuleTools;
import sonas.griever.soyal.tool.ReaderTools;

public class ZENCashModuleV2Tools {


    public static final int FLOW_TYPE_PAYMENT = 0;

    public static final int MISSION_TYPE_PAYMENT = 0;
    public static final int MISSION_TYPE_BACK_DEPOSIT = 1;

    public int MissionType;
    public String MerchantTradeNo;
    public String BookingNo;
    public int TotalAboutToPay;
    public int PaymentTimer;
    public OnMoneyListener mOnMoneyListener;
    public ZENCashModuleTools.ZENCashModuleListener mZENCashModuleListener;
    private ZENCashModuleFlowThread mZenCMFlowThread;


    public ZENCashModuleV2Tools(String b_no, String m_no, int total, int timer, ZENCashModuleTools.ZENCashModuleListener listener1, OnMoneyListener listener2) {
        this(MISSION_TYPE_PAYMENT, b_no, m_no, total, timer, listener1, listener2);
    }

    public ZENCashModuleV2Tools(int m_type, String b_no, String m_no, int total, int timer, ZENCashModuleTools.ZENCashModuleListener listener1, OnMoneyListener listener2) {
        mZENCashModuleListener = listener1;
        mOnMoneyListener = listener2;
        MissionType = m_type;
        TotalAboutToPay = total;
        MerchantTradeNo = m_no;
        BookingNo = b_no;
        PaymentTimer = timer;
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

    public void setOnReceiveEnd() {
        if (mZenCMFlowThread != null) {
            mZenCMFlowThread.setOnReceiveEnd();
        }
    }

    public static final int NOW_FOW_FLAG_CHECK_STAT = 0;
    public static final int NOW_FOW_FLAG_WAIT_STAT_RES = 1;
    public static final int NOW_FOW_FLAG_SEND_PAYMENT_MISSION = 2;
    public static final int NOW_FOW_FLAG_WAIT_PAYMENT_MISSION_RES = 3;
    public static final int NOW_FOW_FLAG_SEND_CANCEL_MISSION = 4;
    //    public static final int NOW_FOW_FLAG_WAIT_STOP_RECEIVE_MONEY = 5;
    public static final int NOW_FOW_FLAG_WAIT_PAYMENT_FINISH = 6;

    public static final int NOW_FOW_FLAG_WAIT_STAT_NOT_CONNECT = 101;
    public static final int NOW_FOW_FLAG_WAIT_STAT_NO_RES = 102;
    public static final int NOW_FOW_FLAG_MISSION_NOT_READY = 103;

    class ZENCashModuleFlowThread extends Thread {

        public boolean Stop = false;
        public int NowFlowFlag = 0;
        public int Error = 0;
        public MQTTPublishRes TempObj;

        public void setStop() {
            Stop = true;
        }

        public void setOnReceiveEnd() {
            NowFlowFlag = NOW_FOW_FLAG_SEND_CANCEL_MISSION;
            System.out.println("ZNE setOnReceiveEnd NOW_FOW_FLAG_SEND_CANCEL_MISSION");
        }

        public ZENCashModuleFlowThread() {

        }

        public void showConnectFail(int code) {
            mZENCashModuleListener.onConnectFail(code);
            Stop = true;
        }

        @Override
        public void run() {
            super.run();
            AwsIotMqttService.setZENCashModuleStatListener(listener);
            try {
                while (!Stop) {
                    switch (NowFlowFlag) {
                        case NOW_FOW_FLAG_CHECK_STAT: {
                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_CHECK_STAT);
//                            if (AwsIotMqttService.publishCashModuleZen(MQTTSys.getQueryStatCmd().toString(), TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    System.out.println("ZNE NOW_FOW_FLAG_CHECK_STAT change NOW_FOW_FLAG_WAIT_STAT_RES");
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_STAT_RES;
//                                    continue;
//                                }
//                            }
                            Error++;
                            System.out.println("ZNE NOW_FOW_FLAG_CHECK_STAT publish error " + Error);
                            if (Error >= 3) {
                                System.out.println("ZEN CASH ERROR BREAK");
                                showConnectFail(-1);
//                                ICheckLog.insertICheckLog("現金模組啟用失敗(" + "送出連線失敗" + ")", ICheckLog.TYPE_ERROR);
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_STAT_RES: {
                            if (TempObj != null) {
                                if (TempObj.isTimeOut(5000)) {//5秒沒收到視為無連線
                                    System.out.println("ZNE NOW_FOW_FLAG_WAIT_STAT_RES 5秒沒收到視為無連線");
                                    showConnectFail(-2);
//                                    ICheckLog.insertICheckLog("現金模組啟用失敗(" + "逾時未收到現金模組回覆" + ")", ICheckLog.TYPE_ERROR);
                                }
                            } else {
                                System.out.println("ZNE NOW_FOW_FLAG_WAIT_STAT_RES TempObj null");
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_STAT_NOT_CONNECT:
                        case NOW_FOW_FLAG_WAIT_STAT_NO_RES: {
                            System.out.println("ZNE NOT_CONNECT OR NO_RES");
                            showConnectFail(-3);
                            break;
                        }
                        case NOW_FOW_FLAG_MISSION_NOT_READY:
                            System.out.println("ZNE MISSION_NOT_READY");
                            showConnectFail(PaymentMissionRes);
//                            ICheckLog.insertICheckLog("現金模組啟用失敗(" + PaymentMissionRes + ":" + MQTTSys.getPaymentMissionRes(PaymentMissionRes) + ")", ICheckLog.TYPE_ERROR);
                            break;
                        case NOW_FOW_FLAG_SEND_PAYMENT_MISSION: {
                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_SEND_PAYMENT_MISSION);
                            String cmd = null;
                            switch (MissionType) {
                                case MISSION_TYPE_BACK_DEPOSIT:
                                    cmd = MQTTSys.getBackDepositMissionCmd(BookingNo, MerchantTradeNo, TotalAboutToPay, PaymentTimer).toString();
                                    break;
                                case MISSION_TYPE_PAYMENT:
                                default:
                                    cmd = MQTTSys.getPaymentMissionCmd(BookingNo, MerchantTradeNo, TotalAboutToPay, PaymentTimer).toString();
                                    break;
                            }
//                            if (AwsIotMqttService.publishCashModuleZen(cmd, TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    System.out.println("ZNE NOW_FOW_FLAG_SEND_PAYMENT_MISSION change NOW_FOW_FLAG_WAIT_PAYMENT_MISSION_RES");
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_PAYMENT_MISSION_RES;
//                                    continue;
//                                }
//                            }
                            Error++;
                            System.out.println("ZNE NOW_FOW_FLAG_SEND_PAYMENT_MISSION publish error " + Error);
                            if (Error >= 3) {
                                System.out.println("ZEN NOW_FOW_FLAG_SEND_PAYMENT_MISSION CASH ERROR BREAK");
                                showConnectFail(-4);
//                                ICheckLog.insertICheckLog("現金模組啟用失敗(" + "送出付款資訊失敗" + ")", ICheckLog.TYPE_ERROR);
                            }
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_PAYMENT_MISSION_RES:
                            break;
                        case NOW_FOW_FLAG_SEND_CANCEL_MISSION: {
                            TempObj = new MQTTPublishRes(NOW_FOW_FLAG_SEND_CANCEL_MISSION);
//                            if (AwsIotMqttService.publishCashModuleZen(MQTTSys.getCancelPaymentMissionCmd(MerchantTradeNo).toString(), TempObj.callback)) {
//                                if (TempObj.checkSuccess()) {
//                                    System.out.println("ZNE NOW_FOW_FLAG_SEND_CANCEL_MISSION change NOW_FOW_FLAG_WAIT_PAYMENT_MISSION_RES");
//                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_PAYMENT_FINISH;
//                                    continue;
//                                }
//                            }
                            System.out.println("ZNE NOW_FOW_FLAG_STOP_RECEIVE_MONEY publish error");
                            break;
                        }
                        case NOW_FOW_FLAG_WAIT_PAYMENT_FINISH:
                            break;
                    }
                    ReaderTools.Sleep(100);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            AwsIotMqttService.removeZENCashModuleStatListener(listener);
        }

        private int PaymentMissionRes;

        private AwsIotMqttService.ZENCashModuleStatListener listener = new AwsIotMqttService.ZENCashModuleStatListener() {
            @Override
            public void onStat(JSONObject c) {
                try {
                    int stat = c.getInt(MQTTSys.STAT);
                    switch (stat) {
                        case MQTTSys.STAT_BACK_BILL_RES: {
                            break;
                        }
                        case MQTTSys.STAT_BACK_COIN_RES: {
                            break;
                        }
                        case MQTTSys.STAT_DEVICE_STATUS: {
                            break;
                        }
                        case MQTTSys.STAT_PAYMENT_MISSION_RES: {
                            JSONObject d_jobj = c.getJSONObject(MQTTSys.DATA);
                            String m_no = d_jobj.getString(MQTTSys.MERCHANT_TRADE_NO);
                            if (m_no.equals(MerchantTradeNo)) {
                                int r = d_jobj.getInt(MQTTSys.RES);
                                if (NowFlowFlag == NOW_FOW_FLAG_WAIT_PAYMENT_MISSION_RES) {
                                    if (r == 0) {
                                        NowFlowFlag = NOW_FOW_FLAG_WAIT_PAYMENT_FINISH;
                                    } else {
                                        PaymentMissionRes = r;
                                        NowFlowFlag = NOW_FOW_FLAG_MISSION_NOT_READY;
                                    }
                                } else {
                                    System.out.println("ZNE MQTT STAT_PAYMENT_MISSION_RES not on flag " + NowFlowFlag);
                                }
                            } else {
                                System.out.println("ZNE MQTT STAT_PAYMENT_MISSION_RES MerchantTradeNo not equals " + m_no + " > " + MerchantTradeNo);
                            }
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
                                    NowFlowFlag = NOW_FOW_FLAG_SEND_PAYMENT_MISSION;
                                    mZENCashModuleListener.onStatSuccess(bill_stat, coin_stat);
                                } else {
                                    StringBuilder sb = new StringBuilder();
                                    if (!coin_conn) {
                                        sb.append("硬幣模組未連線");
                                    }
                                    if (!bill_conn) {
                                        if (sb.length() > 0) {
                                            sb.append("、");
                                        }
                                        sb.append("收鈔機未連線");
                                    }
                                    if (!bill_d_conn) {
                                        if (sb.length() > 0) {
                                            sb.append("、");
                                        }
                                        sb.append("找鈔機未連線");
                                    }
//                                    ICheckLog.insertICheckLog("現金模組啟用失敗(" + sb.toString() + ")", ICheckLog.TYPE_ERROR);
                                    NowFlowFlag = NOW_FOW_FLAG_WAIT_STAT_NOT_CONNECT;
                                }
                            }
                            break;
                        }
                        case MQTTSys.STAT_PAYMENT_MISSION_FINISH: {
                            PaymentPack o = new PaymentPack();
                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                            mOnMoneyListener.onPaymentFinish(o);
                            setStop();
//                            mOnMoneyListener.onReceiveBill(SerialCoreManager.convToMoneyStatus(o));
//                            mOnMoneyListener.onReceiveBillEnd();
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
                        case MQTTSys.STAT_JCM_NOW_BACK_BILL_END: {
//                            MoneyObj o = new MoneyObj();
//                            o.parseJSON(c.getJSONObject(MQTTSys.DATA));
//                            // 推送目前已收
//                            mOnMoneyListener.onBillDispense(SerialCoreManager.convToPayOutStatusCRF(0, o), 0);
                            break;
                        }
                        case MQTTSys.STAT_F53_NOW_BACK_BILL_END: {
                            JSONObject data_jobj = c.getJSONObject(MQTTSys.DATA);
                            HotelModuleTools.BillDispenseStatusF53 obj = HotelModuleTools.BillDispenseStatusF53.parse(data_jobj);
                            // 推送目前已收
                            mOnMoneyListener.onBillDispense(obj, 0);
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
//                            mOnMoneyListener.onBackCoinCRF(obj, 0);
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
        DeviceReserveStatus drs =null;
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
            public void statusChanged(MessageDeliveryStatus status, Object userData) {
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

    public class PaymentPack {

        public String MerchantTradeNo;
        public int Accepted;
        public int Dispensed;
        public int Undispensed;
        public int PaymentStatus;// 0:付款完畢,1:付款取消
        public String SettleAccountNo;//
        public int SettleAccountTransNo;//

        public MoneyObj AcceptedDetail;
        public MoneyObj DispensedDetail;

        public void parseJSON(JSONObject c) throws JSONException {
            MerchantTradeNo = c.getString(MQTTSys.MERCHANT_TRADE_NO);
            Accepted = c.getInt(MQTTSys.ACCEPTED);
            Dispensed = c.getInt(MQTTSys.DISPENSED);
            Undispensed = c.getInt(MQTTSys.UNDISPENSED);
            PaymentStatus = c.getInt(MQTTSys.PAYMENT_STATUS);
            SettleAccountNo = c.getString(MQTTSys.SETTLE_ACCOUNT_NO);
            SettleAccountTransNo = c.getInt(MQTTSys.SETTLE_ACC_SERIAL_NO);

            AcceptedDetail = parseMoneyObj(c.getJSONObject(MQTTSys.ACCEPTED_DETAIL));
            DispensedDetail = parseMoneyObj(c.getJSONObject(MQTTSys.DISPENSED_DETAIL));
        }

        public MoneyObj parseMoneyObj(JSONObject c) throws JSONException {
            MoneyObj o = new MoneyObj();
            o.Coin_1_Count = c.getInt("1");
            o.Coin_5_Count = c.getInt("5");
            o.Coin_10_Count = c.getInt("10");
            o.Coin_50_Count = c.getInt("50");
            o.Bill_100_Count = c.getInt("100");
            o.Bill_200_Count = c.getInt("200");
            o.Bill_500_Count = c.getInt("500");
            o.Bill_1000_Count = c.getInt("1000");
            o.Bill_2000_Count = c.getInt("2000");
            return o;
        }

    }

}
