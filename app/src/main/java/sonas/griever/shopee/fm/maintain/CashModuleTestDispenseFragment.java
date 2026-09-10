package sonas.griever.shopee.fm.maintain;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.PorterDuff;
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

import java.util.concurrent.locks.ReentrantLock;

import griever.app.obj.ActionPackage;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.jcm.device.F53;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.fm.DeviceCheckManager;
import sonas.griever.shopee.listener.OnMoneyListener;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.tool.HotelModuleTools;

public class CashModuleTestDispenseFragment extends DefFragment {

    private static final int FIXED_COIN_DISPENSE_MAX_AMOUNT = 100;

    private static final int TitleID = 309;
    private static final int CancelID = 310;
    private static final int NextID = 311;
    private static final int StartID = 312;
    private static final int CheckStatusID = 313;

    private TextView TotalAlreadyDispenseTV;
    private TextView TotalWaitDispenseTV;
    private LinearLayout SVContentLayout;

    private int TotalAlreadyDispenseAmount;
    private int TotalWaitDispenseAmount;

    private TextView CheckStatusBTN;
    private TextView StartBTN;
    private TextView NextBTN;
    private TextView BackBTN;

    private TextView Coin1TV;
    private TextView Coin5TV;
    private TextView Coin10TV;
    private TextView Coin50TV;
    private TextView Bill100TV;
    private TextView Bill500TV;

    /**/
    private TextView Coin1DispenseTV;
    private TextView Coin5DispenseTV;
    private TextView Coin10DispenseTV;
    private TextView Coin50DispenseTV;
    private TextView Bill100DispenseTV;
    private TextView Bill500DispenseTV;

    /**
     * 現金
     */
    private boolean IsBackCoin1 = false;
    private boolean IsBackCoin5 = false;
    private boolean IsBackCoin10 = false;
    private boolean IsBackCoin50 = false;
    private boolean IsBackBillF53 = false;

    private int[] F53CstAmounts = new int[4]; // 幣值
    private int[] F53CstType = new int[4];

    private int[] JCMCstAmounts = new int[4]; // 幣值
    private int[] JCMCstType = new int[4];

    public String MerchantTradeNo;

    private ReentrantLock dispenseLock = new ReentrantLock();
    private ReentrantLock depositLock = new ReentrantLock();

    private HotelModuleTools.MoneyStatus Coin1CollectStatus;
    private HotelModuleTools.MoneyStatus Coin5CollectStatus;
    private HotelModuleTools.MoneyStatus Coin10CollectStatus;
    private HotelModuleTools.MoneyStatus Coin50CollectStatus;


    private HotelModuleTools.MoneyStatus Coin1CollectTempStatus;
    private HotelModuleTools.MoneyStatus Coin5CollectTempStatus;
    private HotelModuleTools.MoneyStatus Coin10CollectTempStatus;
    private HotelModuleTools.MoneyStatus Coin50CollectTempStatus;

    private HotelModuleTools.BillDispenseStatusF53 BillDispenseStatus;


    public CashModuleTestDispenseFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public CashModuleTestDispenseFragment(Context context) {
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
        Title_TV.setText(getLString("getCashModuleTest"));
        title_layout.addView(Title_TV);

        //
        initScrollView(title_layout);


        LinearLayout btn_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        btn_layout.setLayoutParams(lparams);
        btn_layout.setGravity(Gravity.CENTER);
        btn_layout.setOrientation(LinearLayout.HORIZONTAL);
        title_layout.addView(btn_layout);


        TextView CheckStatusTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        CheckStatusTV.setLayoutParams(lparams);
        CheckStatusTV.setGravity(Gravity.CENTER);
        CheckStatusTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(CheckStatusTV, getDefMenuBtnBGDrawable());
        CheckStatusTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        CheckStatusTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        CheckStatusTV.setText(getLString("getCheckStatus"));
        CheckStatusTV.setOnClickListener(onClickListener);
        CheckStatusTV.setId(CheckStatusID);
        btn_layout.addView(CheckStatusTV);
        CheckStatusBTN = CheckStatusTV;


        TextView StartTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        StartTV.setLayoutParams(lparams);
        StartTV.setGravity(Gravity.CENTER);
        StartTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(StartTV, getDefMenuBtnBGDrawable());
        StartTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        StartTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        StartTV.setText(getLString("getStart"));
        StartTV.setOnClickListener(onClickListener);
        StartTV.setId(StartID);
        btn_layout.addView(StartTV);
        StartBTN = StartTV;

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
        NextTV.setText(getNextArrowLS("getNext"));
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

        BackBTN = BackTV;

    }

