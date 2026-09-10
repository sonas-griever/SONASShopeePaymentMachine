package sonas.griever.shopee.obj.param;

import org.json.JSONObject;

import griever.app.tools.GDate;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.core.UploadIOTDataService;
import sonas.griever.shopee.sql.MainDB;
import sonas.griever.soyal.standard.obj.DataStatusMark;

public class ICheckLog {

    public static final int TYPE_NORMAL = 0;
    public static final int TYPE_ERROR = 1;

    public int ID;
    public String Msg;
    public String OCDateTime;
    public int Type;
    public int DataStatus;

    public static boolean insertICheckLog(String msg) {
        return insertICheckLog(msg, TYPE_ERROR);
    }

    public static boolean insertICheckLog(String msg, int type) {
        try {
            ICheckLog obj = new ICheckLog();
            obj.Msg = msg;
            obj.OCDateTime = GDate.GetDateTime();
            obj.Type = type;
            obj.DataStatus = DataStatusMark.NEW;
            return insertICheckLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean insertICheckLog(ICheckLog obj) {
        try {
            boolean result = ICheckApplication.getMainDB().insertICheckLog(obj);
            UploadIOTDataService.CheckDataNow();
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static ICheckLog JSONConvObj(JSONObject c) throws Exception {
        ICheckLog obj = new ICheckLog();
        obj.ID = c.getInt(MainDB.ColName.XBG_ID);
        obj.Msg = c.getString(MainDB.ColName.XBG_Msg);
        obj.OCDateTime = c.getString(MainDB.ColName.XBG_OCDateTime);
        obj.Type = c.getInt(MainDB.ColName.XBG_Type);
        obj.DataStatus = DataStatusMark.NEW;
        return obj;
    }

    public JSONObject convJSON() throws Exception {
        JSONObject obj = new JSONObject();
        obj.put(MainDB.ColName.XBG_Msg, Msg);
        obj.put(MainDB.ColName.XBG_OCDateTime, OCDateTime);
        obj.put(MainDB.ColName.XBG_Type, Type);
        return obj;
    }

    public JSONObject convIOTJSON() throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("Msg", Msg);
        obj.put("OCDateTime", OCDateTime);
        return obj;
    }

    public static ICheckLog parseJSON(JSONObject c) throws Exception {
        ICheckLog obj = new ICheckLog();
        obj.Msg = c.getString(MainDB.ColName.XBG_Msg);
        obj.OCDateTime = c.getString(MainDB.ColName.XBG_OCDateTime);
        obj.Type = c.getInt(MainDB.ColName.XBG_Type);
        return obj;
    }

}
