package sonas.griever.shopee.amain;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.hardware.usb.IUsbManager;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.ServiceManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.innohi.YNHAPI;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;

import android_serialport_api.SerialPort;
import griever.app.tools.GBitmap;
import griever.app.tools.GPref;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.shopee.core.GCoreService;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.custom.CustomViews;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.dialog.DefaultDialog01.DialogClickListener;
import sonas.griever.shopee.sql.MySQL;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.soyal.standard.obj.KioskSys;

public class initActivity extends Activity {

    private static final String TAG = "initActivity";
    private Handler mHandler = new Handler();
    private CheckService mThread;

    private boolean isDetect = false;
    private boolean alreadySet = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
//        switch (ICheckApplication.getMachineType()) {
//            case KioskSys.MT_PORTRAIT:
//                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
//                break;
//            case KioskSys.MT_LANDSCAPE:
//            default:
//                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
//                break;
//        }
        if (Build.VERSION.SDK_INT >= 23) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
        setContentView(R.layout.activity_init);
        try {
            if (MainActivity.instance != null) {
                finish();
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Intent it = getIntent();
        if (it != null && it.getAction() != null && it.getAction().contains("USB_DEVICE_ATTACHED")) {
            System.out.println("initActivity USB_DEVICE_ATTACHED");
            finish();
            return;
        }

        if (MySQL.is21Pad) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!checkPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    return;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    checkPermission(Manifest.permission.FOREGROUND_SERVICE);
                }
            }
        }

        int board_brand = GPref.getPrefInt(this, R.string.pref_board_brand, -1);

        if (board_brand < 0) {
            try {
                YNHAPI mAPI = YNHAPI.getInstance();
                if (mAPI != null) {
                    GPref.putInt(this, R.string.pref_board_brand, 2);
                    System.out.println("YNHAPI SerialNo:" + mAPI.getSerialNo());
                } else {
                    System.out.println("YNHAPI null");
                }
            } catch (NoClassDefFoundError e) {
                System.out.println("YNHAPI NoClassDefFoundError:" + e.toString());
                GPref.putInt(this, R.string.pref_board_brand, 1);
            }
        }

