package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.innohi.YNHAPI;

import org.apache.http.conn.util.InetAddressUtils;
import org.json.JSONArray;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import griever.app.cview.GImage;
import griever.app.obj.ActionPackage;
import griever.app.tools.GColor;
import griever.app.tools.GDate;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.jcm.device.F53;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.amain.initActivity;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.custom.CSpinnerView;
import sonas.griever.shopee.custom.OriginButton;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.LangPack;
import sonas.griever.shopee.sys.MLangPack;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.shopee.sys.params.HotelPermissionPack;
import sonas.griever.sonas.obj.account.CashAccountData;
import sonas.griever.sonas.obj.account.UserAccountData;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.standard.obj.KioskSys;

public class SettingFragment extends DefFragment {

    private static final int SettingStartID = 10000000;
    private static final int ButtonLayoutID = 900;

    private LinearLayout ButtonLayout;

    private static final int ExitID = 101;
    private static final int BackID = 102;
    private static final int HomeID = 99;
    private static final int CheckVersionID = 309;
    private static final int RebootID = 103;

    private static final int OpenDO = 104;
    private static final int CloseDO = 105;
    private static final int TestCardOutID = 106;
    private static final int F53CstSettingID = 107;
    private static final int JCMCstSettingID = 108;
    private static final int InitShopeeID = 109;


    private boolean isExit = false;
    private int TextFixSize = 30;

    private int Margin5 = GSet.getMargin(5);
    private int Margin30 = GSet.getMargin(30);

    private int textColor = Color.BLACK;

    private UserAccountData mUserAccountData;

    private int[] CstsType = new int[4];
    private int[] JCMCstsType = new int[4];

    public void setUserAccountData(UserAccountData obj) {
        mUserAccountData = obj;
    }

