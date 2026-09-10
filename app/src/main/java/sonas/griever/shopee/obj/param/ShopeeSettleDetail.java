package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GDate;
import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;

public class ShopeeSettleDetail {

    public interface ColName {
        public final String ID = "ID";
        public final String ShopeeID = "ShopeeID";
        public final String BusinessDate = "BusinessDate";
        public final String SettleNo = "SettleNo";
        public final String SettleDate = "SettleDate";
        public final String SettleStartDT = "SettleStartDT";
        public final String SettleEndDT = "SettleEndDT";
        public final String TotalAmount = "TotalAmount";
        public final String ShipAmount = "ShipAmount";
        public final String ProductAmount = "ProductAmount";
    }

    public JSONObject convIOTJSON() throws JSONException {
        JSONObject c = new JSONObject();
        GTools.addJSON(c, ColName.ShopeeID, ICheckApplication.Param_MachineCode);
        GTools.addJSON(c, ColName.BusinessDate, BusinessDate);
        GTools.addJSON(c, ColName.SettleNo, SettleNo);
        GTools.addJSON(c, ColName.SettleDate, SettleDate);
        GTools.addJSON(c, ColName.SettleStartDT, SettleStartDT);
        GTools.addJSON(c, ColName.SettleEndDT, SettleEndDT);
        c.put(ColName.TotalAmount, TotalAmount);
        c.put(ColName.ShipAmount, ShipAmount);
        c.put(ColName.ProductAmount, ProductAmount);
        return c;
    }

    public void test(){
        SettleNo = ICheckApplication.getMerchantTradeNo();
        BusinessDate = GDate.GetDateString("-");
        SettleDate = GDate.GetDateString("-");
        SettleStartDT = GDate.GetDateTime();
        SettleEndDT = GDate.GetDateTime();
        TotalAmount = 100;
        ShipAmount = 100;
        ProductAmount = 100;
    }

    
    public int ID;

    public String BusinessDate;
    public String SettleNo;
    public String SettleDate;
    public String SettleStartDT;
    public String SettleEndDT;
    public int TotalAmount; // 總金額
    public int ShipAmount; // 物流金額
    public int ProductAmount; // 商品金額

    public int DataStatus;//


}
