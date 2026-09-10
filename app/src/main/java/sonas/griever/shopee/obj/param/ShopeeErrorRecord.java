package sonas.griever.shopee.obj.param;

import griever.app.tools.GDate;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.soyal.standard.obj.DataStatusMark;

public class ShopeeErrorRecord {

    public static void insertError(String device_name, int device_status, int error_code, String error_message, int error_type, String required_action, String device_issue_code) {
        try {
            ShopeeTools.ShopeeError o = new ShopeeTools.ShopeeError();
            o.device_name = device_name;
            o.device_status = device_status;
            o.error_code = error_code;
            o.error_message = error_message;
            o.error_type = error_type;
            o.required_action = required_action;
            o.device_issue_code = device_issue_code;
            o.CreateDT = GDate.GetDateTime();
            o.DataStatus = DataStatusMark.NEW;
            ICheckApplication.getMainDB().insertShopeeError(o);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