    private OnClickListener onClickListener = new OnClickListener() {
        @Override
        public void onClick(View view) {
            refreshNewIdleTime();
            switch (view.getId()) {
                case CancelID:
                    MainActivity.popBack();
                    break;
                case CheckStatusID:

                    DeviceCheckManager di_manager = new DeviceCheckManager((MainActivity) getActivity(), mHandler, new DeviceCheckManager.DeviceInitListener() {
                        @Override
                        public void onStart() {

                        }

                        @Override
                        public void onEnd() {
                            CheckStatusBTN.setVisibility(View.VISIBLE);
                            StartBTN.setVisibility(View.VISIBLE);
                        }
                    });
                    if (di_manager.checkAllDeviceStatusDone()) {
                    } else {
                        StartBTN.setVisibility(View.GONE);
                        CheckStatusBTN.setVisibility(View.GONE);
                        di_manager.initDeviceDialog(false);
                    }
                    break;
                case StartID:
                    BackBTN.setVisibility(View.GONE);
                    StartBTN.setVisibility(View.GONE);
                    CheckStatusBTN.setVisibility(View.GONE);
                    startDispense();
                    break;
                case NextID:
                    NextBTN.setVisibility(View.GONE);
                    goCashModuleFlowReceiveTest();
                    break;
            }
        }
    };