    public SettingFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public SettingFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
    }

    private void setComponent() {
        RelativeLayout.LayoutParams rparams = null;

        TextView value_tv = null;

        ScrollView sv = new ScrollView(getActivity());
        rparams = GView.getRLParamFill();
        rparams.setMargins(0, getTitleTop(), 0, 0);
        rparams.addRule(RelativeLayout.ABOVE, ButtonLayoutID);
        sv.setLayoutParams(rparams);
        MainLayout.addView(sv);

        LinearLayout main_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParamFill();
        rparams.addRule(RelativeLayout.CENTER_IN_PARENT);
        main_layout.setOrientation(LinearLayout.VERTICAL);
        // main_layout.setGravity(Gravity.CENTER);
        main_layout.setLayoutParams(rparams);
        sv.addView(main_layout);

        value_tv = new TextView(getActivity());
        value_tv.setTextSize(GSet.TextSize + GSet.getScaleFloat(TextFixSize));
        LayoutParams lparams = GView.getLLParam();
        lparams.width = -1;
        value_tv.setLayoutParams(lparams);
        value_tv.setText("IP:" + getIPAddress(true) + " M:" + ICheckApplication.Param_MachineCode);
        value_tv.setTextColor(getNormalTextColor());
        main_layout.addView(value_tv);

        String[] data_array;

        //
//        CSpinnerView enable_receive_coin_spn = setSPNLayout(
//                pm(SysParam.SYS_PARAM_ENABLE_RECEIVE_COIN), main_layout,
//                R.string.enable_receive_coin, KioskSys.getEnableList());
//        enable_receive_coin_spn.setSelection(ICheckApplication.Param_EnableReceiveCoin);
//        enable_receive_coin_spn.setOnItemChangeListener(spnChangeListener);

        data_array = new String[2];
        data_array[0] = "預設";
        data_array[1] = "翻轉";
        CSpinnerView screen_orientation_spn = setSPNLayout(0, main_layout, MLangPack.getScreenOrientation(),
                KioskSys.SYS_PARAM_SCREEN_ORIENTATION, data_array);
        screen_orientation_spn.setSelection(ICheckApplication.Param_ScreenOrientation);
        screen_orientation_spn.setOnItemChangeListener(spnChangeListener);


        // 蝦皮PointID
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_SHOPEE_POINT_ID), main_layout,
                R.string.shopee_point_id, R.string.shopee_point_id,
                ICheckApplication.Param_ShopeePointID);


        // 鎖控制板RS485
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_LOCK_CTRL_RS485_NAME), main_layout,
                R.string.tty_lock_ctrl_rs485_name, R.string.tty_lock_ctrl_rs485_name,
                ICheckApplication.Param_ttyLockCtrlRS485Name);

        // 主收鈔模組RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_MAIN_BILL_MODULE_RS232_NAME), main_layout,
                R.string.tty_main_bill_module_rs232, R.string.tty_main_bill_module_rs232,
                ICheckApplication.Param_ttyMainBillModuleRS232Name);

        // 收鈔機RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_BILL_RECEIVE_RS232_NAME), main_layout,
                R.string.tty_bill_receive_rs232, R.string.tty_bill_receive_rs232,
                ICheckApplication.Param_ttyBillReceiveRS232Name);

        // 找鈔模組RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_BILL_DISPENSE_RS232_NAME), main_layout,
                R.string.tty_bill_dispense_rs232, R.string.tty_bill_dispense_rs232,
                ICheckApplication.Param_ttyBillDispenseRS232Name);

        // 投幣模組RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_COIN_RECEIVE_RS232_NAME), main_layout,
                R.string.tty_coin_receive_rs232, R.string.tty_coin_receive_rs232,
                ICheckApplication.Param_ttyCoinReceiveRS232Name);

        // 退幣Hopper1RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_1_RS232_NAME), main_layout,
                R.string.tty_back_coin_hopper_1_rs232, R.string.tty_back_coin_hopper_1_rs232,
                ICheckApplication.Param_ttyBackCoinHopper1RS232Name);

        // 退幣Hopper2RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_2_RS232_NAME), main_layout,
                R.string.tty_back_coin_hopper_2_rs232, R.string.tty_back_coin_hopper_2_rs232,
                ICheckApplication.Param_ttyBackCoinHopper2RS232Name);

        // 退幣Hopper3RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_3_RS232_NAME), main_layout,
                R.string.tty_back_coin_hopper_3_rs232, R.string.tty_back_coin_hopper_3_rs232,
                ICheckApplication.Param_ttyBackCoinHopper3RS232Name);

        // 退幣Hopper4RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_4_RS232_NAME), main_layout,
                R.string.tty_back_coin_hopper_4_rs232, R.string.tty_back_coin_hopper_4_rs232,
                ICheckApplication.Param_ttyBackCoinHopper4RS232Name);


        // QRCodeRS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_QRCODE_RS232_NAME), main_layout,
                R.string.tty_qrcode_rs232, R.string.tty_qrcode_rs232,
                ICheckApplication.Param_ttyQRCodeRS232Name);

        // 熱感機RS232
        value_tv = setLayout(
                pm(SysParam.SYS_PARAM_TTY_PRINTER_RS232_NAME), main_layout,
                R.string.tty_printer_rs232, R.string.tty_printer_rs232,
                ICheckApplication.Param_ttyPrinterRS232Name);

        value_tv = setLayout(main_layout, getString(R.string.printer_door_qrcode),
                R.string.pref_printer_door_qrcode,
                GPref.getPrefString(getActivity(), R.string.pref_printer_door_qrcode, ""));

        value_tv = setLayout(main_layout, getString(R.string.alarm_main_bill_count),
                R.string.pref_alarm_main_bill_count,
                GPref.getPrefString(getActivity(), R.string.pref_alarm_main_bill_count, String.valueOf(PatchManager.DEFAULT_MAIN_BILL_FULL_COUNT)));
        value_tv = setLayout(main_layout, getString(R.string.alarm_bill_count),
                R.string.pref_alarm_bill_count,
                GPref.getPrefString(getActivity(), R.string.pref_alarm_bill_count, String.valueOf(PatchManager.DEFAULT_BILL_FULL_COUNT)));
        value_tv = setLayout(main_layout, R.string.alarm_bill_dispense_cassette_count, R.string.pref_alarm_bill_dispense_cassette_count, true);
        value_tv = setLayout(main_layout, R.string.alarm_one_coin_count, R.string.pref_alarm_one_coin_count, true);
        value_tv = setLayout(main_layout, getString(R.string.alarm_one_coin_full_notify_count),
                R.string.pref_alarm_one_coin_full_notify_count,
                GPref.getPrefString(getActivity(), R.string.pref_alarm_one_coin_full_notify_count, String.valueOf(PatchManager.DEFAULT_ONE_COIN_FULL_NOTIFY)));
        value_tv = setLayout(main_layout, getString(R.string.one_coin_full_stop_count),
                R.string.pref_one_coin_full_stop_count,
                GPref.getPrefString(getActivity(), R.string.pref_one_coin_full_stop_count, String.valueOf(PatchManager.DEFAULT_ONE_COIN_FULL_STOP)));
        value_tv = setLayout(main_layout, R.string.alarm_five_coin_count, R.string.pref_alarm_five_coin_count, true);
        value_tv = setLayout(main_layout, getString(R.string.alarm_five_coin_full_notify_count),
                R.string.pref_alarm_five_coin_full_notify_count,
                GPref.getPrefString(getActivity(), R.string.pref_alarm_five_coin_full_notify_count, String.valueOf(PatchManager.DEFAULT_FIVE_COIN_FULL_NOTIFY)));
        value_tv = setLayout(main_layout, getString(R.string.five_coin_full_stop_count),
                R.string.pref_five_coin_full_stop_count,
                GPref.getPrefString(getActivity(), R.string.pref_five_coin_full_stop_count, String.valueOf(PatchManager.DEFAULT_FIVE_COIN_FULL_STOP)));
        value_tv = setLayout(main_layout, R.string.alarm_ten_coin_count, R.string.pref_alarm_ten_coin_count, true);
        value_tv = setLayout(main_layout, getString(R.string.alarm_ten_coin_full_notify_count),
                R.string.pref_alarm_ten_coin_full_notify_count,
                GPref.getPrefString(getActivity(), R.string.pref_alarm_ten_coin_full_notify_count, "1100"));
        value_tv = setLayout(main_layout, getString(R.string.ten_coin_full_stop_count),
                R.string.pref_ten_coin_full_stop_count,
                GPref.getPrefString(getActivity(), R.string.pref_ten_coin_full_stop_count, "1400"));
        value_tv = setLayout(main_layout, R.string.alarm_fifty_coin_count, R.string.pref_alarm_fifty_coin_count, true);
        value_tv = setLayout(main_layout, getString(R.string.alarm_fifty_coin_full_notify_count),
                R.string.pref_alarm_fifty_coin_full_notify_count,
                GPref.getPrefString(getActivity(), R.string.pref_alarm_fifty_coin_full_notify_count, String.valueOf(PatchManager.DEFAULT_FIFTY_COIN_FULL_NOTIFY)));
        value_tv = setLayout(main_layout, getString(R.string.fifty_coin_full_stop_count),
                R.string.pref_fifty_coin_full_stop_count,
                GPref.getPrefString(getActivity(), R.string.pref_fifty_coin_full_stop_count, String.valueOf(PatchManager.DEFAULT_FIFTY_COIN_FULL_STOP)));

        value_tv = setLayout(main_layout, R.string.main_bill_100_count, R.string.pref_main_bill_100_count, true);
        value_tv = setLayout(main_layout, R.string.main_bill_500_count, R.string.pref_main_bill_500_count, true);
        value_tv = setLayout(main_layout, R.string.main_bill_1000_count, R.string.pref_main_bill_1000_count, true);

        value_tv = setLayout(main_layout, R.string.bill_100_count, R.string.pref_bill_100_count, true);
        value_tv = setLayout(main_layout, R.string.bill_500_count, R.string.pref_bill_500_count, true);
        value_tv = setLayout(main_layout, R.string.bill_1000_count, R.string.pref_bill_1000_count, true);

        value_tv = setLayout(main_layout, R.string.coin_1_count, R.string.pref_one_coin_count, true);
        value_tv = setLayout(main_layout, R.string.coin_5_count, R.string.pref_five_coin_count, true);
        value_tv = setLayout(main_layout, R.string.coin_10_count, R.string.pref_ten_coin_count, true);
        value_tv = setLayout(main_layout, R.string.coin_50_count, R.string.pref_fifty_coin_count, true);


        try {
            String status_str = GPref.getPrefString(getActivity(), R.string.pref_f53_cst_type_settings, null);
            if (status_str != null) {
                JSONArray jary = new JSONArray(status_str);
                for (int i = 0; i < CstsType.length && i < jary.length(); i++) {
                    CstsType[i] = jary.getInt(i);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        data_array = new String[5];
        data_array[0] = "None";
        data_array[1] = "NTD 100";
        data_array[2] = "NTD 200";
        data_array[3] = "NTD 500";
        data_array[4] = "NTD 1000";

        CSpinnerView dp_cst1_spn = setSPNLayout(0, main_layout, MLangPack.get1stCassette(),
                R.string.bill_dispense_cassette_1, data_array);
        if (CstsType[0] != 0) {
            dp_cst1_spn.setSelection(CstsType[0]);
        }
        dp_cst1_spn.setOnItemChangeListener(spnChangeListener);
        value_tv = setLayout(main_layout, R.string.bill_dispense_cassette_1_count, R.string.pref_bill_dispense_cassette_1_count, true);
//        checkEditCstAmount(value_tv);

        CSpinnerView dp_cst2_spn = setSPNLayout(0, main_layout, MLangPack.get2stCassette(),
                R.string.bill_dispense_cassette_2, data_array);
        if (CstsType[1] != 0) {
            dp_cst2_spn.setSelection(CstsType[1]);
        }
        dp_cst2_spn.setOnItemChangeListener(spnChangeListener);
        value_tv = setLayout(main_layout, R.string.bill_dispense_cassette_2_count, R.string.pref_bill_dispense_cassette_2_count, true);


        try {
            String status_str = GPref.getPrefString(getActivity(), R.string.pref_jcm_cst_type_settings, null);
            if (status_str != null) {
                JSONArray jary = new JSONArray(status_str);
                for (int i = 0; i < JCMCstsType.length && i < jary.length(); i++) {
                    JCMCstsType[i] = jary.getInt(i);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        CSpinnerView dp_jcm_cst1_spn = setSPNLayout(0, main_layout, MLangPack.getMain1stCassette(), R.string.main_bill_dispense_cassette_1, data_array);
        if (JCMCstsType[0] != 0) {
            dp_jcm_cst1_spn.setSelection(JCMCstsType[0]);
        }
        dp_jcm_cst1_spn.setOnItemChangeListener(spnChangeListener);
        value_tv = setLayout(main_layout, R.string.main_bill_dispense_cassette_1_count, R.string.pref_main_bill_dispense_cassette_1_count, true);

        CSpinnerView dp_jcm_cst2_spn = setSPNLayout(0, main_layout, MLangPack.getMain2stCassette(), R.string.main_bill_dispense_cassette_2, data_array);
        if (JCMCstsType[1] != 0) {
            dp_jcm_cst2_spn.setSelection(JCMCstsType[1]);
        }
        dp_jcm_cst2_spn.setOnItemChangeListener(spnChangeListener);
        value_tv = setLayout(main_layout, R.string.main_bill_dispense_cassette_2_count, R.string.pref_main_bill_dispense_cassette_2_count, true);

        CSpinnerView dp_jcm_cst3_spn = setSPNLayout(0, main_layout, MLangPack.getMain3stCassette(), R.string.main_bill_dispense_cassette_3, data_array);
        if (JCMCstsType[2] != 0) {
            dp_jcm_cst3_spn.setSelection(JCMCstsType[2]);
        }
        dp_jcm_cst3_spn.setOnItemChangeListener(spnChangeListener);
        value_tv = setLayout(main_layout, R.string.main_bill_dispense_cassette_3_count, R.string.pref_main_bill_dispense_cassette_3_count, true);

        CSpinnerView dp_jcm_cst4_spn = setSPNLayout(0, main_layout, MLangPack.getMain4stCassette(), R.string.main_bill_dispense_cassette_4, data_array);
        if (JCMCstsType[3] != 0) {
            dp_jcm_cst4_spn.setSelection(JCMCstsType[3]);
        }
        dp_jcm_cst4_spn.setOnItemChangeListener(spnChangeListener);
        value_tv = setLayout(main_layout, R.string.main_bill_dispense_cassette_4_count, R.string.pref_main_bill_dispense_cassette_4_count, true);


//        checkEditCstAmount(value_tv);

        // 熱感機模組
//        CSpinnerView printer_module_spn = setSPNLayout(
//                pm(SysParam.SYS_PARAM_PRINTER_MODULE), main_layout,
//                R.string.printer_module, KioskSys.getPrinterModule());
//        printer_module_spn.setSelection(ICheckApplication.Param_PrinterModule);
//        printer_module_spn.setOnItemChangeListener(spnChangeListener);

        // 熱感機列印
//        CSpinnerView enable_printer_spn = setSPNLayout(
//                pm(SysParam.SYS_PARAM_ENABLE_PRINTER), main_layout,
//                R.string.enable_printer, KioskSys.getEnableList());
//        enable_printer_spn.setSelection(ICheckApplication.Param_EnablePrinter ? 1 : 0);
//        enable_printer_spn.setOnItemChangeListener(spnChangeListener);


        if (getUserID() <= 0) {
            // 編輯密碼
            value_tv = setLayout(pm_res(R.string.pref_edit_password),
                    main_layout, R.string.edit_password,
                    R.string.pref_edit_password);
            value_tv.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }

        int icon_size = 80;

        ButtonLayout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.width = -1;
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        ButtonLayout.setPadding(0, 0, 0, GSet.getMargin(50));
        ButtonLayout.setLayoutParams(rparams);
        ButtonLayout.setOrientation(LinearLayout.VERTICAL);
        ButtonLayout.setId(ButtonLayoutID);
        MainLayout.addView(ButtonLayout);

        List<OriginButton> btn_list = new ArrayList<OriginButton>();
        OriginButton obtn = null;
        obtn = getOButton(BackID, MLangPack.getBack());
        btn_list.add(obtn);
        obtn = getOButton(F53CstSettingID, MLangPack.getBillDispenseCstSetting());
        btn_list.add(obtn);
        obtn = getOButton(JCMCstSettingID, MLangPack.getMainBillDispenseCstSetting());
        btn_list.add(obtn);
        obtn = getOButton(InitShopeeID, MLangPack.getInitShopee());
        btn_list.add(obtn);

        int row_amount = 5;
        int btn_size = 120;
        LinearLayout row_layout = null;
        for (int i = 0; i < btn_list.size(); i++) {
            if (i % row_amount == 0) {
                row_layout = new LinearLayout(getActivity());
                lparams = GView.getLLParam();
                lparams.width = -1;
                row_layout.setLayoutParams(lparams);
                row_layout.setGravity(Gravity.CENTER_VERTICAL);
                ButtonLayout.addView(row_layout);
            }
//            int btn_id = btn_list.get(i);
//            OriginButton btn_iv = getOButton(btn_id, getButtonName(btn_id));
            OriginButton btn_iv = btn_list.get(i);
            lparams = (LayoutParams) btn_iv.getLayoutParams();
            if (i % row_amount == 0) {
                lparams.setMargins(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
            } else {
                lparams.setMargins(0, GSet.Margin10, GSet.Margin10, GSet.Margin10);
            }
            GSet.setViewSize(btn_size, btn_size, btn_iv);
            row_layout.addView(btn_iv);
        }

        GImage exit_app_iv = new GImage(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        rparams.setMargins(GSet.Margin10, GSet.Margin10, GSet.Margin10, GSet.Margin10);
        exit_app_iv.setLayoutParams(rparams);
        // Bitmap logout_icon = GBitmap.getSoftBitmap(GBitmap.getResBitmap(
        // getActivity(), R.drawable.exit_app));
        // exit_app_iv.setImageBitmap(logout_icon);
        GSet.setViewSize(btn_size, btn_size, exit_app_iv);
        exit_app_iv.setId(ExitID);
        exit_app_iv.setOnLongClickListener(IconLongClickListener);
        MainLayout.addView(exit_app_iv);

    }

    private OriginButton getOButton(int id, String text) {
        LayoutParams lparams = null;
        OriginButton btn = new OriginButton(getActivity(), false);
        lparams = GView.getLLParam();
        btn.setId(id);
        btn.setLayoutParams(lparams);
        btn.setText(text);
        btn.setTextSize(GSet.getMargin(24));
        int margin = GSet.getMargin(3);
        ((RelativeLayout.LayoutParams) btn.getTextView().getLayoutParams()).setMargins(margin, margin, margin, margin);
        btn.setTextColor(Color.WHITE);
        btn.setOnClickListener(IconClickListener);
        return btn;
    }


    private CSpinnerView.OnItemChangeListener ModuleListener = new CSpinnerView.OnItemChangeListener() {

        @Override
        public void onItemSelected(CSpinnerView view, int p, int old_p) {
            try {
                if (p >= 0) {
                    int mode = p;
                    switch (view.getId()) {
//                        case SysParam.SYS_PARAM_CARD_OUT_MODULE:
//                            saveSysParamInt(SysParam.SYS_PARAM_CARD_OUT_MODULE,
//                                    mode);
//                            ICheckApplication.Param_CardOutModule = mode;
//                            break;
//                        case SysParam.SYS_PARAM_CHECK_IN_MODULE:
//                            mode = p + 1;
//                            saveSysParamInt(SysParam.SYS_PARAM_CHECK_IN_MODULE,
//                                    mode);
//                            ICheckApplication.Param_CheckInModule = mode;
//                            break;
//                        case SysParam.SYS_PARAM_MAIN_DOOR_MODULE:
//                            saveSysParamInt(SysParam.SYS_PARAM_MAIN_DOOR_MODULE,
//                                    mode);
//                            ICheckApplication.Param_MainDoorModule = mode;
//                            break;
                    }
                }
            } catch (Exception e) {
            }
        }
    };

    private boolean changeScreen = false;

    private CSpinnerView.OnItemChangeListener spnChangeListener = new CSpinnerView.OnItemChangeListener() {

        @Override
        public void onItemSelected(CSpinnerView view, int p, int old_p) {
            try {
                if (p >= 0) {
                    switch (view.getId()) {
                        case KioskSys.SYS_PARAM_SCREEN_ORIENTATION:
                            if (p != ICheckApplication.Param_ScreenOrientation) {
                                changeScreen = true;
                            }
                            ICheckApplication.Param_ScreenOrientation = p;
                            saveSysParamInt(KioskSys.SYS_PARAM_SCREEN_ORIENTATION, p);

                            if (changeScreen) {
                                try {
                                    YNHAPI mAPI = YNHAPI.getInstance();
                                    if (mAPI != null) {
                                        if (p == 0) {
                                            mAPI.setScreenRotation(YNHAPI.ScreenType.MAIN, YNHAPI.RotationDegree.DEGREE_90);
                                        } else {
                                            mAPI.setScreenRotation(YNHAPI.ScreenType.MAIN, YNHAPI.RotationDegree.DEGREE_270);
                                        }
                                    } else {
                                        System.out.println("YNHAPI:null");
                                    }
                                } catch (NoClassDefFoundError e) {
//                                    System.out.println("DSTV YNHAPI NoClassDefFoundError:" + e.toString());
//                                    GPref.putInt(this, R.string.pref_board_brand, 1);
                                }
                            }

                            break;
                        case R.string.bill_dispense_cassette_1:
                        case R.string.bill_dispense_cassette_2:
                        case R.string.bill_dispense_cassette_3:
                        case R.string.bill_dispense_cassette_4: {
                            int old_type = 0;
                            int now_value = 0;
                            int select = 0;
                            if (p != 0) {
                                select = p;
                            }
                            int cst_num = 0;
                            switch (view.getId()) {
                                case R.string.bill_dispense_cassette_1:
                                    cst_num = 1;
                                    old_type = CstsType[0];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_bill_dispense_cassette_1_count, "0"));
                                    CstsType[0] = select;
                                    break;
                                case R.string.bill_dispense_cassette_2:
                                    cst_num = 2;
                                    old_type = CstsType[1];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_bill_dispense_cassette_2_count, "0"));
                                    CstsType[1] = select;
                                    break;
                                case R.string.bill_dispense_cassette_3:
                                    cst_num = 3;
                                    old_type = CstsType[2];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_bill_dispense_cassette_3_count, "0"));
                                    CstsType[2] = select;
                                    break;
                                case R.string.bill_dispense_cassette_4:
                                    cst_num = 4;
                                    old_type = CstsType[3];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_bill_dispense_cassette_4_count, "0"));
                                    CstsType[3] = select;
                                    break;
                            }
                            JSONArray jary = new JSONArray();
                            jary.put(CstsType[0]);
                            jary.put(CstsType[1]);
                            jary.put(CstsType[2]);
                            jary.put(CstsType[3]);
                            GPref.putStr(getActivity(), R.string.pref_f53_cst_type_settings, jary.toString());

                            int[] csts_len = new int[8];
                            int[] csts_thickness = new int[4];
                            for (int i = 0; i < CstsType.length; i++) {
                                int[] cst_settings = F53.getCstSettings(CstsType[i]);
                                csts_len[i * 2] = cst_settings[0];
                                csts_len[i * 2 + 1] = cst_settings[1];
                                csts_thickness[i] = cst_settings[2];
                            }
                            JSONArray cst_len_jary = new JSONArray();
                            for (int i = 0; i < csts_len.length; i++) {
                                cst_len_jary.put(csts_len[i]);
                            }
                            GPref.putStr(getActivity(), R.string.pref_f53_cst_len_settings, cst_len_jary.toString());
                            JSONArray csts_thickness_jary = new JSONArray();
                            for (int i = 0; i < csts_thickness.length; i++) {
                                csts_thickness_jary.put(csts_thickness[i]);
                            }
                            GPref.putStr(getActivity(), R.string.pref_f53_cst_thickness_settings, csts_thickness_jary.toString());

                            changeBillCassette(old_type, select, now_value);
                            try {
                                if (select == old_type) {
                                    return;
                                }
                                String msg = "Bill Dispense Csts" + cst_num + " change type "
                                        + F53.getCstAmount(old_type) + " to " + F53.getCstAmount(select);
                                BaseFragment.saveICheckLog(msg);
                            } catch (Exception e) {
                            }
                            break;
                        }
                        case R.string.main_bill_dispense_cassette_1:
                        case R.string.main_bill_dispense_cassette_2:
                        case R.string.main_bill_dispense_cassette_3:
                        case R.string.main_bill_dispense_cassette_4: {
                            int old_type = 0;
                            int now_value = 0;
                            int select = 0;
                            if (p != 0) {
                                select = p;
                            }
                            int cst_num = 0;
                            switch (view.getId()) {
                                case R.string.main_bill_dispense_cassette_1:
                                    cst_num = 1;
                                    old_type = JCMCstsType[0];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_main_bill_dispense_cassette_1_count, "0"));
                                    JCMCstsType[0] = select;
                                    break;
                                case R.string.main_bill_dispense_cassette_2:
                                    cst_num = 2;
                                    old_type = JCMCstsType[1];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_main_bill_dispense_cassette_2_count, "0"));
                                    JCMCstsType[1] = select;
                                    break;
                                case R.string.main_bill_dispense_cassette_3:
                                    cst_num = 3;
                                    old_type = JCMCstsType[2];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_main_bill_dispense_cassette_3_count, "0"));
                                    JCMCstsType[2] = select;
                                    break;
                                case R.string.main_bill_dispense_cassette_4:
                                    cst_num = 4;
                                    old_type = JCMCstsType[3];
                                    now_value = Integer.parseInt(GPref.getPrefString(getActivity(), R.string.pref_main_bill_dispense_cassette_4_count, "0"));
                                    JCMCstsType[3] = select;
                                    break;
                            }
                            JSONArray jary = new JSONArray();
                            jary.put(JCMCstsType[0]);
                            jary.put(JCMCstsType[1]);
                            jary.put(JCMCstsType[2]);
                            jary.put(JCMCstsType[3]);
                            GPref.putStr(getActivity(), R.string.pref_jcm_cst_type_settings, jary.toString());
                            changeBillCassette(old_type, select, now_value);
                            try {
                                if (select == old_type) {
                                    return;
                                }
                                String msg = "Main Bill Dispense Csts" + cst_num + " change type "
                                        + F53.getCstAmount(old_type) + " to " + F53.getCstAmount(select);
                                BaseFragment.saveICheckLog(msg);
                            } catch (Exception e) {
                            }
                            break;
                        }
