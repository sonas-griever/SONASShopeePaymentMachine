package sonas.griever.shopee.http;

import android.content.Context;

import org.apache.http.HttpResponse;
import org.json.JSONObject;

import griever.app.tools.GFile;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.SysParam;

public class UploadDSTVFileHandler extends DefaultHttpJSONApiHandler {

    public UploadDSTVFileHandler(Context context) {
        super(context);
    }

    @Override
    protected void onHttpCotent(JSONObject json_obj, HttpResponse response) {
        try {

            if (json_obj.isNull(FileName)) {
                callBackResult(response, getResultJSON(1, "缺少FileName").toString());
                return;
            }
            if (json_obj.isNull(FileData)) {
                callBackResult(response, getResultJSON(1, "缺少FileData").toString());
                return;
            }

            String file_name = json_obj.getString(FileName);
            String file_data = json_obj.getString(FileData);
            byte[] file_bytes = SysParam.p64(file_data);

            String path = MyPath.DSTVFileDirectory + "/" + file_name;
            boolean save = GFile.saveByteFile(file_bytes, path);

            if (save) {
                callBackResult(response,
                        getResultJSON(0, "上傳成功").toString());
            } else {
                callBackResult(response,
                        getResultJSON(2, "儲存檔案失敗").toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
            try {
                callBackResult(response,
                        getResultJSON(3, "其他錯誤:" + e.toString()).toString());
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
