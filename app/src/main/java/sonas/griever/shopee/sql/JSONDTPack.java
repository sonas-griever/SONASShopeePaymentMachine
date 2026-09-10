package sonas.griever.shopee.sql;

import java.util.List;

public class JSONDTPack {

	public String NowDataTime;
	public List<Object> DataList;

	public String toPrint() {
		return "parse:" + NowDataTime + " size:" + DataList.size();
	}
}
