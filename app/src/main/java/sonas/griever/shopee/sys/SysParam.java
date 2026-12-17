package sonas.griever.shopee.sys;

import android.content.Context;
import android.util.Base64;

import java.security.spec.AlgorithmParameterSpec;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import griever.app.tools.GPref;
import sonas.griever.shopee.amain.R;

public class SysParam {

    /**
     * v1.0.2
     * 投幣器分幣機制
     *
     * v1.0.4 V4
     * 新增鎖控制板、只退100枚問題修正
     *
     * v1.0.4a V4
     * 改為實際送出繳費
     *
     */

    public static final int NOW_APP_VERSION = 4;
    public static final String NOW_APP_VERSION_NAME = "v1.0.4a";

    public static String getVerStr() {
        return NOW_APP_VERSION_NAME + "(" + NOW_APP_VERSION + ")";
    }

    /**
     * Recovery使用
     */
    public static final String RecoveryStep = "RecoveryStep";//int
    public static final String RecoveryStepName = "RecoveryStepName";//String
    public static final String EventAction = "EventAction";//int
    public static final String SaveDT = "SaveDT";//String


    /**
     * 參數傳遞使用
     */
    public static final String ShopeeBooking = "ShopeeBooking";//ShopeeBooking
    public static final String ShopeeComplete = "ShopeeComplete";//ShopeeComplete
    public static final String NotChangeMoney = "NotChangeMoney";//int
    public static final String ChangeMoney = "ChangeMoney";//int

    public static final String SearchCIDate = "SearchCIDate";//String
    public static final String SearchCODate = "SearchCODate";//String
    public static final String isNotOnLiveTime = "isNotOnLiveTime";//boolean
    public static final String MobileNum = "MobileNum";//String
    public static final String EMail = "EMail";//String
    public static final String MemberEMail = "MemberEMail";//String
    public static final String MemberMobile = "MemberMobile";//String
    public static final String PassList = "PassList";// HashMap<String, AQWIRoomPermission>
    public static final String POSOrderParam = "POSOrderParam";//POSOrderParam
    public static final String HiTrustAuthRRN = "HiTrustAuthRRN";//String
    public static final String CCAuthRRN = "CCAuthRRN";//String
    public static final String CreditCardNo = "CreditCardNo";//String
    public static final String CreditCardOriginNo = "CreditCardOriginNo";//String
    public static final String CreditCardName = "CreditCardName";//String
    public static final String ExpirationDate = "ExpirationDate";

    public static final String ProductOrderData = "ProductOrderData";//ProductOrderData
    public static final String BookingRoom = "BookingRoom";//BookingRoom
    public static final String AQWIScanData = "AQWIScanData";//AQWIScanData
    public static final String PatchCard = "PatchCard";//int
    public static final String TempScanData = "TempScanData";//TempScanData
    public static final String TempIRScanData = "TempIRScanData";//TempScanData
    public static final String PreBookingData = "PreBookingData";//PreBookingData
    public static final String RoomTypeEarlyLate = "RoomTypeEarlyLate";//RoomTypeEarlyLate
    public static final String GenderType = "GenderType";//int
    public static final String RestTime = "RestTime";//int
    public static final String RestStartDT = "RestStartDT";//String
    public static final String RestEndDT = "RestEndDT";//String

    public static final String FOCASPayResult = "FOCASPayResult";//FOCASPayResult
    public static final String FOCASPayPeyment = "FOCASPayPeyment";//FOCASPayPeyment
    public static final String CreditCardParam = "CreditCardParam";//CreditCardParam

    public static final String TaishinS300 = "TaishinS300";//TaishinS300,關帳使用
    public static final String TaishinS300RS232 = "TaishinS300RS232";//TaishinS300RS232,關帳使用
    public static final String SettleAccountData = "SettleAccountData";//SettleAccountData,開關帳使用
    public static final String UserAccountData = "UserAccountData";//UserAccountData,登入後使用
    public static final String AccountDataList = "AccountDataList";//  List<List<BaseAccountData>>,補印LIST,重印關帳使用
    public static final String CreditCardAccountData = "CreditCardAccountData";// CreditCardAccountData,補印信用卡總表
    public static final String CreditCardAccountList = "CreditCardAccountList";// List<CreditCardAccountData>,補印信用卡列表
    public static final String EWalletAccountList = "EWalletAccountList";// List<EWalletAccountData>,補印電子錢包列表

    public static final String AccountNo = "AccountNo";// String,補印開關帳序號
    public static final String IsPrintAccountDetail = "IsPrintAccountDetail";//boolean,開關帳用

    public static final String PreCheckInFlag = "PreCheckInFlag";// int
    public static final String DirtyRoomPreCIFlag = "DirtyRoomPreCIFlag";// int
    public static final String IsResvFlag = "IsResvFlag";// int
    public static final String IsWalkInFlag = "IsWalkInFlag";// int
    public static final String BookingDataV2 = "BookingDataV2";//BookingDataV2
    public static final String ChooseRoomName = "ChooseRoomName";//String

    public static final String IsAllRoomCI = "IsAllRoomCI";//int
    public static final String AllRoomCIList = "AllRoomCIList";//List<BRData>
    public static final String AllDirtyRoomCIList = "AllDirtyRoomCIList";//沒使用到
    public static final String IsNextCIRoomAction = "IsNextCIRoom";//int
    public static final String CardID = "CardID";//String
    public static final String PaymentData = "PaymentData";//沒使用到
    public static final String LostCardPrice = "LostCardPrice";//LostCardPrice
    public static final String IsNewCard = "IsNewCard";//int
    public static final String ExtendCODataPack = "ExtendCODataPack";//ExtendCODataPack
    public static final String ExtendCOData = "ExtendCOData";//ExtendCOData
    public static final String Night = "Night";//int
    public static final String ExtendStayData = "ExtendStayData";//ExtendStayData
    public static final String AQPMSAvailabilityRoomPack = "AQPMSAvailabilityRoomPack";//AQPMSAvailabilityRoomPack
    public static final String WIAreaParam = "WIAreaParam";//AreaParam
    public static final String RVAreaParam = "RVAreaParam";//AreaParam
    public static final String SelectedRoomType = "SelectedRoomType";//RoomTypeData
    public static final String PMSCIData = "PMSCIData";//BookingRoom
    public static final String PreChooseCIMethod = "PreChooseCIMethod";//int
    public static final String IssueMobileKey = "IssueMobileKey";//int
    public static final String MobileKeyVerificationCode = "MobileKeyVerificationCode";//String
    public static final String AlreadyPrintCIInvoice = "AlreadyPrintCIInvoice";//int
    public static final String BookingReduce = "BookingReduce";//BookingReduce
    public static final String PreEventAction = "PreEventAction";//int
    public static final String CIWGName = "CIWGName";// String
    public static final String RFIDQRCodeParam = "RFIDQRCodeParam";// RFIDCardParam
    public static final String NeedReceiveCard = "NeedReceiveCard";// int,退房是否收卡
    public static final String IsResvAutoAssignRoom = "IsResvAutoAssignRoom";// int,是否有預約自動排房

