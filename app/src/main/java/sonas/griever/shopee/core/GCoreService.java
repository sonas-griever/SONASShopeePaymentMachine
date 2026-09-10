package sonas.griever.shopee.core;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.WindowManager;
import android.widget.RelativeLayout;

import java.io.File;

import griever.app.cview.GImage;
import griever.app.tools.GBitmap;
import griever.app.tools.GPref;
import griever.app.tools.GView;
import sonas.griever.ds.obj.BlockParam;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sql.ACDB;
import sonas.griever.shopee.sql.ActionDB;
import sonas.griever.shopee.sql.DSDB;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.SysParam;

public class GCoreService extends Service {

    public static final int CAMERA_NO = 0;

    // public static final String GCM_SERVER = "192.168.1.30";
    // public static final String GCM_SERVER = "www.itwbooking.com";
    // public static final String GCM_SERVER = "210.61.8.175";

    private RelativeLayout HomeView;

    private static GCoreService instance;

    public static boolean isReady() {
        return instance != null;
    }

    public static GCoreService instance() {
        return instance;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void initDSDB() {
        DSDB dsdb = new DSDB(this);
        dsdb.init();
        clearFile(dsdb, MyPath.VideoDirectory, BlockParam.TYPE_VIDEO);
        clearFile(dsdb, MyPath.ImageDirectory, BlockParam.TYPE_IMAGE);
        clearFile(dsdb, MyPath.PPTDirectory, BlockParam.TYPE_PPT);
    }

    private void initACDB() {
        ACDB acdb = new ACDB(this);
        acdb.init();
    }

    public static void clearFile(DSDB db, String path, int type) {
        File dir = new File(path);
        if (dir.exists()) {
            File[] flist = dir.listFiles();
            if (flist != null) {
                for (File file : flist) {
                    String fname = file.getName();
                    boolean exist = false;
                    switch (type) {
                        case BlockParam.TYPE_VIDEO:
                            exist = db.isVideoExist(fname);
                            break;
                        case BlockParam.TYPE_IMAGE:
                            exist = db.isImageExist(fname);
                            break;
                        case BlockParam.TYPE_PPT:
                            exist = db.isPPTExist(fname);
                            break;
                    }
                    if (!exist) {
                        file.delete();
                    }
                }
            }

        }
    }

    @Override
    public void onCreate() {
        super.onCreate();

        initACDB();
        initDSDB();
        checkVersion();
        setNotiication();

        SerialCoreManager.create(this);
        ReceiveSocketService.create();
        GCMBoxManager.create(this);
        HttpJSONManager.create(this);
        AwsIotMqttService.create(this);
        CheckIPConfigService.create();
        AutoCleanExDataService.create();
        UploadIOTDataService.create(this);
        HeartbeatIOTService.create();
        initHomeView();
        ActionDB actionDB = new ActionDB(this);
        actionDB.init();

        instance = this;

    }

    private void checkVersion() {
        int version = GPref.getPrefInt(this, R.string.pref_now_version, 0);
        if (version == 0) {
            GPref.putInt(this, R.string.pref_now_version,
                    SysParam.NOW_APP_VERSION);
        } else if (version != SysParam.NOW_APP_VERSION) {
            switch (version) {
                case 1:// 資料庫更新
                    break;
                case 2:// 資料庫更新
                    break;
            }
            GPref.putInt(this, R.string.pref_now_version,
                    SysParam.NOW_APP_VERSION);
        }
    }

    public void showInitActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    public void initHomeView() {
        WindowManager.LayoutParams wmParams = new WindowManager.LayoutParams();
        RelativeLayout.LayoutParams rparam = null;
        HomeView = new RelativeLayout(this);
        HomeView.setBackgroundColor(Color.WHITE);
        wmParams.type = WindowManager.LayoutParams.TYPE_PHONE;
        wmParams.format = PixelFormat.RGBA_8888;
        wmParams.gravity = Gravity.LEFT | Gravity.TOP;
        wmParams.x = 0;
        wmParams.y = 0;
        wmParams.width = -1;
        wmParams.height = -1;
        HomeView.setLayoutParams(wmParams);

        GImage main_btn = new GImage(this);
        rparam = GView.getRLParam();
        rparam.addRule(RelativeLayout.CENTER_IN_PARENT);
        Bitmap visitor_icon = GBitmap.getSoftBitmap(GBitmap.getResBitmap(this,
                R.drawable.app_icon));
        main_btn.setDownAlpha(0.8f);
        main_btn.setImageBitmap(visitor_icon);
        main_btn.setLayoutParams(rparam);
        main_btn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                showInitActivity();
            }
        });
        HomeView.addView(main_btn);
    }

    public void showHomeView() {
        if (HomeView == null || HomeView.getParent() != null) {
            return;
        }
        try {
            WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
            wm.addView(HomeView, HomeView.getLayoutParams());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void removeHomeView() {
        if (HomeView == null || HomeView.getParent() == null) {
            return;
        }
        try {
            WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
            wm.removeView(HomeView);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setNotiication() {
        String title = getString(R.string.app_name);
        // NotificationManager nManager = (NotificationManager)
        // getSystemService(NOTIFICATION_SERVICE);
        PendingIntent intent = PendingIntent.getActivity(this, 0, new Intent(
                this, GCoreService.class), PendingIntent.FLAG_UPDATE_CURRENT);
        Notification msg = null;

        if (Build.VERSION.SDK_INT >= 26) {

        } else if (Build.VERSION.SDK_INT >= 17) {
            msg = new Notification.Builder(this).setAutoCancel(false)
                    .setContentTitle(title).setContentText("")
                    .setContentIntent(intent)
                    .setSmallIcon(R.drawable.ic_launcher)
                    .setWhen(System.currentTimeMillis()).build();
        } else {
            msg = new Notification(R.drawable.ic_launcher, title,
                    System.currentTimeMillis());
            // msg.setLatestEventInfo(this, title, "", intent);
        }
        if (msg != null) {
            msg.flags = Notification.FLAG_ONGOING_EVENT;
            // msg.setLatestEventInfo(this, title, "", intent);
            // nManager.notify(0, msg);
            startForeground(2109, msg);
        }
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
    }

    private void releaseAll() {
        HeartbeatIOTService.destroy();
        UploadIOTDataService.destroy();
        AutoCleanExDataService.destroy();
        CheckIPConfigService.destroy();
        AwsIotMqttService.destroy();
        SettingServerService.destroy();
        ReceiveSocketService.destroy();
        HttpJSONManager.destroy();
        GCMBoxManager.destroy();
        SerialCoreManager.destroy();
        stopForeground(true);
        Log.i("GCoreService", "Service關閉");
        instance = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        releaseAll();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }

    /* 偵測螢幕Touch */
    private static OnTouchListener mainTouchDetectListener;

    public static void setTouchDetectListener(OnTouchListener listener) {
        mainTouchDetectListener = listener;
    }

    public static void removeTouchDetectListener() {
        mainTouchDetectListener = null;
    }

    // private LinearLayout TouchDetectIV;
    //
    // public void initTouchDetectView() {
    // TouchDetectIV = new LinearLayout(this);
    // WindowManager.LayoutParams wmParams = new WindowManager.LayoutParams();
    // wmParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
    // | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
    // if (Build.VERSION.SDK_INT > 19) {
    // wmParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_PANEL;
    // } else {
    // wmParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
    // }
    // wmParams.format = PixelFormat.RGBA_8888;
    // wmParams.gravity = Gravity.LEFT | Gravity.TOP;
    // wmParams.x = 0;
    // wmParams.y = 0;
    // wmParams.width = 1;
    // wmParams.height = 1;
    // TouchDetectIV.setLayoutParams(wmParams);
    // TouchDetectIV.setOnTouchListener(touchDetectListener);
    // }

    private OnTouchListener touchDetectListener = new OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {

            if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
                if (mainTouchDetectListener != null) {
                    return mainTouchDetectListener.onTouch(v, event);
                }
                System.out.println("touchDetectListener:" + event.getAction());
                // lastTouchTime = System.currentTimeMillis();
                // initIdleTimer();
            }
            return false;
        }
    };

    // public void showTouchDetectView() {
    //
    // if (TouchDetectIV == null) {
    // return;
    // }
    //
    // if (TouchDetectIV.getParent() != null) {
    // return;
    // }
    // // System.out.println("showTouchDetectView");
    // WindowManager wm = (WindowManager)
    // getSystemService(Context.WINDOW_SERVICE);
    // wm.addView(TouchDetectIV, TouchDetectIV.getLayoutParams());
    // }

    // public void removeTouchDetectView() {
    // if (TouchDetectIV.getParent() == null) {
    // return;
    // }
    // WindowManager wm = (WindowManager)
    // getSystemService(Context.WINDOW_SERVICE);
    // wm.removeView(TouchDetectIV);
    // }

    /***/
    public static int NetStatus = 0;
    public static final int NetStatusConnect = 1;
    public static final int NetStatusDisconnect = 2;

    private void regeister() {
        try {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
            registerReceiver(connectionReceiver, intentFilter);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void unregeister() {
        try {
            if (connectionReceiver != null) {
                unregisterReceiver(connectionReceiver);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private synchronized void resetNetStatus() {
        Log.e("Net", "resetNetStatus " + NetStatus);
        if (NetStatus == 0
                && ICheckApplication.NetModel != ICheckApplication.NetStaticIP) {
            NetStatus = NetStatusConnect;
        } else {
            NetStatus = NetStatusConnect;
            if (ICheckApplication.NetModel == ICheckApplication.NetStaticIP) {
            }
        }
    }

    private BroadcastReceiver connectionReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.e("Net", "connectionReceiver change");
            ConnectivityManager connectMgr = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo mobNetInfo = connectMgr
                    .getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
            NetworkInfo wifiNetInfo = connectMgr
                    .getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            NetworkInfo ethNetInfo = connectMgr
                    .getNetworkInfo(ConnectivityManager.TYPE_ETHERNET);
            if ((mobNetInfo != null && mobNetInfo.isConnected())
                    || (wifiNetInfo != null && wifiNetInfo.isConnected())
                    || (ethNetInfo != null && ethNetInfo.isConnected())) {
                resetNetStatus();
            } else {
                NetStatus = NetStatusDisconnect;
            }
        }
    };

}
