package sonas.griever.standby.dstv;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.SurfaceView;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import griever.app.tools.GView;
import sonas.griever.ds.handler.MarqueeView;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.xml.core.XMLNode;
import sonas.griever.xml.core.XMLObject;

public class DSTVBlock extends DSTVBase {

    public static final String TYPE_VIDEO = "Video";
    public static final String TYPE_IMAGE = "Image";
    public static final String TYPE_TEXT = "Text";
    public static final String TYPE_URL = "Url";
    public static final String TYPE_TICKET_VIEW = "TicketView";// 取號畫面

    public String Type;
    public int Width;
    public int Height;
    public int Weight;
    public float TitleTextSize;
    public float ENTitleTextSize;
    public float ContentTextSize;
    public int TitleTextColor = 0xff000000;
    public int ContentTextColor = 0xff000000;
    public int FlashContentTextColor = 0xffd00000;
    public int BGColor = Color.TRANSPARENT;
    public String BGUrlPath = null;
    public String BGFileName;
    public List<DSTVFile> FileList = new ArrayList<DSTVFile>();


    public static DSTVBlock parseDSTVBlock(XMLObject xml_obj, XMLNode xml_node) {
        DSTVBlock obj = new DSTVBlock();
        obj.Type = xml_node.findAttributesValueByName("type");
        if (obj.Type == null) {
            obj.Type = TYPE_TEXT;
        }
        obj.Width = parseInt(xml_node, "width");
        obj.Height = parseInt(xml_node, "height");
        obj.Weight = parseInt(xml_node, "weight");
        obj.BGColor = parseColor(xml_node, "bg_color", obj.BGColor);
        obj.TitleTextColor = parseColor(xml_node, "title_text_color", obj.TitleTextColor);
        obj.ContentTextColor = parseColor(xml_node, "content_text_color", obj.ContentTextColor);
        obj.FlashContentTextColor = parseColor(xml_node, "flash_content_text_color", obj.FlashContentTextColor);
        obj.TitleTextSize = GSet.getScaleFloat(parseInt(xml_node, "title_text_size", 60));
        obj.ENTitleTextSize = GSet.getScaleFloat(parseInt(xml_node, "en_title_text_size", 25));
        obj.ContentTextSize = GSet.getScaleFloat(parseInt(xml_node, "content_text_size", 120));
        obj.BGFileName = xml_node.findAttributesValueByName("bg_file_name");
        obj.BGUrlPath = xml_node.findAttributesValueByName("bg_url_path");
        List<XMLNode> f_node_list = xml_obj.findListByParent(xml_node);
        if (f_node_list != null) {
            for (XMLNode node : f_node_list) {
                if (node.Name.equals("File")) {
                    DSTVFile f_obj = DSTVFile.parseFile(node);
                    if (obj.Type.equals(TYPE_TEXT)
                            && !f_obj.FileType.equals(DSTVFile.TYPE_TEXT)) {
                        continue;
                    }
                    obj.FileList.add(f_obj);
                }
            }
        }
        return obj;
    }

    public DSTVHandler getDSTVHandler(Context ctxt) {
        if (Type == null) {
            return null;
        }
        LinearLayout layout = new LinearLayout(ctxt);
        LinearLayout.LayoutParams lparam = GView.getLLParam();
        lparam.width = Width;
        lparam.height = Height;
        lparam.weight = Weight;
        layout.setBackgroundColor(BGColor);
        layout.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        layout.setLayoutParams(lparam);
        switch (Type) {
            case TYPE_VIDEO: {
                SurfaceView vview = new SurfaceView(ctxt);
                lparam = GView.getLLParamFill();
                vview.setLayoutParams(lparam);
                layout.addView(vview);
                return new DSTVVideoHolder(vview, this);
            }
            case TYPE_IMAGE: {
                ImageView vview = new ImageView(ctxt);
                lparam = GView.getLLParamFill();
                vview.setLayoutParams(lparam);
                layout.addView(vview);
                vview.setScaleType(ScaleType.FIT_CENTER);
                return new DSTVImageHolder(vview, this);
            }
            case TYPE_TEXT: {
                MarqueeView tview = new MarqueeView(ctxt);
                lparam = GView.getLLParamFill();
                tview.setLayoutParams(lparam);
                layout.addView(tview);
                return new DSTVTextHolder(tview, this);
            }
            case TYPE_TICKET_VIEW: {
                LinearLayout v_layout = new LinearLayout(ctxt);
                lparam = GView.getLLParamFill();
                v_layout.setLayoutParams(lparam);
                layout.addView(v_layout);
                return new DSTVTicketViewHolder(ctxt, v_layout, this);
            }
            case TYPE_URL: {
                WebView webview = new WebView(ctxt);
                lparam = GView.getLLParamFill();
                webview.setLayoutParams(lparam);
                layout.addView(webview);
                return new DSTVUrlHolder(webview, this);
            }
            // tview.setText(BlockParam.getTypeStr(bp.Type) + " " +
            // bp.Weight);
        }
        return null;
    }

    public String getBGFilePath() {
        return MyPath.DSTVFileDirectory + "/" + BGFileName;
    }
}
