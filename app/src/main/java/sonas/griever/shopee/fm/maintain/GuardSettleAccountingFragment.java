package sonas.griever.shopee.fm.maintain;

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

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.obj.ActionPackage;
import griever.app.tools.GDate;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.jcm.device.F53;
import sonas.griever.jcm.device.JCMID003;
import sonas.griever.jcm.device.JCMSH410;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.core.UploadIOTDataService;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.listener.OnMoneyListener;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.protocol.HilleverMachineIo;
import sonas.griever.shopee.obj.SettleAccountingPack;
import sonas.griever.shopee.obj.param.ShopeeDailyReport;
import sonas.griever.shopee.obj.param.ShopeeSettleReport;
import sonas.griever.shopee.obj.param.ShopeeTransData;
import sonas.griever.shopee.obj.param.ShopeeTransDetail;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.sonas.obj.account.CashAccountData;
import sonas.griever.sonas.obj.account.SettleAccountData;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.tool.HotelModuleTools;
import sonas.griever.zxing.EPSONPrinter;

public class GuardSettleAccountingFragment extends DefFragment {

    private static final int FIXED_COIN_DISPENSE_MAX_AMOUNT = 100;

    private static final int TitleID = 309;
    private static final int CancelID = 310;
    private static final int NextID = 311;
    private static final int StartID = 312;

    private TextView TotalAmountSumTV;
    private LinearLayout SVContentLayout;

    private TextView StartBTN;
    private TextView NextBTN;
    private TextView BackBTN;
    private TextView MerchantChuteHintTV;
    private TextView ChangeChuteHintTV;
    /** 清帳流程已結束，回首頁要等兩條流道都到位 */
    private boolean ClearingFinished;
    /** 上一筆已寫入的流道判斷，相同內容不重複記 */
    private String lastChuteGateLog;

    private TextView Coin1TV;
    private TextView Coin5TV;
    private TextView Coin10TV;
    private TextView Coin50TV;
    private TextView UBABox1TV;
    private TextView UBABox2TV;
    private TextView UBABox3TV;
    private TextView UBABox4TV;
    private TextView UBACashBoxTV;
    private TextView DBVCashBoxTV;
    private TextView F53Box1TV;
    private TextView F53Box2TV;

    /**/
    private TextView Coin1AmountTV;
    private TextView Coin5AmountTV;
    private TextView Coin10AmountTV;
    private TextView Coin50AmountTV;
    private TextView UBABox1AmountTV;
    private TextView UBABox2AmountTV;
    private TextView UBABox3AmountTV;
    private TextView UBABox4AmountTV;
    private TextView UBACashBoxAmountTV;
    private TextView DBVCashBoxAmountTV;
    private TextView F53Box1AmountTV;
    private TextView F53Box2AmountTV;


    private int Coin1NPOAmount;// NeedPayOutAmount
    private int Coin5NPOAmount;//
    private int Coin10NPOAmount;//
    private int Coin50NPOAmount;//

    /**
     * 現金
     */
    private boolean IsBackCoin1 = false;
    private boolean IsBackCoin5 = false;
    private boolean IsBackCoin10 = false;
    private boolean IsBackCoin50 = false;
    private int[] F53CstAmounts = new int[4]; // 幣值
    private int[] F53CstType = new int[4];

    private int[] JCMCstAmounts = new int[4]; // 幣值
    private int[] JCMCstType = new int[4];

    public int TotalAmountSum;
    public String MerchantTradeNo;
    public String TradeStartTime;

    private ReentrantLock dispenseLock = new ReentrantLock();
    private ReentrantLock depositLock = new ReentrantLock();

    // 判斷是否Collect完成
    private boolean isUBABox1Collected;
    private boolean isUBABox2Collected;
    private boolean isUBABox3Collected;
    private boolean isUBABox4Collected;

    private HotelModuleTools.MoneyStatus Coin1CollectStatus;
    private HotelModuleTools.MoneyStatus Coin5CollectStatus;
    private HotelModuleTools.MoneyStatus Coin10CollectStatus;
    private HotelModuleTools.MoneyStatus Coin50CollectStatus;


    private HotelModuleTools.MoneyStatus Coin1CollectTempStatus;
    private HotelModuleTools.MoneyStatus Coin5CollectTempStatus;
    private HotelModuleTools.MoneyStatus Coin10CollectTempStatus;
    private HotelModuleTools.MoneyStatus Coin50CollectTempStatus;


    private HotelModuleTools.PayOutStatusCRF UBABox1CollectStatus;
    private HotelModuleTools.PayOutStatusCRF UBABox2CollectStatus;
    private HotelModuleTools.PayOutStatusCRF UBABox3CollectStatus;
    private HotelModuleTools.PayOutStatusCRF UBABox4CollectStatus;

    private SettleAccountingPack mSAPack = new SettleAccountingPack();


    public GuardSettleAccountingFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public GuardSettleAccountingFragment(Context context) {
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
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
        SerialCoreManager.setOnMoneyListener(mOnMoneyListener);
        initValue();
    }

    @Override
    public String getOperationName() {
        return "清帳";
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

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
        Title_TV.setText(getLString("getGuardAccounting"));
        title_layout.addView(Title_TV);

        //
        initScrollView(title_layout);

        TextView StartTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        StartTV.setLayoutParams(lparams);
        StartTV.setGravity(Gravity.CENTER);
        StartTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(StartTV, getDefMenuBtnBGDrawable());
        StartTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        StartTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        StartTV.setText(getLString("getStart"));
        StartTV.setOnClickListener(onClickListener);
        StartTV.setId(StartID);
        title_layout.addView(StartTV);
        StartBTN = StartTV;

        TextView merchantHint = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        merchantHint.setLayoutParams(lparams);
        merchantHint.setGravity(Gravity.CENTER);
        merchantHint.setTextColor(Color.RED);
        merchantHint.setTextSize(GSet.getScaleFloat(36));
        merchantHint.setText("請確保商流流道已對齊日常流道");
        title_layout.addView(merchantHint);
        MerchantChuteHintTV = merchantHint;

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
        NextTV.setVisibility(View.GONE);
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

        TextView changeHint = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.rightMargin = GSet.Margin20;
        changeHint.setLayoutParams(lparams);
        changeHint.setGravity(Gravity.CENTER);
        changeHint.setTextColor(Color.RED);
        changeHint.setTextSize(GSet.getScaleFloat(36));
        changeHint.setText("請確保找零流道已對齊日常流道");
        changeHint.setVisibility(View.GONE);
        bottom_layout.addView(changeHint);
        ChangeChuteHintTV = changeHint;

        TextView BackTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        BackTV.setLayoutParams(lparams);
        BackTV.setGravity(Gravity.CENTER);
        BackTV.setTextColor(getDrawablePack().DefBackBtnTextColor);
        setBackground(BackTV, getDefBackBtnBGDrawable());
        BackTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        BackTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        BackTV.setText(getBackArrowLS("getCancel"));
        BackTV.setId(CancelID);
        BackTV.setOnClickListener(onClickListener);
        bottom_layout.addView(BackTV);
//        BackTV.setVisibility(View.GONE);

        BackBTN = BackTV;
        refreshChuteGate();
    }

