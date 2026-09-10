package sonas.griever.shopee.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;

import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sys.GSet;

public class DefaultDialog01 extends AlertDialog {

    public LinearLayout MainLayout;
    public ViewGroup TempViewGroup1;
    public ViewGroup TempViewGroup2;

    public View findView(int id) {
        return MainLayout.findViewById(id);
    }

    private DialogClickListener Listener;
    private int DWidth = 550;
    private int DHeight = -2;

    private boolean isSetOrigin;
    private int OWidth;
    private int OHeight;
    private float DimAmount = -1;// 螢幕變暗

    public void setDimAmount(float value) {
        DimAmount = value;
    }

    public void setOriginSize(int w, int h) {
        isSetOrigin = true;
        OWidth = w;
        OHeight = h;
    }

    public DefaultDialog01(Context context) {
        this(context, R.style.CustomDialog_dim);
    }

    public DefaultDialog01(Context context, int theme) {
        super(context, theme);
        MainLayout = new LinearLayout(context);
        MainLayout.setOrientation(LinearLayout.VERTICAL);
        MainLayout.setBackgroundResource(R.drawable.default_dialog_bg);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().clearFlags(
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        if (Build.VERSION.SDK_INT >= 21) {
//			getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
//					WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
//			getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
//					WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
        }

        setContentView(MainLayout);
        setComponent();
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(getWindow().getAttributes());

        // if (DimAmount > 0) {
        lp.dimAmount = 0.5f;
        // System.out.println("DimAmount:" + DimAmount);
        // }

        if (isSetOrigin) {
            lp.width = OWidth;
            lp.height = OHeight;
        } else {
            if (DWidth > 0) {
                lp.width = GSet.getMargin(DWidth);
            } else {
                lp.width = DWidth;
            }
            if (DHeight > 0) {
                lp.height = GSet.getMargin(DHeight);
            } else {
                lp.height = DHeight;
            }
        }
        getWindow().setAttributes(lp);
    }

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

    public void setDialogSize(int w, int h) {
        DWidth = w;
        DHeight = h;
    }

    public void setDialogWidth(int w) {
        DWidth = w;
    }

    public void setDialogHeight(int h) {
        DHeight = h;
    }

    protected void setComponent() {

    }

    public void setDialogClickListener(DialogClickListener listener) {
        Listener = listener;
    }

    public View.OnClickListener BtnClickListener = new View.OnClickListener() {

        @Override
        public void onClick(View v) {

            if (Listener != null) {
                Listener.onClick(DefaultDialog01.this, v);
            }

        }
    };

    public interface DialogClickListener {
        public void onClick(Dialog dialog, View v);
    }
}