    public static final String LuggageAssignParamList = "LuggageAssignParamList";// List<LuggageAssignParam>
    public static final String LuggageBooking = "LuggageBooking";// LuggageBooking
    public static final String CarPassListDataList = "CarPassListDataList";// List<CarPassListData>
    public static final String CarPassListData = "CarPassListData";// CarPassListData
    public static final String ParkingPrice = "ParkingPrice";// ParkingPrice
    public static final String ParkingQRCodeList = "ParkingQRCodeList";// List<RFIDCardParam>
    public static final String CheckOutDT = "CheckOutDT";// String

    public static final String ScanType = "ScanType";// int,掃描類型
    public static final String ImageBytes = "ImageBytes";// byte[][],圖片
    public static final String IRImageBytes = "IRImageBytes";// byte[][],KR160_IR圖片

    public static final String LockBookingLog = "LockBookingLog";//LockBookingLog
    public static final String LockBookingRoomLog = "LockBookingRoomLog";//LockBookingRoomLog
    public static final String CouponList = "CouponList";//List<CouponData>
    public static final String OneCouponList = "OneCouponList";//List<CouponData>
    public static final String BookingData = "BookingData";//BookingData
    public static final String BookingCouponData = "BookingCouponData";//BookingCouponData

    public static final String BodyTemperature = "BodyTemperature";//String,體溫度數
    public static final String BodyTemperatureVerify = "BodyTemperatureVerify";//int,體溫判斷
    public static final String FaceCompare = "FaceCompare";//int
    public static final String FaceCompareImg = "FaceCompareImg";//Bitmap

    public static final String RFIDPINParam = "RFIDPINParam";//無使用
    public static final String HotelHallCode = "HotelHallCode";//String
    public static final String CICheckOtherBR = "CICheckOtherBR";// int,入住檢查是否有未退BR

    public static final String RelievedTravelQCVL = "RelievedTravelQCVL";//QuestionnaireCertificateVerificationList
    public static final String HealthStatementQCVL = "HealthStatementQCVL";//QuestionnaireCertificateVerificationList
    public static final String RecognizeGuestBookingRoom = "RecognizeGuestBookingRoom";//BookingRoom

    public static final String EntourageScanID = "EntourageScanID";// int,掃描隨行者證件
    public static final String EntourageScanIDEnd = "EntourageScanIDEnd";// int,隨行者掃描流程結束
    public static final String EntourageScanData = "EntourageScanData";// List<ScanPack>,隨行者證件資料
    public static final String COScanIDFlag = "COScanIDFlag";//int,是否已掃過證件查詢過

    public static final String Booking = "Booking";//Booking
    public static final String CreateInvoiceFailFlag = "CreateInvoiceFailFlag";//int

