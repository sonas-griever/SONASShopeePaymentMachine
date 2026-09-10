package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GDate;
import griever.app.tools.GTime;
import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;

public class ShopeeTransData {

    public static final int PAYMENT_TYPE_CASH = 0;// 現金
    public static final int TRANS_STATUS_CREATE = 0;// 已建立
    public static final int TRANS_STATUS_PAID = 1;// 已結帳
    public static final int TRANS_STATUS_SETTLE = 2;// 已收款
    public static final int TRANS_STATUS_CANCEL = 3;// 取消

    public interface ColName {
        public final String ID = "ID";
        public final String TransNo = "TransNo";
        public final String TransStartDT = "TransStartDT";
        public final String TransEndDT = "TransEndDT";
        public final String TransUseTime = "TransUseTime";
        public final String TransStatus = "TransStatus";
        public final String SettleNo = "SettleNo";
        public final String SettleDateTime = "SettleDateTime";
        public final String ShopeeShipmentNo = "ShopeeShipmentNo";
        public final String PaymentType = "PaymentType";
        public final String TotalAmount = "TotalAmount";
        public final String ReceiveBill100 = "ReceiveBill100";
        public final String ReceiveBill500 = "ReceiveBill500";
        public final String ReceiveBill1000 = "ReceiveBill1000";
        public final String ReceiveCoin1 = "ReceiveCoin1";
        public final String ReceiveCoin5 = "ReceiveCoin5";
        public final String ReceiveCoin10 = "ReceiveCoin10";
        public final String ReceiveCoin50 = "ReceiveCoin50";
        public final String BackBill100 = "BackBill100";
        public final String BackBill500 = "BackBill500";
        public final String BackCoin1 = "BackCoin1";
        public final String BackCoin5 = "BackCoin5";
        public final String BackCoin10 = "BackCoin10";
        public final String BackCoin50 = "BackCoin50";
    }

    public JSONObject convIOTJSON() throws JSONException {
        JSONObject c = new JSONObject();
        GTools.addJSON(c, ColName.TransNo, TransNo);
        GTools.addJSON(c, ColName.TransStartDT, TransStartDT);
        GTools.addJSON(c, ColName.TransEndDT, TransEndDT);
        GTools.addJSON(c, ColName.TransUseTime, TransUseTime);
        c.put(ColName.TransStatus, TransStatus);
        GTools.addJSON(c, ColName.SettleNo, SettleNo);
        GTools.addJSON(c, ColName.SettleDateTime, SettleDateTime);
        GTools.addJSON(c, ColName.ShopeeShipmentNo, ShopeeShipmentNo);
        c.put(ColName.PaymentType, PaymentType);
        c.put(ColName.TotalAmount, TotalAmount);
        c.put(ColName.ReceiveBill100, ReceiveBill100);
        c.put(ColName.ReceiveBill500, ReceiveBill500);
        c.put(ColName.ReceiveBill1000, ReceiveBill1000);
        c.put(ColName.ReceiveCoin1, ReceiveCoin1);
        c.put(ColName.ReceiveCoin5, ReceiveCoin5);
        c.put(ColName.ReceiveCoin10, ReceiveCoin10);
        c.put(ColName.ReceiveCoin50, ReceiveCoin50);
        c.put(ColName.BackBill100, BackBill100);
        c.put(ColName.BackBill500, BackBill500);
        c.put(ColName.BackCoin1, BackCoin1);
        c.put(ColName.BackCoin5, BackCoin5);
        c.put(ColName.BackCoin10, BackCoin10);
        c.put(ColName.BackCoin50, BackCoin50);
        return c;
    }

    public void test() {
        TransNo = ICheckApplication.getMerchantTradeNo();
        TransStartDT = GDate.GetDateTime();
        TransEndDT = GDate.GetDateTime();
        TransUseTime = GTime.secToTime(15, true);
        TransStatus = TRANS_STATUS_CREATE;
        ShopeeShipmentNo = "123456";
        PaymentType = 1;
        TotalAmount = 100;
    }

    public int ID;

    public String TransNo;// 交易編號
    public String TransStartDT;// 交易開始時間
    public String TransEndDT;// 交易完成時間
    public String TransUseTime;// 繳費時間
    public int TransStatus;// 交易狀態

    public String SettleNo;// 收款編號
    public String SettleDateTime;// 收款日期時間
    public String ShopeeShipmentNo; // 蝦皮出貨任務編號
    public int PaymentType; // 付款方式
    public int TotalAmount; // 交易金額
    public int ReceiveBill100; // 收入100數量
    public int ReceiveBill500; // 收入500數量
    public int ReceiveBill1000; // 收入1000數量
    public int ReceiveCoin1; // 收入1數量
    public int ReceiveCoin5; // 收入5數量
    public int ReceiveCoin10; // 收入10數量
    public int ReceiveCoin50; // 收入50數量

    public int BackBill100; // 退鈔100數量
    public int BackBill500; // 退鈔500數量
    public int BackCoin1; // 退幣1元數量
    public int BackCoin5; // 退幣5數量
    public int BackCoin10; // 退幣10數量
    public int BackCoin50; // 退幣50數量

    public int DataStatus;//

    public void countTotal() {
        TotalAmount = 0;
        TotalAmount += ReceiveBill100 * 100;
        TotalAmount += ReceiveBill500 * 500;
        TotalAmount += ReceiveBill1000 * 1000;
        TotalAmount += ReceiveCoin1;
        TotalAmount += ReceiveCoin5 * 5;
        TotalAmount += ReceiveCoin10 * 10;
        TotalAmount += ReceiveCoin50 * 50;

        TotalAmount -= BackBill100 * 100;
        TotalAmount -= BackBill500 * 500;
        TotalAmount -= BackCoin1;
        TotalAmount -= BackCoin5 * 5;
        TotalAmount -= BackCoin10 * 10;
        TotalAmount -= BackCoin50 * 50;
    }

    public boolean isNotNeedSettle() {
        if (TransStatus != TRANS_STATUS_CANCEL) {
            return false;
        }
        if (ReceiveBill100 - BackBill100 != 0) {
            return false;
        }
        if (ReceiveBill500 - BackBill500 != 0) {
            return false;
        }
        if (ReceiveBill1000 != 0) {
            return false;
        }
        if (ReceiveCoin1 - BackCoin1 != 0) {
            return false;
        }
        if (ReceiveCoin5 - BackCoin5 != 0) {
            return false;
        }
        if (ReceiveCoin10 - BackCoin10 != 0) {
            return false;
        }
        if (ReceiveCoin50 - BackCoin50 != 0) {
            return false;
        }
        return true;
    }

}
