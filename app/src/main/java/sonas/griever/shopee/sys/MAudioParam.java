package sonas.griever.shopee.sys;

public class MAudioParam {

	public static final String MACHINE_ID_1 = "ai_mid_1";
	public static final String MACHINE_ID_2 = "ai_mid_2";
	public static final String MACHINE_ID_3 = "ai_mid_3";
	public static final String MACHINE_ID_4 = "ai_mid_4";
	public static final String MACHINE_ID_5 = "ai_mid_5";

	public static final String CONN_ERROR_BACK_COIN = "conn_error_back_coin";
	public static final String CONN_ERROR_BILL_RECEIVE = "conn_error_bill_receive";
	public static final String CONN_ERROR_CARD_OUT = "conn_error_card_out";
	public static final String CONN_ERROR_CARD_OUT_RFID = "conn_error_card_out_rfid";
	public static final String CONN_ERROR_CARD_RECEIVE = "conn_error_card_receive";
	public static final String CONN_ERROR_COIN = "conn_error_coin";
	public static final String LOW_LEVEL_10BC = "low_level_10bc";
	public static final String LOW_LEVEL_50BC = "low_level_50bc";
	public static final String LOW_LEVEL_CARD = "low_level_card";
	public static final String LOW_LEVEL_PRINTER = "low_level_printer";

	/***/
	public static final String LOST_CARD_PAYMENT = "lost_card_payment";
	public static final String BACK_CHANGE_FAIL = "back_change_fail";

	public static String getPath(String name) {
		return MyPath.MAudioDirectory + "/" + name + ".wav";
	}

}