    public static final String OperaBookingData = "OperaBookingData";//OperaBookingData
    public static final String OperaProfileData = "OperaProfileData";//OperaProfileData
    public static final String OperaInvoices = "OperaInvoices";//OperaInvoices
    public static final String OperaAvailability = "OperaAvailability";//OperaAvailability
    public static final String OperaCreateBookingData = "OperaCreateBookingData";//OperaCreateBookingData
    public static final String OperaAssignRoom = "OperaAssignRoom";//OperaRoomStatus
    public static final String PMSReassignRoom = "PMSReassignRoom";//int
    public static final String IDNo = "IDNo";//String
    public static final String BookingCombined = "BookingCombined";//BookingCombined
    public static final String QueryName1 = "QueryName1";//String
    public static final String QueryName2 = "QueryName2";//String
    public static final String QueryIDNo = "QueryIDNo";//String
    public static final String BookingDetailPriceData = "BookingDetailPriceData";//BookingDetailPriceData
    public static final String isNoCardID = "isNoCardID";//int
    public static final String isShareRoom = "isShareRoom";//int
    public static final String InvoiceTimer = "InvoiceTimer";//int
    public static final String WIMerchantTradeNo = "WIMerchantTradeNo";//String,線上金流付款交易號
    public static final String HiTrustPaymentRes = "HiTrustPaymentRes";//HiTrustPaymentRes,線上金流付款資訊
    public static final String SignBitmap = "SignBitmap";//Bitmap,簽名圖片
    public static final String Adult = "Adult";//int
    public static final String AfterCIPrintInvoiceList = "AfterCIPrintInvoiceList";//List<InvoiceDataEx>,發票列印
    public static final String TicketRawParam = "TicketRawParam";//TicketRawParam,取號單列印
    public static final String PaymentTrasactionalID = "PaymentTrasactionalID";//String
    public static final String OperaMemberNumber = "OperaMemberNumber";//String
    public static final String RestWalkinMethod = "RestWalkinMethod";//int,住宿轉休息N小時單
    public static final String NameSearchNotFound = "NameSearchNotFound";//int,姓名查詢失敗
    public static final String BookingNoSearchNotFound = "BookingNoSearchNotFound";//int,訂單查詢失敗
    public static final String ReissueRoomKeyPrice = "ReissueRoomKeyPrice";//int,補發房卡價格
    public static final String RestToStayData = "RestToStayData";//RestToStayData,休轉住資料
    public static final String ExtendRestData = "ExtendRestData";//ExtendRestData,休息加時資料
    public static final String RestSection = "RestSection";//int,休息加時節數
    public static final String LongStayRevenuePack = "LongStayRevenuePack";//LongStayRevenuePack,長租繳費資料
    public static final String ProtelCheckRV = "ProtelCheckRV";//int,Protel檢查訂單
    public static final String RestEarlyCheckIn = "RestEarlyCheckIn";//int,休息提早入住
    public static final String PreAuthPayment = "PreAuthPayment";//int,預授權
    public static final String Shift4PMSObjPack = "Shift4PMSObjPack";//Shift4PMSObjPack,Shift4紀錄
    public static final String Shift4CardToken = "Shift4CardToken";//String
    public static final String SecondScanID = "SecondScanID";//int
    public static final String SecondScanData = "SecondScanData";//ScanPack,第二證件資料
    public static final String SecondScanIDEnd = "SecondScanIDEnd";// int,第二證件掃描流程結束
    public static final String JoinMemberList = "JoinMemberList";// JoinMemberList,
    public static final String MemberCheckInErrorList = "MemberCheckInErrorList";// MemberCheckInErrorList,
    public static final String AlreadyCheckMemberName = "AlreadyCheckMemberName";// int,
    public static final String AuthCreditCard = "AuthCreditCard";// int,是否為授權
    public static final String AlreadyWebInterfacePayment = "AlreadyWebInterfacePayment";// int,是否已經過WI付款流程
    public static final String NeedWebInterfacePayment = "NeedWebInterfacePayment";// int,需要使用WI付款流程
    public static final String LastName = "LastName";//String
    public static final String VirtualCreditCardNo = "VirtualCreditCardNo";//String
    public static final String AlreadyPrintHiTrustPaymentRes = "AlreadyPrintHiTrustPaymentRes";//int
    public static final String OperationMerchantNo = "OperationMerchantNo";//String,操作編號
    public static final String OperationNo = "OperationNo";//int,操作序號
    public static final String AthenaCIOrderRes = "AthenaCIOrderRes";//AthenaCIOrderRes
    public static final String AthenaCOOrderRes = "AthenaCOOrderRes";//AthenaCOOrderRes
    public static final String AthenaCONonPaymentRes = "AthenaCONonPaymentRes";//AthenaCONonPaymentRes
    public static final String Accountclip = " Accountclip";// Accountclip
    public static final String AthenaCheckPrintInvoiceRes = " AthenaCheckPrintInvoiceRes";// AthenaCheckPrintInvoiceRes
    public static final String AthenaCheckOutRes = " AthenaCheckOutRes";// AthenaCheckOutRes
    public static final String AthenaRoomTypesRes = " AthenaRoomTypesRes";// AthenaRoomTypesRes
    public static final String AthenaWIOrderRes = " AthenaWIOrderRes";// AthenaWIOrderRes
    public static final String PrintPaymentData = "PrintPaymentData";// PaymentData
    public static final String AthenaCIRes = " AthenaCIRes";// AthenaCIRes
    public static final String AthenaCIFinish = " AthenaCIFinish";// int
    public static final String COInvoiceList = "COInvoiceList";// List<InvoiceDataEx>,發票資料
    public static final String ManualAllReceiveCardFlag = " ManualAllReceiveCardFlag";// int
    public static final String AthenaCouponsRes = " AthenaCouponsRes";// AthenaCouponsRes
    public static final String PersonalPrivacyAgree = " PersonalPrivacyAgree";// int,個資透露同意
    public static final String Kunlun360BookingRes = " Kunlun360BookingRes";// Kunlun360BookingRes,
    public static final String Kunlun360GuestProfileRes = " Kunlun360GuestProfileRes";// Kunlun360GuestProfileRes,
    public static final String Kunlun360Room = " Kunlun360Room";// Room,
    public static final String Kunlun360DetailListRes = " Kunlun360DetailListRes";// Kunlun360DetailListRes,
    public static final String Kunlun360BookingResList = " Kunlun360BookingResList";// List<Kunlun360API.Kunlun360BookingRes>,
    public static final String IsIoThru = " IsIoThru";// int
    //    public static final String Is = " Kunlun360BookingResList";// List<Kunlun360API.Kunlun360BookingRes>,
    public static final String ChooseMultiBookingCI = "ChooseMultiBookingCI";//int,已經過選擇流程
    public static final String ChooseMultiBookingPaymentAtOnce = "ChooseMultiBookingPaymentAtOnce";//int,1:一次付款
    public static final String ChooseMultiBookingScanAtOnce = "ChooseMultiBookingScanAtOnce";//int,1:一次掃描
    public static final String MultiBookingCIList = "MultiBookingCIList";//List<Object>,查詢訂單List
    public static final String MultiBookingCIBookingDataV2List = "MultiBookingCIBookingDataV2List";//List<BookingDataV2>,查詢付款訂單List
    public static final String MultiBookingScanData = "MultiBookingScanData";//MultiBookingScanData,一次掃描資料暫存
    public static final String MultiBookingCINext = "MultiBookingCINext";//int,入住下一間
    public static final String PMSBookingList = "PMSBookingList";//List<>,PMS訂單List
    public static final String IsAlreadyPayment = "IsAlreadyPayment";//int,
    public static final String GOFDPayment = "GOFDPayment";//int,需付款但無付款方式且有打開櫃檯取卡時使用
    public static final String IsRestResv = "IsRestResv";//int,休息預約入住
    public static final String CouponVerificationCode = "CouponVerificationCode";//String,兌換碼
    public static final String IsEarlyCI = "IsEarlyCI";//int,提早入住Flag
    public static final String SplitePaymentDataList = "SplitePaymentDataList";//List<PaymentData>,分批刷卡
    public static final String IsSplitePayment = "IsSplitePayment";//int,分批刷卡
    public static final String SplitePaymentType = "SplitePaymentType";//int,分批刷卡
    public static final String MemberCheckInErrorListGuest = "MemberCheckInErrorListGuest";// MemberCheckInErrorList,訂房人
    public static final String CountryCode = "CountryCode";// String,CountryCode
    public static final String CreateInvoiceList = "CreateInvoiceList";// List<InvoiceDataEx>,已開立發票
    public static final String IsCreateInvoice = "IsCreateInvoice";// int,是否已開立發票
    public static final String CreateInvoiceAmount = "CreateInvoiceAmount";// int,已開立發票數量
    public static final String QRCodeUrl = "QRCodeUrl";// String,QRCode_Url
    public static final String CustomBookingRoom = "CustomBookingRoom";// BookingRoom,顯示訊息頁傳遞參數
    public static final String DUEINShareList = "DUEINShareList";//List<OperaBookingData>
    public static final String ProtelWIToken = "ProtelWIToken";// String,ProtelWIToken
    public static final String RoomNo = "RoomNo";// String,RoomNo,無綁訂產品加購使用
    public static final String GreenCloudRVData = "GreenCloudRVData";// GreenCloudRVData,
    public static final String GreenCloudRVDataList = "GreenCloudRVDataList";//  List<GreenCloudTools.GreenCloudRVData>,
    public static final String GreenCloudRVInfo = "GreenCloudRVInfo";// GreenCloudRVInfo,
    public static final String GreenCloudRVInfoCOList = "GreenCloudRVInfoCOList";// List<GreenCloudTools.GreenCloudRVInfo>,
    public static final String GreenCloudRateDetailPack = "GreenCloudRateDetailPack";// GreenCloudRateDetailPack,
    public static final String PMSCOBookingList = "PMSCOBookingList";//List<>,PMS訂單COList
    public static final String CheckCOShareList = "CheckCOShareList";//int,是否已檢查COShare訂單
    public static final String MultiBookingCOList = "MultiBookingCOList";//List<BookingRoom>,退房BRList
    public static final String MultiBookingCONext = "MultiBookingCONext";//int,退房下一間
    public static final String IOTSyncView = "IOTSyncView";//int,
    public static final String AllShareList = "AllShareList";//List<OperaBookingData>
    public static final String AlreadyCheckEntourageList = "AlreadyCheckEntourageList";//List<int>,
    public static final String AutoOpenCloseAccount = "AutoOpenCloseAccount";//int
    public static final String CIProcess = "CIProcess";//int
    public static final String COProcess = "COProcess";//int
    public static final String DUEINShareBDV2List = "DUEINShareBDV2List";//List<BookingRoom>
    public static final String AllShareBDV2List = "AllShareBDV2List";//List<BookingRoom>
    public static final String NowShareBDV2 = "NowShareBDV2";//List<BookingRoom>
    public static final String ShareCOBR = "ShareCOBR";//BookingRoom,opera share時的實際要做CO的BR,防止一次收卡時變更了BR導致退錯
    public static final String PayCustomMoney = "PayCustomMoney";//int
    public static final String RoomIssueException = "RoomIssueException";//int
    public static final String IsPreCIFlow = "IsPreCIFlow";//int,預先入住房卡押金使用
    public static final String IsLostCard = "IsLostCard";//int,遺失卡房卡押金使用
    public static final String LastWriteCardDTRecord = "LastWriteCardDTRecord";//LastWriteCardDTRecord,最後寫卡時間
    public static final String EVAConfirmBKFT = "EVAConfirmBKFT";//EVAConfirmBKFT,確認早餐
    public static final String LicensePlate = "LicensePlate";//String


