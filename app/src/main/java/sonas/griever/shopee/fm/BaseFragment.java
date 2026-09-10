package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.Fragment;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnKeyListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.caysn.autoreplyprint.AutoReplyPrint;
import com.pos.poslibusb.Utils;
import com.pos.printersdk.PrinterFunctions;
import com.sun.jna.Pointer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import android_serialport_api.SerialPort;
import griever.app.obj.ActionPackage;
import griever.app.tools.GBitmap;
import griever.app.tools.GColor;
import griever.app.tools.GDate;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.listener.TransActionListener;
import sonas.griever.opera.OperaWSDLTools;
import sonas.griever.opera.obj.HttpOperaResult;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.CkeyBoardManager;
import sonas.griever.shopee.core.GPIOManager;
import sonas.griever.shopee.core.GPIOManager.GPIOAction;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.custom.MemoAnimView;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.listener.LanguageChangeListener;
import sonas.griever.shopee.listener.OnGCMMessageListener;
import sonas.griever.shopee.listener.OnHomeClickListener;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.sys.DataStatusMark;
import sonas.griever.shopee.sys.DrawablePack;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.IconPack;
import sonas.griever.shopee.sys.LangPack;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.RecoveryCore;
import sonas.griever.shopee.sys.StringPack;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.shopee.sys.params.ExtraSysParamPack;
import sonas.griever.shopee.sys.params.HotelPermissionPack;
import sonas.griever.sonas.obj.pms.PMSTransactionLog;
import sonas.griever.sonas.tools.MemoryLogger;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.zxing.EPSONPrinter;
import sonas.griever.zxing.EPSONPrinter.PrintPack;
import sonas.griever.zxing.WinPosResult;

public class BaseFragment extends Fragment implements LanguageChangeListener {

    public static final int BBigTitleSize = 96;
    public static final int BigTitleSize = 72;
    public static final int BigMTitleSize = 64;
    public static final int BigSTitleSize = 54;
    public static final int BSubTitleSize = 48;
    public static final int SubTitleSize = 42;
    public static final int MSubTitleSize = 36;
    public static final int SmallTitleSize = 32;
    public static final int S2SmallTitleSize = 28;
    public static final int SSmallTitleSize = 24;
    public static final int SSSmallTitleSize = 18;

    public static final int MEMO_VIEW_ID = 9001;// 操作說明物件ID

    protected ViewGroup MainLayout;// 主Layout

    public String CardID;// 卡號
    protected boolean isKeepCard;// 保留卡片
    protected boolean willBackCard;// 將退卡片
    public boolean isKeepEarlyLate;// 保留早入晚退預定
    public boolean isKeepData;
    public boolean checkIsGoNext;
    public boolean IsGONext;

    protected Context mContext;
    protected Handler mHandler;

    protected TextView Title_TV;// 標題
    protected MemoAnimView mMemoAnimView;// 操作說明

    public boolean isAlreadyRemove = false;
    private boolean isExecuteCreate = false;

    public void setCheckIsGONext() {
        checkIsGoNext = true;
    }

    public HashMap<String, Object> ExtraParamHM = new HashMap<String, Object>();// 暫存資料

    // 取出暫存資料
    public <T extends Object> T getExParam(String col, Class<T> c) {
        return getExParam(col, c, false);
    }

    public <T extends Object> T getExParam(String col, Class<T> c,
                                           boolean can_null) {
        if (can_null && !ExtraParamHM.containsKey(col)) {
            return null;
        }
        return c.cast(ExtraParamHM.get(col));
    }

    // 放暫存資料
    public void putExParam(HashMap<String, Object> hm) {
        ExtraParamHM.putAll(hm);
    }

    // 以Class名稱取暫存資料
    public <T extends Object> T getExParam(Class<T> c) {
        return c.cast(ExtraParamHM.get(c.getSimpleName()));
    }

    // 取Int暫存資料
    public int getExParamInt(String col) {
        return (int) ExtraParamHM.get(col);
    }

    // 取String暫存資料
    public String getExParamStr(String col) {
        return (String) ExtraParamHM.get(col);
    }

    // 是否存在Class名稱的暫存資料
    public boolean isExistsExParam(Class<?> c) {
        return ExtraParamHM.containsKey(c.getSimpleName());
    }

    // 是否存在暫存資料
    public boolean isExistsExParam(String name) {
        return ExtraParamHM.containsKey(name);
    }

    public int EventAction; // 事件動作

    // 設定事件動作
    public void setEventAction(int event) {
        EventAction = event;
    }

    public Class<?> BackClass;// 返回頁面

    // 設定返回頁面
    public void setBackClass(Class<?> obj) {
        BackClass = obj;
    }

    public static int[] getCRFHopperSettings() {
        int[] settings = KioskSys.CRF_HOPPER_SETTINGS_DEFAULT;
        switch (ICheckApplication.Param_CRFHopperMode) {
            case KioskSys.CRF_HOPPER_MODE_DEFAULT:
                break;
            case KioskSys.CRF_HOPPER_MODE_MODE1:
            default:
                settings = KioskSys.CRF_HOPPER_SETTINGS_MODE1;
                break;
        }
        return settings;
    }

    public boolean isEmpty(String s) {
        if (s != null && !s.trim().isEmpty())
            return false;
        return true;
    }

    public boolean isShowBackHomeTip() {
        return true;
    }

