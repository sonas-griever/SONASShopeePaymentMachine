package sonas.griever.shopee.http;

import android.content.Context;
import android.content.Intent;

import org.apache.http.HttpResponse;
import org.json.JSONObject;

import java.util.List;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.core.GCMBoxManager;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.obj.ViewAction;
import sonas.griever.standby.dstv.DSTVFile;
import sonas.griever.xml.core.XMLObject;

public class UpdateDSTVXMLHandler extends DefaultHttpJSONApiHandler {

    public UpdateDSTVXMLHandler(Context context) {
        super(context);
    }

    @Override
    protected void onHttpCotent(JSONObject json_obj, HttpResponse response) {
        try {

            if (json_obj.isNull(XmlData)) {
                callBackResult(response, getResultJSON(1, "缺少XmlData").toString());
                return;
            }

            String xml_data = json_obj.getString(XmlData);

            XMLObject xml_obj = GCMBoxManager.parseDSTVXML(xml_data);
            if (xml_obj != null) {
                List<DSTVFile> list = DSTVFile.parseAllDSTVFile(xml_obj);
                SysParam obj = new SysParam(KioskSys.SYS_PARAM_DSTV_CONTENT);
                obj.sValue1 = xml_data;
                ICheckApplication.getMainDB().replaceSysParam(obj);
                ICheckApplication.Param_DSTVContent = xml_data;
                Intent it = new Intent(ViewAction.ACTION_KIOSK_DSTV_CHANGE);
                context.sendBroadcast(it);
                callBackResult(response, getResultJSON(0, "上傳成功").toString());
            } else {
                callBackResult(response, getResultJSON(2, "解析XML失敗").toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
            try {
                callBackResult(response, getResultJSON(3, "其他錯誤:" + e.toString()).toString());
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

    @Override
    protected void onRequestBody(String body) {
        super.onRequestBody(body);
    }

}
