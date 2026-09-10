package sonas.griever.shopee.obj.param;

import org.json.JSONObject;

import griever.app.tools.GDate;
import griever.app.tools.GTools;

public class MQTTActionLog {

    public static final int ACTION_UPLOAD_IOT_PARAM = 1;
    public static final int ACTION_DOWNLOAD_IOT_PARAM = 2;

    public int ID;
    public int Action;
    public String Token;
    public int Res;
    public String OtherMsg;
    public String OCDateTime;

    public interface DataColName {
        public final String ID = "ID";
        public final String Action = "Action";
        public final String Token = "Token";
        public final String Res = "Res";
        public final String OtherMsg = "OtherMsg";
        public final String OCDateTime = "OCDateTime";
    }

    public JSONObject convJSONRecovery() throws Exception {
        JSONObject c = new JSONObject();
        c.put(DataColName.ID, ID);
        c.put(DataColName.Action, Action);
        GTools.addJSON(c, DataColName.Token, Token);
        c.put(DataColName.Res, Res);
        GTools.addJSON(c, DataColName.OtherMsg, OtherMsg);
        GTools.addJSON(c, DataColName.OCDateTime, OCDateTime);
        return c;
    }

    public static MQTTActionLog parseJSONRecovery(JSONObject c) throws Exception {
        MQTTActionLog obj = new MQTTActionLog();
        obj.ID = c.getInt(DataColName.ID);
        obj.Action = c.getInt(DataColName.Action);
        obj.Token = GTools.parseJSONStr(c, DataColName.Token);
        obj.Res = c.getInt(DataColName.Res);
        obj.OtherMsg = GTools.parseJSONStr(c, DataColName.OtherMsg);
        obj.OCDateTime = GTools.parseJSONStr(c, DataColName.OCDateTime);
        return obj;
    }

    public static void insert(int action, String token, int res) {
        if (token == null) return;
        MQTTActionLog obj = new MQTTActionLog();
        obj.Action = action;
        obj.Token = token;
        obj.Res = res;
        obj.OCDateTime = GDate.GetDateTime();
        insert(obj);
    }

    public static void insert(MQTTActionLog obj) {
        try {
//            ICheckApplication.getMainDB().insertMQTTActionLog(obj);
//            UpdateCancelBookingService.CheckDataNow();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