    // DrawablePack
    public DrawablePack getDrawablePack() {
        DrawablePack dp = null;
        try {
            Activity act = getActivity();
            if (act != null && act instanceof MainActivity) {
                MainActivity mact = (MainActivity) act;
                dp = mact.mDrawablePack;
                mact = null;
            }
            act = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (dp == null) {
            dp = new DrawablePack();
        }
        return dp;
    }

    // IconPack
    public IconPack getIconPack() {
        IconPack dp = null;
        try {
            Activity act = getActivity();
            if (act != null && act instanceof MainActivity) {
                MainActivity mact = (MainActivity) act;
                dp = mact.mIconPack;
                mact = null;
            }
            act = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (dp == null) {
            dp = new IconPack();
        }
        return dp;
    }

    //
    public static void saveICheckLog(String msg) {
        try {
            ICheckLog.insertICheckLog(msg, ICheckLog.TYPE_NORMAL);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public BaseFragment() {
        mContext = getActivity();
        mHandler = new Handler(Looper.getMainLooper());
    }

    @SuppressLint("ValidFragment")
    public BaseFragment(Context context) {
        mContext = context;
        mHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ICheckApplication.addLanguageChangeListener(this);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        LinearLayout layout = new LinearLayout(getActivity());
        if (MainLayout != null) {
            GView.removeFormParent(MainLayout);
            layout.addView(MainLayout);
        }
        return layout;
    }

    public String getOperationName() {
        return null;
    }

    @Override
    public void onResume() {
        super.onResume();
        initDetectTouchView();
        if (!isExecuteCreate) {
            isExecuteCreate = true;
            onExecuteCreate();
        }
        MainActivity.setOnHomeClickListener(mOnHomeClickListener);
    }

    public void onExecuteCreate() {
    }

    public void ExecuteOnPauseAction(boolean is_removing) {
        if (is_removing || isRemoving()) {
            isAlreadyRemove = true;
        }
        showGPIOGreen();
        CkeyBoardManager.instance().removeEditText();
        dismissWaitingDialog();
        releaseBackHomeTipCountDialog();
        releaseAllIdleTimer();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        MainActivity.removeOnHomeClickListener(mOnHomeClickListener);
        ICheckApplication.removeLanguageChangeListener(this);
    }

    public void ExecutePreOnPauseAction(boolean is_removing) {
    }

    @Override
    public void onPause() {
        if (Build.VERSION.SDK_INT >= 23) {
        } else {
            ExecutePreOnPauseAction(false);
        }
        super.onPause();
        releaseNewIdleTimer();
        releaseDelayIdleTimer();
        dismissDelayIdleDialog();
        removeDetectTouchView();
        if (Build.VERSION.SDK_INT >= 23) {
        } else {
            ExecuteOnPauseAction(false);
        }
    }

    public boolean isAlreadyRemove() {
        return isAlreadyRemove;
    }

    public void onBack() {

    }

    public void onConfirm() {

    }

    public void onSkip() {

    }

    public void onSyncCmd(int cmd, JSONObject c) {

    }

    public void onContinue() {

    }

    public void onRetry() {

    }

    private OnHomeClickListener mOnHomeClickListener = new OnHomeClickListener() {
        @Override
        public void onHomeClick() {
            onHomePageClick();
        }
    };

    protected void onHomePageClick() {
        setIsGOHome();
    }

    public boolean isGoHome = false;
    public Lock home_lock = new ReentrantLock();

    public boolean setIsGOHome() {
        try {
            home_lock.lock();
            if (!isGoHome) {
                isGoHome = true;
                return true;
            }
        } finally {
            home_lock.unlock();
        }
        return false;
    }

    public boolean isGoHome() {
        boolean is_home = true;
        try {
            home_lock.lock();
            is_home = isGoHome;
        } finally {
            home_lock.unlock();
        }
        return isGoHome;
    }

    public String pack(String col, String v) {
        return col + ":" + v;
    }

    public String pack(String col, int v) {
        return pack(col, String.valueOf(v));
    }

    public String pack(String col, boolean v) {
        return pack(col, v ? 1 : 0);
    }

    @Override
    public void OnLanguageChange(int language) {

    }

    /**
     * ---------------- 待處理顯示視窗 ----------------
     */
    protected DefaultDialog01 waitingDialog;
    public boolean KeepWaitingDialog;

    public void showWaitingDialog() {
        showWaitingDialog(getLString("getPleaseWaitAMoment"));
    }

    public void showWaitingDialog(String msg) {
        showWaitingDialog(R.layout.dialog_loading, msg);
    }

    public void showWaitingDialog(final int res, final String msg) {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                initWaitingDialog(res, msg);
            }
        });
    }

    public void dismissWaitingDialog() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                releaseWaitingDialog();
            }
        });
    }

    private void initWaitingDialog(int res, String msg) {
        if (waitingDialog != null) {
            return;
        }
        switch (ICheckApplication.Param_LoadingAnimationMode) {
            case KioskSys.LOADING_ANIMATION_MODE_V1:
            case KioskSys.LOADING_ANIMATION_MODE_V3:
                initWaitingAnimDialog(res, msg);
                return;
        }
        waitingDialog = new DefaultDialog01(mContext);
        // waitingDialog.setOriginSize(GSet.getMargin(300), -2);
        waitingDialog.setOriginSize(-2, -2);
        waitingDialog.MainLayout
                .setBackgroundResource(R.drawable.progress_dialog_bg);
        waitingDialog.MainLayout.setPadding(GSet.Margin50, GSet.Margin50,
                GSet.Margin50, GSet.Margin50);
        View v = LayoutInflater.from(mContext).inflate(res,
                waitingDialog.MainLayout);
        TextView tv = (TextView) v.findViewById(R.id.LoadingMsg_TV);
        tv.setTextSize(GSet.getScaleFloat(MSubTitleSize));
        tv.setTextColor(Color.BLACK);
        tv.setText(msg);
        waitingDialog.setCanceledOnTouchOutside(false);
        waitingDialog.setCancelable(false);
        waitingDialog.show();
    }

    private void initWaitingAnimDialog(int res, String msg) {
        if (waitingDialog != null) {
            return;
        }
        LinearLayout.LayoutParams lparams = null;
        waitingDialog = new DefaultDialog01(mContext, R.style.CustomDialog_dim2);
        waitingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        waitingDialog.setOriginSize(-2, -2);
        waitingDialog.MainLayout.setBackground(new ColorDrawable(Color.TRANSPARENT));
        waitingDialog.MainLayout.setPadding(GSet.Margin50, GSet.Margin50,
                GSet.Margin50, GSet.Margin50);
        waitingDialog.MainLayout.setGravity(Gravity.CENTER);

        final ImageView anim_iv = new ImageView(mContext);
        lparams = GView.getLLParam();
        anim_iv.setLayoutParams(lparams);
        anim_iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GSet.setViewSize(300, 300, anim_iv);
        waitingDialog.MainLayout.addView(anim_iv);

        switch (ICheckApplication.Param_LoadingAnimationMode) {
            case KioskSys.LOADING_ANIMATION_MODE_V3:
                try {
                    AnimationDrawable anim = new AnimationDrawable();
                    try {
                        anim.addFrame(new BitmapDrawable(DrawablePack.getBitmapO(mContext, "def_hotel_logo")), 200);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    anim.setOneShot(false);
                    anim_iv.setImageDrawable(anim);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            default:
                String ams = getExtraSysParamPack().getExtraSysParam(ExtraSysParamPack.WaitAnimPack, null);
                if (ams != null) {
                    try {
                        JSONArray jary = new JSONArray(ams);
                        AnimationDrawable anim = new AnimationDrawable();
                        for (int i = 0; i < jary.length(); i++) {
                            try {
                                anim.addFrame(new BitmapDrawable(DrawablePack.getBitmapO(mContext, jary.getString(i))), 200);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        anim.setOneShot(false);
                        anim_iv.setImageDrawable(anim);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    try {
                        AnimationDrawable anim = new AnimationDrawable();
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_1)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_2)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_3)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_4)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_5)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_6)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_7)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_8)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_9)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_10)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_11)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_12)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_13)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_14)), 200);
                        anim.addFrame(new BitmapDrawable(GBitmap.getResBitmap(mContext, R.drawable.load_anim_15)), 200);
                        anim.setOneShot(false);
                        anim_iv.setImageDrawable(anim);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                break;
        }


        TextView tv = new TextView(mContext);
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin20;
        tv.setLayoutParams(lparams);
        tv.setTextSize(GSet.getScaleFloat(MSubTitleSize));
        tv.setTextColor(Color.WHITE);
        tv.setShadowLayer(1, 0, 2.5f, Color.BLACK);
        tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tv.getPaint().setFakeBoldText(true);
        tv.setText(msg);
        waitingDialog.MainLayout.addView(tv);

        waitingDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialog) {
                try {
                    Drawable d = anim_iv.getDrawable();
                    if (d instanceof AnimationDrawable) {
                        AnimationDrawable animationDrawable = (AnimationDrawable) d;
                        animationDrawable.start();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        waitingDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                try {
                    Drawable d = anim_iv.getDrawable();
                    if (d instanceof AnimationDrawable) {
                        AnimationDrawable animationDrawable = (AnimationDrawable) d;
                        animationDrawable.stop();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        try {
            waitingDialog.setCanceledOnTouchOutside(false);
            waitingDialog.setCancelable(false);
            waitingDialog.show();
        } catch (Exception e) {
            waitingDialog = null;
        }

    }

    private void releaseWaitingDialog() {
        if (waitingDialog != null) {
            waitingDialog.dismiss();
            waitingDialog = null;
        }
    }

    /**
     * ---------------- 待機時間計時 ----------------
     */
    private Timer idleTimer;
    private long STime;
    private int IdleSec = 10;

    public void setIdleSec(int sec) {
        IdleSec = sec;
    }

    public void refreshIdleTime() {
        STime = System.currentTimeMillis();
    }

    protected boolean initIdleTimer() {
        if (idleTimer != null) {
            return false;
        }
        STime = System.currentTimeMillis();
        idleTimer = new Timer();
        idleTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                updateIdleProgress((int) (IdleSec - (System.currentTimeMillis() - STime) / 1000));
                if (System.currentTimeMillis() - STime >= IdleSec * 1000) {
                    onIdleFinish();
                    releaseIdleTimer();
                }
            }
        }, 0, 1000);
        return true;
    }

    protected void onIdleFinish() {

        try {
//            saveOperationEventLog(0, getOperationName() + " 倒數結束自動回首頁", null, null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        mHandler.post(new Runnable() {
            @Override
            public void run() {
                MainActivity.clearBackStack();
            }
        });
    }

    protected void updateIdleProgress(int progress) {

    }

    protected boolean releaseIdleTimer() {
        try {
            if (idleTimer == null) {
                return false;
            }
            idleTimer.cancel();
            idleTimer = null;
        } catch (Exception e) {
        }
        return true;
    }

    /**
     * ---------------- 停留時間計時 ----------------
     */
    private Timer newIdleTimer;
    private long NewIdleSTime;
    private int NewIdleSec = 10;
    private RelativeLayout IdleCountDownLayout;
    private TextView IdleCountDownView;

    public void startNewIdleProgress() {
        startNewIdleProgress(ICheckApplication.Param_PageIdleSec);
    }

    public void releaseAllIdleTimer() {
        releaseIdleTimer();
        releaseNewIdleTimer();
        releaseDelayIdleTimer();
        dismissDelayIdleDialog();
    }

    public void startNewIdleProgress(int sec) {
        switch (ICheckApplication.Param_PageIdleMethod) {
            case KioskSys.PAGE_IDLE_METHOD_COUNT_DOWN_AND_SHOW_CONIFRM_GO_TO_PAGE:
                setNewIdleSec(sec);
                initNewIdleTimer();
                break;
            case KioskSys.PAGE_IDLE_METHOD_COUNT_DOWN_GO_TO_PAGE:
            default:
                setIdleSec(sec);
                initIdleTimer();
                break;
        }
    }

    public void initIdleCountDownView() {
        try {
            if (IdleCountDownLayout == null) {
                IdleCountDownLayout = new RelativeLayout(getActivity());
                RelativeLayout.LayoutParams rparams = GView.getRLParam();
                rparams.leftMargin = GSet.getMargin(30);
                rparams.topMargin = GSet.getMargin(100);
                rparams.width = GSet.getMargin(90);
                rparams.height = GSet.getMargin(90);
                IdleCountDownLayout.setLayoutParams(rparams);
                IdleCountDownLayout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        NewIdleSTime = System.currentTimeMillis();
                    }
                });

                int color_filter = Color.parseColor("#B22222");
                ImageView bg = new ImageView(getActivity());
                rparams = GView.getRLParamFill();
                bg.setLayoutParams(rparams);
                bg.setScaleType(ImageView.ScaleType.FIT_XY);
                bg.setImageBitmap(DrawablePack.getBitmapO(mContext, "count_down_bg"));
                IdleCountDownLayout.addView(bg);

                LinearLayout layout = new LinearLayout(getActivity());
                rparams = GView.getRLParamFill();
                rparams.addRule(RelativeLayout.CENTER_IN_PARENT);
                layout.setLayoutParams(rparams);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setGravity(Gravity.CENTER);
                IdleCountDownLayout.addView(layout);

                IdleCountDownView = new TextView(getActivity());
                LinearLayout.LayoutParams lparams = GView.getLLParam();
                IdleCountDownView.setLayoutParams(lparams);
                IdleCountDownView.setTextSize(GSet.getScaleFloat(48));
                IdleCountDownView.setTextColor(getDrawablePack().IdleCountDownTextColor);
                layout.addView(IdleCountDownView);

                TextView tv = new TextView(getActivity());
                lparams = GView.getLLParam();
                tv.setLayoutParams(lparams);
                tv.setTextSize(GSet.getScaleFloat(14));
                tv.setTextColor(getDrawablePack().IdleCountDownTextColor);
                tv.setText("SECONDS");
                layout.addView(tv);
            }

            if (IdleCountDownLayout != null) {
                GView.removeFormParent(IdleCountDownLayout);
                MainLayout.addView(IdleCountDownLayout);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void releaseIdleCountDownView() {
        try {
            if (IdleCountDownLayout != null) {
                GView.removeFormParent(IdleCountDownLayout);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setNewIdleDefaultSec() {
        NewIdleSec = ICheckApplication.Param_PageIdleSec;
    }

    public void setNewIdleSec(int sec) {
        NewIdleSec = sec;
    }

    public void refreshNewIdleTime() {
        NewIdleSTime = System.currentTimeMillis();
    }

    protected boolean initNewIdleTimer() {
        if (newIdleTimer != null) {
            return false;
        }
        refreshNewIdleTime();
        initIdleCountDownView();
        newIdleTimer = new Timer();
        newIdleTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                updateNewIdleProgress((int) (NewIdleSec - (System.currentTimeMillis() - NewIdleSTime) / 1000));
                if (System.currentTimeMillis() - NewIdleSTime >= NewIdleSec * 1000) {
                    onNewIdleFinish();
                    releaseNewIdleTimer();
                }
            }
        }, 0, 1000);
        return true;
    }

    protected void onNewIdleFinish() {
        try {
            showDelayIdleDialog();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void updateNewIdleProgress(int progress) {
        try {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (IdleCountDownView != null) {
                            IdleCountDownView.setText(String.valueOf(progress));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected boolean releaseNewIdleTimer() {
        try {
            if (newIdleTimer == null) {
                return false;
            }
            newIdleTimer.cancel();
            newIdleTimer = null;
        } catch (Exception e) {
        } finally {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    releaseIdleCountDownView();
                }
            });
        }
        return true;
    }

    /***/
    private RelativeLayout DetectView;

    public void initDetectTouchView() {
        try {
            if (DetectView == null) {
                DetectView = new RelativeLayout(getActivity());
                DetectView.setLayoutParams(GView.getRLParamFill());
                DetectView.setOnTouchListener(onDetectTouchListener);
                if (MainLayout != null && DetectView != null)
                    MainLayout.addView(DetectView);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void removeDetectTouchView() {
        try {
            if (DetectView != null) {
                GView.removeFormParent(DetectView);
                DetectView = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private View.OnTouchListener onDetectTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
//            System.out.println( getContext().getClass().getName() + " onTouch");
            return false;
        }
    };

    /**
     * ---顯示是否繼續操作---
     */
    private Timer delayIdleTimer;
    private long DelayIdleSTime;
    private int DelayIdleSec = ICheckApplication.Param_PageIdleDelaySec;

    public void setDelayIdleSec(int sec) {
        DelayIdleSec = sec;
    }

    public void refreshDelayIdleTime() {
        DelayIdleSTime = System.currentTimeMillis();
    }

    protected boolean initDelayIdleTimer() {
        if (delayIdleTimer != null) {
            return false;
        }
        refreshDelayIdleTime();
        delayIdleTimer = new Timer();
        delayIdleTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                updateDelayIdleProgress((int) (DelayIdleSec - (System.currentTimeMillis() - DelayIdleSTime) / 1000));
                if (System.currentTimeMillis() - DelayIdleSTime >= DelayIdleSec * 1000) {
                    onDelayIdleFinish();
                    releaseDelayIdleTimer();
                }
            }
        }, 0, 1000);
        return true;
    }

    protected void onDelayIdleFinish() {
        try {
            mHandler.post(new Runnable() {
                @Override
                public void run() {

                    try {
//                        saveOperationEventLog(0, getOperationName() + " 倒數結束自動回首頁", null, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    try {
                        String tag = null;
                        try {
                            tag = MainActivity.instance.getNowFragmentName();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (tag == null) {
                            tag = "";
                        }
                        MainActivity.clearBackStack();
                        saveICheckLog(tag + "倒數結束回首頁");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void updateDelayIdleProgress(final int progress) {
        try {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (DelayCountDownTV != null) {
                            DelayCountDownTV.setText(String.valueOf(progress));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected boolean releaseDelayIdleTimer() {
        try {
            if (delayIdleTimer == null) {
                return false;
            }
            delayIdleTimer.cancel();
            delayIdleTimer = null;
        } catch (Exception e) {
        }
        return true;
    }

    /**
     * ---------------- 待處理顯示視窗 ----------------
     */
    protected DefaultDialog01 delayIdleDialog;
    private TextView DelayCountDownTV;

    public void showDelayIdleDialog(final String title, final String confirm_str,
                                    final String cancel_str, final int delay_sec) {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    setDelayIdleSec(delay_sec);
                    initDelayIdleDialog(title, confirm_str, cancel_str);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void showDelayIdleDialog() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                initDelayIdleDialog();
            }
        });
    }

    public void dismissDelayIdleDialog() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                releaseDelayIdleDialog();
            }
        });
    }

    private void initDelayIdleDialog() {
        initDelayIdleDialog(getLString("getDelayIdlePage"), getLString("getContinue"), getLString("getHomePage"));
    }

    private void initDelayIdleDialog(String title, final String confirm_str, final String cancel_str) {

        if (delayIdleDialog != null) {
            return;
        }

        final int CONFIRM = 100;
        final int CANCEL = 101;

        delayIdleDialog = new DefaultDialog01(mContext);
        // waitingDialog.setOriginSize(GSet.getMargin(300), -2);
        delayIdleDialog.setOriginSize(-2, -2);
        delayIdleDialog.MainLayout.setBackgroundResource(R.drawable.progress_dialog_bg);
        delayIdleDialog.MainLayout.setPadding(GSet.Margin50, GSet.Margin50,
                GSet.Margin50, GSet.Margin50);

        LinearLayout layout = new LinearLayout(mContext);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        layout.setLayoutParams(lparams);
        layout.setGravity(Gravity.CENTER);
        layout.setOrientation(LinearLayout.VERTICAL);
        delayIdleDialog.MainLayout.addView(layout);

        TextView msg_tv = new TextView(mContext);
        lparams = GView.getLLParam();
        msg_tv.setLayoutParams(lparams);
        msg_tv.setTextSize(GSet.getScaleFloat(S2SmallTitleSize));
        msg_tv.setTextColor(Color.BLACK);
        msg_tv.setText(title);
        layout.addView(msg_tv);

        DelayCountDownTV = new TextView(mContext);
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        DelayCountDownTV.setLayoutParams(lparams);
        DelayCountDownTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        DelayCountDownTV.setTextColor(Color.BLACK);
        layout.addView(DelayCountDownTV);

        LinearLayout button_layout = new LinearLayout(mContext);
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        button_layout.setLayoutParams(lparams);
        layout.addView(button_layout);

        Button cancel_btn = getDialogButton(CANCEL, cancel_str, 200, 6);
        lparams = (LinearLayout.LayoutParams) cancel_btn.getLayoutParams();
        lparams.setMargins(0, 0, GSet.Margin30, 0);
        cancel_btn.setOnClickListener(delayIdleDialog.BtnClickListener);
        cancel_btn.setTextSize(GSet.getScaleFloat(S2SmallTitleSize));
        button_layout.addView(cancel_btn);

        Button comfirm_btn = getDialogButton(CONFIRM, confirm_str, 200, 6);
        lparams = (LinearLayout.LayoutParams) comfirm_btn.getLayoutParams();
        comfirm_btn.setOnClickListener(delayIdleDialog.BtnClickListener);
        comfirm_btn.setTextSize(GSet.getScaleFloat(S2SmallTitleSize));
        button_layout.addView(comfirm_btn);

        initDelayIdleTimer();

        delayIdleDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {

            @Override
            public void onClick(Dialog dialog, View v) {
                releaseDelayIdleTimer();
                switch (v.getId()) {
                    case CONFIRM:
//                        saveOperationEventLog(0, getOperationName() + " 顯示詢問是否繼續操作視窗 點擊" + confirm_str + "按鈕", null, null);
                        onDelayIdleConfirm();
                        break;
                    case CANCEL:
//                        saveOperationEventLog(0, getOperationName() + " 顯示詢問是否繼續操作視窗 點擊" + cancel_str + "按鈕", null, null);
                        onDelayIdleCancel();
                        break;
                }
                dialog.dismiss();
                delayIdleDialog = null;
            }
        });

        delayIdleDialog.setCanceledOnTouchOutside(false);
        delayIdleDialog.setCancelable(false);
        delayIdleDialog.show();


//        saveOperationEventLog(0, getOperationName() + " 顯示詢問是否繼續操作視窗", null, null);

        try {
            CkeyBoardManager.instance().removeEditText();
        } catch (Exception e) {
        }
    }

    private void releaseDelayIdleDialog() {
        if (delayIdleDialog != null) {
            delayIdleDialog.dismiss();
            delayIdleDialog = null;
        }
    }

    protected void onDelayIdleCancel() {
        MainActivity.clearBackStack();
    }

    protected void onDelayIdleConfirm() {
        initNewIdleTimer();
    }

    private Button getDialogButton(int id, String str, int w, int fix_size) {
        return getDialogButton(mContext, id, str, w, fix_size);
    }

    public static Button getDialogButton(Context ctxt, int id, String str, int w, int fix_size) {
        Button btn = new Button(ctxt);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        btn.setLayoutParams(lparams);
        btn.setBackgroundResource(R.drawable.btn_black_trans50);
        btn.setTextColor(GColor.getTextColor(ctxt, R.drawable.text_color_white));
        btn.setText(str);
        btn.setId(id);
        btn.setTextSize(GSet.TextSize + GSet.getMargin(fix_size));
        GSet.setViewWidth(w, btn);
        return btn;
    }

    /**
     * ---------------- 回首頁中斷流程提示 ----------------
     */
    protected DefaultDialog01 backHomeTipDialog;
    private TextView BackHomeTipCountDownTV;

    public void showBackHomeTipCountDialog(final String title, final String confirm_str, final String cancel_str) {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    initBackHomeTipCountDialog(title, confirm_str, cancel_str);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void showBackHomeTipCountDialog() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                initBackHomeTipCountDialog();
            }
        });
    }

    public void dismissBackHomeTipCountDialog() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                releaseBackHomeTipCountDialog();
            }
        });
    }

    private void initBackHomeTipCountDialog() {
        String title = getLString("getBackHomeTipCountPage");
        try {
            String fm_str = "";
            if (isExistsExParam(SysParam.CIProcess)) {
                fm_str = LangPack.getCheckIn();
            } else if (isExistsExParam(SysParam.COProcess)) {
                fm_str = LangPack.getCheckOut();
            } else {
            }
            title = String.format(title, fm_str, fm_str);
        } catch (Exception e) {
            e.printStackTrace();
        }
        initBackHomeTipCountDialog(title, getLString("getYes"), getLString("getNo"));
    }

    private void initBackHomeTipCountDialog(String title, final String confirm_str, final String cancel_str) {

        if (backHomeTipDialog != null) {
            return;
        }

        final int CONFIRM = 100;
        final int CANCEL = 101;

        backHomeTipDialog = new DefaultDialog01(mContext);
        // waitingDialog.setOriginSize(GSet.getMargin(300), -2);
        backHomeTipDialog.setOriginSize(-2, -2);
        backHomeTipDialog.MainLayout.setBackgroundResource(R.drawable.progress_dialog_bg);
        backHomeTipDialog.MainLayout.setPadding(GSet.Margin50, GSet.Margin50, GSet.Margin50, GSet.Margin50);

        LinearLayout layout = new LinearLayout(mContext);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        layout.setLayoutParams(lparams);
        layout.setGravity(Gravity.CENTER);
        layout.setOrientation(LinearLayout.VERTICAL);
        backHomeTipDialog.MainLayout.addView(layout);

        TextView msg_tv = new TextView(mContext);
        lparams = GView.getLLParam();
        msg_tv.setLayoutParams(lparams);
        msg_tv.setTextSize(GSet.getScaleFloat(S2SmallTitleSize));
        msg_tv.setTextColor(Color.BLACK);
        msg_tv.setText(title);
        layout.addView(msg_tv);

//        DelayCountDownTV = new TextView(mContext);
//        lparams = GView.getLLParam();
//        lparams.topMargin = GSet.Margin30;
//        DelayCountDownTV.setLayoutParams(lparams);
//        DelayCountDownTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
//        DelayCountDownTV.setTextColor(Color.BLACK);
//        layout.addView(DelayCountDownTV);

        LinearLayout button_layout = new LinearLayout(mContext);
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        button_layout.setLayoutParams(lparams);
        layout.addView(button_layout);

        Button cancel_btn = getDialogButton(CANCEL, cancel_str, 200, 6);
        lparams = (LinearLayout.LayoutParams) cancel_btn.getLayoutParams();
        lparams.setMargins(0, 0, GSet.Margin30, 0);
        cancel_btn.setOnClickListener(backHomeTipDialog.BtnClickListener);
        cancel_btn.setTextSize(GSet.getScaleFloat(S2SmallTitleSize));
        button_layout.addView(cancel_btn);

        Button comfirm_btn = getDialogButton(CONFIRM, confirm_str, 200, 6);
        lparams = (LinearLayout.LayoutParams) comfirm_btn.getLayoutParams();
        comfirm_btn.setOnClickListener(backHomeTipDialog.BtnClickListener);
        comfirm_btn.setTextSize(GSet.getScaleFloat(S2SmallTitleSize));
        button_layout.addView(comfirm_btn);

//        initBackHomeTipCountTimer();

        backHomeTipDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {

            @Override
            public void onClick(Dialog dialog, View v) {
//                releaseBackHomeTipCountTimer();
                switch (v.getId()) {
                    case CONFIRM:
//                        saveOperationEventLog(0, getOperationName() + " 顯示回首頁確認提示視窗 點擊" + confirm_str + "按鈕", null, null);
                        try {
                            MainActivity.instance.doGoHomePage();
                        } catch (Exception e) {
                        }
                        break;
                    case CANCEL:
//                        saveOperationEventLog(0, getOperationName() + " 顯示回首頁確認提示視窗 點擊" + cancel_str + "按鈕", null, null);
                        break;
                }
                dialog.dismiss();
                backHomeTipDialog = null;
            }
        });

        backHomeTipDialog.setCanceledOnTouchOutside(false);
        backHomeTipDialog.setCancelable(false);
        backHomeTipDialog.show();


