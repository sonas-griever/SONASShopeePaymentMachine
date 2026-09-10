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

import java.util.Timer;
import java.util.TimerTask;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.GPIOManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.listener.OnQRCodeScanListener;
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
        } catch (Exception e) {
        }
    }


    private OnQRCodeScanListener mQRCodeListener = new OnQRCodeScanListener() {

        @Override
        public boolean onScanned(final String data) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                }
            });
            return false;
        }
    };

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
