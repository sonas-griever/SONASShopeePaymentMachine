package sonas.griever.shopee.obj.param;

import org.json.JSONObject;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.tools.GDate;
import sonas.griever.soyal.standard.obj.DataStatusMark;


public class TicketParam {

	public static Lock lock = new ReentrantLock();// 狀態變更

	public int ID;// WQM01
	public String OCDate;// WQM02
	public int TakeNumber;// WQM03
	public int CallNumber;// WQM04
	public int ItwID;// WQM05
	public String CreateDT;// WQM001
	public String LastEditDT;// WQM002
	public int DataStatus;// WQM004

	interface DataColName {
		public final String ID = "WQM01";
		public final String OCDate = "WQM02";
		public final String TakeNumber = "WQM03";
		public final String CallNumber = "WQM04";
		public final String ItwID = "WQM05";
		public final String CreateDT = "WQM001";
		public final String LastEditDT = "WQM002";
		public final String IsDelete = "WQM003";
	}

	//
	public JSONObject ObjConvJSON(JSONObject obj, boolean to_itw)
			throws Exception {
		if (!(to_itw && ItwID == 0)) {// 除了第一次上傳Itw都會塞
			obj.put(DataColName.ID, to_itw ? ItwID : ID);
		}
		obj.put(DataColName.OCDate, OCDate);
		obj.put(DataColName.TakeNumber, TakeNumber);
		obj.put(DataColName.CallNumber, CallNumber);
		obj.put(DataColName.ItwID, to_itw ? ID : ItwID);//
		// 上傳Itw是自創ID，其他傳ItwID
		obj.put(DataColName.CreateDT, CreateDT);
		obj.put(DataColName.LastEditDT, LastEditDT);
		return obj;
	}

	/** itw解析用 */
	public static TicketParam JSONConvObj(JSONObject c) throws Exception {
		TicketParam obj = new TicketParam();
		obj.ID = c.getInt(DataColName.ItwID);
		obj.OCDate = c.getString(DataColName.OCDate);
		obj.TakeNumber = c.getInt(DataColName.TakeNumber);
		obj.CallNumber = c.getInt(DataColName.CallNumber);
		obj.ItwID = c.getInt(DataColName.ID);
		obj.CreateDT = c.getString(DataColName.CreateDT);
		obj.LastEditDT = GDate.GetDateTime();
		return obj;
	}

	/** box解析用 */
	public static TicketParam parseJSON(JSONObject c) throws Exception {
		TicketParam obj = new TicketParam();
		obj.ID = c.getInt(DataColName.ID);
		obj.OCDate = c.getString(DataColName.OCDate);
		obj.TakeNumber = c.getInt(DataColName.TakeNumber);
		obj.CallNumber = c.getInt(DataColName.CallNumber);
		obj.ItwID = c.getInt(DataColName.ItwID);
		obj.CreateDT = c.getString(DataColName.CreateDT);
		obj.LastEditDT = GDate.GetDateTime();
		return obj;
	}

	public static TicketParam newTicket(String date) {
		TicketParam o = new TicketParam();
		o.OCDate = date;
		o.TakeNumber = 0;
		o.CallNumber = 0;
		o.CreateDT = GDate.GetDateTime();
		o.LastEditDT = o.CreateDT;
		o.DataStatus = DataStatusMark.NEW;
		return o;
	}

}
