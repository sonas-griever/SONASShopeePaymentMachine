package sonas.griever.shopee.fm.maintain;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GDate;
import griever.app.tools.GPref;
import griever.app.tools.GView;
import sonas.griever.jcm.device.JCMID003;
import sonas.griever.jcm.device.JCMSH410;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.fm.UIFragment;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.protocol.HilleverMachineIo;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.sonas.obj.account.SettleAccountData;
import sonas.griever.soyal.tool.ReaderTools;

public class ConfirmPatchFinishFragment extends UIFragment {

    private static final int CancelID = 310;
    private static final int NextID = 311;
    private static final int CashModuleTestID = 312;

    private TextView BackBTN;
    private TextView ChangeChuteHintTV;
    /** 上一筆已寫入的流道判斷，相同內容不重複記 */
    private String lastChuteGateLog;


    public ConfirmPatchFinishFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public ConfirmPatchFinishFragment(Context context) {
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
        lparams.topMargin = GSet.getMargin(80);
        Title_TV.setLayoutParams(lparams);
        Title_TV.setTextColor(getBigTitleTextColor());
        Title_TV.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        Title_TV.setText(getLString("getConfirmPatchFinish"));
        Title_TV.setGravity(Gravity.CENTER);
        setTextBold(Title_TV);
        title_layout.addView(Title_TV);

        TextView title_tv = null;

        LinearLayout menu_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.getMargin(30);
        menu_layout.setLayoutParams(lparams);
        menu_layout.setOrientation(LinearLayout.VERTICAL);
        menu_layout.setGravity(Gravity.CENTER);
        title_layout.addView(menu_layout);

        TextView CashModuleTestTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.getMargin(100);
        CashModuleTestTV.setLayoutParams(lparams);
        CashModuleTestTV.setGravity(Gravity.CENTER);
        CashModuleTestTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(CashModuleTestTV, getDefMenuBtnBGDrawable());
        CashModuleTestTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        CashModuleTestTV.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20, GSet.Margin10);
        CashModuleTestTV.setText(getLString("getCashModuleTest"));
        CashModuleTestTV.setId(CashModuleTestID);
        CashModuleTestTV.setOnClickListener(onClickListener);
        menu_layout.addView(CashModuleTestTV);

//        TextView PatchCashTV = new TextView(getActivity());
//        lparams = GView.getLLParam();
//        lparams.topMargin = GSet.Margin50;
//        PatchCashTV.setLayoutParams(lparams);
//        PatchCashTV.setGravity(Gravity.CENTER);
//        PatchCashTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
//        setBackground(PatchCashTV, getDefMenuBtnBGDrawable());
//        PatchCashTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
//        PatchCashTV.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20, GSet.Margin10);
//        PatchCashTV.setText(getLString("getPatchCash"));
//        PatchCashTV.setId(PatchCashID);
//        PatchCashTV.setOnClickListener(onClickListener);
//        menu_layout.addView(PatchCashTV);


        LinearLayout bottom_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        bottom_layout.setLayoutParams(rparams);
        bottom_layout.setOrientation(LinearLayout.HORIZONTAL);
        bottom_layout.setGravity(Gravity.CENTER);
        bottom_layout.setPadding(GSet.Margin10, 0, GSet.Margin50, GSet.Margin30);
        MainLayout.addView(bottom_layout);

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
        BackTV.setText(getBackArrowLS("getHome"));
        BackTV.setId(CancelID);
        BackTV.setOnClickListener(onClickListener);
        bottom_layout.addView(BackTV);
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

    private HilleverMachineIo.SensorInputs currentChuteInputs() {
        if (SerialCoreManager.instance() == null || SerialCoreManager.instance().DeviceLockCtrlStatus == null) {
            return null;
        }
        return HilleverMachineIo.fromStatusJson(SerialCoreManager.instance().DeviceLockCtrlStatus.OtherStatus1);
    }