    private void goCashModuleFlowReceiveTest(){
        MainActivity.popBack();
        CashModuleFlowReceiveTestFragment fm = new CashModuleFlowReceiveTestFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, CashModuleFlowReceiveTestFragment.class);
    }

    private synchronized void startDispense() {
        if (!StartBTN.isEnabled()) {
            return;
        }
        StartBTN.setEnabled(false);
        releaseAllIdleTimer();
        { //
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = new int[]{2, 1, 0, 0};
            ap.Obj15 = MerchantTradeNo;
            SerialCoreManager.addBillDispenseAction(SerialCoreManager.SerialAction.BillDispenseF53, ap);
        }

        { // 退幣1元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = 4;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin1DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        { // 退幣5元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = 3;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin5DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        { // 退幣10元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = 2;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin10DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
        { // 退幣50元
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = 1;
            ap.Obj3 = 0;
            SerialCoreManager.addCoin50DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
        }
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
        title_tv.setText(getLString("getMoney"));
        title_tv.setPadding(GSet.Margin20, 0, 0, 0);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getAlreadyDispense"));
        title_tv.setPadding(0, 0, 0, 0);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getWaitDispense"));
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
        lparams.topMargin = GSet.Margin10;
        lparams.height = GSet.getMargin(400);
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
        bottom_left_layout.setOrientation(LinearLayout.VERTICAL);
        bottom_layout.addView(bottom_left_layout);

        LinearLayout bottom_right_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        bottom_right_layout.setLayoutParams(rparams);
        bottom_right_layout.setOrientation(LinearLayout.VERTICAL);
        bottom_layout.addView(bottom_right_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getAlreadyPatchMoney"));
        title_tv.setPadding(0, 0, 0, 0);
        bottom_left_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getWaitPatchMoney"));
        title_tv.setPadding(0, 0, 0, 0);
        bottom_left_layout.addView(title_tv);

        TotalAlreadyDispenseTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        TotalAlreadyDispenseTV.setLayoutParams(lparams);
        TotalAlreadyDispenseTV.setTextColor(getNormalTextColor());
        TotalAlreadyDispenseTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        TotalAlreadyDispenseTV.setPadding(0, 0, 0, 0);
        TotalAlreadyDispenseTV.setGravity(Gravity.END);
        bottom_right_layout.addView(TotalAlreadyDispenseTV);

        TotalWaitDispenseTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        TotalWaitDispenseTV.setLayoutParams(lparams);
        TotalWaitDispenseTV.setTextColor(getNormalTextColor());
        TotalWaitDispenseTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        TotalWaitDispenseTV.setPadding(0, 0, 0, 0);
        TotalWaitDispenseTV.setGravity(Gravity.END);
        bottom_right_layout.addView(TotalWaitDispenseTV);

    }

    private View[] addPackageRow(String name, String value) {
        View[] vs = getPackageRow();
        ((TextView) vs[1]).setText(name);
        ((TextView) vs[2]).setText(value);
        ((TextView) vs[3]).setText("0");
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

        View[] vs = null;
        vs = addPackageRow("$ 1.00", "4");
        Coin1TV = (TextView) vs[2];
        Coin1DispenseTV = (TextView) vs[3];
        vs = addPackageRow("$ 5.00", "3");
        Coin5TV = (TextView) vs[2];
        Coin5DispenseTV = (TextView) vs[3];
        vs = addPackageRow("$ 10.00", "2");
        Coin10TV = (TextView) vs[2];
        Coin10DispenseTV = (TextView) vs[3];
        vs = addPackageRow("$ 50.00", "1");
        Coin50TV = (TextView) vs[2];
        Coin50DispenseTV = (TextView) vs[3];
        vs = addPackageRow("$ 100.00", "2");
        Bill100TV = (TextView) vs[2];
        Bill100DispenseTV = (TextView) vs[3];
        vs = addPackageRow("$ 500.00", "1");
        Bill500TV = (TextView) vs[2];
        Bill500DispenseTV = (TextView) vs[3];


        TotalAlreadyDispenseAmount = 0;
        TotalWaitDispenseAmount = 789;

        TotalAlreadyDispenseTV.setText(String.valueOf(TotalAlreadyDispenseAmount));
        TotalWaitDispenseTV.setText(String.valueOf(TotalWaitDispenseAmount));


        BackBTN.setText(getBackArrowLS("getHome"));

    }

    public void refreshShowMoney() {
        try {
            depositLock.lock();

            int f53_100_amount = 0;
            int f53_500_amount = 0;
            int f53_total = 0;
            if (BillDispenseStatus != null && BillDispenseStatus.mF53DispenseStatus != null) {
                f53_100_amount = BillDispenseStatus.mF53DispenseStatus.Cst1BillCounted;
                f53_500_amount = BillDispenseStatus.mF53DispenseStatus.Cst2BillCounted;
            }
            f53_total = f53_100_amount * 100 + f53_500_amount * 500;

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

            if (Coin5CollectStatus != null) {
                coin5_total += Coin5CollectStatus.TotalMoney;
                coin5_amount += Coin5CollectStatus.Coin_5_Count;
            }

            if (Coin10CollectStatus != null) {
                coin10_total += Coin10CollectStatus.TotalMoney;
                coin10_amount += Coin10CollectStatus.Coin_10_Count;
            }

            if (Coin50CollectStatus != null) {
                coin50_total += Coin50CollectStatus.TotalMoney;
                coin50_amount += Coin50CollectStatus.Coin_50_Count;
            }

            Coin1DispenseTV.setText(String.valueOf(coin1_amount));
            Coin5DispenseTV.setText(String.valueOf(coin5_amount));
            Coin10DispenseTV.setText(String.valueOf(coin10_amount));
            Coin50DispenseTV.setText(String.valueOf(coin50_amount));
            Bill100DispenseTV.setText(String.valueOf(f53_100_amount));
            Bill500DispenseTV.setText(String.valueOf(f53_500_amount));

            Coin1TV.setText(String.valueOf(4 - coin1_amount));
            Coin5TV.setText(String.valueOf(3 - coin5_amount));
            Coin10TV.setText(String.valueOf(2 - coin10_amount));
            Coin50TV.setText(String.valueOf(1 - coin50_amount));
            Bill100TV.setText(String.valueOf(2 - f53_100_amount));
            Bill500TV.setText(String.valueOf(1 - f53_500_amount));


            int total = f53_total + coin1_total + coin5_total + coin10_total + coin50_total;
            TotalAlreadyDispenseTV.setText(String.valueOf(total));
            TotalWaitDispenseTV.setText(String.valueOf(789 - total));

            if (IsBackBillF53 && IsBackCoin1 && IsBackCoin5 && IsBackCoin10 && IsBackCoin50 && !isSettled) {
                isSettled = true;
                startNewIdleProgress();
                PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_ONE_COIN, coin1_amount);
                PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, coin5_amount);
                PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_TEN_COIN, coin10_amount);
                PatchManager.subBoth(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, coin50_amount);
                PatchManager.subBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST1, f53_100_amount);
                PatchManager.subBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST2, f53_500_amount);
                NextBTN.setVisibility(View.VISIBLE);
            }
        } finally {
            depositLock.unlock();
        }
    }

    public boolean isSettled = false;

    /**
     * 計算
     */

    // 包裹行列布局
    public View[] getPackageRow() {
        LinearLayout.LayoutParams lparams = null;
        RelativeLayout.LayoutParams rparams = null;

        View[] vs = new View[4];

        RelativeLayout row_layout = new RelativeLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        lparams.width = -1;
        row_layout.setLayoutParams(lparams);
        vs[0] = row_layout;

        TextView title_tv = null;

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getDrawablePack().NormalTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setPadding(GSet.Margin10, 0, 0, 0);
        row_layout.addView(title_tv);
        vs[1] = title_tv;

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getDrawablePack().NormalTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        row_layout.addView(title_tv);
        vs[3] = title_tv;

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getDrawablePack().NormalTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setPadding(0, 0, GSet.Margin20, 0);
        row_layout.addView(title_tv);
        vs[2] = title_tv;

        return vs;
    }

    @Override
    public void onBack() {
        MainActivity.popBack();
    }

    @Override
    public void onResume() {
        super.onResume();
        startNewIdleProgress();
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
        }

        @Override
        public void onReceiveBillEnd() {
        }

        @Override
        public void onBillDispense(HotelModuleTools.BillDispenseStatusF53 pos, int action) {
            doBillDispense(pos);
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


    private void doBillDispense(HotelModuleTools.BillDispenseStatusF53 pos) {
        try {
            dispenseLock.lock();
            IsBackBillF53 = true;
            BillDispenseStatus = pos;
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
                    IsBackCoin1 = true;
                    break;
                case KioskDevice.DeviceBackCoin5:
                    if (Coin5CollectStatus == null) {
                        Coin5CollectStatus = money;
                    } else {
                        Coin5CollectStatus.add(money);
                    }
                    Coin5CollectTempStatus = null;
                    IsBackCoin5 = true;
                    break;
                case KioskDevice.DeviceBackCoin10:
                    if (Coin10CollectStatus == null) {
                        Coin10CollectStatus = money;
                    } else {
                        Coin10CollectStatus.add(money);
                    }
                    Coin10CollectTempStatus = null;
                    IsBackCoin10 = true;
                    break;
                case KioskDevice.DeviceBackCoin50:
                    if (Coin50CollectStatus == null) {
                        Coin50CollectStatus = money;
                    } else {
                        Coin50CollectStatus.add(money);
                    }
                    Coin50CollectTempStatus = null;
                    IsBackCoin50 = true;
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

}
