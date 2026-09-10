package sonas.griever.shopee.custom;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.NinePatchDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import griever.app.cview.GImage;
import griever.app.tools.GBitmap;
import griever.app.tools.GColor;
import griever.app.tools.GView;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sys.GSet;

public class CustomViews {

    /************************************/
    public static Button getNumBtn(Context context, String num,
                                   OnClickListener listener) {
        LinearLayout.LayoutParams lparams = null;
        ColorStateList cl = GColor.getTextColor(context,
                R.drawable.text_color_black);
        Button btn = new Button(context);
        lparams = GView.getLLParam();
        int margin = GSet.Margin10;
        lparams.setMargins(margin, margin, margin, margin);
        btn.setLayoutParams(lparams);
        btn.setText(num);
        GSet.setViewSize(80, 80, btn);
        btn.setTextSize(GSet.TextSize16);
        btn.setTag(num);
        btn.setTextColor(cl);
        btn.setBackgroundResource(R.drawable.num_pick_oval);
        btn.setOnClickListener(listener);
        return btn;
    }

    public static GImage getMenuBtn(Context context, int id, int resId) {
        GImage iv = new GImage(context);
        RelativeLayout.LayoutParams rparams = GView.getRLParam();
        iv.setLayoutParams(rparams);
        iv.setDownAlpha(0.7f);
        Bitmap icon = GBitmap.getSoftBitmap(GBitmap
                .getResBitmap(context, resId));
        iv.setImageBitmap(icon);
        GSet.setViewSize(icon, iv);
        iv.setId(id);
        return iv;
    }

    public static Button getButton(Context context, int id, int str_id, int w) {
        return getButton(context, id, context.getString(str_id), w, 5);
    }

    public static Button getButton(Context context, int id, int str_id, int w,
                                   int fix_size) {
        return getButton(context, id, context.getString(str_id), w, fix_size);
    }

    public static Button getButton(Context context, int id, String str, int w) {
        return getButton(context, id, str, w, 5);
    }

    public static Button getButton(Context context, int id, String str, int w,
                                   int fix_size) {
        Button btn = new Button(context);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        btn.setLayoutParams(lparams);
        btn.setBackgroundResource(R.drawable.btn_black_trans50);
        btn.setTextColor(GColor.getTextColor(context,
                R.drawable.text_color_white));
        btn.setText(str);
        btn.setId(id);
        btn.setTextSize(GSet.TextSize + GSet.getMargin(fix_size));
        GSet.setViewWidth(w, btn);
        return btn;
    }

    public static TextView getBigTitleTV(Context context) {
        TextView tv1 = new TextView(context);
        tv1.setTextColor(context.getResources().getColor(R.color.dark_blue));
        tv1.setTextSize(GSet.TextSize18);
        tv1.setGravity(Gravity.CENTER);
        return tv1;
    }

    public static TextView getTitleTV(Context context, int w, int resId,
                                      int size) {
        return getTitleTV(context, w, context.getString(resId), size);
    }

    public static TextView getTitleTV(Context context, int w, int resId) {
        return getTitleTV(context, w, context.getString(resId), 5);
    }

    public static TextView getTitleTV(Context context, int w, String str) {
        return getTitleTV(context, w, str, 5);
    }

    public static TextView getTitleTV(Context context, int w, String str,
                                      int fix_size) {
        TextView tv = new TextView(context);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        tv.setLayoutParams(lparams);
        tv.setTextColor(Color.BLACK);
        tv.setTextSize(GSet.TextSize + GSet.getScaleFloat(fix_size));
        tv.setPadding(GSet.Margin5, GSet.Margin5, GSet.Margin5, GSet.Margin5);
        tv.setGravity(Gravity.LEFT);
        tv.setSingleLine();
        tv.setText(str);
        if (w > 0) {
            GSet.setViewWidth(w, tv);
        } else {
            lparams.width = w;
        }
        return tv;
    }