    private void refreshChuteGate() {
        if (BackBTN == null) {
            return;
        }
        HilleverMachineIo.SensorInputs inputs = currentChuteInputs();
        boolean homeOk = HilleverMachineIo.canFinishClearing(inputs);
        BackBTN.setEnabled(homeOk);
        BackBTN.setAlpha(homeOk ? 1f : 0.4f);
        if (ChangeChuteHintTV != null) {
            ChangeChuteHintTV.setVisibility(View.VISIBLE);
        }
        String line = "換補完成流道判斷 " + HilleverMachineIo.describeChuteSwitches(inputs)
                + (homeOk ? " 回首頁可按" : " 回首頁不可按");
        if (!line.equals(lastChuteGateLog)) {
            lastChuteGateLog = line;
            saveICheckLog(line);
        }
    }

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            refreshNewIdleTime();
            switch (view.getId()) {
                case CancelID:
                    if (!HilleverMachineIo.canFinishClearing(currentChuteInputs())) {
                        return;
                    }
                    MainActivity.popBack();
                    break;
                case NextID:
                    break;
                case CashModuleTestID:
                    goCashModuleTest();
                    break;
            }
        }
    };


    public void goCashModuleTest() {

        boolean coin1_s = SerialCoreManager.instance().DeviceBackCoin1Status.ConnectStatus && ReaderTools.isEquals(SerialCoreManager.instance().DeviceBackCoin1Status.OtherStatus2, ReaderTools.ByteToHexString(JCMSH410.STATUS_STAND_BY_FOR_ENABLE));
        boolean coin5_s = SerialCoreManager.instance().DeviceBackCoin5Status.ConnectStatus && ReaderTools.isEquals(SerialCoreManager.instance().DeviceBackCoin5Status.OtherStatus2, ReaderTools.ByteToHexString(JCMSH410.STATUS_STAND_BY_FOR_ENABLE));
        boolean coin10_s = SerialCoreManager.instance().DeviceBackCoin10Status.ConnectStatus && ReaderTools.isEquals(SerialCoreManager.instance().DeviceBackCoin10Status.OtherStatus2, ReaderTools.ByteToHexString(JCMSH410.STATUS_STAND_BY_FOR_ENABLE));
        boolean coin50_s = SerialCoreManager.instance().DeviceBackCoin50Status.ConnectStatus && ReaderTools.isEquals(SerialCoreManager.instance().DeviceBackCoin50Status.OtherStatus2, ReaderTools.ByteToHexString(JCMSH410.STATUS_STAND_BY_FOR_ENABLE));
        boolean uba_s = SerialCoreManager.instance().DeviceMainBillModuleStatus.ConnectStatus && ReaderTools.isEquals(SerialCoreManager.instance().DeviceMainBillModuleStatus.OtherStatus1, ReaderTools.ByteToHexString(JCMID003.RES_CMD_ACCEPTOR_DISABLE));
        boolean dbv_s = SerialCoreManager.instance().DeviceBillReceiveStatus.ConnectStatus && ReaderTools.isEquals(SerialCoreManager.instance().DeviceBillReceiveStatus.OtherStatus1, ReaderTools.ByteToHexString(JCMID003.RES_CMD_ACCEPTOR_DISABLE));
        boolean f53_s = SerialCoreManager.instance().DeviceBillDispenseStatus.ConnectStatus && ReaderTools.isEquals(SerialCoreManager.instance().DeviceBillDispenseStatus.ErrorStatus, "0000");

        if (!coin1_s) {
            ShowDialog.showToastView("1元退幣機尚未準備完成");
            return;
        }
        if (!coin5_s) {
            ShowDialog.showToastView("5元退幣機尚未準備完成");
            return;
        }
        if (!coin10_s) {
            ShowDialog.showToastView("10元退幣機尚未準備完成");
            return;
        }
        if (!coin50_s) {
            ShowDialog.showToastView("50元退幣機尚未準備完成");
            return;
        }
        if (!uba_s) {
            ShowDialog.showToastView("循環鈔票機尚未準備完成");
            return;
        }
        if (!dbv_s) {
            ShowDialog.showToastView("備用收鈔機尚未準備完成");
            return;
        }
        if (!f53_s) {
            ShowDialog.showToastView("備用找鈔機尚未準備完成");
            return;
        }

        PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_ONE_COIN, ICheckApplication.Param_BackOneCoinNewAmount);
        PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_FIVE_COIN, ICheckApplication.Param_BackFiveCoinNewAmount);
        PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_TEN_COIN, ICheckApplication.Param_BackTenCoinNewAmount);
        PatchManager.setBoth(mContext, PatchManager.DEVICE_BACK_FIFTY_COIN, ICheckApplication.Param_BackFiftyCoinNewAmount);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_100, 0);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_500, 0);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_1000, 0);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_MAIN_BILL_100, 0);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_MAIN_BILL_500, 0);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_MAIN_BILL_1000, 0);
        PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST1, ICheckApplication.Param_BillDispenseCst1);
        PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST2, ICheckApplication.Param_BillDispenseCst2);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST3, 0);
//        PatchManager.setBoth(mContext, PatchManager.DEVICE_BILL_DISPENSE_CST4, 0);


        ICheckApplication.Param_SettleAccountNo = ICheckApplication.createSettleAccount();
        ICheckApplication.Param_SettleAccountStatus = SettleAccountData.OPEN_ACCOUNT;
        ICheckApplication.Param_SettleAccountSerialNo = 1;
        ICheckApplication.Param_SettleDate = GDate.GetDateTime();
        GPref.putStr(getActivity(), R.string.pref_settle_date,   ICheckApplication.Param_SettleDate);
        GPref.putStr(getActivity(), R.string.pref_settle_account_number, ICheckApplication.Param_SettleAccountNo);
        GPref.putInt(getActivity(), R.string.pref_settle_account_status, ICheckApplication.Param_SettleAccountStatus);
        GPref.putInt(getActivity(), R.string.pref_settle_account_serial_no, 1);


        MainActivity.popBack();
        CashModuleTestDispenseFragment fm = new CashModuleTestDispenseFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, CashModuleTestDispenseFragment.class);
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

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

}
