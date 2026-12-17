package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import griever.app.cview.GImage;
import griever.app.tools.GBitmap;
import griever.app.tools.GPref;
import griever.app.tools.GView;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import sonas.griever.other.tools.PDFToBitmap;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.GCoreService;
import sonas.griever.shopee.core.GPIOManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.custom.CSpinnerView;
import sonas.griever.shopee.custom.CustomViews;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.fm.maintain.ChooseMaintainActionFragment;
import sonas.griever.shopee.fm.payment.PaymentAndConfirmOrderFragment;
import sonas.griever.shopee.fm.search.ReOpenStoreFragment;
import sonas.griever.shopee.fm.search.ShowAlarmMaintainFragment;
import sonas.griever.shopee.fm.search.VerifyCodeFragment;
import sonas.griever.shopee.protocol.HilleverTools;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.obj.param.KioskErrorRecord;
import sonas.griever.shopee.obj.param.ShopeeErrorRecord;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.MLangPack;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.sonas.obj.account.UserAccountData;
import sonas.griever.soyal.standard.obj.DeviceEventCode;
import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.obj.ViewAction;

public class MainFragment extends UIFragment {

    private static MainFragment instance;

    public static MainFragment getInstance() {
        return instance;
    }

    private static final int PatchIconID = 302;
    private static final int SysIconID = 303;

    public static boolean changeMenu = false;

    public boolean isInitJYTools;
    private boolean isConstructor;
    private boolean isResumed;

    private TextView[] PadTVs = new TextView[10];
    private TextView NextTV;
    private LinearLayout AlarmLayout;
    private TextView AlarmMsg_TV;

    private TextView[] PhoneNumTVs = new TextView[10];

    private StringBuilder PhoneNumSB = new StringBuilder();

    private ImageView ReceiveCoinIV;
    private ImageView Coin1DispenseIV;
    private ImageView Coin5DispenseIV;
    private ImageView Coin10DispenseIV;
    private ImageView Coin50DispenseIV;
    private ImageView MainBillModuleIV;
    private ImageView DispenseBillIV;
    private ImageView ReceiveBillIV;
    private ImageView PrinterIV;
    private ImageView ShopeeServerIV;
    private EditText CheckInCodeET;
    private long lastPrinterDoorQrAt;


    public MainFragment() {
        super(MainActivity.instance);
        isConstructor = true;
    }

