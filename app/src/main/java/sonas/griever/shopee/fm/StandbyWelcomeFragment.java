package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import android.text.InputType;
import android.widget.EditText;

import java.util.Timer;
import java.util.TimerTask;

import griever.app.tools.GPref;
import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.GPIOManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.listener.OnQRCodeScanListener;
import sonas.griever.shopee.protocol.HilleverTools;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.RecoveryCore;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.obj.ViewAction;

@SuppressLint("ValidFragment")
public class StandbyWelcomeFragment extends DefFragment {

    private static StandbyWelcomeFragment instance;

    public static StandbyWelcomeFragment getInstance() {
        return instance;
    }

    private static final int LogoIconID = 51;

    private static final int SysIconID = 303;

    private static final int TitleID = 309;

//	private TextView TimeTV;
//	private TextView StatusTV;
//	private TextView StatusEnTV;

    private ImageView WelcomeIV;
    private ImageView LogoIV;

    public StandbyWelcomeFragment() {
        super(MainActivity.instance);
    }

    public StandbyWelcomeFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-1, -1);
        MainLayout.setLayoutParams(params);
        setComponent();
        instance = this;
//        ICheckLog.insertICheckLog("進入歡迎頁面Welcome");
//        mHandler.postDelayed(new Runnable() {
//            @Override
//            public void run() {
//            }
//        },500);
    }

    @Override
    public String getOperationName() {
        return "歡迎頁面";
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        try {
            WelcomeIV = MainActivity.instance.TempBGIV;
            WelcomeIV.setImageBitmap(getLDrawableO("welcome_page"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        LinearLayout logo_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        logo_layout.setLayoutParams(rparams);
        logo_layout.setId(LogoIconID);
        // logo_layout.setBackgroundColor(Color.CYAN);
        MainLayout.addView(logo_layout);

        LogoIV = new ImageView(getActivity());
        lparams = GView.getLLParam();
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                lparams.setMargins(0, GSet.Margin30, GSet.Margin20, 0);
                break;
            case KioskSys.MT_LANDSCAPE:
                lparams.setMargins(0, GSet.Margin20, GSet.Margin10, 0);
                break;
        }
        LogoIV.setLayoutParams(lparams);
        LogoIV.setImageBitmap(getLDrawable(R.drawable.def_hotel_logo));
        LogoIV.setScaleType(ScaleType.FIT_CENTER);
        GSet.setViewSize(200, 168, LogoIV);
        logo_layout.addView(LogoIV);

        ImageView filter_view = new ImageView(getActivity());
        rparams = GView.getRLParamFill();
        filter_view.setLayoutParams(rparams);
        filter_view.setOnTouchListener(mOnTouchListener);
        MainLayout.addView(filter_view);

        printerDoorQrET = getQRCodeET(mOnQRCodeListener);
        printerDoorQrET.setInputType(InputType.TYPE_CLASS_TEXT);
        MainLayout.addView(printerDoorQrET);
    }


    @Override
    public void onPause() {
        super.onPause();
        try {
            if (WelcomeIV != null)
                WelcomeIV.setImageBitmap(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void resetIcon() {
        try {
            LogoIV.setImageBitmap(getLDrawable(R.drawable.def_hotel_logo));
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            WelcomeIV.setImageBitmap(getLDrawableO("welcome_page"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private OnTouchListener mOnTouchListener = new OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                try {
                    if (ICheckApplication.NowLanguage != ICheckApplication.Param_HomePageDefLanguage)
                        ICheckApplication.changeLanguage(ICheckApplication.Param_HomePageDefLanguage);
                } catch (Exception e) {
                }
                focusPrinterDoorQr();
                MainActivity.clearBackStack();
            }
            return true;
        }
    };

    @Override
    public void onExecuteCreate() {
        super.onExecuteCreate();
        try {
            MainActivity.instance.setShowTimeTV(true);
            MainActivity.instance.setHomeIcon(false);
            MainActivity.instance.setLanguageIcon(false);
        } catch (Exception e) {
        }
    }

    public class KioskUIChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            // System.out.println("time change");
            try {
                if (intent.getAction()
                        .equals(ViewAction.ACTION_KIOSK_UI_UPDATE)) {// 顏色
                } else if (intent.getAction().equals(
                        ViewAction.ACTION_KIOSK_ICON_UPDATE)) {// ICON
                    try {
                        resetIcon();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private KioskUIChangeReceiver mKioskUIChangeReceiver;

    private void unregisterReceiver() {
        try {
            getActivity().unregisterReceiver(mKioskUIChangeReceiver);
        } catch (Exception e) {
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
        unregisterReceiver();
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            mKioskUIChangeReceiver = new KioskUIChangeReceiver();
            IntentFilter filter = new IntentFilter();
            filter.addAction(ViewAction.ACTION_KIOSK_UI_UPDATE);
            filter.addAction(ViewAction.ACTION_KIOSK_ICON_UPDATE);
            getActivity().registerReceiver(mKioskUIChangeReceiver, filter);
            initProcessTimer();
            SerialCoreManager.setOnQRCodeScanListener(mQRCodeListener);
            focusPrinterDoorQr();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
        try {
            MainActivity.instance.setShowStandbyTime(true, false);
            MainActivity.instance.setLanguageIcon(true);
            releaseProcessTimer();
            cancelProcess();
            SerialCoreManager.removeOnQRCodeScanListener();
        } catch (Exception e) {
        }
    }


    private EditText printerDoorQrET;
    private long lastPrinterDoorQrAt;

    private OnQRCodeScanListener mQRCodeListener = new OnQRCodeScanListener() {

        @Override
        public boolean onScanned(final String data) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    openPrinterDoorIfMatch(data);
                }
            });
            return true;
        }
    };

    @Override
    protected void onQRCodeDetect() {
        if (printerDoorQrET == null) {
            return;
        }
        String data = printerDoorQrET.getText().toString();
        printerDoorQrET.setText("");
        openPrinterDoorIfMatch(data);
        releaseQRCodeKey();
    }

    private void focusPrinterDoorQr() {
        if (printerDoorQrET == null) {
            return;
        }
        printerDoorQrET.requestFocus();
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

    private boolean isGoNext = false;

    private void cancelProcess() {
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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
                try {
                    RecoveryCore.delete();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 1000);
        return true;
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
}
