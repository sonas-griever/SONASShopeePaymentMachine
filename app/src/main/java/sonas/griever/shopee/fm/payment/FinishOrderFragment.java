package sonas.griever.shopee.fm.payment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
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

import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.other.tools.PDFToBitmap;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.zxing.EPSONPrinter;

public class FinishOrderFragment extends DefFragment {

    private static final int TitleID = 309;
    private static final int NextID = 311;

    private TextView PackageAmountTV;
    private TextView ChangeTV;
    private TextView HomeBTN;
    private LinearLayout SVContentLayout;

    private boolean isPayment;

    public void setIsPayment(boolean p) {
        isPayment = p;
    }

    public FinishOrderFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public FinishOrderFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
        initValue();
//        initGoBackPage();
//        startNewIdleProgress();
        processRequest();
    }

    @Override
    public String getOperationName() {
        return "付款成功";
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        if (isExistsExParam(SysParam.NotChangeMoney)) {
            LinearLayout AlarmLayout = new LinearLayout(getActivity());
            rparams = GView.getRLParam();
            rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
            rparams.setMargins(0, getTitleTop() - 150, 0, 0);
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
            AlarmMsg_TV.setText(getLString("getBackCoinLowDepositMsg"));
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

        LinearLayout row_layout = null;
        TextView title_tv = null;

        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        row_layout.setLayoutParams(lparams);
        title_layout.addView(row_layout);

        Title_TV = new TextView(getActivity());
        lparams = GView.getLLParam();
        Title_TV.setLayoutParams(lparams);
        Title_TV.setTextColor(getNormalTextColor());
        Title_TV.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        if (isPayment) {
            Title_TV.setText(getLString("getPaymentFinishAndChange"));
        } else {
            Title_TV.setText(getLString("getConfirmBookingFinish"));
        }
        setTextBold(Title_TV);
        row_layout.addView(Title_TV);

        ChangeTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.leftMargin = GSet.Margin5;
        ChangeTV.setLayoutParams(lparams);
        ChangeTV.setTextColor(getNormalTextColor());
        ChangeTV.setTextSize(GSet.getScaleFloat(BBigTitleSize));
//        ChangeTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        setBackground(ChangeTV, getRadiusBackground(0XFFF0F0F0));
        setTextBold(ChangeTV);
        if (isPayment) {
            row_layout.addView(ChangeTV);
        }

        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        row_layout.setLayoutParams(lparams);
        row_layout.setGravity(Gravity.CENTER_VERTICAL);
        title_layout.addView(row_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        title_tv.setText(getLString("getYouHavePackageAmountPre"));
        row_layout.addView(title_tv);

        PackageAmountTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.setMargins(GSet.Margin10, 0, GSet.Margin10, 0);
        lparams.width = GSet.getMargin(110);
        lparams.height = GSet.getMargin(110);
        PackageAmountTV.setLayoutParams(lparams);
        PackageAmountTV.setTextColor(Color.WHITE);
        PackageAmountTV.setGravity(Gravity.CENTER);
        setTextBold(PackageAmountTV);
        setBackground(PackageAmountTV, getRadiusBackground(getBigTitleTextColor()));
        PackageAmountTV.setTextSize(GSet.getScaleFloat(156));
        row_layout.addView(PackageAmountTV);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        title_tv.setText(getLString("getYouHavePackageAmountAfter"));
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        title_tv.setText(getLString("getPickUpPackageAtStore"));
        setTextBold(title_tv);
        title_layout.addView(title_tv);

        //
        initScrollView(title_layout);

        //
        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        row_layout.setLayoutParams(lparams);
        row_layout.setGravity(Gravity.CENTER);
        title_layout.addView(row_layout);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        title_tv.setText(getLString("getTakePickUpReceiptPre"));
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        title_tv.setText(getLString("getTakePickUpReceiptAfter"));
        setTextBold(title_tv);
        row_layout.addView(title_tv);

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
        NextTV.setText(getNextArrowLS("getHome"));
        NextTV.setOnClickListener(onClickListener);
        NextTV.setId(NextID);
        bottom_layout.addView(NextTV);

        HomeBTN = NextTV;

    }

    private OnClickListener onClickListener = new OnClickListener() {
        @Override
        public void onClick(View view) {
            switch (view.getId()) {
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

        LinearLayout row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        row_layout.setLayoutParams(lparams);
        block_layout.addView(row_layout);

        TextView title_tv = null;

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = 0;
        lparams.weight = 1;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigSTitleSize));
        title_tv.setText(getLString("getPackage"));
        title_tv.setGravity(Gravity.CENTER);
        setTextBold(title_tv);
        row_layout.addView(title_tv);

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = 0;
        lparams.weight = 1;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getNormalTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigSTitleSize));
        title_tv.setText(getLString("getStoreSpace"));
        title_tv.setGravity(Gravity.CENTER);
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
        lparams.width = -1;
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
//        line_layout.setBackgroundColor(getBigTitleTextColor());
        line_layout.setGravity(Gravity.CENTER);
        block_layout.addView(line_layout);

    }

    private void initValue() {

        int change = 0;
        try {
            if (isExistsExParam(SysParam.ChangeMoney)) {
                change = getExParamInt(SysParam.ChangeMoney);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        ChangeTV.setText("$" + getMoneyString(change));
        ShopeeTools.ShopeeBooking b_obj = getExParam(SysParam.ShopeeBooking, ShopeeTools.ShopeeBooking.class);
        ShopeeTools.ShopeeComplete c_obj = getExParam(SysParam.ShopeeComplete, ShopeeTools.ShopeeComplete.class);
        PackageAmountTV.setText(String.valueOf(b_obj.order_count));

        HomeBTN.setVisibility(View.GONE);

        for (int i = 0; i < c_obj.box_list.size(); i++) {
            View[] vs = getPackageRow();
            ((TextView) vs[1]).setText(String.valueOf(i + 1));
            ((TextView) vs[2]).setText(c_obj.box_list.get(i));
            SVContentLayout.addView(vs[0]);
        }

    }

    // 包裹行列布局
    public View[] getPackageRow() {
        LinearLayout.LayoutParams lparams = null;
        RelativeLayout.LayoutParams rparams = null;

        View[] vs = new View[3];

        LinearLayout row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        row_layout.setLayoutParams(lparams);
        vs[0] = row_layout;

        TextView title_tv = null;

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = 0;
        lparams.weight = 1;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getDrawablePack().PackageRowTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(BigSTitleSize));
//        title_tv.setPadding(GSet.Margin10, 0, 0, 0);
        title_tv.setGravity(Gravity.CENTER);
        setTextBold(title_tv);
        row_layout.addView(title_tv);
        vs[1] = title_tv;

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = 0;
        lparams.weight = 1;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getDrawablePack().PackageRowTextColor);
        title_tv.setTextSize(GSet.getScaleFloat(BigSTitleSize));
//        title_tv.setPadding(0, 0, GSet.Margin20, 0);
        title_tv.setGravity(Gravity.CENTER);
        setTextBold(title_tv);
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


    /**
     * 查詢訂單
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
            ShopeeTools.ShopeeComplete c_obj = null;
            try {
                c_obj = getExParam(SysParam.ShopeeComplete, ShopeeTools.ShopeeComplete.class);
                for (int i = 0; i < c_obj.print_info_list.size(); i++) {
                    EPSONPrinter.PrintPack pack = PDFToBitmap.getPrintPackByPDFData(c_obj.print_info_list.get(i));
                    if (pack != null) {
                        printDocument(pack);
                    }
                    GTools.Sleep(200);
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    ShopeeTools.ShopeeBooking b_obj = getExParam(SysParam.ShopeeBooking, ShopeeTools.ShopeeBooking.class);
                    ICheckLog.insertICheckLog("列印失敗:" + b_obj.outbound_task_id, ICheckLog.TYPE_ERROR);
//                    saveOperationEventLog(0, getOperationName() + " " + "請求失敗", null, desc);
                } catch (Exception e2) {
                }
            } finally {
                dismissWaitingDialog();
                processRunnable = null;
                setIdleSec(20);
                initIdleTimer();
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        HomeBTN.setVisibility(View.VISIBLE);
                    }
                });
            }
        }
    };

}
