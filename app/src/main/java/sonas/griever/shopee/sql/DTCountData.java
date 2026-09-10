package sonas.griever.shopee.sql;

public class DTCountData {
	public int Count;
	public String NowDataTime;
	public int[] Ids;
	
	public String toPrint() {
		return "DTCountData:" + NowDataTime + " count:" + Count;
	}
}