    public static TextView getSymbolTV(Context context, int w, String str) {
        TextView tv = new TextView(context);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        tv.setLayoutParams(lparams);
        tv.setTextColor(Color.BLACK);
        tv.setTextSize(GSet.TextSize5);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine();
        tv.setText(str);
        if (w > 0) {
            GSet.setViewWidth(w, tv);
        } else {
            lparams.width = w;
        }
        return tv;
    }

    public static LinearLayout getRowLayout(Context context) {
        LinearLayout row_layout = new LinearLayout(context);
        LinearLayout.LayoutParams lparams = GView.getLLParamFill();
        lparams.height = -2;
        lparams.setMargins(GSet.Margin5, GSet.Margin5, GSet.Margin5,
                GSet.Margin5);
        row_layout.setLayoutParams(lparams);
        row_layout.setGravity(Gravity.CENTER_VERTICAL);
        return row_layout;
    }

    public static LinearLayout[] getRowLayouts(Context context,
                                               LinearLayout main_layout) {
        LinearLayout row_layout = getRowLayout(context);
        main_layout.addView(row_layout);
        LinearLayout[] row_layouts = new LinearLayout[3];
        row_layouts[0] = new LinearLayout(context);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.weight = 1;
        lparams.width = 0;
        row_layouts[0].setLayoutParams(lparams);
        row_layouts[0].setGravity(Gravity.CENTER_VERTICAL);
        row_layout.addView(row_layouts[0]);
        row_layouts[1] = new LinearLayout(context);
        lparams = GView.getLLParam();
        lparams.weight = 1;
        lparams.width = 0;
        row_layouts[1].setLayoutParams(lparams);
        row_layouts[1].setGravity(Gravity.CENTER_VERTICAL);
        row_layout.addView(row_layouts[1]);
        row_layouts[2] = row_layout;
        return row_layouts;
    }

    public static LinearLayout getListRowLayout(Context context, int res_id,
                                                int layout_id, boolean is_title) {
        View view = LayoutInflater.from(context).inflate(res_id, null);
        LinearLayout row_layout = (LinearLayout) view.findViewById(layout_id);
        row_layout.setPadding(0, GSet.Margin5, 0, GSet.Margin5);
        GView.removeFormParent(row_layout);
        resetTextView(row_layout, is_title);
        return row_layout;
    }

    public static void resetTextView(LinearLayout layout, boolean is_title) {
        for (int i = 0; i < layout.getChildCount(); i++) {
            View v = layout.getChildAt(i);
            if (v instanceof TextView) {
                resetTextView((TextView) v);
                if (!is_title) {
                    ((TextView) v).setTextColor(Color.BLACK);
                    v.setBackgroundColor(Color.TRANSPARENT);
                }
            } else if (v instanceof LinearLayout) {
                resetTextView((LinearLayout) v, is_title);
            }
        }
    }

