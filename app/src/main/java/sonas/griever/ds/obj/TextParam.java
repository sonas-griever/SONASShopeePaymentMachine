package sonas.griever.ds.obj;

public class TextParam {

	public static final String[] ColTitle = { "序號", "名稱", "顯示文字", "類型", "字體顏色",
			"字體大小", "背景顏色" };

	public static final int TYPE_STATIC = 0;
	public static final int TYPE_MARQUEE = 1;

	public int ID;
	public String Name;
	public String ShowText;
	public int Type;
	public int FontColor;
	public int FontSize;
	public int BGColor;
	public int FontAlpha;
	public int BGAlpha;
	public int FontStyle;
	public int Speed;

	public static String getTypeStr(int type) {
		switch (type) {
			case 0:
				return "靜態";
			case 1:
				return "跑馬燈";
			default:
				return "UnKnow";
		}
	}

}
