package sonas.griever.standby.dstv;

import android.graphics.Color;
import sonas.griever.xml.core.XMLNode;

public class DSTVBase {

	public static int parseInt(XMLNode xml_node, String var) {
		return parseInt(xml_node, var, 0);
	}

	public static int parseInt(XMLNode xml_node, String var, int def) {
		int x = def;
		String v = xml_node.findAttributesValueByName(var);
		if (v != null) {
			x = Integer.parseInt(v);
		}
		return x;
	}

	public static int parseColor(XMLNode xml_node, String var, int def) {
		int c = def;
		try {
			String str_color = xml_node.findAttributesValueByName(var);
			if (str_color != null) {
				str_color = str_color.replace("0x", "#");
				c = Color.parseColor(str_color);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return c;
	}

}
