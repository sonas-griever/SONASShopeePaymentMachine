package sonas.griever.shopee.amain;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityManager.RunningTaskInfo;
import android.app.Dialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.hardware.display.DisplayManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import org.json.JSONObject;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import javax.xml.parsers.SAXParserFactory;

import griever.app.cview.GImageIcon;
import griever.app.tools.GDate;
import griever.app.tools.GFile;
import griever.app.tools.GPref;
import griever.app.tools.GTime;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.core.AwsIotMqttService;
import sonas.griever.shopee.core.GCMBoxManager;
import sonas.griever.shopee.core.GCoreService;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.core.TTSManager;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.display.DSTVDisplay;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.fm.DeviceInitManager;
import sonas.griever.shopee.fm.MainFragment;
import sonas.griever.shopee.fm.PosiflexDeviceManager;
import sonas.griever.shopee.listener.LanguageChangeListener;
import sonas.griever.shopee.listener.OnGCMMessageListener;
import sonas.griever.shopee.listener.OnHomeClickListener;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.AWSIotPublishLog;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.ColorDataHandler;
import sonas.griever.shopee.sys.DrawablePack;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.IconDataHandler;
import sonas.griever.shopee.sys.IconPack;
import sonas.griever.shopee.sys.LangPack;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.RecoveryCore;
import sonas.griever.shopee.sys.StringDataHandler;
import sonas.griever.shopee.sys.StringPack;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.shopee.sys.params.ExtraSysParamHandler;
import sonas.griever.shopee.sys.params.ExtraSysParamPack;
import sonas.griever.shopee.sys.params.HotelPermissionHandler;
import sonas.griever.shopee.sys.params.HotelPermissionPack;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.obj.MQTTSys;
import sonas.griever.soyal.standard.obj.ViewAction;
import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.xml.XmlReadListener;

/***/
public class MainActivity extends Activity {

    public static MainActivity instance;

    public static final int BG_DARK = 0;
    public static final int BG_LIGHT = 1;

    public static boolean lockBack = false;

    private static final int MainFrameID = 555;
    private static final int BottomLayoutID = 101;
    private static final int LanguageBtnID = 400;
    private static final int HomeBtnID = 401;

    private static final int LangJPBtnID = 601;
    private static final int LangZHBtnID = 602;
    private static final int LangENBtnID = 603;

    private RelativeLayout MainLayout;
    private RelativeLayout RootLayout;
    private RelativeLayout BottomLayout;
    private FrameLayout MFLayout;
    public ImageView TempBGIV;

    // private GImageIcon mLanguageIcon;
    private GImageIcon mHomeIcon;
    private ImageView mLogo;

    public static FragmentManager fm;

    private Handler mHandler = null;
    private TextView TimeTV;
    private TextView CopyrightTV;

    public DrawablePack mDrawablePack = new DrawablePack();
    public StringPack mStringPack = new StringPack();
    public IconPack mIconPack = new IconPack();
    public HotelPermissionPack mHotelPermissionPack = new HotelPermissionPack();
    public ExtraSysParamPack mExtraSysParamPack = new ExtraSysParamPack();
    public TTSManager mTTS;

    public PosiflexDeviceManager mPosiflexDeviceManager;

    //重置UI參數
    public boolean resetDrawablePack() {
        return initDrawablePack();
    }

