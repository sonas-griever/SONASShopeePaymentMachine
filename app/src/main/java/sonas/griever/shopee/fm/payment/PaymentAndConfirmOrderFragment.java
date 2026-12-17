package sonas.griever.shopee.fm.payment;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.obj.ActionPackage;
import griever.app.tools.GDate;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.jcm.device.F53;
import sonas.griever.jcm.device.JCMID003;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.core.UploadIOTDataService;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.fm.search.ShowAlarmMaintainFragment;
import sonas.griever.shopee.listener.OnMoneyListener;
import sonas.griever.shopee.obj.param.KioskErrorRecord;
import sonas.griever.shopee.obj.param.ShopeeErrorRecord;
import sonas.griever.shopee.obj.param.ShopeeTransData;
import sonas.griever.shopee.obj.param.ShopeeTransDetail;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.DataStatusMark;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.soyal.standard.obj.DeviceEventCode;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.tool.HotelModuleTools;

public class PaymentAndConfirmOrderFragment extends DefFragment {

    private static final int TitleID = 309;
    private static final int CancelID = 310;
    private static final int NextID = 311;

    private TextView NameTV;
    private TextView LastMobileTV;
    private TextView InsertMemoTV;
    private TextView PackageAmountTV;
    private TextView TotalPaybleTV;
    private TextView WaitPayMoneyTV;
    private TextView AlreadyPayMoneyTV;
    private LinearLayout SVContentLayout;

    private TextView NextBTN;
    private TextView BackBTN;

    /**
     * 現金
     */
    //狀態
    public static final int STATUS_PAYMENT = 0;
    public static final int STATUS_BACK_COIN = 1;
    public static final int STATUS_WAIT_STOP = 2;

    private static final int ACTION_PAYMENT_OK = 0;
    private static final int ACTION_CANCEL = 1;

    private int NowPaymentStatus = STATUS_PAYMENT;
    private boolean IsBackCoin = false;
    private boolean IsBackCoin1 = false;
    private boolean IsBackCoin5 = false;
    private boolean IsBackCoin10 = false;
    private boolean IsBackCoin50 = false;
    private boolean IsBackBill = false;
    private boolean isAlreadyBackBill = false;
    private boolean IsMainBackBill = false;

    private boolean IsReceiveCoinEnd = false;
    private boolean IsReceiveBillEnd = false;
    private boolean IsMainReceiveBillEnd = false;

    private int[] F53CstAmounts = new int[4]; // 幣值
    private int[] F53CstType = new int[4];

    private int[] JCMCstAmounts = new int[4]; // 幣值
    private int[] JCMCstType = new int[4];

    public int TotalAboutToPay;
    public int AlreadyPaidMoney = 0;
    private int ChangeMoney = 0;
    private int AlreadyBackMoney = 0;

    /**
     * 找零向下遞補機制：
     * 某幣別/鈔箱本輪實際退出數量若小於要求退出數量，代表已無法再使用，標記為本次交易耗盡，
     * 之後每一輪重新計算都會跳過已耗盡的項目，改用更小的幣值繼續找零。
     */
    private static final int MAX_BACK_MONEY_RETRY_ROUND = 8;
    private int BackMoneyRetryRound = 0;

    private boolean IsOneCoinExhausted = false;
    private boolean IsFiveCoinExhausted = false;
    private boolean IsTenCoinExhausted = false;
    private boolean IsFiftyCoinExhausted = false;
    private boolean[] IsJCMCstExhausted = new boolean[4];
    private boolean[] IsF53CstExhausted = new boolean[4];

    // 本輪各幣別/鈔箱要求退出的數量，用來跟實際退出數量比對是否耗盡
    private int ReqCoin1Count = 0;
    private int ReqCoin5Count = 0;
    private int ReqCoin10Count = 0;
    private int ReqCoin50Count = 0;
    private int[] ReqJCMCstsCount = new int[4];
    private int[] ReqF53CstsCount = new int[4];

    public String MerchantTradeNo;

    private HotelModuleTools.MoneyStatus BillMoneyStatus = null;
    private HotelModuleTools.MoneyStatus MainBillMoneyStatus = null;
    private HotelModuleTools.MoneyStatus CoinMoneyStatus = null;

    private ReentrantLock dispenseLock = new ReentrantLock();
    private ReentrantLock depositLock = new ReentrantLock();

    private long TransStartTime;
    private ShopeeTransData mShopeeTransData;

    public PaymentAndConfirmOrderFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public PaymentAndConfirmOrderFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_f53_cst_type_settings, null);
            if (status_str != null) {
                JSONArray jary = new JSONArray(status_str);
                for (int i = 0; i < F53CstAmounts.length && i < jary.length(); i++) {
                    int t = jary.getInt(i);
                    F53CstType[i] = t;
                    F53CstAmounts[i] = F53.getCstAmount(t);
                }
            } else {
                F53CstType[0] = F53.CST_TYPE_TWD_100;
                F53CstType[1] = F53.CST_TYPE_TWD_500;
                F53CstAmounts[0] = 100;
                F53CstAmounts[1] = 500;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            String status_str = GPref.getPrefString(mContext, R.string.pref_jcm_cst_type_settings, null);
            if (status_str != null) {
                JSONArray jary = new JSONArray(status_str);
                for (int i = 0; i < JCMCstAmounts.length && i < jary.length(); i++) {
                    int t = jary.getInt(i);
                    JCMCstType[i] = t;
                    JCMCstAmounts[i] = F53.getCstAmount(t);
                }
            } else {
                JCMCstType[0] = F53.CST_TYPE_TWD_100;
                JCMCstType[1] = F53.CST_TYPE_TWD_100;
                JCMCstType[2] = F53.CST_TYPE_TWD_500;
                JCMCstType[3] = F53.CST_TYPE_TWD_500;
                JCMCstAmounts[0] = 100;
                JCMCstAmounts[1] = 100;
                JCMCstAmounts[2] = 500;
                JCMCstAmounts[3] = 500;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

//        AlreadyPaidMoney = 200;

        MainLayout = new RelativeLayout(getActivity());
        setComponent();
        SerialCoreManager.setOnMoneyListener(mOnMoneyListener);
        initValue();
//        initGoBackPage();
//        startNewIdleProgress();
    }

    @Override
    public String getOperationName() {
        return "請投入應繳金額";
    }

    public String getShowAlarmMsg() {
        boolean coin_receive_conn = SerialCoreManager.instance().DeviceCoinReceiveStatus.ConnectStatus;
//        boolean coin_back_conn = SerialCoreManager.instance().DeviceBackCoin1Status.ConnectStatus
//                && SerialCoreManager.instance().DeviceBackCoin5Status.ConnectStatus
//                && SerialCoreManager.instance().DeviceBackCoin10Status.ConnectStatus
//                && SerialCoreManager.instance().DeviceBackCoin50Status.ConnectStatus;
        boolean bill_receive_conn = SerialCoreManager.instance().DeviceBillReceiveStatus.ConnectStatus
                || SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus;
//        boolean bill_dispense_conn = SerialCoreManager.instance().DeviceBillDispenseStatus.ConnectStatus
//                && SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus;
        // 卡鈔或找零異常
        if (!bill_receive_conn) {
            return getLString("getBillMaintainMsg");
        } else if (!coin_receive_conn) {
            return getLString("getCoinMaintainMsg");
        }
        return null;
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        String alarm_msg = getShowAlarmMsg();
        if (alarm_msg != null) {
            LinearLayout AlarmLayout = new LinearLayout(getActivity());
            rparams = GView.getRLParam();
            rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
            rparams.setMargins(0, getTitleTop() - 100, 0, 0);
            AlarmLayout.setLayoutParams(rparams);
            AlarmLayout.setGravity(Gravity.CENTER_VERTICAL);
            AlarmLayout.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
            setBackground(AlarmLayout, getRadiusBackground(getDrawablePack().AlarmNoticeBGColor, 5));
            MainLayout.addView(AlarmLayout);

            ImageView alarm_tv = new ImageView(getActivity());
            lparams = GView.getLLParam();
            lparams.setMargins(GSet.Margin5, 0, GSet.Margin5, 0);
            alarm_tv.setLayoutParams(lparams);
            GSet.setViewSize(30, 30, alarm_tv);
            alarm_tv.setImageBitmap(getLDrawableO("alarm_mark"));
            AlarmLayout.addView(alarm_tv);

            TextView AlarmMsg_TV = new TextView(getActivity());
            lparams = GView.getLLParam();
            AlarmMsg_TV.setLayoutParams(lparams);
            AlarmMsg_TV.setTextColor(Color.WHITE);
            AlarmMsg_TV.setTextSize(GSet.getScaleFloat(BigSTitleSize));
            AlarmMsg_TV.setText(alarm_msg);
            AlarmMsg_TV.setGravity(Gravity.CENTER);
            setTextBold(AlarmMsg_TV);
            AlarmLayout.addView(AlarmMsg_TV);
        }


        // Title
        LinearLayout title_layout = new LinearLayout(getActivity());
//        title_layout.setId(TitleID);
        rparams = GView.getRLParam();
        rparams.width = -1;
        rparams.setMargins(GSet.Margin50, getTitleTop(), GSet.Margin50, 0);
        title_layout.setLayoutParams(rparams);
        title_layout.setOrientation(LinearLayout.VERTICAL);
        title_layout.setGravity(Gravity.CENTER);
        MainLayout.addView(title_layout);

        Title_TV = new TextView(getActivity());
        lparams = GView.getLLParam();
        Title_TV.setLayoutParams(lparams);
        Title_TV.setTextColor(getBigTitleTextColor());
        Title_TV.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        setTextBold(Title_TV);
        title_layout.addView(Title_TV);

        TextView title_tv = null;
        LinearLayout row_layout = null;

        // 手機末三碼
        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        lparams.width = GSet.getMargin(450);
        row_layout.setLayoutParams(lparams);
        title_layout.addView(row_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(Color.WHITE);
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getLast3DigitOfMobile"));
        title_tv.setPadding(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
        setBackground(title_tv, getLeftBorderBackground());
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setPadding(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
        setBackground(title_tv, getRightBorderBackground());
        row_layout.addView(title_tv);
        LastMobileTV = title_tv;

        // 取件人
        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        lparams.width = GSet.getMargin(450);
        row_layout.setLayoutParams(lparams);
        title_layout.addView(row_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(Color.WHITE);
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getOrderName"));
        title_tv.setPadding(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
        setBackground(title_tv, getLeftBorderBackground());
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setPadding(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
        setBackground(title_tv, getRightBorderBackground());
        row_layout.addView(title_tv);
        NameTV = title_tv;

        //
        initScrollView(title_layout);

        // 待繳金額
        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        lparams.width = GSet.getMargin(450);
        row_layout.setLayoutParams(lparams);
        row_layout.setGravity(Gravity.RIGHT);
        title_layout.addView(row_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getWaitPayMoney"));
        row_layout.addView(title_tv);

        WaitPayMoneyTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = GSet.getMargin(100);
        lparams.leftMargin = GSet.getMargin(10);
        WaitPayMoneyTV.setLayoutParams(lparams);
        WaitPayMoneyTV.setTextColor(getNormalTextColor());
        WaitPayMoneyTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        WaitPayMoneyTV.setGravity(Gravity.RIGHT);
        WaitPayMoneyTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        setBackground(WaitPayMoneyTV, getRadiusBackground(0XFFFFE6C8));
        row_layout.addView(WaitPayMoneyTV);

        // 待繳金額
        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        lparams.width = GSet.getMargin(450);
        row_layout.setLayoutParams(lparams);
        row_layout.setGravity(Gravity.RIGHT);
        title_layout.addView(row_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getAlreadyPayMoney"));
        row_layout.addView(title_tv);

        AlreadyPayMoneyTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = GSet.getMargin(100);
        lparams.leftMargin = GSet.getMargin(10);
        AlreadyPayMoneyTV.setLayoutParams(lparams);
        AlreadyPayMoneyTV.setTextColor(getNormalTextColor());
        AlreadyPayMoneyTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        AlreadyPayMoneyTV.setGravity(Gravity.RIGHT);
        AlreadyPayMoneyTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        setBackground(AlreadyPayMoneyTV, getRadiusBackground(0XFFF0F0F0));
        row_layout.addView(AlreadyPayMoneyTV);

        //
        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        lparams.width = GSet.getMargin(450);
        row_layout.setLayoutParams(lparams);
        row_layout.setGravity(Gravity.RIGHT);
        title_layout.addView(row_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getDrawablePack().TipTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(S2SmallTitleSize));
        row_layout.addView(title_tv);
        InsertMemoTV = title_tv;

        // 確認
        LinearLayout bottom_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        bottom_layout.setLayoutParams(rparams);
        bottom_layout.setOrientation(LinearLayout.HORIZONTAL);
        bottom_layout.setGravity(Gravity.CENTER_VERTICAL);
        bottom_layout.setPadding(GSet.Margin10, 0, GSet.Margin50, GSet.Margin30);
        MainLayout.addView(bottom_layout);

        TextView NextTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        NextTV.setLayoutParams(lparams);
        NextTV.setGravity(Gravity.CENTER);
        NextTV.setTextColor(getDrawablePack().DefNextBtnTextColor);
        setBackground(NextTV, getDefNextBtnBGDrawable());
        NextTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        NextTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        NextTV.setText(getNextArrowLS("getConfirm"));
        NextTV.setOnClickListener(onClickListener);
        NextTV.setId(NextID);
        bottom_layout.addView(NextTV);
        NextBTN = NextTV;

        // 回首頁
        bottom_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottom_layout.setLayoutParams(rparams);
        bottom_layout.setOrientation(LinearLayout.HORIZONTAL);
        bottom_layout.setGravity(Gravity.CENTER);
        bottom_layout.setPadding(GSet.Margin50, 0, GSet.Margin10, GSet.Margin30);
        MainLayout.addView(bottom_layout);

        TextView BackTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        BackTV.setLayoutParams(lparams);
        BackTV.setGravity(Gravity.CENTER);
        BackTV.setTextColor(getDrawablePack().DefBackBtnTextColor);
        setBackground(BackTV, getDefBackBtnBGDrawable());
        BackTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        BackTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        BackTV.setText(getBackArrowLS("getCancelPay"));
        BackTV.setId(CancelID);
        BackTV.setOnClickListener(onClickListener);
        bottom_layout.addView(BackTV);
        BackBTN = BackTV;

    }

    private View.OnClickListener onClickListener = new OnClickListener() {
        @Override
        public void onClick(View view) {
            switch (view.getId()) {
                case CancelID:
                    showConfirmDialog();
//                    MainActivity.popBack();
                    break;
                case NextID:
                    processRequest();
//                    goNext();
//                    showErrorMsgDialog(getLString("getBillAmountNotEnough"), getLString("getBillModuleErrorNeedCancel"), "getConfirm", null);
                    break;
            }
        }
    };

    private void goNext(ShopeeTools.ShopeeComplete obj) {
        ExtraParamHM.put(SysParam.ShopeeComplete, obj);
        MainActivity.popBack();
        FinishOrderFragment fm = new FinishOrderFragment(getActivity());
        fm.setIsPayment(TotalAboutToPay > 0);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, FinishOrderFragment.class);
    }

    private void goShowAlarmMaintain(String title, String msg) {
        MainActivity.popBack();
        ShowAlarmMaintainFragment fm = new ShowAlarmMaintainFragment(getActivity());
        fm.setShowMsg(title, msg);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, ShowAlarmMaintainFragment.class);
    }

    private void initScrollView(LinearLayout layout) {
        LinearLayout.LayoutParams lparams;
        RelativeLayout.LayoutParams rparams;

        LinearLayout block_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        lparams.width = GSet.getMargin(450);
//        lparams.height = GSet.getMargin(550);
        block_layout.setLayoutParams(lparams);
        block_layout.setPadding(GSet.Margin20, GSet.Margin20, GSet.Margin20, GSet.Margin20);
        block_layout.setBackground(getBlockBorderBackground());
        block_layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(block_layout);

        RelativeLayout row_layout = new RelativeLayout(getActivity());
        lparams = GView.getLLParam();
        row_layout.setLayoutParams(lparams);
        block_layout.addView(row_layout);

        TextView title_tv = null;

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getPackageNumber"));
        title_tv.setPadding(GSet.Margin20, 0, 0, 0);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getPayableMoney"));
        title_tv.setPadding(0, 0, GSet.Margin20, 0);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        LinearLayout line_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.height = GSet.getMargin(2);
        lparams.topMargin = GSet.Margin10;
        lparams.bottomMargin = GSet.Margin10;
        line_layout.setLayoutParams(lparams);
        line_layout.setBackgroundColor(getBigTitleTextColor());
        line_layout.setGravity(Gravity.CENTER);
        block_layout.addView(line_layout);

        ScrollView sv = new ScrollView(getActivity());
        lparams = GView.getLLParam();
        lparams.height = GSet.getMargin(350);
        sv.setLayoutParams(lparams);
        block_layout.addView(sv);

        SVContentLayout = new LinearLayout(getActivity());
        SVContentLayout.setOrientation(LinearLayout.VERTICAL);
        sv.addView(SVContentLayout);

        line_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.height = GSet.getMargin(2);
        lparams.topMargin = GSet.Margin10;
        lparams.bottomMargin = GSet.Margin10;
        line_layout.setLayoutParams(lparams);
        line_layout.setBackgroundColor(getBigTitleTextColor());
        line_layout.setGravity(Gravity.CENTER);
        block_layout.addView(line_layout);

        // 底層
        RelativeLayout bottom_layout = new RelativeLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        bottom_layout.setLayoutParams(lparams);
        block_layout.addView(bottom_layout);

        LinearLayout bottom_left_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        bottom_left_layout.setLayoutParams(rparams);
        bottom_layout.addView(bottom_left_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getTotalPackageAmount"));
        title_tv.setPadding(GSet.Margin20, 0, 0, 0);
        bottom_left_layout.addView(title_tv);

        PackageAmountTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        PackageAmountTV.setLayoutParams(lparams);
        PackageAmountTV.setTextColor(getNormalTextColor());
        PackageAmountTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        PackageAmountTV.setPadding(GSet.Margin20, 0, 0, 0);
        bottom_left_layout.addView(PackageAmountTV);

        LinearLayout bottom_right_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        bottom_right_layout.setLayoutParams(rparams);
        bottom_layout.addView(bottom_right_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getaPaybleTotal"));
        title_tv.setPadding(GSet.Margin50, 0, 0, 0);
        bottom_right_layout.addView(title_tv);

        TotalPaybleTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        TotalPaybleTV.setLayoutParams(lparams);
        TotalPaybleTV.setTextColor(getNormalTextColor());
        TotalPaybleTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        TotalPaybleTV.setPadding(GSet.Margin20, 0, 0, 0);
        bottom_right_layout.addView(TotalPaybleTV);

    }

    private void initValue() {

        TransStartTime = System.currentTimeMillis();
        MerchantTradeNo = ICheckApplication.getMerchantTradeNo();
        ShopeeTools.ShopeeBooking o = getExParam(SysParam.ShopeeBooking, ShopeeTools.ShopeeBooking.class);
//        TotalAboutToPay = 300;
//        PackageAmountTV.setText("7");
        TotalAboutToPay = Integer.parseInt(o.total_amount);
        PackageAmountTV.setText(String.valueOf(o.order_count));
        TotalPaybleTV.setText("$" + getMoneyString(TotalAboutToPay));
        refreshShowMoney();

        NameTV.setText(o.recipient_name);
        LastMobileTV.setText(o.recipient_phone.substring(o.recipient_phone.length() - 3));

//        View[] vs = getPackageRow();
//        ((TextView) vs[1]).setText("SPXcellA001");
//        ((TextView) vs[2]).setText("$618");
//        SVContentLayout.addView(vs[0]);

        for (ShopeeTools.ShopeeDetail t_o : o.DetailList) {
            View[] vs = getPackageRow();
            ((TextView) vs[1]).setText(t_o.shipment_id);
            ((TextView) vs[2]).setText("$" + getMoneyString(t_o.fee_amount));
            SVContentLayout.addView(vs[0]);
        }

        if (TotalAboutToPay > 0) {
            if (isNeedEnableBackupReceiver()) {
                IsMainReceiveBillEnd = true;
                SerialCoreManager.instance().setBackupMoneyStatus(SerialCoreManager.MONEY_STATUS_RECEIVE_MONEY);
            } else {
                IsReceiveBillEnd = true;
                SerialCoreManager.instance().setMoneyStatus(SerialCoreManager.MONEY_STATUS_RECEIVE_MONEY);
            }
            Title_TV.setText(getLString("getInsertMoney"));
            InsertMemoTV.setText("已投入金額達應繳金額即會自動完成繳費");
            NextBTN.setVisibility(View.GONE);

            ShopeeTransData o_data = new ShopeeTransData();
            o_data.TransNo = MerchantTradeNo;
            o_data.TransStartDT = GDate.GetDateTime();
            o_data.TransStatus = ShopeeTransData.TRANS_STATUS_CREATE;
            o_data.SettleNo = ICheckApplication.Param_SettleAccountNo;
            o_data.ShopeeShipmentNo = o.outbound_task_id;
            o_data.PaymentType = ShopeeTransData.PAYMENT_TYPE_CASH;
            o_data.DataStatus = DataStatusMark.NEW;
            o_data.ID = ICheckApplication.getMainDB().insertShopeeTransData(o_data);
            UploadIOTDataService.CheckDataNow();

            mShopeeTransData = o_data;
        } else {
            Title_TV.setText(getLString("getConfirmOrder"));
            BackBTN.setText(getBackArrowLS("getHome"));
        }


    }

    public boolean isMainBillModuleNormal() {
        try {
            String s_str = SerialCoreManager.instance().DeviceMainBillModuleStatus.OtherStatus1;
            System.out.println("檢查目前主收鈔狀態:" + s_str);
            byte status = (byte) Integer.parseInt(s_str, 16);
            switch (status) {
                case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
                case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
                    return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isNeedEnableBackupReceiver() {
        try {
            if (isMainBillModuleNormal()) {
                if (!PatchManager.isMainBillFull(mContext)) {
                    return false;
                }
            }
//            String s_str = SerialCoreManager.instance().DeviceMainBillModuleStatus.OtherStatus1;
//            System.out.println("檢查是否啟用備用收鈔 目前主收鈔狀態:" + s_str);
//            byte status = (byte) Integer.parseInt(s_str, 16);
//            switch (status) {
//                case JCMID003.RES_CMD_POWER_UP:
//                case JCMID003.RES_CMD_POWER_UP_BILL_IN_ACCEPTOR:
//                case JCMID003.RES_CMD_POWER_UP_BILL_IN_STACKER:
//                case JCMID003.RES_CMD_ACCEPTOR_ENABLE:
//                case JCMID003.RES_CMD_VEND_VALID:
//                case JCMID003.RES_CMD_ACCEPTOR_DISABLE:
//                    if (!PatchManager.isMainBillFull(mContext)) {
//                        return false;
//                    }
//                    break;
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    public void refreshShowMoney() {
        int wait_pay = TotalAboutToPay - AlreadyPaidMoney;
        if (wait_pay < 0) {
            wait_pay = 0;
        }
        WaitPayMoneyTV.setText("$" + getMoneyString(wait_pay));
        AlreadyPayMoneyTV.setText("$" + getMoneyString(AlreadyPaidMoney));
    }

    private void refresh() {
        // newPaymentLog(money, 0);
        try {
            depositLock.lock();
            int money = 0;
            StringBuilder log_sb = new StringBuilder();
            StringBuilder sb = new StringBuilder();
            sb.append("PaymentMission refresh ");
            if (BillMoneyStatus != null) {
                money += BillMoneyStatus.TotalMoney;
                sb.append("鈔票:" + BillMoneyStatus.TotalMoney + " ");
                log_sb.append(" 鈔票:" + BillMoneyStatus.getBillStr());
            }
            if (MainBillMoneyStatus != null) {
                money += MainBillMoneyStatus.TotalMoney;
                sb.append("主鈔票:" + MainBillMoneyStatus.TotalMoney + " ");
                log_sb.append(" 主鈔票:" + MainBillMoneyStatus.getBillStr());
            }
            if (CoinMoneyStatus != null) {
                money += CoinMoneyStatus.TotalMoney;
                sb.append("硬幣:" + CoinMoneyStatus.TotalMoney + " ");
                log_sb.append(" 硬幣:" + CoinMoneyStatus.getCoinStr());
            }
            AlreadyPaidMoney = money;
            sb.append("加總:" + AlreadyPaidMoney + " ");
            System.out.println(sb.toString());
            try {
                BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 收入中" + log_sb.toString() + " 收入總金額:" + AlreadyPaidMoney);
            } catch (Exception e) {
                e.printStackTrace();
            }
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    refreshShowMoney();
                }
            });
            checkPayment();
        } finally {
            depositLock.unlock();
        }
    }

    private void checkPayment() {
        try {
            depositLock.lock();
            if (AlreadyPaidMoney >= TotalAboutToPay) {
                waitReceiveEnd();
            }
        } finally {
            depositLock.unlock();
        }
    }

    public void setCancel() {
        try {
            depositLock.lock();
            waitReceiveEnd();
        } finally {
            depositLock.unlock();
        }
    }

    boolean isSendReceiveEnd;

    public void waitReceiveEnd() {
        if (isSendReceiveEnd) return;
        try {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    BackBTN.setVisibility(View.GONE);
                }
            });
            BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 準備停止收幣收鈔");
        } catch (Exception e) {
            e.printStackTrace();
        }
        isSendReceiveEnd = true;
        SerialCoreManager.instance().setMoneyStatus(SerialCoreManager.MONEY_STATUS_NORMAL);
        SerialCoreManager.instance().setBackupMoneyStatus(SerialCoreManager.MONEY_STATUS_NORMAL);
    }

    private synchronized void checkReceiveEnd() {
        System.out.println("checkReceiveEnd");
        if (IsMainReceiveBillEnd && IsReceiveBillEnd && IsReceiveCoinEnd) {
            System.out.println("checkReceiveEnd next");
            if (AlreadyPaidMoney > 0) {// 有收錢
                System.out.println("有收錢");
                NowPaymentStatus = STATUS_BACK_COIN;
                countReceiveMoney();
                if (AlreadyPaidMoney >= TotalAboutToPay) {// 全付款
                    ChangeMoney = AlreadyPaidMoney - TotalAboutToPay;
                    if (ChangeMoney > 0) {// 需退幣
                        try {
                            BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 應付:" + TotalAboutToPay + " 已付:" + AlreadyPaidMoney + " 準備找零:" + ChangeMoney);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        System.out.println("全付款需退幣");
                        payOut(ChangeMoney, ACTION_PAYMENT_OK);
                    } else {// 全付款
                        // ShopeeTransData完成
                        finishShopeeTransData(ShopeeTransData.TRANS_STATUS_PAID);
                        System.out.println("全付款");
                        //任務完畢-有收款
                        finishPaymentNext(true);
                    }
                } else { //沒收齊為取消,需退款
                    try {
                        BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 準備退款:" + AlreadyPaidMoney);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    System.out.println("沒收齊為取消,需退款");
                    backCoin(ACTION_CANCEL);
                }
            } else {// 沒收錢
                // ShopeeTransData完成
                finishShopeeTransData(ShopeeTransData.TRANS_STATUS_CANCEL, false);
                System.out.println("沒收錢");
                //任務完畢-無收款
                finishPaymentNext(false);
            }
        }
    }

    private void finishShopeeTransData(int status) {
        finishShopeeTransData(status, true);
    }

    private void finishShopeeTransData(int status, boolean save_detail) {
        mShopeeTransData.TransEndDT = GDate.GetDateTime();
        mShopeeTransData.TransUseTime = String.valueOf(System.currentTimeMillis() - TransStartTime);
        mShopeeTransData.TransStatus = status;
        mShopeeTransData.countTotal();
        ICheckApplication.getMainDB().updateShopeeTransData(mShopeeTransData);

        if (save_detail) {
            try {
                ShopeeTools.ShopeeBooking o = getExParam(SysParam.ShopeeBooking, ShopeeTools.ShopeeBooking.class);
                for (ShopeeTools.ShopeeDetail t_o : o.DetailList) {
                    ShopeeTransDetail o2 = new ShopeeTransDetail();
                    o2.TransNo = mShopeeTransData.TransNo;
                    o2.TransStartDT = mShopeeTransData.TransStartDT;
                    o2.TransEndDT = mShopeeTransData.TransEndDT;
                    o2.TransStatus = mShopeeTransData.TransStatus;
                    o2.SettleNo = mShopeeTransData.SettleNo;
                    o2.ShopeeShipmentNo = mShopeeTransData.ShopeeShipmentNo;
                    o2.ShopeeBookingNo = t_o.shipment_id;
                    try {
                        o2.BookingAmount = Integer.parseInt(t_o.fee_amount);
                    } catch (Exception e) {
                    }
                    ICheckApplication.getMainDB().insertShopeeTransDetail(o2);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        UploadIOTDataService.CheckDataNow();
    }


    // 付款完成
    private void finishPaymentNext(boolean pay) {
        SerialCoreManager.removeOnMoneyListener();
        if (pay) {
            processRequest();
        } else {
            MainActivity.popBack();
        }
    }

    /**
     * 退幣
     */
    private void backCoin(int action) {
        System.out.println("backCoin action " + action);
        NowPaymentStatus = STATUS_BACK_COIN;
        ChangeMoney = AlreadyPaidMoney;
        payOut(ChangeMoney, action);
    }

    /**
     * 計算
     */
    private void countReceiveMoney() {
        try {
            System.out.println("countReceiveMoney");
//            CashAccountData cash_account_obj = null;
            if (BillMoneyStatus != null && BillMoneyStatus.TotalMoney > 0) {
//                cash_account_obj = mBillDepositAccountData;
//                cash_account_obj.OrderNo = BookingNo;
//                cash_account_obj.RoomNo = "";
//                cash_account_obj.TransDatetime = GDate.GetDateTime();
//                cash_account_obj.TransType = CashAccountData.TYPE_RECEIVE_BILL;
//                cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
//                cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
//                cash_account_obj.Price = BillMoneyStatus.TotalMoney;
//                cash_account_obj.PaymentTimer = PaymentTimer;
                StringBuilder sb = new StringBuilder();
                sb.append("Receive BackupBill:\n");
                if (BillMoneyStatus.Bill_100_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_100, BillMoneyStatus.Bill_100_Count);
                    sb.append("Bill 100:");
                    sb.append(BillMoneyStatus.Bill_100_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_100 += BillMoneyStatus.Bill_100_Count;
                    mShopeeTransData.ReceiveBill100 += BillMoneyStatus.Bill_100_Count;
                }
                if (BillMoneyStatus.Bill_200_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_200, BillMoneyStatus.Bill_200_Count);
                    sb.append("Bill 200:");
                    sb.append(BillMoneyStatus.Bill_200_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_200 += BillMoneyStatus.Bill_200_Count;
                }
                if (BillMoneyStatus.Bill_500_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_500, BillMoneyStatus.Bill_500_Count);
                    sb.append("Bill 500:");
                    sb.append(BillMoneyStatus.Bill_500_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_500 += BillMoneyStatus.Bill_500_Count;
                    mShopeeTransData.ReceiveBill500 += BillMoneyStatus.Bill_500_Count;
                }
                if (BillMoneyStatus.Bill_1000_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_1000, BillMoneyStatus.Bill_1000_Count);
                    sb.append("Bill 1000:");
                    sb.append(BillMoneyStatus.Bill_1000_Count);
                    sb.append("\n");
                    mShopeeTransData.ReceiveBill1000 += BillMoneyStatus.Bill_1000_Count;
//                    cash_account_obj.Bill_1000 += BillMoneyStatus.Bill_1000_Count;
                }
                if (BillMoneyStatus.Bill_2000_Count > 0) {
                    PatchManager.addPatch(mContext, PatchManager.DEVICE_BILL_2000, BillMoneyStatus.Bill_2000_Count);
                    sb.append("Bill 2000:");
                    sb.append(BillMoneyStatus.Bill_2000_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_2000 += BillMoneyStatus.Bill_2000_Count;
                }


                try {
                    sb.append("Total:" + BillMoneyStatus.TotalMoney);
                    BaseFragment.saveICheckLog(sb.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                System.out.println("NewCashAccountLogRunnable");

                try {
//                    ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (MainBillMoneyStatus != null && MainBillMoneyStatus.TotalMoney > 0) {
//                cash_account_obj = mBillDepositAccountData;
//                cash_account_obj.OrderNo = BookingNo;
//                cash_account_obj.RoomNo = "";
//                cash_account_obj.TransDatetime = GDate.GetDateTime();
//                cash_account_obj.TransType = CashAccountData.TYPE_RECEIVE_BILL;
//                cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
//                cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
//                cash_account_obj.Price = BillMoneyStatus.TotalMoney;
//                cash_account_obj.PaymentTimer = PaymentTimer;
                StringBuilder sb = new StringBuilder();
                sb.append("Receive MainBill:\n");
                if (MainBillMoneyStatus.Bill_100_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_MAIN_BILL_100, MainBillMoneyStatus.Bill_100_Count);
                    sb.append("Bill 100:");
                    sb.append(MainBillMoneyStatus.Bill_100_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_100 += BillMoneyStatus.Bill_100_Count;
                    mShopeeTransData.ReceiveBill100 += MainBillMoneyStatus.Bill_100_Count;
                }
                if (MainBillMoneyStatus.Bill_200_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_200, MainBillMoneyStatus.Bill_200_Count);
                    sb.append("Bill 200:");
                    sb.append(MainBillMoneyStatus.Bill_200_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_200 += BillMoneyStatus.Bill_200_Count;
                }
                if (MainBillMoneyStatus.Bill_500_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_MAIN_BILL_500, MainBillMoneyStatus.Bill_500_Count);
                    sb.append("Bill 500:");
                    sb.append(MainBillMoneyStatus.Bill_500_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_500 += BillMoneyStatus.Bill_500_Count;
                    mShopeeTransData.ReceiveBill500 += MainBillMoneyStatus.Bill_500_Count;
                }
                if (MainBillMoneyStatus.Bill_1000_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_MAIN_BILL_1000, MainBillMoneyStatus.Bill_1000_Count);
                    sb.append("Bill 1000:");
                    sb.append(MainBillMoneyStatus.Bill_1000_Count);
                    sb.append("\n");
                    mShopeeTransData.ReceiveBill1000 += MainBillMoneyStatus.Bill_1000_Count;
//                    cash_account_obj.Bill_1000 += BillMoneyStatus.Bill_1000_Count;
                }
                if (MainBillMoneyStatus.Bill_2000_Count > 0) {
                    PatchManager.addPatch(mContext, PatchManager.DEVICE_BILL_2000, MainBillMoneyStatus.Bill_2000_Count);
                    sb.append("Bill 2000:");
                    sb.append(MainBillMoneyStatus.Bill_2000_Count);
                    sb.append("\n");
//                    cash_account_obj.Bill_2000 += BillMoneyStatus.Bill_2000_Count;
                }

                if (MainBillMoneyStatus.Cst1_Collection_Count > 0) {
                    sb.append("Cst1 Bill 100:");
                    sb.append(MainBillMoneyStatus.Cst1_Collection_Count);
                    sb.append("\n");
                    mShopeeTransData.ReceiveBill100 += MainBillMoneyStatus.Cst1_Collection_Count;
                }

                if (MainBillMoneyStatus.Cst2_Collection_Count > 0) {
                    sb.append("Cst2 Bill 100:");
                    sb.append(MainBillMoneyStatus.Cst2_Collection_Count);
                    sb.append("\n");
                    mShopeeTransData.ReceiveBill100 += MainBillMoneyStatus.Cst2_Collection_Count;
                }

                if (MainBillMoneyStatus.Cst3_Collection_Count > 0) {
                    sb.append("Cst3 Bill 500:");
                    sb.append(MainBillMoneyStatus.Cst3_Collection_Count);
                    sb.append("\n");
                    mShopeeTransData.ReceiveBill500 += MainBillMoneyStatus.Cst3_Collection_Count;
                }

                if (MainBillMoneyStatus.Cst4_Collection_Count > 0) {
                    sb.append("Cst4 Bill 500:");
                    sb.append(MainBillMoneyStatus.Cst4_Collection_Count);
                    sb.append("\n");
                    mShopeeTransData.ReceiveBill500 += MainBillMoneyStatus.Cst4_Collection_Count;
                }

                try {
                    sb.append("Total:" + MainBillMoneyStatus.TotalMoney);
                    BaseFragment.saveICheckLog(sb.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                System.out.println("NewCashAccountLogRunnable");

                try {
//                    ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


            if (CoinMoneyStatus != null && CoinMoneyStatus.TotalMoney > 0) {
//                cash_account_obj = mCoinDepositAccountData;
//                cash_account_obj.OrderNo = BookingNo;
//                cash_account_obj.RoomNo = "";
//                cash_account_obj.TransDatetime = GDate.GetDateTime();
//                cash_account_obj.TransType = CashAccountData.TYPE_RECEIVE_COIN;
//                cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
//                cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
//                cash_account_obj.Price = CoinMoneyStatus.TotalMoney;
//                cash_account_obj.PaymentTimer = PaymentTimer;
                StringBuilder sb = new StringBuilder();
                sb.append("Receive:\n");
                if (CoinMoneyStatus.Coin_1_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_ONE_COIN, CoinMoneyStatus.Coin_1_Count);
                    sb.append("Coin 1:");
                    sb.append(CoinMoneyStatus.Coin_1_Count);
                    sb.append("\n");
//                    cash_account_obj.Coin_1 += CoinMoneyStatus.Coin_1_Count;
                    mShopeeTransData.ReceiveCoin1 += CoinMoneyStatus.Coin_1_Count;
                }
                if (CoinMoneyStatus.Coin_5_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, CoinMoneyStatus.Coin_5_Count);
                    sb.append("Coin 5:");
                    sb.append(CoinMoneyStatus.Coin_5_Count);
                    sb.append("\n");
//                    cash_account_obj.Coin_5 += CoinMoneyStatus.Coin_5_Count;
                    mShopeeTransData.ReceiveCoin5 += CoinMoneyStatus.Coin_5_Count;
                }
                if (CoinMoneyStatus.Coin_10_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_TEN_COIN, CoinMoneyStatus.Coin_10_Count);
                    sb.append("Coin 10:");
                    sb.append(CoinMoneyStatus.Coin_10_Count);
                    sb.append("\n");
//                    cash_account_obj.Coin_10 += CoinMoneyStatus.Coin_10_Count;
                    mShopeeTransData.ReceiveCoin10 += CoinMoneyStatus.Coin_10_Count;
                }
                if (CoinMoneyStatus.Coin_50_Count > 0) {
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, CoinMoneyStatus.Coin_50_Count);
                    sb.append("Coin 50:");
                    sb.append(CoinMoneyStatus.Coin_50_Count);
                    sb.append("\n");
//                    cash_account_obj.Coin_50 += CoinMoneyStatus.Coin_50_Count;
                    mShopeeTransData.ReceiveCoin50 += CoinMoneyStatus.Coin_50_Count;
                }

                if (CoinMoneyStatus.mCRFStatus != null) {
//                    cash_account_obj.Hopper1 = CoinMoneyStatus.mCRFStatus.DepositACount;
//                    cash_account_obj.Hopper2 = CoinMoneyStatus.mCRFStatus.DepositBCount;
//                    cash_account_obj.Hopper3 = CoinMoneyStatus.mCRFStatus.DepositCCount;
//                    cash_account_obj.Hopper4 = CoinMoneyStatus.mCRFStatus.DepositDCount;
//                    cash_account_obj.Hopper5 = CoinMoneyStatus.mCRFStatus.DepositECount;
//                    cash_account_obj.Hopper6 = CoinMoneyStatus.mCRFStatus.DepositFCount;
//                    cash_account_obj.Hopper7 = CoinMoneyStatus.mCRFStatus.DepositGCount;
//                    cash_account_obj.Hopper8 = CoinMoneyStatus.mCRFStatus.DepositHCount;
                }

                try {
                    sb.append("Total:" + CoinMoneyStatus.TotalMoney);
                    BaseFragment.saveICheckLog(sb.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                System.out.println("NewCashAccountLogRunnable");

                try {
//                    ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int checkEnoughMoney(int stock, int need_payout) {
        if (stock >= need_payout) {
            return need_payout;
        }
        return stock;
    }

    private void payOut(int total_money, int action) {

        ExtraParamHM.put(SysParam.ChangeMoney, total_money);

        // 每次全新的找零任務(付款找零/取消退款)都重新開始累計與耗盡標記
        AlreadyBackMoney = 0;
        BackMoneyRetryRound = 0;
        IsOneCoinExhausted = false;
        IsFiveCoinExhausted = false;
        IsTenCoinExhausted = false;
        IsFiftyCoinExhausted = false;
        IsJCMCstExhausted = new boolean[4];
        IsF53CstExhausted = new boolean[4];

        startDispenseRound(total_money, action);

    }

    private int[] readF53CstsReserve() {
        int[] f53_csts_reserve = new int[4];
        try {
            f53_csts_reserve[0] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_bill_dispense_cassette_1_count, "0"));
            f53_csts_reserve[1] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_bill_dispense_cassette_2_count, "0"));
            f53_csts_reserve[2] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_bill_dispense_cassette_3_count, "0"));
            f53_csts_reserve[3] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_bill_dispense_cassette_4_count, "0"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        for (int i = 0; i < 4; i++) {
            if (IsF53CstExhausted[i]) {
                f53_csts_reserve[i] = 0;
            }
        }
        return f53_csts_reserve;
    }

    private int[] readJCMCstsReserve() {
        int[] jcm_csts_reserve = new int[4];
        try {
            jcm_csts_reserve[0] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_main_bill_dispense_cassette_1_count, "0"));
            jcm_csts_reserve[1] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_main_bill_dispense_cassette_2_count, "0"));
            jcm_csts_reserve[2] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_main_bill_dispense_cassette_3_count, "0"));
            jcm_csts_reserve[3] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_main_bill_dispense_cassette_4_count, "0"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        for (int i = 0; i < 4; i++) {
            if (IsJCMCstExhausted[i]) {
                jcm_csts_reserve[i] = 0;
            }
        }
        return jcm_csts_reserve;
    }

    private int[] readCoinsReserve() {
        int[] coins_reserve = new int[4];
        try {
            coins_reserve[0] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_one_coin_count, "0"));
            coins_reserve[1] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_five_coin_count, "0"));
            coins_reserve[2] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_ten_coin_count, "0"));
            coins_reserve[3] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
                    R.string.pref_fifty_coin_count, "0"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (IsFiveCoinExhausted) {
            coins_reserve[1] = 0;
        }
        if (IsTenCoinExhausted) {
            coins_reserve[2] = 0;
        }
        if (IsFiftyCoinExhausted) {
            coins_reserve[3] = 0;
        }
        return coins_reserve;
    }

    /**
     * 找零其中一輪：以「尚未耗盡」的鈔箱/硬幣重新計算並送出退出動作。
     * 主找鈔機優先退出，退不夠的餘額交給備用找鈔機，備用找鈔機還是不夠的餘額再交給硬幣，
     * 硬幣則由大到小(50、10、5、1)依序退出。
     * 若這一輪已經沒有任何幣別/鈔箱可用來湊出剩餘金額，直接判定找零失敗。
     */
    private void startDispenseRound(int need_money, final int action) {

        if (need_money <= 0) {
            return;
        }

        int coin_money = (need_money % 100);
        int bill_money = need_money - coin_money;

        int[] f53_csts_reserve = readF53CstsReserve();
        int[] jcm_csts_reserve = readJCMCstsReserve();
        int[] coins_reserve = readCoinsReserve();

        F53.F53DispenseCount bill_disp_obj = null;
        F53.F53DispenseCount bill_jcm_disp_obj = null;

        if (bill_money > 0 && isMainBillModuleNormal()) { // 主鈔模組狀態正常才檢查退鈔數量
            try {
                bill_jcm_disp_obj = F53.CountPayment(bill_money, JCMCstType, jcm_csts_reserve);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (bill_jcm_disp_obj != null && bill_jcm_disp_obj.isHaveCount) { // 主鈔機能退多少就先退多少
            bill_money = bill_jcm_disp_obj.RemainMoney; // 退不夠的餘額交給備用找鈔機
        } else {
            bill_jcm_disp_obj = null;
        }

        if (bill_money > 0) { // 主鈔機沒有或不夠,剩餘餘額交給備用找鈔機
            try {
                bill_disp_obj = F53.CountPayment(bill_money, F53CstType, f53_csts_reserve);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (bill_disp_obj != null && bill_disp_obj.isHaveCount) {
            coin_money += bill_disp_obj.RemainMoney; // 備用找鈔機退不夠的餘額,交給硬幣
        } else {
            bill_disp_obj = null;
            coin_money += bill_money;
        }

        int need_disp_fifty_count = 0;
        int need_disp_ten_count = 0;
        int need_disp_five_count = 0;
        int need_disp_one_count = 0;

        if (coin_money > 0) { // 硬幣退出計算
            System.out.println("Stock:" + coins_reserve[3] + "," + coins_reserve[2] + "," + coins_reserve[1] + "," + coins_reserve[0]);
            need_disp_fifty_count = checkEnoughMoney(coins_reserve[3], coin_money / 50);
            coin_money -= need_disp_fifty_count * 50;
            need_disp_ten_count = checkEnoughMoney(coins_reserve[2], coin_money / 10);
            coin_money -= need_disp_ten_count * 10;
            need_disp_five_count = checkEnoughMoney(coins_reserve[1], coin_money / 5);
            coin_money -= need_disp_five_count * 5;
            need_disp_one_count = IsOneCoinExhausted ? 0 : coin_money;
            coin_money -= need_disp_one_count;
        }

        boolean has_dispense_action = (bill_jcm_disp_obj != null && bill_jcm_disp_obj.isHaveCount)
                || (bill_disp_obj != null && bill_disp_obj.isHaveCount)
                || need_disp_fifty_count > 0 || need_disp_ten_count > 0 || need_disp_five_count > 0 || need_disp_one_count > 0;

        if (!has_dispense_action || coin_money > 0 || need_disp_fifty_count > 99 || need_disp_ten_count > 99
                || need_disp_five_count > 99 || need_disp_one_count > 99) {
            // 所有可用幣別/鈔箱都已無法湊出剩餘金額,結束重試,跳出無錢可找異常
            try {
                BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 找零第" + (BackMoneyRetryRound + 1) + "輪已無可用幣別/鈔箱,剩餘金額:" + need_money);
            } catch (Exception e) {
                e.printStackTrace();
            }
            finalizeBackMoneyFail(action);
            return;
        }

        // 記錄本輪各幣別/鈔箱要求退出的數量,供之後跟實際退出數量比對用
        ReqCoin1Count = need_disp_one_count;
        ReqCoin5Count = need_disp_five_count;
        ReqCoin10Count = need_disp_ten_count;
        ReqCoin50Count = need_disp_fifty_count;
        ReqJCMCstsCount = (bill_jcm_disp_obj != null) ? bill_jcm_disp_obj.CstsCount : new int[4];
        ReqF53CstsCount = (bill_disp_obj != null) ? bill_disp_obj.CstsCount : new int[4];

        if (need_disp_one_count > 0) {
            IsBackCoin1 = true;
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = need_disp_one_count;
            ap.Obj3 = action;
            SerialCoreManager.addCoin1DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        if (need_disp_five_count > 0) {
            IsBackCoin5 = true;
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = need_disp_five_count;
            ap.Obj3 = action;
            SerialCoreManager.addCoin5DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        if (need_disp_ten_count > 0) {
            IsBackCoin10 = true;
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = need_disp_ten_count;
            ap.Obj3 = action;
            SerialCoreManager.addCoin10DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        if (need_disp_fifty_count > 0) {
            IsBackCoin50 = true;
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = need_disp_fifty_count;
            ap.Obj3 = action;
            SerialCoreManager.addCoin50DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }

        if (bill_disp_obj != null && bill_disp_obj.isHaveCount) {
            IsBackBill = true;
            try {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < bill_disp_obj.CstsCount.length; i++) {
                    if (bill_disp_obj.CstsCount[i] > 0) {
                        if (sb.length() > 0) {
                            sb.append("、");
                        }
                        sb.append("Cst" + (i + 1) + ":" + bill_disp_obj.CstsCount[i]);
                    }
                }
                BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 準備退出鈔票 " + sb.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = bill_disp_obj.CstsCount;
            ap.Obj3 = action;
            ap.Obj15 = MerchantTradeNo;
            SerialCoreManager.addBillDispenseAction(SerialCoreManager.SerialAction.BillDispenseF53, ap);
        }

        if (bill_jcm_disp_obj != null && bill_jcm_disp_obj.isHaveCount) {
            IsMainBackBill = true;
            try {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < bill_jcm_disp_obj.CstsCount.length; i++) {
                    if (bill_jcm_disp_obj.CstsCount[i] > 0) {
                        if (sb.length() > 0) {
                            sb.append("、");
                        }
                        sb.append("Main Cst" + (i + 1) + ":" + bill_jcm_disp_obj.CstsCount[i]);
                    }
                }
                BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 主鈔機準備退出鈔票 " + sb.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = bill_jcm_disp_obj.CstsCount;
            ap.Obj3 = action;
            ap.Obj15 = MerchantTradeNo;
            SerialCoreManager.addMainBillDispenseAction(SerialCoreManager.SerialAction.BillDispenseJCM, ap);
        }

    }

    /**
     * 找零最終失敗處理：所有幣別/鈔箱皆已耗盡或達重試上限仍無法湊出剩餘金額。
     */
    private void finalizeBackMoneyFail(final int action) {
        final int change_money = ChangeMoney - AlreadyBackMoney;// 未找金額
        ExtraParamHM.put(SysParam.NotChangeMoney, change_money);
        try {
            BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 找零失敗處理,未找金額:" + change_money);
        } catch (Exception e) {
            e.printStackTrace();
        }

        switch (action) {
            case ACTION_PAYMENT_OK:
                finishShopeeTransData(ShopeeTransData.TRANS_STATUS_CANCEL, true);
                break;
            case ACTION_CANCEL:
                finishShopeeTransData(ShopeeTransData.TRANS_STATUS_CANCEL, false);
                break;
        }

        mHandler.post(new Runnable() {
            @Override
            public void run() {
                switch (action) {
                    case ACTION_PAYMENT_OK:
                        showErrorMsgDialog(ERR_ACTION_PAYMENT_NEXT, "現金模組異常", getLString("getBackCoinLowDepositMsg"), "getConfirm", null);
                        break;
                    case ACTION_CANCEL:
                        showErrorMsgDialog(ERR_ACTION_PAYMENT_CANCEL, "現金模組異常", getLString("getBackCoinLowDepositMsg"), "getConfirm", null);
                        break;
                }
            }
        });
    }

    // 包裹行列布局
    public View[] getPackageRow() {
        LinearLayout.LayoutParams lparams = null;
        RelativeLayout.LayoutParams rparams = null;

        View[] vs = new View[3];

        RelativeLayout row_layout = new RelativeLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        row_layout.setLayoutParams(lparams);
        vs[0] = row_layout;

        TextView title_tv = null;

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getDrawablePack().PackageRowTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(MSubTitleSize));
        title_tv.setPadding(GSet.Margin10, 0, 0, 0);
        row_layout.addView(title_tv);
        vs[1] = title_tv;

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getDrawablePack().PackageRowTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(MSubTitleSize));
        title_tv.setPadding(0, 0, GSet.Margin20, 0);
        row_layout.addView(title_tv);
        vs[2] = title_tv;

        return vs;
    }

    // 左圓角右直角框線背景
    private Drawable getLeftBorderBackground() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(getBigTitleTextColor());
        int r = 15;
        float[] radii = {
                r, r,  // 左上角 x,y 半徑
                0, 0,    // 右上角 x,y 半徑
                0, 0,    // 右下角 x,y 半徑
                r, r   // 左下角 x,y 半徑
        };
        gd.setCornerRadii(radii);
        gd.setStroke(3, getBigTitleTextColor());
        return gd;
    }

    // 右圓角左直角框線背景
    private Drawable getRightBorderBackground() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(Color.TRANSPARENT);
        int r = 15;
        float[] radii = {
                0, 0,  // 左上角 x,y 半徑
                r, r,    // 右上角 x,y 半徑
                r, r,    // 右下角 x,y 半徑
                0, 0   // 左下角 x,y 半徑
        };
        gd.setCornerRadii(radii);
        gd.setStroke(3, getBigTitleTextColor());
        return gd;
    }

    @Override
    public void onBack() {
        MainActivity.popBack();
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onExecuteCreate() {
        super.onExecuteCreate();
    }

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
    }

    private OnMoneyListener mOnMoneyListener = new OnMoneyListener() {

        @Override
        public void onReceiveCoinEnd() {
            try {
                try {
                    BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 停止投入硬幣");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                depositLock.lock();
                IsReceiveCoinEnd = true;
                checkReceiveEnd();
            } finally {
                depositLock.unlock();
            }
        }

        @Override
        public void onReceiveBillEnd() {
            try {
                try {
                    BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 停止投入鈔票");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                depositLock.lock();
                IsReceiveBillEnd = true;
                checkReceiveEnd();
            } finally {
                depositLock.unlock();
            }
        }

        @Override
        public void onBillDispense(HotelModuleTools.BillDispenseStatusF53 pos, int action) {
            System.out.println("MQTT CASH onBillDispense " + action);
            try {
                dispenseLock.lock();
                IsBackBill = false;
                isAlreadyBackBill = true;
                refreshBillDispense(KioskDevice.DeviceBackBill, pos, action);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                dispenseLock.unlock();
            }
        }

        @Override
        public void onBillDispensing(HotelModuleTools.PayOutStatusCRF pos) {

        }

        @Override
        public void onReceiveCoinStatus(HotelModuleTools.MoneyStatus money) {

        }

        @Override
        public void onReceiveBill(HotelModuleTools.MoneyStatus money) {
            if (NowPaymentStatus == STATUS_PAYMENT) {
                BillMoneyStatus = money;
                refresh();
            }
        }

        @Override
        public void onReceiveCoin(HotelModuleTools.MoneyStatus money) {
            if (NowPaymentStatus == STATUS_PAYMENT) {
                CoinMoneyStatus = money;
                refresh();
            }
        }

        @Override
        public void onCoinDispensing(int type, HotelModuleTools.MoneyStatus money) {

        }

        @Override
        public void onCoinDispense(int type, HotelModuleTools.MoneyStatus money, int action) {
            System.out.println("MQTT CASH onBillDispense " + action);
            try {
                dispenseLock.lock();
                switch (type) {
                    case KioskDevice.DeviceBackCoin1:
                        IsBackCoin1 = false;
                        break;
                    case KioskDevice.DeviceBackCoin5:
                        IsBackCoin5 = false;
                        break;
                    case KioskDevice.DeviceBackCoin10:
                        IsBackCoin10 = false;
                        break;
                    case KioskDevice.DeviceBackCoin50:
                        IsBackCoin50 = false;
                        break;
                }
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshCoinDispense(type, money, action);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                dispenseLock.unlock();
            }
        }

        @Override
        public void onMainReceiveBill(HotelModuleTools.MoneyStatus money) {
            if (NowPaymentStatus == STATUS_PAYMENT) {
                MainBillMoneyStatus = money;
                refresh();
            }
        }

        @Override
        public void onMainReceiveBillEnd() {
            try {
                try {
                    BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 停止投入鈔票(主)");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                depositLock.lock();
                IsMainReceiveBillEnd = true;
                checkReceiveEnd();
            } finally {
                depositLock.unlock();
            }
        }

        @Override
        public void onMainBillDispense(HotelModuleTools.PayOutStatusCRF pos, int action) {
            try {
                dispenseLock.lock();
                IsMainBackBill = false;
                refreshBillDispense(KioskDevice.DeviceMainBillModule, pos, action);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                dispenseLock.unlock();
            }
        }

        @Override
        public void onMainBillDispensing(HotelModuleTools.PayOutStatusCRF pos) {

        }

        @Override
        public void onBillCollect(int space, HotelModuleTools.PayOutStatusCRF pos) {

        }

        @Override
        public void onBillCollecting(int space, HotelModuleTools.PayOutStatusCRF pos) {

        }

        @Override
        public boolean needReceiveMainBill(int moneyType) {
            return true;
        }

        @Override
        public boolean needReceiveBackupBill(int moneyType) {
            return true;
        }
    };

    // 退幣完
    /**
     * 比對本輪硬幣要求退出數量與實際退出數量,若實際小於要求則標記該幣別本次交易已耗盡。
     */
    private void markCoinExhaustedIfShort(int coin_type, HotelModuleTools.MoneyStatus pos) {
        int req_count = 0;
        int actual_count = 0;
        switch (coin_type) {
            case KioskDevice.DeviceBackCoin1:
                req_count = ReqCoin1Count;
                actual_count = (pos != null) ? pos.Coin_1_Count : 0;
                break;
            case KioskDevice.DeviceBackCoin5:
                req_count = ReqCoin5Count;
                actual_count = (pos != null) ? pos.Coin_5_Count : 0;
                break;
            case KioskDevice.DeviceBackCoin10:
                req_count = ReqCoin10Count;
                actual_count = (pos != null) ? pos.Coin_10_Count : 0;
                break;
            case KioskDevice.DeviceBackCoin50:
                req_count = ReqCoin50Count;
                actual_count = (pos != null) ? pos.Coin_50_Count : 0;
                break;
            default:
                return;
        }
        if (actual_count < req_count) {
            switch (coin_type) {
                case KioskDevice.DeviceBackCoin1:
                    IsOneCoinExhausted = true;
                    break;
                case KioskDevice.DeviceBackCoin5:
                    IsFiveCoinExhausted = true;
                    break;
                case KioskDevice.DeviceBackCoin10:
                    IsTenCoinExhausted = true;
                    break;
                case KioskDevice.DeviceBackCoin50:
                    IsFiftyCoinExhausted = true;
                    break;
            }
            try {
                BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 硬幣類型:" + coin_type + " 要求退出:" + req_count + " 實際退出:" + actual_count + ",標記本次交易已耗盡");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void refreshCoinDispense(int coin_type, HotelModuleTools.MoneyStatus pos, int action) {
        markCoinExhaustedIfShort(coin_type, pos);
        if (pos != null && pos.TotalMoney > 0) {
            try {
                StringBuilder sb = new StringBuilder();
                switch (coin_type) {
                    case KioskDevice.DeviceBackCoin1:
                        AlreadyBackMoney += pos.Coin_1_Count * 1;
                        PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_ONE_COIN, pos.Coin_1_Count);
//                        cash_account_obj.Price = pos.PayoutCount * 1;
//                        cash_account_obj.Coin_1 = pos.PayoutCount;
                        sb.append("Hopper 1:");
                        sb.append(pos.Coin_1_Count);
                        sb.append("\n");
                        mShopeeTransData.BackCoin1 += pos.Coin_1_Count;
                        break;
                    case KioskDevice.DeviceBackCoin5:
                        AlreadyBackMoney += pos.Coin_5_Count * 5;
                        PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, pos.Coin_5_Count);
//                        cash_account_obj.Price = pos.Coin_5_Count * 5;
//                        cash_account_obj.Coin_5 = pos.Coin_5_Count;
                        sb.append("Hopper 5:");
                        sb.append(pos.Coin_5_Count);
                        sb.append("\n");
                        mShopeeTransData.BackCoin5 += pos.Coin_5_Count;
                        break;
                    case KioskDevice.DeviceBackCoin10:
                        AlreadyBackMoney += pos.Coin_10_Count * 10;
                        PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_TEN_COIN, pos.Coin_10_Count);
//                        cash_account_obj.Price = pos.Coin_10_Count * 10;
//                        cash_account_obj.Coin_10 = pos.Coin_10_Count;
                        sb.append("Hopper 10:");
                        sb.append(pos.Coin_10_Count);
                        sb.append("\n");
                        mShopeeTransData.BackCoin10 += pos.Coin_10_Count;
                        break;
                    case KioskDevice.DeviceBackCoin50:
                        AlreadyBackMoney += pos.Coin_50_Count * 50;
                        PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, pos.Coin_50_Count);
//                        cash_account_obj.Price = pos.Coin_50_Count * 50;
//                        cash_account_obj.Coin_50 = pos.Coin_50_Count;
                        sb.append("Hopper 50:");
                        sb.append(pos.Coin_50_Count);
                        sb.append("\n");
                        mShopeeTransData.BackCoin50 += pos.Coin_50_Count;
                        break;
                }
//                System.out.println(sb.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        goCheckDispenseMoney(action);
    }

    // 退幣退鈔後檢查
    private void goCheckDispenseMoney(int action) {
        System.out.println("MQTT CASH goCheckDispenseMoney");
        boolean is_back_finish = !IsBackCoin && !IsBackCoin1 && !IsBackCoin5 && !IsBackCoin10 && !IsBackCoin50 && !IsBackBill && !IsMainBackBill;
        if (is_back_finish) {
            if (AlreadyBackMoney >= ChangeMoney) {
                // ShopeeTransData完成
                switch (action) {
                    case ACTION_PAYMENT_OK:
                        finishShopeeTransData(ShopeeTransData.TRANS_STATUS_PAID);
                        break;
                    case ACTION_CANCEL:
                        finishShopeeTransData(ShopeeTransData.TRANS_STATUS_CANCEL, false);
                        break;
                }

                switch (action) {
                    case ACTION_PAYMENT_OK:
                        finishPaymentNext(true);
                        break;
                    case ACTION_CANCEL:
                        finishPaymentNext(false);
                        break;
                }
            } else {
                // 尚未找足金額,若還有重試機會就改用剩餘可用的幣別/鈔箱繼續找零(向下遞補)
                int remain_money = ChangeMoney - AlreadyBackMoney;
                if (remain_money > 0 && BackMoneyRetryRound < MAX_BACK_MONEY_RETRY_ROUND) {
                    BackMoneyRetryRound++;
                    try {
                        BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 找零不足,進行第" + BackMoneyRetryRound + "輪重試,剩餘金額:" + remain_money);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    startDispenseRound(remain_money, action);
                } else {
                    finalizeBackMoneyFail(action);
                }
            }
        }
    }

    private HotelModuleTools.PayOutStatusCRF LastJCM002EStatus;

    /**
     * 比對本輪主鈔機各鈔箱要求退出數量與實際退出數量,若實際小於要求則標記該鈔箱本次交易已耗盡。
     */
    private void markJCMCstsExhaustedIfShort(HotelModuleTools.PayOutStatusCRF pos) {
        int[] actual_counts = new int[4];
        if (pos != null && pos.mMoneyStatus != null) {
            actual_counts[0] = pos.mMoneyStatus.Cst1_Count;
            actual_counts[1] = pos.mMoneyStatus.Cst2_Count;
            actual_counts[2] = pos.mMoneyStatus.Cst3_Count;
            actual_counts[3] = pos.mMoneyStatus.Cst4_Count;
        }
        for (int i = 0; i < 4; i++) {
            if (actual_counts[i] < ReqJCMCstsCount[i]) {
                IsJCMCstExhausted[i] = true;
                try {
                    BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 主鈔機Cst" + (i + 1) + " 要求退出:" + ReqJCMCstsCount[i] + " 實際退出:" + actual_counts[i] + ",標記本次交易已耗盡");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void refreshBillDispense(int coin_type, HotelModuleTools.PayOutStatusCRF pos, int action) {
        markJCMCstsExhaustedIfShort(pos);
        if (pos != null) {
            try {
                if (pos.mMoneyStatus != null) {
                    LastJCM002EStatus = pos;
                    int total = 0;
                    if (JCMCstAmounts[0] != 0 && pos.mMoneyStatus.Cst1_Count != 0) {
                        int s_total = JCMCstAmounts[0] * pos.mMoneyStatus.Cst1_Count;
                        total += s_total;
                        AlreadyBackMoney += s_total;
                        mShopeeTransData.BackBill100 += pos.mMoneyStatus.Cst1_Count;
                    }
                    if (JCMCstAmounts[1] != 0 && pos.mMoneyStatus.Cst2_Count != 0) {
                        int s_total = JCMCstAmounts[1] * pos.mMoneyStatus.Cst2_Count;
                        total += s_total;
                        AlreadyBackMoney += s_total;
                        mShopeeTransData.BackBill100 += pos.mMoneyStatus.Cst2_Count;
                    }
                    if (JCMCstAmounts[2] != 0 && pos.mMoneyStatus.Cst3_Count != 0) {
                        int s_total = JCMCstAmounts[2] * pos.mMoneyStatus.Cst3_Count;
                        total += s_total;
                        AlreadyBackMoney += s_total;
                        mShopeeTransData.BackBill500 += pos.mMoneyStatus.Cst3_Count;
                    }
                    if (JCMCstAmounts[3] != 0 && pos.mMoneyStatus.Cst4_Count != 0) {
                        int s_total = JCMCstAmounts[3] * pos.mMoneyStatus.Cst4_Count;
                        total += s_total;
                        AlreadyBackMoney += s_total;
                        mShopeeTransData.BackBill500 += pos.mMoneyStatus.Cst4_Count;
                    }
                    try {
                        StringBuilder sb = new StringBuilder();
                        if (pos.mMoneyStatus.Cst1_Collection_Count > 0) {
                            sb.append("Main Collection Bill " + JCMCstAmounts[0] + ":");
                            sb.append(pos.mMoneyStatus.Cst1_Collection_Count);
                            sb.append("\n");
                            addBillReserve(JCMCstAmounts[0], pos.mMoneyStatus.Cst1_Collection_Count);
                        }
                        if (pos.mMoneyStatus.Cst2_Collection_Count > 0) {
                            sb.append("Main Collection Bill " + JCMCstAmounts[1] + ":");
                            sb.append(pos.mMoneyStatus.Cst2_Collection_Count);
                            sb.append("\n");
                            addBillReserve(JCMCstAmounts[1], pos.mMoneyStatus.Cst2_Collection_Count);
                        }
                        if (pos.mMoneyStatus.Cst3_Collection_Count > 0) {
                            sb.append("Main Collection Bill " + JCMCstAmounts[2] + ":");
                            sb.append(pos.mMoneyStatus.Cst3_Collection_Count);
                            sb.append("\n");
                            addBillReserve(JCMCstAmounts[2], pos.mMoneyStatus.Cst3_Collection_Count);
                        }
                        if (pos.mMoneyStatus.Cst4_Collection_Count > 0) {
                            sb.append("Main Collection Bill " + JCMCstAmounts[3] + ":");
                            sb.append(pos.mMoneyStatus.Cst4_Collection_Count);
                            sb.append("\n");
                            addBillReserve(JCMCstAmounts[3], pos.mMoneyStatus.Cst4_Collection_Count);
                        }
                        if (sb.length() > 0) {
                            try {
                                BaseFragment.saveICheckLog(sb.toString());
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
//                    try {
//
//                        if (total > 0 && pos.mMoneyStatus != null) {
//                            CashAccountData cash_account_obj = null;
//                            cash_account_obj = mBillDispenseAccountData;
//                            cash_account_obj.OrderNo = BookingNo;
//                            cash_account_obj.RoomNo = "";
//                            cash_account_obj.TransDatetime = GDate
//                                    .GetDateTime();
//                            cash_account_obj.Price = total;
//                            cash_account_obj.TransType = CashAccountData.TYPE_DISPENSE_BILL;
//                            cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
//                            cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
//                            cash_account_obj.PaymentTimer = PaymentTimer;
//                            int[] CstBackAmount = new int[4];
//                            Arrays.fill(CstBackAmount, 0);
//
//                            StringBuilder sb = new StringBuilder();
//                            sb.append("Dispense:\n");
//                            if (pos.mMoneyStatus.Cst1_Count > 0) {
//                                sb.append("Bill ");
//                                sb.append(JCMCstAmounts[0]);
//                                sb.append(":");
//                                sb.append(pos.mMoneyStatus.Cst1_Count);
//                                sb.append("\n");
//                                CstBackAmount[0] = pos.mMoneyStatus.Cst1_Count;
//                                cash_account_obj.RecycleBox1 = pos.mMoneyStatus.Cst1_Count;
//                            }
//                            if (pos.mMoneyStatus.Cst2_Count > 0) {
//                                sb.append("Bill ");
//                                sb.append(JCMCstAmounts[1]);
//                                sb.append(":");
//                                sb.append(pos.mMoneyStatus.Cst2_Count);
//                                sb.append("\n");
//                                CstBackAmount[1] = pos.mMoneyStatus.Cst2_Count;
//                                cash_account_obj.RecycleBox2 = pos.mMoneyStatus.Cst2_Count;
//                            }
//                            if (pos.mMoneyStatus.Cst3_Count > 0) {
//                                sb.append("Bill ");
//                                sb.append(JCMCstAmounts[2]);
//                                sb.append(":");
//                                sb.append(pos.mMoneyStatus.Cst3_Count);
//                                sb.append("\n");
//                                CstBackAmount[2] = pos.mMoneyStatus.Cst3_Count;
//                                cash_account_obj.RecycleBox3 = pos.mMoneyStatus.Cst3_Count;
//                            }
//                            if (pos.mMoneyStatus.Cst4_Count > 0) {
//                                sb.append("Bill ");
//                                sb.append(JCMCstAmounts[3]);
//                                sb.append(":");
//                                sb.append(pos.mMoneyStatus.Cst4_Count);
//                                sb.append("\n");
//                                CstBackAmount[3] = pos.mMoneyStatus.Cst4_Count;
//                                cash_account_obj.RecycleBox4 = pos.mMoneyStatus.Cst4_Count;
//                            }
//                            for (int i = 0; i < JCMCstAmounts.length; i++) {
//                                switch (JCMCstAmounts[i]) {
//                                    case 10000:
//                                        cash_account_obj.Bill_10000 += CstBackAmount[i];
//                                        break;
//                                    case 5000:
//                                        cash_account_obj.Bill_5000 += CstBackAmount[i];
//                                        break;
//                                    case 2000:
//                                        cash_account_obj.Bill_2000 += CstBackAmount[i];
//                                        break;
//                                    case 1000:
//                                        cash_account_obj.Bill_1000 += CstBackAmount[i];
//                                        break;
//                                    case 500:
//                                        cash_account_obj.Bill_500 += CstBackAmount[i];
//                                        break;
//                                    case 200:
//                                        cash_account_obj.Bill_200 += CstBackAmount[i];
//                                        break;
//                                    case 100:
//                                        cash_account_obj.Bill_100 += CstBackAmount[i];
//                                        break;
//                                }
//                            }
//                            sb.append("Total:" + total);
//                            try {
//                                ICheckLog.insertICheckLog(sb.toString(), ICheckLog.TYPE_NORMAL);
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                            try {
//                                ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        goCheckDispenseMoney(action);
    }

    private void addBillReserve(int v, int count) {
        int bill = 0;
        switch (v) {
            case 100:
                bill = PatchManager.DEVICE_MAIN_BILL_100;
                break;
            case 500:
                bill = PatchManager.DEVICE_MAIN_BILL_500;
                break;
            case 1000:
                bill = PatchManager.DEVICE_MAIN_BILL_1000;
                break;
            default:
                return;
        }
        PatchManager.addPatch(ICheckApplication.instance(), bill, count);
        PatchManager.addDeviceReserve(ICheckApplication.instance(), bill, count, PatchManager.ACTION_ADD);
    }

    private F53.F53DispenseStatus LastF53Status;

    /**
     * 比對本輪備用找鈔機各鈔箱要求退出數量與實際退出數量,若實際小於要求則標記該鈔箱本次交易已耗盡。
     */
    private void markF53CstsExhaustedIfShort(HotelModuleTools.BillDispenseStatusF53 pos) {
        int[] actual_counts = new int[4];
        if (pos != null && pos.mF53DispenseStatus != null && pos.mF53DispenseStatus.isStandard()) {
            actual_counts[0] = pos.mF53DispenseStatus.Cst1BillCounted;
            actual_counts[1] = pos.mF53DispenseStatus.Cst2BillCounted;
            actual_counts[2] = pos.mF53DispenseStatus.Cst3BillCounted;
            actual_counts[3] = pos.mF53DispenseStatus.Cst4BillCounted;
        }
        for (int i = 0; i < 4; i++) {
            if (actual_counts[i] < ReqF53CstsCount[i]) {
                IsF53CstExhausted[i] = true;
                try {
                    BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 備用找鈔機Cst" + (i + 1) + " 要求退出:" + ReqF53CstsCount[i] + " 實際退出:" + actual_counts[i] + ",標記本次交易已耗盡");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // 退鈔更新金額
    private void refreshBillDispense(int coin_type, HotelModuleTools.BillDispenseStatusF53 pos, int action) {
        markF53CstsExhaustedIfShort(pos);
        if (pos != null) {
            try {
                if (pos.mF53DispenseStatus != null) {
                    LastF53Status = pos.mF53DispenseStatus;
                    if (pos.mF53DispenseStatus.isStandard()) {
                        int total = 0;
                        if (F53CstAmounts[0] != 0 && pos.mF53DispenseStatus.Cst1BillCounted != 0) {
                            int s_total = F53CstAmounts[0] * pos.mF53DispenseStatus.Cst1BillCounted;
                            total += s_total;
                            AlreadyBackMoney += s_total;
                            PatchManager.subBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST1, pos.mF53DispenseStatus.Cst1BillCounted);
                            mShopeeTransData.BackBill100 += pos.mF53DispenseStatus.Cst1BillCounted;
                        }
                        if (F53CstAmounts[1] != 0 && pos.mF53DispenseStatus.Cst2BillCounted != 0) {
                            int s_total = F53CstAmounts[1] * pos.mF53DispenseStatus.Cst2BillCounted;
                            total += s_total;
                            AlreadyBackMoney += s_total;
//                            newPaymentLog(0, s_total);
                            PatchManager.subBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST2, pos.mF53DispenseStatus.Cst2BillCounted);
                            mShopeeTransData.BackBill100 += pos.mF53DispenseStatus.Cst2BillCounted;
                        }
                        if (F53CstAmounts[2] != 0 && pos.mF53DispenseStatus.Cst3BillCounted != 0) {
                            int s_total = F53CstAmounts[2] * pos.mF53DispenseStatus.Cst3BillCounted;
                            total += s_total;
                            AlreadyBackMoney += s_total;
//                            newPaymentLog(0, s_total);
                            PatchManager.subBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST3, pos.mF53DispenseStatus.Cst3BillCounted);
                            mShopeeTransData.BackBill500 += pos.mF53DispenseStatus.Cst3BillCounted;
                        }
                        if (F53CstAmounts[3] != 0 && pos.mF53DispenseStatus.Cst4BillCounted != 0) {
                            int s_total = F53CstAmounts[3] * pos.mF53DispenseStatus.Cst4BillCounted;
                            total += s_total;
                            AlreadyBackMoney += s_total;
                            PatchManager.subBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST4, pos.mF53DispenseStatus.Cst4BillCounted);
                            mShopeeTransData.BackBill500 += pos.mF53DispenseStatus.Cst4BillCounted;
                        }
                        try {
//                            if (total > 0 && pos.mF53DispenseStatus != null) {
//                                CashAccountData cash_account_obj = null;
//
//                                cash_account_obj = mBillDispenseAccountData;
//                                cash_account_obj.OrderNo = BookingNo;
//                                cash_account_obj.RoomNo = "";
//                                cash_account_obj.TransDatetime = GDate
//                                        .GetDateTime();
//                                cash_account_obj.Price = total;
//                                cash_account_obj.TransType = CashAccountData.TYPE_DISPENSE_BILL;
//                                cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
//                                cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
//                                cash_account_obj.PaymentTimer = PaymentTimer;
//
//                                int[] CstBackAmount = new int[4];
//                                Arrays.fill(CstBackAmount, 0);
//
//                                StringBuilder sb = new StringBuilder();
//                                sb.append("Dispense:\n");
//                                if (pos.mF53DispenseStatus.Cst1BillCounted > 0) {
//                                    sb.append("Bill ");
//                                    sb.append(CstAmounts[0]);
//                                    sb.append(":");
//                                    sb.append(pos.mF53DispenseStatus.Cst1BillCounted);
//                                    sb.append("\n");
//                                    CstBackAmount[0] = pos.mF53DispenseStatus.Cst1BillCounted;
//                                    cash_account_obj.RecycleBox1 = pos.mF53DispenseStatus.Cst1BillCounted;
//                                }
//                                if (pos.mF53DispenseStatus.Cst2BillCounted > 0) {
//                                    sb.append("Bill ");
//                                    sb.append(CstAmounts[1]);
//                                    sb.append(":");
//                                    sb.append(pos.mF53DispenseStatus.Cst2BillCounted);
//                                    sb.append("\n");
//                                    CstBackAmount[1] = pos.mF53DispenseStatus.Cst2BillCounted;
//                                    cash_account_obj.RecycleBox2 = pos.mF53DispenseStatus.Cst2BillCounted;
//                                }
//                                if (pos.mF53DispenseStatus.Cst3BillCounted > 0) {
//                                    sb.append("Bill ");
//                                    sb.append(CstAmounts[2]);
//                                    sb.append(":");
//                                    sb.append(pos.mF53DispenseStatus.Cst3BillCounted);
//                                    sb.append("\n");
//                                    CstBackAmount[2] = pos.mF53DispenseStatus.Cst3BillCounted;
//                                    cash_account_obj.RecycleBox3 = pos.mF53DispenseStatus.Cst3BillCounted;
//                                }
//                                if (pos.mF53DispenseStatus.Cst4BillCounted > 0) {
//                                    sb.append("Bill ");
//                                    sb.append(CstAmounts[3]);
//                                    sb.append(":");
//                                    sb.append(pos.mF53DispenseStatus.Cst4BillCounted);
//                                    sb.append("\n");
//                                    CstBackAmount[3] = pos.mF53DispenseStatus.Cst4BillCounted;
//                                    cash_account_obj.RecycleBox4 = pos.mF53DispenseStatus.Cst4BillCounted;
//                                }
//
//                                for (int i = 0; i < CstAmounts.length; i++) {
//                                    switch (CstAmounts[i]) {
//                                        case 10000:
//                                            cash_account_obj.Bill_10000 += CstBackAmount[i];
//                                            break;
//                                        case 5000:
//                                            cash_account_obj.Bill_5000 += CstBackAmount[i];
//                                            break;
//                                        case 2000:
//                                            cash_account_obj.Bill_2000 += CstBackAmount[i];
//                                            break;
//                                        case 1000:
//                                            cash_account_obj.Bill_1000 += CstBackAmount[i];
//                                            break;
//                                        case 500:
//                                            cash_account_obj.Bill_500 += CstBackAmount[i];
//                                            break;
//                                        case 200:
//                                            cash_account_obj.Bill_200 += CstBackAmount[i];
//                                            break;
//                                        case 100:
//                                            cash_account_obj.Bill_100 += CstBackAmount[i];
//                                            break;
//                                    }
//                                }
//                                sb.append("Total:" + total);
//                                try {
//                                    ICheckLog.insertICheckLog(sb.toString(), ICheckLog.TYPE_NORMAL);
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                }
//                                try {
//                                    ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                }
//                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        goCheckDispenseMoney(action);
    }

    /***/
    private DefaultDialog01 mAlertDialog;

    private synchronized void releaseConfirmDialog() {
        if (mAlertDialog == null) {
            return;
        }
        try {
            mAlertDialog.dismiss();
        } catch (Exception e) {
        }
        mAlertDialog = null;
    }

    private void showConfirmDialog() {

        if (mAlertDialog != null) {
            return;
        }

        final int CONFIRM = 100;
        final int CANCEL = 101;

        mAlertDialog = new DefaultDialog01(getActivity(), R.style.CustomDialog_dim2);
        mAlertDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        setBackground(mAlertDialog.MainLayout, getRadiusBackground(Color.WHITE));
        mAlertDialog.MainLayout.setPadding(GSet.Margin30, GSet.Margin30, GSet.Margin30, GSet.Margin30);

        LinearLayout.LayoutParams lparams = null;
        LinearLayout main_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParamFill();
        lparams.height = -2;
        main_layout.setLayoutParams(lparams);
        main_layout.setGravity(Gravity.CENTER_HORIZONTAL);
//        lparams.setMargins(GSet.Margin30, GSet.Margin50, GSet.Margin30, GSet.Margin50);
        main_layout.setOrientation(LinearLayout.VERTICAL);
        mAlertDialog.MainLayout.addView(main_layout);

        TextView title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
//        title_tv.setPadding(0, 0, 0, 0);
        title_tv.setLayoutParams(lparams);
        if (TotalAboutToPay > 0) {
            title_tv.setText(getLString("getConfirmCancelPay"));
        } else {
            title_tv.setText(getLString("getConfirmGoHome"));
        }
        title_tv.setGravity(Gravity.CENTER);
        title_tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        setTextBold(title_tv);
        main_layout.addView(title_tv);

        LinearLayout button_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(0, GSet.Margin10, 0, 0);
        button_layout.setLayoutParams(lparams);
        button_layout.setGravity(Gravity.CENTER);
        main_layout.addView(button_layout);

        TextView BackTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.rightMargin = GSet.Margin20;
        BackTV.setLayoutParams(lparams);
        BackTV.setGravity(Gravity.CENTER);
        BackTV.setTextColor(getDrawablePack().DefBackBtnTextColor);
        setBackground(BackTV, getDefBackBtnBGDrawable());
        BackTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        BackTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        if (TotalAboutToPay > 0) {
            BackTV.setText(getBackArrowLS("getCancelPay"));
        } else {
            BackTV.setText(getBackArrowLS("getBackHome"));
        }
//        BackTV.setText(getBackArrowLS("getCancelPay"));
        BackTV.setId(CANCEL);
        BackTV.setOnClickListener(mAlertDialog.BtnClickListener);
        button_layout.addView(BackTV);

        TextView NextTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        NextTV.setLayoutParams(lparams);
        NextTV.setGravity(Gravity.CENTER);
        NextTV.setTextColor(getDrawablePack().DefNextBtnTextColor);
        setBackground(NextTV, getDefNextBtnBGDrawable());
        NextTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        NextTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        NextTV.setText(getNextArrowLS("getContinuePickup"));
//        NextTV.setText(getNextArrowLS("getContinuePay"));
        NextTV.setOnClickListener(mAlertDialog.BtnClickListener);
        NextTV.setId(CONFIRM);
        button_layout.addView(NextTV);

        mAlertDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {
            @Override
            public void onClick(Dialog dialog, View v) {
                switch (v.getId()) {
                    case CONFIRM:
                        break;
                    case CANCEL:
                        if (TotalAboutToPay > 0) {
                            setCancel();
                        } else {
                            MainActivity.popBack();
                        }
                        break;
                }
                dialog.dismiss();
            }
        });

        mAlertDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                releaseConfirmDialog();
            }
        });
        mAlertDialog.show();
    }

    /***/
    private DefaultDialog01 mErrorDialog;

    private static final int ERR_ACTION_MSG_CONFIRM = 0;
    private static final int ERR_ACTION_PAYMENT_NEXT = 1; // 退幣失敗，付款完成下一步
    private static final int ERR_ACTION_PAYMENT_CANCEL = 2; // 退幣失敗，付款取消
    private static final int ERR_ACTION_PAYMENT_INTERRUPT = 3; // 付款異常中斷

    private static final int ERR_ACTION_BILL_NOT_ENOUGH = 4; // 鈔票數量不足，部分找零以零錢找回
    private static final int ERR_ACTION_BILL_ERR_COIN_ONLY = 5; // 無法使用鈔票繳費，以硬幣繼續完成，>1500不退款顯示鈔票模組異常，<1500顯示鈔票模組異常


    private synchronized void releaseErrorDialog() {
        if (mErrorDialog == null) {
            return;
        }
        try {
            mErrorDialog.dismiss();
        } catch (Exception e) {
        }
        mErrorDialog = null;
    }

    private void showErrorMsgDialog(int action, String title, String msg, String btn_1, String btn_2) {

        if (mErrorDialog != null) {
            return;
        }

        final int CONFIRM = 100;
        final int CANCEL = 101;

        mErrorDialog = new DefaultDialog01(getActivity(), R.style.CustomDialog_dim2);
        mErrorDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        setBackground(mErrorDialog.MainLayout, getRadiusBackground(Color.WHITE));
        mErrorDialog.MainLayout.setPadding(GSet.Margin30, GSet.Margin30, GSet.Margin30, GSet.Margin30);

        LinearLayout.LayoutParams lparams = null;
        LinearLayout main_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParamFill();
        lparams.height = -2;
        main_layout.setLayoutParams(lparams);
        main_layout.setGravity(Gravity.CENTER_HORIZONTAL);
//        lparams.setMargins(GSet.Margin30, GSet.Margin50, GSet.Margin30, GSet.Margin50);
        main_layout.setOrientation(LinearLayout.VERTICAL);
        mErrorDialog.MainLayout.addView(main_layout);

        LinearLayout row_layout = null;
        TextView title_tv = null;

        if (GTools.hasStringValue(title)) {
            row_layout = new LinearLayout(getActivity());
            lparams = GView.getLLParam();
            lparams.width = -1;
            row_layout.setLayoutParams(lparams);
            row_layout.setGravity(Gravity.CENTER);
            main_layout.addView(row_layout);

            ImageView alarm_tv = new ImageView(getActivity());
            lparams = GView.getLLParam();
            lparams.setMargins(GSet.Margin5, 0, GSet.Margin5, 0);
            alarm_tv.setLayoutParams(lparams);
            GSet.setViewSize(50, 50, alarm_tv);
            alarm_tv.setImageBitmap(getLDrawableO("alarm_mark"));
            alarm_tv.setColorFilter(getBigTitleTextColor(), PorterDuff.Mode.MULTIPLY);
            row_layout.addView(alarm_tv);

            title_tv = new TextView(getActivity());
            lparams = GView.getLLParam();
            title_tv.setLayoutParams(lparams);
            title_tv.setTextColor(getBigTitleTextColor());
            title_tv.setTextSize(GSet.getScaleFloat(BBigTitleSize));
            title_tv.setText(title);
            setTextBold(title_tv);
            row_layout.addView(title_tv);
        }

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.topMargin = GSet.Margin30;
        title_tv.setLayoutParams(lparams);
        title_tv.setText(msg);
        title_tv.setGravity(Gravity.CENTER);
        title_tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        setTextBold(title_tv);
        main_layout.addView(title_tv);

        LinearLayout button_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.topMargin = GSet.Margin30;
        button_layout.setLayoutParams(lparams);
        button_layout.setGravity(Gravity.CENTER);
        main_layout.addView(button_layout);

        TextView BackTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.rightMargin = GSet.Margin20;
        BackTV.setLayoutParams(lparams);
        BackTV.setGravity(Gravity.CENTER);
        BackTV.setTextColor(getDrawablePack().DefBackBtnTextColor);
        setBackground(BackTV, getDefBackBtnBGDrawable());
        BackTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        BackTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        BackTV.setText(getBackArrowLS(btn_2));
//        BackTV.setText(getBackArrowLS("getCancelPay"));
        BackTV.setId(CANCEL);
        BackTV.setOnClickListener(mErrorDialog.BtnClickListener);
        if (GTools.hasStringValue(btn_2))
            button_layout.addView(BackTV);

        TextView NextTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        NextTV.setLayoutParams(lparams);
        NextTV.setGravity(Gravity.CENTER);
        NextTV.setTextColor(getDrawablePack().DefNextBtnTextColor);
        setBackground(NextTV, getDefNextBtnBGDrawable());
        NextTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        NextTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        NextTV.setText(getNextArrowLS(btn_1));
//        NextTV.setText(getNextArrowLS("getContinuePay"));
        NextTV.setOnClickListener(mErrorDialog.BtnClickListener);
        NextTV.setId(CONFIRM);
        button_layout.addView(NextTV);

        mErrorDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {
            @Override
            public void onClick(Dialog dialog, View v) {
                switch (v.getId()) {
                    case CONFIRM:
                        // 需再增加判斷異常後往哪個動作
                        switch (action) {
                            case ERR_ACTION_MSG_CONFIRM:
                                MainActivity.popBack();
                                break;
                            case ERR_ACTION_PAYMENT_NEXT:
                                finishPaymentNext(true);
                                break;
                            case ERR_ACTION_PAYMENT_CANCEL:
                            case ERR_ACTION_BILL_NOT_ENOUGH:
                                goShowAlarmMaintain(getLString("getBillModuleError"), getLString("getCancelBackErrorMsg"));
                                break;
                            case ERR_ACTION_PAYMENT_INTERRUPT:
                                break;
                            case ERR_ACTION_BILL_ERR_COIN_ONLY:
                                break;
                            default:
                                MainActivity.popBack();
                                break;
                        }
                        break;
                    case CANCEL:
                        MainActivity.popBack();
                        break;
                }
                dialog.dismiss();
            }
        });

        mErrorDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                releaseErrorDialog();
            }
        });
        mErrorDialog.show();
    }

    /**
     * 完成取貨
     */
    private Runnable processRunnable;

    public synchronized void processRequest() {
        if (processRunnable != null) {
            return;
        }
        showWaitingDialog();
        processRunnable = requestRunnable;
        ICheckApplication.cachedThreadPool.execute(processRunnable);
    }

    private Runnable requestRunnable = new Runnable() {
        @Override
        public void run() {
            ShopeeTools.ShopeeComplete obj = null;
            ShopeeTools.ShopeeBooking b_obj = null;
            try {
                String url = ICheckApplication.Param_ShopeeURL;
                String token = getToken(false);
                b_obj = getExParam(SysParam.ShopeeBooking, ShopeeTools.ShopeeBooking.class);
                System.out.println("completeBooking:" + b_obj.outbound_task_id + " Pay:" + TotalAboutToPay);

                if (MySQL.isTestFinish) {
                    obj = new ShopeeTools.ShopeeComplete();
                    obj.retcode = 0;
                    obj.print_info_list = new ArrayList<String>();
                    obj.box_list = new ArrayList<String>();
                    obj.outbound_task_id = b_obj.outbound_task_id;
                } else {
                    obj = ShopeeTools.completeBooking(url, getShopeeHeader(token), b_obj.outbound_task_id, String.valueOf(TotalAboutToPay), ICheckApplication.Param_ShopeePointID);
                }
                if (obj != null && obj.isSuccess()) {
                    try {
//                        String msg = "通知PMS使用房間，房號:" + r_no;
//                        ICheckLog.insertICheckLog(msg, ICheckLog.TYPE_NORMAL);
//                        saveOperationEventLog(0, getOperationName() + " " + msg, null, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    final ShopeeTools.ShopeeComplete f_obj = obj;
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            goNext(f_obj);
                        }
                    });
                } else {
                    throw new Exception("Shopee completeBooking");
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    String desc = "送出完成取件";
                    String e_msg = "API失敗";
                    if (TotalAboutToPay > 0) {
                        desc += "，付款金額:" + TotalAboutToPay;
                    }
                    if (obj != null) {
                        desc += "，retcode:" + obj.retcode;
                        desc += "，message:" + obj.message;
                        e_msg = obj.message;
                    }
                    BaseFragment.saveICheckLog(desc);
                    ShopeeErrorRecord.insertError("完成取件API", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                            DeviceEventCode.EVENT_CODE_SEND_SCAN_ID_NO_VERIFICATION, e_msg
                            , ShopeeTools.ShopeeError.ERROR_TYPE_API_ERROR, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                    KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_SPX_API_4_ERROR, desc);
                } catch (Exception e2) {
                }
                try {
                    if (mShopeeTransData != null && mShopeeTransData.TransStatus != ShopeeTransData.TRANS_STATUS_CANCEL) {
                        mShopeeTransData.TransStatus = ShopeeTransData.TRANS_STATUS_CANCEL;
                        ICheckApplication.getMainDB().updateShopeeTransData(mShopeeTransData);
                        UploadIOTDataService.CheckDataNow();
                    }
                } catch (Exception e2) {
                }
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        MainActivity.popBack();
                        onErrorException(true);
                        ShowDialog.showToastView("驗證失敗");

                    }
                });
            } finally {
                dismissWaitingDialog();
                processRunnable = null;
            }
        }
    };

}