    @SuppressLint("ValidFragment")
    public MainFragment(Context context) {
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
        SerialCoreManager.setOnStatusChangeListener(mOnStatusChangeListener);
        checkStatus();
        registerReceiver();
        changeMenu = true;
        instance = this;

        if (Build.VERSION.SDK_INT >= 23 && !isConstructor) {
            new Thread() {
                public void run() {
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    isInitJYTools = true;
                }
            }.start();
        } else {
            new Thread() {
                public void run() {
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    isInitJYTools = true;
                }
            }.start();
        }

        isConstructor = false;
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        TextView title_tv = null;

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

        AlarmLayout = new LinearLayout(getActivity());
//        rparams = GView.getRLParam();
//        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
//        rparams.setMargins(0, getTitleTop() - 100, 0, 0);
        lparams = GView.getLLParam();
        lparams.bottomMargin = GSet.Margin50;
        AlarmLayout.setLayoutParams(lparams);
        AlarmLayout.setGravity(Gravity.CENTER_VERTICAL);
        AlarmLayout.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        setBackground(AlarmLayout, getRadiusBackground(getDrawablePack().AlarmNoticeBGColor, 5));
        title_layout.addView(AlarmLayout);
        AlarmLayout.setVisibility(View.INVISIBLE);

        ImageView alarm_tv = new ImageView(getActivity());
        lparams = GView.getLLParam();
        lparams.setMargins(GSet.Margin5, 0, GSet.Margin5, 0);
        alarm_tv.setLayoutParams(lparams);
        GSet.setViewSize(30, 30, alarm_tv);
        alarm_tv.setImageBitmap(getLDrawableO("alarm_mark"));
        AlarmLayout.addView(alarm_tv);

        AlarmMsg_TV = new TextView(getActivity());
        lparams = GView.getLLParam();
        AlarmMsg_TV.setLayoutParams(lparams);
        AlarmMsg_TV.setTextColor(Color.WHITE);
        AlarmMsg_TV.setTextSize(GSet.getScaleFloat(BigSTitleSize));
//        AlarmMsg_TV.setText(getLString("getCoinMaintainMsg"));
//        AlarmMsg_TV.setText(getLString("getBillMaintainMsg"));
        AlarmMsg_TV.setText(getLString("getBillAndCoinMaintainMsg"));
        AlarmMsg_TV.setGravity(Gravity.CENTER);
        setTextBold(AlarmMsg_TV);
        AlarmLayout.addView(AlarmMsg_TV);
        AlarmLayout.setVisibility(View.INVISIBLE);


        Title_TV = new TextView(getActivity());
        lparams = GView.getLLParam();
        Title_TV.setLayoutParams(lparams);
        Title_TV.setTextColor(getBigTitleTextColor());
        Title_TV.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        Title_TV.setText(getLString("getInputPhoneNumber"));
        setTextBold(Title_TV);
        title_layout.addView(Title_TV);

        LinearLayout phone_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        phone_layout.setLayoutParams(lparams);
        phone_layout.setGravity(Gravity.CENTER_VERTICAL);
        title_layout.addView(phone_layout);

        for (int i = 0; i < PhoneNumTVs.length; i++) {
            TextView tv = null;
            if (i == 0) {
                tv = getNumTextView(false);
                tv.setText("0");
            } else if (i == 1) {
                tv = getNumTextView(false);
                tv.setText("9");
            } else {
                tv = getNumTextView(true);
            }
            PhoneNumTVs[i] = tv;
            phone_layout.addView(tv);
        }

//        PhoneShowTV = new TextView(getActivity());
//        lparams = GView.getLLParam();
//        lparams.width = GSet.getMargin(400);
//        PhoneShowTV.setLayoutParams(lparams);
//        PhoneShowTV.setTextColor(getBigTitleTextColor());
//        PhoneShowTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
//        PhoneShowTV.setText("09");
//        setTextBold(PhoneShowTV);
//        title_layout.addView(PhoneShowTV);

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

        TextView version_tv = new TextView(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        version_tv.setLayoutParams(rparams);
        version_tv.setText(SysParam.NOW_APP_VERSION_NAME);
        version_tv.setTextSize(8);
        version_tv.setTextColor(MySQL.isTest ? Color.RED : Color.GRAY);
        MainLayout.addView(version_tv);


        LinearLayout status_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.leftMargin = GSet.Margin30;
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                rparams.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
                rparams.topMargin = GSet.getMargin(100);
                break;
            case KioskSys.MT_LANDSCAPE:
            default:
                rparams.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
                rparams.topMargin = GSet.getMargin(70);
                break;
        }
        status_layout.setLayoutParams(rparams);
        status_layout.setGravity(Gravity.CENTER_VERTICAL);
        MainLayout.addView(status_layout);


        ReceiveCoinIV = getDisconnectIcon(R.drawable.receive_coin_disconnect);
        Coin1DispenseIV = getDisconnectIcon(R.drawable.coin_1_dispense_disconnect);
        Coin5DispenseIV = getDisconnectIcon(R.drawable.coin_5_dispense_disconnect);
        Coin10DispenseIV = getDisconnectIcon(R.drawable.coin_10_dispense_disconnect);
        Coin50DispenseIV = getDisconnectIcon(R.drawable.coin_50_dispense_disconnect);
        MainBillModuleIV = getDisconnectIcon(R.drawable.main_bill_module_disconnect);
        DispenseBillIV = getDisconnectIcon(R.drawable.dispense_bill_disconnect);
        ReceiveBillIV = getDisconnectIcon(R.drawable.receive_bill_disconnect);
        PrinterIV = getDisconnectIcon(R.drawable.printer_disconnect);
        ShopeeServerIV = getDisconnectIcon(R.drawable.shopee_server_disconnect);

        status_layout.addView(ReceiveCoinIV);
        status_layout.addView(Coin1DispenseIV);
        status_layout.addView(Coin5DispenseIV);
        status_layout.addView(Coin10DispenseIV);
        status_layout.addView(Coin50DispenseIV);
        status_layout.addView(MainBillModuleIV);
        status_layout.addView(DispenseBillIV);
        status_layout.addView(ReceiveBillIV);
        status_layout.addView(PrinterIV);
        status_layout.addView(ShopeeServerIV);

        GImage patch_iv = new GImage(getActivity());
        rparams = GView.getRLParam();
        patch_iv.setLayoutParams(rparams);
        GSet.setViewSize(80, 100, patch_iv);
        patch_iv.setId(PatchIconID);
        patch_iv.setOnLongClickListener(IconLongClickListener);
        MainLayout.addView(patch_iv);

        GImage sys_iv = new GImage(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        sys_iv.setLayoutParams(rparams);
        GSet.setViewSize(80, 100, sys_iv);
        sys_iv.setId(SysIconID);
        sys_iv.setOnLongClickListener(IconLongClickListener);
        MainLayout.addView(sys_iv);

        CheckInCodeET = new EditText(getActivity());
        rparams = GView.getRLParam();
        rparams.width = 1;
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        CheckInCodeET.setLayoutParams(rparams);
        CheckInCodeET.setSingleLine(true);
        CheckInCodeET.setBackgroundColor(Color.TRANSPARENT);
        CheckInCodeET.setTextColor(Color.TRANSPARENT);
        CheckInCodeET.setTextSize(GSet.getScaleFloat(SmallTitleSize));
        CheckInCodeET.setGravity(Gravity.CENTER);
        CheckInCodeET.setInputType(InputType.TYPE_NULL);
        CheckInCodeET.setOnKeyListener(mOnHIDQRCodeListener);
        MainLayout.addView(CheckInCodeET);
    }

    private ImageView getDisconnectIcon(int res_id) {
        int color_filter = Color.parseColor("#B22222");
        ImageView iv = new ImageView(getActivity());
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.rightMargin = GSet.Margin10;
        lparams.leftMargin = GSet.Margin10;
        iv.setLayoutParams(lparams);
        GSet.setViewSize(60, 118, iv);
        iv.setImageBitmap(GBitmap.getResSoftBitmap(getActivity(), res_id));
        iv.setColorFilter(color_filter, PorterDuff.Mode.MULTIPLY);
        iv.setVisibility(View.GONE);
        return iv;
    }

    private View.OnLongClickListener IconLongClickListener = new View.OnLongClickListener() {

        @Override
        public boolean onLongClick(View v) {
            switch (v.getId()) {
                case SysIconID:
                    showSettingDialog(SETTING_DIALOG_KIOSK_PARAMS);
                    break;
                case PatchIconID:
                    showSettingDialog(SETTING_DIALOG_KIOSK_PATCH);
                    break;
            }
            return true;
        }

    };

    /***/
    private DefaultDialog01 SettingDialog;

    private static final int SETTING_DIALOG_KIOSK_PARAMS = 0;//機台設定
    private static final int SETTING_DIALOG_KIOSK_PATCH = 1;//補給資訊

    private void showSettingDialog(int selection) {

        // if (true) {
        // // // TestFaceFragment fm = new TestFaceFragment(mContext);
        // // // MainActivity.changeFragment(fm, TestFaceFragment.class);
        // TestTempFragment fm = new TestTempFragment(mContext);
        // MainActivity.changeFragment(fm, TestTempFragment.class);
        // return;
        // }

        if (SettingDialog != null) {
            return;
        }

        final int CONFIRM = 100;
        final int CANCEL = 101;

        SettingDialog = new DefaultDialog01(getActivity());

        LinearLayout.LayoutParams lparams = null;

        LinearLayout main_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParamFill();
        lparams.height = -2;
        main_layout.setLayoutParams(lparams);
        main_layout.setGravity(Gravity.CENTER_HORIZONTAL);
        lparams.setMargins(GSet.Margin30, GSet.Margin30, GSet.Margin30, GSet.Margin30);
        main_layout.setOrientation(LinearLayout.VERTICAL);
        SettingDialog.MainLayout.addView(main_layout);

        TextView title_tv = CustomViews.getBigTitleTV(getActivity());
        title_tv.setText(MLangPack.getLogin());
        title_tv.setTextSize(GSet.getScaleFloat(BaseFragment.SubTitleSize));
        main_layout.addView(title_tv);

        final EditText acc_et = new EditText(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(GSet.Margin30, GSet.Margin30, GSet.Margin30, GSet.Margin10);
        acc_et.setLayoutParams(lparams);
        acc_et.setSingleLine();
        acc_et.setTextSize(GSet.getScaleFloat(BaseFragment.SubTitleSize));
        acc_et.setBackgroundResource(R.drawable.et_border);
        acc_et.setTextColor(Color.BLACK);
        acc_et.setGravity(Gravity.CENTER);
        acc_et.setHint(MLangPack.getAccount());
//        setKeyboard(acc_et, CKeyBoard.INPUT_ENGLISH, InputType.TYPE_NULL);
        acc_et.setTag(R.string.pref_fix_location, (GSet.ScreenWidth - 300) / 2);
        main_layout.addView(acc_et);

        final EditText et = new EditText(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(GSet.Margin30, GSet.Margin10, GSet.Margin30,
                GSet.Margin10);
        et.setLayoutParams(lparams);
        et.setSingleLine();
        et.setTextSize(GSet.getScaleFloat(BaseFragment.SubTitleSize));
        // et.setInputType(InputType.TYPE_NULL
        // | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        et.setBackgroundResource(R.drawable.et_border);
        et.setTextColor(Color.BLACK);
        et.setGravity(Gravity.CENTER);
        et.setHint(MLangPack.getPassword());
//        setKeyboard(et, CKeyBoard.INPUT_ENGLISH, InputType.TYPE_NULL);
        et.setTag(R.string.pref_fix_location, (GSet.ScreenWidth - 300) / 2);
        main_layout.addView(et);
        et.setTransformationMethod(PasswordTransformationMethod.getInstance());

//        int selection = GPref.getPrefInt(getActivity(),
//                R.string.pref_last_select_settings, 0);
        String[] data_array = new String[2];
        data_array[0] = MLangPack.getKioskSetting();
        data_array[1] = MLangPack.getPatchNotify();

        final CSpinnerView csv = new CSpinnerView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(GSet.Margin30, GSet.Margin10, GSet.Margin30, GSet.getMargin(100));
        csv.setLayoutParams(lparams);
        csv.setTextSize(GSet.getScaleFloat(BaseFragment.SubTitleSize));
        csv.setTextColor(Color.DKGRAY);
        csv.setBackgroundColor(Color.LTGRAY);
        csv.setGravity(Gravity.CENTER);
        csv.setData(data_array);
        csv.setEnabled(false);
        main_layout.addView(csv);
        csv.setSelection(selection);

        LinearLayout button_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(0, GSet.Margin5, 0, 0);
        button_layout.setLayoutParams(lparams);
        button_layout.setGravity(Gravity.CENTER);
        main_layout.addView(button_layout);

        Button comfirm_btn = CustomViews.getButton(getActivity(), CONFIRM,
                getLString("getConfirm"), 120);
        lparams = (LinearLayout.LayoutParams) comfirm_btn.getLayoutParams();
        lparams.setMargins(0, 0, GSet.Margin30, 0);
        comfirm_btn.setOnClickListener(SettingDialog.BtnClickListener);
        comfirm_btn.setTextSize(GSet.getScaleFloat(BaseFragment.BigMTitleSize));
        button_layout.addView(comfirm_btn);
        Button cancel_btn = CustomViews.getButton(getActivity(), CANCEL,
                getLString("getCancel"), 120);
        lparams = (LinearLayout.LayoutParams) cancel_btn.getLayoutParams();
        cancel_btn.setOnClickListener(SettingDialog.BtnClickListener);
        cancel_btn.setTextSize(GSet.getScaleFloat(BaseFragment.BigMTitleSize));
        button_layout.addView(cancel_btn);

        SettingDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {

            @Override
            public void onClick(Dialog dialog, View v) {
                switch (v.getId()) {
                    case CONFIRM:
                        try {
                            GPref.putInt(getActivity(),
                                    R.string.pref_last_select_settings,
                                    csv.getSelectedItemPosition());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        String acc = acc_et.getText().toString();
                        if (acc.isEmpty()) {
                            String pwd = "";
                            switch (csv.getSelectedItemPosition()) {
                                case 0:
                                    pwd = GPref.getPrefString(getActivity(),
                                            R.string.pref_edit_password,
                                            R.string.pref_default_edit_password);
                                    System.out.println("SET PWD:" + pwd);
                                    break;
                                case 1:// 補給資訊
                                    pwd = GPref.getPrefString(getActivity(),
                                            R.string.pref_cash_info_edit_password,
                                            R.string.pref_default_edit_password);
                                    System.out.println("CASH PWD:" + pwd);
                                    break;
                                default:
                                    break;
                            }
                            if (pwd.equals(et.getText().toString())) {
                                switch (ICheckApplication.NowLanguage) {
                                    case ICheckApplication.LANGUAGE_ZH:
                                    case ICheckApplication.LANGUAGE_EN:
                                        break;
                                    default:
//                                        ICheckApplication
//                                                .changeLanguage(ICheckApplication.Param_HomePageDefLanguage);
                                        break;
                                }
                                switch (csv.getSelectedItemPosition()) {
                                    case 0:
                                        goSetting(null);
                                        break;
                                    case 1:// 補給資訊
                                        goPatchNofitySetting(null);
                                        break;
                                    default:
                                        break;
                                }
                            } else {
                                ShowDialog.showToastView(R.string.input_error);
                            }
                        } else {
                            String pwd = et.getText().toString();
                            boolean have_permission = false;
                            UserAccountData user_obj = null;
                            try {
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            if (user_obj != null) {
                                switch (csv.getSelectedItemPosition()) {
                                    case 0:
                                        have_permission = user_obj
                                                .havePermissions1(UserAccountData.PM1_SETTINGS);
                                        break;
                                    case 1:// 補給資訊
                                        have_permission = user_obj
                                                .havePermissions1(UserAccountData.PM1_PATCH_NOTIFY);
                                        break;
                                    default:
                                        break;
                                }
                            }
                            if (have_permission) {
                                try {
                                } catch (Exception e) {
                                }
                                switch (csv.getSelectedItemPosition()) {
                                    case 0:
                                        goSetting(user_obj);
                                        break;
                                    case 1:// 補給資訊
                                        goPatchNofitySetting(user_obj);
                                        break;
                                    default:
                                        break;
                                }
                            } else {
                                ShowDialog.showToastView(R.string.input_error);
                            }
                        }
                        break;
                    case CANCEL:
                        break;
                }
                dialog.dismiss();
            }
        });

        SettingDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                SettingDialog = null;
//                CkeyBoardManager.instance().removeEditText();
            }
        });

        SettingDialog.show();

    }

    private synchronized void releaseSettingDialog() {
        try {
            if (SettingDialog != null) {
                SettingDialog.dismiss();
            }
        } catch (Exception e) {
        }
        SettingDialog = null;
    }

    private void goSetting(UserAccountData obj) {
        try {
            String msg = "";
            if (obj != null) {
                msg += "[" + obj.Name + "(" + obj.ID + ")]登入設定頁面";
            } else {
                msg += "[管理者(" + 0 + ")]登入設定頁面";
            }
//            DeviceEventLog.insertDeviceEventLog(
//                    DeviceEventCode.EVENT_CODE_LOGIN_SETTINGS,
//                    DeviceEventLog.EVENT_TYPE_NORMAL, "desc:" + msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
        MainActivity.clearBackStack();
        SettingFragment fm = new SettingFragment(mContext);
//        fm.setUserAccountData(obj);
        MainActivity.changeFragment(fm, SettingFragment.class);
    }

    // 補給資訊
    private void goPatchNofitySetting(UserAccountData obj) {
        try {
            String msg = "";
            if (obj != null) {
                msg += "[" + obj.Name + "(" + obj.ID + ")]登入補給資訊";
            } else {
                msg += "[管理者(" + 0 + ")]登入補給資訊";
            }
//            DeviceEventLog.insertDeviceEventLog(
//                    DeviceEventCode.EVENT_CODE_LOGIN_SETTINGS,
//                    DeviceEventLog.EVENT_TYPE_NORMAL, "desc:" + msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
//        MainActivity.clearBackStack();
        ChooseMaintainActionFragment fm = new ChooseMaintainActionFragment(mContext);
//        fm.setUserAccountData(obj);
        MainActivity.changeFragment(fm, ChooseMaintainActionFragment.class);
    }

    public static String createJwt(String client_id, String private_key) throws Exception {
        long currentTimeMillis = System.currentTimeMillis();
        Map<String, Object> claims = new HashMap<>();
        claims.put("client_id", client_id);
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(currentTimeMillis + 1000 * 60 * 60 * 24))  // 設定過期時間（1小時）
                .signWith(getPrivateKey(private_key), SignatureAlgorithm.ES256)  // 使用HS256算法簽名
                .setHeaderParam("typ", "JWT")
                .compact();  // 返回JWT字符串
    }

    public static PrivateKey getPrivateKey(String privateKeyPEM) throws Exception {
        // Base64 解碼
        byte[] encoded = KioskSys.p64(privateKeyPEM);

        // 使用 KeyFactory 和 PKCS8EncodedKeySpec 來解析私鑰
        KeyFactory keyFactory = KeyFactory.getInstance("EC");  // 使用 EC（椭圆曲线）算法
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encoded);
        return keyFactory.generatePrivate(keySpec);
    }

    private View.OnClickListener nextListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            goNext();
        }
    };

    public void test() {
        new Thread() {
            @Override
            public void run() {
                super.run();
                try {
                    String data = MySQL.parseTest();
                    printDocument(PDFToBitmap.getPrintPackByPDFData(data));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();
    }

    /***/
    public void goNext() {
        if (PhoneNumSB.length() != 8) {
            ShowDialog.showToastView("請輸入完整電話");
            return;
        }

        String phone = "09" + PhoneNumSB.toString();

        processRequest(phone);

        // Test
//        ShopeeTools.ShopeeBooking o = new ShopeeTools.ShopeeBooking();
//        o.DetailList = new ArrayList<ShopeeTools.ShopeeDetail>();
//        ShopeeTools.ShopeeDetail o2 = new ShopeeTools.ShopeeDetail();
//        o2.shipment_id = "XT454655555";
//        o2.fee_amount = "0";
//        o.DetailList.add(o2);
//        o.total_amount = "2200";
//        o.order_count = 1;
//        o.recipient_phone = phone;
//        PaymentAndConfirmOrderFragment fm = new PaymentAndConfirmOrderFragment(mContext);
//        fm.ExtraParamHM.put(SysParam.ShopeeBooking, o);
//        MainActivity.changeFragment(fm, PaymentAndConfirmOrderFragment.class);

        cleanInput();
    }

    /***/
    public void onQueryBookingNext(ShopeeTools.ShopeeBooking o, ShopeeTools.ShopeeComplete o2) {

        if (o.has_uncompleted_task) {
            if (o.payment_flag == ShopeeTools.ShopeeBooking.PAYMENT_FLAG_NON_COD) {
                VerifyCodeFragment fm = new VerifyCodeFragment(mContext);
                fm.ExtraParamHM.put(SysParam.ShopeeBooking, o);
                MainActivity.changeFragment(fm, VerifyCodeFragment.class);
            } else {
                if (isCanPayment()) {
                    PaymentAndConfirmOrderFragment fm = new PaymentAndConfirmOrderFragment(mContext);
                    fm.ExtraParamHM.put(SysParam.ShopeeBooking, o);
                    MainActivity.changeFragment(fm, PaymentAndConfirmOrderFragment.class);
                } else {
                    ShowAlarmMaintainFragment fm = new ShowAlarmMaintainFragment(mContext);
                    fm.setShowMsg(getLString("getCashPayMaintainMsg"), getLString("getBillAndCoinMaintainMsg"));
                    fm.ExtraParamHM.put(SysParam.ShopeeBooking, o);
                    MainActivity.changeFragment(fm, ShowAlarmMaintainFragment.class);
                }
            }
        } else {
            ReOpenStoreFragment fm = new ReOpenStoreFragment(mContext);
            fm.ExtraParamHM.put(SysParam.ShopeeBooking, o);
            fm.ExtraParamHM.put(SysParam.ShopeeComplete, o2);
            MainActivity.changeFragment(fm, ReOpenStoreFragment.class);
        }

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

    // 刷新電話顯示
    private void updatePhoneDisplay() {
        for (int i = 2; i < PhoneNumTVs.length; i++) {
            int p = i - 2;
            if (p < PhoneNumSB.length()) {
                PhoneNumTVs[i].setText(String.valueOf(PhoneNumSB.charAt(p)));
            } else {
                PhoneNumTVs[i].setText(null);
            }
        }
    }

    private void addDigit(String digit) {
        if (PhoneNumSB.length() < 8) {
            PhoneNumSB.append(digit);
            updatePhoneDisplay();
        }
    }

    private void clearInput() {
        if (PhoneNumSB.length() > 0) {
            PhoneNumSB.deleteCharAt(PhoneNumSB.length() - 1);
            updatePhoneDisplay();
        }
    }

    private void cleanInput() {
        PhoneNumSB.setLength(0);
        updatePhoneDisplay();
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
    public StateListDrawable getDefBtnBGDrawable() {
        return super.getDefBtnBGDrawable();
    }

    @Override
    public void onResume() {
        super.onResume();
        EventAction = 0;
        MainActivity.instance.setHomeIcon(false);
        GCoreService.setTouchDetectListener(touchDetectListener);
        initProcessTimer();
        initHIDQRCodeTimer();
        focusHIDQRCode();

        isResumed = true;
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    public boolean isNowTopView;

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
        isNowTopView = false;
        releaseProcessTimer();
        releaseHIDQRCodeTimer();
        releaseStandByTimer();
        GCoreService.removeTouchDetectListener();
        MainActivity.instance.setHomeIcon(true);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
        unregisterReceiver();
        SerialCoreManager.removeOnStatusChangeListener(mOnStatusChangeListener);
        try {
            try {
            } catch (Exception e) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void OnLanguageChange(int language) {
        super.OnLanguageChange(language);
    }

    private OnStatusChangeListener mOnStatusChangeListener = new OnStatusChangeListener() {
        @Override
        public void onStatusChange(int device, KioskDeviceStatus obj) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    checkStatus();
                }
            });
        }
    };

    public void showAlarmMsg(String msg) {
        if (msg == null) {
            AlarmLayout.setVisibility(View.INVISIBLE);
        } else {
            AlarmLayout.setVisibility(View.VISIBLE);
            AlarmMsg_TV.setText(msg);
        }
    }

    public boolean isCanPayment() {
        boolean coin_receive_conn = SerialCoreManager.instance().DeviceCoinReceiveStatus.ConnectStatus;
        boolean coin_back_conn = SerialCoreManager.instance().DeviceBackCoin1Status.ConnectStatus
                && SerialCoreManager.instance().DeviceBackCoin5Status.ConnectStatus
                && SerialCoreManager.instance().DeviceBackCoin10Status.ConnectStatus
                && SerialCoreManager.instance().DeviceBackCoin50Status.ConnectStatus;
        boolean bill_receive_conn = SerialCoreManager.instance().DeviceBillReceiveStatus.ConnectStatus
                || SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus;
        boolean bill_dispense_conn = SerialCoreManager.instance().DeviceBillDispenseStatus.ConnectStatus
                || SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus;
        return !(!coin_receive_conn && !bill_receive_conn || !bill_dispense_conn || !coin_back_conn);
    }

    public void setIsDisconnect(ImageView iv, boolean conn) {
        iv.setVisibility(conn ? View.GONE : View.VISIBLE);
    }


    public void checkStatus() {

        boolean coin_receive_conn = SerialCoreManager.instance().DeviceCoinReceiveStatus.ConnectStatus;
        boolean coin_back_conn = SerialCoreManager.instance().DeviceBackCoin1Status.ConnectStatus
                && SerialCoreManager.instance().DeviceBackCoin5Status.ConnectStatus
                && SerialCoreManager.instance().DeviceBackCoin10Status.ConnectStatus
                && SerialCoreManager.instance().DeviceBackCoin50Status.ConnectStatus;
        boolean bill_receive_conn = SerialCoreManager.instance().DeviceBillReceiveStatus.ConnectStatus
                || SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus;
        boolean bill_dispense_conn = SerialCoreManager.instance().DeviceBillDispenseStatus.ConnectStatus
                || SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus;

        // 卡鈔或找零異常
        if (!coin_receive_conn && !bill_receive_conn || !bill_dispense_conn || !coin_back_conn) {
            showAlarmMsg(getLString("getBillAndCoinMaintainMsg"));
        } else if (!bill_receive_conn) {
            showAlarmMsg(getLString("getBillMaintainMsg"));
        } else if (!coin_receive_conn) {
            showAlarmMsg(getLString("getCoinMaintainMsg"));
        } else {
            showAlarmMsg(null);
        }

        setIsDisconnect(ReceiveCoinIV, coin_receive_conn);
        setIsDisconnect(Coin1DispenseIV, SerialCoreManager.instance().DeviceBackCoin1Status.ConnectStatus);
        setIsDisconnect(Coin5DispenseIV, SerialCoreManager.instance().DeviceBackCoin5Status.ConnectStatus);
        setIsDisconnect(Coin10DispenseIV, SerialCoreManager.instance().DeviceBackCoin10Status.ConnectStatus);
        setIsDisconnect(Coin50DispenseIV, SerialCoreManager.instance().DeviceBackCoin50Status.ConnectStatus);
        setIsDisconnect(MainBillModuleIV, SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus);
        setIsDisconnect(DispenseBillIV, SerialCoreManager.instance().DeviceBillDispenseStatus.ConnectStatus);
        setIsDisconnect(ReceiveBillIV, SerialCoreManager.instance().DeviceBillReceiveStatus.ConnectStatus);
//        setIsDisconnect(PrinterIV, SerialCoreManager.instance().DevicePrinterStatus.ConnectStatus);
//        setIsDisconnect(ShopeeServerIV,  SerialCoreManager.instance().DevicePrinterStatus.ConnectStatus);
    }


    private TimeChangeReceiver mTimeChangeReceiver;

    private class TimeChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void registerReceiver() {
        IntentFilter filter = new IntentFilter();

        mKioskUIChangeReceiver = new KioskUIChangeReceiver();
        filter = new IntentFilter();
        filter.addAction(ViewAction.ACTION_KIOSK_UI_UPDATE);
        filter.addAction(ViewAction.ACTION_KIOSK_ICON_UPDATE);
        filter.addAction(ViewAction.ACTION_KIOSK_MAIN_MENU_REFRESH);
        getActivity().registerReceiver(mKioskUIChangeReceiver, filter);

        mTimeChangeReceiver = new TimeChangeReceiver();
        filter = new IntentFilter();
        filter.addAction("android.intent.action.TIME_TICK");
        getActivity().registerReceiver(mTimeChangeReceiver, filter);
    }

    private void unregisterReceiver() {

        try {
            getActivity().unregisterReceiver(mTimeChangeReceiver);
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            getActivity().unregisterReceiver(mKioskUIChangeReceiver);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private KioskUIChangeReceiver mKioskUIChangeReceiver;

    private class KioskUIChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            // System.out.println("time change");
            try {
                if (intent.getAction().equals(ViewAction.ACTION_KIOSK_UI_UPDATE)) {// 顏色
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    try {
                        ((MainActivity) getActivity()).resetDrawable();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (intent.getAction().equals(
                        ViewAction.ACTION_KIOSK_ICON_UPDATE)) {// ICON
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    try {
                        ((MainActivity) getActivity()).resetIcon();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (intent.getAction().equals(
                        ViewAction.ACTION_KIOSK_MAIN_MENU_REFRESH)) {// ICON
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /***/
    // 觸碰顯示操作提示
    private static final long IdleTime = 20 * 1000;
    private Timer standByTimer;
    public static long lastTouchTime = System.currentTimeMillis();

    private boolean initStandByTimer() {
        if (standByTimer != null) {
            return false;
        }
//        System.out.println("MainFragment init standByTimer");
        lastTouchTime = System.currentTimeMillis();
        standByTimer = new Timer();
        standByTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                switch (ICheckApplication.Param_StandByModule) {
                    case KioskSys.STAND_BY_MODULE_DSTV:
                    case KioskSys.STAND_BY_MODULE_MAINTAIN:
                        break;
                    case KioskSys.STAND_BY_MODULE_DEFAULT:
                    default:
                        switch (ICheckApplication.Param_StandbyMode) {
                            case 1:
                            case 2:
                                break;
                            default:
                                return;
                        }
                        break;
                }
                try {
                    if (SerialCoreManager.instance().DeviceDetectDeviceStatus.ConnectStatus) {
                        lastTouchTime = System.currentTimeMillis();
                    }
                    boolean is_now_show = isNowShow();
                    if (!is_now_show) {
                        lastTouchTime = System.currentTimeMillis();
                    }
//                    System.out.println("MainFragment is_now_show:" + is_now_show);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (System.currentTimeMillis() > lastTouchTime + IdleTime) {
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (ICheckApplication.NowLanguage != ICheckApplication.Param_HomePageDefLanguage)
                                    ICheckApplication.changeLanguage(ICheckApplication.Param_HomePageDefLanguage);
                            } catch (Exception e) {
                            }
                            goStandby();
                            releaseStandByTimer();
                        }
                    });
                }
            }
        }, 0, 1000);
        return true;
    }

    private boolean isNowShow() {
        try {
            BaseFragment fm = MainActivity.instance.getNowFragment();
//            if (fm != null){
//                System.out.println("MainFragment :" + fm.getClass().getName());
//            }else{
//                System.out.println("MainFragment NowFragment null");
//            }
            if (fm == null || fm instanceof MainFragment) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    private void goStandby() {
        switch (ICheckApplication.Param_StandByModule) {
            case KioskSys.STAND_BY_MODULE_DSTV:
            case KioskSys.STAND_BY_MODULE_MAINTAIN:
                MainActivity.changeFragment(new StandbyDSTVFragment(mContext),
                        StandbyDSTVFragment.class);
                break;
            case KioskSys.STAND_BY_MODULE_DEFAULT:
            default:
                switch (ICheckApplication.Param_StandbyMode) {
                    case 1:
                        MainActivity.changeFragment(new StandbyFragment(mContext),
                                StandbyFragment.class);
                        break;
                    case 2:
                        MainActivity.changeFragment(new StandbyWelcomeFragment(mContext),
                                StandbyWelcomeFragment.class);
                        break;
                }
                break;
        }
    }

    private boolean releaseStandByTimer() {
        try {
            if (standByTimer == null) {
                return false;
            }
            System.out.println("MainFragment releaseStandByTimer");
            standByTimer.cancel();
            standByTimer = null;
        } catch (Exception e) {
        }

        return true;
    }

    // 螢幕觸碰事件
    private OnTouchListener touchDetectListener = new OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            lastTouchTime = System.currentTimeMillis();
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        focusHIDQRCode();
                    }
                });
            }
            // System.out.println("onTouch:" + lastTouchTime);
            // if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
            // initStandByTimer();
            // }
            return false;
        }
    };

    /**
     * OnResume 延遲執行
     */
    private Timer processTimer;

    private boolean initProcessTimer() {
        if (processTimer != null) {
            return false;
        }
        processTimer = new Timer();
        processTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    GPIOManager o = SerialCoreManager.getGPIOManager();
                    if (o.getLEDStatus() != GPIOManager.LED_STATUS_GREEN) {
                        o.ChangeLEDStatus(GPIOManager.LED_STATUS_GREEN, true);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 1500);
        return true;
    }

    private Timer hidQRCodeTimer;

    private boolean initHIDQRCodeTimer() {
        if (hidQRCodeTimer != null) {
            return false;
        }
        hidQRCodeTimer = new Timer();
        hidQRCodeTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    switch (ICheckApplication.Param_QRCodeModule) {
                        case KioskSys.QRCODE_MODULE_NONE:
                        case KioskSys.QRCODE_MODULE_HID:
                        case KioskSys.QRCODE_MODULE_DEVICE:
                            if (CheckInCodeET != null && !CheckInCodeET.isFocused()) {
                                mHandler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        focusHIDQRCode();
                                    }
                                });
                            }
                            break;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 1000, 1000);
        return true;
    }

    private boolean releaseHIDQRCodeTimer() {
        try {
            if (hidQRCodeTimer == null) {
                return false;
            }
            hidQRCodeTimer.cancel();
            hidQRCodeTimer = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    private void focusHIDQRCode() {
        if (CheckInCodeET == null || SettingDialog != null) {
            return;
        }
        try {
            if (!CheckInCodeET.isFocused()) {
                CheckInCodeET.requestFocus();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private View.OnKeyListener mOnHIDQRCodeListener = new View.OnKeyListener() {
        @Override
        public boolean onKey(View v, int keyCode, KeyEvent event) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                checkHIDQRCode();
            }
            return false;
        }
    };

    private synchronized void checkHIDQRCode() {
        if (CheckInCodeET == null) {
            return;
        }
        String code = CheckInCodeET.getText().toString();
        CheckInCodeET.setText(null);
        if (code == null || code.trim().length() == 0) {
            return;
        }
        try {
            saveICheckLog("HID 掃描QRCode:" + ReaderTools.ConvHex(code.getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        openPrinterDoorIfMatch(code);
    }

    private void openPrinterDoorIfMatch(String data) {
        if (data == null) {
            return;
        }
        String scanned = data.replace("\r", "").replace("\n", "").trim();
        String configured = GPref.getPrefString(getActivity(), R.string.pref_printer_door_qrcode, "");
        if (configured == null) {
            return;
        }
        configured = configured.trim();
        if (configured.length() == 0 || !configured.equals(scanned)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastPrinterDoorQrAt < 2000) {
            return;
        }
        lastPrinterDoorQrAt = now;
        new Thread() {
            @Override
            public void run() {
                boolean ok = false;
                try {
                    if (SerialCoreManager.isReady() && SerialCoreManager.instance().lockCtrlThread != null) {
                        HilleverTools.HilleverPack res = SerialCoreManager.instance().lockCtrlThread.ctrlPrinterLock();
                        ok = res != null && HilleverTools.isOperationSuccess(res);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                final boolean opened = ok;
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (opened) {
                            saveICheckLog("固定QRCode開啟熱感機門");
                            ShowDialog.showToastView("熱感機門已開啟", true);
                        } else {
                            saveICheckLog("固定QRCode開啟熱感機門失敗");
                            ShowDialog.showToastView("熱感機門開啟失敗");
                        }
                    }
                });
            }
        }.start();
    }

    private boolean releaseProcessTimer() {
        try {
            if (processTimer == null) {
                return false;
            }
            processTimer.cancel();
            processTimer = null;
        } catch (Exception e) {
        }
        return true;
    }

    /**
     * 查詢訂單
     */
    private Runnable processRunnable;
    private String QueryPhoneNo;

    public synchronized void processRequest(String phone) {
        if (processRunnable != null) {
            return;
        }
        showWaitingDialog();
        QueryPhoneNo = phone;
        processRunnable = requestRunnable;
        ICheckApplication.cachedThreadPool.execute(processRunnable);
    }

    private Runnable requestRunnable = new Runnable() {
        @Override
        public void run() {
            ShopeeTools.ShopeeBooking obj = null;
            try {
                String url = ICheckApplication.Param_ShopeeURL;
                String token = getToken(false);

                obj = ShopeeTools.queryBooking(url, getShopeeHeader(token), QueryPhoneNo, ICheckApplication.Param_ShopeePointID);

//                if (obj != null && !obj.isSuccess() && obj.retcode == 9000025) { // token過期,重取Token
//                    obj = null;
//                    token = getToken(false);
//                    obj = ShopeeTools.queryBooking(url, getShopeeHeader(token), QueryPhoneNo, ICheckApplication.Param_ShopeePointID);
//                }

                if (obj != null && obj.isSuccess()) {
                    ShopeeTools.ShopeeComplete c_obj = null;
                    if (!obj.has_uncompleted_task) {
                        try {
                            c_obj = ShopeeTools.reopenBox(url, getShopeeHeader(token), obj.recently_completed_task_id, ICheckApplication.Param_ShopeePointID);
                        } catch (Exception e) {
                            e.printStackTrace();
                            String desc = "重開Box失敗";
                            desc += "，輸入號碼:" + QueryPhoneNo;
                            desc += "，task_id:" + obj.recently_completed_task_id;
                            String e_msg = "API失敗";
                            if (c_obj != null) {
                                desc += "，retcode:" + c_obj.retcode;
                                desc += "，message:" + c_obj.message;
                                e_msg = c_obj.message;
                            }
                            BaseFragment.saveICheckLog(desc);
                            ShopeeErrorRecord.insertError("重新打開櫃門API", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                                    DeviceEventCode.EVENT_CODE_SEND_REISSUE_ROOM_KEY_OTP, e_msg
                                    , ShopeeTools.ShopeeError.ERROR_TYPE_API_ERROR, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                            KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_SPX_API_5_ERROR, desc);
                        }
                        if (c_obj != null && c_obj.isSuccess()) {

                        } else {
                            throw new Exception("reopenBox fail");
                        }
                    }
                    final ShopeeTools.ShopeeBooking f_obj = obj;
                    final ShopeeTools.ShopeeComplete fc_obj = c_obj;
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            onQueryBookingNext(f_obj, fc_obj);
                        }
                    });
                } else {
                    throw new Exception("Shopee queryBooking");
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    String desc = "查詢訂單失敗";
                    desc += "，輸入號碼:" + QueryPhoneNo;
                    String e_msg = "API失敗";
                    if (obj != null) {
                        desc += "，retcode:" + obj.retcode;
                        desc += "，message:" + obj.message;
                        e_msg = obj.message;
                    }
                    BaseFragment.saveICheckLog(desc);
                    ShopeeErrorRecord.insertError("通過手機號進行取件API", ShopeeTools.ShopeeError.DEVICE_STATUS_ERROR,
                            DeviceEventCode.EVENT_CODE_QUERY_BOOKING_DATA, e_msg
                            , ShopeeTools.ShopeeError.ERROR_TYPE_API_ERROR, null, ShopeeTools.ShopeeError.DEVICE_ISSUE_CODE_REPAIRING);
                    if (obj != null && obj.retcode > 0){
                        switch (obj.retcode){
                            case 2002022:
                                break;
                            default:
                                KioskErrorRecord.insert(KioskErrorRecord.ERROR_CODE_SPX_API_2_ERROR, desc);
                                break;
                        }
                    }
                } catch (Exception e2) {
                }
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        onErrorException(true);
                        ShowDialog.showToastView("查無訂單");
                    }
                });
            } finally {
                dismissWaitingDialog();
                processRunnable = null;
            }
        }
    };

}