    /**
     * Recovery
     */
    public static final String isPatchMode = "isPatchMode";//int,補登模式
    public static final String TempImageBytes = "TempImageBytes";//byte[][],暫存掃描資訊
    public static final String TempIDCardParam = "TempIDCardParam";//IDCardParam[],暫存掃描資訊
    public static final String TempScanType = "TempScanType";// int,暫存掃描資訊
    public static final String TempPassportData = "TempPassportData";// PassportParam,暫存掃描資訊
    public static final String TempHealthIDCardData = "TempHealthIDCardData";// HealthIDCardParam,暫存掃描資訊
    public static final String TempDriversLicenseData = "TempDriversLicenseData";// DriversLicenseParam,暫存掃描資訊
    public static final String TempTaiwanGreenCardData = "TempTaiwanGreenCardData";// TaiwanGreenCardParam,暫存掃描資訊
    public static final String TempHongKongIDCardData = "TempHongKongIDCardData";// HongKongIDCardParam,暫存掃描資訊
    public static final String TempMacaoIDCardData = "TempMacaoIDCardData";// TempMacaoIDCardData,暫存掃描資訊
    public static final String TempAQWIScanData = "TempAQWIScanData";// AQWIScanData,暫存掃描資訊
    public static final String TempVerifyImg = "TempVerifyImg";// Bitmap,暫存臉辨驗證圖片
    public static final String TempFaceCompareImg = "TempFaceCompareImg";// Bitmap,暫存臉辨驗證圖片
    public static final String TempCheckType = "TempCheckType";// int,暫存檢查類型
    public static final String TempAccountclipList = "TempAccountclipList";// List<Accountclip>,發票帳夾
    public static final String TempInvoiceList = "TempInvoiceList";// List<InvoiceDataEx>,發票資料
    public static final String TempIsPatch = "TempIsPatch";// int,暫存發卡
    public static final String TempNowCount = "TempNowCount";// int,暫存發卡
    public static final String TempIsCardOutFinish = "TempIsCardOutFinish";// int,暫存發卡
    public static final String TempIsPrintDetailFinish = "TempIsPrintDetailFinish";// int,暫存發卡
    public static final String TempIsAnyCardOutSuccess = "TempIsAnyCardOutSuccess";// int,暫存發卡
    public static final String TempIsPrintExInfoFinish = "TempIsPrintExInfoFinish";// int,暫存發卡
    public static final String TempBookingData = "TempBookingData";// BookingData,暫存
    public static final String TempBookingDataV2 = "TempBookingDataV2";// BookingDataV2,暫存
    public static final String TempBookingRoom = "TempBookingRoom";// BookingRoom,暫存


//    SYS_PARAM_ENABLE_ENTOURAGE_SCAN_ID

    public static final int WI_PAYMENT_HITRUST = 0;
    public static final int WI_PAYMENT_HITRUST_UNION_PAY = 1;
    public static final int WI_PAYMENT_CHINATRUST = 2;
    public static final int WI_PAYMENT_NCCC = 3;
    public static final int WI_PAYMENT_TAISHIN = 4;
    public static final int WI_PAYMENT_TAISHIN_UNION_PAY = 5;
    public static final int WI_PAYMENT_CHINATRUST_UNION_PAY = 6;
    public static final int WI_PAYMENT_CHINATRUST_AE_PAY = 7;

    public static final int SCAN_ID_CARD_TYPE_TW = 0;
    public static final int SCAN_ID_CARD_TYPE_HK = 1;

