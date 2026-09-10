package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GTools;

public class ShopeeDailyStock {

    public interface ColName {
        public final String ID = "ID";
        public final String TransDate = "TransDate";
        public final String TotalAmount = "TotalAmount";
        public final String Bill100 = "Bill100";
        public final String Bill500 = "Bill500";
        public final String Bill1000 = "Bill1000";
        public final String BillCst1 = "BillCst1";
        public final String BillCst2 = "BillCst2";
        public final String Coin1 = "Coin1";
        public final String Coin5 = "Coin5";
        public final String Coin10 = "Coin10";
        public final String Coin50 = "Coin50";
    }

    public JSONObject convIOTJSON() throws JSONException {
        JSONObject c = new JSONObject();
//        GTools.addJSON(c, ColName.ShopeeID, ICheckApplication.Param_MachineCode);
        GTools.addJSON(c, ColName.TransDate, TransDate);
        c.put(ColName.TotalAmount, TotalAmount);
        c.put(ColName.Bill100, Bill100);
        c.put(ColName.Bill500, Bill500);
        c.put(ColName.Bill1000, Bill1000);
        c.put(ColName.BillCst1, BillCst1);
        c.put(ColName.BillCst2, BillCst2);
        c.put(ColName.Coin1, Coin1);
        c.put(ColName.Coin5, Coin5);
        c.put(ColName.Coin10, Coin10);
        c.put(ColName.Coin50, Coin50);
        return c;
    }

    public int ID;

    public String TransDate;
    public int TotalAmount; // 總金額
    public int Bill100; // 100數量
    public int Bill500; // 500數量
    public int Bill1000; // 1000數量
    public int BillCst1; // 100數量
    public int BillCst2; // 500數量
    public int Coin1; // 1數量
    public int Coin5; // 5數量
    public int Coin10; // 10數量
    public int Coin50; // 50數量

    public int DataStatus;//

}
