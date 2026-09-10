package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GDate;
import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;

public class ShopeeSettleReport {

    public interface ColName {
        public final String ID = "ID";
        public final String SettleNo = "SettleNo";
        public final String SettleDate = "SettleDate";
        public final String SettleStartDT = "SettleStartDT";
        public final String SettleEndDT = "SettleEndDT";
        public final String TotalAmount = "TotalAmount";
        public final String TotalShipAmount = "TotalShipAmount";
        public final String TotalProductAmount = "TotalProductAmount";
        public final String SettleAmount = "SettleAmount";
    }

    public JSONObject convIOTJSON() throws JSONException {
        JSONObject c = new JSONObject();
//        GTools.addJSON(c, ShopeeDailyReport.ColName.ShopeeID, ICheckApplication.Param_MachineCode);
        GTools.addJSON(c, ColName.SettleNo, SettleNo);
        GTools.addJSON(c, ColName.SettleDate, SettleDate);
        GTools.addJSON(c, ColName.SettleStartDT, SettleStartDT);
        GTools.addJSON(c, ColName.SettleEndDT, SettleEndDT);
        c.put(ColName.TotalAmount, TotalAmount);
        c.put(ColName.TotalShipAmount, TotalShipAmount);
        c.put(ColName.TotalProductAmount, TotalProductAmount);
        c.put(ColName.SettleAmount, SettleAmount);
        return c;
    }

    public void test(){
        SettleNo = ICheckApplication.getMerchantTradeNo();
        SettleDate = GDate.GetDateString("-");
        SettleStartDT = GDate.GetDateTime();
        SettleEndDT = GDate.GetDateTime();
        TotalAmount = 100;
        TotalShipAmount = 100;
        TotalProductAmount = 100;
        SettleAmount = 100;
    }

    public int ID;
    public String SettleNo;
    public String SettleDate;
    public String SettleStartDT;
    public String SettleEndDT;
    public int TotalAmount; // 總金額
    public int TotalShipAmount; // 總物流金額
    public int TotalProductAmount; // 總商品金額
    public int SettleAmount; // 實收金額,結算應收金額-零用金
    public int DataStatus;//


}