    public static void resetTextView(TextView tv) {
        tv.setTextSize(GSet.TextSize5);
        tv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) tv
                .getLayoutParams();
        lparams.setMargins(GSet.Margin5, 0, GSet.Margin5, 0);
    }

    public static void setScrollView(Context ctxt, View scroll_view,
                                     Drawable thumb, Drawable track) {
        try {
            Field mScrollCacheField = View.class
                    .getDeclaredField("mScrollCache");
            mScrollCacheField.setAccessible(true);
            Object mScrollCache = mScrollCacheField.get(scroll_view);
            Field scrollBarField = mScrollCache.getClass().getDeclaredField(
                    "scrollBar");
            scrollBarField.setAccessible(true);
            Object scrollBar = scrollBarField.get(mScrollCache);
            Method method = scrollBar.getClass().getDeclaredMethod(
                    "setVerticalThumbDrawable", Drawable.class);
            method.setAccessible(true);
            method.invoke(scrollBar, thumb);

            method = scrollBar.getClass().getDeclaredMethod(
                    "setVerticalTrackDrawable", Drawable.class);
            method.setAccessible(true);

            // LayerDrawable ld = (LayerDrawable) getResources().getDrawable(
            // R.drawable.scrollbar_wood_track);
            method.invoke(scrollBar, track);
        } catch (Exception e) {
            e.printStackTrace();
        }
        scroll_view.setScrollbarFadingEnabled(false);
        scroll_view.setOverScrollMode(ScrollView.OVER_SCROLL_NEVER);
    }

    public static Drawable getThumb(Context mContext, int resId) {
        Bitmap b = GBitmap.getResSoftBitmap(mContext, resId);
        byte[] chunk = b.getNinePatchChunk();
        NinePatchDrawable mapNinePatch = new NinePatchDrawable(
                mContext.getResources(), b, chunk, new Rect(), null);
        return mapNinePatch;
    }

    public static Drawable getWoodTrack(Context mContext) {
        GradientDrawable paddiing = new GradientDrawable();
        paddiing.setShape(GradientDrawable.RECTANGLE);
        paddiing.setColor(Color.TRANSPARENT);
        GradientDrawable border = new GradientDrawable();
        border.setShape(GradientDrawable.RECTANGLE);
        border.setCornerRadius(10);
        border.setColor(mContext.getResources().getColor(
                R.color.wood_brown_border));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(mContext.getResources().getColor(R.color.wood_brown));
        bg.setCornerRadius(10);

        Drawable[] layers = {paddiing, border, bg};
        LayerDrawable layerDrawable = new LayerDrawable(layers);
        layerDrawable.setLayerInset(0, 0, 0, 0, 0);
        layerDrawable.setLayerInset(1, GSet.Margin10, 0, GSet.Margin10, 0);
        layerDrawable.setLayerInset(2, GSet.getMargin(11), 0,
                GSet.getMargin(11), 0);
        return layerDrawable;
    }

    public static Drawable getGrayTrack(Context mContext) {
        GradientDrawable paddiing = new GradientDrawable();
        paddiing.setShape(GradientDrawable.RECTANGLE);
        paddiing.setColor(Color.TRANSPARENT);
        GradientDrawable border = new GradientDrawable();
        border.setShape(GradientDrawable.RECTANGLE);
        border.setCornerRadius(10);
        border.setColor(mContext.getResources().getColor(R.color.track_gray));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(mContext.getResources().getColor(R.color.track_gray));
        bg.setCornerRadius(10);

        Drawable[] layers = {paddiing, border, bg};
        LayerDrawable layerDrawable = new LayerDrawable(layers);
        layerDrawable.setLayerInset(0, 0, 0, 0, 0);
        layerDrawable.setLayerInset(1, GSet.Margin10, 0, GSet.Margin10, 0);
        layerDrawable.setLayerInset(2, GSet.getMargin(11), 0,
                GSet.getMargin(11), 0);
        return layerDrawable;
    }

    public static Drawable getOperaThumb(Context mContext) {
        return getOperaThumb(mContext, Color.WHITE);
    }

    public static Drawable getOperaThumb(Context mContext, int color) {
        GradientDrawable paddiing = new GradientDrawable();
        paddiing.setShape(GradientDrawable.RECTANGLE);
        paddiing.setColor(Color.TRANSPARENT);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(color);
        bg.setCornerRadius(10);
        Drawable[] layers = {paddiing, bg};
        LayerDrawable layerDrawable = new LayerDrawable(layers);
        layerDrawable.setLayerInset(0, 0, 0, 0, 0);
        layerDrawable.setLayerInset(1, 1, 1, 1, 0);
        return layerDrawable;
    }

    public static Drawable getOperaTrack(Context mContext) {
        GradientDrawable paddiing = new GradientDrawable();
        paddiing.setShape(GradientDrawable.RECTANGLE);
        paddiing.setColor(Color.TRANSPARENT);
        paddiing.setCornerRadius(10);
        return paddiing;
    }

    public static Bitmap resizeBMP(Context mContext, int resId, int w, int h) {
        Bitmap b = GBitmap.getResSoftBitmap(mContext, resId);
        return Bitmap.createScaledBitmap(b, w, h, false);
    }

}
