package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GDate;
import griever.app.tools.GTools;

public class ShopeeDailyReport {

    public interface ColName {
        public final String ID = "ID";
        public final String ShopeeID = "ShopeeID";
        public final String TransDate = "TransDate";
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
//        GTools.addJSON(c, ColName.ShopeeID, ICheckApplication.Param_MachineCode);
        GTools.addJSON(c, ColName.TransDate, TransDate);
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
        TransDate = GDate.GetDateString("-");
        TotalAmount = 100;
    }

    public int ID;

    public String TransDate;
    public int TotalAmount; // 總金額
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

    public void addShopeeTransData(ShopeeTransData o) {
        TotalAmount += o.TotalAmount;
        ReceiveBill100 += o.ReceiveBill100;
        ReceiveBill500 += o.ReceiveBill500;
        ReceiveBill1000 += o.ReceiveBill1000;
        ReceiveCoin1 += o.ReceiveCoin1;
        ReceiveCoin5 += o.ReceiveCoin5;
        ReceiveCoin10 += o.ReceiveCoin10;
        ReceiveCoin50 += o.ReceiveCoin50;
        BackBill100 += o.BackBill100;
        BackBill500 += o.BackBill500;
        BackCoin1 += o.BackCoin1;
        BackCoin5 += o.BackCoin5;
        BackCoin10 += o.BackCoin10;
        BackCoin50 += o.BackCoin50;
    }

}
