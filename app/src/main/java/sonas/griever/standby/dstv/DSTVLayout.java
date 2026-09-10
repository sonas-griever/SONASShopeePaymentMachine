package sonas.griever.standby.dstv;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import sonas.griever.xml.core.XMLNode;
import sonas.griever.xml.core.XMLObject;

public class DSTVLayout extends DSTVBase {

    public final static String TYPE_LINEARLAYOUT = "LinearLayout";
    public final static String TYPE_RELATIVELAYOUT = "RelativeLayout";

    public final static String ORIENTATION_VERTICAL = "vertical";
    public final static String ORIENTATION_HORIZONTAL = "horizontal";

    public String Type;
    public String Orientation;
    public int Width;
    public int Height;
    public int Weight;

    public static DSTVLayout parseDSTVLayout(XMLObject xml_obj, XMLNode xml_node) {
        DSTVLayout obj = new DSTVLayout();
        obj.Type = xml_node.findAttributesValueByName("type");
        if (obj.Type == null) {
            obj.Type = TYPE_LINEARLAYOUT;
        }
        obj.Orientation = xml_node.findAttributesValueByName("orientation");
        if (obj.Orientation == null) {
            obj.Orientation = ORIENTATION_VERTICAL;
        }
        obj.Width = parseInt(xml_node, "width");
        obj.Height = parseInt(xml_node, "height");
        obj.Weight = parseInt(xml_node, "weight");
        return obj;
    }

    public ViewGroup getLayout(Context ctxt) {
        LinearLayout layout = new LinearLayout(ctxt);
        LinearLayout.LayoutParams lparams = new LinearLayout.LayoutParams(Width, Height);
        lparams.weight = Weight;
        layout.setLayoutParams(lparams);
        switch (Orientation) {
            case ORIENTATION_VERTICAL:
                layout.setOrientation(LinearLayout.VERTICAL);
                break;
            default:
                layout.setOrientation(LinearLayout.HORIZONTAL);
                break;
        }
        return layout;
    }
}