//        saveOperationEventLog(0, getOperationName() + " 顯示回首頁確認提示視窗", null, null);

        try {
            CkeyBoardManager.instance().removeEditText();
        } catch (Exception e) {
        }
    }

    private void releaseBackHomeTipCountDialog() {
        if (backHomeTipDialog != null) {
            backHomeTipDialog.dismiss();
            backHomeTipDialog = null;
        }
    }


    /**
     * ----------------鍵盤 ----------------
     */
    public static void setKeyboard(EditText et, int type, int input_type) {
        et.setInputType(input_type);
        et.setTag(type);
        et.setOnClickListener(onEditTextClickListener);
        et.setOnFocusChangeListener(onEditTextFocusListener);
    }

    public static void setKeyboardRightLayout(EditText et) {
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                break;
            case KioskSys.MT_LANDSCAPE:
                if (Build.VERSION.SDK_INT >= 23) {
                    et.setTag(R.string.pref_is_right_layout, 1);
                }
                break;
        }
    }

    public static void setKeyboard(EditText et, int type) {
        setKeyboard(et, type, InputType.TYPE_NULL);
    }

    public static View.OnClickListener onEditTextClickListener = new View.OnClickListener() {

        @Override
        public void onClick(View v) {
            CkeyBoardManager.instance().setEditText((EditText) v,
                    (Integer) v.getTag());
        }

    };

    public static View.OnFocusChangeListener onEditTextFocusListener = new View.OnFocusChangeListener() {

        @Override
        public void onFocusChange(final View v, final boolean hasFocus) {
            if (hasFocus) {
                boolean auto_focus = true;
                try {
                    Object obj = v.getTag(R.string.pref_et_auto_focus);
                    if (obj != null) {
                        auto_focus = (Integer) obj == 1;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (auto_focus) {
                    if (Build.VERSION.SDK_INT >= 23) {
                        try {
                            Handler handler = new Handler(
                                    Looper.getMainLooper());
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    CkeyBoardManager.instance().setEditText(
                                            (EditText) v, (Integer) v.getTag());
                                }
                            }, 100);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        CkeyBoardManager.instance().setEditText((EditText) v,
                                (Integer) v.getTag());
                    }
                }
            } else {
                CkeyBoardManager.instance().removeEditText();
            }
        }

    };


    protected OnKeyListener mOnQRCodeListener = new OnKeyListener() {
        @Override
        public boolean onKey(View v, int keyCode, KeyEvent event) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_ENTER) {
                    try {
                        if (lockQRCodeKey()) {
                            onQRCodeDetect();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            return false;
        }
    };

    private Lock QRCodeLock = new ReentrantLock();
    private boolean isQRCodeUsing;

    protected boolean lockQRCodeKey() {
        try {
            QRCodeLock.lock();
            if (!isQRCodeUsing) {
                isQRCodeUsing = true;
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            QRCodeLock.unlock();
        }
        return false;
    }

    protected void releaseQRCodeKey() {
        try {
            QRCodeLock.lock();
            isQRCodeUsing = false;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            QRCodeLock.unlock();
        }
    }

    protected void onQRCodeDetect() {

    }

    // 目前時間(分鐘)
    public static int GetNowTime() {
        Date date = new Date();
        SimpleDateFormat h_sdf = new SimpleDateFormat("HH");
        SimpleDateFormat m_sdf = new SimpleDateFormat("mm");
        int min = Integer.parseInt(h_sdf.format(date)) * 60
                + Integer.parseInt(m_sdf.format(date));
        return min;
    }

    // 語音播放
    public synchronized void playAudio(String audio) {
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public String getCustomLang() {
        String custom_name = null;
        if (ICheckApplication.NowLanguage > 4) {
//            custom_name = getCustomLangName();
        }
        return custom_name;
    }

    // 改變語系
    protected void changeLanguage(int language) {
        ICheckApplication.changeLanguage(language);
    }

    // 目前語系
    protected int getLanguage() {
        return ICheckApplication.NowLanguage;
    }

    // 是否為中文
    public boolean isChineseZH() {
        return ICheckApplication.NowLanguage == ICheckApplication.LANGUAGE_ZH;
    }

    public boolean isChineseTemp() {
        return ICheckApplication.NowLanguage == ICheckApplication.LANGUAGE_ZH;
    }

    // 目前幣別
    public static String getCurrency() {
        String currency = ICheckApplication.Param_HotelCurrency;
        if (currency == null)
            currency = "TWD";
        return currency;
    }

    public static String getCurrencyMoney(double money) {
        return getCurrency() + " " + convMoney(money);
    }

    public static String getMoneyString(int money) {
        return getMoneyString(String.valueOf(money));
    }

    public static String getMoneyString(String money) {
        String str = "";
        String money_str = money;
        for (int i = 0; i < money_str.length(); i++) {
            str = money_str.substring(money_str.length() - (i + 1),
                    money_str.length() - i)
                    + str;
            if (i != money_str.length() - 1 && (i + 1) % 3 == 0) {
                str = "," + str;
            }
        }
        return str;
    }

    // 金額加逗點與$號
    public String getTWDString(int money) {
        String str = "";
        String money_str = String.valueOf(money);
        for (int i = 0; i < money_str.length(); i++) {
            str = money_str.substring(money_str.length() - (i + 1),
                    money_str.length() - i)
                    + str;
            if (i != money_str.length() - 1 && (i + 1) % 3 == 0) {
                str = "," + str;
            }
        }
        return getCurrency() + " $" + str;
    }

    /**
     * --------------------列印 --------------------
     */
    // 列印Header
    public static Object getPrinterHeader(String def_title) {
        return getPrinterHeader(def_title, true);
    }

    public static Object getPrinterHeader(String def_title, boolean use_logo) {
        Bitmap print_logo_bmp = null;
        try {
            File f = new File(MyPath.DrawableDirectory + "/printer_logo.jpg");
            if (f.exists()) {
                print_logo_bmp = GBitmap.getSoftBitmap(GBitmap.getPathBitmap(f.getPath()));
            } else {
                Log.e("printer", "printer_logo.jpg not exists.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Object temp_obj = null;
        if (print_logo_bmp == null) {
            temp_obj = def_title;
        } else {
            temp_obj = print_logo_bmp;
        }

        if (temp_obj == null) {
            temp_obj = "aqHotel";
        }
        return temp_obj;
    }

    // /
    public boolean printDocument(PrintPack pack) {
        return printDocument(mContext, pack);
    }

    public static boolean printDocument(Context ctxt, PrintPack pack) {
        boolean result = false;
//        switch (ICheckApplication.Param_PrinterModule) {
//            case KioskSys.PRINTER_MODULE_EPSON:
//                result = printEPSON(ctxt, pack);
//                break;
//            case KioskSys.PRINTER_MODULE_WINPOS:
//                result = WinPosResult.isPrintSuccss(printWinPosK888(ctxt, pack));
//                break;
//            case KioskSys.PRINTER_MODULE_RS232LIB:
//            case KioskSys.PRINTER_MODULE_USBLIB:
//                result = printLib(ctxt, pack);
//                break;
//            case KioskSys.PRINTER_MODULE_POSIFLEX:
//                break;
//        }
        result = printESCRS232(ctxt, pack);

        return result;
    }

    public static boolean printPosiflex(Context ctxt, PrintPack pack) {
        boolean result = false;
        Pointer mPos = null;
        try {
            SerialCoreManager.PrinterLock.lock();
            try {
                if (pack == null) {
                    return false;
                }
                MainActivity act = MainActivity.instance;
                if (act == null) return false;

                if (!act.mPosiflexDeviceManager.isInitPrinterPermission) return false;

                UsbDevice printer_device = act.mPosiflexDeviceManager.findPrinterDevice();

                if (printer_device == null) return false;

                String port_name = printer_device.getDeviceName();
                int port = act.mPosiflexDeviceManager.detectPorts();

                int iOpenRes = -1;
                iOpenRes = PrinterFunctions.OpenPort(port_name, port);
                try {
                    if (iOpenRes == Utils.RESULT_TOKEN_DEF.RESULT_SUCCESS) {
                        int res = PrinterFunctions.PrintMemoryBitmap(port_name, port, 0, pack.Bmp);
                        System.out.println("posiflex PrintMemoryBitmap [" + res + "]");
                        if (res == Utils.RESULT_TOKEN_DEF.RESULT_SUCCESS) {
                            PrinterFunctions.PreformCut(port_name, port, 1);
                            result = true;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (iOpenRes == Utils.RESULT_TOKEN_DEF.RESULT_SUCCESS) {
                        PrinterFunctions.ClosePort(port_name);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            GTools.Sleep(100);
        } finally {
            SerialCoreManager.PrinterLock.unlock();
            try {
                if (pack != null) {
                    if (pack.Bmp != null && !pack.Bmp.isRecycled()) {
                        pack.Bmp.recycle();
                        pack.Bmp = null;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (result) {
            try {
                PatchManager.addPatch(ctxt, PatchManager.DEVICE_PRINT_PAPER,
                        pack.TotalLen);
                PatchManager.addDeviceReserve(ctxt,
                        PatchManager.DEVICE_PRINT_PAPER, pack.TotalLen,
                        PatchManager.ACTION_ADD);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return result;
    }


    public static boolean printESCRS232(Context ctxt, PrintPack pack) {
        boolean result = false;
        SerialPort mPos = null;
//        COMPrinting mCom = null;
        try {
            SerialCoreManager.PrinterLock.lock();
            try {
                if (pack == null) {
                    return false;
                }
                mPos = openRS232Printer();

                if (mPos == null) {
//                    System.out.println("Pointer open is null");
                    return false;
                }


                int width = (int) pack.Bmp.getWidth();
                int height = (int) pack.Bmp.getHeight();

                // 2. 準備列印指令
                ByteArrayOutputStream commands = new ByteArrayOutputStream();

                // 初始化印表機
                commands.write(new byte[]{0x1B, 0x40}); // ESC @
//            commands.write(new byte[]{0x1D, 0x4C, 0x0A});

                // 選擇點陣圖模式
                commands.write(new byte[]{0x1D, 0x76, 0x30, 0x00});

                // 設定圖片寬度和高度（以點為單位）
                int widthBytes = (width + 7) / 8; // 轉換為字節寬度
                commands.write(widthBytes & 0xFF);
                commands.write((widthBytes >> 8) & 0xFF);
                commands.write(height & 0xFF);
                commands.write((height >> 8) & 0xFF);

                // 3. 轉換圖片數據
                byte[] imageData = convertImageData(pack.Bmp);
                commands.write(imageData);

                // 4. 換行和切紙
                commands.write(new byte[]{0x1D, 0x56, 0x41, 0x00}); // 切紙

                // 5. 發送數據到印表機
                byte[] dataToSend = commands.toByteArray();
                mPos.writeCmdNoR(dataToSend);

                result = queryPrinterStatus(mPos) != null;

                try {
                    if (ICheckApplication.Param_SaveSysDebugLog == 1) {
                        saveICheckLog(MemoryLogger.logMemoryInfo(ctxt, "列印後"));
                        saveICheckLog(MemoryLogger.logMemoryHeap("列印後"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
            GTools.Sleep(100);
        } finally {
//            if (mCom != null) {
//                try {
//                    mCom.Close();
//                } catch (Exception e) {
//                }
//                mCom = null;
//            }
            if (mPos != null) {
                try {
                    mPos.close();
                    mPos = null;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            SerialCoreManager.PrinterLock.unlock();
            try {
                if (pack != null) {
                    if (pack.Bmp != null && !pack.Bmp.isRecycled()) {
                        pack.Bmp.recycle();
                        pack.Bmp = null;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (result) {
            try {
                PatchManager.addPatch(ctxt, PatchManager.DEVICE_PRINT_PAPER, pack.TotalLen);
                PatchManager.addDeviceReserve(ctxt, PatchManager.DEVICE_PRINT_PAPER, pack.TotalLen, PatchManager.ACTION_ADD);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return result;
    }

    public static byte[] queryPrinterStatus(SerialPort sp) throws Exception {
        byte[] res = null;
        long st = System.currentTimeMillis();
        int err_c = 0;
        while (System.currentTimeMillis() - st < 5000) {
            byte[] STATUS_COMMAND = {0x10, 0x04, 0x01};
            byte[] r = sp.writeCmdAndRead(STATUS_COMMAND, 100);
            if (r != null) {
                System.out.println("queryPrinterStatus:" + ReaderTools.ConvHex(r));
                res = r;
                break;
            }
            ReaderTools.Sleep(100);
            err_c++;
            System.out.println(System.currentTimeMillis() + " queryPrinterStatus: null wait retry " + err_c);
        }
        ReaderTools.Sleep(100);
        return res;
    }

    public static byte[] convertImageData(android.graphics.Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int widthBytes = (width + 7) / 8;
        byte[] imageData = new byte[widthBytes * height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = bitmap.getPixel(x, y);
                // 計算灰度值
                int grayScale = (((argb >> 16) & 0xff) +
                        ((argb >> 8) & 0xff) +
                        (argb & 0xff)) / 3;

                // 設定對應的位
                int byteIndex = y * widthBytes + (x / 8);
                int bitIndex = 7 - (x % 8);
                if (grayScale < 128) { // 黑色點
                    imageData[byteIndex] |= (1 << bitIndex);
                }
            }
        }
        return imageData;
    }


    // WinPosK888
    public boolean isPrintByWinPosK888(PrintPack pack) {
        return WinPosResult.isPrintSuccss(printWinPosK888(pack));
    }

    public int printWinPosK888(PrintPack pack) {
        return printWinPosK888(mContext, pack);
    }

    public static int printWinPosK888(Context ctxt, PrintPack pack) {
        return WinPosResult.printInvoiceWinPosK888(ctxt, pack);
    }

    // 232Lib
    public boolean printLib(PrintPack pack) {
        return printLib(mContext, pack);
    }

    public static void closeLibPrinter(Pointer h) {
        closeLibPrinter(h, false);
    }

    public static void closeLibPrinter(Pointer h, boolean force) {
        try {
            if (!force && h == mUSBPrinter) {
                return;
            }
            if (h != Pointer.NULL) {
                AutoReplyPrint.INSTANCE.CP_Port_Close(h);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Pointer openLibRS232Printer() {
        Pointer mPos = null;
        try {
            int nComFlowControl = 0;
            mPos = AutoReplyPrint.INSTANCE.CP_Port_OpenCom(
                    ICheckApplication.Param_ttyPrinterRS232Name, 115200
                    , AutoReplyPrint.CP_ComDataBits_8
                    , AutoReplyPrint.CP_ComParity_NoParity
                    , AutoReplyPrint.CP_ComStopBits_One
                    , AutoReplyPrint.CP_ComFlowControl_XonXoff, 0);
//            System.out.println("Pointer COM OPEN " + ICheckApplication.Param_ttyPrinterRS232Name + " " + 115200 + " " + nComFlowControl + " " + (mPos == Pointer.NULL ? "return NULL" : "Not NULL"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mPos;
    }

    public static SerialPort openRS232Printer() {
        SerialPort mSP = null;
        try {
            mSP = new SerialPort(new File(ICheckApplication.Param_ttyPrinterRS232Name), 9600, 8, 1
                    , SerialPort.PARITY_NONE, 0);
        } catch (Exception e) {
            e.printStackTrace();
            mSP = null;
        }
        return mSP;
    }


    private static void ARPEnumUsb() {
//        cbxListUSB.setText("");
//        cbxListUSB.clear();
        String[] devicePaths = AutoReplyPrint.CP_Port_EnumUsb_Helper.EnumUsb();
        if (devicePaths != null) {
            for (int i = 0; i < devicePaths.length; ++i) {
                String name = devicePaths[i];
                System.out.println("ARPEnumUsb found:" + name);
//                cbxListUSB.addString(name);
//                String text = cbxListUSB.getText();
//                if (text.trim().equals("")) {
//                    text = name;
//                    cbxListUSB.setText(text);
//                }
            }
        }
    }

    private static String GetPrinterUsbDevicePortName(Context context) {
//        ARPEnumUsb();
        UsbManager usbManager = (UsbManager) context.getApplicationContext().getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceHashMap = usbManager.getDeviceList();
        Collection<UsbDevice> deviceCollection = deviceHashMap.values();
        for (UsbDevice usbDevice : deviceCollection) {
            // 檢查是否為Printer
            if ((usbDevice.getVendorId() == 0x4b43) || (usbDevice.getVendorId() == 0x0fe6)) {
                String portName = String.format("VID:0x%04X,PID:0x%04X", usbDevice.getVendorId(), usbDevice.getProductId());
//                System.out.println("GetPrinterUsbDevicePortName find:" + portName);
                return portName;
            }
        }
        return null;
    }

    public static Pointer mUSBPrinter;

    public static Pointer openUSBPrinter(Context context) {
//        Pointer mPos = Pointer.NULL;
        try {
            if (mUSBPrinter != null && mUSBPrinter != Pointer.NULL) {
                if (!AutoReplyPrint.INSTANCE.CP_Port_IsOpened(mUSBPrinter)) {
                    try {
                        closeLibPrinter(mUSBPrinter, true);
                    } finally {
                        mUSBPrinter = null;
                    }
                }
            }
            String portName = GetPrinterUsbDevicePortName(context);
            if (portName != null && (mUSBPrinter == null || mUSBPrinter == Pointer.NULL)) {
                mUSBPrinter = AutoReplyPrint.INSTANCE.CP_Port_OpenUsb(portName, 0);
                if (!AutoReplyPrint.INSTANCE.CP_Port_IsOpened(mUSBPrinter)) {
                    try {
                        closeLibPrinter(mUSBPrinter, true);
                    } finally {
                        mUSBPrinter = null;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mUSBPrinter;
    }

    public static boolean printLib(Context ctxt, PrintPack pack) {
        boolean result = false;
        Pointer mPos = null;
//        COMPrinting mCom = null;
        try {
            SerialCoreManager.PrinterLock.lock();
            try {
                if (pack == null) {
                    return false;
                }
                switch (ICheckApplication.Param_PrinterModule) {
                    case KioskSys.PRINTER_MODULE_RS232LIB:
                        mPos = openLibRS232Printer();
                        break;
                    case KioskSys.PRINTER_MODULE_USBLIB:
                        mPos = openUSBPrinter(ctxt);
                        break;
                }

                if (mPos == Pointer.NULL) {
//                    System.out.println("Pointer open is null");
                    return false;
                }

                if (pack.Bmp != null) {
                    float scale = 0.95f;
                    int scale_w = (int) (pack.Bmp.getWidth() * scale);
                    int scale_h = (int) (pack.Bmp.getHeight() * scale);
//                AutoReplyPrint.INSTANCE
//                AutoReplyPrint.CP_Pos_PrintRasterImageFromData_Helper.PrintRasterImageFromBitmap(mPos, pack.Bmp.getWidth(), pack.Bmp.getHeight(), pack.Bmp, AutoReplyPrint.CP_ImageBinarizationMethod_Thresholding, AutoReplyPrint.CP_ImageCompressionMethod_None);
                    AutoReplyPrint.CP_Pos_PrintRasterImageFromData_Helper.PrintRasterImageFromBitmap(mPos, scale_w, scale_h, pack.Bmp, AutoReplyPrint.CP_ImageBinarizationMethod_Thresholding, AutoReplyPrint.CP_ImageCompressionMethod_None);
                    result = AutoReplyPrint.INSTANCE.CP_Pos_QueryPrintResult(mPos, 30000);
                    AutoReplyPrint.INSTANCE.CP_Pos_FeedAndHalfCutPaper(mPos);

                    System.out.println("Lib Printer Print:" + result);
                } else {
                    if (pack.mESCPOSList != null && !pack.mESCPOSList.isEmpty()) {
                        Pointer h = mPos;
                        AutoReplyPrint.INSTANCE.CP_Pos_ResetPrinter(h);
                        AutoReplyPrint.INSTANCE.CP_Pos_SetMultiByteMode(h);
                        AutoReplyPrint.INSTANCE.CP_Pos_SetMultiByteEncoding(h, AutoReplyPrint.CP_MultiByteEncoding_UTF8);
                        for (EPSONPrinter.ESCPOSString o : pack.mESCPOSList) {
                            switch (o.TextGravity) {
                                case Gravity.RIGHT:
                                    AutoReplyPrint.INSTANCE.CP_Pos_SetAlignment(h, AutoReplyPrint.CP_Pos_Alignment_Right);
                                    break;
                                case Gravity.CENTER:
                                    AutoReplyPrint.INSTANCE.CP_Pos_SetAlignment(h, AutoReplyPrint.CP_Pos_Alignment_HCenter);
                                    break;
                                case Gravity.LEFT:
                                default:
                                    AutoReplyPrint.INSTANCE.CP_Pos_SetAlignment(h, AutoReplyPrint.CP_Pos_Alignment_Left);
                                    break;
                            }
                            if (o.X > 0) {
                                AutoReplyPrint.INSTANCE.CP_Pos_SetHorizontalAbsolutePrintPosition(h, o.X);
                            }
                            if (o.Size > 0) {
                                AutoReplyPrint.INSTANCE.CP_Pos_SetTextScale(h, 1, 1);
                            } else {
                                AutoReplyPrint.INSTANCE.CP_Pos_SetTextScale(h, 0, 0);
                            }
                            if (GTools.hasStringValue(o.Value)) {
                                AutoReplyPrint.INSTANCE.CP_Pos_PrintText(h, o.Value);
                            }
                            if (!o.skipLine) {
                                AutoReplyPrint.INSTANCE.CP_Pos_FeedLine(h, 1);
                            }
                        }
                        result = AutoReplyPrint.INSTANCE.CP_Pos_QueryPrintResult(mPos, 30000);
                        AutoReplyPrint.INSTANCE.CP_Pos_FeedAndHalfCutPaper(mPos);

                    }
                }

                try {
                    if (ICheckApplication.Param_SaveSysDebugLog == 1) {
                        saveICheckLog(MemoryLogger.logMemoryInfo(ctxt, "列印後"));
                        saveICheckLog(MemoryLogger.logMemoryHeap("列印後"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
//                Test_Pos_SampleTicket_58MM_1(mPos);
            } catch (Exception e) {
                e.printStackTrace();
            }
            GTools.Sleep(100);
        } finally {
//            if (mCom != null) {
//                try {
//                    mCom.Close();
//                } catch (Exception e) {
//                }
//                mCom = null;
//            }
            closeLibPrinter(mPos);
            SerialCoreManager.PrinterLock.unlock();
            try {
                if (pack != null) {
                    if (pack.Bmp != null && !pack.Bmp.isRecycled()) {
                        pack.Bmp.recycle();
                        pack.Bmp = null;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (result) {
            try {
                PatchManager.addPatch(ctxt, PatchManager.DEVICE_PRINT_PAPER, pack.TotalLen);
                PatchManager.addDeviceReserve(ctxt, PatchManager.DEVICE_PRINT_PAPER, pack.TotalLen, PatchManager.ACTION_ADD);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return result;
    }


    public static Bitmap scaleBitmap(Bitmap bmp, float scale) {
        int scale_w = (int) (bmp.getWidth() * scale);
        int scale_h = (int) (bmp.getHeight() * scale);
        Bitmap temp_bmp = bmp;
        bmp = Bitmap.createScaledBitmap(temp_bmp, scale_w, scale_h, false);
        if (temp_bmp != null && !temp_bmp.isRecycled()) {
            temp_bmp.recycle();
            temp_bmp = null;
        }
        return bmp;
    }

//    public static boolean checkRS232Status(Pos pos) {
//        byte[] s = new byte[1];
//        boolean ex = pos.POS_RTQueryStatus(s, 1, 100, 3);
//        if (ex) {
//            System.out.println("status:" + (s[0] & (byte) 0xFF));
//            boolean b1 = (s[0] & 1 << 1) > 0;
//            boolean b4 = (s[0] & 1 << 4) > 0;
//            boolean b3 = (s[0] & 1 << 3) > 0;
//            if (b1 && b4 && !b3) {
//                return true;
//            }
//        }
//        return false;
//    }

    public static boolean checkPrinterSettings() {
        switch (ICheckApplication.Param_PrinterModule) {
            case KioskSys.PRINTER_MODULE_EPSON:
            case KioskSys.PRINTER_MODULE_WINPOS:
                return false;
            case KioskSys.PRINTER_MODULE_RS232LIB:
            case KioskSys.PRINTER_MODULE_USBLIB:
            case KioskSys.PRINTER_MODULE_POSIFLEX:
                return true;
            default:
                break;
        }
        return false;
    }

    /**
     * --------------------信用卡卡別字串轉換--------------------
     */
    public String getCardType(String c_type) {
        if (c_type == null)
            return "VA";
        if (c_type.startsWith("JCB")) {
            return "JCB";
        } else if (c_type.startsWith("A")) {
            return "AE";
        } else if (c_type.startsWith("M")) {
            return "MC";
        } else if (c_type.startsWith("V")) {
            return "VA";
        } else if (c_type.startsWith("D")) {
            return "DC";
        } else if (c_type.startsWith("O")) {
            return "OC";
        } else if (c_type.startsWith("U")) {
            return "UC";
        } else {
            return "VA";
        }
    }

    public static String getMCode() {
        return ICheckApplication.Param_MachineCode;
    }

    public static OperaWSDLTools.OperaTransActionListener OperaPMSActionListener = new OperaWSDLTools.OperaTransActionListener() {
        @Override
        public void OnReceive(String url, String send_xml, HttpOperaResult res) {
            try {
                String msg = "Send URL:" + url + "\r\n" + send_xml;
                insertPMSTransactionLog(msg, PMSTransactionLog.TYPE_SEND);

                msg = "Receive URL:" + url + "\r\n" + "HttpCode:" + res.HttpCode + "\r\n" + res.Result;
                insertPMSTransactionLog(msg, PMSTransactionLog.TYPE_RECEIVE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    public static TransActionListener PMSActionListener = new TransActionListener() {

        @Override
        public void OnSend(String cmd) {

        }

        @Override
        public void OnReceive(String cmd) {

        }

        @Override
        public void OnSend(String url, String cmd) {
            String msg = "Send URL:" + url + "\r\n" + cmd;
            insertPMSTransactionLog(msg, PMSTransactionLog.TYPE_SEND);
            System.out.println(msg);
        }

        @Override
        public void OnReceive(String url, String cmd) {
            String msg = "Receive URL:" + url + "\r\n" + cmd;
            insertPMSTransactionLog(msg, PMSTransactionLog.TYPE_RECEIVE);
        }
    };

    public static boolean insertPMSTransactionLog(String msg, int type) {
        try {
            PMSTransactionLog obj = new PMSTransactionLog();
            obj.Msg = msg;
            obj.Type = type;
            obj.CreateDT = GDate.GetDateTime();
            obj.DataStatus = DataStatusMark.NEW;
            return insertPMSTransactionLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean insertPMSTransactionLog(PMSTransactionLog obj) {
        try {
            boolean result = ICheckApplication.getMainDB().insertPMSTransactionLog(obj);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /***/
    public StringPack getStringPack() {
        StringPack dp = null;
        try {
            Activity act = getActivity();
            if (act != null && act instanceof MainActivity) {
                MainActivity mact = (MainActivity) act;
                dp = mact.mStringPack;
                mact = null;
            }
            act = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (dp == null) {
            dp = new StringPack();
        }
        return dp;
    }

    public String getLString(String key, String p) {
        String str = null;
        str = getStringPack().getString(key);
        try {
            if (str == null) {
                Method m = LangPack.class.getDeclaredMethod(key, String.class);
                m.setAccessible(true);
                str = m.invoke(null, p).toString();
            } else {
                str = String.format(str, p).replace("\\n", "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }

    public String getLString(String key, int p) {
        String str = null;
        str = getStringPack().getString(key);
        try {
            if (str == null) {
                Method m = LangPack.class.getDeclaredMethod(key, int.class);
                m.setAccessible(true);
                str = m.invoke(null, p).toString();
            } else {
                str = String.format(str, p).replace("\\n", "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }

    public String getLString(String key, boolean p) {
        String str = null;
        str = getStringPack().getString(key);
        try {
            if (str == null) {
                Method m = LangPack.class.getDeclaredMethod(key, boolean.class);
                m.setAccessible(true);
                str = m.invoke(null, p).toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }

    public String getNextArrowLS(String key) {
        String s = getLString(key);
        if (!GTools.hasStringValue(s)) {
            s = "";
        }
        s += LangPack.getNextArrow();
        return s;
    }

    public String getBackArrowLS(String key) {
        String s = getLString(key);
        if (!GTools.hasStringValue(s)) {
            s = "";
        }
        s = LangPack.getBackArrow() + s;
        return s;
    }

    public String getLString(String key) {
        String str = null;
        str = getStringPack().getString(key);
        try {
            if (str == null) {
                Class[] c = null;
                Method m = LangPack.class.getDeclaredMethod(key, c);
                m.setAccessible(true);
                str = m.invoke(null, null).toString();
            } else {
                str = str.replace("\\n", "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }


    /***/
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

    public ExtraSysParamPack getExtraSysParamPack() {
        ExtraSysParamPack dp = null;
        try {
            Activity act = getActivity();
            if (act != null && act instanceof MainActivity) {
                MainActivity mact = (MainActivity) act;
                dp = mact.mExtraSysParamPack;
                mact = null;
            }
            act = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (dp == null) {
            dp = new ExtraSysParamPack();
        }
        return dp;
    }

    /***/
    public void setOnGCMMessageListener(OnGCMMessageListener lis) {
        try {
            Activity act = getActivity();
            if (act != null && act instanceof MainActivity) {
                final MainActivity mact = (MainActivity) act;
                mact.setOnGCMMessageListener(lis);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void removeOnGCMMessageListener(OnGCMMessageListener lis) {
        try {
            Activity act = getActivity();
            if (act != null && act instanceof MainActivity) {
                final MainActivity mact = (MainActivity) act;
                mact.removeOnGCMMessageListener(lis);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onExecuteOnPause() {
        ExecutePreOnPauseAction(true);
        ExecuteOnPauseAction(true);
    }

    // GPIO
    private void ctrlGPIO(int gpio) {
        ctrlGPIO(gpio, false);
    }

    private void ctrlGPIO(int gpio, boolean enforce) {
        try {
            GPIOManager o = SerialCoreManager.getGPIOManager();
            o.ChangeLEDStatus(gpio, enforce);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void normalGPIO() {
        ctrlGPIO(GPIOManager.LED_STATUS_GREEN, true);
    }

    public void showGPIOGreen() {
        ctrlGPIO(GPIOManager.LED_STATUS_GREEN);
    }

    public void showGPIOEDCGreen() {
        ctrlGPIO(GPIOManager.LED_STATUS_EDC_GREEN);
    }

    public void showGPIORed() {
        ctrlGPIO(GPIOManager.LED_STATUS_RED);
    }

    public void showGPIORedPulse() {
        try {
            ActionPackage ap = new ActionPackage();
            ap.Obj1 = GPIOManager.LED_STATUS_RED;
            GPIOManager o = SerialCoreManager.getGPIOManager();
            o.addAction(GPIOAction.CtrlGPIOPulse, ap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showGPIORainbow() {
        ctrlGPIO(GPIOManager.LED_STATUS_RAINBOW);
    }

    public void showGPIORainbowEnforce() {
        ctrlGPIO(GPIOManager.LED_STATUS_RAINBOW, true);
    }

    //
    public void onErrorException(boolean back) {
        if (back) {
            showGPIORedPulse();
        } else {
            showGPIORed();
        }
    }

    public void onErrorRetry() {
        showGPIOGreen();
    }

    /**
     * 儲存復原資訊
     */
    public static void saveRecovery(BaseFragment f) {
        System.out.println("saveRecovery " + f.getClass().getSimpleName());
        RecoveryCore.save(new RecoveryCore.RecoveryParam(f));
    }

    public static String convMoney(double m) {
        if (m % 1 != 0) {
            return String.valueOf(m);
        } else {
            return String.valueOf((int) m);
        }
    }

    // 列印QRCode
    public static Bitmap getQRCodeBitmap() {
        Bitmap print_bmp = null;
//        if (ICheckApplication.Param_CIDetailInfoPrintQRCode != 1) {
//            return null;
//        }
        try {
            File f = new File(MyPath.DrawableDirectory + "/printer_qrcode.jpg");
            if (f.exists()) {
                print_bmp = GBitmap.getSoftBitmap(GBitmap.getPathBitmap(f
                        .getPath()));
            } else {
                Log.e("printer", "printer_qrcode.jpg not exists.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (print_bmp == null) {
            try {
//                print_bmp = QRCodeGenerate.generateQRCode(
//                        ICheckApplication.Param_CIDetailQRCode, ICheckApplication.Param_CIDetailInfoQRCodeSize, 0);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return print_bmp;
    }


    // Shopee
    public ShopeeTools.ShopeeHeader getShopeeHeader(String token) {
        ShopeeTools.ShopeeHeader o = new ShopeeTools.ShopeeHeader();
        o.appKey = ICheckApplication.Param_ShopeeAccAppKey;
        o.privateSecret = ICheckApplication.Param_ShopeeAccPrivateSecret;
        o.accessToken = token;
        o.timestamp = System.currentTimeMillis();
        o.randomNum = 1;
        o.apiVersion = "v1";
        return o;
    }

    public static ShopeeTools.ShopeeToken mToken;
    public static long LastGetPMSTokenTime;

    public static String getToken(boolean force) {
        String token = getPMSToken(force);
        if (token != null) {
            token = getPMSToken(force);
        }
        return token;
    }

    public static String getPMSToken(boolean force) {
        boolean need_get_token = false;
        boolean need_refresh_token = false;
        if (mToken == null) {
            need_get_token = true;
        } else {
            if (force) {
                need_get_token = true;
            } else {
                if (System.currentTimeMillis() >= mToken.access_token_deadline * 1000) {
                    need_get_token = true;
                    if (System.currentTimeMillis() < mToken.refresh_token_deadline * 1000) {
                        need_refresh_token = true;
                    }
                }
            }
        }
        if (!need_get_token) {
            return mToken.access_token;
        }

        ShopeeTools.ShopeeToken res_o = null;
        try {
            if (need_refresh_token) {// 刷新
                res_o = ShopeeTools.refreshToken(ICheckApplication.Param_ShopeeURL, ICheckApplication.Param_ShopeeAccAppKey,
                        mToken.refresh_token);
            } else { // 重取
                res_o = ShopeeTools.getToken(ICheckApplication.Param_ShopeeURL, ICheckApplication.Param_ShopeeAccAppKey,
                        ICheckApplication.Param_ShopeeAccAppSecret);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (res_o != null && res_o.isSuccess()) {
            mToken = res_o;
            LastGetPMSTokenTime = System.currentTimeMillis();
            return res_o.access_token;
        } else {
            mToken = null;
        }
        return null;
    }

}
