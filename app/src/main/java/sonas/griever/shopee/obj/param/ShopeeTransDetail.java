package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GDate;
import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;

public class ShopeeTransDetail {

    public interface ColName {
        public final String ID = "ID";
        public final String TKey = "TKey";
        public final String TransNo = "TransNo";
        public final String TransStartDT = "TransStartDT";
        public final String TransEndDT = "TransEndDT";
        public final String TransStatus = "TransStatus";
        public final String SettleNo = "SettleNo";
        public final String SettleDateTime = "SettleDateTime";
        public final String ShopeeShipmentNo = "ShopeeShipmentNo";
        public final String ShopeeBookingNo = "ShopeeBookingNo";
        public final String BookingAmount = "BookingAmount";
    }

    public JSONObject convIOTJSON() throws JSONException {
        JSONObject c = new JSONObject();
        GTools.addJSON(c, ColName.TKey, TransNo + "_" + ShopeeBookingNo);
        GTools.addJSON(c, ColName.TransNo, TransNo);
        GTools.addJSON(c, ColName.TransStartDT, TransStartDT);
        GTools.addJSON(c, ColName.TransEndDT, TransEndDT);
        c.put(ColName.TransStatus, TransStatus);
        GTools.addJSON(c, ColName.SettleNo, SettleNo);
        GTools.addJSON(c, ColName.SettleDateTime, SettleDateTime);
        GTools.addJSON(c, ColName.ShopeeShipmentNo, ShopeeShipmentNo);
        GTools.addJSON(c, ColName.ShopeeBookingNo, ShopeeBookingNo);
        c.put(ColName.BookingAmount, BookingAmount);
        return c;
    }


    public void test() {
        TransNo = ICheckApplication.getMerchantTradeNo();
        TransStartDT = GDate.GetDateTime();
        TransEndDT = GDate.GetDateTime();
        TransStatus = ShopeeTransData.TRANS_STATUS_CREATE;
        ShopeeShipmentNo = "123456";
        ShopeeBookingNo = "123456";
        BookingAmount = 100;
    }

    public int ID;
    public String TransNo;// 交易編號
    public String TransStartDT;// 交易開始時間
    public String TransEndDT;// 交易完成時間
    public int TransStatus;// 交易狀態

    public String SettleNo;// 收款編號
    public String SettleDateTime;// 收款日期時間
    public String ShopeeShipmentNo; // 蝦皮出貨任務編號
    public String ShopeeBookingNo; // 蝦皮訂單編號
    public int BookingAmount; // 訂單金額

    public int DataStatus;//


}
