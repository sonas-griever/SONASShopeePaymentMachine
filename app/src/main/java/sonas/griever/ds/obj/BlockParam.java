package sonas.griever.ds.obj;

public class BlockParam {

	public static final int LANDSCAPE = 0;
	public static final int PORTRAIT = 1;

	public static final int TYPE_BACKGROUND = 0;
	public static final int TYPE_VIDEO = 1;
	public static final int TYPE_IMAGE = 2;
	public static final int TYPE_TEXT = 3;
	public static final int TYPE_DATE_CLOCK = 4;
	public static final int TYPE_PPT = 5;

	public int ID;
	public int FrameID;
	public int Link;
	public String Name;
	public int Orientation;
	public int Type;
	public int Weight = 1;
	public int GroupID;
	public int BGColor;
	public int BGAlpha;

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

	public static String getTypeStr(int type) {
		switch (type) {
			case TYPE_BACKGROUND:
				return "背景";
			case TYPE_VIDEO:
				return "影片";
			case TYPE_IMAGE:
				return "圖片";
			case TYPE_TEXT:
				return "文字";
			case TYPE_PPT:
				return "投影片";
			default:
				return "UnKnow";
		}
	}

	public static BlockParam getRoot(int fid) {
		BlockParam bp = new BlockParam();
		bp.FrameID = fid;
		bp.Name = "root";
		bp.Link = 0;
		bp.Orientation = LANDSCAPE;
		bp.Type = TYPE_BACKGROUND;
		bp.Weight = 1;
		return bp;
	}

}