    private final OnStatusChangeListener chuteStatusListener = new OnStatusChangeListener() {
        @Override
        public void onStatusChange(int device, KioskDeviceStatus obj) {
            if (device != KioskDevice.DeviceLockCtrl || mHandler == null) {
                return;
            }
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    refreshChuteGate();
                }
            });
        }
    };

    private void refreshChuteGate() {
        if (StartBTN == null) {
            return;
        }
        HilleverMachineIo.SensorInputs inputs = null;
        if (SerialCoreManager.instance() != null && SerialCoreManager.instance().DeviceLockCtrlStatus != null) {
            inputs = HilleverMachineIo.fromStatusJson(SerialCoreManager.instance().DeviceLockCtrlStatus.OtherStatus1);
        }
        boolean startOk = HilleverMachineIo.canStartClearing(inputs);
        StartBTN.setEnabled(startOk);
        StartBTN.setAlpha(startOk ? 1f : 0.4f);
        if (MerchantChuteHintTV != null) {
            MerchantChuteHintTV.setVisibility(StartBTN.getVisibility());
        }
        if (!ClearingFinished || BackBTN == null) {
            logChuteGate(inputs, startOk ? "開始可按" : "開始不可按");
            return;
        }
        boolean homeOk = HilleverMachineIo.canFinishClearing(inputs);
        BackBTN.setEnabled(homeOk);
        BackBTN.setAlpha(homeOk ? 1f : 0.4f);
        if (ChangeChuteHintTV != null) {
            ChangeChuteHintTV.setVisibility(View.VISIBLE);
        }
        logChuteGate(inputs, homeOk ? "回首頁可按" : "回首頁不可按");
    }

    private void logChuteGate(HilleverMachineIo.SensorInputs inputs, String action) {
        String line = "清帳流道判斷 " + HilleverMachineIo.describeChuteSwitches(inputs) + " " + action;
        if (line.equals(lastChuteGateLog)) {
            return;
        }
        lastChuteGateLog = line;
        saveICheckLog(line);
    }

    private void markClearingFinished() {
        ClearingFinished = true;
        refreshChuteGate();
    }

    private OnClickListener onClickListener = new OnClickListener() {
        @Override
        public void onClick(View view) {
            refreshNewIdleTime();
            switch (view.getId()) {
                case CancelID:
                    if (ClearingFinished && !HilleverMachineIo.canFinishClearing(currentChuteInputs())) {
                        return;
                    }
                    MainActivity.popBack();
                    break;
                case StartID:
                    if (!HilleverMachineIo.canStartClearing(currentChuteInputs())) {
                        return;
                    }
                    BackBTN.setVisibility(View.GONE);
                    StartBTN.setVisibility(View.GONE);
                    if (MerchantChuteHintTV != null) {
                        MerchantChuteHintTV.setVisibility(View.GONE);
                    }
                    startSettle();
                    break;
                case NextID:
                    NextBTN.setVisibility(View.GONE);
                    goConfirmPatchFinishTest();
                    break;
            }
        }
    };

    private synchronized void startSettle() {
        if (!StartBTN.isEnabled()) {
            return;
        }
        StartBTN.setEnabled(false);
        releaseAllIdleTimer();

        { // 收下回收箱
            ActionPackage ap = new ActionPackage();
            SerialCoreManager.addMainBillDispenseAction(SerialCoreManager.SerialAction.BillCollectJCM, ap);
        }
        { // 退幣1元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin1DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        { // 退幣5元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin5DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        { // 退幣10元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin10DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        { // 退幣50元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin50DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
    }


    public void goConfirmPatchFinishTest() {
        MainActivity.popBack();
        ConfirmPatchFinishFragment fm = new ConfirmPatchFinishFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, ConfirmPatchFinishFragment.class);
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
        title_tv.setText(getLString("getDevice"));
        title_tv.setPadding(GSet.Margin20, 0, 0, 0);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getAmount"));
        title_tv.setPadding(0, 0, 0, 0);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getMoney"));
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
        title_tv.setText(getLString("getTotalMoney"));
        title_tv.setPadding(GSet.Margin50, 0, 0, 0);
        bottom_right_layout.addView(title_tv);

        TotalAmountSumTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        TotalAmountSumTV.setLayoutParams(lparams);
        TotalAmountSumTV.setTextColor(getNormalTextColor());
        TotalAmountSumTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        TotalAmountSumTV.setPadding(GSet.Margin20, 0, 0, 0);
        bottom_right_layout.addView(TotalAmountSumTV);

    }


    private View[] addPackageRow(String name, String value) {
        View[] vs = getPackageRow();
        ((TextView) vs[1]).setText(name);
        ((TextView) vs[2]).setText("$" + getMoneyString(value));
        SVContentLayout.addView(vs[0]);
        return vs;
    }

    public int getStrStock(int id) {
        int v = 0;
        try {
            v = Integer.parseInt(GPref.getPrefString(mContext, id, "0"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return v;
    }

    public int getCashValue(int id, int value) {
        return getStrStock(id) * value;
    }

    public String getValueStr(int v) {
        return getValueStr(v, false);
    }

    public String getValueStr(int v, boolean finish) {
        return "$" + getMoneyString(v) + (finish ? "(已備)" : "");
    }

    private void initValue() {

        TradeStartTime = GDate.GetDateTime();
        MerchantTradeNo = ICheckApplication.getMerchantTradeNo();

        Coin1NPOAmount = getStrStock(R.string.pref_one_coin_count);
        Coin5NPOAmount = getStrStock(R.string.pref_five_coin_count);
        Coin10NPOAmount = getStrStock(R.string.pref_ten_coin_count);
        Coin50NPOAmount = getStrStock(R.string.pref_fifty_coin_count);

        View[] vs = null;
        vs = addPackageRow("1元硬幣", "0");
        Coin1TV = (TextView) vs[2];
        Coin1AmountTV = (TextView) vs[3];
        vs = addPackageRow("5元硬幣", "0");
        Coin5TV = (TextView) vs[2];
        Coin5AmountTV = (TextView) vs[3];
        vs = addPackageRow("10元硬幣", "0");
        Coin10TV = (TextView) vs[2];
        Coin10AmountTV = (TextView) vs[3];
        vs = addPackageRow("50元硬幣", "0");
        Coin50TV = (TextView) vs[2];
        Coin50AmountTV = (TextView) vs[3];
        vs = addPackageRow("循環找鈔箱1", "0");
        UBABox1TV = (TextView) vs[2];
        UBABox1AmountTV = (TextView) vs[3];
        vs = addPackageRow("循環找鈔箱2", "0");
        UBABox2TV = (TextView) vs[2];
        UBABox2AmountTV = (TextView) vs[3];
        vs = addPackageRow("循環找鈔箱3", "0");
        UBABox3TV = (TextView) vs[2];
        UBABox3AmountTV = (TextView) vs[3];
        vs = addPackageRow("循環找鈔箱4", "0");
        UBABox4TV = (TextView) vs[2];
        UBABox4AmountTV = (TextView) vs[3];
        vs = addPackageRow("循環現金箱", "0");
        UBACashBoxTV = (TextView) vs[2];
        UBACashBoxAmountTV = (TextView) vs[3];
        vs = addPackageRow("收鈔現金箱", "0");
        DBVCashBoxTV = (TextView) vs[2];
        DBVCashBoxAmountTV = (TextView) vs[3];
        vs = addPackageRow("備用找鈔箱1", "0");
        F53Box1TV = (TextView) vs[2];
        F53Box1AmountTV = (TextView) vs[3];
        vs = addPackageRow("備用找鈔箱2", "0");
        F53Box2TV = (TextView) vs[2];
        F53Box2AmountTV = (TextView) vs[3];

//        int[] jcm_csts_reserve = new int[4];
//        int[] coins_reserve = new int[4];
//        try {
//            jcm_csts_reserve[0] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_main_bill_dispense_cassette_1_count, "0"));
//            jcm_csts_reserve[1] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_main_bill_dispense_cassette_2_count, "0"));
//            jcm_csts_reserve[2] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_main_bill_dispense_cassette_3_count, "0"));
//            jcm_csts_reserve[3] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_main_bill_dispense_cassette_4_count, "0"));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        try {
//            coins_reserve[0] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_one_coin_count, "0"));
//            coins_reserve[1] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_five_coin_count, "0"));
//            coins_reserve[2] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_ten_coin_count, "0"));
//            coins_reserve[3] = Integer.parseInt(GPref.getPrefString(ICheckApplication.instance(),
//                    R.string.pref_fifty_coin_count, "0"));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        int uba_amount = 0;
        int uba_total = 0;
        int uba_100_amount = getStrStock(R.string.pref_main_bill_100_count);
        uba_amount += uba_100_amount;
        uba_total += uba_100_amount * 100;
        int uba_500_amount = getStrStock(R.string.pref_main_bill_500_count);
        uba_amount += uba_500_amount;
        uba_total += uba_500_amount * 500;
        int uba_1000_amount = getStrStock(R.string.pref_main_bill_1000_count);
        uba_amount += uba_1000_amount;
        uba_total += uba_1000_amount * 1000;
        UBACashBoxTV.setText(getValueStr(uba_total));
        UBACashBoxAmountTV.setText(String.valueOf(uba_amount));
        UBACashBoxTotal = uba_total;

        int dbv_amount = 0;
        String v = null;
        int dbv_total = 0;
        int dbv_100_amount = getStrStock(R.string.pref_bill_100_count);
        dbv_amount += dbv_100_amount;
        dbv_total += dbv_100_amount * 100;
        int dbv_500_amount = getStrStock(R.string.pref_bill_500_count);
        dbv_amount += dbv_500_amount;
        dbv_total += dbv_500_amount * 500;
        int dbv_1000_amount = getStrStock(R.string.pref_bill_1000_count);
        dbv_amount += dbv_1000_amount;
        dbv_total += dbv_1000_amount * 1000;
        DBVCashBoxTV.setText(getValueStr(dbv_total, true));
        DBVCashBoxAmountTV.setText(String.valueOf(dbv_amount));
        DBVCashBoxTotal = dbv_total;

        int f53_box1_amount = getStrStock(R.string.pref_bill_dispense_cassette_1_count);
        int f53_box1_total = f53_box1_amount * F53CstAmounts[0];
        F53Box1TV.setText(getValueStr(f53_box1_total, true));
        F53Box1Total = f53_box1_total;
        F53Box1AmountTV.setText(String.valueOf(f53_box1_amount));

        int f53_box2_amount = getStrStock(R.string.pref_bill_dispense_cassette_2_count);
        int f53_box2_total = f53_box2_amount * F53CstAmounts[1];
        F53Box2TV.setText(getValueStr(f53_box2_total, true));
        F53Box2Total = f53_box2_total;
        F53Box2AmountTV.setText(String.valueOf(f53_box2_amount));

        mSAPack.DBVBill100Amount = dbv_100_amount;
        mSAPack.DBVBill100Value = dbv_100_amount * 100;

        mSAPack.DBVBill500Amount = dbv_500_amount;
        mSAPack.DBVBill500Value = dbv_500_amount * 500;

        mSAPack.DBVBill1000Amount = dbv_1000_amount;
        mSAPack.DBVBill1000Value = dbv_1000_amount * 1000;

        mSAPack.F53Box1Amount = f53_box1_amount;
        mSAPack.F53Box1Currency = F53CstAmounts[0];
        mSAPack.F53Box1Value = f53_box1_amount * F53CstAmounts[0];

        mSAPack.F53Box2Amount = f53_box2_amount;
        mSAPack.F53Box2Currency = F53CstAmounts[1];
        mSAPack.F53Box2Value = f53_box2_amount * F53CstAmounts[1];


        int total = uba_total + dbv_total + f53_box1_total + f53_box2_total;
        TotalAmountSumTV.setText(getValueStr(total));

        BackBTN.setText(getBackArrowLS("getHome"));

//        if (TotalAboutToPay > 0) {
//            if (isNeedEnableBackupReceiver()) {
//                IsMainReceiveBillEnd = true;
//                SerialCoreManager.instance().setBackupMoneyStatus(SerialCoreManager.MONEY_STATUS_RECEIVE_MONEY);
//            } else {
//                IsReceiveBillEnd = true;
//                SerialCoreManager.instance().setMoneyStatus(SerialCoreManager.MONEY_STATUS_RECEIVE_MONEY);
//            }
//            NextBTN.setVisibility(View.GONE);
//        }

        refreshShowMoney();

    }

    public int F53Box1Total;
    public int F53Box2Total;
    public int DBVCashBoxTotal;
    public int UBACashBoxTotal;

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
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    public void refreshShowMoney() {
        try {
            depositLock.lock();

            int uba_amount = 0;
            int uba_total = 0;
            int uba_100_amount = getStrStock(R.string.pref_main_bill_100_count);
            uba_amount += uba_100_amount;
            uba_total += uba_100_amount * 100;
            int uba_500_amount = getStrStock(R.string.pref_main_bill_500_count);
            uba_amount += uba_500_amount;
            uba_total += uba_500_amount * 500;
            int uba_1000_amount = getStrStock(R.string.pref_main_bill_1000_count);
            uba_amount += uba_1000_amount;
            uba_total += uba_1000_amount * 1000;
            if (!isUBABox1Collected && UBABox1CollectStatus != null) {
                uba_amount += UBABox1CollectStatus.mMoneyStatus.Cst1_Collection_Count;
                uba_total += UBABox1CollectStatus.mMoneyStatus.TotalMoney;
            }
            if (!isUBABox2Collected && UBABox2CollectStatus != null) {
                uba_amount += UBABox2CollectStatus.mMoneyStatus.Cst2_Collection_Count;
                uba_total += UBABox2CollectStatus.mMoneyStatus.TotalMoney;
            }
            if (!isUBABox3Collected && UBABox3CollectStatus != null) {
                uba_amount += UBABox3CollectStatus.mMoneyStatus.Cst3_Collection_Count;
                uba_total += UBABox3CollectStatus.mMoneyStatus.TotalMoney;
            }
            if (!isUBABox4Collected && UBABox4CollectStatus != null) {
                uba_amount += UBABox4CollectStatus.mMoneyStatus.Cst4_Collection_Count;
                uba_total += UBABox4CollectStatus.mMoneyStatus.TotalMoney;
            }
            UBACashBoxTV.setText(getValueStr(uba_total, isUBABox1Collected && isUBABox2Collected && isUBABox3Collected && isUBABox4Collected));
            UBACashBoxAmountTV.setText(String.valueOf(uba_amount));
            UBACashBoxTotal = uba_total;

            int coin1_total = 0;
            int coin5_total = 0;
            int coin10_total = 0;
            int coin50_total = 0;

            int coin1_amount = 0;
            int coin5_amount = 0;
            int coin10_amount = 0;
            int coin50_amount = 0;

            if (Coin1CollectTempStatus != null) {
                coin1_total += Coin1CollectTempStatus.TotalMoney;
                coin1_amount += Coin1CollectTempStatus.Coin_1_Count;
            }
            if (Coin5CollectTempStatus != null) {
                coin5_total += Coin5CollectTempStatus.TotalMoney;
                coin5_amount += Coin5CollectTempStatus.Coin_5_Count;
            }
            if (Coin10CollectTempStatus != null) {
                coin10_total += Coin10CollectTempStatus.TotalMoney;
                coin10_amount += Coin10CollectTempStatus.Coin_10_Count;
            }
            if (Coin50CollectTempStatus != null) {
                coin50_total += Coin50CollectTempStatus.TotalMoney;
                coin50_amount += Coin50CollectTempStatus.Coin_50_Count;
            }

            if (Coin1CollectStatus != null) {
                coin1_total += Coin1CollectStatus.TotalMoney;
                coin1_amount += Coin1CollectStatus.Coin_1_Count;
            }
            Coin1TV.setText(getValueStr(coin1_total, IsBackCoin1));

            if (Coin5CollectStatus != null) {
                coin5_total += Coin5CollectStatus.TotalMoney;
                coin5_amount += Coin5CollectStatus.Coin_5_Count;
            }
            Coin5TV.setText(getValueStr(coin5_total, IsBackCoin5));

            if (Coin10CollectStatus != null) {
                coin10_total += Coin10CollectStatus.TotalMoney;
                coin10_amount += Coin10CollectStatus.Coin_10_Count;
            }
            Coin10TV.setText(getValueStr(coin10_total, IsBackCoin10));

            if (Coin50CollectStatus != null) {
                coin50_total += Coin50CollectStatus.TotalMoney;
                coin50_amount += Coin50CollectStatus.Coin_50_Count;
            }
            Coin50TV.setText(getValueStr(coin50_total, IsBackCoin50));


            Coin1AmountTV.setText(String.valueOf(coin1_amount));
            Coin5AmountTV.setText(String.valueOf(coin5_amount));
            Coin10AmountTV.setText(String.valueOf(coin10_amount));
            Coin50AmountTV.setText(String.valueOf(coin50_amount));


            int total = UBACashBoxTotal + DBVCashBoxTotal + F53Box1Total + F53Box2Total + coin1_total + coin5_total + coin10_total + coin50_total;
            TotalAmountSumTV.setText(getValueStr(total));

            if (isUBABox1Collected && isUBABox2Collected && isUBABox3Collected && isUBABox4Collected
                    && IsBackCoin1 && IsBackCoin5 && IsBackCoin10 && IsBackCoin50 && !isSettled) {
                isSettled = true;
                startNewIdleProgress();


//                SettleAccountingPack p_o = new SettleAccountingPack();

                mSAPack.Coin1Amount = coin1_amount;
                mSAPack.Coin1Value = coin1_total;
                mSAPack.Coin5Amount = coin5_amount;
                mSAPack.Coin5Value = coin5_total;
                mSAPack.Coin10Amount = coin10_amount;
                mSAPack.Coin10Value = coin10_total;
                mSAPack.Coin50Amount = coin50_amount;
                mSAPack.Coin50Value = coin50_total;

                if (UBABox1CollectStatus != null) {
                    mSAPack.UBABox1Amount = UBABox1CollectStatus.mMoneyStatus.Cst1_Collection_Count;
                    mSAPack.UBABox1Currency = JCMCstAmounts[0];
                    mSAPack.UBABox1Value = mSAPack.UBABox1Currency * mSAPack.UBABox1Amount;
                }
                if (UBABox2CollectStatus != null) {
                    mSAPack.UBABox2Amount = UBABox2CollectStatus.mMoneyStatus.Cst2_Collection_Count;
                    mSAPack.UBABox2Currency = JCMCstAmounts[1];
                    mSAPack.UBABox2Value = mSAPack.UBABox2Currency * mSAPack.UBABox2Amount;
                }
                if (UBABox3CollectStatus != null) {
                    mSAPack.UBABox3Amount = UBABox3CollectStatus.mMoneyStatus.Cst3_Collection_Count;
                    mSAPack.UBABox3Currency = JCMCstAmounts[2];
                    mSAPack.UBABox3Value = mSAPack.UBABox3Currency * mSAPack.UBABox3Amount;
                }
                if (UBABox4CollectStatus != null) {
                    mSAPack.UBABox4Amount = UBABox4CollectStatus.mMoneyStatus.Cst4_Collection_Count;
                    mSAPack.UBABox4Currency = JCMCstAmounts[3];
                    mSAPack.UBABox4Value = mSAPack.UBABox4Currency * mSAPack.UBABox4Amount;
                }

                mSAPack.UBABill100Amount = uba_100_amount;
                mSAPack.UBABill100Value = 100 * uba_100_amount;
                mSAPack.UBABill500Amount = uba_500_amount;
                mSAPack.UBABill500Value = 500 * uba_500_amount;
                mSAPack.UBABill1000Amount = uba_1000_amount;
                mSAPack.UBABill1000Value = 1000 * uba_1000_amount;

                // 全部庫存歸0
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_ONE_COIN, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_TEN_COIN, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_100, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_500, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_1000, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_MAIN_BILL_100, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_MAIN_BILL_500, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_MAIN_BILL_1000, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST1, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST2, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST3, 0);
                PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST4, 0);

                printRunnable();

//                NextBTN.setVisibility(View.VISIBLE);
//                BackBTN.setVisibility(View.VISIBLE);

            }
//            int wait_pay = TotalAboutToPay - AlreadyPaidMoney;
//            if (wait_pay < 0) {
//                wait_pay = 0;
//            }
        } finally {
            depositLock.unlock();
        }
    }

    public boolean isSettled = false;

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

    // 付款完成
    private void finishPaymentNext(boolean pay) {
        SerialCoreManager.removeOnMoneyListener();
        if (pay) {
            MainActivity.popBack();
        } else {
            MainActivity.popBack();
        }
    }

    /**
     * 退幣
     */
    private void backCoin(int action) {
        System.out.println("backCoin action " + action);
//        NowPaymentStatus = STATUS_BACK_COIN;
//        ChangeMoney = AlreadyPaidMoney;
//        payOut(ChangeMoney, action);
    }

    /**
     * 計算
     */
    private void countReceiveMoney() {
        try {
            System.out.println("countReceiveMoney");
            CashAccountData cash_account_obj = null;
//            if (BillMoneyStatus != null && BillMoneyStatus.TotalMoney > 0) {
//                cash_account_obj = mBillDepositAccountData;
//                cash_account_obj.OrderNo = BookingNo;
//                cash_account_obj.RoomNo = "";
//                cash_account_obj.TransDatetime = GDate.GetDateTime();
//                cash_account_obj.TransType = CashAccountData.TYPE_RECEIVE_BILL;
//                cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
//                cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
//                cash_account_obj.Price = BillMoneyStatus.TotalMoney;
//                cash_account_obj.PaymentTimer = PaymentTimer;
//                StringBuilder sb = new StringBuilder();
//                sb.append("Receive:\n");
//                if (BillMoneyStatus.Bill_100_Count > 0) {
//                    PatchManager.addPatch(mContext,
//                            PatchManager.DEVICE_BILL_100,
//                            BillMoneyStatus.Bill_100_Count);
//                    PatchManager.addDeviceReserve(mContext,
//                            PatchManager.DEVICE_BILL_100,
//                            BillMoneyStatus.Bill_100_Count,
//                            PatchManager.ACTION_ADD);
//                    sb.append("Bill 100:");
//                    sb.append(BillMoneyStatus.Bill_100_Count);
//                    sb.append("\n");
//                    cash_account_obj.Bill_100 += BillMoneyStatus.Bill_100_Count;
//                }
//                if (BillMoneyStatus.Bill_200_Count > 0) {
//                    PatchManager.addPatch(mContext,
//                            PatchManager.DEVICE_BILL_200,
//                            BillMoneyStatus.Bill_200_Count);
//                    PatchManager.addDeviceReserve(mContext,
//                            PatchManager.DEVICE_BILL_200,
//                            BillMoneyStatus.Bill_200_Count,
//                            PatchManager.ACTION_ADD);
//                    sb.append("Bill 200:");
//                    sb.append(BillMoneyStatus.Bill_200_Count);
//                    sb.append("\n");
//                    cash_account_obj.Bill_200 += BillMoneyStatus.Bill_200_Count;
//                }
//                if (BillMoneyStatus.Bill_500_Count > 0) {
//                    PatchManager.addPatch(mContext,
//                            PatchManager.DEVICE_BILL_500,
//                            BillMoneyStatus.Bill_500_Count);
//                    PatchManager.addDeviceReserve(mContext,
//                            PatchManager.DEVICE_BILL_500,
//                            BillMoneyStatus.Bill_500_Count,
//                            PatchManager.ACTION_ADD);
//                    sb.append("Bill 500:");
//                    sb.append(BillMoneyStatus.Bill_500_Count);
//                    sb.append("\n");
//                    cash_account_obj.Bill_500 += BillMoneyStatus.Bill_500_Count;
//                }
//                if (BillMoneyStatus.Bill_1000_Count > 0) {
//                    PatchManager.addPatch(mContext,
//                            PatchManager.DEVICE_BILL_1000,
//                            BillMoneyStatus.Bill_1000_Count);
//                    PatchManager.addDeviceReserve(mContext,
//                            PatchManager.DEVICE_BILL_1000,
//                            BillMoneyStatus.Bill_1000_Count,
//                            PatchManager.ACTION_ADD);
//                    sb.append("Bill 1000:");
//                    sb.append(BillMoneyStatus.Bill_1000_Count);
//                    sb.append("\n");
//                    cash_account_obj.Bill_1000 += BillMoneyStatus.Bill_1000_Count;
//                }
//                if (BillMoneyStatus.Bill_2000_Count > 0) {
//                    PatchManager.addPatch(mContext,
//                            PatchManager.DEVICE_BILL_2000,
//                            BillMoneyStatus.Bill_2000_Count);
//                    PatchManager.addDeviceReserve(mContext,
//                            PatchManager.DEVICE_BILL_2000,
//                            BillMoneyStatus.Bill_2000_Count,
//                            PatchManager.ACTION_ADD);
//                    sb.append("Bill 2000:");
//                    sb.append(BillMoneyStatus.Bill_2000_Count);
//                    sb.append("\n");
//                    cash_account_obj.Bill_2000 += BillMoneyStatus.Bill_2000_Count;
//                }
//                if (BillMoneyStatus.Bill_5000_Count > 0) {
//                    PatchManager.addPatch(mContext,
//                            PatchManager.DEVICE_BILL_5000,
//                            BillMoneyStatus.Bill_5000_Count);
//                    PatchManager.addDeviceReserve(mContext,
//                            PatchManager.DEVICE_BILL_5000,
//                            BillMoneyStatus.Bill_5000_Count,
//                            PatchManager.ACTION_ADD);
//                    sb.append("Bill 5000:");
//                    sb.append(BillMoneyStatus.Bill_5000_Count);
//                    sb.append("\n");
//
//                    cash_account_obj.Bill_5000 += BillMoneyStatus.Bill_5000_Count;
//                }
//                if (BillMoneyStatus.Bill_10000_Count > 0) {
//                    PatchManager.addPatch(mContext,
//                            PatchManager.DEVICE_BILL_10000,
//                            BillMoneyStatus.Bill_10000_Count);
//                    PatchManager.addDeviceReserve(mContext,
//                            PatchManager.DEVICE_BILL_10000,
//                            BillMoneyStatus.Bill_10000_Count,
//                            PatchManager.ACTION_ADD);
//                    sb.append("Bill 10000:");
//                    sb.append(BillMoneyStatus.Bill_10000_Count);
//                    sb.append("\n");
//
//                    cash_account_obj.Bill_10000 += BillMoneyStatus.Bill_10000_Count;
//                }
//
//
//                try {
//                    sb.append("Total:" + BillMoneyStatus.TotalMoney);
//                    BaseFragment.saveICheckLog(sb.toString());
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//                System.out.println("NewCashAccountLogRunnable");
//
//                try {
////                    ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//
//            if (CoinMoneyStatus != null && CoinMoneyStatus.TotalMoney > 0) {
//                cash_account_obj = mCoinDepositAccountData;
//                cash_account_obj.OrderNo = BookingNo;
//                cash_account_obj.RoomNo = "";
//                cash_account_obj.TransDatetime = GDate.GetDateTime();
//                cash_account_obj.TransType = CashAccountData.TYPE_RECEIVE_COIN;
//                cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
//                cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
//                cash_account_obj.Price = CoinMoneyStatus.TotalMoney;
//                cash_account_obj.PaymentTimer = PaymentTimer;
//                StringBuilder sb = new StringBuilder();
//                sb.append("Receive:\n");
//                if (CoinMoneyStatus.Coin_1_Count > 0) {
//                    sb.append("Coin 1:");
//                    sb.append(CoinMoneyStatus.Coin_1_Count);
//                    sb.append("\n");
//                    cash_account_obj.Coin_1 += CoinMoneyStatus.Coin_1_Count;
////                    switch (ICheckApplication.Param_CashModule) {
////                        case KioskSys.CASH_MODULE_HYC_JCM03_002E: {
////                            PatchManager.addPatch(mContext,
////                                    PatchManager.DEVICE_BACK_ONE_COIN,
////                                    CoinMoneyStatus.Coin_1_Count);
////                            PatchManager.addDeviceReserve(mContext,
////                                    PatchManager.DEVICE_BACK_ONE_COIN,
////                                    CoinMoneyStatus.Coin_1_Count,
////                                    PatchManager.ACTION_ADD);
////                            break;
////                        }
////                    }
//                }
//                if (CoinMoneyStatus.Coin_5_Count > 0) {
//                    sb.append("Coin 5:");
//                    sb.append(CoinMoneyStatus.Coin_5_Count);
//                    sb.append("\n");
//                    cash_account_obj.Coin_5 += CoinMoneyStatus.Coin_5_Count;
////                    switch (ICheckApplication.Param_CashModule) {
////                        case KioskSys.CASH_MODULE_HYC_JCM03_002E: {
////                            PatchManager.addPatch(mContext,
////                                    PatchManager.DEVICE_BACK_FIVE_COIN,
////                                    CoinMoneyStatus.Coin_5_Count);
////                            PatchManager.addDeviceReserve(mContext,
////                                    PatchManager.DEVICE_BACK_FIVE_COIN,
////                                    CoinMoneyStatus.Coin_5_Count,
////                                    PatchManager.ACTION_ADD);
////                            break;
////                        }
////                    }
//                }
//                if (CoinMoneyStatus.Coin_10_Count > 0) {
//                    sb.append("Coin 10:");
//                    sb.append(CoinMoneyStatus.Coin_10_Count);
//                    sb.append("\n");
//                    cash_account_obj.Coin_10 += CoinMoneyStatus.Coin_10_Count;
////                    switch (ICheckApplication.Param_CashModule) {
////                        case KioskSys.CASH_MODULE_HYC_JCM03_002E: {
////                            PatchManager.addPatch(mContext,
////                                    PatchManager.DEVICE_BACK_TEN_COIN,
////                                    CoinMoneyStatus.Coin_10_Count);
////                            PatchManager.addDeviceReserve(mContext,
////                                    PatchManager.DEVICE_BACK_TEN_COIN,
////                                    CoinMoneyStatus.Coin_10_Count,
////                                    PatchManager.ACTION_ADD);
////                            break;
////                        }
////                    }
//                }
//                if (CoinMoneyStatus.Coin_50_Count > 0) {
//                    sb.append("Coin 50:");
//                    sb.append(CoinMoneyStatus.Coin_50_Count);
//                    sb.append("\n");
//                    cash_account_obj.Coin_50 += CoinMoneyStatus.Coin_50_Count;
////                    switch (ICheckApplication.Param_CashModule) {
////                        case KioskSys.CASH_MODULE_HYC_JCM03_002E: {
////                            PatchManager.addPatch(mContext,
////                                    PatchManager.DEVICE_BACK_FIFTY_COIN,
////                                    CoinMoneyStatus.Coin_50_Count);
////                            PatchManager.addDeviceReserve(mContext,
////                                    PatchManager.DEVICE_BACK_FIFTY_COIN,
////                                    CoinMoneyStatus.Coin_50_Count,
////                                    PatchManager.ACTION_ADD);
////                            break;
////                        }
////                    }
//                }
//                if (CoinMoneyStatus.Coin_100_Count > 0) {
//                    sb.append("Coin 100:");
//                    sb.append(CoinMoneyStatus.Coin_100_Count);
//                    sb.append("\n");
//                    cash_account_obj.Coin_100 += CoinMoneyStatus.Coin_100_Count;
//                }
//
//                if (CoinMoneyStatus.Coin_500_Count > 0) {
//                    sb.append("Coin 500:");
//                    sb.append(CoinMoneyStatus.Coin_500_Count);
//                    sb.append("\n");
//                    cash_account_obj.Coin_500 += CoinMoneyStatus.Coin_500_Count;
//                }
//
//                if (CoinMoneyStatus.mCRFStatus != null) {
//                    cash_account_obj.Hopper1 = CoinMoneyStatus.mCRFStatus.DepositACount;
//                    cash_account_obj.Hopper2 = CoinMoneyStatus.mCRFStatus.DepositBCount;
//                    cash_account_obj.Hopper3 = CoinMoneyStatus.mCRFStatus.DepositCCount;
//                    cash_account_obj.Hopper4 = CoinMoneyStatus.mCRFStatus.DepositDCount;
//                    cash_account_obj.Hopper5 = CoinMoneyStatus.mCRFStatus.DepositECount;
//                    cash_account_obj.Hopper6 = CoinMoneyStatus.mCRFStatus.DepositFCount;
//                    cash_account_obj.Hopper7 = CoinMoneyStatus.mCRFStatus.DepositGCount;
//                    cash_account_obj.Hopper8 = CoinMoneyStatus.mCRFStatus.DepositHCount;
//                }
//
//                try {
//                    sb.append("Total:" + CoinMoneyStatus.TotalMoney);
//                    BaseFragment.saveICheckLog(sb.toString());
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//                System.out.println("NewCashAccountLogRunnable");
//
//                try {
////                    ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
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

        int coin_money = (total_money % 100);
        int bill_money = total_money - coin_money;
        int[] f53_csts_reserve = new int[4];
        int[] jcm_csts_reserve = new int[4];
        int[] coins_reserve = new int[4];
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

        F53.F53DispenseCount bill_disp_obj = null;
        F53.F53DispenseCount bill_jcm_disp_obj = null;

        if (isMainBillModuleNormal()) { // 主鈔模組狀態正常才檢查退鈔數量
            try {
                bill_jcm_disp_obj = F53.CountPayment(bill_money, JCMCstType, jcm_csts_reserve);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (bill_jcm_disp_obj != null) {
            if (bill_jcm_disp_obj.isHaveCount) { // 有錢找
                if (bill_jcm_disp_obj.RemainMoney > 0) {
                    bill_jcm_disp_obj = null; // 鈔票不足,不使用主鈔機
                }
            } else {
                bill_jcm_disp_obj = null; // 沒有錢找,不使用主鈔機
            }
        }

        if (bill_jcm_disp_obj == null) { // 主鈔機沒錢找,使用備用找鈔機
            try {
                bill_disp_obj = F53.CountPayment(bill_money, F53CstType, f53_csts_reserve);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        System.out.println("bill_disp_obj:" + (bill_disp_obj != null));

        if (bill_jcm_disp_obj != null && bill_jcm_disp_obj.isHaveCount) {
            System.out.println("bill_jcm_disp_obj.isHaveCount:" + bill_jcm_disp_obj.isHaveCount);
            coin_money += bill_jcm_disp_obj.RemainMoney;
        } else if (bill_disp_obj != null && bill_disp_obj.isHaveCount) {
            System.out.println("bill_disp_obj.isHaveCount:" + bill_disp_obj.isHaveCount);
            coin_money += bill_disp_obj.RemainMoney;
        } else {
            coin_money += bill_money;
        }

        int[] hoppers = null;

        if (coin_money > 0) { // 硬幣退出計算
//            IsBackCoin = true;
            System.out.println("Stock:" + coins_reserve[3] + "," + coins_reserve[2] + "," + coins_reserve[1] + "," + coins_reserve[0]);
            int need_disp_fifty_count = checkEnoughMoney(coins_reserve[3], coin_money / 50);
            coin_money -= need_disp_fifty_count * 50;
            int need_disp_ten_count = checkEnoughMoney(coins_reserve[2], coin_money / 10);
            coin_money -= need_disp_ten_count * 10;
            int need_disp_five_count = checkEnoughMoney(coins_reserve[1], coin_money / 5);
            coin_money -= need_disp_five_count * 5;
            int need_disp_one_count = coin_money;
            coin_money -= need_disp_one_count;

            if (coin_money > 0) {
                // 跳出無錢可找異常
                return;
            }

            if (need_disp_one_count > 0) {
                ActionPackage ap = new ActionPackage();
                ap.Obj1 = need_disp_one_count;
                ap.Obj3 = action;
                SerialCoreManager.addCoin1DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
            }
            if (need_disp_five_count > 0) {
                ActionPackage ap = new ActionPackage();
                ap.Obj1 = need_disp_five_count;
                ap.Obj3 = action;
                SerialCoreManager.addCoin5DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
            }
            if (need_disp_ten_count > 0) {
                ActionPackage ap = new ActionPackage();
                ap.Obj1 = need_disp_ten_count;
                ap.Obj3 = action;
                SerialCoreManager.addCoin10DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
            }
            if (need_disp_fifty_count > 0) {
                ActionPackage ap = new ActionPackage();
                ap.Obj1 = need_disp_fifty_count;
                ap.Obj3 = action;
                SerialCoreManager.addCoin50DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
            }

//            switch (ICheckApplication.Param_CashModuleMode) {
//                case SysParam.CASH_MODULE_MODE_FENGCHEN_VEGA_PRO:
//                    int[] now_counts = new int[8];
//                    now_counts[0] = PatchManager.getDeviceReserve(PatchManager.DEVICE_BACK_ONE_COIN);
//                    now_counts[1] = PatchManager.getDeviceReserve(PatchManager.DEVICE_BACK_FIVE_COIN);
//                    now_counts[2] = PatchManager.getDeviceReserve(PatchManager.DEVICE_BACK_TEN_COIN);
//                    now_counts[3] = PatchManager.getDeviceReserve(PatchManager.DEVICE_BACK_FIFTY_COIN);
//                    hoppers = FCH6Tools.getTWDDispense(coin_money, now_counts);
//                    if (hoppers == null) {
//                        hoppers = new int[8];
//                    }
//                    break;
//                case SysParam.CASH_MODULE_MODE_CRF_IPRORC:
//                case SysParam.CASH_MODULE_MODE_CRF_UBAPRO:
//                case SysParam.CASH_MODULE_MODE_CRF_VEGA_PRO:
//                case SysParam.CASH_MODULE_MODE_CRF_JCM_F53:
//                    hoppers = DCS0003.getTWDDispenseCustom(ICheckApplication.getCRFHopperSettings(),
//                            coin_money, SerialCoreManager.instance().NowCRFCoinsCount);
//                    if (hoppers == null) {
//                        hoppers = new int[8];
//                        hoppers[7] = 1;
//                    }
//                    break;
//                case SysParam.CASH_MODULE_MODE_JCM_RCR8300:
//                    hoppers = DCS0003.getTWDDispenseCustom(ICheckApplication.getCRFHopperSettings(),
//                            coin_money, SerialCoreManager.instance().NowCRFCoinsCount);
//                    if (hoppers == null) {
//                        hoppers = new int[8];
//                    }
//                    break;
//            }


            try {
//                StringBuilder sb = new StringBuilder();
//                switch (ICheckApplication.Param_CashModuleMode) {
//                    case SysParam.CASH_MODULE_MODE_FENGCHEN_VEGA_PRO:
//                        int[] denominations = ICheckApplication.getFCH6HopperSettings();
//                        for (int i = 0; i < 4; i++) {
//                            if (hoppers[i] > 0) {
//                                if (sb.length() > 0) {
//                                    sb.append("、");
//                                }
//                                sb.append(denominations[i] + ":" + hoppers[i]);
//                            }
//                        }
//                        break;
//                    case SysParam.CASH_MODULE_MODE_CRF_IPRORC:
//                    case SysParam.CASH_MODULE_MODE_CRF_UBAPRO:
//                    case SysParam.CASH_MODULE_MODE_CRF_VEGA_PRO:
//                    case SysParam.CASH_MODULE_MODE_CRF_JCM_F53:
//                    case SysParam.CASH_MODULE_MODE_JCM_RCR8300:
//                        for (int i = 0; i < hoppers.length; i++) {
//                            if (hoppers[i] > 0) {
//                                if (sb.length() > 0) {
//                                    sb.append("、");
//                                }
//                                sb.append("H" + (i + 1) + ":" + hoppers[i]);
//                            }
//                        }
//                        break;
//                }
//                BaseFragment.saveICheckLog("付款任務:" + MerchantTradeNo + " 準備退出硬幣 " + sb.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }

            ActionPackage ap = new ActionPackage();
            ap.Obj1 = hoppers;
            ap.Obj3 = action;
//            switch (ICheckApplication.Param_CashModuleMode) {
//                case SysParam.CASH_MODULE_MODE_FENGCHEN_VEGA_PRO:
//                    SerialCoreManager.addRS232CRFSerialAction(SerialCoreManager.SerialAction.BackCoinFCH6, ap);
//                    break;
//                case SysParam.CASH_MODULE_MODE_JCM_RCR8300:
//                    break;
//                case SysParam.CASH_MODULE_MODE_CRF_IPRORC:
//                case SysParam.CASH_MODULE_MODE_CRF_UBAPRO:
//                case SysParam.CASH_MODULE_MODE_CRF_VEGA_PRO:
//                case SysParam.CASH_MODULE_MODE_CRF_JCM_F53:
//                    SerialCoreManager.addRS232CRFSerialAction(SerialCoreManager.SerialAction.BackCoinCRFCustomNew, ap);
//                    break;
//            }
        }

        if (bill_disp_obj != null && bill_disp_obj.isHaveCount) {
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

    // 包裹行列布局
    public View[] getPackageRow() {
        LinearLayout.LayoutParams lparams = null;
        RelativeLayout.LayoutParams rparams = null;

        View[] vs = new View[4];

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
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getDrawablePack().PackageRowTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(MSubTitleSize));
        row_layout.addView(title_tv);
        vs[3] = title_tv;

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
        if (ClearingFinished && !HilleverMachineIo.canFinishClearing(currentChuteInputs())) {
            return;
        }
        MainActivity.popBack();
    }


    @Override
    public void onResume() {
        super.onResume();
        lastChuteGateLog = null;
        SerialCoreManager.setOnStatusChangeListener(chuteStatusListener);
        refreshChuteGate();
        startNewIdleProgress();
    }

    @Override
    public void onPause() {
        SerialCoreManager.removeOnStatusChangeListener(chuteStatusListener);
        super.onPause();
    }

    private HilleverMachineIo.SensorInputs currentChuteInputs() {
        if (SerialCoreManager.instance() == null || SerialCoreManager.instance().DeviceLockCtrlStatus == null) {
            return null;
        }
        return HilleverMachineIo.fromStatusJson(SerialCoreManager.instance().DeviceLockCtrlStatus.OtherStatus1);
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


    public TextView getUBABox(int space) {
        switch (space) {
            case 1:
                return UBABox1TV;
            case 2:
                return UBABox2TV;
            case 3:
                return UBABox3TV;
            case 4:
                return UBABox4TV;
            default:
                return null;
        }
    }

    public TextView getUBABoxAmount(int space) {
        switch (space) {
            case 1:
                return UBABox1AmountTV;
            case 2:
                return UBABox2AmountTV;
            case 3:
                return UBABox3AmountTV;
            case 4:
                return UBABox4AmountTV;
            default:
                return null;
        }
    }


    public void setUBABoxCollected(int space) {
        switch (space) {
            case 1:
                isUBABox1Collected = true;
                break;
            case 2:
                isUBABox2Collected = true;
                break;
            case 3:
                isUBABox3Collected = true;
                break;
            case 4:
                isUBABox4Collected = true;
                break;
            default:
                break;
        }
    }

    private OnMoneyListener mOnMoneyListener = new OnMoneyListener() {

        @Override
        public void onReceiveCoinEnd() {
        }

        @Override
        public void onReceiveBillEnd() {
        }

        @Override
        public void onBillDispense(HotelModuleTools.BillDispenseStatusF53 pos, int action) {
        }

        @Override
        public void onBillDispensing(HotelModuleTools.PayOutStatusCRF pos) {

        }

        @Override
        public void onReceiveCoinStatus(HotelModuleTools.MoneyStatus money) {

        }

        @Override
        public void onReceiveBill(HotelModuleTools.MoneyStatus money) {
        }

        @Override
        public void onReceiveCoin(HotelModuleTools.MoneyStatus money) {
        }

        @Override
        public void onCoinDispensing(int type, HotelModuleTools.MoneyStatus money) {
            System.out.println("Settle CASH onCoinDispensing " + type);
            doCoinDispensing(type, money);

        }

        @Override
        public void onCoinDispense(int type, HotelModuleTools.MoneyStatus money, int action) {
            System.out.println("Settle CASH onCoinDispense " + type);
            doCoinDispense(type, money);
        }

        @Override
        public void onMainReceiveBill(HotelModuleTools.MoneyStatus money) {
        }

        @Override
        public void onMainReceiveBillEnd() {
        }

        @Override
        public void onMainBillDispense(HotelModuleTools.PayOutStatusCRF pos, int action) {
        }

        @Override
        public void onMainBillDispensing(HotelModuleTools.PayOutStatusCRF pos) {

        }

        @Override
        public void onBillCollect(int space, HotelModuleTools.PayOutStatusCRF pos) {
            try {
                if (pos.mMoneyStatus != null) {
                    if (pos.mMoneyStatus.Cst1_Collection_Count > 0) {
                        addBillReserve(JCMCstAmounts[0], pos.mMoneyStatus.Cst1_Collection_Count);
                    }
                    if (pos.mMoneyStatus.Cst2_Collection_Count > 0) {
                        addBillReserve(JCMCstAmounts[1], pos.mMoneyStatus.Cst2_Collection_Count);
                    }
                    if (pos.mMoneyStatus.Cst3_Collection_Count > 0) {
                        addBillReserve(JCMCstAmounts[2], pos.mMoneyStatus.Cst3_Collection_Count);
                    }
                    if (pos.mMoneyStatus.Cst4_Collection_Count > 0) {
                        addBillReserve(JCMCstAmounts[3], pos.mMoneyStatus.Cst4_Collection_Count);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            setUBABoxCollected(space);
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    doBillCollect(space, pos, true);
                    refreshShowMoney();
                }
            });
        }

        @Override
        public void onBillCollecting(int space, HotelModuleTools.PayOutStatusCRF pos) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    doBillCollect(space, pos, true);
                    refreshShowMoney();
                }
            });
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

    private void doBillCollect(int space, HotelModuleTools.PayOutStatusCRF pos, boolean is_finish) {
        try {
            if (pos.BackMoneyStatus == SerialCoreManager.COLLECT_MONEY_STATUS_FAIL_AND_END) {
                getUBABox(space).setText("失敗");
            } else {
                getUBABox(space).setText((pos.PayoutTotal > 0 ? "-" : "") + getValueStr(pos.PayoutTotal, is_finish));
            }
            switch (space) {
                case 1:
                    UBABox1AmountTV.setText(String.valueOf(-pos.mMoneyStatus.Cst1_Collection_Count));
                    UBABox1CollectStatus = pos;
                    break;
                case 2:
                    UBABox2AmountTV.setText(String.valueOf(-pos.mMoneyStatus.Cst2_Collection_Count));
                    UBABox2CollectStatus = pos;
                    break;
                case 3:
                    UBABox3AmountTV.setText(String.valueOf(-pos.mMoneyStatus.Cst3_Collection_Count));
                    UBABox3CollectStatus = pos;
                    break;
                case 4:
                    UBABox4AmountTV.setText(String.valueOf(-pos.mMoneyStatus.Cst4_Collection_Count));
                    UBABox4CollectStatus = pos;
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void doCoinDispensing(int type, HotelModuleTools.MoneyStatus money) {
        try {
            dispenseLock.lock();
            switch (type) {
                case KioskDevice.DeviceBackCoin1:
                    Coin1CollectTempStatus = money;
                    break;
                case KioskDevice.DeviceBackCoin5:
                    Coin5CollectTempStatus = money;
                    break;
                case KioskDevice.DeviceBackCoin10:
                    Coin10CollectTempStatus = money;
                    break;
                case KioskDevice.DeviceBackCoin50:
                    Coin50CollectTempStatus = money;
                    break;
            }
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    refreshShowMoney();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dispenseLock.unlock();
        }
    }

    private void doCoinDispense(int type, HotelModuleTools.MoneyStatus money) {
        try {
            dispenseLock.lock();
            switch (type) {
                case KioskDevice.DeviceBackCoin1:
                    if (Coin1CollectStatus == null) {
                        Coin1CollectStatus = money;
                    } else {
                        Coin1CollectStatus.add(money);
                    }
                    Coin1CollectTempStatus = null;
//                    if (Coin1NPOAmount > 0) {
//                        if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
//                            JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
//                            if (o.CoinsUnpaid > 0) { // 沒退出數量大於0
//                                IsBackCoin1 = true;
//                            } else { // 繼續退出
//                                ActionPackage ap = new ActionPackage();
//                                ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//                                ap.Obj3 = 0;
//                                SerialCoreManager.addCoin1DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//                            }
//                        } else { // 庫存大於0，但退出失敗
//                            IsBackCoin1 = true; // 停止
//                        }
//                    } else { // 庫存為0，且退出失敗
                    if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
                        JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
                        if (o.CoinsUnpaid == 0 && o.CoinsPaid > 0) { // 沒退出數量大於0
                            ActionPackage ap = new ActionPackage();
                            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
                            ap.Obj3 = 0;
                            SerialCoreManager.addCoin1DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
                        } else { // 繼續退出
                            IsBackCoin1 = true;
                        }
                    } else { // 庫存大於0，但退出失敗
                        IsBackCoin1 = true; // 停止
                    }
//                    }
                    break;
                case KioskDevice.DeviceBackCoin5:
//                    if (Coin5CollectStatus == null) {
//                        Coin5CollectStatus = money;
//                    } else {
//                        Coin5CollectStatus.add(money);
//                    }
//                    Coin5CollectTempStatus = null;
//                    if (Coin5NPOAmount > 0) {
//                        if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
//                            JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
//                            if (o.CoinsUnpaid > 0) { // 沒退出數量大於0
//                                IsBackCoin5 = true;
//                            } else { // 繼續退出
//                                ActionPackage ap = new ActionPackage();
//                                ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//                                ap.Obj3 = 0;
//                                SerialCoreManager.addCoin5DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//                            }
//                        } else { // 庫存大於0，但退出失敗
//                            IsBackCoin5 = true; // 停止
//                        }
//                    } else {
                    if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
                        JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
                        if (o.CoinsUnpaid == 0 && o.CoinsPaid > 0) { // 沒退出數量大於0
                            ActionPackage ap = new ActionPackage();
                            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
                            ap.Obj3 = 0;
                            SerialCoreManager.addCoin5DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
                        } else { // 繼續退出
                            IsBackCoin5 = true;
                        }
                    } else { // 庫存大於0，但退出失敗
                        IsBackCoin5 = true; // 停止
                    }
//                    }
                    break;
                case KioskDevice.DeviceBackCoin10:
                    if (Coin10CollectStatus == null) {
                        Coin10CollectStatus = money;
                    } else {
                        Coin10CollectStatus.add(money);
                    }
                    Coin10CollectTempStatus = null;
//                    if (Coin10NPOAmount > 0) {
//                        System.out.println("SETTLE DeviceBackCoin10 MoneyStatus:" + money.MoneyStatus);
//                        if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
//                            JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
//                            System.out.println("SETTLE DeviceBackCoin10 CoinsUnpaid:" + o.CoinsUnpaid);
//                            if (o.CoinsUnpaid > 0) { // 沒退出數量大於0
//                                IsBackCoin10 = true;
//                            } else { // 繼續退出
//                                ActionPackage ap = new ActionPackage();
//                                ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//                                ap.Obj3 = 0;
//                                SerialCoreManager.addCoin10DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//                            }
//                        } else { // 庫存大於0，但退出失敗
//                            IsBackCoin10 = true; // 停止
//                        }
//                    } else {
                    if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
                        JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
                        if (o.CoinsUnpaid == 0 && o.CoinsPaid > 0) { // 沒退出數量大於0
                            ActionPackage ap = new ActionPackage();
                            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
                            ap.Obj3 = 0;
                            SerialCoreManager.addCoin10DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
                        } else { // 繼續退出
                            IsBackCoin10 = true;
                        }
                    } else {
                        IsBackCoin10 = true;
                    }
//                    }
                    break;
                case KioskDevice.DeviceBackCoin50:
                    if (Coin50CollectStatus == null) {
                        Coin50CollectStatus = money;
                    } else {
                        Coin50CollectStatus.add(money);
                    }
                    Coin50CollectTempStatus = null;
//                    if (Coin50NPOAmount > 0) {
//                        if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
//                            JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
//                            if (o.CoinsUnpaid > 0) { // 沒退出數量大於0
//                                IsBackCoin50 = true;
//                            } else { // 繼續退出
//                                ActionPackage ap = new ActionPackage();
//                                ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//                                ap.Obj3 = 0;
//                                SerialCoreManager.addCoin50DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//                            }
//                        } else { // 庫存大於0，但退出失敗
//                            IsBackCoin50 = true; // 停止
//                        }
//                    } else {
                    if (money.MoneyStatus == SerialCoreManager.BACK_MONEY_STATUS_SUCCESS_AND_END) {
                        JCMSH410.JCMSH410Payout o = (JCMSH410.JCMSH410Payout) money.ExtraObj;
                        if (o.CoinsUnpaid == 0 && o.CoinsPaid > 0) { // 沒退出數量大於0
                            ActionPackage ap = new ActionPackage();
                            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
                            ap.Obj3 = 0;
                            SerialCoreManager.addCoin50DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
                        } else { // 繼續退出
                            IsBackCoin50 = true;
                        }
                    } else { // 庫存大於0，但退出失敗
                        IsBackCoin50 = true; // 停止
                    }
//                    }
                    break;
            }
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    refreshShowMoney();
//                        refreshCoinDispense(type, money, action);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dispenseLock.unlock();
        }
    }


    // 退幣完
    private void refreshCoinDispense(int coin_type, HotelModuleTools.MoneyStatus pos, int action) {
        if (pos != null && pos.TotalMoney > 0) {
            try {
                StringBuilder sb = new StringBuilder();
//                switch (coin_type) {
//                    case KioskDevice.DeviceBackCoin1:
//                        AlreadyBackMoney += pos.Coin_1_Count * 1;
//                        PatchManager.subDispense(getActivity(), PatchManager.DEVICE_BACK_ONE_COIN, pos.Coin_1_Count);
//                        PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_BACK_ONE_COIN, pos.Coin_1_Count, PatchManager.ACTION_SUB);
////                        cash_account_obj.Price = pos.PayoutCount * 1;
////                        cash_account_obj.Coin_1 = pos.PayoutCount;
//                        sb.append("Hopper 1:");
//                        sb.append(pos.Coin_1_Count);
//                        sb.append("\n");
//                        break;
//                    case KioskDevice.DeviceBackCoin5:
//                        AlreadyBackMoney += pos.Coin_5_Count * 5;
//                        PatchManager.subDispense(getActivity(), PatchManager.DEVICE_BACK_FIVE_COIN, pos.Coin_5_Count);
//                        PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, pos.Coin_5_Count, PatchManager.ACTION_SUB);
////                        cash_account_obj.Price = pos.Coin_5_Count * 5;
////                        cash_account_obj.Coin_5 = pos.Coin_5_Count;
//                        sb.append("Hopper 5:");
//                        sb.append(pos.Coin_5_Count);
//                        sb.append("\n");
//                        break;
//                    case KioskDevice.DeviceBackCoin10:
//                        AlreadyBackMoney += pos.Coin_10_Count * 10;
//                        PatchManager.subDispense(getActivity(), PatchManager.DEVICE_BACK_TEN_COIN, pos.Coin_10_Count);
//                        PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_BACK_TEN_COIN, pos.Coin_10_Count, PatchManager.ACTION_SUB);
////                        cash_account_obj.Price = pos.Coin_10_Count * 10;
////                        cash_account_obj.Coin_10 = pos.Coin_10_Count;
//                        sb.append("Hopper 10:");
//                        sb.append(pos.Coin_10_Count);
//                        sb.append("\n");
//                        break;
//                    case KioskDevice.DeviceBackCoin50:
//                        AlreadyBackMoney += pos.Coin_50_Count * 50;
//                        PatchManager.subDispense(getActivity(), PatchManager.DEVICE_BACK_FIFTY_COIN, pos.Coin_50_Count);
//                        PatchManager.addDeviceReserve(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, pos.Coin_50_Count, PatchManager.ACTION_SUB);
////                        cash_account_obj.Price = pos.Coin_50_Count * 50;
////                        cash_account_obj.Coin_50 = pos.Coin_50_Count;
//                        sb.append("Hopper 50:");
//                        sb.append(pos.Coin_50_Count);
//                        sb.append("\n");
//                        break;
//                }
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
        boolean is_back_finish = !IsBackCoin1 && !IsBackCoin5 && !IsBackCoin10 && !IsBackCoin50;
//        if (is_back_finish) {
//            if (AlreadyBackMoney >= ChangeMoney) {
//                switch (action) {
//                    case ACTION_PAYMENT_OK:
//                        finishPaymentNext(true);
//                        break;
//                    case ACTION_CANCEL:
//                        finishPaymentNext(false);
//                        break;
//                }
//            } else {
//                StringBuilder sb = new StringBuilder();
//                sb.append("找零失敗處理");
//                int change_money = ChangeMoney - AlreadyBackMoney;// 未找金額
//                switch (action) {
//                    case ACTION_PAYMENT_OK:
//                        finishPaymentNext(true);
//                        break;
//                    case ACTION_CANCEL:
////                        finishPaymentNext(false);
//                        showErrorMsgDialog("現金模組異常", getLString("getBackCoinLowDepositMsg"), "getConfirm", null);
//                        break;
//                }
//            }
//        }
    }

    private void addBillReserve(int v, int count) {
        int bill = 0;
        System.out.println("addBillReserve:" + v + " > " + count);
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
        title_tv.setText(getLString("getConfirmGoHome"));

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
        BackTV.setText(getBackArrowLS("getBackHome"));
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
                        MainActivity.popBack();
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

    private void showErrorMsgDialog(String title, String msg, String btn_1, String btn_2) {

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
                        MainActivity.popBack();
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
     * 列印
     */
    private Runnable printRunnable;

    /* 資料 */
    public synchronized void printRunnable() {
        if (printRunnable != null) {
            return;
        }
        printRunnable = mPrintRunnable;
        ICheckApplication.cachedThreadPool.execute(printRunnable);
    }


    private boolean printAllDetail = false;
    private boolean printCoin = false;
    private boolean printUBA = false;
    private boolean printDBV = false;
    private boolean printF53 = false;

    private Runnable mPrintRunnable = new Runnable() {

        @Override
        public void run() {
            try {

                boolean print = false;

                if (!printAllDetail) {
                    EPSONPrinter.PrintPack p_o = EPSONPrinter.getSettleAccountingBmp(null, mSAPack);
                    printAllDetail = printDocument(mContext, p_o);
                }
                if (!printCoin) {
                    EPSONPrinter.PrintPack p_o = EPSONPrinter.getSettleAccountingTypeBmp(null, mSAPack, SettleAccountingPack.TYPE_DEVICE_COIN_DISPENSE);
                    printCoin = printDocument(mContext, p_o);
                }
                if (!printUBA) {
                    EPSONPrinter.PrintPack p_o = EPSONPrinter.getSettleAccountingTypeBmp(null, mSAPack, SettleAccountingPack.TYPE_DEVICE_UBA);
                    printUBA = printDocument(mContext, p_o);
                }
                if (!printDBV) {
                    EPSONPrinter.PrintPack p_o = EPSONPrinter.getSettleAccountingTypeBmp(null, mSAPack, SettleAccountingPack.TYPE_DEVICE_DBV);
                    printDBV = printDocument(mContext, p_o);
                }
                if (!printF53) {
                    EPSONPrinter.PrintPack p_o = EPSONPrinter.getSettleAccountingTypeBmp(null, mSAPack, SettleAccountingPack.TYPE_DEVICE_F53);
                    printF53 = printDocument(mContext, p_o);
                }


                if (printAllDetail && printCoin && printUBA && printDBV && printF53) {
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            NextBTN.setVisibility(View.VISIBLE);
                            BackBTN.setVisibility(View.VISIBLE);
                            markClearingFinished();
                        }
                    });
                } else {
                    throw new Exception("列印失敗");
//                    setIdleSec(DelayBackHome);
//                    initIdleTimer();
                }
            } catch (Exception e) {
                e.printStackTrace();
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        NextBTN.setVisibility(View.VISIBLE);
                        BackBTN.setVisibility(View.VISIBLE);
                        markClearingFinished();
                    }
                });
            } finally {
                try {
                    String s_no = ICheckApplication.Param_SettleAccountNo;
                    String se_dt = GDate.GetDateTime();

                    ShopeeSettleReport osr_obj = new ShopeeSettleReport();
                    osr_obj.SettleNo = s_no;
                    osr_obj.SettleStartDT = TradeStartTime;
                    osr_obj.SettleEndDT = GDate.GetDateTime();
                    osr_obj.SettleDate = osr_obj.SettleEndDT.split(" ")[0];

                    ShopeeDailyReport odr_obj = new ShopeeDailyReport();
                    odr_obj.TransDate = ICheckApplication.Param_SettleDate;

//                    ShopeeSettleReport
                    List<ShopeeTransData> list = ICheckApplication.getMainDB().getAllShopeeTransDataBySettleNo(s_no);
                    System.out.println("getAllShopeeTransDataByTradeNo:" + s_no + " size:" + list.size());

                    for (ShopeeTransData o1 : list) {
                        if (o1.isNotNeedSettle()) {
                            System.out.println("ShopeeTransData:" + o1.ID + " isNotNeedSettle ");
                            continue;
                        }
                        System.out.println("ShopeeTransData:" + o1.ID + " TotalAmount:" + o1.TotalAmount);
                        o1.SettleDateTime = se_dt;
                        o1.TransStatus = ShopeeTransData.TRANS_STATUS_SETTLE;
                        ICheckApplication.getMainDB().updateShopeeTransData(o1);
                        odr_obj.addShopeeTransData(o1);
                        osr_obj.TotalAmount += o1.TotalAmount;
                    }

                    System.out.println("ShopeeDailyReport TotalAmount:" + odr_obj.TotalAmount);
                    System.out.println("ShopeeSettleReport TotalAmount:" + osr_obj.TotalAmount);

                    osr_obj.TotalProductAmount = osr_obj.TotalAmount;
                    osr_obj.SettleAmount = osr_obj.TotalAmount;
                    ICheckApplication.getMainDB().insertShopeeSettleReport(osr_obj);
                    ICheckApplication.getMainDB().insertShopeeDailyReport(odr_obj);


                    List<ShopeeTransDetail> list2 = ICheckApplication.getMainDB().getAllShopeeTransDetailByTransNo(s_no);
                    for (ShopeeTransDetail o2 : list2) {
                        o2.SettleDateTime = se_dt;
                        o2.TransStatus = ShopeeTransData.TRANS_STATUS_SETTLE;
                        ICheckApplication.getMainDB().updateShopeeTransDetail(o2);
                    }

                    // 關帳
                    ICheckApplication.Param_SettleAccountNo = ICheckApplication.createSettleAccount();
                    ICheckApplication.Param_SettleAccountStatus = SettleAccountData.CLOSE_ACCOUNT;
                    ICheckApplication.Param_SettleAccountSerialNo = 1;
                    ICheckApplication.Param_SettleDate = GDate.GetDateTime();
                    GPref.putStr(getActivity(), R.string.pref_settle_date, ICheckApplication.Param_SettleDate);
                    GPref.putStr(getActivity(), R.string.pref_settle_account_number, ICheckApplication.Param_SettleAccountNo);
                    GPref.putInt(getActivity(), R.string.pref_settle_account_status, ICheckApplication.Param_SettleAccountStatus);
                    GPref.putInt(getActivity(), R.string.pref_settle_account_serial_no, 1);

                    UploadIOTDataService.CheckDataNow();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                printRunnable = null;
            }

        }

    };


}