    public static final int SERVER_AMAZON = 0;
    public static final int SERVER_AQHOLDER = 1;

    public static final int ACTION_EVENT_CONTINUE_TO_LIVE = 1;
    public static final int ACTION_EVENT_PATCH = 2;

    public static final int CHECK_IN_TYPE_BY_CODE = 0;
    public static final int CHECK_IN_TYPE_WALK_IN = 1;

    public static final int EVENT_ACTION_CI = 0;
    public static final int EVENT_ACTION_CONTINUE_TO_LIVE = 1;
    public static final int EVENT_ACTION_PATCH_SCAN = 2;
    public static final int EVENT_ACTION_CHECK_OUT_PAYMENT = 3;
    // public static final int EVENT_ACTION_PRODUCT_PAYMENT = 4;
    public static final int EVENT_ACTION_POS_ORDER_PAYMENT = 5;
    public static final int EVENT_ACTION_PURCHASE_PRODUCT_PAYMENT = 6;
    public static final int EVENT_ACTION_CHECK_SEX_BOOKING = 7;
    public static final int EVENT_ACTION_SET_EARLY_LATE = 8;
    public static final int EVENT_ACTION_OFFLINE_PRINT_CARD = 9;
    public static final int EVENT_ACTION_PRINT_GUEST_CARD = 10;
    public static final int EVENT_ACTION_PRE_CI_CONV_CI_PRINT_CARD = 11;
    public static final int EVENT_ACTION_ALL_ROOM_CI = 12;
    public static final int EVENT_ACTION_LOST_CARD_PAYMENT = 13;
    public static final int EVENT_ACTION_CHECK_OUT_PRINT_INVOICE = 14;
    public static final int EVENT_ACTION_EXTEND_CO_PAYMENT = 15; //延退
    public static final int EVENT_ACTION_EXTEND_STAY_PAYMENT = 16; //續住
    public static final int EVENT_ACTION_PRE_ISSUE_CARD = 17;
    public static final int EVENT_ACTION_CI_BY_SCAN_ID = 18;
    public static final int EVENT_ACTION_MULTI_CI = 19;
    // public static final int EVENT_ACTION_RV_UPSELL_ROOM_TYPE = 20;
    public static final int EVENT_ACTION_PARKING_AND_PAY = 21;// 停車繳費
    public static final int EVENT_ACTION_CI_SCAN_COUPON = 22;//
    public static final int EVENT_ACTION_REPRINT_ROOM_INFORMATION = 23;//
    public static final int EVENT_ACTION_REISSUE_ROOM_KEY = 24;// 補發房卡
    public static final int EVENT_ACTION_CREATE_PMS_BOOKING = 25;//
    public static final int EVENT_ACTION_CO_BY_SCAN_ID = 26;
    public static final int EVENT_ACTION_CO_BY_INPUT_ID_NO = 27;
    public static final int EVENT_ACTION_CARD_NOT_BIND_CO_BY_CHOOSE_METHOD = 28;//查無卡片住房轉選擇退房方式
    public static final int EVENT_ACTION_AFTER_CI_PRINT_INVOICES = 29;//CI後才列印發票
    public static final int EVENT_ACTION_CHECK_RECEIVE_CO_CARD_PROGRESS = 30;//CO插卡判斷
    public static final int EVENT_ACTION_CHECK_CO_BY_BOOKING_ROOM = 31;//CO插卡判斷
    public static final int EVENT_ACTION_CO_VERIFY_BOOKING_ROOM_LIST = 32;//CO插卡多BR判斷
    public static final int EVENT_ACTION_OTHER_SERVICE_VERIFY_QUERY_CARD_DATA = 33;//其他服務插卡判斷
    public static final int EVENT_ACTION_OTHER_SERVICE_VERIFY_BOOKING_ROOM_LIST = 34;//其他服務插卡多BR判斷
    public static final int EVENT_ACTION_PURCHASE_PRODUCT = 35;// 加購產品
    public static final int EVENT_ACTION_EXTEND_REST_PAYMENT = 36;// 休息加時
    public static final int EVENT_ACTION_REST_TO_STAY_PAYMENT = 37;// 休息轉住宿
    public static final int EVENT_ACTION_LONG_STAY_PAYMENT = 38;// 長租繳費
    public static final int EVENT_ACTION_UPDATE_ROOM_KEY = 39;// 更新房卡資料
    public static final int EVENT_ACTION_AUTO_ASSIGN_NOT_ASSIGN_BOOKING = 40;// 自動排房未排房訂單
    public static final int EVENT_ACTION_AUTO_ASSIGN_DIRTY_ROOM = 41;// 自動排房髒房換房
    public static final int EVENT_ACTION_CO_BY_INPUT_ROOM_AND_MOBILE = 42;// 退房輸入房號和手機
    public static final int EVENT_ACTION_CO_BY_INPUT_ROOM_AND_LASTNAME = 43;// 退房輸入房號和姓氏
    public static final int EVENT_ACTION_UPDATE_SELECT_MEAL_TIME_ZONE = 44;// 更新選擇餐點時段
    public static final int EVENT_ACTION_PRE_CI_VERIFY_SCAN_FACE_COMPARE = 45;// 預先登記人證核實
    public static final int EVENT_ACTION_AUTO_ASSIGN_MULTI_BOOKING_NOT_ASSIGN = 46;// 自動排房多單未排房訂單
    public static final int EVENT_ACTION_PAY = 47; //繳費
    public static final int EVENT_ACTION_CO_BY_INPUT_ROOM_AND_LASTNAME_OR_MOBILE = 48;// 退房輸入房號和姓氏或手機後4碼
    public static final int EVENT_ACTION_STORE_OR_RETRIEVE = 49;// 寄存或取回鑰匙
    public static final int EVENT_ACTION_GET_CO_STORE_KEY_QRCODE = 50;// 取得退房歸還鑰匙QRCode
    public static final int EVENT_ACTION_CI_SCAN_ONE_COUPON = 51;// 掃描1次票券
    public static final int EVENT_ACTION_PROTEL_NOT_ASSIGN_ROOM_QUERY_AVAILABLE = 52;// Protel未排房查詢可排房
    public static final int EVENT_ACTION_ROOM_CARD_DEPOSIT_PAYMENT = 53;// 房卡押金

