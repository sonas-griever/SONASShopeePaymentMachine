package sonas.griever.standby.dstv;

import android.widget.ImageView;
import android.widget.ImageView.ScaleType;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import griever.app.tools.GTools;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.xml.core.XMLNode;
import sonas.griever.xml.core.XMLObject;

public class DSTVFile extends DSTVBase {

    public static final String TYPE_FILE = "File";
    public static final String TYPE_TEXT = "Text";

    public static final String TEXT_TYPE_STATIC = "static";
    public static final String TEXT_TYPE_MARQUEE = "marquee";

    public static final String GRAVITY_CENTER = "center";
    public static final String GRAVITY_LEFT = "left";
    public static final String GRAVITY_RIGHT = "right";

    public static final String SCALETYPE_FIT = "fit";
    public static final String SCALETYPE_FIT_CENTER = "fit_center";

    public String FileType;

    public String UrlPath;
    public String FileName;

    public String TextType;
    public int TextColor;
    public float TextSize;
    public int Speed = 5;
    public String Gravity;
    public String ScaleType;

    public int DelaySec = 10;

    public String getFilePath() {
        return MyPath.DSTVFileDirectory + "/" + FileName;
    }

    public File getFile() {
        return new File(MyPath.DSTVFileDirectory + "/" + FileName);
    }

    public static List<DSTVFile> parseAllDSTVFile(XMLObject xml_obj) {
        List<DSTVFile> b_list = new ArrayList<DSTVFile>();
//        List<XMLNode> f_node_list = xml_obj.findListByName("File");
//        if (f_node_list != null) {
//            for (XMLNode node : f_node_list) {
//                DSTVFile obj = parseFile(node);
//                if (obj.FileType.equals(TYPE_FILE)) {
//                    b_list.add(obj);
//                }
//            }
//        }

//        List<XMLNode> v_node_list = xml_obj.findListByName("View");
//        if (v_node_list != null) {
//            for (XMLNode node : v_node_list) {
//                try {
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
////				DSTVFile obj = parseFile(node);
////				if (obj.FileType.equals(TYPE_FILE)) {
////					b_list.add(obj);
////				}
//            }
//        }

        for (XMLNode node : xml_obj.NodeList) {
            if (node.Name.equals("View")) {
                DSTVBlock b_obj = DSTVBlock.parseDSTVBlock(xml_obj, node);
                for (DSTVFile o : b_obj.FileList) {
                    if (o.FileType.equals(TYPE_FILE)) {
                        b_list.add(o);
                    }
                }
                if (GTools.hasStringValue(b_obj.BGFileName) && GTools.hasStringValue(b_obj.BGUrlPath)) {
                    DSTVFile f_obj = new DSTVFile();
                    f_obj.FileName = b_obj.BGFileName;
                    f_obj.UrlPath = b_obj.BGUrlPath;
                    b_list.add(f_obj);
                }
            }
        }

        return b_list;
    }

    public int getGravity() {
        int g = android.view.Gravity.LEFT;
        switch (Gravity) {
            case GRAVITY_RIGHT:
                g = android.view.Gravity.RIGHT;
                break;
            case GRAVITY_CENTER:
                g = android.view.Gravity.CENTER;
                break;
            case GRAVITY_LEFT:
            default:
                break;
        }
        return g;
    }

    public ScaleType getScaleType() {
        ScaleType g = ImageView.ScaleType.FIT_CENTER;
        switch (ScaleType) {
            case SCALETYPE_FIT:
                g = ImageView.ScaleType.FIT_XY;
                break;
            case SCALETYPE_FIT_CENTER:
            default:
                break;
        }
        return g;
    }

    public static DSTVFile parseFile(XMLNode node) {
        DSTVFile obj = new DSTVFile();
        obj.FileType = node.findAttributesValueByName("type");
        if (obj.FileType == null) {
            obj.FileType = TYPE_FILE;
        }
        obj.FileName = node.findAttributesValueByName("name");
        obj.UrlPath = node.findAttributesValueByName("url");
        obj.DelaySec = parseInt(node, "delay_sec", 10);
        obj.TextType = node.findAttributesValueByName("text_type");
        if (obj.TextType == null) {
            obj.TextType = TEXT_TYPE_STATIC;
        }
        obj.Gravity = node.findAttributesValueByName("gravity");
        if (obj.Gravity == null) {
            obj.Gravity = GRAVITY_LEFT;
        }
        obj.ScaleType = node.findAttributesValueByName("scale_type");
        if (obj.ScaleType == null) {
            obj.ScaleType = SCALETYPE_FIT_CENTER;
        }
        obj.TextColor = parseColor(node, "text_color", obj.TextColor);
        obj.TextSize = GSet.getScaleFloat(parseInt(node, "text_size",
                DefFragment.MSubTitleSize));
        obj.Speed = parseInt(node, "speed", 1);
        return obj;
    }
}
