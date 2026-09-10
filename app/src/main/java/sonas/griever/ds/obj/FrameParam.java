package sonas.griever.ds.obj;

import griever.app.tools.GPatch;

public class FrameParam {

	private String[] ColTitle = { "序號", "名稱", "橫/直" };

	public static final int LANDSCAPE = 0;
	public static final int PORTRAIT = 1;

	public int ID;
	public String Name;
	public int Orientation;

	// public String

	public static String getOrientationStr(int orientation) {
		switch (orientation) {
			case LANDSCAPE:
				return "橫向";
			case PORTRAIT:
				return "直向";
			default:
				return "UnKnow";
		}
	}

	public String display() {
		return GPatch.patchZero(ID, 3) + " " + Name;
	}

}
