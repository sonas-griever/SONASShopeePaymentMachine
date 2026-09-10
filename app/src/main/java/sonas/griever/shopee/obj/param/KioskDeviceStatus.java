package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GTools;
import sonas.griever.soyal.standard.obj.KioskDevice;

public class KioskDeviceStatus {

    public interface ColName {
        public final String ID = "ID";
        public final String DeviceParamID = "DeviceParamID";
        public final String ConnectStatus = "ConnectStatus";
        public final String OtherStatus1 = "OtherStatus1";
        public final String OtherStatus2 = "OtherStatus2";
        public final String OtherStatus3 = "OtherStatus3";
        public final String OtherStatus4 = "OtherStatus4";
        public final String ErrorStatus = "ErrorStatus";
        public final String ErrorMsg = "ErrorMsg";
    }

    public JSONObject convIOTJSON() throws JSONException {
        JSONObject c = new JSONObject();
        c.put("DeviceType", DeviceParamID);
        c.put("DeviceName", KioskDevice.getString(DeviceParamID));
        GTools.addJSON(c, KioskDeviceStatus.ColName.ConnectStatus, ConnectStatus);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus1, OtherStatus1);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus2, OtherStatus2);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus3, OtherStatus3);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus4, OtherStatus4);
        GTools.addJSON(c, KioskDeviceStatus.ColName.ErrorStatus, ErrorStatus);
        GTools.addJSON(c, KioskDeviceStatus.ColName.ErrorMsg, ErrorMsg);
        return c;
    }

    public KioskDeviceStatus parseJSON(JSONObject c) throws JSONException {
        DeviceParamID = c.getInt(KioskDeviceStatus.ColName.DeviceParamID);
        ConnectStatus = GTools.parseJSONBoolean(c, KioskDeviceStatus.ColName.ConnectStatus);
        OtherStatus1 = GTools.parseJSONStr(c, KioskDeviceStatus.ColName.OtherStatus1);
        OtherStatus2 = GTools.parseJSONStr(c, KioskDeviceStatus.ColName.OtherStatus2);
        OtherStatus3 = GTools.parseJSONStr(c, KioskDeviceStatus.ColName.OtherStatus3);
        OtherStatus4 = GTools.parseJSONStr(c, KioskDeviceStatus.ColName.OtherStatus4);
        ErrorStatus = GTools.parseJSONStr(c, KioskDeviceStatus.ColName.ErrorStatus);
        ErrorMsg = GTools.parseJSONStr(c, KioskDeviceStatus.ColName.ErrorMsg);
        return this;
    }

    public JSONObject convJSON() throws JSONException {
        JSONObject c = new JSONObject();
        c.put(KioskDeviceStatus.ColName.DeviceParamID, DeviceParamID);
        GTools.addJSON(c, KioskDeviceStatus.ColName.ConnectStatus, ConnectStatus);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus1, OtherStatus1);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus2, OtherStatus2);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus3, OtherStatus3);
        GTools.addJSON(c, KioskDeviceStatus.ColName.OtherStatus4, OtherStatus4);
        GTools.addJSON(c, KioskDeviceStatus.ColName.ErrorStatus, ErrorStatus);
        GTools.addJSON(c, KioskDeviceStatus.ColName.ErrorMsg, ErrorMsg);
        return c;
    }


    public int DeviceParamID;
    // Extra
    public boolean ConnectStatus;
    public String OtherStatus1;//
    public String OtherStatus2;//
    public String OtherStatus3;//
    public String OtherStatus4;//
    public String ErrorStatus;//
    public String ErrorMsg;//
    public int DataStatus;//

    //
    public int ConnCount;//

    public KioskDeviceStatus() {
    }

    public KioskDeviceStatus(int did) {
        DeviceParamID = did;
    }

}