//        ICheckApplication.getMainDB().updateMachineCode("STORE00301");
//        ICheckApplication.reloadMCode();

        String mcode = ICheckApplication.getMainDB().getSysParamMCode();
        int machine_type = GPref.getPrefInt(this, R.string.pref_machine_type, -1);
        int kiosk_type = GPref.getPrefInt(this, R.string.pref_kiosk_type, -1);

        if (Build.VERSION.SDK_INT >= 23) {
            // kiosk_type = -1;
            GPref.putBool(this, R.string.pref_is_set, false);
            // ICheckApplication.Param_IssueCardMode =
            // KioskSys.ISSUE_CARD_MODE_WFE;
            SerialPort.setSUPath(SerialPort.SU_XBIN);
            SerialPort.Mode = SerialPort.MODE_ANDROID_23_UP;
            manageUSBPermissions();
        }

        if (Build.VERSION.SDK_INT >= 23) {
            HideStatusBar(this);
        } else {
            GView.HideStatusBar();
        }

        /**重設量體溫框*/
        if (MySQL.is21Pad) {
            startInit();
        } else {
            if (mcode == null || machine_type == -1 || kiosk_type == -1) {
                Bitmap visitor_icon = GBitmap.getSoftBitmap(GBitmap.getResBitmap(this, R.drawable.app_icon));
                ImageView iv = (ImageView) findViewById(R.id.Screen_IV);
                iv.setImageBitmap(visitor_icon);
                showEditDialog(mcode);
            } else {
                ICheckApplication.reloadMCode();
                checkService();
            }
        }
    }

    private void startInit() {
        if (!ICheckApplication.alreadyLoadSys)
            ICheckApplication.instance().init();

        String mcode = ICheckApplication.getMainDB().getSysParamMCode();
        int machine_type = GPref.getPrefInt(this, R.string.pref_machine_type,
                -1);
        int kiosk_type = GPref.getPrefInt(this, R.string.pref_kiosk_type, -1);

        if (Build.VERSION.SDK_INT >= 23) {
            GPref.putBool(this, R.string.pref_is_set, false);
            SerialPort.setSUPath(SerialPort.SU_XBIN);
            SerialPort.Mode = SerialPort.MODE_ANDROID_23_UP;
            manageUSBPermissions();
        }

        if (mcode == null || machine_type == -1 || kiosk_type == -1) {
            Bitmap visitor_icon = GBitmap.getSoftBitmap(GBitmap.getResBitmap(
                    this, R.drawable.app_icon));
            ImageView iv = (ImageView) findViewById(R.id.Screen_IV);
            iv.setImageBitmap(visitor_icon);
            showEditDialog(mcode);
        } else {
            ICheckApplication.reloadMCode();
            checkService();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case 1: {
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    startInit();
                } else {
                    finish();
                }
                return;
            }
        }
    }

    private boolean checkPermission(String prem) {
        return checkSelfPermission(this, prem);
    }

    public static boolean checkSelfPermission(Activity context, String permission) {
        if (permission == null)
            throw new IllegalArgumentException("permission is null");
        int permissionCheck = context.checkPermission(permission, android.os.Process.myPid(),
                android.os.Process.myUid());

        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(context, new String[]{permission}, 1);
            return false;
        }
        return true;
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

    // private void checkPermission(String prem) {
    // int permissionCheck = ContextCompat.checkSelfPermission(this, prem);
    // // 沒有權限時
    // if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
    // ActivityCompat.requestPermissions(this, new String[] { prem }, 1);
    // }
    // }

    private void checkService() {
        if (!GCoreService.isReady()) {
            System.out.println("initActivity checkService start");
            // startService();
            mThread = new CheckService();
            mThread.start();
        } else {
            System.out.println("initActivity checkService goMainActivity");
            GSet.reset(getApplicationContext());
            goMainActivity();
        }
    }

    private void showToast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void showEditDialog(String mcode) {

        final int CONFIRM = 100;
        final int CANCEL = 101;

        String title = "請輸入門市代號";

        DefaultDialog01 ConfirmDialog = new DefaultDialog01(this);
        ConfirmDialog.setCancelable(false);
        ConfirmDialog.setCanceledOnTouchOutside(false);
        ConfirmDialog.setDialogWidth(-2);
        LinearLayout.LayoutParams lparams = null;

        LinearLayout main_layout = new LinearLayout(this);
        lparams = GView.getLLParamFill();
        lparams.height = -2;
        main_layout.setLayoutParams(lparams);
        main_layout.setGravity(Gravity.CENTER_HORIZONTAL);
        lparams.setMargins(30, 30, 30, 30);
        main_layout.setOrientation(LinearLayout.VERTICAL);
        ConfirmDialog.MainLayout.addView(main_layout);

        TextView title_tv = new TextView(this);
        title_tv.setTextColor(Color.BLACK);
        title_tv.setTextSize(24);
        title_tv.setText(title);
        main_layout.addView(title_tv);

        final EditText et = new EditText(this);
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(5, 30, 5, 30);
        et.setLayoutParams(lparams);
        et.setHint("例:XXXXXXXXX");
        et.setSingleLine();
        et.setTextSize(18);
        et.setBackgroundResource(R.drawable.et_border);
        et.setTextColor(Color.BLACK);
        et.setText(mcode);
        main_layout.addView(et);

//        final Spinner spn = new Spinner(this);
//        lparams = GView.getLLParam();
//        lparams.width = -1;
//        lparams.setMargins(5, 10, 5, 10);
//        spn.setLayoutParams(lparams);
//        main_layout.addView(spn);
//
//        ArrayAdapter adapter = new ArrayAdapter(this,
//                android.R.layout.simple_spinner_item,
//                KioskSys.getKioskServerList());
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        spn.setAdapter(adapter);
//
//        try {
//            spn.setSelection(ICheckApplication.Param_ServerType);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        final Spinner machine_type_spn = new Spinner(this);
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(5, 10, 5, 10);
        machine_type_spn.setLayoutParams(lparams);
        main_layout.addView(machine_type_spn);

        ArrayAdapter machine_type_adapter = new ArrayAdapter(this,
                android.R.layout.simple_spinner_item,
                new String[]{"橫向", "直向"});
        machine_type_adapter
                .setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        machine_type_spn.setAdapter(machine_type_adapter);

//        final Spinner kiosk_type_spn = new Spinner(this);
//        lparams = GView.getLLParam();
//        lparams.width = -1;
//        lparams.setMargins(5, 10, 5, 30);
//        kiosk_type_spn.setLayoutParams(lparams);
//        main_layout.addView(kiosk_type_spn);
//
//        ArrayAdapter kiosk_type_adapter = new ArrayAdapter(this,
//                android.R.layout.simple_spinner_item,
//                KioskSys.getKioskTypeList());
//        kiosk_type_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        kiosk_type_spn.setAdapter(kiosk_type_adapter);

        LinearLayout button_layout = new LinearLayout(this);
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(0, 0, 0, 0);
        button_layout.setLayoutParams(lparams);
        button_layout.setGravity(Gravity.CENTER);
        main_layout.addView(button_layout);

        Button comfirm_btn = CustomViews.getButton(this, CONFIRM, R.string.confirm, 150);
        lparams = (LinearLayout.LayoutParams) comfirm_btn.getLayoutParams();
        lparams.width = -2;
        lparams.setMargins(0, 0, 30, 0);
        comfirm_btn.setTextSize(18);
        comfirm_btn.setPadding(30, 8, 30, 8);
        comfirm_btn.setOnClickListener(ConfirmDialog.BtnClickListener);
        button_layout.addView(comfirm_btn);
        Button cancel_btn = CustomViews.getButton(this, CANCEL,
                R.string.cancel, 150);
        lparams = (LinearLayout.LayoutParams) cancel_btn.getLayoutParams();
        lparams.width = -2;
        cancel_btn.setOnClickListener(ConfirmDialog.BtnClickListener);
        cancel_btn.setTextSize(18);
        cancel_btn.setPadding(30, 8, 30, 8);
        button_layout.addView(cancel_btn);

        ConfirmDialog.setDialogClickListener(new DialogClickListener() {

            @Override
            public void onClick(Dialog dialog, View v) {
                switch (v.getId()) {
                    case CONFIRM:
                        String code = et.getText().toString();
                        if (code.isEmpty()) {
                            showToast(R.string.input_error);
                            return;
                        }
                        ICheckApplication.getMainDB().updateMachineCode(code);
                        ICheckApplication.reloadMCode();
//                        ICheckApplication.Param_ServerType = spn.getSelectedItemPosition();
//                        saveSysParamInt(KioskSys.SYS_PARAM_SERVER_TYPE, ICheckApplication.Param_ServerType);
                        ICheckApplication.Param_MachineType = machine_type_spn.getSelectedItemPosition();
//                        ICheckApplication.Param_KioskType = kiosk_type_spn.getSelectedItemPosition();
                        GPref.putInt(initActivity.this, R.string.pref_machine_type, ICheckApplication.Param_MachineType);
                        GPref.putInt(initActivity.this, R.string.pref_kiosk_type, ICheckApplication.Param_KioskType);
                        GPref.putBool(initActivity.this, R.string.pref_is_set, false);

                        goRestartActivity();
                        break;
                    case CANCEL:
                        finish();
                        if (Build.VERSION.SDK_INT >= 23) {
                            ShowStatusBar(initActivity.this);
                        } else {
                            GView.ShowStatusBar();
                        }
                        break;
                }
                dialog.dismiss();
            }
        });

        ConfirmDialog.show();
    }

    private void goRestartActivity() {
        Intent intent = new Intent();
        intent.setClass(this, initActivity.class);
        startActivity(intent);
        finish();
    }

    public static void saveSysParamInt(int param_id, int value) {
        try {
            SysParam obj = new SysParam(param_id);
            obj.iValue1 = value;
            ICheckApplication.getMainDB().replaceSysParam(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveSysParamStr(int param_id, String value) {
        try {
            SysParam obj = new SysParam(param_id);
            obj.sValue1 = value;
            ICheckApplication.getMainDB().replaceSysParam(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    private void startService() {
        Intent intent = new Intent(this, GCoreService.class);
        startService(intent);
    }

    private void goMainActivity() {
        System.out.println("initActivity goMainActivity");
        Intent intent = new Intent();
        intent.setClass(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    class CheckService extends Thread {

        @Override
        public void run() {

            try {
                if (ICheckApplication.Param_AutoUpdateCloudBoxMode == 1) {
                    if (!GTools.hasStringValue(ICheckApplication.Param_GCMServerIP)) {
//                        ICheckApplication.updateBoxIPConfig(initActivity.this);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();

            }

            do {
                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (ICheckApplication.alreadyLoadSys) {
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            startService();
                        }
                    });
                    break;
                }
            } while (!ICheckApplication.alreadyLoadSys);

            while (!GCoreService.isReady() || !isDetect
                    || !SerialCoreManager.isInit()) {
                try {
                    sleep(30);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            // GCoreService.instance().initHomeView();

            System.out.println("initActivity goMainActivity");

            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    goMainActivity();
                }
            });
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    public void onWindowFocusChanged(final boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus)
            adjustFullscreenMode();
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
                boolean isset = GPref.getPrefBool(initActivity.this, R.string.pref_is_set, false);

                if (!alreadySet) {
                    if (!isset) {
                        StringBuilder sb = new StringBuilder();
                        ImageView screen = GView.getImageView(initActivity.this, R.id.Screen_IV);
                        int width = screen.getWidth();
                        int heigh = screen.getHeight();
                        if (heigh > width) {
                            width = screen.getHeight();
                            heigh = screen.getWidth();
                        }

                        // System.out.println("screen W:" + width + ",H:" +
                        // heigh);

                        DisplayMetrics dm = new DisplayMetrics();
                        getWindowManager().getDefaultDisplay().getMetrics(dm);
                        float dpi;
                        switch (dm.densityDpi) {
                            case DisplayMetrics.DENSITY_MEDIUM:
                            case DisplayMetrics.DENSITY_LOW:
                                dpi = 1f;
                                break;
                            default:
                                dpi = (float) 160 / dm.densityDpi;
                                break;
                        }

                        GSet.ScreenHeight = heigh;
                        GSet.ScreenWidth = width;

                        int ratio = 0;
                        switch (ICheckApplication.Param_KioskUIMode) {
                            case KioskSys.KIOSK_UI_MODE_PAD:
                                switch (ICheckApplication.getMachineType()) {
                                    case KioskSys.MT_PORTRAIT:
                                        ratio = 1280;
                                        break;
                                    case KioskSys.MT_LANDSCAPE:
                                    default:
                                        ratio = 1344;
                                        break;
                                }
                                break;
                            default:
                                switch (ICheckApplication.getMachineType()) {
                                    case KioskSys.MT_PORTRAIT:
                                        ratio = 1280;
                                        break;
                                    case KioskSys.MT_LANDSCAPE:
                                    default:
                                        if (Build.VERSION.SDK_INT >= 23) {
                                            // ratio = 1344;
                                            ratio = 1400;
                                        } else {
                                            ratio = 1024;
                                        }
                                        break;
                                }
                                break;
                        }

                        GSet.wScale = ((float) width) / ratio;

                        // switch (ICheckApplication.getMachineType()) {
                        // case KioskSys.MT_PORTRAIT:
                        // break;
                        // case KioskSys.MT_LANDSCAPE:
                        // default:
                        // GSet.wScale = ((float) width) / 1024;
                        // break;
                        // }

                        GSet.hScale = GSet.wScale;
                        // GSet.hScale = ((float) heigh) / 752;
                        GSet.isSw = GSet.wScale > GSet.hScale;
                        float scale = GSet.isSw ? GSet.hScale : GSet.wScale;
                        float txt_scale = GSet.isSw ? GSet.hScale : GSet.wScale;
                        switch (ICheckApplication.Param_KioskUIMode) {
                            case KioskSys.KIOSK_UI_MODE_PAD:
                                // txt_scale = (txt_scale * 2) / 3;
                                switch (ICheckApplication.getMachineType()) {
                                    case KioskSys.MT_PORTRAIT:
                                        txt_scale = (txt_scale / 2);
                                        break;
                                    case KioskSys.MT_LANDSCAPE:
                                    default:
                                        txt_scale = (txt_scale / 2);
                                        break;
                                }
                                break;
                            default:
                                switch (ICheckApplication.getMachineType()) {
                                    case KioskSys.MT_PORTRAIT:
                                        if (Build.VERSION.SDK_INT >= 23) {
                                            txt_scale = (txt_scale / 3f);
                                        }
                                        break;
                                    case KioskSys.MT_LANDSCAPE:
                                        if (Build.VERSION.SDK_INT >= 23) {
                                            txt_scale = (txt_scale / 2.3f);
                                        }
                                        break;
                                    default:
                                        break;
                                }
                                break;
                        }
                        GSet.TextSize = 20 * txt_scale * dpi;
                        switch (ICheckApplication.Param_KioskUIMode) {
                            case KioskSys.KIOSK_UI_MODE_PAD:
                                GPref.putFloat(initActivity.this,
                                        R.string.pref_text_scale, txt_scale);
                                break;
                            default:
                                if (Build.VERSION.SDK_INT >= 23) {
                                    switch (ICheckApplication.getMachineType()) {
                                        case KioskSys.MT_PORTRAIT:
                                            // GPref.putFloat(initActivity.this,
                                            // R.string.pref_text_scale, 1);
                                            break;
                                        case KioskSys.MT_LANDSCAPE:
                                            break;
                                        default:
                                            break;
                                    }
                                    GPref.putFloat(initActivity.this,
                                            R.string.pref_text_scale, txt_scale);

                                } else {
                                    GPref.putFloat(initActivity.this,
                                            R.string.pref_text_scale, 1);
                                }
                                break;
                        }
                        GPref.putFloat(initActivity.this,
                                R.string.pref_text_size, GSet.TextSize);
                        GPref.putInt(initActivity.this,
                                R.string.pref_screen_width, width);
                        GPref.putInt(initActivity.this,
                                R.string.pref_screen_height, heigh);
                        GPref.putFloat(initActivity.this,
                                R.string.pref_screen_scale_width, GSet.wScale);
                        GPref.putFloat(initActivity.this,
                                R.string.pref_screen_scale_height, GSet.hScale);
                        GPref.putBool(initActivity.this,
                                R.string.pref_screen_is_scale_w, GSet.isSw);
                        GPref.putBool(initActivity.this, R.string.pref_is_set,
                                true);
                        sb.append("UIMode:"
                                + ICheckApplication.Param_KioskUIMode + "\n");
                        sb.append("MachineType:"
                                + ICheckApplication.getMachineType() + "\n");
                        sb.append("Screen:" + screen.getWidth() + ","
                                + screen.getHeight() + "\n");
                        sb.append("Scale:" + GSet.wScale + "," + GSet.hScale
                                + "\n");
                        sb.append("Txt_Scale:" + txt_scale + " dpi:" + dpi + " " + dm.densityDpi + "\n");
                        // System.out.println(screen.getWidth() + " " +
                        // screen.getHeight()
                        // + " " + scale + " "
                        // + ICheckApplication.getMachineType() + "\n");
                        System.out.println(sb.toString());
                        GSet.reset(getApplicationContext());
                        alreadySet = true;
                    } else {
                        GSet.reset(getApplicationContext());
                    }
                }
                isDetect = true;
            }
        }, 300);

    }

    public static void runCmd(String cmd) {
        DataOutputStream os;
        try {
            Process process = Runtime.getRuntime().exec("su");
            os = new DataOutputStream(process.getOutputStream());
            os.writeBytes(cmd + "\n");
            os.writeBytes("exit\n");
            os.flush();
            os.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void HideStatusBar(Context ctxt) {
        int board_brand = GPref.getPrefInt(ctxt, R.string.pref_board_brand, -1);
        switch (board_brand) {
            case 2:
                try {
                    YNHAPI mAPI = YNHAPI.getInstance();
                    if (mAPI != null) {
                        mAPI.setNavigationBarVisibility(YNHAPI.NavigationBarVisibility.INVISIBLE);
                        mAPI.setExtendStatusBarVisibility(YNHAPI.ExtendStatusBarVisibility.INVISIBLE);
                    } else {
                    }
                } catch (NoClassDefFoundError e) {
                }
                break;
            default:
                Intent intent = new Intent();
                intent.setAction("android.intent.action.SYSTEM_BAR_HIDE");
                ctxt.sendBroadcast(intent);
                break;
        }
//        GView.HideStatusBarA9();
        // runCmd("pm disable com.android.systemui && service call activity 42 s16 com.android.systemui");
        switch (ICheckApplication.Param_KioskType) {
            case KioskSys.KIOSK_POSIFLEX_ZEN:
                SerialPort.runCmd("settings put global policy_control immersive.full=*" +
                        "\n" + "wm overscan 0,-20,0,-20");
                break;
        }

    }


    public static void ShowStatusBar(Context ctxt) {
        int board_brand = GPref.getPrefInt(ctxt, R.string.pref_board_brand, -1);
        switch (board_brand) {
            case 2:
                try {
                    YNHAPI mAPI = YNHAPI.getInstance();
                    if (mAPI != null) {
                        mAPI.setNavigationBarVisibility(YNHAPI.NavigationBarVisibility.VISIBLE_FOREVER);
                        mAPI.setExtendStatusBarVisibility(YNHAPI.ExtendStatusBarVisibility.VISABLE_EXPAND_FOREVER);
                    } else {
                    }
                } catch (NoClassDefFoundError e) {
                }
                break;
            default:
                Intent intent = new Intent();
                intent.setAction("android.intent.action.SYSTEM_BAR_SHOW");
                ctxt.sendBroadcast(intent);
                break;
        }

        switch (ICheckApplication.Param_KioskType) {
            case KioskSys.KIOSK_POSIFLEX_ZEN:
                SerialPort.runCmd("settings put global policy_control null" +
                        "\n" + "wm overscan 0,0,0,0");
                break;
        }
//        GView.ShowStatusBarA9();
        // runCmd("pm enable com.android.systemui && am startservice -n com.android.systemui/.SystemUIService");
    }

    /**
     * Verify if the application is a system app and has MANAGE_USB permission
     * before granting the USB permission for you specific USB devices
     */
    private void manageUSBPermissions() {
        if ((this.getApplicationInfo().flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
            Log.i(TAG, "This is a system application");
            if (getApplicationContext().checkCallingOrSelfPermission(
                    "android.permission.MANAGE_USB") == PackageManager.PERMISSION_GRANTED) {
                Log.i(TAG, "I have android.permission.MANAGE_USB");
                grantUsbPermissions();
            } else {
                Log.i(TAG, "I do not have android.permission.MANAGE_USB");
            }
        } else {
            Log.i(TAG, "This is not a system application");
        }
    }

    /**
     * This is to avoid the android usb host permission confirmation dialog The
     * application need to be a system app and have MANAGE_USB permission for it
     * to work
     */
    private void grantUsbPermissions() {
        try {
            PackageManager pm = getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(
                    "sonas.griever.shopee.amain", 0);
            if (ai != null) {
                UsbManager manager = (UsbManager) getSystemService(Context.USB_SERVICE);
                IBinder b = ServiceManager.getService(Context.USB_SERVICE);
                IUsbManager service = IUsbManager.Stub.asInterface(b);

                HashMap<String, UsbDevice> deviceList = manager.getDeviceList();
                Iterator<UsbDevice> deviceIterator = deviceList.values()
                        .iterator();
                while (deviceIterator.hasNext()) {
                    UsbDevice device = deviceIterator.next();
                    if (device.getVendorId() == 5396) {
                        service.grantDevicePermission(device, ai.uid);
                        service.setDevicePackage(device,
                                "sonas.griever.shopee.amain", ai.uid);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error granting USB permissions: " + e);
        }
    }

}
