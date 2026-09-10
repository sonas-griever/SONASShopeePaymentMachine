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

import griever.app.tools.GPref;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.cash.obj.MoneyObj;
import sonas.griever.jcm.device.F53;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.listener.OnMoneyListener;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.sonas.obj.account.CashAccountData;
import sonas.griever.soyal.tool.HotelModuleTools;

public class CashModuleFlowReceiveTestFragment extends DefFragment {

    private static final int FIXED_COIN_DISPENSE_MAX_AMOUNT = 100;

    /**
     * 主收鈔機應收目標張數：500元x1、100元x1；備用收鈔機應收目標張數：100元x1
     */
    private static final int TARGET_MAIN_BILL_100 = 1;
    private static final int TARGET_MAIN_BILL_500 = 1;
    private static final int TARGET_BACKUP_BILL_100 = 1;

    public static final int STATUS_PAYMENT = 0;
    public static final int STATUS_NORMAL = 1;
    public static final int STATUS_WAIT_STOP = 2;

    private int NowPaymentStatus = STATUS_PAYMENT;

    private static final int TitleID = 309;
    private static final int CancelID = 310;
    private static final int NextID = 311;
    private static final int StartID = 312;

    private TextView TotalAlreadyPatchTV;
    private TextView TotalWaitPatchTV;
    private LinearLayout SVContentLayout;

    private int TotalAlreadyPatchAmount;
    private int TotalWaitPatchAmount;

    private TextView StartBTN;
    private TextView NextBTN;
    private TextView BackBTN;

    private TextView Coin1TV;
    private TextView Coin5TV;
    private TextView Coin10TV;
    private TextView Coin50TV;
    private TextView MainBill100TV;
    private TextView MainBill500TV;
    private TextView BackupBill100TV;

    /**/
    private TextView Coin1PatchTV;
    private TextView Coin5PatchTV;
    private TextView Coin10PatchTV;
    private TextView Coin50PatchTV;
    private TextView MainBill100PatchTV;
    private TextView MainBill500PatchTV;
    private TextView BackupBill100PatchTV;

    /**
     * 現金
     */
    private int[] F53CstAmounts = new int[4]; // 幣值
    private int[] F53CstType = new int[4];

    private int[] JCMCstAmounts = new int[4]; // 幣值
    private int[] JCMCstType = new int[4];

    public String MerchantTradeNo;

    private ReentrantLock dispenseLock = new ReentrantLock();
    private ReentrantLock depositLock = new ReentrantLock();

    private HotelModuleTools.MoneyStatus MainBillMoneyStatus = null;
    private HotelModuleTools.MoneyStatus BackupBillMoneyStatus = null;
    private HotelModuleTools.MoneyStatus CoinMoneyStatus = null;


    public CashModuleFlowReceiveTestFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public CashModuleFlowReceiveTestFragment(Context context) {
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

        TextView MemoTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        MemoTV.setLayoutParams(lparams);
        MemoTV.setGravity(Gravity.CENTER);
        MemoTV.setTextColor(getNormalTextColor());
        MemoTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        MemoTV.setText("「主收鈔機」請投入$500x1、$100x1\n「備用收鈔機」請投入$100x1");
        title_layout.addView(MemoTV);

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
                    BackBTN.setVisibility(View.GONE);
                    if (StartBTN.getVisibility() == View.VISIBLE) {
                        MainActivity.popBack();
                    } else {
                        setCancel();
                    }
                    break;
                case StartID:
                    StartBTN.setVisibility(View.GONE);
                    releaseAllIdleTimer();
                    SerialCoreManager.instance().setMoneyStatus(SerialCoreManager.MONEY_STATUS_RECEIVE_MONEY);
                    SerialCoreManager.instance().setBackupMoneyStatus(SerialCoreManager.MONEY_STATUS_RECEIVE_MONEY);
                    break;
                case NextID:
                    MainActivity.popBack();
                    break;
            }
        }
    };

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
        title_tv.setText(getLString("getAlreadyPatch"));
        title_tv.setPadding(0, 0, 0, 0);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        title_tv.setLayoutParams(rparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        title_tv.setText(getLString("getWaitPatch"));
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
        lparams.height = GSet.getMargin(450);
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

        TotalAlreadyPatchTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        TotalAlreadyPatchTV.setLayoutParams(lparams);
        TotalAlreadyPatchTV.setTextColor(getNormalTextColor());
        TotalAlreadyPatchTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        TotalAlreadyPatchTV.setPadding(0, 0, 0, 0);
        TotalAlreadyPatchTV.setGravity(Gravity.END);
        bottom_right_layout.addView(TotalAlreadyPatchTV);

        TotalWaitPatchTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        TotalWaitPatchTV.setLayoutParams(lparams);
        TotalWaitPatchTV.setTextColor(getNormalTextColor());
        TotalWaitPatchTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        TotalWaitPatchTV.setPadding(0, 0, 0, 0);
        TotalWaitPatchTV.setGravity(Gravity.END);
        bottom_right_layout.addView(TotalWaitPatchTV);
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
        Coin1PatchTV = (TextView) vs[3];
        vs = addPackageRow("$ 5.00", "3");
        Coin5TV = (TextView) vs[2];
        Coin5PatchTV = (TextView) vs[3];
        vs = addPackageRow("$ 10.00", "2");
        Coin10TV = (TextView) vs[2];
        Coin10PatchTV = (TextView) vs[3];
        vs = addPackageRow("$ 50.00", "1");
        Coin50TV = (TextView) vs[2];
        Coin50PatchTV = (TextView) vs[3];
        vs = addPackageRow("$ 100.00(主)", String.valueOf(TARGET_MAIN_BILL_100));
        MainBill100TV = (TextView) vs[2];
        MainBill100PatchTV = (TextView) vs[3];
        vs = addPackageRow("$ 500.00(主)", String.valueOf(TARGET_MAIN_BILL_500));
        MainBill500TV = (TextView) vs[2];
        MainBill500PatchTV = (TextView) vs[3];
        vs = addPackageRow("$ 100.00(備)", String.valueOf(TARGET_BACKUP_BILL_100));
        BackupBill100TV = (TextView) vs[2];
        BackupBill100PatchTV = (TextView) vs[3];


        TotalAlreadyPatchAmount = 0;
        TotalWaitPatchAmount = 789;

        TotalAlreadyPatchTV.setText(String.valueOf(TotalAlreadyPatchAmount));
        TotalWaitPatchTV.setText(String.valueOf(TotalWaitPatchAmount));


        BackBTN.setText(getBackArrowLS("getHome"));


//        refreshShowMoney();

//        { // 收下回收箱
//            ActionPackage ap = new ActionPackage();
//            SerialCoreManager.addMainBillDispenseAction(SerialCoreManager.SerialAction.BillCollectJCM, ap);
//        }
//        { // 退幣1元
//            ActionPackage ap = new ActionPackage();
//            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//            ap.Obj3 = 0;
//            SerialCoreManager.addCoin1DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//        }
//        { // 退幣5元
//            ActionPackage ap = new ActionPackage();
//            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//            ap.Obj3 = 0;
//            SerialCoreManager.addCoin5DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//        }
//        { // 退幣10元
//            ActionPackage ap = new ActionPackage();
//            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//            ap.Obj3 = 0;
//            SerialCoreManager.addCoin10DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//        }
//        { // 退幣50元
//            ActionPackage ap = new ActionPackage();
//            ap.Obj1 = FIXED_COIN_DISPENSE_MAX_AMOUNT;
//            ap.Obj3 = 0;
//            SerialCoreManager.addCoin50DispenseAction(SerialCoreManager.SerialAction.BackCoin, ap);
//        }
    }

    public void refreshShowMoney() {
        try {
            depositLock.lock();


            int coin1_total = 0;
            int coin5_total = 0;
            int coin10_total = 0;
            int coin50_total = 0;

            int coin1_amount = 0;
            int coin5_amount = 0;
            int coin10_amount = 0;
            int coin50_amount = 0;

            int main_bill100_amount = 0;
            int main_bill500_amount = 0;
            int backup_bill100_amount = 0;


            if (CoinMoneyStatus != null) {
                coin1_total += CoinMoneyStatus.Coin_1_Count;
                coin1_amount += CoinMoneyStatus.Coin_1_Count;
                coin5_total += CoinMoneyStatus.Coin_5_Count * 5;
                coin5_amount += CoinMoneyStatus.Coin_5_Count;
                coin10_total += CoinMoneyStatus.Coin_10_Count * 10;
                coin10_amount += CoinMoneyStatus.Coin_10_Count;
                coin50_total += CoinMoneyStatus.Coin_50_Count * 50;
                coin50_amount += CoinMoneyStatus.Coin_50_Count;
            }

            if (MainBillMoneyStatus != null) {
                main_bill100_amount += MainBillMoneyStatus.Bill_100_Count;
                main_bill100_amount += MainBillMoneyStatus.Cst1_Count;
                main_bill100_amount += MainBillMoneyStatus.Cst2_Count;

                main_bill500_amount += MainBillMoneyStatus.Bill_500_Count;
                main_bill500_amount += MainBillMoneyStatus.Cst3_Count;
                main_bill500_amount += MainBillMoneyStatus.Cst4_Count;
            }

            if (BackupBillMoneyStatus != null) {
                backup_bill100_amount += BackupBillMoneyStatus.Bill_100_Count;
            }

            Coin1PatchTV.setText(String.valueOf(coin1_amount));
            Coin5PatchTV.setText(String.valueOf(coin5_amount));
            Coin10PatchTV.setText(String.valueOf(coin10_amount));
            Coin50PatchTV.setText(String.valueOf(coin50_amount));
            MainBill100PatchTV.setText(String.valueOf(main_bill100_amount));
            MainBill500PatchTV.setText(String.valueOf(main_bill500_amount));
            BackupBill100PatchTV.setText(String.valueOf(backup_bill100_amount));

            Coin1TV.setText(String.valueOf(4 - coin1_amount));
            Coin5TV.setText(String.valueOf(3 - coin5_amount));
            Coin10TV.setText(String.valueOf(2 - coin10_amount));
            Coin50TV.setText(String.valueOf(1 - coin50_amount));
            MainBill100TV.setText(String.valueOf(TARGET_MAIN_BILL_100 - main_bill100_amount));
            MainBill500TV.setText(String.valueOf(TARGET_MAIN_BILL_500 - main_bill500_amount));
            BackupBill100TV.setText(String.valueOf(TARGET_BACKUP_BILL_100 - backup_bill100_amount));

            int bill100_total = (main_bill100_amount + backup_bill100_amount) * 100;
            int bill500_total = main_bill500_amount * 500;

            int total = bill100_total + bill500_total + coin1_total + coin5_total + coin10_total + coin50_total;

            TotalAlreadyPatchTV.setText(String.valueOf(total));
            TotalWaitPatchTV.setText(String.valueOf(789 - total));

            if (total >= 789) {
                waitReceiveEnd();
            }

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
            BaseFragment.saveICheckLog("清款任務:" + MerchantTradeNo + " 準備停止收幣收鈔");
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
     * 計算
     */
    private void countReceiveMoney() {
        try {
            System.out.println("countReceiveMoney");

            if (CoinMoneyStatus != null) {
                if (CoinMoneyStatus.Coin_1_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_ONE_COIN, CoinMoneyStatus.Coin_1_Count);
                if (CoinMoneyStatus.Coin_5_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, CoinMoneyStatus.Coin_5_Count);
                if (CoinMoneyStatus.Coin_10_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_TEN_COIN, CoinMoneyStatus.Coin_10_Count);
                if (CoinMoneyStatus.Coin_50_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, CoinMoneyStatus.Coin_50_Count);
            }

            if (MainBillMoneyStatus != null) {
                if (MainBillMoneyStatus.Bill_100_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_MAIN_BILL_100, MainBillMoneyStatus.Bill_100_Count);
                if (MainBillMoneyStatus.Bill_500_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_MAIN_BILL_500, MainBillMoneyStatus.Bill_500_Count);
                if (MainBillMoneyStatus.Bill_1000_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_MAIN_BILL_1000, MainBillMoneyStatus.Bill_1000_Count);
            }

            if (BackupBillMoneyStatus != null) {
                if (BackupBillMoneyStatus.Bill_100_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_100, BackupBillMoneyStatus.Bill_100_Count);
                if (BackupBillMoneyStatus.Bill_500_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_500, BackupBillMoneyStatus.Bill_500_Count);
                if (BackupBillMoneyStatus.Bill_1000_Count > 0)
                    PatchManager.addBoth(mContext, PatchManager.DEVICE_BILL_1000, BackupBillMoneyStatus.Bill_1000_Count);
            }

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


    private boolean IsReceiveCoinEnd = false;
    private boolean IsBackupReceiveBillEnd = false;
    private boolean IsMainReceiveBillEnd = false;


    private synchronized void checkReceiveEnd() {
        System.out.println("checkReceiveEnd");
        if (IsMainReceiveBillEnd && IsBackupReceiveBillEnd && IsReceiveCoinEnd) {
            NowPaymentStatus = STATUS_NORMAL;
            startNewIdleProgress();
            countReceiveMoney();
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    NextBTN.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private OnMoneyListener mOnMoneyListener = new OnMoneyListener() {

        @Override
        public void onReceiveCoinEnd() {
            try {
                try {
                    BaseFragment.saveICheckLog("清帳任務:" + MerchantTradeNo + " 停止投入硬幣");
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
                    BaseFragment.saveICheckLog("清帳任務:" + MerchantTradeNo + " 停止投入鈔票(備)");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                depositLock.lock();
                IsBackupReceiveBillEnd = true;
                checkReceiveEnd();
            } finally {
                depositLock.unlock();
            }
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
            if (NowPaymentStatus == STATUS_PAYMENT) {
                BackupBillMoneyStatus = money;
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshShowMoney();
                    }
                });
            }
        }

        @Override
        public void onReceiveCoin(HotelModuleTools.MoneyStatus money) {
            if (NowPaymentStatus == STATUS_PAYMENT) {
                CoinMoneyStatus = money;
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshShowMoney();
                    }
                });
            }
        }

        @Override
        public void onCoinDispensing(int type, HotelModuleTools.MoneyStatus money) {

        }

        @Override
        public void onCoinDispense(int type, HotelModuleTools.MoneyStatus money, int action) {

        }

        @Override
        public void onMainReceiveBill(HotelModuleTools.MoneyStatus money) {
            if (NowPaymentStatus == STATUS_PAYMENT) {
                MainBillMoneyStatus = money;
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshShowMoney();
                    }
                });
            }
        }

        @Override
        public void onMainReceiveBillEnd() {
            try {
                try {
                    BaseFragment.saveICheckLog("清帳任務:" + MerchantTradeNo + " 停止投入鈔票(主)");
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
            int now100 = 0;
            int now500 = 0;
            if (MainBillMoneyStatus != null) {
                now100 = MainBillMoneyStatus.Bill_100_Count + MainBillMoneyStatus.Cst1_Count + MainBillMoneyStatus.Cst2_Count;
                now500 = MainBillMoneyStatus.Bill_500_Count + MainBillMoneyStatus.Cst3_Count + MainBillMoneyStatus.Cst4_Count;
            }
            boolean need;
            switch (moneyType) {
                case MoneyObj.BILL_100:
                    need = now100 < TARGET_MAIN_BILL_100;
                    break;
                case MoneyObj.BILL_500:
                    need = now500 < TARGET_MAIN_BILL_500;
                    break;
                default:
                    need = false;
                    break;
            }
            if (!need) {
                try {
                    BaseFragment.saveICheckLog("清帳任務:" + MerchantTradeNo + " 主收鈔機收到不符測試規則的鈔票,已退回,type:" + moneyType);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return need;
        }

        @Override
        public boolean needReceiveBackupBill(int moneyType) {
            int now100 = 0;
            if (BackupBillMoneyStatus != null) {
                now100 = BackupBillMoneyStatus.Bill_100_Count;
            }
            boolean need;
            switch (moneyType) {
                case MoneyObj.BILL_100:
                    need = now100 < TARGET_BACKUP_BILL_100;
                    break;
                default:
                    need = false;
                    break;
            }
            if (!need) {
                try {
                    BaseFragment.saveICheckLog("清帳任務:" + MerchantTradeNo + " 備用收鈔機收到不符測試規則的鈔票,已退回,type:" + moneyType);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return need;
        }
    };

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

}