    public static final int SCAN_MODE_DEFAULT = 0;
    public static final int SCAN_MODE_WFX_SCAN = 1;

    public static final int PAYMENT_TIMER_CHECK_IN = 0;
    public static final int PAYMENT_TIMER_CHECK_OUT = 1;

    /* IP */
    public static final int SYS_PARAM_NET_MODEL = 1;
    public static final int SYS_PARAM_STATIC_IP = 2;
    public static final int SYS_PARAM_SUBNET_MASK = 3;
    public static final int SYS_PARAM_GATWAY = 4;
    public static final int SYS_PARAM_ACCOUNT = 5;
    public static final int SYS_PARAM_PASSWORD = 6;

    /**/
    public static final int SYS_PARAM_TTY_LOCK_CTRL_RS485_NAME = -21;// 鎖控制板RS485名稱
    public static final int SYS_PARAM_BILL_DISPENSE_CST2 = -20; // 固定補換退鈔箱2數量
    public static final int SYS_PARAM_BILL_DISPENSE_CST1 = -19; // 固定補換退鈔箱1數量
    public static final int SYS_PARAM_BACK_FIFTY_COIN_NEW_AMOUNT = -18; // 固定補換退幣50元數量
    public static final int SYS_PARAM_BACK_TEN_COIN_NEW_AMOUNT = -17; // 固定補換退幣10元數量
    public static final int SYS_PARAM_BACK_FIVE_COIN_NEW_AMOUNT = -16; // 固定補換退幣5元數量
    public static final int SYS_PARAM_BACK_ONE_COIN_NEW_AMOUNT = -15; // 固定補換退幣1元數量
    public static final int SYS_PARAM_SHOPEE_ACC_APP_KEY = -14; // 蝦皮AppKey
    public static final int SYS_PARAM_SHOPEE_ACC_PRIVATE_SECRET = -13; // 蝦皮PrivateSecret
    public static final int SYS_PARAM_SHOPEE_ACC_APP_SECRET = -12 ;// 蝦皮AppSecret
    public static final int SYS_PARAM_SHOPEE_POINT_ID = -11; // 蝦皮PointID

    public static final int SYS_PARAM_TTY_BACK_COIN_HOPPER_4_RS232_NAME = -10;// 退幣器4 RS232名稱
    public static final int SYS_PARAM_TTY_BACK_COIN_HOPPER_3_RS232_NAME = -9;// 退幣器3 RS232名稱
    public static final int SYS_PARAM_TTY_BACK_COIN_HOPPER_2_RS232_NAME = -8;// 退幣器2 RS232名稱
    public static final int SYS_PARAM_TTY_BACK_COIN_HOPPER_1_RS232_NAME = -7;// 退幣器1 RS232名稱

    public static final int SYS_PARAM_TTY_PRINTER_RS232_NAME = -6;// 熱感機 RS232名稱
    public static final int SYS_PARAM_TTY_QRCODE_RS232_NAME = -5;// QRCode RS232名稱
    public static final int SYS_PARAM_TTY_MAIN_BILL_MODULE_RS232_NAME = -4;// 主鈔票模組 RS232名稱
    public static final int SYS_PARAM_TTY_COIN_RECEIVE_RS232_NAME = -3;// 投幣機 RS232名稱
    public static final int SYS_PARAM_TTY_BILL_DISPENSE_RS232_NAME = -2;// 備用找鈔機 RS232名稱
    public static final int SYS_PARAM_TTY_BILL_RECEIVE_RS232_NAME = -1;// 備用收鈔機 RS232名稱

    public static final int SYS_PARAM_MCODE = 0;
    public static final int SYS_PARAM_ID_NUM = 1;
    public static final int SYS_PARAM_PAYMENT_MODE = 2;
    public static final int SYS_PARAM_RECEIPT_TITLE = 3;
    public static final int SYS_PARAM_TAX_ID_NUMBER = 4;
    public static final int SYS_PARAM_HOTEL_NAME = 5;
    public static final int SYS_PARAM_BUY_PHONE_NOTICE = 6;
    public static final int SYS_PARAM_BOOKING_NOTICE = 7;
    public static final int SYS_PARAM_PHONE_RATE = 8;
    public static final int SYS_PARAM_SIP_NUMBER = 9;
    public static final int SYS_PARAM_SIP_DOMAIN = 10;
    public static final int SYS_PARAM_SIP_PORT = 11;
    public static final int SYS_PARAM_SIP_PASSWORD = 12;
    public static final int SYS_PARAM_SIP_FRONT_DESK_NUMBER = 13;
    public static final int SYS_PARAM_ALLPAY_MERCHANT_ID = 14;
    public static final int SYS_PARAM_ALLPAY_APP_ID = 15;
    public static final int SYS_PARAM_CHECK_IN_TIME = 16;
    public static final int SYS_PARAM_BOOKING_END_TIME = 17;
    public static final int SYS_PARAM_NOW_CLOSE_DATE = 18;// 結帳日
    public static final int SYS_PARAM_NOW_CLOSE_DATE_TIME_MINS = 19;// 結帳時間

    public static final int SYS_PARAM_BILL_RECIVE_IP = 29;
    public static final int SYS_PARAM_COIN_RECIVE_IP = 30;
    public static final int SYS_PARAM_BACK_COIN_10_IP = 31;
    public static final int SYS_PARAM_BACK_COIN_50_IP = 32;
    public static final int SYS_PARAM_READER_RECEIVE_IP = 33;

    /* 2016-05-19 New */
    public static final int SYS_PARAM_CARD_VALID_TIME = 34;
    public static final int SYS_PARAM_CHECK_OUT_TIME = 35;

    public static final int SYS_PARAM_SIP_CALL_EVENT_ENABLE = 36;

    /* 2016-06-24 New */
    public static final int SYS_PARAM_ALLPAY_PLATFORM_ID = 37;
    public static final int SYS_PARAM_ALLPAY_IV = 38;
    public static final int SYS_PARAM_ALLPAY_KEY = 39;

    /* 2016-09-02 New */
    public static final int SYS_PARAM_AQWI_SERVER_IP = 50;
    public static final int SYS_PARAM_PAYMENT_TIMER = 51;// 付款時機
    public static final int SYS_PARAM_WALK_IN_INVOICE = 52;// WalkInCI需開發票
    public static final int SYS_PARAM_CHECK_IN_CODE_INVOICE = 53;// 訂房序號CI需開發票
    public static final int SYS_PARAM_ID_CARD_SCAN_TYPE = 55;
    public static final int SYS_PARAM_WFX_SCAN_IP = 56;

