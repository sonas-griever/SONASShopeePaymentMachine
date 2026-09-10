package sonas.griever.shopee.fm.search;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GBitmap;
import griever.app.tools.GView;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.fm.UIFragment;
import sonas.griever.shopee.fm.payment.PaymentAndConfirmOrderFragment;
import sonas.griever.shopee.obj.param.KioskErrorRecord;
import sonas.griever.shopee.obj.param.ShopeeErrorRecord;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.soyal.standard.obj.DeviceEventCode;

public class VerifyCodeFragment extends UIFragment {

    private static final int CancelID = 310;
    private static final int NextID = 311;

    private TextView NextTV;

    private TextView[] CodeTVs = new TextView[6];
    private TextView[] PadTVs = new TextView[10];

    private StringBuilder CodeSB = new StringBuilder();

    public VerifyCodeFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public VerifyCodeFragment(Context context) {
        super(context);
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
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
        Title_TV.setText(getLString("getInputVerifyCode"));
        setTextBold(Title_TV);
        title_layout.addView(Title_TV);

        LinearLayout phone_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        phone_layout.setLayoutParams(lparams);
        phone_layout.setGravity(Gravity.CENTER_VERTICAL);
        title_layout.addView(phone_layout);

        for (int i = 0; i < CodeTVs.length; i++) {
            TextView tv = null;
            tv = getNumTextView(true);
            CodeTVs[i] = tv;
            phone_layout.addView(tv);
        }

        GridLayout num_pad_layout = new GridLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        num_pad_layout.setLayoutParams(lparams);
        num_pad_layout.setColumnCount(3);
        num_pad_layout.setRowCount(4);
//        num_pad_layout.setAlignmentMode();
        title_layout.addView(num_pad_layout);

        for (int i = 0; i < 12; i++) {
            if (i <= 8) {
                TextView tv = getPadTextView(i + 1, String.valueOf(i + 1));
                num_pad_layout.addView(tv);
                PadTVs[i] = tv;
            } else if (i == 10) { // 0
                TextView tv = getPadTextView(i, String.valueOf(0));
                num_pad_layout.addView(tv);
                PadTVs[9] = tv;
            } else if (i == 11) { // backspace
                ImageView iv = new ImageView(getActivity());
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.setGravity(Gravity.CENTER | Gravity.FILL);
                params.setMargins(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
                iv.setLayoutParams(params);
                iv.setImageBitmap(GBitmap.getResSoftBitmap(getActivity(), R.drawable.backspace));
                iv.setColorFilter(getBigTitleTextColor(), PorterDuff.Mode.MULTIPLY);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setOnClickListener(backspaceListener);
                num_pad_layout.addView(iv);
            } else { // 空白
                TextView tv = new TextView(getActivity());
                num_pad_layout.addView(tv);
            }
        }

        TextView title_tv = null;

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BigMTitleSize));
        title_tv.setText(getLString("getVerifyCodeUseTip"));
        title_layout.addView(title_tv);

        ImageView memo_tv = new ImageView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(GSet.Margin50, GSet.Margin10, GSet.Margin50, GSet.Margin10);
        memo_tv.setLayoutParams(lparams);
        memo_tv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        memo_tv.setImageBitmap(getLDrawableO("verify_code_memo"));
        title_layout.addView(memo_tv);


        LinearLayout bottom_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        bottom_layout.setLayoutParams(rparams);
        bottom_layout.setOrientation(LinearLayout.HORIZONTAL);
        bottom_layout.setGravity(Gravity.CENTER);
        bottom_layout.setPadding(GSet.Margin10, 0, GSet.Margin50, GSet.Margin30);
        MainLayout.addView(bottom_layout);

        NextTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        NextTV.setLayoutParams(lparams);
        NextTV.setGravity(Gravity.CENTER);
        NextTV.setTextColor(getDrawablePack().DefNextBtnTextColor);
        setBackground(NextTV, getDefNextBtnBGDrawable());
        NextTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        NextTV.setOnClickListener(nextListener);
        NextTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        NextTV.setText(getNextArrowLS("getNext"));
        bottom_layout.addView(NextTV);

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
        BackTV.setText(getBackArrowLS("getHome"));
        BackTV.setId(CancelID);
        BackTV.setOnClickListener(onClickListener);
        bottom_layout.addView(BackTV);

    }

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            switch (view.getId()) {
                case CancelID:
                    MainActivity.popBack();
                    break;
                case NextID:
                    goNext();
                    break;
            }
        }
    };

    private View.OnClickListener nextListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            goNext();
        }
    };

    public void goNext() {
        if (CodeSB.length() != 6) {
            ShowDialog.showToastView("請輸入完整取件驗證碼");
            return;
        }
        String code = CodeSB.toString();
        processRequest(code);
        cleanInput();
    }

    public void goShowConfirmOrder(ShopeeTools.ShopeeVerifyPIN obj) {
        MainActivity.popBack();
        PaymentAndConfirmOrderFragment fm = new PaymentAndConfirmOrderFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, PaymentAndConfirmOrderFragment.class);
    }


    private View.OnClickListener backspaceListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            clearInput();
        }
    };

    private View.OnClickListener padListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            int id = view.getId();
            if (id <= 9 || id == 10) {
                addDigit(((TextView) view).getText().toString());
            }
        }
    };

    // 鍵盤按鈕
    public TextView getPadTextView(int id, String num) {
        TextView tv = new TextView(getActivity());
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.setMargins(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
        lparams.width = GSet.getMargin(100);
        tv.setGravity(Gravity.CENTER);
        tv.setLayoutParams(lparams);
        tv.setTextColor(getDrawablePack().DefPadBtnTextColor);
        setBackground(tv, getDefPadBtnBGDrawable());
        tv.setTextSize(GSet.getScaleFloat(BigTitleSize));
        tv.setOnClickListener(padListener);
//        setTextBold(tv);
//        title_layout.addView(PhoneShowTV);
        tv.setId(id);
        tv.setText(num);
        return tv;
    }


    // 電話顯示
    public TextView getNumTextView(boolean underline) {
        TextView tv = new TextView(getActivity());
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.rightMargin = GSet.getMargin(5);
        lparams.width = GSet.getMargin(32);
        tv.setLayoutParams(lparams);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        tv.setTextColor(getBigTitleTextColor());
        setTextBold(tv);
//        tv.setId(id);
        if (underline) {
            Drawable simpleUnderline = createUnderlineDrawable(2);
            tv.setBackground(simpleUnderline);
        }
        return tv;
    }

    // 刷新顯示
    private void updateDisplay() {
        for (int i = 0; i < CodeTVs.length; i++) {
            int p = i;
            if (p < CodeSB.length()) {
                CodeTVs[i].setText(String.valueOf(CodeSB.charAt(p)));
            } else {
                CodeTVs[i].setText(null);
            }
        }
    }

    private void addDigit(String digit) {
        if (CodeSB.length() < 6) {
            CodeSB.append(digit);
            updateDisplay();
        }
    }

    private void clearInput() {
        if (CodeSB.length() > 0) {
            CodeSB.deleteCharAt(CodeSB.length() - 1);
            updateDisplay();
        }
    }

    private void cleanInput() {
        CodeSB.setLength(0);
        updateDisplay();
    }

    // 底線背景
    private Drawable createUnderlineDrawable(int lineHeight) {

        // 創建底線的 ShapeDrawable
        GradientDrawable underline = new GradientDrawable();
        underline.setShape(GradientDrawable.RECTANGLE);
        underline.setColor(getDrawablePack().BigTitleTextColor);
        underline.setSize(-1, lineHeight);

        // 如果需要圓角等，可以在這裡設定 GradientDrawable 的其他屬性

        // 創建一個透明的 Drawable 作為頂層 (讓文字可見)
        GradientDrawable transparentLayer = new GradientDrawable();
        transparentLayer.setColor(Color.TRANSPARENT); // 或者 TextView 的背景色 (如果 TextView 本身有背景色)

        // 將底線和透明層組合成 LayerDrawable
        Drawable[] layers = new Drawable[2];
        layers[0] = transparentLayer; // 透明層在下 (索引0)
        layers[1] = underline;        // 底線在上 (索引1)

        LayerDrawable layerDrawable = new LayerDrawable(layers);
        layerDrawable.setLayerInset(1, 0, 0, 0, 5);
        layerDrawable.setLayerGravity(1, Gravity.BOTTOM);
        return layerDrawable;
    }


    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }


    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    /**
     * 查詢訂單
     */
    private Runnable processRunnable;
    private String VerifyCode;

    public synchronized void processRequest(String verify_code) {
        if (processRunnable != null) {
            return;
        }
        showWaitingDialog();
        VerifyCode = verify_code;
        processRunnable = requestRunnable;
        ICheckApplication.cachedThreadPool.execute(processRunnable);
    }

    private Runnable requestRunnable = new Runnable() {
        @Override
        public void run() {
            ShopeeTools.ShopeeVerifyPIN obj = null;
            try {
                String url = ICheckApplication.Param_ShopeeURL;
                String token = getToken(false);
                ShopeeTools.ShopeeBooking b_obj = getExParam(SysParam.ShopeeBooking, ShopeeTools.ShopeeBooking.class);
                System.out.println("verifyPIN:" + b_obj.outbound_task_id);
                obj = ShopeeTools.verifyPIN(url, getShopeeHeader(token), b_obj.outbound_task_id, VerifyCode, ICheckApplication.Param_ShopeePointID);

                if (obj != null && obj.isSuccess() && obj.isVerify()) {
                    try {
//                        String msg = "通知PMS使用房間，房號:" + r_no;
//                        ICheckLog.insertICheckLog(msg, ICheckLog.TYPE_NORMAL);
//                        saveOperationEventLog(0, getOperationName() + " " + msg, null, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    final ShopeeTools.ShopeeVerifyPIN f_obj = obj;
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            goShowConfirmOrder(f_obj);
                        }
                    });
                } else {
                    throw new Exception("Shopee verifyPIN");
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    String desc = "校驗PIN碼";
                    desc += "，輸入號碼:" + VerifyCode;
                    String e_msg = "API失敗";
                    if (obj != null) {
                        desc += "，retcode:" + obj.retcode;
                        desc += "，message:" + obj.message;
                        e_msg = obj.message;
                    }
                    BaseFragment.saveICheckLog(desc);
                    ShopeeErrorRecord.insertError("校驗PIN碼API", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                            DeviceEventCode.EVENT_CODE_SEND_SCAN_ID_NO_VERIFICATION, e_msg
                            , ShopeeTools.ShopeeError.ERROR_TYPE_API_ERROR, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                    KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_SPX_API_3_ERROR, desc);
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
