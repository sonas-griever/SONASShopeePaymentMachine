package sonas.griever.shopee.sys;

public class GErrorCode {

	public static final int ERROR_G3_CONNECT_FAIL = 1;// RFID連線失敗
	public static final int ERROR_G3_CARD_JAM = 2;// 通道已有卡片
	public static final int ERROR_CVD300_CONNECT_FAIL = 3;// 發卡機連線失敗
	public static final int ERROR_CVD300_CARD_OUT_FAIL = 4;// 發卡機吐卡失敗
	public static final int ERROR_G3_GET_CARD_FAIL = 5;// 卡片未掉落通道或無卡片吐出或RFID感應不到卡片

	public static final int ERROR_SendCheckIn = 101;// Checkin失敗 是否已Checkin
	public static final int ERROR_WaitAssignData = 102;// 付款完資料未同步下來
	public static final int ERROR_RoomPhoneNotSetting = 103;// 房間未設定分機
	public static final int ERROR_SendMorningCallData = 104;// 設定時連線失敗
	public static final int ERROR_QueryBookingPayment = 105;// 預約未付款，查詢款項時連線server失敗或資料錯誤
	public static final int ERROR_SendCheckInCode = 106;// CheckInCode錯誤，已CheckIn或資料尚未同步下來
	public static final int ERROR_CardOutMsg = 107;// 卡槽無卡片
	public static final int ERROR_AllpayCreditCardPayment = 108;// 信用卡資訊輸入錯誤
	public static final int ERROR_AllpayCreditCardPayment2 = 109;// 歐付寶請求失敗
	public static final int ERROR_CashPayment = 110;// 現金找幣失敗
	public static final int ERROR_SendBookingPayment = 111;// 無房間可配，送出付款資料失敗
	public static final int ERROR_SendOtherPaymentData = 112;// 電話點數送出付款資料失敗
	public static final int ERROR_PrintingRoomInfo = 113;// 發票機連線問題，重開發票機
	public static final int ERROR_RoomSettingError = 114;// 房間設定錯誤
	public static final int ERROR_GetRoomPermissionError = 212;// 房間取得權限錯誤
}
