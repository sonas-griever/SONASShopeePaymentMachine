package sonas.griever.shopee.obj.itw;

import org.json.JSONObject;

import griever.app.tools.GTools;

public class OperationEventLog {

    public interface ColName {
        public String ID = "XDO01";
        public String KioskID = "XDO02";
        public String OperationMerchantNo = "XDO03";
        public String OperationNo = "XDO04";
        public String FlowNo = "XDO05";
        public String FlowName = "XDO06";
        public String BookingRoomID = "XDO07";
        public String BookingNo = "XDO08";
        public String PMSBookingNo = "XDO09";
        public String Memo = "XDO10";
        public String OCDateTime = "XDO11";
        public String BPDL01 = "XDO12";
        public String BookingID = "XDO13";
        public String CreateDT = "XDO001";
    }

    public int ID;
    public int KioskID;
    public String OperationMerchantNo;
    public int OperationNo;
    public int FlowNo;
    public String FlowName;
    public int BookingRoomID;
    public int BPDL01;
    public int BookingID;
    public String BookingNo;
    public String PMSBookingNo;
    public String Memo;
    public String OCDateTime;
    public String CreateDT;

    public JSONObject ObjConvJSON(JSONObject obj) throws Exception {
        obj.put(ColName.KioskID, KioskID);
        obj.put(ColName.BookingRoomID, BookingRoomID);
        GTools.addJSON(obj, ColName.OperationMerchantNo, OperationMerchantNo);
        obj.put(ColName.OperationNo, OperationNo);
        obj.put(ColName.FlowNo, FlowNo);
        GTools.addJSON(obj, ColName.FlowName, FlowName);
        obj.put(ColName.BookingRoomID, BookingRoomID);
        GTools.addJSON(obj, ColName.BookingNo, BookingNo);
        GTools.addJSON(obj, ColName.PMSBookingNo, PMSBookingNo);
        GTools.addJSON(obj, ColName.Memo, Memo);
        GTools.addJSON(obj, ColName.OCDateTime, OCDateTime);
        obj.put(ColName.BPDL01, BPDL01);
        obj.put(ColName.BookingID, BookingID);
        obj.put(ColName.CreateDT, CreateDT);
        return obj;
    }

    public static OperationEventLog JSONConvObj(JSONObject c) throws Exception {
        OperationEventLog obj = new OperationEventLog();
//        obj.ID = c.getInt(ColName.ID);
//        obj.KioskID = c.getInt(ColName.KioskID);
        obj.BookingRoomID = c.getInt(ColName.BookingRoomID);
        obj.OperationMerchantNo = GTools.parseJSONStr(c, ColName.OperationMerchantNo);
        obj.OperationNo = c.getInt(ColName.OperationNo);
        obj.FlowNo = c.getInt(ColName.FlowNo);
        obj.FlowName = GTools.parseJSONStr(c, ColName.FlowName);
        obj.BookingRoomID = c.getInt(ColName.BookingRoomID);
        obj.BookingNo = GTools.parseJSONStr(c, ColName.BookingNo);
        obj.PMSBookingNo = GTools.parseJSONStr(c, ColName.PMSBookingNo);
        obj.Memo = GTools.parseJSONStr(c, ColName.Memo);
        obj.OCDateTime = GTools.parseJSONStr(c, ColName.OCDateTime);
        obj.BPDL01 = c.getInt(ColName.BPDL01);
        obj.BookingID = c.getInt(ColName.BookingID);
        obj.CreateDT = c.getString(ColName.CreateDT);
        return obj;
    }

}
