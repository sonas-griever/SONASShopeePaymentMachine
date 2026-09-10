package sonas.griever.ac.obj;

public class ACShowList {

	public static final int TYPE_VIDEO = 1;
	public static final int TYPE_IMAGE = 2;

	public int ID;
	public int ACGroupParamID;
	public String Name;
	public int Type;
	public int Sec;
	public String FileName;
	public int Priority;
	public String CreateDT;
	public String LastEditDT;
	public boolean isDelete;

	/* Extra */
	public long FileSize;

	public static String getTypeStr(int type) {
		switch (type) {
		case TYPE_VIDEO:
			return "影片";
		case TYPE_IMAGE:
			return "圖片";
		default:
			return "UnKnow";
		}
	}

}