    //初始化UI參數
    private boolean initDrawablePack() {
        try {
            File file = new File(MyPath.getDrawable("color_data.xml"));
            if (file.exists()) {
                ColorDataHandler xmlHandler = new ColorDataHandler(
                        new XmlReadListener() {
                            @Override
                            public void OnReadFinish(Object... obj) {
                                try {
                                    mDrawablePack = (DrawablePack) obj[0];
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser()
                        .getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new FileInputStream(file)));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    //初始化文字相關
    private boolean initStringPack() {
        try {
            File file = new File(MyPath.getDrawable("string_data.xml"));
            if (file.exists()) {
                StringDataHandler xmlHandler = new StringDataHandler(
                        new XmlReadListener() {
                            @Override
                            public void OnReadFinish(Object... obj) {
                                try {
                                    mStringPack = (StringPack) obj[0];
                                    for (String key : mStringPack.dataHM
                                            .keySet()) {
                                        System.out.println("StringPack:" + key
                                                + " > "
                                                + mStringPack.dataHM.get(key));
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser()
                        .getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new FileInputStream(file)));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    //初始化圖片相關
    private boolean initIconPack() {
        try {
            File file = new File(MyPath.getDrawable("icon_data.xml"));
            if (file.exists()) {
                IconDataHandler xmlHandler = new IconDataHandler(
                        new XmlReadListener() {
                            @Override
                            public void OnReadFinish(Object... obj) {
                                try {
                                    mIconPack = (IconPack) obj[0];
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser()
                        .getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new FileInputStream(file)));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    //初始化權限參數
    private boolean initHotelPermissionPack() {
        try {
            File file = new File(MyPath.getParams("hotel.xml"));
            if (file.exists()) {
                HotelPermissionHandler xmlHandler = new HotelPermissionHandler(
                        new XmlReadListener() {
                            @Override
                            public void OnReadFinish(Object... obj) {
                                try {
                                    mHotelPermissionPack = (HotelPermissionPack) obj[0];
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser().getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new FileInputStream(file)));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    //初始化特別參數
    public boolean initExtraSysParamPack() {
        try {
            File file = new File(MyPath.getParams("extra.xml"));
            if (file.exists()) {
                ExtraSysParamHandler xmlHandler = new ExtraSysParamHandler(
                        new XmlReadListener() {
                            @Override
                            public void OnReadFinish(Object... obj) {
                                try {
                                    mExtraSysParamPack = (ExtraSysParamPack) obj[0];
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                XMLReader xr = SAXParserFactory.newInstance().newSAXParser()
                        .getXMLReader();
                xr.setContentHandler(xmlHandler);
                xr.parse(new InputSource(new FileInputStream(file)));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PatchManager.countCashStock();

        System.out.println("MainActivity onCreate");
        mHandler = new Handler(getMainLooper());
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                if (ICheckApplication.Param_ScreenOrientation == 0) {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
                } else {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                }
                System.out.println("ScreenOrientation Change:" + ICheckApplication.Param_ScreenOrientation);

                break;
            case KioskSys.MT_LANDSCAPE:
            default:
                if (ICheckApplication.Param_ScreenOrientation == 0) {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
                } else {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                }
                break;
        }
        initExtraSysParamPack();
        int screen_orientation = mExtraSysParamPack.getIntExtraSysParam(ExtraSysParamPack.ScreenOrientation, 0);
        if (screen_orientation > 0) {
            System.out.println("ScreenOrientation Change:" + screen_orientation);
            switch (ICheckApplication.getMachineType()) {
                case KioskSys.MT_PORTRAIT:
                    switch (screen_orientation) {
                        case 1:
                            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                            break;
                        case 2:
                            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
                            break;
                    }
                    break;
                case KioskSys.MT_LANDSCAPE:
                default:
                    switch (screen_orientation) {
                        case 1:
                            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                            break;
                        case 2:
                            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
                            break;
                    }
                    break;
            }
        }

        setContentView(R.layout.activity_main);
        initDrawablePack();
        initStringPack();
        initIconPack();
        initHotelPermissionPack();
        MainLayout = (RelativeLayout) findViewById(R.id.MainLayout);
        RootLayout = new RelativeLayout(this);

        mTTS = new TTSManager(this);
        mTTS.createLanguageTTS();
        System.out.println("MainActivity createLanguageTTS");

        setComponent();

        fm = getFragmentManager();

        initRecovery();

        MainFragment fm = new MainFragment(this);
        MainActivity.initFragment(fm, MainFragment.class.getName());

        System.out.println("MainActivity initFragment");

        instance = this;

        System.out.println("MainActivity initAudioPlayer");

        GCoreService.setTouchDetectListener(touchDetectListener);
        SerialCoreManager.setOnStatusChangeListener(mStatusListener);
        registerReceiver();

        mLanguageChangeListener.OnLanguageChange(ICheckApplication.NowLanguage);

        if (Build.VERSION.SDK_INT >= 23) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, PermissionRequestCode);
            }
//            initUSBPermission();
        }

        try {
            if (Build.VERSION.SDK_INT >= 23) {
                initSubDisplay();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        mPosiflexDeviceManager = new PosiflexDeviceManager(this, mHandler);
        DeviceInitManager di_manager = new DeviceInitManager(this, mHandler, new DeviceInitManager.DeviceInitListener() {
            @Override
            public void onStart() {

            }

            @Override
            public void onEnd() {
                checkRecovery();
            }
        });

        if (di_manager.checkAllDeviceStatusDone()) {
            checkRecovery();
        } else {
            di_manager.initDeviceDialog(true);
        }


        int is_update_version = GPref.getPrefInt(this, R.string.pref_is_update_version, 0);

        try {
            if (is_update_version == 1) {
                GPref.putInt(this, R.string.pref_is_update_version, 0);
                addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_FINISH, null);
//                ICheckLog.insertICheckLog("版本更新安裝重新啟動完畢", ICheckLog.TYPE_NORMAL);
            } else {
//                ICheckLog.insertICheckLog("主頁面活動啟動完畢", ICheckLog.TYPE_NORMAL);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            currentConfig = new Configuration(getResources().getConfiguration());
        } catch (Exception e) {
            e.printStackTrace();
        }

//        ICheckApplication.Param_NowCloseDate = "2025-09-25";

        ShopeeTools.setTransActionListener(BaseFragment.PMSActionListener);
        try {
//            ShopeeDailyStock o = new ShopeeDailyStock();
//            o.TransDate = GDate.GetDateString("-");
//            ICheckApplication.getMainDB().insertShopeeDailyStock(o);

//            KioskErrorRecord o = new KioskErrorRecord();
//            o.test();
//            JSONObject jobj = o.convIOTJSON();
//            AWSIotPublishLog obj = new AWSIotPublishLog();
//            obj.Topic = AwsIotMqttService.getKioskErrorRecordTopic();
//            JSONObject c = jobj;
//            obj.JSONObj = c;
//            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private Configuration currentConfig;

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        try {
            if (ICheckApplication.Param_SaveSysDebugLog == 1) {
//                ICheckLog.insertICheckLog("onConfigurationChanged triggered! New config: " + newConfig.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (ICheckApplication.Param_SaveSysDebugLog == 1) {
                int diff = currentConfig.diff(newConfig);
//                ICheckLog.insertICheckLog("onConfigurationChanged diff config: " + diff);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            currentConfig = new Configuration(newConfig);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        try {
            if (ICheckApplication.Param_SaveSysDebugLog == 1) {
//                ICheckLog.insertICheckLog("MainActivity onSaveInstanceState called.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 是否有復原檔案
    private void checkRecovery() {
        if (mRecoveryParam != null) {
            try {
                String log = "讀取復原檔案 " + mRecoveryParam.getLog();
//                ICheckLog.insertICheckLog(log, ICheckLog.TYPE_NORMAL);
            } catch (Exception e) {
                e.printStackTrace();
            }
            //顯示復原Dialog
            initRecoveryDialog();
        }
    }

    protected DefaultDialog01 recoveryDialog;

    private void initRecoveryDialog() {

        System.out.println("initRecoveryDialog");

        if (recoveryDialog != null) {
            return;
        }

        final int CONFIRM = 100;
        final int CANCEL = 101;

        recoveryDialog = new DefaultDialog01(this);
        recoveryDialog.setOriginSize(-2, -2);
        recoveryDialog.MainLayout.setBackgroundResource(R.drawable.progress_dialog_bg);
        recoveryDialog.MainLayout.setPadding(GSet.Margin50, GSet.Margin50, GSet.Margin50, GSet.Margin50);

        LinearLayout content_layout = new LinearLayout(this);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        content_layout.setLayoutParams(lparams);
        content_layout.setGravity(Gravity.CENTER);
        content_layout.setOrientation(LinearLayout.VERTICAL);
        recoveryDialog.MainLayout.addView(content_layout);

        TextView title_tv = new TextView(this);
        lparams = GView.getLLParam();
        title_tv.setLayoutParams(lparams);
        title_tv.setTextSize(GSet.getScaleFloat(BaseFragment.S2SmallTitleSize));
        title_tv.setTextColor(mDrawablePack.WhiteBGTextColor);
        title_tv.setText("復原步驟");
        content_layout.addView(title_tv);

        View v = LayoutInflater.from(this).inflate(R.layout.loading_progress, content_layout);
        recoveryDialog.TempViewGroup1 = (ViewGroup) v.findViewById(R.id.Root_LL);

        ((TextView) v.findViewById(R.id.Title_TV)).setText("請稍候..");

        LinearLayout layout = new LinearLayout(this);
        lparams = GView.getLLParam();
        layout.setLayoutParams(lparams);
        layout.setGravity(Gravity.CENTER);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setVisibility(View.GONE);
        content_layout.addView(layout);
        recoveryDialog.TempViewGroup2 = layout;

        TextView msg_tv = new TextView(this);
        lparams = GView.getLLParam();
        msg_tv.setLayoutParams(lparams);
        msg_tv.setTextSize(GSet.getScaleFloat(BaseFragment.S2SmallTitleSize));
        msg_tv.setTextColor(mDrawablePack.WhiteBGTextColor);
        msg_tv.setText("是否復原回到上次操作畫面?");
        layout.addView(msg_tv);

        LinearLayout button_layout = new LinearLayout(this);
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        button_layout.setLayoutParams(lparams);
        layout.addView(button_layout);

        Button cancel_btn = BaseFragment.getDialogButton(this, CANCEL, "回首頁", 200, 6);
        lparams = (LinearLayout.LayoutParams) cancel_btn.getLayoutParams();
        lparams.setMargins(0, 0, GSet.Margin30, 0);
        cancel_btn.setOnClickListener(recoveryDialog.BtnClickListener);
        cancel_btn.setTextSize(GSet.getScaleFloat(BaseFragment.S2SmallTitleSize));
        button_layout.addView(cancel_btn);

        Button comfirm_btn = BaseFragment.getDialogButton(this, CONFIRM, "是", 200, 6);
        lparams = (LinearLayout.LayoutParams) comfirm_btn.getLayoutParams();
        comfirm_btn.setOnClickListener(recoveryDialog.BtnClickListener);
        comfirm_btn.setTextSize(GSet.getScaleFloat(BaseFragment.S2SmallTitleSize));
        button_layout.addView(comfirm_btn);

        recoveryDialog.setDialogClickListener(new DefaultDialog01.DialogClickListener() {

            @Override
            public void onClick(Dialog dialog, View v) {
                switch (v.getId()) {
                    case CONFIRM:
                        try {
                            String log = "開始執行復原檔案 " + mRecoveryParam.getLog();
//                            ICheckLog.insertICheckLog(log, ICheckLog.TYPE_NORMAL);
//                            BaseFragment.saveOperationEventLog(mRecoveryParam.DataHM, 0, log, null, null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        startRecovery();
                        break;
                    case CANCEL:
                        try {
                            String log = "使用者操作不執行復原 " + mRecoveryParam.getLog();
//                            ICheckLog.insertICheckLog(log, ICheckLog.TYPE_NORMAL);
//                            BaseFragment.saveOperationEventLog(mRecoveryParam.DataHM, 0, log, null, null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        mRecoveryParam = null;
                        break;
                }
                dialog.dismiss();
            }
        });

        recoveryDialog.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                recoveryDialog = null;
            }
        });

        recoveryDialog.setCanceledOnTouchOutside(false);
        recoveryDialog.setCancelable(false);
        recoveryDialog.show();

        new Thread() {
            @Override
            public void run() {
                super.run();
                try {
                    while (true) {
                        Fragment f = getFragment(MainFragment.class.getName());
                        if (f != null) {
                            if (((MainFragment) f).isInitJYTools) {
                                mHandler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            if (recoveryDialog != null) {
                                                recoveryDialog.TempViewGroup1.setVisibility(View.GONE);
                                                recoveryDialog.TempViewGroup2.setVisibility(View.VISIBLE);
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    }
                                });
                                break;
                            }
                        }
                        ReaderTools.Sleep(100);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();

    }

    private void startRecovery() {
        RecoveryCore.startRecovery(mRecoveryParam, this);
    }

    private void releaseRecoveryDialog() {
        try {
            if (recoveryDialog != null) {
                recoveryDialog.dismiss();
                recoveryDialog = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public RecoveryCore.RecoveryParam mRecoveryParam;

    //初始化復原狀態
    public void initRecovery() {
        try {
            mRecoveryParam = RecoveryCore.loadRec1();
            System.out.println("initRecovery mRecoveryParam " + (mRecoveryParam != null));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //重設UI
    public void resetDrawable() {
        TimeTV.setTextColor(mDrawablePack.TimeColor);
    }

    //重設Icon
    public void resetIcon() {
        mLanguageChangeListener.OnLanguageChange(ICheckApplication.NowLanguage);
        Bitmap bmp = getLDrawable(R.drawable.main_bg);
        MainLayout
                .setBackgroundDrawable(new BitmapDrawable(getResources(), bmp));
    }

    private DSTVDisplay SubDisplay;

    //初始化雙螢幕
    private void initSubDisplay() {
        if (ICheckApplication.Param_TwoScreenMode == 1) {
            DisplayManager mDisplayManager;// 螢幕管理類
            Display[] displays;// 螢幕陣列
            mDisplayManager = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
            displays = mDisplayManager.getDisplays();
            if (displays != null
                    && (SubDisplay == null || SubDisplay.isShowing())) {
                System.out.println("display len:" + displays.length);
                if (displays.length > 1) {
                    SubDisplay = new DSTVDisplay(this, displays[1]);// displays[1]是副屏
                    SubDisplay.setOnDismissListener(DSTVDismissListener);
                    SubDisplay.show();
                }
            } else {
                System.out.println("display empty");
            }
        }
    }

    private OnDismissListener DSTVDismissListener = new OnDismissListener() {
        @Override
        public void onDismiss(DialogInterface dialog) {
            System.out.println("display dismiss");
        }
    };

    private static final int PermissionRequestCode = 10;

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        if (hasFocus)
            adjustFullscreenMode();
    }

    private void adjustFullscreenMode() {
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            getWindow()
                    .addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
            getWindow()
                    .addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }

    //檢查版本
    private void checkVersion() {
        boolean has_new_version = GPref.getPrefBool(this,
                R.string.pref_apk_version_update, false);
        if (!has_new_version) {
            System.out.println("not has_new_version");
            return;
        }
        // if (new File(MyPath.APK_TEMP_PATH).exists()) {
        // System.out.println("Activity startInstallAPK");
        // UpdateACShowService.startInstallAPK();
        // } else {
        // System.out.println("ReDLApk");
        // GPref.putBool(this, R.string.pref_apk_version_update, false);
        // UpdateACShowService.ReDLApk();
        // }
    }

    // 螢幕觸碰事件
    private OnTouchListener touchDetectListener = new OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {

            return false;
        }
    };

    //初始所有元件
    private void setComponent() {

        initLogo();

        RelativeLayout.LayoutParams rparams = null;

        MFLayout = new FrameLayout(this);
        rparams = GView.getRLParamFill();
        // rparams.addRule(RelativeLayout.ABOVE, BottomLayoutID);
        MFLayout.setLayoutParams(rparams);
        MFLayout.setId(MainFrameID);
        RootLayout.addView(MFLayout);

        mHomeIcon = getGImageIcon(HomeBtnID, R.drawable.home_normal, R.drawable.home_pressed);
        rparams = GView.getRLParam();
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                rparams.width = GSet.getMargin(150);
                rparams.height = GSet.getMargin(150);
                break;
            case KioskSys.MT_LANDSCAPE:
            default:
                rparams.width = GSet.getMargin(140);
                rparams.height = GSet.getMargin(140);
                break;
        }
        rparams.setMargins(0, GSet.Margin20, GSet.Margin20, 0);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        mHomeIcon.setLayoutParams(rparams);
        mHomeIcon.setOnClickListener(onClickListener);
//        MainLayout.addView(mHomeIcon);

        Bitmap bmp = getLDrawable(R.drawable.main_bg);
        MainLayout.setBackgroundDrawable(new BitmapDrawable(getResources(), bmp));

        ICheckApplication.addLanguageChangeListener(mLanguageChangeListener);

        TimeTV = new TextView(this);
        rparams = GView.getRLParam();
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                rparams.setMargins(GSet.Margin20, GSet.Margin20, GSet.Margin20, 0);
                break;
            case KioskSys.MT_LANDSCAPE:
                rparams.setMargins(GSet.Margin20, GSet.Margin10, GSet.Margin20, 0);
                break;
        }
        TimeTV.setLayoutParams(rparams);
        TimeTV.setTextSize(GSet.getScaleFloat(72));
        TimeTV.setTextColor(mDrawablePack.TimeColor);
        TimeTV.setText(GDate.GetTime(":").substring(0, 5));
        TimeTV.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        TimeTV.getPaint().setFakeBoldText(true);
//        RootLayout.addView(TimeTV);

        mLogo = new ImageView(this);
        rparams = GView.getRLParam();
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                rparams.setMargins(GSet.Margin20, GSet.Margin30, GSet.Margin20, 0);
                break;
            case KioskSys.MT_LANDSCAPE:
                rparams.setMargins(GSet.Margin20, GSet.Margin10, GSet.Margin20, 0);
                break;
        }
        mLogo.setLayoutParams(rparams);
        mLogo.setScaleType(ScaleType.FIT_CENTER);
        mLogo.setImageBitmap(DrawablePack.getBitmapO(this, "def_logo"));
        RootLayout.addView(mLogo);


        CopyrightTV = new TextView(this);
        rparams = GView.getRLParam();
        // rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        CopyrightTV.setLayoutParams(rparams);
        CopyrightTV.setTextColor(Color.WHITE);
        CopyrightTV.setGravity(Gravity.CENTER);
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                rparams.bottomMargin = GSet.getMargin(15);
                CopyrightTV.setTextSize(GSet.getScaleFloat(18));
                CopyrightTV.setText("SONAS \u00A9 Copyright Reserved.");
                break;
            case KioskSys.MT_LANDSCAPE:
                rparams.bottomMargin = GSet.getMargin(5);
                CopyrightTV.setTextSize(GSet.getScaleFloat(14));
                CopyrightTV.setText("SONAS \u00A9 Copyright Reserved.");
                break;
        }
        CopyrightTV.setBackgroundResource(R.drawable.menu_btn_normal);
        CopyrightTV.setShadowLayer(1, 0, 1.5f, getResources().getColor(R.color.normal_black));
//        BottomLayout.addView(CopyrightTV);

    }

    private LanguageChangeListener mLanguageChangeListener = new LanguageChangeListener() {
        @Override
        public void OnLanguageChange(int language) {
            // int lang_n = R.drawable.language_en_normal;
            // int lang_p = R.drawable.language_en_pressed;

            switch (language) {
                case ICheckApplication.LANGUAGE_ZH:
                    // lang_n = R.drawable.language_zh_normal;
                    // lang_p = R.drawable.language_zh_pressed;
                    mHomeIcon.reset(getLDrawable(R.drawable.home_normal),
                            getLDrawable(R.drawable.home_pressed));
                    break;
                case ICheckApplication.LANGUAGE_JP:
                default:
                    // lang_n = R.drawable.language_jp_normal;
                    // lang_p = R.drawable.language_jp_pressed;
                    // home_n = R.drawable.home_normal_en;
                    // home_p = R.drawable.home_pressed_en;
                    mHomeIcon.reset(getLDrawable("home_normal"),
                            getLDrawable("home_pressed"));
                    break;
            }
            // mLanguageIcon.reset(getLDrawable(lang_n), getLDrawable(lang_p));

        }
    };

    private OnClickListener onClickListener = new OnClickListener() {

        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case LanguageBtnID:
                    showLanguageTouchDetectView();
                    break;
                case LangJPBtnID:
                case LangZHBtnID:
                case LangENBtnID:
                    switch (v.getId()) {
                        case LangZHBtnID:
                            ICheckApplication.changeLanguage(ICheckApplication.LANGUAGE_ZH);
                            break;
                        case LangJPBtnID:
                            ICheckApplication.changeLanguage(ICheckApplication.LANGUAGE_JP);
                            break;
                        default:
                            ICheckApplication.changeLanguage(ICheckApplication.LANGUAGE_EN);
                            break;
                    }
                    // ShowDialog.showToastView("Lang change:" + v.getId());
                    removeLanguageTouchDetectView();
                    break;
                case HomeBtnID:
                    try {
                        if (ICheckApplication.Param_EnableHomeBtnShowTip == 1) {
                            BaseFragment fm = getNowFragment();
                            if (fm != null) {
                                if (fm.isShowBackHomeTip()) { // 顯示返回提示
                                    fm.showBackHomeTipCountDialog();
                                    return;
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    doGoHomePage();
                    break;
            }
        }
    };

    public void doGoHomePage() {
        sendOnHomeClickListener();
        clearBackStack();
    }

    public String getNowFragmentName(BaseFragment fm) {
        String name = null;
        if (fm != null) {
            name = fm.getOperationName();
            if (name == null) {
                name = getNowFragmentTag();
            }
        }
        return name;
    }

    public void setHomeIcon(boolean show) {
        try {
            //想查看為什麼會顯示時檢查是否是在執行緒裡面執行跳轉頁面
//            String tag = getNowFragmentTag();
//            System.out.println(tag + " showHomeIcon " + show+ " "+System.currentTimeMillis());
        } catch (Exception e) {
            e.printStackTrace();
        }
        mHomeIcon.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    public void setShowTimeTV(boolean show) {
        TimeTV.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    public void setShowBottomLayout(boolean show) {
        BottomLayout.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    public void setShowStandbyTime(boolean show, boolean center) {
        TimeTV.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        try {
            RelativeLayout.LayoutParams rparams = (RelativeLayout.LayoutParams) TimeTV
                    .getLayoutParams();
            if (center) {
                rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
            } else {
                if (Build.VERSION.SDK_INT >= 17) {
                    rparams.removeRule(RelativeLayout.CENTER_HORIZONTAL);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setLanguageIcon(boolean show) {
        // mLanguageIcon.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    private void initLogo() {
        RelativeLayout.LayoutParams rparam = null;

        TempBGIV = new ImageView(this);
        rparam = GView.getRLParamFill();
        TempBGIV.setLayoutParams(rparam);
        TempBGIV.setScaleType(ScaleType.FIT_XY);
        MainLayout.addView(TempBGIV);

        BottomLayout = new RelativeLayout(this);
        rparam = GView.getRLParam();
        rparam.width = -1;
        rparam.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        BottomLayout.setId(BottomLayoutID);
        BottomLayout.setLayoutParams(rparam);
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                BottomLayout.setPadding(0, GSet.Margin15, 0, GSet.Margin15);
                break;
            case KioskSys.MT_LANDSCAPE:
                BottomLayout.setPadding(0, GSet.Margin5, 0, GSet.Margin5);
                break;
        }
        MainLayout.addView(BottomLayout);

        rparam = GView.getRLParam();
        rparam.width = RelativeLayout.LayoutParams.MATCH_PARENT;
        rparam.height = RelativeLayout.LayoutParams.MATCH_PARENT;
        rparam.addRule(RelativeLayout.ABOVE, BottomLayoutID);
        RootLayout.setLayoutParams(rparam);
        MainLayout.addView(RootLayout);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SerialCoreManager.removeOnStatusChangeListener(mStatusListener);
        ICheckApplication.removeLanguageChangeListener(mLanguageChangeListener);
        mTTS.releaseTTS();
        if (SubDisplay != null)
            SubDisplay.destroy();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isFinishing()) {
            dismissUpdateSysDialog();
            unregisterReceiver();
            instance = null;
        } else {
            if (mOnMainActivityEventListener != null) {
                mOnMainActivityEventListener.onPause();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mOnMainActivityEventListener != null) {
            mOnMainActivityEventListener.onResume();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (lockBack) {
                return true;
            } else if (fm.getBackStackEntryCount() > 0) {
                popBack();
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
        // return false;
    }

    public void exitApp() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                finish();
                stopService(new Intent(MainActivity.this, GCoreService.class));
            }
        });

    }

    private boolean isUsbDialog() {
        ActivityManager mActivityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<RunningTaskInfo> rti = mActivityManager.getRunningTasks(1);
        boolean is_usb_dialog = rti.get(0).topActivity.toString().contains(
                "com.android.systemui.usb");
        // System.out.println(rti.get(0).topActivity.toString() + " "
        // + is_usb_dialog);
        return is_usb_dialog;
    }

    private boolean isInstallDialog() {
        ActivityManager mActivityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<RunningTaskInfo> list = mActivityManager.getRunningTasks(1);
        boolean result = list.get(0).topActivity.toString().contains(
                "com.android.packageinstaller.PackageInstallerActivity");
        return result;
    }

    // 切換Fragment
    public static synchronized void changeFragment12(Fragment f) {
        changeFragment(f, false, null);
    }

    public static synchronized void changeFragment(Fragment f, Class<?> mclass) {
        changeFragment(f, false, mclass.getName());
    }

    public static synchronized void backFragment(Fragment f, Class<?> mclass) {
        backFragment(f, mclass.getName(), false);
    }

    public static synchronized void popBack() {
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                int total = fm.getBackStackEntryCount();
                if (total > 0) {
                    String tag = fm.getBackStackEntryAt(total - 1).getName();
                    Fragment f = getFragment(tag);
                    if (f != null && f instanceof BaseFragment) {
                        ((BaseFragment) f).onExecuteOnPause();
                    }
//                    else if (f != null && f instanceof SettingFragment) {
//                        ((SettingFragment) f).onExecuteOnPause();
//                    } else if (f != null && f instanceof PatchNofitySettingFragment) {
//                        ((PatchNofitySettingFragment) f).onExecuteOnPause();
//                    }

                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        fm.popBackStack();
    }

    public static synchronized void clearBackStack() {
        int total = fm.getBackStackEntryCount();
        for (int i = 0; i < total; i++) {
            try {
                if (Build.VERSION.SDK_INT >= 23) {
                    if (total > 0) {
                        if (i == 0) {
                            int now = total - i - 1;
                            String tag = fm.getBackStackEntryAt(now).getName();
                            Fragment f = getFragment(tag);
                            if (f != null && f instanceof BaseFragment) {
                                ((BaseFragment) f).onExecuteOnPause();
                            }
//                            else if (f != null
//                                    && f instanceof SettingFragment) {
//                                ((SettingFragment) f).onExecuteOnPause();
//                            } else if (f != null
//                                    && f instanceof PatchNofitySettingFragment) {
//                                ((PatchNofitySettingFragment) f)
//                                        .onExecuteOnPause();
//                            }
                        }
                    }
                }
                // if (total > 0) {
                // int now = total - i - 1;
                // int pre = total - i - 1 - 1;
                // String tag = fm.getBackStackEntryAt(now).getName();
                // Fragment f = getFragment(tag);
                // if (f != null && f instanceof BaseFragment) {
                // ((BaseFragment) f).onExecuteOnPause();
                // }
                // if (pre >= 0) {
                // tag = fm.getBackStackEntryAt(pre).getName();
                // f = getFragment(tag);
                // if (f != null && f instanceof BaseFragment) {
                // ((BaseFragment) f).onExecuteOnResume();
                // }
                // } else {
                // f = getFragment(MainFragment.class.getName());
                // if (f != null) {
                // ((MainFragment) f).ExecuteOnResumeAction();
                // }
                // }
                // }
            } catch (Exception e) {
                e.printStackTrace();
            }
            fm.popBackStack();
        }
    }

    public static boolean isFragmentFront(String tag) {
        int total = fm.getBackStackEntryCount();
        if (total > 1) {
            String ftag = fm.getBackStackEntryAt(total).getName();
            if (ftag.equals(tag))
                return true;

        }
        return false;
    }

    public static Fragment getFragment(String tag) {
        return fm.findFragmentByTag(tag);
    }

    public static String getNowFragmentTag() {
        try {
            int total = fm.getBackStackEntryCount();
            // System.out.println(total);
            if (total > 0) {
                String ftag = fm.getBackStackEntryAt(total - 1).getName();
                return ftag;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static synchronized boolean backToFragment1(String tag) {

        int total = fm.getBackStackEntryCount();
        int count = total - 1;
        while (true) {
            // System.out.println("run:" + count);
            if (count >= 0) {
                String ftag = fm.getBackStackEntryAt(count).getName();

                if (ftag != null) {
                    if (tag.equals("NULL")) {
                        // if (ftag.equals(TAG_AMBULANCE_CASE_FRAGMENT)) {
                        // return false;
                        // } else if (ftag
                        // .equals(TAG_VIEW_AMBULANCE_CASE_FRAGMENT)) {
                        // return true;
                        // }
                    } else if (ftag.equals(tag)) {
                        return true;
                    }
                } else {
                    fm.popBackStack();
                }
                // System.out.println("backToFragment:"
                // + (ftag == null ? "" : ftag));
            }

            count--;

            if (count < 0) {
                break;
            }
            // fm.popBackStack();
        }

        return false;
    }

    // 初始化Fragment(FragmentActivity中呼叫)
    public static synchronized void initFragment(Fragment f) {
        changeFragment(f, true, null, true);
    }

    public static synchronized void initFragment(Fragment f, String tag) {
        changeFragment(f, true, tag, true);
    }

    private static void changeFragment(Fragment f, boolean init, String tag) {
        changeFragment(f, init, tag, true);
    }

    private static void backFragment(Fragment f, String tag, boolean init) {
        changeFragment(f, init, tag, false);
    }

    @SuppressLint("ResourceType")
    private static void changeFragment(Fragment f, boolean init, String tag, boolean next) {
        FragmentTransaction ft = fm.beginTransaction();
//        if (ICheckApplication.Param_DisableFragmentTransaction == 0) {
//            if (next) {
//                ft.setCustomAnimations(R.anim.enter_from_right,
//                        R.anim.exit_to_left, R.anim.enter_from_left,
//                        R.anim.exit_to_right);
//            } else {
//                ft.setCustomAnimations(R.anim.enter_from_left,
//                        R.anim.exit_to_right, R.anim.enter_from_right,
//                        R.anim.exit_to_left);
//            }
//        }

        ft.replace(MainFrameID, f, tag);
        if (!init)
            ft.addToBackStack(tag);
        // ft.commit();
        ft.commitAllowingStateLoss();
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                if (!tag.equals(MainFragment.class.getName())) {
                    int total = fm.getBackStackEntryCount();
                    if (total == 0) {
//                        System.out.println("MF changeFragment " + tag + " onExecuteOnPause total 0");
                        f = getFragment(MainFragment.class.getName());
                        if (f != null) {
                            ((MainFragment) f).onExecuteOnPause();
                        }
                    } else {
//                        System.out.println("MF changeFragment " + tag + " onExecuteOnPause total " + total);
                        int now = total - 1;
                        tag = fm.getBackStackEntryAt(now).getName();
                        f = getFragment(tag);
                        if (f != null && f instanceof BaseFragment) {
                            ((BaseFragment) f).onExecuteOnPause();
                        }
//                        else if (f != null && f instanceof SettingFragment) {
//                            ((SettingFragment) f).onExecuteOnPause();
//                        } else if (f != null
//                                && f instanceof PatchNofitySettingFragment) {
//                            ((PatchNofitySettingFragment) f).onExecuteOnPause();
//                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ShowChangeReceiver mShowChangeReceiver;

    public static boolean CheckAction(Intent intent, int v) {
        return intent.getAction().equals(ViewAction.AQ(v));
    }

    private IOTSyncViewReceiver mIOTSyncViewReceiver;

    public boolean EnableIOTSyncView = false;

    // IOT畫面同步
    private class IOTSyncViewReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                JSONObject c = new JSONObject(intent.getStringExtra(MQTTSys.DATA));
                int sync = c.getInt(MQTTSys.SYNC);
                switch (sync) {
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void addFragmentOperationNo(BaseFragment fm) {
        fm.ExtraParamHM.put(SysParam.OperationMerchantNo, ICheckApplication.getMerchantTradeNo());
        fm.ExtraParamHM.put(SysParam.OperationNo, 0);
        fm.ExtraParamHM.put(SysParam.IOTSyncView, 1);
    }

    // 舊iKMS畫面同步
    private class ShowChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                if (intent.getAction().equals(ViewAction.ACTION_KIOSK_S3_CHECK_VERSION)) {
                    new Thread() {
                        @Override
                        public void run() {
                            super.run();
                            dlKioskAPK();
                        }
                    }.start();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public String getNowFragmentName() {
        try {
            if (fm.getBackStackEntryCount() == 0) {
                return null;
            }
            String tag = fm
                    .getBackStackEntryAt(fm.getBackStackEntryCount() - 1)
                    .getName();
            if (tag != null) {
                tag = tag.substring(tag.indexOf(".") + 1);
            }
            return tag;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseFragment getNowFragment() {
        try {
            if (fm.getBackStackEntryCount() == 0) {
                return null;
            }
            String tag = fm
                    .getBackStackEntryAt(fm.getBackStackEntryCount() - 1)
                    .getName();
            if (tag == null) {
                return null;
            }
            return (BaseFragment) fm.findFragmentByTag(tag);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * GCM監聽註冊
     */
    private void registerReceiver() {
        mShowChangeReceiver = new ShowChangeReceiver();
        IntentFilter filter = new IntentFilter();
        for (int i = 100; i < 200; i++) {
            filter.addAction(ViewAction.AQ(i));
        }
        for (int i = 201; i < 220; i++) {
            filter.addAction(ViewAction.AQ(i));
        }
        for (int i = 300; i < 310; i++) {
            filter.addAction(ViewAction.AQ(i));
        }
        for (int i = 400; i < 401; i++) {
            filter.addAction(ViewAction.AQ(i));
        }
        // filter.addAction(ViewAction.ACTION_SHOW_HOME);
        // filter.addAction(ViewAction.ACTION_SHOW_NO_RESV);
        // filter.addAction(ViewAction.ACTION_SHOW_SHOW_ROOM_TYPE);
        // filter.addAction(ViewAction.ACTION_SHOW_BOOKING_DETAIL);
        // filter.addAction(ViewAction.ACTION_SHOW_CHOICE_PAYMENT);
        // filter.addAction(ViewAction.ACTION_SHOW_ORDER_INFORMATION);
        // filter.addAction(ViewAction.ACTION_SHOW_CHOICE_SCAN_TYPE);
        // filter.addAction(ViewAction.ACTION_SHOW_RESV);
        // filter.addAction(ViewAction.ACTION_SHOW_SCAN_QRCODE);
        // filter.addAction(ViewAction.ACTION_SHOW_PATCH_SCAN);
        // filter.addAction(ViewAction.ACTION_SHOW_CHECK_OUT);
        // filter.addAction(ViewAction.ACTION_SHOW_PHONE_POINT);
        // filter.addAction(ViewAction.ACTION_SHOW_INPUT_PHONE_POINT);
        // filter.addAction(ViewAction.ACTION_SHOW_MORNING_CALL);
        // filter.addAction(ViewAction.ACTION_SHOW_INPUT_MORNING_CALL);
        // filter.addAction(ViewAction.ACTION_GO_BACK);
        // filter.addAction(ViewAction.ACTION_CONFIRM_BOOKING_DETAIL);
        // filter.addAction(ViewAction.ACTION_CONFIRM_ORDER_INFORMATION);
        // filter.addAction(ViewAction.ACTION_SCAN_CAPTURE);
        // filter.addAction(ViewAction.ACTION_CONFIRM_RESV);
        // filter.addAction(ViewAction.ACTION_CONFIRM_AGREE_PHONE_POINT);
        // filter.addAction(ViewAction.ACTION_CONFIRM_INPUT_PHONE_POINT);
        // filter.addAction(ViewAction.ACTION_CONFIRM_INPUT_MORNING_CALL);
        // filter.addAction(ViewAction.ACTION_PRINT_CARD);
        //
        filter.addAction(ViewAction.ACTION_PRINT_INVOICE);
        filter.addAction(ViewAction.ACTION_PRINT_ROOM_RECEIPT);
        filter.addAction(ViewAction.ACTION_PRINT_EDC_RECEIPT);
        filter.addAction(ViewAction.ACTION_PRINT_PRODUCT_COUPON);
        filter.addAction(ViewAction.ACTION_PRINT_CARD_FROM_BOX);
        filter.addAction(ViewAction.ACTION_MOBILE_KEY_VERIFY);
        filter.addAction(ViewAction.ACTION_WEB_QRCODE_PAYMENT_VERIFY);
        filter.addAction(ViewAction.ACTION_WEB_QRCODE_PAYMENT_VERIFY_FAIL);
        filter.addAction(ViewAction.ACTION_KIOSK_DSTV_CHANGE);
        filter.addAction(ViewAction.ACTION_WEB_HEALTH_CERTIFICATE_VERIFY);
        filter.addAction(ViewAction.ACTION_PROTEL_CHECKOUT_VERIFY);
        filter.addAction(ViewAction.ACTION_PROTEL_RV_QUERY_VERIFY);
        filter.addAction(ViewAction.ACTION_PROTEL_FOLIO_QUERY_VERIFY);
        filter.addAction(ViewAction.ACTION_PROTEL_CHECKIN_VERIFY);
        filter.addAction(ViewAction.ACTION_KIOSK_TICKET_CALL);
        filter.addAction(ViewAction.ACTION_KIOSK_TICKET_UPDATE);
        filter.addAction(ViewAction.ACTION_KIOSK_S3_CHECK_VERSION);
        filter.addAction(ViewAction.ACTION_PROTEL_WALKIN_QUERY_VERIFY);
        filter.addAction(ViewAction.ACTION_PROTEL_CREATE_WI_PROFILE_VERIFY);
        filter.addAction(ViewAction.ACTION_PROTEL_CREATE_WI_BOOKING_VERIFY);
        filter.addAction(ViewAction.ACTION_PROTEL_WI_ASSIGN_ROOM_VERIFY);
        registerReceiver(mShowChangeReceiver, filter);

        mIOTSyncViewReceiver = new IOTSyncViewReceiver();
        filter = new IntentFilter();
        filter.addAction(ViewAction.ACTION_SHOW_IOT);
        registerReceiver(mIOTSyncViewReceiver, filter);

        mTimeChangeReceiver = new TimeChangeReceiver();
        filter = new IntentFilter();
        filter.addAction("android.intent.action.TIME_TICK");
        registerReceiver(mTimeChangeReceiver, filter);
    }

    private TimeChangeReceiver mTimeChangeReceiver;

    private class TimeChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            // System.out.println("time change");
            TimeTV.setText(GDate.GetTime(":").substring(0, 5));
            try {
                switch (intent.getAction()) {
                    case Intent.ACTION_TIME_TICK:
                        try {
                            int mins = GTime.getMins();
                            if (mins >= ICheckApplication.Param_CloseDateTimeMins) {
                                String d = GDate.GetDateString("-");
                                if (ICheckApplication.Param_NowCloseDate == null || !ICheckApplication.Param_NowCloseDate.equals(d)) {
                                    ICheckApplication.Param_NowCloseDate = d;
                                    JSONObject jobj = PatchManager.packCashStock();
                                    jobj.put("CloseDate", d);
                                    AWSIotPublishLog obj = new AWSIotPublishLog();
                                    obj.Topic = AwsIotMqttService.getKioskCashDailyStockTopic();
                                    obj.JSONObj = jobj;
                                    AwsIotMqttService.addPushLog(obj);
                                    initActivity.saveSysParamStr(SysParam.SYS_PARAM_NOW_CLOSE_DATE, d);
                                }
                            }


                            Date d = new Date();
                            if (d.getHours() == 0 && d.getMinutes() == 0) {
                                String d_str = GDate.DateConvertToString(d, "-");
//                                TicketParam o = ICheckApplication.getMainDB().getTicketParamByDate(d_str);
//                                if (o == null) {
//                                    o = TicketParam.newTicket(d_str);
//                                }
//                                if (SubDisplay != null) {
//                                    SubDisplay.setTicket(o, false, true);
//                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void unregisterReceiver() {
        try {
            unregisterReceiver(mShowChangeReceiver);
        } catch (Exception e) {
        }
        try {
            unregisterReceiver(mIOTSyncViewReceiver);
        } catch (Exception e) {
        }
        try {
            unregisterReceiver(mTimeChangeReceiver);
        } catch (Exception e) {
        }
    }

    public static void hideSoftKeyboard() {
        if (instance != null) {
            // View v = instance.getCurrentFocus();
            // if (v != null)
            GTools.hideSoftKeyboard(instance, instance.MainLayout);
            // if (v != null && v instanceof EditText) {
            // GTools.hideSoftKeyboard(instance, (EditText) v);
            // }
        }
    }

    /**
     * 設備狀態
     */
    private OnStatusChangeListener mStatusListener = new OnStatusChangeListener() {
        @Override
        public void onStatusChange(int device, KioskDeviceStatus obj) {

        }
    };

    public Bitmap getLDrawable(int drawable) {
        return DrawablePack.getBitmap(this, drawable);
    }

    public Bitmap getLDrawable(String drawable) {
        String custom_name = null;
        if (ICheckApplication.NowLanguage > 4) {
            custom_name = getCustomLangName();
        }
        return DrawablePack.getBitmap(this, drawable, custom_name);
    }

    public String getCustomLangName() {
        String custom_name = null;
        try {
//            for (KioskCustomLanguage o : mStringPack.ExtraLanguageList) {
//                if (o.ID == ICheckApplication.NowLanguage) {
//                    custom_name = o.Lang;
//                    break;
//                }
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (custom_name == null) {
            custom_name = "en";
        }
        return custom_name;
    }

    /**
     * Language
     */
    private void initLanguageBtn() {
        // RelativeLayout.LayoutParams rparams = null;
        // LinearLayout.LayoutParams lparams = null;
        //
        // LanguageLayout = new LinearLayout(this);
        // rparams = GView.getRLParam();
        // rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        // rparams.bottomMargin = GSet.getMargin(160);
        // LanguageLayout.setLayoutParams(rparams);
        // LanguageLayout.setOrientation(LinearLayout.VERTICAL);
        //
        // LangJP_IV = getLanguageBtn(LangJPBtnID,
        // R.drawable.language_jp_normal1,
        // R.drawable.language_jp_pressed1);
        // LanguageLayout.addView(LangJP_IV);
        //
        // LangZH_IV = getLanguageBtn(LangZHBtnID,
        // R.drawable.language_zh_normal1,
        // R.drawable.language_zh_pressed1);
        // LanguageLayout.addView(LangZH_IV);
        //
        // LangEN_IV = getLanguageBtn(LangENBtnID,
        // R.drawable.language_en_normal1,
        // R.drawable.language_en_pressed1);
        // LanguageLayout.addView(LangEN_IV);

    }

    private GImageIcon getGImageIcon(int id, int n_resId, int p_resId) {
        RelativeLayout.LayoutParams rparams = null;
        GImageIcon btn = new GImageIcon(this, getLDrawable(n_resId), getLDrawable(p_resId));
        rparams = GView.getRLParam();
        btn.setId(id);
        btn.setLayoutParams(rparams);
        btn.setScaleType(ScaleType.FIT_XY);
        btn.getTextView().setTextSize(GSet.getScaleFloat(64));
        btn.getTextView().setTextColor(Color.BLACK);
        btn.getTextView().setShadowLayer(1f, 2, 2, Color.LTGRAY);
        return btn;
    }

    private GImageIcon getLanguageBtn(int id, int n_id, int p_id) {
        GImageIcon iv = getGImageIcon(id, n_id, p_id);
        iv.setUsePressedReplaceDis(false);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.width = GSet.getMargin(140);
        lparams.height = GSet.getMargin(140);
        lparams.setMargins(GSet.Margin10, 0, 0, GSet.Margin5);
        iv.setLayoutParams(lparams);
        iv.setOnClickListener(onClickListener);
        return iv;
    }

    private OnTouchListener languageDetectListener = new OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                removeLanguageTouchDetectView();
            }
            return true;
        }
    };

    public void showLanguageTouchDetectView() {
        try {
            // if (LanguageMaskView == null) {
            // return;
            // }
            //
            // if (LanguageMaskView.getParent() != null) {
            // return;
            // }
            //
            // List<GImageIcon> list = new ArrayList<GImageIcon>();
            // list.add(LangEN_IV);
            // list.add(LangZH_IV);
            // list.add(LangJP_IV);
            // for (GImageIcon gi : list) {
            // gi.setVisibility(View.VISIBLE);
            // }
            // try {
            // switch (ICheckApplication.NowLanguage) {
            // case ICheckApplication.LANGUAGE_ZH:
            // LangZH_IV.setVisibility(View.GONE);
            // list.remove(LangZH_IV);
            // break;
            // case ICheckApplication.LANGUAGE_JP:
            // LangJP_IV.setVisibility(View.GONE);
            // list.remove(LangJP_IV);
            // break;
            // case ICheckApplication.LANGUAGE_EN:
            // LangEN_IV.setVisibility(View.GONE);
            // list.remove(LangEN_IV);
            // break;
            // }
            // } catch (Exception e) {
            // e.printStackTrace();
            // }
            //
            // changeAllLangBtn(true);
            //
            // MainLayout.addView(LanguageMaskView);
            //
            // for (int i = 0; i < list.size(); i++) {
            // startLangBtnMenu(list.get(i), GSet.getMargin(60) * (i + 1));
            // }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startLangBtnMenu(View view, int y) {
        PropertyValuesHolder pvhTrans = PropertyValuesHolder.ofFloat(
                View.TRANSLATION_Y, y, 0);
        PropertyValuesHolder pvhA = PropertyValuesHolder.ofFloat(View.ALPHA,
                0.3f, 1);
        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(view,
                pvhTrans, pvhA);
        animator.setDuration(100);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
    }

    private void endLangBtnMenu(View view, int y) {
        PropertyValuesHolder pvhTrans = PropertyValuesHolder.ofFloat(
                View.TRANSLATION_Y, 0, y);
        PropertyValuesHolder pvhA = PropertyValuesHolder.ofFloat(View.ALPHA, 1,
                0.3f);
        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(view,
                pvhTrans, pvhA);
        animator.setDuration(100);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
    }

    private void changeAllLangBtn(boolean enable) {
        // LangEN_IV.setEnabled(enable);
        // LangZH_IV.setEnabled(enable);
        // LangJP_IV.setEnabled(enable);
    }

    public void removeLanguageTouchDetectView() {
        try {
            // if (LanguageMaskView.getParent() == null) {
            // return;
            // }
            // changeAllLangBtn(false);
            // try {
            // List<GImageIcon> list = new ArrayList<GImageIcon>();
            // list.add(LangEN_IV);
            // list.add(LangZH_IV);
            // list.add(LangJP_IV);
            // int idx = 0;
            // for (int i = 0; i < list.size(); i++) {
            // if (list.get(i).getVisibility() != View.GONE) {
            // endLangBtnMenu(list.get(i), GSet.getMargin(60)
            // * (idx + 1));
            // idx++;
            // }
            // }
            // } catch (Exception e) {
            // e.printStackTrace();
            // }
            // mHandler.postDelayed(new Runnable() {
            // @Override
            // public void run() {
            // try {
            // GView.removeFormParent(LanguageMaskView);
            // } catch (Exception e) {
            // e.printStackTrace();
            // }
            // }
            // }, 100);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getLString(String key) {
        String str = null;
        try {
            str = instance.mStringPack.getString(key);
            if (str == null) {
                Class[] c = null;
                Method m = LangPack.class.getDeclaredMethod(key, c);
                m.setAccessible(true);
                str = m.invoke(null, null).toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }

    /***/
    public List<OnGCMMessageListener> mGCMMessageList = new ArrayList<OnGCMMessageListener>();
    private static Lock gcm_msg_lock = new ReentrantLock();

    public void setOnGCMMessageListener(OnGCMMessageListener listener) {
        try {
            gcm_msg_lock.lock();
            if (!mGCMMessageList.contains(listener)) {
                mGCMMessageList.add(listener);
            }
        } catch (Exception e) {
        } finally {
            gcm_msg_lock.unlock();
        }
    }

    public void removeOnGCMMessageListener(OnGCMMessageListener listener) {
        try {
            gcm_msg_lock.lock();
            if (mGCMMessageList.contains(listener)) {
                mGCMMessageList.remove(listener);
            }
        } catch (Exception e) {
        } finally {
            gcm_msg_lock.unlock();
        }
    }

    public void sendOnGCMMessage(Context context, Intent intent) {
        try {
            gcm_msg_lock.lock();
            for (OnGCMMessageListener lis : mGCMMessageList) {
                lis.onReceive(context, intent);
            }

        } catch (Exception e) {
        } finally {
            gcm_msg_lock.unlock();
        }
    }

    // OnHomeClickListener
    private static List<OnHomeClickListener> mOnHomeClickListenerList = new ArrayList<OnHomeClickListener>();
    private static Lock hc_lock = new ReentrantLock();

    public static void setOnHomeClickListener(OnHomeClickListener listener) {
        try {
            hc_lock.lock();
            if (!mOnHomeClickListenerList.contains(listener)) {
                mOnHomeClickListenerList.add(listener);
            }
        } catch (Exception e) {
        } finally {
            hc_lock.unlock();
        }
    }

    public static void removeOnHomeClickListener(OnHomeClickListener listener) {
        try {
            hc_lock.lock();
            if (mOnHomeClickListenerList.contains(listener)) {
                mOnHomeClickListenerList.remove(listener);
            }
        } catch (Exception e) {
        } finally {
            hc_lock.unlock();
        }
    }

    public static void sendOnHomeClickListener() {
        try {
            hc_lock.lock();
            for (OnHomeClickListener lis : mOnHomeClickListenerList) {
                lis.onHomeClick();
            }
        } catch (Exception e) {
        } finally {
            hc_lock.unlock();
        }
    }

    //更新Dialog
    private static Lock update_dialog_lock = new ReentrantLock();
    private DefaultDialog01 UpdateSysDialog;
    private TextView UpdateTV;
    private TextView ProgressTV;

    private void showUpdateSysDialog() {
        try {
            update_dialog_lock.lock();
            if (UpdateSysDialog != null) {
                return;
            }
            UpdateSysDialog = new DefaultDialog01(this);
            UpdateSysDialog.setOriginSize(GSet.getMargin(600), -2);
            UpdateSysDialog.MainLayout
                    .setBackgroundResource(R.drawable.progress_dialog_bg);
            UpdateSysDialog.MainLayout.setPadding(GSet.Margin50,
                    GSet.Margin50, GSet.Margin50, GSet.Margin50);
            View v = LayoutInflater.from(this).inflate(R.layout.dialog_loading,
                    UpdateSysDialog.MainLayout);
            TextView tv = (TextView) v.findViewById(R.id.LoadingMsg_TV);
            tv.setSingleLine(false);
            tv.setTextSize(DefFragment.S2SmallTitleSize);
            tv.setTextColor(Color.BLACK);
            tv.setText("檢查版本中" + "\n" + "Check Version.");
            UpdateTV = tv;

            tv = (TextView) v.findViewById(R.id.ProgressMsg_TV);
            tv.setSingleLine(false);
            tv.setTextSize(DefFragment.S2SmallTitleSize);
            tv.setTextColor(Color.BLACK);
            tv.setVisibility(View.VISIBLE);
            ProgressTV = tv;

            UpdateSysDialog.setCanceledOnTouchOutside(false);
            UpdateSysDialog.setCancelable(false);
            UpdateSysDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            update_dialog_lock.unlock();
        }
    }

    private void dismissUpdateSysDialog() {
        try {
            update_dialog_lock.lock();
            if (UpdateSysDialog != null) {
                UpdateSysDialog.dismiss();
                UpdateSysDialog = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            update_dialog_lock.unlock();
        }
    }

    // IOT下載APK路徑
    public static final String getIOTAPKPath() {
        switch (ICheckApplication.Param_ServerType) {
            default:
                if (MySQL.isTest) {
                    return "shopee_test/"; //測試環境連payment
                } else {
                    return "shopee/";
                }
        }
    }

    //版本更新
    public void dlKioskAPK() {
        GCMBoxManager.S3DLListener ver_lis = new GCMBoxManager.S3DLListener() {
            @Override
            public void onSuccess(File dl_file) {
                try {
                    Log.e("MyAmplifyApp", "MyAmplifyApp on success");
                    StringBuilder sb = GFile.loadTxt(dl_file.getPath());
                    JSONObject jobj = new JSONObject(sb.toString());
                    int version = jobj.getInt("version");
                    String new_version_str = jobj.getString("version_str");
                    if (version > SysParam.NOW_APP_VERSION) {
                        try {
                            JSONObject d_jobj = new JSONObject();
                            d_jobj.put(MQTTSys.RES, 1);
                            addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_CHECK_VERSION, d_jobj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        BaseFragment.saveICheckLog("發現新版本:" + new_version_str + "(" + version + "),"
                                + "目前版本:" + SysParam.NOW_APP_VERSION_NAME + "(" + SysParam.NOW_APP_VERSION + ")");

                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    if (UpdateTV != null) {
                                        UpdateTV.setText("發現新版本:" + new_version_str + "(" + version + ")" + "\n"
                                                + "New Version:" + new_version_str + "(" + version + ")" + "\n"
                                                + "下載中..." + "\n"
                                                + "Downloading...");
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        new Thread() {
                            @Override
                            public void run() {
                                super.run();
                                GCMBoxManager.dlIOT("SONASShopeePaymentMachine.apk", getIOTAPKPath(), dlAPK_lis);
                            }
                        }.start();
                    } else {
                        try {
                            JSONObject d_jobj = new JSONObject();
                            d_jobj.put(MQTTSys.RES, 0);
                            addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_CHECK_VERSION, d_jobj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        BaseFragment.saveICheckLog("無新版本:" + new_version_str + "(" + version + "),"
                                + "目前版本:" + SysParam.NOW_APP_VERSION_NAME + "(" + SysParam.NOW_APP_VERSION + ")");
                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                dismissUpdateSysDialog();
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Exception e) {
                try {
                    JSONObject d_jobj = new JSONObject();
                    d_jobj.put(MQTTSys.RES, -1);
                    addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_CHECK_VERSION, d_jobj);
                } catch (Exception e2) {
                    e.printStackTrace();
                }
                try {
                    Log.e("MyAmplifyApp", "MyAmplifyApp on fail");
                    BaseFragment.saveICheckLog("檢查版本失敗:" + e.getMessage());
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            dismissUpdateSysDialog();
                        }
                    });
                } catch (Exception e2) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onProgress(double p) {

            }
        };
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                showUpdateSysDialog();
            }
        });
        GCMBoxManager.dlIOT("version.txt", getIOTAPKPath(), ver_lis);
    }

    private int ProgressPosition = 0;

    private GCMBoxManager.S3DLListener dlAPK_lis = new GCMBoxManager.S3DLListener() {
        @Override
        public void onSuccess(File dl_file) {
            try {
                JSONObject d_jobj = new JSONObject();
                d_jobj.put(MQTTSys.PROGRESS, 100);
                addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_PROGRESS, d_jobj);
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                BaseFragment.saveICheckLog("下載完畢準備更新版本");
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            showSystemUpdate(dl_file.getPath().toString());
                            dismissUpdateSysDialog();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onFailure(Exception e) {
            try {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        dismissUpdateSysDialog();
                    }
                });
                BaseFragment.saveICheckLog("下載更新版本失敗:" + e.getMessage());
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }

        @Override
        public void onProgress(double p) {
            try {
                String p_str = ((((int) (p * 10000))) / 100f) + "";
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (ProgressTV != null) {
                                ProgressTV.setText(p_str + "%");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
                if (p < 1 && ProgressPosition > 10) {
                    ProgressPosition = 0;
                    JSONObject d_jobj = new JSONObject();
                    d_jobj.put(MQTTSys.PROGRESS, p_str);
                    addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_PROGRESS, d_jobj);
                } else {
                    ProgressPosition++;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    };

    // MQTT推送版本更新
    public void addPublishUpdateVersion(int step, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.STEP, step);
            addPublishLog(MQTTSys.STAT_UPDATE_KIOSK_VERSION, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送上傳IOT參數檔
    public static void addPublishUploadConfig(int res, String token, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.RES, res);
            if (token != null)
                d_jobj.put(MQTTSys.TOKEN, token);
            addPublishLog(MQTTSys.STAT_UPLOAD_KIOSK_CONFIG, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送下載IOT參數檔
    public static void addPublishDLConfig(int res, String token, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.RES, res);
            if (token != null)
                d_jobj.put(MQTTSys.TOKEN, token);
            addPublishLog(MQTTSys.STAT_DL_KIOSK_CONFIG, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送下載UI XML
    public static void addPublishDLUIXML(int res, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.RES, res);
            addPublishLog(MQTTSys.STAT_DL_KIOSK_UI_XML, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送下載UI Icon
    public static void addPublishDLUIIconProgress(int step, int total, int r_s, int r_f, int p, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.PROGRESS, GTools.divideDouble(p, (double) total));
            d_jobj.put(MQTTSys.TOTAL, total);
            d_jobj.put(MQTTSys.NOW_P, p);
            d_jobj.put(MQTTSys.R_SUCCESS, r_s);
            d_jobj.put(MQTTSys.R_FAIL, r_f);
            d_jobj.put(MQTTSys.STEP, step);
            addPublishLog(MQTTSys.STAT_DL_KIOSK_UI_ICON, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送下載DSTV
    public static void addPublishDLDSTVProgress(int step, int total, int r_s, int r_f, int p, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.PROGRESS, GTools.divideDouble(p, (double) total));
            d_jobj.put(MQTTSys.TOTAL, total);
            d_jobj.put(MQTTSys.NOW_P, p);
            d_jobj.put(MQTTSys.R_SUCCESS, r_s);
            d_jobj.put(MQTTSys.R_FAIL, r_f);
            d_jobj.put(MQTTSys.STEP, step);
            addPublishLog(MQTTSys.STAT_DL_KIOSK_DSTV, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送上傳UI XML
    public static void addPublishUploadUIXML(int res, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.RES, res);
            addPublishLog(MQTTSys.STAT_UPLOAD_KIOSK_UI_XML, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送上傳UI Icon
    public static void addPublishUploadUIIconProgress(int step, int total, int r_s, int r_f, int p, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.PROGRESS, GTools.divideDouble(p, (double) total));
            d_jobj.put(MQTTSys.TOTAL, total);
            d_jobj.put(MQTTSys.NOW_P, p);
            d_jobj.put(MQTTSys.R_SUCCESS, r_s);
            d_jobj.put(MQTTSys.R_FAIL, r_f);
            d_jobj.put(MQTTSys.STEP, step);
            addPublishLog(MQTTSys.STAT_UPLOAD_KIOSK_UI_ICON, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送上傳DSTV XML
    public static void addPublishUploadDSTVXML(int step, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.STEP, step);
            addPublishLog(MQTTSys.STAT_UPLOAD_KIOSK_DSTV, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MQTT推送上傳DSTV
    public static void addPublishUploadDSTVProgress(int step, int total, int r_s, int r_f, int p, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.PROGRESS, GTools.divideDouble(p, (double) total));
            d_jobj.put(MQTTSys.TOTAL, total);
            d_jobj.put(MQTTSys.NOW_P, p);
            d_jobj.put(MQTTSys.R_SUCCESS, r_s);
            d_jobj.put(MQTTSys.R_FAIL, r_f);
            d_jobj.put(MQTTSys.STEP, step);
            addPublishLog(MQTTSys.STAT_UPLOAD_KIOSK_DSTV, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addPublishRemoteCmdRes(int res, int action, JSONObject d_jobj) {
        try {
            if (d_jobj == null)
                d_jobj = new JSONObject();
            d_jobj.put(MQTTSys.RES, res);
            d_jobj.put(MQTTSys.ACTION, action);
            addPublishLog(MQTTSys.STAT_KIOSK_REMOTE_CMD_RES, d_jobj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addPublishLog(int stat, JSONObject d_jobj) {
        try {
//            JSONObject jobj = new JSONObject();
////            if (d_jobj == null)
////                d_jobj = new JSONObject();
//////            d_jobj.put(MQTTSys.STEP, step);
////            jobj.put(MQTTSys.STAT, stat);
////            jobj.put(MQTTSys.MCODE, ICheckApplication.Param_MachineCode);
////            jobj.put(MQTTSys.DATA, d_jobj);
////            AWSIotPublishLog o = new AWSIotPublishLog();
////            o.ExtendStr2 = jobj.toString();
////            AwsIotMqttService.addPushLog(o);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showSystemUpdate(String path) {
        try {
            addPublishUpdateVersion(MQTTSys.STAT_STEP_UPDATE_INSTALL, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        GPref.putInt(this, R.string.pref_is_update_version, 1);
        Intent activityIntent = new Intent();
        activityIntent.setAction("sonas.kiosk.system.update");//自訂的 action name
        Bundle bundle = new Bundle();
//        bundle.putString("APKPath", MyPath.getUpdate("app-debug.apk"));
        bundle.putString("APKPath", path);
        bundle.putString("ActName", "sonas.griever.shopee.amain/.initActivity");
        activityIntent.putExtras(bundle);
        startActivity(activityIntent);
    }

    //
    public interface OnMainActivityEventListener {
        public void onPause();

        public void onResume();
    }

    private OnMainActivityEventListener mOnMainActivityEventListener;

    public void setOnMainActivityEventListener(OnMainActivityEventListener lis) {
        mOnMainActivityEventListener = lis;
    }

    public void removeOnMainActivityEventListener() {
        mOnMainActivityEventListener = null;
    }


}
