package sonas.griever.shopee.sys;

public class SysFail {

	public static final int ACTION_WRITE_ALL_CARD = 201;
	public static final int ACTION_WRITE_SINGLE_CARD = 202;

	public static final int ACTION_SET_RTC = 211;
	public static final int ACTION_RELAY_CONTROL = 212;
	public static final int ACTION_AR727CMIO_CONTROL = 251;

	public static final int ACTION_SET_READER_PARAMS = 216;

	public static final int ACTION_LED_SHOW = 501;

	public int ReaderParamID;
	public int Action;
	public int Value1;
	public int Value2;
	public int Value3;
	public int Value4;
	public int Priority;

	public SysFail() {

	}

	public SysFail(int rid, int act) {
		ReaderParamID = rid;
		Action = act;
	}

	public SysFail(int rid, int act, int val) {
		ReaderParamID = rid;
		Action = act;
		Value1 = val;
	}

	public SysFail(int rid, int act, int val1, int val2) {
		ReaderParamID = rid;
		Action = act;
		Value1 = val1;
		Value2 = val2;
	}

	public SysFail(int rid, int act, int val1, int val2, int val3) {
		ReaderParamID = rid;
		Action = act;
		Value1 = val1;
		Value2 = val2;
		Value3 = val3;
	}

	public SysFail(int rid, int act, int val1, int val2, int val3, int val4) {
		ReaderParamID = rid;
		Action = act;
		Value1 = val1;
		Value2 = val2;
		Value3 = val3;
		Value4 = val4;
	}

	public SysFail setPriority(int priority) {
		Priority = priority;
		return this;
	}

}
