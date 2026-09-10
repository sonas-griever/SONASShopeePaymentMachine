package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.Timer;
import java.util.TimerTask;

import griever.app.tools.GDate;
import griever.app.tools.GPref;
import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.obj.ViewAction;

public class StandbyFragment extends DefFragment {

    private static final int LogoIconID = 51;

    private static final int SysIconID = 303;

    private static final int TitleID = 309;

    private TextView TimeTV;
    private TextView StatusTV;
    private TextView StatusEnTV;

    public StandbyFragment() {
        super(MainActivity.instance);
//		ICheckLog.insertICheckLog(getClass().getSimpleName() + " empty constructor", ICheckLog.TYPE_ERROR);
    }

    @SuppressLint("ValidFragment")
    public StandbyFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-1, -1);
        MainLayout.setLayoutParams(params);
        setComponent();
        int room_reserve_status = GPref.getPrefInt(getActivity(),
                R.string.pref_room_reserve_status, 1);
        showRoomReserveStatus(room_reserve_status == 1);
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        // Logo

        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                ImageView logo_view = new ImageView(getActivity());
                rparams = GView.getRLParam();
                rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
                rparams.topMargin = GSet.Margin20;
                logo_view.setLayoutParams(rparams);
                logo_view.setImageBitmap(getLDrawable(R.drawable.def_hotel_logo));
                logo_view.setScaleType(ScaleType.FIT_CENTER);
                logo_view.setId(LogoIconID);
                GSet.setViewSize(250, 250, logo_view);
                MainLayout.addView(logo_view);
                break;
            case KioskSys.MT_LANDSCAPE:
                break;
        }

        // Menu
        LinearLayout menu_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParamFill();
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                rparams.addRule(RelativeLayout.BELOW, LogoIconID);
                menu_layout.setPadding(0, GSet.Margin10, 0, GSet.Margin30);
                break;
            case KioskSys.MT_LANDSCAPE:
                menu_layout.setPadding(0, GSet.Margin10, 0, GSet.Margin10);
                break;
        }
        menu_layout.setLayoutParams(rparams);
        menu_layout.setOrientation(LinearLayout.VERTICAL);
        menu_layout.setGravity(Gravity.CENTER_HORIZONTAL);
        MainLayout.addView(menu_layout);

        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                TimeTV = new TextView(getActivity());
                lparams = GView.getLLParam();
                lparams.bottomMargin = GSet.Margin10;
                TimeTV.setLayoutParams(lparams);
                TimeTV.setTextSize(GSet.getScaleFloat(168));
                TimeTV.setTextColor(getDrawablePack().TimeColor);
                TimeTV.setText(GDate.GetTime(":").substring(0, 5));
                TimeTV.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                TimeTV.getPaint().setFakeBoldText(true);
                menu_layout.addView(TimeTV);
                break;
            case KioskSys.MT_LANDSCAPE:
                break;
        }

        LinearLayout center_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.topMargin = GSet.getMargin(100);
        center_layout.setLayoutParams(lparams);
        center_layout.setOrientation(LinearLayout.VERTICAL);
        center_layout.setBackgroundColor(getResources().getColor(
                R.color.normal_black));
        center_layout.setGravity(Gravity.CENTER_HORIZONTAL);
        menu_layout.addView(center_layout);

        TextView msg_tv = null;

        StatusTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        StatusTV.setLayoutParams(lparams);
        StatusTV.setTextSize(GSet.getScaleFloat(144));
        StatusTV.setGravity(Gravity.CENTER);
        StatusTV.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        StatusTV.getPaint().setFakeBoldText(true);
        StatusTV.setShadowLayer(1, 0, 4.5f,
                getResources().getColor(R.color.normal_black));
        center_layout.addView(StatusTV);

        StatusEnTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.bottomMargin = GSet.Margin30;
        StatusEnTV.setLayoutParams(lparams);
        StatusEnTV.setTextSize(GSet.getScaleFloat(128));
        StatusEnTV.setGravity(Gravity.CENTER);
        StatusEnTV.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        StatusEnTV.getPaint().setFakeBoldText(true);
        StatusEnTV.setShadowLayer(1, 0, 4.5f,
                getResources().getColor(R.color.normal_black));
        center_layout.addView(StatusEnTV);

        msg_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.bottomMargin = GSet.Margin30;
        msg_tv.setLayoutParams(lparams);
        msg_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        msg_tv.setTextColor(Color.WHITE);
        msg_tv.setShadowLayer(1, 0, 2.5f,
                getResources().getColor(R.color.normal_black));
        msg_tv.setGravity(Gravity.CENTER);
        center_layout.addView(msg_tv);

        msg_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.bottomMargin = GSet.Margin30;
        msg_tv.setLayoutParams(lparams);
        msg_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        msg_tv.setTextColor(Color.WHITE);
        msg_tv.setText(" ");
        msg_tv.setShadowLayer(1, 0, 2.5f,
                getResources().getColor(R.color.normal_black));
        center_layout.addView(msg_tv);

        msg_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.bottomMargin = GSet.Margin50;
        msg_tv.setLayoutParams(lparams);
        msg_tv.setTextSize(GSet.getScaleFloat(SubTitleSize));
        msg_tv.setTextColor(Color.WHITE);
        msg_tv.setShadowLayer(1, 0, 2.5f,
                getResources().getColor(R.color.normal_black));
        msg_tv.setGravity(Gravity.CENTER);
        center_layout.addView(msg_tv);

        ImageView filter_view = new ImageView(getActivity());
        rparams = GView.getRLParamFill();
        filter_view.setLayoutParams(rparams);
        filter_view.setOnTouchListener(mOnTouchListener);
        MainLayout.addView(filter_view);
    }

    private void showRoomReserveStatus(boolean status) {
        StatusTV.setTextColor(status ? getResources().getColor(
                R.color.empty_green) : getResources().getColor(
                R.color.full_orange));
        StatusEnTV.setTextColor(status ? getResources().getColor(
                R.color.empty_green) : getResources().getColor(
                R.color.full_orange));
        StatusTV.setText(status ? "尚有空房" : "目前客滿");
        StatusEnTV.setText(status ? "Vacant" : "No Vacancies");
    }

    private OnTouchListener mOnTouchListener = new OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                MainActivity.clearBackStack();
            }
            return true;
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        SerialCoreManager.setOnStatusChangeListener(mOnStatusChangeListener);
        registerReceiver();
        try {
            switch (ICheckApplication.getMachineType()) {
                case KioskSys.MT_PORTRAIT:
                    MainActivity.instance.setShowTimeTV(false);
                    break;
                case KioskSys.MT_LANDSCAPE:
                    MainActivity.instance.setShowStandbyTime(true, true);
                    break;
            }
            MainActivity.instance.setHomeIcon(false);
            MainActivity.instance.setLanguageIcon(false);
        } catch (Exception e) {
        }
        initCheckReceiveTimer();
    }

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
        releaseCheckReceiveTimer();
        SerialCoreManager.removeOnStatusChangeListener(mOnStatusChangeListener);
        unregisterReceiver();
        try {
            MainActivity.instance.setShowStandbyTime(true, false);
            MainActivity.instance.setLanguageIcon(true);
        } catch (Exception e) {
        }
    }

    private void registerReceiver() {
        mTimeChangeReceiver = new TimeChangeReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.TIME_TICK");
        filter.addAction(ViewAction.ACTION_ROOM_RESERVE_STATUS_CHANGE);
        getActivity().registerReceiver(mTimeChangeReceiver, filter);
    }

    private void unregisterReceiver() {
        try {
            getActivity().unregisterReceiver(mTimeChangeReceiver);
        } catch (Exception e) {
        }
    }

    private TimeChangeReceiver mTimeChangeReceiver;

    private class TimeChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            // System.out.println("time change");
            try {
                if (intent.getAction()
                        .equals("android.intent.action.TIME_TICK")) {
                    if (TimeTV != null)
                        TimeTV.setText(GDate.GetTime(":").substring(0, 5));
                } else if (intent.getAction().equals(
                        ViewAction.ACTION_ROOM_RESERVE_STATUS_CHANGE)) {
                    int room_reserve_status = GPref.getPrefInt(context,
                            R.string.pref_room_reserve_status, 1);
                    showRoomReserveStatus(room_reserve_status == 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private OnStatusChangeListener mOnStatusChangeListener = new OnStatusChangeListener() {
        @Override
        public void onStatusChange(int device, KioskDeviceStatus obj) {
            switch (device) {
                case KioskDevice.DeviceDetectDevice:
//                    if (obj.MainKeypadLockStatus) {
//                        mHandler.post(new Runnable() {
//                            @Override
//                            public void run() {
//                                try {
//                                    MainActivity.clearBackStack();
//                                } catch (Exception e) {
//                                }
//                            }
//                        });
//                    }
                    break;
            }
        }
    };

    // 檢查目前收卡狀態
    private Timer checkReceiveTimer;
    private long AutoReadCardST;

    private boolean initCheckReceiveTimer() {
        if (checkReceiveTimer != null) {
            return false;
        }
        AutoReadCardST = System.currentTimeMillis();
        checkReceiveTimer = new Timer();
        checkReceiveTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 500, 1000);
        return true;
    }

    private boolean releaseCheckReceiveTimer() {
        try {
            if (checkReceiveTimer == null) {
                return false;
            }
            checkReceiveTimer.cancel();
            checkReceiveTimer = null;
        } catch (Exception e) {
        }
        return true;
    }

}
