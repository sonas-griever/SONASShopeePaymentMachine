package sonas.griever.shopee.custom;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskSys;

public class ShowDialog {

    public static void showToastView(String msg, int time, boolean color) {
        LinearLayout.LayoutParams lparams;
        Context ctxt = MainActivity.instance;
        Toast toast = new Toast(ctxt);
        switch (ICheckApplication.Param_ToastGravity) {
            case KioskSys.TOAST_GRAVITY_CENTER:
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                break;
            default:
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.TOP, 0, 0);
                break;
        }
        toast.setDuration(time);
        LinearLayout layout = new LinearLayout(ctxt);
        lparams = GView.getLLParam();
        lparams.width = -1;
        layout.setLayoutParams(lparams);
        layout.setBackgroundResource(color ? R.drawable.border_toast_g_bg : R.drawable.border_toast_r_bg);
        TextView tv = new TextView(ctxt);
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(GSet.Margin30, GSet.Margin15, GSet.Margin30, GSet.Margin15);
        tv.setLayoutParams(lparams);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(GSet.getMargin(BaseFragment.BigSTitleSize));
        tv.setText(msg);
        layout.addView(tv);
        toast.setView(layout);
        toast.show();
    }

    public static void showToastView(String msg, boolean color) {
        showToastView(msg, Toast.LENGTH_SHORT, color);
    }

    public static void showToastView(int strId, boolean color) {
        showToastView(MainActivity.instance.getString(strId), color);
    }

    public static void showToastView(String msg) {
        showToastView(msg, Toast.LENGTH_SHORT, false);
    }

    public static void showToastView(int strId) {
        showToastView(MainActivity.instance.getString(strId), false);
    }

}