//                        case R.string.enable_receive_coin:
//                            ICheckApplication.Param_EnableReceiveCoin = p;
//                            saveSysParamInt(SysParam.SYS_PARAM_ENABLE_RECEIVE_COIN, p);
//                            break;
//                        case R.string.enable_printer:
//                            ICheckApplication.Param_EnablePrinter = p == 1;
//                            saveSysParamInt(SysParam.SYS_PARAM_ENABLE_PRINTER, p);
//                            break;
                        case R.string.printer_module:
//                            ICheckApplication.Param_PrinterModule = p;
//                            saveSysParamInt(SysParam.SYS_PARAM_PRINTER_MODULE, p);
                            break;
                        case R.string.auto_update_cloud_box_mode:
//                            ICheckApplication.Param_AutoUpdateCloudBoxMode = p;
//                            saveSysParamInt(KioskSys.SYS_PARAM_AUTO_UPDATE_CLOUD_BOX_MODE, p);
                            break;
                    }
                }
            } catch (Exception e) {
            }
        }
    };

    private CSpinnerView.OnItemChangeListener debugChangeListener = new CSpinnerView.OnItemChangeListener() {

        @Override
        public void onItemSelected(CSpinnerView view, int p, int old_p) {
            try {
                if (p >= 0) {
                    GPref.putInt(getActivity(), R.string.pref_debug_mode, p);
                }
            } catch (Exception e) {
            }
        }
    };

    private CSpinnerView.OnItemChangeListener bgChangeListener = new CSpinnerView.OnItemChangeListener() {

        @Override
        public void onItemSelected(CSpinnerView view, int p, int old_p) {
            try {
                if (p >= 0) {
                    GPref.putInt(getActivity(), R.string.pref_main_bg_type, p);
                    MainActivity.popBack();
                    MainActivity.changeFragment(new SettingFragment(), SettingFragment.class);
                }
            } catch (Exception e) {
            }
        }
    };

    private View.OnLongClickListener IconLongClickListener = new View.OnLongClickListener() {

        @Override
        public boolean onLongClick(View v) {
            switch (v.getId()) {
                case ExitID:
                    try {
                        isExit = true;
                        if (Build.VERSION.SDK_INT >= 23) {
                            initActivity.ShowStatusBar(getActivity());
                        } else {
                            GView.ShowStatusBar();
                        }
                        MainActivity.instance.exitApp();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;
            }
            return true;
        }
    };

    private OnClickListener IconClickListener = new OnClickListener() {

        @Override
        public void onClick(View v) {
            ActionPackage obj;
            switch (v.getId()) {
                case JCMCstSettingID:
                    sendBillBoxSetting(KioskDevice.DeviceMainBillModule);
                    break;
                case F53CstSettingID:
                    sendBillBoxSetting(KioskDevice.DeviceBackBill);
                    break;
                case InitShopeeID:
                    initShopee();
                    break;
                case BackID:
                    MainActivity.popBack();
                    break;
                case CheckVersionID:
                    break;
                case RebootID:
                    break;
                case OpenDO:
                    break;
                case CloseDO:
                    break;
                case TestCardOutID:
                    break;
            }

        }
    };

    private TextView setLayout(LinearLayout main_layout, int title_id, int resId, boolean is_num) {
        String value = GPref.getPrefString(getActivity(), resId, is_num ? "0" : "");
        return setLayout(main_layout, getString(title_id), resId, value);
    }

    private TextView setLayout(LinearLayout main_layout, int title_id, int resId) {
        String value = GPref.getPrefString(getActivity(), resId, "");
        return setLayout(main_layout, getString(title_id), resId, value);
    }

    private TextView setLayout(LinearLayout main_layout, String title, int resId) {
        String value = GPref.getPrefString(getActivity(), resId, "");
        return setLayout(main_layout, title, resId, value);
    }

    private TextView setLayout(LinearLayout main_layout, String title, int resId, String value) {
        LayoutParams lparam = null;
        LinearLayout sip_addr_layout = new LinearLayout(getActivity());
        lparam = GView.getLLParam();
        lparam.width = LayoutParams.MATCH_PARENT;
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        sip_addr_layout.setOrientation(LinearLayout.HORIZONTAL);
        sip_addr_layout.setGravity(Gravity.CENTER);
        sip_addr_layout.setLayoutParams(lparam);
        main_layout.addView(sip_addr_layout);

        TextView sip_addr_title = new TextView(getActivity());
        sip_addr_title.setTextSize(GSet.TextSize
                + GSet.getScaleFloat(TextFixSize));
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 2;
        sip_addr_title.setLayoutParams(lparam);
        sip_addr_title.setText(title);
        sip_addr_title.setTextColor(textColor);
        sip_addr_layout.addView(sip_addr_title);

        TextView sip_addr_value = new TextView(getActivity());
        sip_addr_value.setBackgroundColor(Color.LTGRAY);
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        sip_addr_value.setTextSize(GSet.TextSize
                + GSet.getScaleFloat(TextFixSize));
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 3;
        sip_addr_value.setTextColor(Color.DKGRAY);
        sip_addr_value.setLayoutParams(lparam);
        sip_addr_value.setOnClickListener(showEditListener);
        sip_addr_value.setId(resId);
        sip_addr_value.setText(value);
        sip_addr_layout.addView(sip_addr_value);

        return sip_addr_value;
    }

    private CSpinnerView setSPNLayout(LinearLayout main_layout, int title_id, String[] data_array) {

        LayoutParams lparam = null;

        LinearLayout sip_addr_layout = new LinearLayout(getActivity());
        lparam = GView.getLLParam();
        lparam.width = LayoutParams.MATCH_PARENT;
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        sip_addr_layout.setOrientation(LinearLayout.HORIZONTAL);
        sip_addr_layout.setGravity(Gravity.CENTER);
        sip_addr_layout.setLayoutParams(lparam);
        main_layout.addView(sip_addr_layout);

        TextView sip_addr_title = new TextView(getActivity());
        sip_addr_title.setTextSize(GSet.TextSize
                + GSet.getScaleFloat(TextFixSize));
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 2;
        sip_addr_title.setLayoutParams(lparam);
        sip_addr_title.setText(title_id);
        sip_addr_title.setTextColor(textColor);
        sip_addr_layout.addView(sip_addr_title);

        CSpinnerView csv = new CSpinnerView(getActivity());
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 3;
        csv.setId(title_id);
        csv.setLayoutParams(lparam);
        csv.setFixTextSize(TextFixSize);
        csv.setTextColor(Color.DKGRAY);
        csv.setBackgroundColor(Color.LTGRAY);
        csv.setData(data_array);
        sip_addr_layout.addView(csv);

        return csv;
    }

    private OnClickListener showEditListener = new OnClickListener() {

        @Override
        public void onClick(View v) {
            showEditDialog(v.getId());
        }
    };

    private void showEditDialog(final int id) {

        final int CONFIRM = 100;
        final int CANCEL = 101;

        String title = null;
        switch (id) {
            case R.string.pref_edit_password:
                title = getString(R.string.edit_password);
                break;
            case R.string.pref_printer_door_qrcode:
                title = getString(R.string.printer_door_qrcode);
                break;
            case R.string.pref_middleware_ip:
                title = getString(R.string.middleware_ip);
                break;
            case R.string.pref_alarm_bill_count:
                title = getString(R.string.alarm_bill_count);
                break;
            case R.string.pref_alarm_main_bill_count:
                title = getString(R.string.alarm_main_bill_count);
                break;
            case R.string.pref_alarm_bill_dispense_cassette_count:
                title = getString(R.string.alarm_bill_dispense_cassette_count);
                break;
            case R.string.pref_alarm_one_coin_count:
                title = getString(R.string.alarm_one_coin_count);
                break;
            case R.string.pref_alarm_one_coin_full_notify_count:
                title = getString(R.string.alarm_one_coin_full_notify_count);
                break;
            case R.string.pref_one_coin_full_stop_count:
                title = getString(R.string.one_coin_full_stop_count);
                break;
            case R.string.pref_alarm_five_coin_count:
                title = getString(R.string.alarm_five_coin_count);
                break;
            case R.string.pref_alarm_five_coin_full_notify_count:
                title = getString(R.string.alarm_five_coin_full_notify_count);
                break;
            case R.string.pref_five_coin_full_stop_count:
                title = getString(R.string.five_coin_full_stop_count);
                break;
            case R.string.pref_alarm_ten_coin_count:
                title = getString(R.string.alarm_ten_coin_count);
                break;
            case R.string.pref_alarm_ten_coin_full_notify_count:
                title = getString(R.string.alarm_ten_coin_full_notify_count);
                break;
            case R.string.pref_ten_coin_full_stop_count:
                title = getString(R.string.ten_coin_full_stop_count);
                break;
            case R.string.pref_alarm_fifty_coin_count:
                title = getString(R.string.alarm_fifty_coin_count);
                break;
            case R.string.pref_alarm_fifty_coin_full_notify_count:
                title = getString(R.string.alarm_fifty_coin_full_notify_count);
                break;
            case R.string.pref_fifty_coin_full_stop_count:
                title = getString(R.string.fifty_coin_full_stop_count);
                break;
            case R.string.pref_bill_100_count:
                title = getString(R.string.bill_100_count);
                break;
            case R.string.pref_bill_500_count:
                title = getString(R.string.bill_500_count);
                break;
            case R.string.pref_bill_1000_count:
                title = getString(R.string.bill_1000_count);
                break;
            case R.string.pref_main_bill_100_count:
                title = getString(R.string.main_bill_100_count);
                break;
            case R.string.pref_main_bill_500_count:
                title = getString(R.string.main_bill_500_count);
                break;
            case R.string.pref_main_bill_1000_count:
                title = getString(R.string.main_bill_1000_count);
                break;
            case R.string.pref_one_coin_count:
                title = getString(R.string.coin_1_count);
                break;
            case R.string.pref_five_coin_count:
                title = getString(R.string.coin_5_count);
                break;
            case R.string.pref_ten_coin_count:
                title = getString(R.string.coin_10_count);
                break;
            case R.string.pref_fifty_coin_count:
                title = getString(R.string.coin_50_count);
                break;
            case R.string.pref_bill_dispense_cassette_1_count:
                title = getString(R.string.bill_dispense_cassette_1_count);
                break;
            case R.string.pref_bill_dispense_cassette_2_count:
                title = getString(R.string.bill_dispense_cassette_2_count);
                break;
            case R.string.pref_main_bill_dispense_cassette_1_count:
                title = getString(R.string.main_bill_dispense_cassette_1_count);
                break;
            case R.string.pref_main_bill_dispense_cassette_2_count:
                title = getString(R.string.main_bill_dispense_cassette_2_count);
                break;
            case R.string.pref_main_bill_dispense_cassette_3_count:
                title = getString(R.string.main_bill_dispense_cassette_3_count);
                break;
            case R.string.pref_main_bill_dispense_cassette_4_count:
                title = getString(R.string.main_bill_dispense_cassette_4_count);
                break;
            case R.string.cloud_box_mcode:
            case R.string.tty_lock_ctrl_rs485_name:
            case R.string.tty_main_bill_module_rs232:
            case R.string.tty_bill_receive_rs232:
            case R.string.tty_bill_dispense_rs232:
            case R.string.tty_coin_receive_rs232:
            case R.string.tty_coin_dispense_rs232:
            case R.string.tty_qrcode_rs232:
            case R.string.tty_printer_rs232:
            case R.string.tty_back_coin_hopper_1_rs232:
            case R.string.tty_back_coin_hopper_2_rs232:
            case R.string.tty_back_coin_hopper_3_rs232:
            case R.string.tty_back_coin_hopper_4_rs232:
            case R.string.shopee_point_id:
                title = getString(id);
                break;
            default:
                return;
        }

        DefaultDialog01 ConfirmDialog = new DefaultDialog01(getActivity());
        // ConfirmDialog.setCancelable(false);
        // ConfirmDialog.setCanceledOnTouchOutside(false);


        LayoutParams lparams = null;

        LinearLayout main_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParamFill();
        lparams.height = -2;
        main_layout.setLayoutParams(lparams);
        main_layout.setGravity(Gravity.CENTER_HORIZONTAL);
        lparams.setMargins(Margin30, Margin30, Margin30, Margin30);
        main_layout.setOrientation(LinearLayout.VERTICAL);
        ConfirmDialog.MainLayout.addView(main_layout);

        TextView title_tv = getTitleTV();
        title_tv.setTextSize(GSet.TextSize + GSet.getScaleFloat(TextFixSize));
        title_tv.setText(title);
        main_layout.addView(title_tv);

        final EditText et = new EditText(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        int margin = GSet.getMargin(30);
        lparams.setMargins(margin * 2, margin, margin * 2, margin);
        et.setLayoutParams(lparams);
        et.setText(GPref.getPrefString(getActivity(), id, ""));
        et.setSingleLine();
        et.setTextSize(GSet.TextSize + GSet.getScaleFloat(TextFixSize));
//        et.setBackgroundResource(R.drawable.et_blue);
        et.setTextColor(Color.BLACK);
        main_layout.addView(et);

        switch (id) {
            case R.string.pref_sip_pwd:
            case R.string.pref_edit_password:
            case R.string.pref_edit_engineer_password:
                et.setTransformationMethod(PasswordTransformationMethod
                        .getInstance());
                break;
            default:
                break;
        }

        LinearLayout button_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(0, Margin5, 0, 0);
        button_layout.setLayoutParams(lparams);
        button_layout.setGravity(Gravity.CENTER);
        main_layout.addView(button_layout);

        Button comfirm_btn = getButton(CONFIRM, LangPack.getConfirm(), 150, 6);
        lparams = (LayoutParams) comfirm_btn.getLayoutParams();
        lparams.setMargins(0, 0, Margin30, 0);
        comfirm_btn.setOnClickListener(ConfirmDialog.BtnClickListener);
        comfirm_btn.setTextSize(GSet.TextSize + GSet.getScaleFloat(TextFixSize));
        button_layout.addView(comfirm_btn);
        Button cancel_btn = getButton(CANCEL, LangPack.getCancel(), 150, 6);
        lparams = (LayoutParams) cancel_btn.getLayoutParams();
        cancel_btn.setOnClickListener(ConfirmDialog.BtnClickListener);
        cancel_btn.setTextSize(GSet.TextSize + GSet.getScaleFloat(TextFixSize));
        button_layout.addView(cancel_btn);

        ConfirmDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {

            @Override
            public void onClick(Dialog dialog, View v) {
                switch (v.getId()) {
                    case CONFIRM:
                        String value = et.getText().toString();
                        switch (id) {
//                            case R.string.shopee_point_id: {
//                                int iv = 0;
//                                try {
//                                    iv = Integer.parseInt(value);
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                    return;
//                                }
//
//                                break;
//                            }
                            case R.string.tty_lock_ctrl_rs485_name:
                            case R.string.tty_main_bill_module_rs232:
                            case R.string.tty_bill_receive_rs232:
                            case R.string.tty_bill_dispense_rs232:
                            case R.string.tty_coin_receive_rs232:
                            case R.string.tty_coin_dispense_rs232:
                            case R.string.tty_qrcode_rs232:
                            case R.string.tty_printer_rs232:
                            case R.string.tty_back_coin_hopper_1_rs232:
                            case R.string.tty_back_coin_hopper_2_rs232:
                            case R.string.tty_back_coin_hopper_3_rs232:
                            case R.string.tty_back_coin_hopper_4_rs232:
                            case R.string.cloud_box_mcode:
                                break;
                            case R.string.pref_printer_door_qrcode:
                                break;
                            case R.string.pref_alarm_bill_count:
                            case R.string.pref_alarm_main_bill_count:
                            case R.string.pref_alarm_bill_dispense_cassette_count:
                            case R.string.pref_alarm_one_coin_count:
                            case R.string.pref_alarm_one_coin_full_notify_count:
                            case R.string.pref_one_coin_full_stop_count:
                            case R.string.pref_alarm_five_coin_count:
                            case R.string.pref_alarm_five_coin_full_notify_count:
                            case R.string.pref_five_coin_full_stop_count:
                            case R.string.pref_alarm_ten_coin_count:
                            case R.string.pref_alarm_ten_coin_full_notify_count:
                            case R.string.pref_ten_coin_full_stop_count:
                            case R.string.pref_alarm_fifty_coin_count:
                            case R.string.pref_alarm_fifty_coin_full_notify_count:
                            case R.string.pref_fifty_coin_full_stop_count:
                            case R.string.pref_bill_100_count:
                            case R.string.pref_bill_500_count:
                            case R.string.pref_bill_1000_count:
                            case R.string.pref_main_bill_100_count:
                            case R.string.pref_main_bill_500_count:
                            case R.string.pref_main_bill_1000_count:
                            case R.string.pref_one_coin_count:
                            case R.string.pref_five_coin_count:
                            case R.string.pref_ten_coin_count:
                            case R.string.pref_fifty_coin_count:
                            case R.string.pref_bill_dispense_cassette_1_count:
                            case R.string.pref_bill_dispense_cassette_2_count:
                            case R.string.pref_main_bill_dispense_cassette_1_count:
                            case R.string.pref_main_bill_dispense_cassette_2_count:
                            case R.string.pref_main_bill_dispense_cassette_3_count:
                            case R.string.pref_main_bill_dispense_cassette_4_count:
                            case R.string.shopee_point_id:
                                try {
                                    int iv = Integer.parseInt(value);
//                                    int now_iv = Integer.parseInt(now_v);
//                                if (add) {
//                                    value = String.valueOf(iv + now_iv);
//                                } else {
                                    value = String.valueOf(iv);
//                                }
                                } catch (Exception e) {
                                    ShowDialog.showToastView("請輸入數字");
                                    return;
                                }
                                break;
                            default:
                                if (value.isEmpty()) {
                                    showToast("input error");
                                    return;
                                }
                                break;
                        }
                        switch (id) {
                            case R.string.pref_alarm_bill_count:
                            case R.string.pref_alarm_main_bill_count:
                            case R.string.pref_alarm_bill_dispense_cassette_count:
                            case R.string.pref_alarm_one_coin_count:
                            case R.string.pref_alarm_one_coin_full_notify_count:
                            case R.string.pref_one_coin_full_stop_count:
                            case R.string.pref_alarm_five_coin_count:
                            case R.string.pref_alarm_five_coin_full_notify_count:
                            case R.string.pref_five_coin_full_stop_count:
                            case R.string.pref_alarm_ten_coin_count:
                            case R.string.pref_alarm_ten_coin_full_notify_count:
                            case R.string.pref_ten_coin_full_stop_count:
                            case R.string.pref_alarm_fifty_coin_count:
                            case R.string.pref_alarm_fifty_coin_full_notify_count:
                            case R.string.pref_fifty_coin_full_stop_count:
                            case R.string.pref_bill_100_count:
                            case R.string.pref_bill_500_count:
                            case R.string.pref_bill_1000_count:
                            case R.string.pref_main_bill_100_count:
                            case R.string.pref_main_bill_500_count:
                            case R.string.pref_main_bill_1000_count:
                            case R.string.pref_one_coin_count:
                            case R.string.pref_five_coin_count:
                            case R.string.pref_ten_coin_count:
                            case R.string.pref_fifty_coin_count:
                            case R.string.pref_bill_dispense_cassette_1_count:
                            case R.string.pref_bill_dispense_cassette_2_count:
                            case R.string.pref_main_bill_dispense_cassette_1_count:
                            case R.string.pref_main_bill_dispense_cassette_2_count:
                            case R.string.pref_main_bill_dispense_cassette_3_count:
                            case R.string.pref_main_bill_dispense_cassette_4_count: {
                                GPref.putStr(getActivity(), id, value);
                                break;
                            }
                        }

                        switch (id) {
                            case R.string.pref_bill_dispense_cassette_1_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BILL_DISPENSE_CST1,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_bill_dispense_cassette_2_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BILL_DISPENSE_CST2,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_main_bill_dispense_cassette_1_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST1,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_main_bill_dispense_cassette_2_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST2,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_main_bill_dispense_cassette_3_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST3,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_main_bill_dispense_cassette_4_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST4,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_bill_100_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BILL_100,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_bill_500_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BILL_500,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_bill_1000_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BILL_1000,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_main_bill_100_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_MAIN_BILL_100,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_main_bill_500_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_MAIN_BILL_500,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_main_bill_1000_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_MAIN_BILL_1000,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                break;
                            }
                            case R.string.pref_alarm_one_coin_full_notify_count:
                            case R.string.pref_one_coin_full_stop_count:
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_ONE_COIN);
                                break;
                            case R.string.pref_one_coin_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BACK_ONE_COIN,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_ONE_COIN);
                                break;
                            }
                            case R.string.pref_alarm_five_coin_full_notify_count:
                            case R.string.pref_five_coin_full_stop_count:
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_FIVE_COIN);
                                break;
                            case R.string.pref_five_coin_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BACK_FIVE_COIN,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_FIVE_COIN);
                                break;
                            }
                            case R.string.pref_alarm_ten_coin_full_notify_count:
                            case R.string.pref_ten_coin_full_stop_count:
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_TEN_COIN);
                                break;
                            case R.string.pref_ten_coin_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BACK_TEN_COIN,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_TEN_COIN);
                                break;
                            }
                            case R.string.pref_alarm_fifty_coin_full_notify_count:
                            case R.string.pref_fifty_coin_full_stop_count:
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_FIFTY_COIN);
                                break;
                            case R.string.pref_fifty_coin_count: {
                                PatchManager.addDeviceReserve(getActivity(),
                                        PatchManager.DEVICE_BACK_FIFTY_COIN,
                                        Integer.parseInt(value),
                                        PatchManager.ACTION_SET);
                                PatchManager.checkStatus(getActivity(), PatchManager.DEVICE_BACK_FIFTY_COIN);
                                break;
                            }
                            case R.string.cloud_box_mcode: {
                                ICheckApplication.Param_CloudBoxMCode = value;
                                saveSysParamStr(KioskSys.SYS_PARAM_CLOUD_BOX_MCODE, value);
                                break;
                            }
                            case R.string.pref_middleware_ip:
                                ICheckApplication.Param_GCMServerIP = value;
                                GPref.putStr(getActivity(), id, et.getText().toString());
                                break;
                            case R.string.shopee_point_id:
                                try {
                                    ICheckApplication.Param_ShopeePointID = Integer.parseInt(value);
                                    saveSysParamInt(SysParam.SYS_PARAM_SHOPEE_POINT_ID, ICheckApplication.Param_ShopeePointID);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;
                            case R.string.tty_lock_ctrl_rs485_name:
                                ICheckApplication.Param_ttyLockCtrlRS485Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_LOCK_CTRL_RS485_NAME, value);
                                break;
                            case R.string.tty_main_bill_module_rs232:
                                ICheckApplication.Param_ttyMainBillModuleRS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_MAIN_BILL_MODULE_RS232_NAME, value);
                                break;
                            case R.string.tty_bill_receive_rs232:
                                ICheckApplication.Param_ttyBillReceiveRS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_BILL_RECEIVE_RS232_NAME, value);
                                break;
                            case R.string.tty_bill_dispense_rs232:
                                ICheckApplication.Param_ttyBillDispenseRS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_BILL_DISPENSE_RS232_NAME, value);
                                break;
                            case R.string.tty_coin_receive_rs232:
                                ICheckApplication.Param_ttyCoinReceiveRS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_COIN_RECEIVE_RS232_NAME, value);
                                break;
                            case R.string.tty_coin_dispense_rs232:
