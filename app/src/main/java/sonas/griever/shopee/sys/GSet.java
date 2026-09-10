package sonas.griever.shopee.sys;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;

import griever.app.tools.GPref;
import sonas.griever.shopee.amain.R;

public class GSet {

    public static int ScreenWidth;
    public static int ScreenHeight;
    public static float hScale;
    public static float wScale;
    public static boolean isSw;
    public static float TextSize;
    public static float TextScale;

    public static int Margin5;
    public static int Margin10;
    public static int Margin15;
    public static int Margin20;
    public static int Margin30;
    public static int Margin50;

    public static float TextSize5;
    public static float TextSize16;
    public static float TextSize18;
    public static float TextSize24;

    public GSet() {
    }

    public static void reset(Context ctxt) {
        int fixSize = 0;
        try {
            fixSize = Integer.parseInt(GPref.getPrefString(ctxt,
                    R.string.pref_text_fix_size, "0"));
        } catch (Exception e) {
        }
        hScale = GPref.getPrefFloat(ctxt, R.string.pref_screen_scale_height, 1);
        wScale = GPref.getPrefFloat(ctxt, R.string.pref_screen_scale_width, 1);

        isSw = GPref.getPrefBool(ctxt, R.string.pref_screen_is_scale_w, false);
        ScreenWidth = GPref.getPrefInt(ctxt, R.string.pref_screen_width, 1024);
        ScreenHeight = GPref.getPrefInt(ctxt, R.string.pref_screen_height, 768);
        TextSize = GPref.getPrefFloat(ctxt, R.string.pref_text_size, 16)
                + fixSize;
        TextScale = GPref.getPrefFloat(ctxt, R.string.pref_text_scale, 1);

        Margin5 = getMargin(5);
        Margin10 = getMargin(10);
        Margin15 = getMargin(15);
        Margin20 = getMargin(20);
        Margin30 = getMargin(30);
        Margin50 = getMargin(50);
        TextSize5 = TextSize + getScaleFloat(5);
        TextSize16 = TextSize + getScaleFloat(16);
        TextSize18 = TextSize + getScaleFloat(18);
        TextSize24 = TextSize + getScaleFloat(24);
        // System.out.println("GSet reset " + hScale);
    }

    public static void setViewSize(Bitmap img, View v) {
        v.getLayoutParams().width = Math.round(img.getWidth()
                * (isSw ? hScale : wScale));
        v.getLayoutParams().height = Math.round(img.getHeight()
                * (isSw ? hScale : wScale));
    }

    public static void setViewSize(int width, int height, View v) {
        v.getLayoutParams().width = Math.round(width * (isSw ? hScale : wScale));
        v.getLayoutParams().height = Math.round(height * (isSw ? hScale : wScale));
    }

    public static void setViewHeight(int height, View v) {
        v.getLayoutParams().height = Math.round(height
                * (isSw ? hScale : wScale));
    }

    public static void setViewWidth(int width, View v) {
        v.getLayoutParams().width = Math
                .round(width * (isSw ? hScale : wScale));
    }

    public static int getMargin(int margin) {
        return Math.round(margin * (isSw ? hScale : wScale));
    }

    public static float getScaleFloat(int margin) {
        return (float) margin * (isSw ? hScale : wScale) * TextScale;
    }

    public static float getScaleFloat(float margin) {
        return margin * (isSw ? hScale : wScale) * TextScale;
    }
}
