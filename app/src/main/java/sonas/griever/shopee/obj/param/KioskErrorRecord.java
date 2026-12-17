package sonas.griever.shopee.obj.param;

import org.json.JSONException;
import org.json.JSONObject;

import griever.app.tools.GDate;
import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.core.UploadIOTDataService;
import sonas.griever.soyal.standard.obj.DataStatusMark;

public class KioskErrorRecord {

    public static final String ERROR_CODE_CASH_HIGH_LEVEL = "001";// 特定面額超過水位
    public static final String ERROR_CODE_CASH_LOW_LEVEL = "002";// 特定面額低於水位
    public static final String ERROR_CODE_OVERDUE_SETTLE = "003";// 超過6天未收款/補鈔
    public static final String ERROR_CODE_CASH_MODULE_JAM = "004";// 卡鈔/卡幣
    public static final String ERROR_CODE_CONNECT_ERROR = "005";// 機器無法連線
    public static final String ERROR_CODE_SPX_API_2_ERROR = "006";// SPX API [2]串接異常
    public static final String ERROR_CODE_SPX_API_3_ERROR = "007";// SPX API [3]串接異常
    public static final String ERROR_CODE_SPX_API_4_ERROR = "008";// SPX API [4]串接異常
    public static final String ERROR_CODE_SPX_API_5_ERROR = "009";// SPX API [5]串接異常
    public static final String ERROR_CODE_SPX_API_6_ERROR = "010";// SPX API [6]串接異常
    public static final String ERROR_CODE_OTHER_ERROR = "011";// 狀態異常

    public static String getErrorCodeStr(String e_code) {
        switch (e_code) {
            case ERROR_CODE_CASH_HIGH_LEVEL:
                return "特定面額超過水位";
            case ERROR_CODE_CASH_LOW_LEVEL:
                return "特定面額低於水位";
            case ERROR_CODE_OVERDUE_SETTLE:
                return "超過6天未收款/補鈔";
            case ERROR_CODE_CASH_MODULE_JAM:
                return "卡鈔/卡幣";
            case ERROR_CODE_CONNECT_ERROR:
                return "機器無法連線";
            case ERROR_CODE_SPX_API_2_ERROR:
                return "SPX API [2]串接異常";
            case ERROR_CODE_SPX_API_3_ERROR:
                return "SPX API [3]串接異常";
            case ERROR_CODE_SPX_API_4_ERROR:
                return "SPX API [4]串接異常";
            case ERROR_CODE_SPX_API_5_ERROR:
                return "SPX API [5]串接異常";
            case ERROR_CODE_SPX_API_6_ERROR:
                return "SPX API [6]串接異常";
            case ERROR_CODE_OTHER_ERROR:
                return "狀態異常";
        }
        return "";
    }

    public interface ColName {
        public final String ID = "ID";
        public final String ShopeeID = "ShopeeID";
        public final String OCDateTime = "OCDateTime";
        public final String ErrorCode = "ErrorCode";
        public final String ErrorMsg = "ErrorMsg";
        public final String Memo = "Memo";
    }

    public JSONObject convIOTJSON() throws JSONException {
        JSONObject c = new JSONObject();
        c.put(ShopeeTransData.ColName.ID, ID);
        GTools.addJSON(c, ColName.ShopeeID, ICheckApplication.Param_MachineCode);
        GTools.addJSON(c, ColName.OCDateTime, OCDateTime);
        GTools.addJSON(c, ColName.ErrorCode, ErrorCode);
        GTools.addJSON(c, ColName.ErrorMsg, ErrorMsg);
        GTools.addJSON(c, ColName.Memo, Memo);
        return c;
    }

    public void test() {
        OCDateTime = GDate.GetDateTime();
        ErrorCode = "003";
        ErrorMsg = "超過6天未收款/補鈔";
    }

    // Extra
    public int ID;
    public String OCDateTime;//
    public String ErrorCode;//
    public String ErrorMsg;//
    public String Memo;//
    public int DataStatus;//


    public static void insert(String error_code, String memo) {
        try {
            KioskErrorRecord o = new KioskErrorRecord();
            o.ErrorCode = error_code;
            o.ErrorMsg = getErrorCodeStr(error_code);
            o.Memo = memo;
            o.OCDateTime = GDate.GetDateTime();
            o.DataStatus = DataStatusMark.NEW;
            ICheckApplication.getMainDB().insertKioskErrorRecord(o);
            UploadIOTDataService.CheckDataNow();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