//                                ICheckApplication.Param_ttyCoinDispenseRS232Name = value;
//                                saveSysParamStr(SysParam.SYS_PARAM_TTY_COIN_DISPENSE_RS232_NAME, value);
                                break;
                            case R.string.tty_back_coin_hopper_1_rs232:
                                ICheckApplication.Param_ttyBackCoinHopper1RS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_1_RS232_NAME, value);
                                break;
                            case R.string.tty_back_coin_hopper_2_rs232:
                                ICheckApplication.Param_ttyBackCoinHopper2RS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_2_RS232_NAME, value);
                                break;
                            case R.string.tty_back_coin_hopper_3_rs232:
                                ICheckApplication.Param_ttyBackCoinHopper3RS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_3_RS232_NAME, value);
                                break;
                            case R.string.tty_back_coin_hopper_4_rs232:
                                ICheckApplication.Param_ttyBackCoinHopper4RS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_BACK_COIN_HOPPER_4_RS232_NAME, value);
                                break;
                            case R.string.tty_qrcode_rs232:
                                ICheckApplication.Param_ttyQRCodeRS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_QRCODE_RS232_NAME, value);
                                break;
                            case R.string.tty_printer_rs232:
                                ICheckApplication.Param_ttyPrinterRS232Name = value;
                                saveSysParamStr(SysParam.SYS_PARAM_TTY_PRINTER_RS232_NAME, value);
                                break;
                            case R.string.pref_edit_password:
                            case R.string.pref_exit_app_pwd:
                            case R.string.pref_printer_door_qrcode:
                                GPref.putStr(getActivity(), id, et.getText().toString());
                                break;
                        }

                        try {
                            GView.setTextView(getActivity(), id, et.getText().toString());
                        } catch (Exception e) {
                        }
                        break;
                    case CANCEL:
                        break;
                }
                dialog.dismiss();
            }
        });

        ConfirmDialog.show();
    }

    private void saveSysParamStr(int param_id, String value) {
        try {
            SysParam obj = new SysParam(param_id);
            obj.sValue1 = value;
            ICheckApplication.getMainDB().replaceSysParam(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveSysParamInt(int param_id, int value) {
        try {
            SysParam obj = new SysParam(param_id);
            obj.iValue1 = value;
            ICheckApplication.getMainDB().replaceSysParam(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Button getButton(int id, String str_id, int w, int fix_size) {
        Button btn = new Button(getActivity());
        LayoutParams lparams = GView.getLLParam();
        btn.setLayoutParams(lparams);
//        btn.setBackgroundResource(R.drawable.btn_blue_rec);
        btn.setTextColor(GColor.getTextColor(getActivity(),
                R.drawable.text_color_white));
        btn.setText(str_id);
        btn.setId(id);
        btn.setTextSize(GSet.TextSize + GSet.getMargin(fix_size));
        GSet.setViewWidth(w, btn);
        return btn;
    }

    private TextView getTitleTV() {
        TextView tv1 = new TextView(getActivity());
        tv1.setTextColor(getResources().getColor(R.color.dark_blue));
        tv1.setTextSize(GSet.TextSize + GSet.getMargin(18));
        tv1.setGravity(Gravity.CENTER);
        // tv1.getPaint().setFakeBoldText(true);
        // tv1.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        return tv1;
    }

    private void showToast(int resId) {
        Toast.makeText(getActivity(), resId, Toast.LENGTH_SHORT).show();
    }

    private void showToast(String msg) {
        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
//            MainActivity.instance.setSIPCallShow(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPause() {
        if (Build.VERSION.SDK_INT >= 23) {
        } else {
            ExecutePreOnPauseAction(false);
        }
        super.onPause();
        if (Build.VERSION.SDK_INT >= 23) {
        } else {
            ExecuteOnPauseAction(false);
        }
    }

    public void ExecutePreOnPauseAction(boolean is_removing) {

    }

    public void ExecuteOnPauseAction(boolean is_removing) {
        if (is_removing || isRemoving()) {
            try {
//                MainActivity.instance.setShowTimeTV(true);
            } catch (Exception e) {
            }
            try {
//                if (ICheckApplication.NowLanguage != ICheckApplication.Param_HomePageDefLanguage)
//                    ICheckApplication.changeLanguage(ICheckApplication.Param_HomePageDefLanguage);
            } catch (Exception e) {
            }
            try {
                if (changeScreen) {
                    ICheckApplication.reboot();
                }
            } catch (Exception e) {
            }

        }
    }

    public void onExecuteOnPause() {
        ExecutePreOnPauseAction(true);
        ExecuteOnPauseAction(true);
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    public static String getIPAddress(boolean useIPv4) {
        try {
            List<NetworkInterface> interfaces = Collections
                    .list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf
                        .getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress()) {
                        String sAddr = addr.getHostAddress().toUpperCase();
                        boolean isIPv4 = InetAddressUtils.isIPv4Address(sAddr);
                        if (useIPv4) {
                            if (isIPv4)
                                return sAddr;
                        } else {
                            if (!isIPv4) {
                                int delim = sAddr.indexOf('%'); // drop ip6 port
                                // suffix
                                return delim < 0 ? sAddr : sAddr.substring(0,
                                        delim);
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
        } // for now eat exceptions
        return "";
    }

    private TextView setLayout(String pm_key, LinearLayout main_layout,
                               int title_id, int resId) {
        String value = GPref.getPrefString(getActivity(), resId, "");
        return setLayoutM(getString(Integer.parseInt(pm_key)), main_layout,
                getIndex(Integer.parseInt(pm_key)) + "." + getString(title_id),
                resId, value);
    }

    // private TextView setLayout(int pm, LinearLayout main_layout, int
    // title_id,
    // int resId) {
    // String value = GPref.getPrefString(getActivity(), resId, "");
    // return setLayout(pm, main_layout, title_id, resId, value);
    // }

    private TextView setLayout(int pm, LinearLayout main_layout, int title_id,
                               int resId, int value) {
        return setLayout(pm, main_layout, title_id, resId,
                String.valueOf(value));
    }

    private TextView setLayout(int pm, LinearLayout main_layout, int title_id,
                               int resId, String value) {
        return setLayoutM(String.valueOf(pm), main_layout, getIndex(pm) + "."
                + getString(title_id), resId, value);
    }

    private TextView setLayout(String pm_key, LinearLayout main_layout,
                               int title_id, int resId, String value) {
        return setLayoutM(getString(Integer.parseInt(pm_key)), main_layout,
                getIndex(Integer.parseInt(pm_key)) + "." + getString(title_id),
                resId, value);
    }

    private TextView setLayout(int pm, LinearLayout main_layout,
                               String title_id, int resId, String value) {
        return setLayoutM(String.valueOf(pm), main_layout, getIndex(pm) + "."
                + title_id, resId, value);
    }

    private TextView setLayoutM(String pm, LinearLayout main_layout,
                                String title_id, int resId, String value) {
        LayoutParams lparam = null;
        LinearLayout sip_addr_layout = new LinearLayout(getActivity());
        lparam = GView.getLLParam();
        lparam.width = LayoutParams.MATCH_PARENT;
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        sip_addr_layout.setOrientation(LinearLayout.HORIZONTAL);
        sip_addr_layout.setGravity(Gravity.CENTER);
        sip_addr_layout.setLayoutParams(lparam);
//        if (havePM(pm)) {
        main_layout.addView(sip_addr_layout);
//        }

        TextView sip_addr_title = new TextView(getActivity());
        sip_addr_title.setTextSize(GSet.TextSize
                + GSet.getScaleFloat(TextFixSize));
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 2;
        sip_addr_title.setLayoutParams(lparam);
        sip_addr_title.setText(title_id);
        sip_addr_title.setTextColor(getNormalTextColor());
        sip_addr_layout.addView(sip_addr_title);

        TextView sip_addr_value = new TextView(getActivity());
        sip_addr_value.setBackgroundColor(Color.LTGRAY);
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        sip_addr_value.setTextSize(GSet.TextSize
                + GSet.getScaleFloat(TextFixSize));
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 3;
        sip_addr_value.setTextColor(Color.DKGRAY);
        sip_addr_value.setLayoutParams(lparam);
        sip_addr_value.setOnClickListener(showEditListener);
        sip_addr_value.setId(resId);
        sip_addr_value.setText(value);
        sip_addr_layout.addView(sip_addr_value);

        return sip_addr_value;
    }


    private CSpinnerView setSPNLayout(int pm, LinearLayout main_layout,
                                      int title_id, String[] data_array) {
        return setSPNLayoutM(String.valueOf(pm), main_layout, getIndex(pm)
                + "." + getActivity().getString(title_id), title_id, data_array);
    }

    private CSpinnerView setSPNLayout(int pm, LinearLayout main_layout,
                                      String title_id, int res_id, String[] data_array) {
        return setSPNLayoutM(String.valueOf(pm), main_layout, getIndex(pm)
                + "." + title_id, res_id, data_array);
    }

    private CSpinnerView setSPNLayout(String pm_key, LinearLayout main_layout,
                                      String title_id, int res_id, String[] data_array) {
        return setSPNLayoutM(getString(Integer.parseInt(pm_key)), main_layout,
                getIndex(Integer.parseInt(pm_key)) + "." + title_id, res_id,
                data_array);
    }

    private CSpinnerView setSPNLayout(String pm_key, LinearLayout main_layout,
                                      int title_id, String[] data_array) {
        return setSPNLayoutM(getString(Integer.parseInt(pm_key)), main_layout,
                getIndex(Integer.parseInt(pm_key)) + "."
                        + getActivity().getString(title_id), title_id,
                data_array);
    }

    private CSpinnerView setSPNLayoutM(String pm, LinearLayout main_layout,
                                       String title_id, int res_id, String[] data_array) {

        LayoutParams lparam = null;

        LinearLayout sip_addr_layout = new LinearLayout(getActivity());
        lparam = GView.getLLParam();
        lparam.width = LayoutParams.MATCH_PARENT;
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        sip_addr_layout.setOrientation(LinearLayout.HORIZONTAL);
        sip_addr_layout.setGravity(Gravity.CENTER);
        sip_addr_layout.setLayoutParams(lparam);
//        if (havePM(pm)) {
        main_layout.addView(sip_addr_layout);
//        }

        TextView sip_addr_title = new TextView(getActivity());
        sip_addr_title.setTextSize(GSet.TextSize
                + GSet.getScaleFloat(TextFixSize));
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 2;
        sip_addr_title.setLayoutParams(lparam);
        sip_addr_title.setText(title_id);
        sip_addr_title.setTextColor(getNormalTextColor());
        sip_addr_layout.addView(sip_addr_title);

        CSpinnerView csv = new CSpinnerView(getActivity());
        lparam.setMargins(Margin5, Margin5, Margin5, Margin5);
        lparam = GView.getLLParam();
        lparam.width = 0;
        lparam.weight = 3;
        csv.setLayoutParams(lparam);
        csv.setTextSize(GSet.TextSize
                + GSet.getScaleFloat(TextFixSize));
        csv.setTextColor(Color.DKGRAY);
        csv.setBackgroundColor(Color.LTGRAY);
        csv.setData(data_array);
        csv.setId(res_id);
        sip_addr_layout.addView(csv);

        return csv;
    }


    private final int pm(int pm) {
        return pm;
    }

    private final String pm_res(int res) {
//        try {
//            return getResources().getString(res);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        return String.valueOf(res);
    }

//    public boolean havePM(int key) {
//        return getHotelPermissionPack().havePermission(key) || getUserID() < 0;
//    }
//
//    public boolean havePM(int key, boolean def) {
//        return getHotelPermissionPack().havePermission(key, def)
//                || getUserID() < 0;
//    }
//
//    public boolean havePM(String key) {
//        return getHotelPermissionPack().havePermission(key) || getUserID() < 0;
//    }
//
//    public boolean havePM(String key, boolean def) {
//        return getHotelPermissionPack().havePermission(key, def)
//                || getUserID() < 0;
//    }

    public HotelPermissionPack getHotelPermissionPack() {
        HotelPermissionPack dp = null;
        try {
            Activity act = getActivity();
            if (act != null && act instanceof MainActivity) {
                MainActivity mact = (MainActivity) act;
                dp = mact.mHotelPermissionPack;
                mact = null;
            }
            act = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (dp == null) {
            dp = new HotelPermissionPack();
        }
        return dp;
    }

    /***/
    private String getIndex(int pm) {
        switch (pm) {
        }
        return "";
    }

    public int getUserID() {
        if (mUserAccountData != null) {
            return mUserAccountData.ID;
        } else {
            return 0;
        }
    }

    // 錢箱類型變更
    public void changeBillCassette(int old_type, int new_type, int now_value) {
        if (new_type == old_type || now_value == 0) {// 值不變，不需存紀錄
            return;
        }

        CashAccountData cash_account_obj = null;
        cash_account_obj = new CashAccountData();
        cash_account_obj.TransDatetime = GDate.GetDateTime();
        cash_account_obj.AccountNo = ICheckApplication.Param_SettleAccountNo;
        cash_account_obj.AccountSerialNo = ICheckApplication.Param_SettleAccountSerialNo;
        cash_account_obj.TransType = CashAccountData.TYPE_BILL_DISPENSE_BACK;
        cash_account_obj.UserAccountID = getUserID();
        switch (old_type) {
            case F53.CST_TYPE_NONE:
                break;
            case F53.CST_TYPE_TWD_100:
                cash_account_obj.Price = 100 * now_value;
                cash_account_obj.Bill_100 = now_value;
                break;
            case F53.CST_TYPE_TWD_200:
                cash_account_obj.Price = 200 * now_value;
                cash_account_obj.Bill_200 = now_value;
                break;
            case F53.CST_TYPE_TWD_500:
                cash_account_obj.Price = 500 * now_value;
                cash_account_obj.Bill_500 = now_value;
                break;
            case F53.CST_TYPE_TWD_1000:
                cash_account_obj.Price = 1000 * now_value;
                cash_account_obj.Bill_1000 = now_value;
                break;
            case F53.CST_TYPE_JPY_1000:
                cash_account_obj.Price = 1000 * now_value;
                cash_account_obj.Bill_1000 = now_value;
                break;
            case F53.CST_TYPE_JPY_2000:
                cash_account_obj.Price = 2000 * now_value;
                cash_account_obj.Bill_2000 = now_value;
                break;
            case F53.CST_TYPE_JPY_5000:
                cash_account_obj.Price = 5000 * now_value;
                cash_account_obj.Bill_5000 = now_value;
                break;
            case F53.CST_TYPE_JPY_10000:
                cash_account_obj.Price = 10000 * now_value;
                cash_account_obj.Bill_10000 = now_value;
                break;
        }

        if (old_type != F53.CST_TYPE_NONE) {
//            ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
        }

        cash_account_obj.TransType = CashAccountData.TYPE_BILL_DISPENSE_STORE;
        cash_account_obj.Bill_100 = 0;
        cash_account_obj.Bill_200 = 0;
        cash_account_obj.Bill_500 = 0;
        cash_account_obj.Bill_1000 = 0;
        cash_account_obj.Bill_2000 = 0;
        cash_account_obj.Bill_5000 = 0;
        cash_account_obj.Bill_10000 = 0;
        cash_account_obj.UserAccountID = getUserID();

        switch (new_type) {
            case F53.CST_TYPE_NONE:
                break;
            case F53.CST_TYPE_TWD_100:
                cash_account_obj.Price = 100 * now_value;
                cash_account_obj.Bill_100 = now_value;
                break;
            case F53.CST_TYPE_TWD_200:
                cash_account_obj.Price = 200 * now_value;
                cash_account_obj.Bill_200 = now_value;
                break;
            case F53.CST_TYPE_TWD_500:
                cash_account_obj.Price = 500 * now_value;
                cash_account_obj.Bill_500 = now_value;
                break;
            case F53.CST_TYPE_TWD_1000:
                cash_account_obj.Price = 1000 * now_value;
                cash_account_obj.Bill_1000 = now_value;
                break;
            case F53.CST_TYPE_JPY_1000:
                cash_account_obj.Price = 1000 * now_value;
                cash_account_obj.Bill_1000 = now_value;
                break;
            case F53.CST_TYPE_JPY_2000:
                cash_account_obj.Price = 2000 * now_value;
                cash_account_obj.Bill_2000 = now_value;
                break;
            case F53.CST_TYPE_JPY_5000:
                cash_account_obj.Price = 5000 * now_value;
                cash_account_obj.Bill_5000 = now_value;
                break;
            case F53.CST_TYPE_JPY_10000:
                cash_account_obj.Price = 10000 * now_value;
                cash_account_obj.Bill_10000 = now_value;
                break;
        }

        if (new_type != F53.CST_TYPE_NONE) {
//            ICheckApplication.getMainDB().insertCashAccountData(cash_account_obj);
        }

//        ICheckApplication.Param_SettleAccountSerialNo++;
//        GPref.putInt(getActivity(), R.string.pref_settle_account_serial_no,
//                ICheckApplication.Param_SettleAccountSerialNo);
    }

    // 送出找鈔錢箱設定
    private void sendBillBoxSetting(int type) {
        queryAssignData(type);
    }

    private Runnable waitAssignDataRunnable;

    /* 資料 */
    public synchronized void queryAssignData(int type) {
        if (waitAssignDataRunnable != null) {
            return;
        }
        SetCstDeviceType = type;
        showWaitingDialog("Please wait a moment.");
        waitAssignDataRunnable = queryAssignDataRunnable;
        ICheckApplication.cachedThreadPool.execute(waitAssignDataRunnable);
    }

    private int SetCstDeviceType;

    /* 設定錢箱幣別 */
    private Runnable queryAssignDataRunnable = new Runnable() {

        @Override
        public void run() {
            Socket client = null;
            boolean result = false;
            try {
                switch (SetCstDeviceType) {
                    case KioskDevice.DeviceMainBillModule:
                        int[] csts_currency = new int[4];
                        for (int i = 0; i < csts_currency.length; i++) {
                            csts_currency[i] = F53.getCstAmount(JCMCstsType[i]);
                        }
                        ActionPackage ap = new ActionPackage();
                        ap.Obj1 = csts_currency;
                        result = SerialCoreManager.instance().mainBillModuleThread.jcmSetCstCurrency(ap) == 0;
                        break;
                    case KioskDevice.DeviceBackBill:
                        SerialCoreManager.instance().reloadF53Csts();
                        result = SerialCoreManager.instance().billDispenseThread.resetF53Csts();
                        break;
                }
            } catch (final Exception e) {
                e.printStackTrace();
                if (client != null) {
                    try {
                        client.close();
                    } catch (Exception e1) {
                    }
                    client = null;
                }
            } finally {
                dismissWaitingDialog();
                waitAssignDataRunnable = null;
                final boolean f_res = result;
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        ShowDialog.showToastView(f_res ? "Send Success" : "Send Failure", f_res);
                    }
                });
            }
        }
    };

    /***/
    private Runnable initShopeeRunnable;

    /* 資料 */
    public synchronized void initShopee() {
        if (initShopeeRunnable != null) {
            return;
        }
        showWaitingDialog("Please wait a moment.");
        initShopeeRunnable = InitShopeeRunnable;
        ICheckApplication.cachedThreadPool.execute(initShopeeRunnable);
    }

    public String getRToken(boolean force) {
        String token = getRegistToken(force);
        if (token != null) {
            token = getRegistToken(force);
        }
        return token;
    }

    private ShopeeTools.ShopeeToken rToken;

    public String getRegistToken(boolean force) {
        boolean need_get_token = false;
        boolean need_refresh_token = false;
        if (rToken == null) {
            need_get_token = true;
        } else {
            if (force) {
                need_get_token = true;
            } else {
                if (System.currentTimeMillis() >= rToken.access_token_deadline * 1000) {
                    need_get_token = true;
                    if (System.currentTimeMillis() < rToken.refresh_token_deadline * 1000) {
                        need_refresh_token = true;
                    }
                }
            }
        }
        if (!need_get_token) {
            return rToken.access_token;
        }

        ShopeeTools.ShopeeToken res_o = null;
        try {
            if (need_refresh_token) {// 刷新
                res_o = ShopeeTools.refreshToken(ICheckApplication.Param_ShopeeURL,
                        ICheckApplication.Param_ShopeeRegistAppKey,
                        rToken.refresh_token);
            } else { // 重取
                res_o = ShopeeTools.getToken(ICheckApplication.Param_ShopeeURL,
                        ICheckApplication.Param_ShopeeRegistAppKey,
                        ICheckApplication.Param_ShopeeRegistAppSecret);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (res_o != null && res_o.isSuccess()) {
            System.out.println("Shopee initMachine token:" + res_o.access_token);
            rToken = res_o;
            LastGetPMSTokenTime = System.currentTimeMillis();
            return res_o.access_token;
        } else {
            rToken = null;
        }
        return null;
    }

    private Runnable InitShopeeRunnable = new Runnable() {

        @Override
        public void run() {
            ShopeeTools.ShopeeInit res_o = null;
            try {
                String url = ICheckApplication.Param_ShopeeURL;
                String token = getRToken(false);

                ShopeeTools.ShopeeHeader header_o = new ShopeeTools.ShopeeHeader();
                header_o.appKey = ICheckApplication.Param_ShopeeRegistAppKey;
                header_o.privateSecret = ICheckApplication.Param_ShopeeRegistAppPrivateSecret;
                header_o.accessToken = token;
                header_o.timestamp = System.currentTimeMillis();
                header_o.randomNum = 1;
                header_o.apiVersion = "v1";

                res_o = ShopeeTools.initMachine(url, header_o, ICheckApplication.Param_MachineCode, "uat-vendor", ICheckApplication.Param_ShopeePointID);

                if (res_o != null && res_o.isSuccess()) {
                    System.out.println("Shopee initMachine 成功");
                    if (GTools.hasStringValue(res_o.app_key)
                            && GTools.hasStringValue(res_o.app_secret)
                            && GTools.hasStringValue(res_o.private_secret)) {
                        System.out.println("Shopee initMachine app_key:" + res_o.app_key);
                        System.out.println("Shopee initMachine app_secret:" + res_o.app_secret);
                        System.out.println("Shopee initMachine private_secret:" + res_o.private_secret);

                        ICheckApplication.Param_ShopeeAccAppKey = res_o.app_key;
                        ICheckApplication.Param_ShopeeAccAppSecret = res_o.app_secret;
                        ICheckApplication.Param_ShopeeAccPrivateSecret = res_o.private_secret;
                        saveSysParamStr(SysParam.SYS_PARAM_SHOPEE_ACC_APP_KEY, res_o.app_key);
                        saveSysParamStr(SysParam.SYS_PARAM_SHOPEE_ACC_APP_SECRET, res_o.app_secret);
                        saveSysParamStr(SysParam.SYS_PARAM_SHOPEE_ACC_PRIVATE_SECRET, res_o.private_secret);
                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                ShowDialog.showToastView("初始化蝦皮設備完成", true);
                            }
                        });
                        return;
                    }
                }
                throw new Exception("initMachine fail");
            } catch (final Exception e) {
                e.printStackTrace();
            } finally {
                dismissWaitingDialog();
                waitAssignDataRunnable = null;
                final ShopeeTools.ShopeeInit f_res = res_o;
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        String msg = "初始化蝦皮設備失敗";
                        if (f_res != null) {
                            msg += "，" + f_res.message;
                        }
                        ShowDialog.showToastView(msg);
                    }
                });
            }
        }
    };


}
