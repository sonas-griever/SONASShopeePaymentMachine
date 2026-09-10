package sonas.griever.shopee.http;

import android.content.Context;

import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentProducer;
import org.apache.http.entity.EntityTemplate;
import org.apache.http.message.BasicHttpEntityEnclosingRequest;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpRequestHandler;
import org.apache.http.util.EntityUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;

public class DefaultHttpJSONApiHandler implements HttpRequestHandler {

    public static final String FileName = "FileName";
    public static final String FileData = "FileData";
    public static final String XmlData = "XmlData";

    protected Context context = null;

    public DefaultHttpJSONApiHandler(Context context) {
        this.context = context;
    }

    protected Context getContext() {
        return context;
    }

    protected void onHttpCotent(JSONObject json_obj, HttpResponse response) {
    }

    protected void onRequestBody(String body) {

    }

    @Override
    public void handle(HttpRequest request, HttpResponse response,
                       HttpContext context) throws HttpException, IOException {
        HttpEntity entity = null;
        if (request instanceof HttpEntityEnclosingRequest) {
            entity = ((HttpEntityEnclosingRequest) request).getEntity();
        } else if (request instanceof BasicHttpEntityEnclosingRequest) {
            entity = ((BasicHttpEntityEnclosingRequest) request).getEntity();
        }
        if (entity != null) {
            String str = EntityUtils.toString(entity, "UTF-8");
            onRequestBody(str);
            entity.consumeContent();
            try {
                onHttpCotent(new JSONObject(str), response);
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    callBackResult(response,
                            getResultJSON(3, "JSON 解析失敗:" + e.toString())
                                    .toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        } else {
            System.out.println("Request Entity null");
            try {
                callBackResult(response,
                        getResultJSON(2, "Request Entity null").toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        // } else {
        // System.out.println("request not HttpEntityEnclosingRequest "
        // + request.getClass().getName());
        // }
    }

    protected void callBackResult(HttpResponse response, final String result) {
        HttpEntity echo_entity = new EntityTemplate(new ContentProducer() {
            public void writeTo(final OutputStream outstream)
                    throws IOException {
                OutputStreamWriter writer = new OutputStreamWriter(outstream,
                        "UTF-8");
                writer.write(result);
                writer.flush();
            }
        });
        response.setHeader("Content-Type", "text/html");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setEntity(echo_entity);
    }

    public JSONObject getResultJSON(int status, String msg)
            throws JSONException {
        JSONObject json_obj = new JSONObject();
        json_obj.put("status", status);
        json_obj.put("msg", msg);
        return json_obj;
    }


}