    public static final int SYS_PARAM_ISSUE_CARD_MODE = 57;
    public static final int SYS_PARAM_ISSUE_CARD_MODE_IP = 58;
    public static final int SYS_PARAM_ISSUE_CARD_MODE_PORT = 59;

    public static final int SYS_PARAM_WFE_SYS_CODE = 60;

    public static final int SYS_PARAM_RECEIVE_CARD_MODE = 61;
    public static final int SYS_PARAM_PASSPORT_SCAN_TYPE = 62;
    public static final int SYS_PARAM_ENABLE_WALK_IN = 63;

    /* 2017-01-04 New */
    public static final int SYS_PARAM_BRKFST_RESV_PRINT = 65;// 預約列印早餐卷
    public static final int SYS_PARAM_BRKFST_WALKIN_PRINT = 66;// WorkIn列印早餐卷
    public static final int SYS_PARAM_BRKFST_INFO_ZHTW = 67;// 早餐卷備註中文
    public static final int SYS_PARAM_BRKFST_INFO_EN = 68;// 早餐卷備註英文
    public static final int SYS_PARAM_BRKFST_PRINT_QTY = 69;// 早餐卷列印模式

    public static final int SYS_PARAM_BOOKING_NOTICE_EN = 70;//
    public static final int SYS_PARAM_SGC_CI_DATETIME = 71;
    public static final int SYS_PARAM_ENABLE_SCAN_ROC_VISA_CODE = 72;

    public static final int SYS_PARAM_CHECK_IN_DETAIL_INFO_ZH = 73;
    public static final int SYS_PARAM_CHECK_IN_DETAIL_INFO_EN = 74;

    public static final int SYS_PARAM_FOCAS_PAY_IP = 80;
    // public static final int SYS_PARAM_ENABLE_QRCODE_MODULE = 81;
    public static final int SYS_PARAM_ENABLE_POS_MODULE = 82;
    public static final int SYS_PARAM_ENABLE_CHECK_OUT_MODULE = 83;
    public static final int SYS_PARAM_SERVER_TYPE = 84;

    public static final int SYS_PARAM_ENABLE_WALKIN_EARLY_CI = 85;
    public static final int SYS_PARAM_ENABLE_SIP = 86;

    public static final int SYS_PARAM_CC_PAYMENT_TOOL_IP = 87;
    public static final int SYS_PARAM_CC_PAYMENT_TOOL_PORT = 88;

    public static final int SYS_PARAM_POS_SERVER_IP = 89;
    public static final int SYS_PARAM_CHECK_SEX_TYPE = 90;

    public static final int SYS_PARAM_CC_PAYMENT_LIMIT_3000 = 91;
    public static final int SYS_PARAM_ENABLE_MANUAL_SCAN = 92;
    public static final int SYS_PARAM_MANUAL_SCAN_PASSWORD = 93;
    public static final int SYS_PARAM_ENABLE_RESV_EARLY_CI = 94;

    public static final int SYS_PARAM_EARLY_LATE_INFO_ZH = 95;
    public static final int SYS_PARAM_EARLY_LATE_INFO_EN = 96;

    public static final int SYS_PARAM_ENABLE_MOBILE_KEY = 97;

    public static final int SYS_PARAM_SHOW_ALREADY_PAID_OFF_MONEY = 98;
    public static final int SYS_PARAM_ENABLE_REST = 99;

    public static final int SYS_PARAM_SCAN_ID_CARD_COUNTRY = 100;

    public static final int SYS_PARAM_STRIPE_PUBLIC_KEY = 101;//
    public static final int SYS_PARAM_HOTEL_CURRENCY = 102;//

    public static final int SYS_PARAM_ENABLE_PLAY_AUDIO = 103;

    public static final int SYS_PARAM_ENABLE_REST_SCAN_DATA = 127;
    public static final int SYS_PARAM_ENABLE_REST_INPUT_INFORMATION = 128;

    public static final int CONN_PARAM_VERSION = 1;
    public static final int READER_PARAM_VERSION = 2;
    public static final int GCARD_PARAM_VERSION = 3;
    public static final int PASS_ROOM_LIST_VERSION = 4;
    public static final int ROOM_PARAM_VERSION = 5;
    public static final int READER_LOG_VERSION = 6;
    public static final int ASSIGN_PARAM_VERSION = 7;
    public static final int PUBLIC_ROOM_VERSION = 8;
    public static final int USER_ACCOUNT_DATA_VERSION = 9;
    public static final int AQ_PRODUCT_PARAM_VERSION = 10;
    public static final int HOTEL_HALL_PARAM_VERSION = 11;
    public static final int HOTEL_HALL_KIOSK_LINK_VERSION = 12;
    public static final int HOTEL_HALL_SYS_PARAM_VERSION = 13;
    public static final int FLOOR_LINK_PHOTO_PARAM_VERSION = 14;
    public static final int ROOM_COORDINATE_FLOOR_PARAM_VERSION = 15;
    public static final int TICKET_PARAM_VERSION = 16;
    public static final int OPERA_RATE_CODE_DATA_VERSION = 17;
    public static final int OPERA_RV_KIOSK_RULE_VERSION = 18;
    public static final int FOLIO_PAYMENT_INVOICE_RULE_VERSION = 19;
    public static final int COUNTRY_CODE_CONVERT_LIST_VERSION = 20;
    public static final int CREDIT_AUTH_PAYMENT_RULE_VERSION = 21;

    public static final int IDENTIRY_NO_BLACK_LIST_VERSION = 22;
    public static final int ROOM_TYPE_UPGRADE_EXCEPTION_VERSION = 23;
    public static final int PMS_ROOM_TYPE_UPGRADE_VERSION = 24;
    public static final int PACKAGE_PAYMENT_CHECK_RULE_VERSION = 25;
    public static final int PMS_ALERT_BLOCK_VERSION = 26;
    public static final int VIP_MEMBER_GREET_INFO_PARAM_VERSION = 27;
    public static final int QRCODE_DYNAMIC_GENERATE_RULE_VERSION = 28;
    public static final int ROOM_ISSUE_EXCEPTION_LIST_VERSION = 29;

    public int ID;
    public int iValue1;
    public String sValue1;

    public SysParam() {

    }

    public SysParam(int id) {
        ID = id;
    }

    public static final String DEFAULT_KEY = "KIKIGRIEVERSONAS";

    public static String getLastCheckTime(Context ctxt, int table) {
        String key = ctxt.getString(R.string.pref_table_last_check_time)
                + table;
        return GPref.getPrefString(ctxt, key, R.string.pref_def_check_time);
    }

    public static void setLastCheckTime(Context ctxt, int table, String dt) {
        String key = ctxt.getString(R.string.pref_table_last_check_time)
                + table;
        GPref.putStr(ctxt, key, dt);
    }

    // AES加密
    public static String e_aes_pos(String data) throws Exception {
        String str1 = "SPOSORDERMEALAES";// key
        String block = "GRIEVERJACKYBOYD";// iv
        AlgorithmParameterSpec mAlgorithmParameterSpec = new IvParameterSpec(
                block.getBytes());
        SecretKeySpec mSecretKeySpec = new SecretKeySpec(str1.getBytes(), "AES");
        Cipher mCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        mCipher.init(Cipher.ENCRYPT_MODE, mSecretKeySpec,
                mAlgorithmParameterSpec);
        byte[] original = mCipher.doFinal(data.getBytes());
        return e64(original);
    }

    // AES解密
    public static String p_ase_pos(String data) throws Exception {
        if (data == null) {
            return null;
        }
        String str1 = "SPOSORDERMEALAES";// key
        String block = "GRIEVERJACKYBOYD";// iv
        AlgorithmParameterSpec mAlgorithmParameterSpec = new IvParameterSpec(
                block.getBytes());
        SecretKeySpec mSecretKeySpec = new SecretKeySpec(str1.getBytes(), "AES");
        Cipher mCipher = null;
        mCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        mCipher.init(Cipher.DECRYPT_MODE, mSecretKeySpec,
                mAlgorithmParameterSpec);
        byte[] original = mCipher.doFinal(p64(data));
        return new String(original);
    }

    // AES加密
    public static String e_aes_itw(String data) throws Exception {
        String str1 = "SAITAIWANBOOKING";// key
        String block = "SONASGRIEVERBOYD";// iv
        AlgorithmParameterSpec mAlgorithmParameterSpec = new IvParameterSpec(
                block.getBytes());
        SecretKeySpec mSecretKeySpec = new SecretKeySpec(str1.getBytes(), "AES");
        Cipher mCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        mCipher.init(Cipher.ENCRYPT_MODE, mSecretKeySpec,
                mAlgorithmParameterSpec);
        byte[] original = mCipher.doFinal(data.getBytes());
        return e64(original);
    }

    // AES解密
    public static String p_ase_itw(String data) throws Exception {
        if (data == null) {
            return null;
        }
        String str1 = "SAITAIWANBOOKING";// key
        String block = "SONASGRIEVERBOYD";// iv
        AlgorithmParameterSpec mAlgorithmParameterSpec = new IvParameterSpec(
                block.getBytes());
        SecretKeySpec mSecretKeySpec = new SecretKeySpec(str1.getBytes(), "AES");
        Cipher mCipher = null;
        mCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        mCipher.init(Cipher.DECRYPT_MODE, mSecretKeySpec,
                mAlgorithmParameterSpec);
        byte[] original = mCipher.doFinal(p64(data));
        return new String(original);
    }

    // AES加密
    public static String e_aes(String data) throws Exception {
        return e_aes(data, DEFAULT_KEY);
    }

    // AES解密
    public static String p_ase(String data) throws Exception {
        return p_ase(data, DEFAULT_KEY);
    }

    // Base64編碼
    public static String e64(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            // e.printStackTrace();
            return null;
        }
    }

    // Base64解碼
    public static byte[] p64(String str) {
        if (str == null) {
            return null;
        }
        try {
            return Base64.decode(str, Base64.NO_WRAP);
        } catch (Exception e) {
            // e.printStackTrace();
            return null;
        }
    }

    /**/
    public static String e_aes(String data, String key) throws Exception {
        return e_aes(data, key, "UTF-8");
    }

    // AES加密
    public static String e_aes(String data, String key, String encode)
            throws Exception {
        String a = "SONASGRIEVERBOYD";// iv
        return e_aes(data, a, key, encode);
    }

    public static String e_aes(String data, String iv, String key, String encode)
            throws Exception {
        AlgorithmParameterSpec mAlgorithmParameterSpec = new IvParameterSpec(
                iv.getBytes());
        SecretKeySpec mSecretKeySpec = new SecretKeySpec(key.getBytes(), "AES");
        Cipher mCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        mCipher.init(Cipher.ENCRYPT_MODE, mSecretKeySpec,
                mAlgorithmParameterSpec);
        byte[] original = mCipher.doFinal(data.getBytes(encode));
        // System.out.println(ReaderTools.ConvHex(original));
        // String TEXT = encoder(original);
        return e64(original);
    }

    // AES解密
    public static String p_ase(String data, String iv, String key, String encode)
            throws Exception {
        AlgorithmParameterSpec mAlgorithmParameterSpec = new IvParameterSpec(
                iv.getBytes());
        SecretKeySpec mSecretKeySpec = new SecretKeySpec(key.getBytes(), "AES");
        Cipher mCipher = null;
        mCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        mCipher.init(Cipher.DECRYPT_MODE, mSecretKeySpec,
                mAlgorithmParameterSpec);
        byte[] original = mCipher.doFinal(p64(data));
        return new String(original);
    }

    public static String p_ase(String data, String key, String encode)
            throws Exception {
        String iv = "SONASGRIEVERBOYD";// iv
        return p_ase(data, iv, key, encode);
    }

    public static String p_ase(String data, String key) throws Exception {
        return p_ase(data, key, "UTF-8");
    }

    public static String[] getZHAudioMode() {
        String[] list = new String[2];
        list[0] = "中文";
        list[1] = "粵語";
        return list;
    }

    public static String[] getStandbyModeList() {
        String[] list = new String[3];
        list[0] = "無";
        list[1] = "顯示有無空房";
        list[2] = "顯示歡迎畫面";
        return list;
    }

}
