package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnKeyListener;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.Transformation;
import android.view.animation.TranslateAnimation;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TableLayout.LayoutParams;
import android.widget.TextView;

import java.util.List;

import griever.app.cview.GImageIcon;
import griever.app.cview.GImgIconView;
import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.custom.MemoAnimView;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.obj.IconParam;
import sonas.griever.shopee.sys.DrawablePack;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskSys;

public class UIFragment extends BaseFragment {

    public GImgIconView GoBackPageBTN;

    public UIFragment() {
        super();
    }

    @SuppressLint("ValidFragment")
    public UIFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    public <T extends View> T findViewById(int id, Class<T> c) {
        try {
            View v = MainLayout.findViewById(id);
            if (v != null) {
                return c.cast(v);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void setTextBold(TextView tv) {
//        tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tv.getPaint().setFakeBoldText(true);
    }

    // 取得標題距離高度
    public int getTitleTop() {
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                // rparams.topMargin = GSet.getMargin(170);
                return 350;
            case KioskSys.MT_LANDSCAPE:
            default:
                // rparams.topMargin = GSet.getMargin(80);
                return 100;
        }
    }

    public int getButtonWidth() {
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                return 250;
            case KioskSys.MT_LANDSCAPE:
            default:
                return 330;
        }
    }

    public int getFitWidth() {
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                return -1;
            case KioskSys.MT_LANDSCAPE:
            default:
                return GSet.getMargin(750);
        }
    }

    // 設定一般文字陰影
    protected void setShadow(TextView tv, float y) {
        if (getDrawablePack().TextShadowEnable)
            tv.setShadowLayer(1, 0, y, getDrawablePack().TextShadowColor);
    }

    // 初始化操作說明View物件(舊函式)
    protected void initMemoAnimView(int... resId) {
        mMemoAnimView = new MemoAnimView(getActivity(), resId);
        RelativeLayout.LayoutParams rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        mMemoAnimView.setLayoutParams(rparams);
        GSet.setViewSize(576, 393, mMemoAnimView);
        mMemoAnimView.setId(MEMO_VIEW_ID);
        MainLayout.addView(mMemoAnimView);
    }

    // 初始化橫向顯示操作說明View物件
    protected void initMemoAnimViewLandscape(int... resId) {
        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;
        LinearLayout container_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParamFill();
        rparams.topMargin = GSet.getMargin(120);
        container_layout.setLayoutParams(rparams);
        container_layout.setOrientation(LinearLayout.HORIZONTAL);
        MainLayout.addView(container_layout);

        RelativeLayout layout = new RelativeLayout(getActivity());
        lparams = GView.getLLParamFill();
        lparams.width = 0;
        lparams.weight = 1;
        layout.setLayoutParams(lparams);
        container_layout.addView(layout);

        layout = new RelativeLayout(getActivity());
        lparams = GView.getLLParamFill();
        lparams.width = 0;
        lparams.weight = 1;
        layout.setLayoutParams(lparams);
        container_layout.addView(layout);

        mMemoAnimView = new MemoAnimView(getActivity(), resId);
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_VERTICAL);
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        mMemoAnimView.setLayoutParams(rparams);
        GSet.setViewSize(576, 393, mMemoAnimView);
        mMemoAnimView.setId(MEMO_VIEW_ID);
        layout.addView(mMemoAnimView);
    }

    // 初始化直向顯示操作說明View物件
    protected void initMemoAnimViewPortrait(int... resId) {
        mMemoAnimView = new MemoAnimView(getActivity(), resId);
        RelativeLayout.LayoutParams rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        mMemoAnimView.setLayoutParams(rparams);
        GSet.setViewSize(576, 393, mMemoAnimView);
        mMemoAnimView.setId(MEMO_VIEW_ID);
        MainLayout.addView(mMemoAnimView);
    }

    // 初始化掃描顯示操作說明View物件
    protected void initMemoAnimViewExtra(int... resId) {
        mMemoAnimView = new MemoAnimView(getActivity(), resId);
        RelativeLayout.LayoutParams rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        // rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        mMemoAnimView.setLayoutParams(rparams);
        GSet.setViewSize(374, 320, mMemoAnimView);
        mMemoAnimView.setId(MEMO_VIEW_ID);
        MainLayout.addView(mMemoAnimView);
    }

    protected void setMemoAnimView(int... resId) {
        mMemoAnimView = new MemoAnimView(getActivity(), resId);
        mMemoAnimView.setId(MEMO_VIEW_ID);
    }

    // 慢慢消失動畫
    public class MyAlpha extends AlphaAnimation {

        private View mView;

        private boolean mVanishAfter = false;
        private boolean mVisible = false;

        public MyAlpha(float fromAlpha, float toAlpha, int duration, View view,
                       boolean vanishAfter, boolean visible) {
            super(fromAlpha, toAlpha);
            setDuration(duration);
            mView = view;
            mVanishAfter = vanishAfter;
            mVisible = visible;
        }

        @Override
        protected void applyTransformation(float interpolatedTime,
                                           Transformation t) {
            super.applyTransformation(interpolatedTime, t);
            if (interpolatedTime < 1.0f) {
            } else if (mVanishAfter) {
                mView.setVisibility(mVisible ? View.VISIBLE : View.INVISIBLE);
            }
        }
    }

    // 顯示失敗並回首頁
    protected void showInvalid() {
        MainActivity.popBack();
        ShowDialog.showToastView(getLString("getVerificationFailure"));
    }

    // 顯示成功並回首頁
    protected void showSuccess(boolean popback) {
        if (popback)
            MainActivity.popBack();
        ShowDialog.showToastView(getLString("getVerificationSuccess"), true);
    }

    // 顯示首頁圖示
    public void showHomeIcon(boolean visible) {
        try {
            MainActivity.instance.setHomeIcon(visible);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Drawable
     */
    public TextView getDialogBTN(int id, int bottom) {
        TextView call_tv = new TextView(getActivity());
        RelativeLayout.LayoutParams rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        rparams.width = GSet.getMargin(430);
        rparams.height = GSet.getMargin(80);
        rparams.setMargins(0, 0, 0, GSet.getMargin(bottom));
        call_tv.setLayoutParams(rparams);
        // call_tv.setBackground(getDefBtnBGDrawable());
        setBackground(call_tv, getDefBtnBGDrawable());
        call_tv.setTextColor(getDefBtnTextColor());
        call_tv.setTextSize(GSet.getScaleFloat(26));
        call_tv.setId(id);
        call_tv.setGravity(Gravity.CENTER);
        return call_tv;
    }

    // 選單按鈕文字顏色
    public int getMenuBtnTextColor() {
        return getDrawablePack().MenuBtnTextColor;
    }

    // 選單按鈕背景樣式
    public StateListDrawable getMenuBtnBGDrawable() {
        return getMenuBtnBGDrawable(getDrawablePack().MenuBtnBGNormalColor);
    }

    public StateListDrawable getMenuBtnBGDrawable(int normal_c) {
        int n_id = normal_c;
        int p_id = getDrawablePack().MenuBtnBGPressedColor;
        int dis_id = getDrawablePack().MenuBtnBGDisableColor;
        int select_ed = getDrawablePack().MenuBtnBGSelectedColor;
        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(getDrawablePack().MenuBtnShapeType, p_id,
                        getDrawablePack().MenuBtnRadius,
                        getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderPressedColor));
        states.addState(
                new int[]{android.R.attr.state_selected},
                getShapeDrawable(getDrawablePack().MenuBtnShapeType, select_ed,
                        getDrawablePack().MenuBtnRadius,
                        getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderSelectedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(getDrawablePack().MenuBtnShapeType, dis_id,
                        getDrawablePack().MenuBtnRadius,
                        getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(getDrawablePack().MenuBtnShapeType, n_id,
                        getDrawablePack().MenuBtnRadius,
                        getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderNormalColor));
        return states;
    }

    public StateListDrawable getMenuBtnOvalBGDrawable() {
        int n_id = getDrawablePack().MenuBtnBGNormalColor;
        int p_id = getDrawablePack().MenuBtnBGPressedColor;
        int dis_id = getDrawablePack().MenuBtnBGDisableColor;
        int select_ed = getDrawablePack().MenuBtnBGSelectedColor;
        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getOvalDrawable(p_id, getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderPressedColor));
        states.addState(
                new int[]{android.R.attr.state_selected},
                getOvalDrawable(select_ed, getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderSelectedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getOvalDrawable(dis_id, getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getOvalDrawable(n_id, getDrawablePack().MenuBtnBorderSize,
                        getDrawablePack().MenuBtnBorderNormalColor));
        return states;
    }

    // 圓角矩形背景
    public Drawable getRadiusBackground(int color) {
        return getRadiusBackground(color, 15);
    }

    public Drawable getRadiusBackground(int color, int radius) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(color);
        gd.setCornerRadius(radius);
        return gd;
    }

    // 圓角框線背景
    public Drawable getBlockBorderBackground() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(Color.TRANSPARENT);
        gd.setCornerRadius(15);
        gd.setStroke(3, getBigTitleTextColor());
        return gd;
    }

    // 付款、補退幣資料背景樣式
    public Drawable getDataBlockDrawable() {
        int n_id = getDrawablePack().DataBlockBGColor;
        return getShapeDrawable(n_id, 4, 0, n_id);
    }

    // 注意事項背景樣式
    public Drawable getNoticeBlockDrawable() {
        return getShapeDrawable(getDrawablePack().NoticeBGColor, 4, 1,
                getDrawablePack().NoticeBorderColor);
    }

    // 拼音
    public Drawable getPinYinDrawable() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_selected},
                getShapeDrawable(Color.WHITE, 5, 3, Color.RED));
        states.addState(
                new int[]{},
                getShapeDrawable(Color.WHITE, 5, 3,
                        getDrawablePack().DefETBorderNormalColor));
        return states;
    }

    // 預設輸入框背景樣式
    public StateListDrawable getDefETBGDrawable() {
        int n_id = getDrawablePack().DefETBGNormalColor;
        int p_id = getDrawablePack().DefETBGFocusedColor;
        int dis_id = getDrawablePack().DefETBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_enabled,
                        android.R.attr.state_focused},
                getShapeDrawable(p_id, getDrawablePack().DefETRadius,
                        getDrawablePack().DefETBorderFocusedSize,
                        getDrawablePack().DefETBorderFocusedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(dis_id, getDrawablePack().DefETRadius,
                        getDrawablePack().DefETBorderDisableSize,
                        getDrawablePack().DefETBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefETRadius,
                        getDrawablePack().DefETBorderSize,
                        getDrawablePack().DefETBorderNormalColor));
        return states;
    }

    // 圖形樣式
    public static Drawable getShapeDrawable(int fillcolor, int radius,
                                            int stroke_size, int stroke_color) {
        return getShapeDrawable(GradientDrawable.RECTANGLE, fillcolor, radius,
                stroke_size, stroke_color);
    }

    public static Drawable getShapeDrawable(int shape_type, int fillcolor, int radius,
                                            int stroke_size, int stroke_color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(shape_type);
        gd.setColor(fillcolor);
        if (radius != 0)
            gd.setCornerRadius(radius);
        if (stroke_size != 0)
            gd.setStroke(stroke_size, stroke_color);
        return gd;
    }

    public Drawable getOvalDrawable(int fillcolor, int stroke_size,
                                    int stroke_color) {
        return getOvalDrawable(fillcolor, 0, stroke_size, stroke_color);
    }

    public Drawable getOvalDrawable(int fillcolor, int size, int stroke_size,
                                    int stroke_color) {
        GradientDrawable gd = new GradientDrawable();
        if (size != 0)
            gd.setSize(size, size);
        gd.setColor(fillcolor);
        gd.setShape(GradientDrawable.OVAL);
        if (stroke_size != 0)
            gd.setStroke(stroke_size, stroke_color);
        return gd;
    }

    // 選單按鈕
    protected GImgIconView getMenuImageView(int id, int res_id,
                                            OnClickListener listener) {
        return getMenuImageView(id, getLDrawable(res_id), listener);
    }

    protected GImgIconView getMenuImageView(int id, String res_id,
                                            OnClickListener listener) {
        return getMenuImageView(id, getLDrawable(res_id), listener);
    }

    protected GImgIconView getMenuImageView(int id, Bitmap bmp,
                                            OnClickListener listener) {
        LinearLayout.LayoutParams lparams = null;
        GImgIconView btn = new GImgIconView(getActivity(),
                R.drawable.menu_btn_normal, R.drawable.menu_btn_pressed,
                R.drawable.menu_btn_disable, R.drawable.menu_btn_pressed);
        lparams = GView.getLLParam();
        btn.setLayoutParams(lparams);
        btn.setId(id);
        btn.setOnClickListener(listener);
        btn.setScaleType(ScaleType.FIT_CENTER);
        // btn.setBackground(getMenuBtnBGDrawable());
        setBackground(btn, getMenuBtnBGDrawable());
        RelativeLayout.LayoutParams rparams = (RelativeLayout.LayoutParams) btn
                .getImageView().getLayoutParams();
        rparams.width = -1;
        rparams.height = -1;
        btn.setTextSize(getMenuButtonSize());
        btn.getTextView().setGravity(Gravity.CENTER);
        btn.setTextColor(getDrawablePack().OutOfServiceTextColor);
        btn.setImageBitmap(bmp);
        if (getDrawablePack().MenuBtnImgUseColorFilter) {
            btn.setUseColorFilter(
                    getDrawablePack().MenuBtnImgNormalFilterColor,
                    getDrawablePack().MenuBtnImgPressedFilterColor,
                    getDrawablePack().MenuBtnImgDisableFilterColor);
        }
        if (getDrawablePack().MenuBtnPaddingSize != 0) {
            // btn.getImageView().getLayoutParams().set
            int pd = GSet.getMargin(getDrawablePack().MenuBtnPaddingSize);
            ((RelativeLayout.LayoutParams) btn.getImageView().getLayoutParams())
                    .setMargins(pd, pd, pd, pd);
            ((RelativeLayout.LayoutParams) btn.getTextView().getLayoutParams())
                    .setMargins(pd, pd, pd, pd);
            // btn.setPadding(pd, pd, pd, pd);
        }
        return btn;
    }

    // 標題文字顏色
    public int getSubTitleTextColor() {
        return getDrawablePack().SubTitleTextColor;
    }

    // 大標題文字顏色
    public int getBigTitleTextColor() {
        return getDrawablePack().BigTitleTextColor;
    }

    // 一般文字顏色
    public int getNormalTextColor() {
        return getDrawablePack().NormalTextColor;
    }

    public int getWhiteBGTextColor() {
        return getDrawablePack().WhiteBGTextColor;
    }

    public int getWIDateBlockBGColor() {
        return getDrawablePack().WIDateBlockBGColor;
    }

    public int getWIDateBlockTextColor() {
        return getDrawablePack().WIDateBlockTextColor;
    }

    // 重點文字顏色
    public int getMainPointTextColor() {
        return getDrawablePack().MainPointTextColor;
    }

    // 提示文字顏色
    public int getTipTextColor() {
        return getDrawablePack().TipTextColor;
    }

    // 警告訊息文字顏色
    public int getAlarmNoticeTextColor() {
        return getDrawablePack().AlarmNoticeTextColor;
    }

    // 錯誤訊息文字顏色
    public int getErrorNoticeTextColor() {
        return Color.RED;
    }

    // 預設按鈕文字顏色
    public ColorStateList getDefBtnTextColor() {
        int[][] states = new int[][]{
                new int[]{-android.R.attr.state_enabled}, // disabled
                new int[]{android.R.attr.state_pressed}, // pressed
                new int[]{} // enabled
        };
        int[] colors = null;
        if (getDrawablePack().DefBtnTextColorByStatus) {
            colors = new int[]{
                    getDrawablePack().DefBtnTextColorByStatusDisable,
                    getDrawablePack().DefBtnTextColorByStatusPressed,
                    getDrawablePack().DefBtnTextColorByStatusNormal};
        } else {
            colors = new int[]{getDrawablePack().DefBtnTextColor,
                    getDrawablePack().DefBtnTextColor,
                    getDrawablePack().DefBtnTextColor};
        }
        ColorStateList myList = new ColorStateList(states, colors);
        return myList;

    }

    // 預設按鈕Disable文字顏色
    public int getDefBtnTextColorDisable() {
        if (getDrawablePack().DefBtnTextColorByStatus) {
            return getDrawablePack().DefBtnTextColorByStatusDisable;
        } else {
            return getDrawablePack().DefBtnTextColor;
        }
    }

    // 預設按鈕Pressed文字顏色
    public int getDefBtnTextColorPressed() {
        if (getDrawablePack().DefBtnTextColorByStatus) {
            return getDrawablePack().DefBtnTextColorByStatusPressed;
        } else {
            return getDrawablePack().DefBtnTextColor;
        }
    }

    // 預設按鈕Normal文字顏色
    public int getDefBtnTextColorNormal() {
        if (getDrawablePack().DefBtnTextColorByStatus) {
            return getDrawablePack().DefBtnTextColorByStatusNormal;
        } else {
            return getDrawablePack().DefBtnTextColor;
        }
    }

    // 預設輸入框文字顏色
    public ColorStateList getDefETTextColor() {
        int[][] states = new int[][]{
                new int[]{-android.R.attr.state_enabled}, // disabled
                new int[]{android.R.attr.enabled,
                        android.R.attr.state_focused}, // pressed
                new int[]{} // enabled
        };
        int[] colors = null;
        if (getDrawablePack().DefETTextColorByStatus) {
            colors = new int[]{
                    getDrawablePack().DefETTextColorByStatusDisable,
                    getDrawablePack().DefETTextColorByStatusFocused,
                    getDrawablePack().DefETTextColorByStatusNormal};
        } else {
            colors = new int[]{getDrawablePack().DefETTextColor,
                    getDrawablePack().DefETTextColor,
                    getDrawablePack().DefETTextColor};
        }
        ColorStateList myList = new ColorStateList(states, colors);
        return myList;
    }

    public ColorStateList getDefETHintTextColor() {
        int[][] states = new int[][]{
                new int[]{-android.R.attr.state_enabled}, // disabled
                new int[]{android.R.attr.enabled,
                        android.R.attr.state_focused}, // pressed
                new int[]{} // enabled
        };
        int[] colors = null;
//        if (getDrawablePack().DefETTextColorByStatus) {
//            colors = new int[]{
//                    getDrawablePack().DefETTextColorByStatusDisable,
//                    getDrawablePack().DefETTextColorByStatusFocused,
//                    getDrawablePack().DefETTextColorByStatusNormal};
//        } else {
        colors = new int[]{getDrawablePack().DefETHintTextColor,
                getDrawablePack().DefETHintTextColor,
                getDrawablePack().DefETHintTextColor};
//        }
        ColorStateList myList = new ColorStateList(states, colors);
        return myList;
    }


    // 可選擇按鈕文字顏色
    public ColorStateList getSelectTextColor() {
        int[][] states = new int[][]{
                new int[]{-android.R.attr.state_enabled}, // disabled
                new int[]{android.R.attr.state_selected}, // selected
                new int[]{android.R.attr.state_pressed}, // pressed
                new int[]{} // enabled
        };
        int[] colors = null;
        if (getDrawablePack().DefSelectBtnTextColorByStatus) {
            colors = new int[]{
                    getDrawablePack().DefSelectBtnTextColorByStatusDisable,
                    getDrawablePack().DefSelectBtnTextColorByStatusSelect,
                    getDrawablePack().DefSelectBtnTextColorByStatusSelect,
                    getDrawablePack().DefSelectBtnTextColorByStatusNormal};
        } else {
            colors = new int[]{getDrawablePack().DefSelectBtnTextColor,
                    getDrawablePack().DefSelectBtnTextColor,
                    getDrawablePack().DefSelectBtnTextColor,
                    getDrawablePack().DefSelectBtnTextColor};
        }
        ColorStateList myList = new ColorStateList(states, colors);
        return myList;
    }

    public static ColorStateList getSelectTextColor(DrawablePack dp) {
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_selected}, // disabled
                new int[]{android.R.attr.state_pressed}, // pressed
                new int[]{} // enabled
        };
        int[] colors = null;
        if (dp.DefSelectBtnTextColorByStatus) {
            colors = new int[]{dp.DefSelectBtnTextColorByStatusSelect,
                    dp.DefSelectBtnTextColorByStatusSelect,
                    dp.DefSelectBtnTextColorByStatusNormal};
        } else {
            colors = new int[]{dp.DefSelectBtnTextColor,
                    dp.DefSelectBtnTextColor, dp.DefSelectBtnTextColor};
        }
        ColorStateList myList = new ColorStateList(states, colors);
        return myList;
    }

    // 可選擇按鈕背景樣式
    public StateListDrawable getSelectBGDrawable() {
        int n_id = getDrawablePack().DefSelectBtnBGNormalColor;
        int p_id = getDrawablePack().DefSelectBtnBGSelectColor;
        int d_id = getDrawablePack().DefSelectBtnBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, getDrawablePack().DefSelectBtnRadius,
                        getDrawablePack().DefSelectBtnBorderSize,
                        getDrawablePack().DefSelectBtnBorderSelectColor));
        states.addState(
                new int[]{android.R.attr.state_selected},
                getShapeDrawable(p_id, getDrawablePack().DefSelectBtnRadius,
                        getDrawablePack().DefSelectBtnBorderSize,
                        getDrawablePack().DefSelectBtnBorderSelectColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(d_id, getDrawablePack().DefSelectBtnRadius,
                        getDrawablePack().DefSelectBtnBorderSize,
                        getDrawablePack().DefSelectBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefSelectBtnRadius,
                        getDrawablePack().DefSelectBtnBorderSize,
                        getDrawablePack().DefSelectBtnBorderNormalColor));

        return states;
    }

    public static StateListDrawable getSelectBGDrawable(DrawablePack dp) {
        int n_id = dp.DefSelectBtnBGNormalColor;
        int p_id = dp.DefSelectBtnBGSelectColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, dp.DefSelectBtnRadius,
                        dp.DefSelectBtnBorderSize,
                        dp.DefSelectBtnBorderSelectColor));
        states.addState(
                new int[]{android.R.attr.state_selected},
                getShapeDrawable(p_id, dp.DefSelectBtnRadius,
                        dp.DefSelectBtnBorderSize,
                        dp.DefSelectBtnBorderSelectColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, dp.DefSelectBtnRadius,
                        dp.DefSelectBtnBorderSize,
                        dp.DefSelectBtnBorderNormalColor));

        return states;
    }

    // 文字是否有啟用陰影
    public boolean isShadow() {
        return getDrawablePack().TextShadowEnable;
    }

    // 標題是否有啟用陰影
    public boolean isTitleShadow() {
        return getDrawablePack().TextShadowEnable;
    }

    // 陰影顏色
    public int getShadowColor() {
        return getDrawablePack().TextShadowColor;
    }

    // 標題陰影顏色
    public int getTitleShadowColor() {
        return getDrawablePack().TextShadowColor;
    }

    public StateListDrawable getDefPadBtnBGDrawable() {
        int n_id = getDrawablePack().DefPadBtnBGNormalColor;
        int p_id = getDrawablePack().DefPadBtnBGPressedColor;
        int dis_id = getDrawablePack().DefPadBtnBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, getDrawablePack().DefPadBtnRadius,
                        getDrawablePack().DefPadBtnBorderSize,
                        getDrawablePack().DefPadBtnBorderPressedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(dis_id, getDrawablePack().DefPadBtnRadius,
                        getDrawablePack().DefPadBtnBorderSize,
                        getDrawablePack().DefPadBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefPadBtnRadius,
                        getDrawablePack().DefPadBtnBorderSize,
                        getDrawablePack().DefPadBtnBorderNormalColor));
        return states;
    }

    public StateListDrawable getDefNextBtnBGDrawable() {
        int n_id = getDrawablePack().DefNextBtnBGNormalColor;
        int p_id = getDrawablePack().DefNextBtnBGPressedColor;
        int dis_id = getDrawablePack().DefNextBtnBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, getDrawablePack().DefNextBtnRadius,
                        getDrawablePack().DefNextBtnBorderSize,
                        getDrawablePack().DefNextBtnBorderPressedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(dis_id, getDrawablePack().DefNextBtnRadius,
                        getDrawablePack().DefNextBtnBorderSize,
                        getDrawablePack().DefNextBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefNextBtnRadius,
                        getDrawablePack().DefNextBtnBorderSize,
                        getDrawablePack().DefNextBtnBorderNormalColor));
        return states;
    }

    public StateListDrawable getDefBackBtnBGDrawable() {
        int n_id = getDrawablePack().DefBackBtnBGNormalColor;
        int p_id = getDrawablePack().DefBackBtnBGPressedColor;
        int dis_id = getDrawablePack().DefBackBtnBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, getDrawablePack().DefBackBtnRadius,
                        getDrawablePack().DefBackBtnBorderSize,
                        getDrawablePack().DefBackBtnBorderPressedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(dis_id, getDrawablePack().DefBackBtnRadius,
                        getDrawablePack().DefBackBtnBorderSize,
                        getDrawablePack().DefBackBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefBackBtnRadius,
                        getDrawablePack().DefBackBtnBorderSize,
                        getDrawablePack().DefBackBtnBorderNormalColor));
        return states;
    }

    public StateListDrawable getDefMenuBtnBGDrawable() {
        int n_id = getDrawablePack().DefMenuBtnBGNormalColor;
        int p_id = getDrawablePack().DefMenuBtnBGPressedColor;
        int dis_id = getDrawablePack().DefMenuBtnBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, getDrawablePack().DefMenuBtnRadius,
                        getDrawablePack().DefMenuBtnBorderSize,
                        getDrawablePack().DefMenuBtnBorderPressedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(dis_id, getDrawablePack().DefMenuBtnRadius,
                        getDrawablePack().DefMenuBtnBorderSize,
                        getDrawablePack().DefMenuBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefMenuBtnRadius,
                        getDrawablePack().DefMenuBtnBorderSize,
                        getDrawablePack().DefMenuBtnBorderNormalColor));
        return states;
    }

    // 預設按鈕背景樣式
    public StateListDrawable getDefBtnBGDrawable() {
        int n_id = getDrawablePack().DefBtnBGNormalColor;
        int p_id = getDrawablePack().DefBtnBGPressedColor;
        int dis_id = getDrawablePack().DefBtnBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, getDrawablePack().DefBtnRadius,
                        getDrawablePack().DefBtnBorderSize,
                        getDrawablePack().DefBtnBorderPressedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(dis_id, getDrawablePack().DefBtnRadius,
                        getDrawablePack().DefBtnBorderSize,
                        getDrawablePack().DefBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefBtnRadius,
                        getDrawablePack().DefBtnBorderSize,
                        getDrawablePack().DefBtnBorderNormalColor));
        return states;
    }

    // JPBtn按鈕背景樣式
    public StateListDrawable getDefJPBtnBGDrawable() {
        int n_id = getDrawablePack().DefJPBtnBGNormalColor;
        int p_id = getDrawablePack().DefJPBtnBGPressedColor;
        int dis_id = getDrawablePack().DefJPBtnBGDisableColor;

        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_pressed},
                getShapeDrawable(p_id, getDrawablePack().DefJPBtnRadius,
                        getDrawablePack().DefJPBtnBorderSize,
                        getDrawablePack().DefJPBtnBorderPressedColor));
        states.addState(
                new int[]{-android.R.attr.state_enabled},
                getShapeDrawable(dis_id, getDrawablePack().DefJPBtnRadius,
                        getDrawablePack().DefJPBtnBorderSize,
                        getDrawablePack().DefJPBtnBorderDisableColor));
        states.addState(
                new int[]{},
                getShapeDrawable(n_id, getDrawablePack().DefJPBtnRadius,
                        getDrawablePack().DefJPBtnBorderSize,
                        getDrawablePack().DefJPBtnBorderNormalColor));
        return states;
    }

    // 信用卡輸入框背景樣式
    public StateListDrawable getCCNoDrawable() {
        int n_id = getResources().getColor(R.color.light_gray);
        int border_id = getResources().getColor(R.color.full_orange);
        int p_id = n_id;
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused},
                getShapeDrawable(p_id, 0, 1, border_id));
        states.addState(new int[]{}, getShapeDrawable(n_id, 0, 0, border_id));
        return states;
    }

    // 底線樣式
    public Drawable getUnderLineDrawable() {
        StateListDrawable states = new StateListDrawable();

        GradientDrawable[] layers = new GradientDrawable[2];
        layers[0] = new GradientDrawable();
        layers[0].setColor(Color.BLACK);
        layers[1] = new GradientDrawable();
        layers[1].setColor(Color.WHITE);
        LayerDrawable normal_ld = new LayerDrawable(layers);
        normal_ld.setLayerInset(1, 0, 0, 0, 5);

        int border_id = getResources().getColor(R.color.full_orange);
        layers = new GradientDrawable[2];
        layers[0] = new GradientDrawable();
        layers[0].setColor(border_id);
        layers[1] = new GradientDrawable();
        layers[1].setColor(Color.WHITE);
        LayerDrawable focus_ld = new LayerDrawable(layers);
        focus_ld.setLayerInset(1, 0, 0, 0, 5);

        states.addState(new int[]{android.R.attr.state_focused}, focus_ld);
        states.addState(new int[]{}, normal_ld);

        return states;
    }

    // CheckBox
    public StateListDrawable getCheckBoxDrawable() {
        StateListDrawable states = new StateListDrawable();
        Drawable selected = getResources().getDrawable(
                R.drawable.payment_check_box_selected);
        Drawable normal = getResources().getDrawable(
                R.drawable.payment_check_box_normal);

        states.addState(new int[]{android.R.attr.state_enabled,
                android.R.attr.state_selected}, selected);
        states.addState(new int[]{android.R.attr.state_pressed,
                android.R.attr.state_selected}, selected);
        states.addState(
                new int[]{-android.R.attr.state_enabled,
                        android.R.attr.state_selected},
                getResources().getDrawable(
                        R.drawable.payment_check_box_selected_disable));
        states.addState(
                new int[]{-android.R.attr.state_enabled,
                        -android.R.attr.state_selected},
                getResources().getDrawable(
                        R.drawable.payment_check_box_normal_disable));

        states.addState(new int[]{android.R.attr.state_enabled,
                -android.R.attr.state_selected}, normal);
        states.addState(new int[]{}, normal);
        return states;
    }

    // ListSelector
    public StateListDrawable getDefNoBorderSelectorBG() {
        int n_id = 0x00FFFFFF;
        int p_id = 0xCCFFEDCF;
        int s_id = 0xCCFFEDCF;
        int d_id = 0x00FFFFFF;
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                new ColorDrawable(p_id));
        states.addState(new int[]{android.R.attr.state_selected},
                new ColorDrawable(s_id));
        states.addState(new int[]{-android.R.attr.state_enabled},
                new ColorDrawable(d_id));
        states.addState(new int[]{}, new ColorDrawable(n_id));
        return states;
    }

    /**
     * ------------------ 資源取得 ------------------
     */
    // 以res名稱+語系查找圖片
    public Bitmap getLDrawable(String drawable) {
        return DrawablePack.getBitmap(mContext, drawable, getCustomLang());
    }

    // 以res名稱查找圖片
    public Bitmap getLDrawableO(String drawable) {
        return DrawablePack.getBitmapO(mContext, drawable);
    }

    // 以resID查找圖片
    public Bitmap getLDrawable(int drawable) {
        return DrawablePack.getBitmap(mContext, drawable);
    }

    // 取得選單按鈕寬
    public int getMenuWidth() {
        int menu_w = 0;
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                menu_w = GSet.getMargin(300);
                break;
            case KioskSys.MT_LANDSCAPE:
                menu_w = GSet.getMargin(220);
                break;
        }
        return menu_w;
    }

    // 取得選單按鈕高
    public int getMenuHeight() {
        int menu_h = 0;
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                menu_h = GSet.getMargin(300);
                break;
            case KioskSys.MT_LANDSCAPE:
                menu_h = GSet.getMargin(220);
                break;
        }
        return menu_h;
    }

    // 取得選單按鈕內距
    public int getMenuPadding() {
        int img_padding = 0;
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_PORTRAIT:
                img_padding = GSet.Margin30;
                break;
            case KioskSys.MT_LANDSCAPE:
                img_padding = GSet.Margin10;
                break;
        }
        return img_padding;
    }

    // 重新計算選單按鈕大小
    public void refreshMenuSize(List<GImgIconView> MenuList) {
        int menu_w = 0;
        int menu_h = 0;
        if (MenuList.size() > 4) {
            switch (ICheckApplication.getMachineType()) {
                case KioskSys.MT_PORTRAIT:
                    menu_w = GSet.getMargin(260);
                    menu_h = GSet.getMargin(260);
                    break;
                case KioskSys.MT_LANDSCAPE:
                    menu_w = GSet.getMargin(210);
                    menu_h = GSet.getMargin(210);
                    break;
            }
        } else {
            switch (ICheckApplication.getMachineType()) {
                case KioskSys.MT_PORTRAIT:
                    menu_w = GSet.getMargin(300);
                    menu_h = GSet.getMargin(300);
                    break;
                case KioskSys.MT_LANDSCAPE:
                    menu_w = GSet.getMargin(220);
                    menu_h = GSet.getMargin(220);
                    break;
            }
        }

        for (GImgIconView btn : MenuList) {
            setGImgIconViewSize(btn, menu_w, menu_h);
        }
    }

    public void setGImgIconViewSize(GImgIconView btn, int menu_w, int menu_h) {
        try {
            btn.getLayoutParams().width = menu_w;
            btn.getLayoutParams().height = menu_h;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setLRigntMargin(View v, int m) {
        LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) v
                .getLayoutParams();
        lparams.rightMargin = m;
    }

    public void setLLeftMargin(View v, int m) {
        LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) v
                .getLayoutParams();
        lparams.leftMargin = m;
    }

    public void setLTopMargin(View v, int m) {
        LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) v
                .getLayoutParams();
        lparams.topMargin = m;
    }

    public void setLBottomMargin(View v, int m) {
        LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) v
                .getLayoutParams();
        lparams.bottomMargin = m;
    }

    // 直向選單按鈕排列
    public void setPortraitMenu(LinearLayout MenuLayout, List<GImgIconView> MenuList) {

        LinearLayout.LayoutParams lparams = null;
        LinearLayout center_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.height = LayoutParams.WRAP_CONTENT;
        center_layout.setLayoutParams(lparams);
        center_layout.setGravity(Gravity.CENTER);
        lparams.bottomMargin = GSet.getMargin(5);
        MenuLayout.addView(center_layout);

        if (MenuList.size() % 2 != 0) {// 補洞
//            if (ICheckApplication.Param_FixMenuLayout == 1) {
//                try {
//                    GImgIconView t_v = new GImgIconView(getActivity(), null,
//                            null, null, null);
//                    lparams = GView.getLLParam();
//                    lparams.width = MenuList.get(MenuList.size() - 1)
//                            .getLayoutParams().width;
//                    lparams.height = MenuList.get(MenuList.size() - 1)
//                            .getLayoutParams().height;
//                    t_v.setLayoutParams(lparams);
//                    // t_v.setBackground(getShapeDrawable(
//                    // getDrawablePack().MenuBtnBGNormalColor,
//                    // getDrawablePack().MenuBtnRadius,
//                    // getDrawablePack().MenuBtnBorderSize,
//                    // getDrawablePack().MenuBtnBorderNormalColor));
//                    setBackground(
//                            t_v,
//                            getShapeDrawable(
//                                    getDrawablePack().MenuBtnBGNormalColor,
//                                    getDrawablePack().MenuBtnRadius,
//                                    getDrawablePack().MenuBtnBorderSize,
//                                    getDrawablePack().MenuBtnBorderNormalColor));
//                    MenuList.add(t_v);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            } else {
            try {
                GImgIconView t_v = new GImgIconView(getActivity(), null,
                        null, null, null);
                lparams = GView.getLLParam();
                lparams.width = MenuList.get(MenuList.size() - 1)
                        .getLayoutParams().width;
                lparams.height = MenuList.get(MenuList.size() - 1)
                        .getLayoutParams().height;
                t_v.setLayoutParams(lparams);
                MenuList.add(t_v);
            } catch (Exception e) {
                e.printStackTrace();
            }
//            }
        }

        for (int i = 0; i < MenuList.size(); i++) {
            GImgIconView temp_icon = MenuList.get(i);
            if (i > 0 && i % 2 == 0) {
                center_layout = new LinearLayout(getActivity());
                lparams = GView.getLLParam();
                lparams.width = -1;
                lparams.height = LayoutParams.WRAP_CONTENT;
                center_layout.setLayoutParams(lparams);
                center_layout.setGravity(Gravity.CENTER);
                lparams.topMargin = GSet.getMargin(5);
                lparams.bottomMargin = GSet.getMargin(5);
                MenuLayout.addView(center_layout);
            }
            GView.removeFormParent(temp_icon);
            if (i % 2 == 0) {
                lparams = (LinearLayout.LayoutParams) temp_icon
                        .getLayoutParams();
                lparams.rightMargin = GSet.getMargin(5);
            } else {
                lparams = (LinearLayout.LayoutParams) temp_icon
                        .getLayoutParams();
                lparams.leftMargin = GSet.getMargin(5);
            }
            center_layout.addView(temp_icon);
        }
    }

    // 橫向選單按鈕排列
    public void setLandscapeMenu(LinearLayout MenuLayout, List<GImgIconView> MenuList) {

        LinearLayout.LayoutParams lparams = null;
        LinearLayout center_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.height = LayoutParams.WRAP_CONTENT;
        center_layout.setLayoutParams(lparams);
        center_layout.setGravity(Gravity.CENTER);
        lparams.bottomMargin = GSet.getMargin(5);
        MenuLayout.addView(center_layout);

        int btn_amount = MenuList.size();
        int rows = 1;
        int change_row_count = 0;
        if (btn_amount > 3) {
            rows = 2;
            change_row_count = btn_amount / 2 + (btn_amount % 2);
        } else {
            change_row_count = btn_amount;
        }
        int col = 0;
        int count = 0;
        int gravity = 0;//0:左,1:中,2:右

        for (int i = 0; i < btn_amount; i++) {
            GImgIconView temp_icon = MenuList.get(i);
            count++;

            //判斷是否需換行
            if (rows > 1 && col >= change_row_count) {
                col = 0;
                center_layout = new LinearLayout(getActivity());
                lparams = GView.getLLParam();
                lparams.width = -1;
                lparams.height = LayoutParams.WRAP_CONTENT;
                center_layout.setLayoutParams(lparams);
                center_layout.setGravity(Gravity.CENTER);
                lparams.topMargin = GSet.getMargin(5);
                lparams.bottomMargin = GSet.getMargin(5);
                MenuLayout.addView(center_layout);
            }

            col++;

            if (col == 1) {
                gravity = 0;
            } else if (col == change_row_count || btn_amount == count) {
                gravity = 2;
            } else {
                gravity = 1;
            }

//            if ((i % 3 == 0 && i >= 3 && MenuList.size() >= 5) || i % 2 == 0
//                    && i >= 2 && MenuList.size() == 4) {
//
//            }
            GView.removeFormParent(temp_icon);

            switch (gravity) {
                case 0:
                    lparams = (LinearLayout.LayoutParams) temp_icon.getLayoutParams();
                    lparams.rightMargin = GSet.getMargin(5);
                    lparams.leftMargin = 0;
                    break;
                case 1:
                    lparams = (LinearLayout.LayoutParams) temp_icon
                            .getLayoutParams();
                    lparams.leftMargin = GSet.getMargin(5);
//                    if (has_mid) {
                    lparams.rightMargin = GSet.getMargin(5);
//                    } else {
//                        lparams.rightMargin = 0;
//                    }
                    break;
                case 2:
                    lparams = (LinearLayout.LayoutParams) temp_icon.getLayoutParams();
                    lparams.leftMargin = GSet.getMargin(5);
                    lparams.rightMargin = 0;
                    break;
            }
            center_layout.addView(temp_icon);
        }

//        for (int i = 0; i < MenuList.size(); i++) {
//            GImgIconView temp_icon = MenuList.get(i);
//
//            int p = i % 2;
//            boolean has_mid = false;
//
//            if (MenuList.size() != 4) {
//                p = i % 3;
//                int row = i / 3;
//                has_mid = MenuList.size() >= 3 * (row + 1);
//            }
//
//            if ((i % 3 == 0 && i >= 3 && MenuList.size() >= 5) || i % 2 == 0
//                    && i >= 2 && MenuList.size() == 4) {
//                center_layout = new LinearLayout(getActivity());
//                lparams = GView.getLLParam();
//                lparams.width = -1;
//                lparams.height = LayoutParams.WRAP_CONTENT;
//                center_layout.setLayoutParams(lparams);
//                center_layout.setGravity(Gravity.CENTER);
//                lparams.topMargin = GSet.getMargin(5);
//                lparams.bottomMargin = GSet.getMargin(5);
//                MenuLayout.addView(center_layout);
//            }
//            GView.removeFormParent(temp_icon);
//
//            switch (p) {
//                case 0:
//                    lparams = (LinearLayout.LayoutParams) temp_icon
//                            .getLayoutParams();
//                    lparams.rightMargin = GSet.getMargin(5);
//                    break;
//                case 1:
//                    lparams = (LinearLayout.LayoutParams) temp_icon
//                            .getLayoutParams();
//                    lparams.leftMargin = GSet.getMargin(5);
//                    if (has_mid)
//                        lparams.rightMargin = GSet.getMargin(5);
//                    break;
//                case 2:
//                    lparams = (LinearLayout.LayoutParams) temp_icon
//                            .getLayoutParams();
//                    lparams.leftMargin = GSet.getMargin(5);
//                    break;
//            }
//            center_layout.addView(temp_icon);
//        }
    }

    public void setLandscapeMenuNew(LinearLayout MenuLayout, List<GImgIconView> MenuList, final int row_amount) {

        LinearLayout.LayoutParams lparams = null;
        LinearLayout center_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.height = LayoutParams.WRAP_CONTENT;
        center_layout.setLayoutParams(lparams);
        center_layout.setGravity(Gravity.CENTER);
        lparams.bottomMargin = GSet.getMargin(5);
        MenuLayout.addView(center_layout);


        for (int i = 0; i < MenuList.size(); i++) {
            GImgIconView temp_icon = MenuList.get(i);
            GView.removeFormParent(temp_icon);
            if (i == 0) {
                lparams = (LinearLayout.LayoutParams) temp_icon.getLayoutParams();
                lparams.rightMargin = GSet.getMargin(5);
            } else if (i == MenuList.size() - 1) {
                lparams = (LinearLayout.LayoutParams) temp_icon.getLayoutParams();
                lparams.leftMargin = GSet.getMargin(5);
            } else {
                lparams = (LinearLayout.LayoutParams) temp_icon.getLayoutParams();
                lparams.leftMargin = GSet.getMargin(5);
                lparams.rightMargin = GSet.getMargin(5);
            }
            center_layout.addView(temp_icon);
        }
    }


    /**
     * ----按鈕-----
     */
    public TextView getCancelButtonWeight() {
        return getLeftButtonWeight(getLString("getCancel"));
    }

    public TextView getBackButtonWeight() {
        return getLeftButtonWeight(getLString("getBack"));
    }

    private TextView getLeftButtonWeight(String text) {
        TextView CancelTV = new TextView(getActivity());
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.width = 0;
        lparams.weight = 1;
        lparams.rightMargin = GSet.getMargin(20);
        CancelTV.setLayoutParams(lparams);
        CancelTV.setTextSize(GSet.getScaleFloat(SmallTitleSize));
        CancelTV.setTextColor(getDefBtnTextColor());
        CancelTV.setGravity(Gravity.CENTER);
        // CancelTV.setBackground(getDefBtnBGDrawable());
        setBackground(CancelTV, getDefBtnBGDrawable());
        CancelTV.setPadding(GSet.Margin10, GSet.Margin20, GSet.Margin10,
                GSet.Margin20);
        CancelTV.setText(text);
        return CancelTV;
    }

    public TextView getConfirmButtonWeight() {
        return getRightButtonWeight(getLString("getConfirm"));
    }

    private TextView getRightButtonWeight(String text) {
        TextView ConfirmTV = new TextView(getActivity());
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.width = 0;
        lparams.weight = 1;
        lparams.leftMargin = GSet.getMargin(20);
        ConfirmTV.setLayoutParams(lparams);
        ConfirmTV.setTextSize(GSet.getScaleFloat(SmallTitleSize));
        ConfirmTV.setTextColor(getDefBtnTextColor());
        ConfirmTV.setGravity(Gravity.CENTER);
        // ConfirmTV.setBackground(getDefBtnBGDrawable());
        setBackground(ConfirmTV, getDefBtnBGDrawable());
        ConfirmTV.setPadding(GSet.Margin10, GSet.Margin20, GSet.Margin10,
                GSet.Margin20);
        ConfirmTV.setText(text);
        return ConfirmTV;
    }

    public TextView getButton(String text) {
        TextView ConfirmTV = new TextView(getActivity());
        LinearLayout.LayoutParams lparams = GView.getLLParam();
//        lparams.width = 0;
//        lparams.weight = 1;
//        lparams.leftMargin = GSet.getMargin(20);
        ConfirmTV.setLayoutParams(lparams);
        ConfirmTV.setTextSize(GSet.getScaleFloat(SmallTitleSize));
        ConfirmTV.setTextColor(getDefBtnTextColor());
        ConfirmTV.setGravity(Gravity.CENTER);
        // ConfirmTV.setBackground(getDefBtnBGDrawable());
        setBackground(ConfirmTV, getDefBtnBGDrawable());
        ConfirmTV.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20,
                GSet.Margin10);
        ConfirmTV.setText(text);
        return ConfirmTV;
    }

    public static void setBackground(View v, Drawable d) {
        if (Build.VERSION.SDK_INT >= 16) {
            v.setBackground(d);
        } else {
            v.setBackgroundDrawable(d);
        }
    }

    //
    public GImageIcon getGImageIconL(int id, String n_resId, String p_resId, OnClickListener lis) {
        LinearLayout.LayoutParams lparams = null;
        GImageIcon btn = new GImageIcon(getActivity(), getLDrawableO(n_resId),
                getLDrawableO(p_resId));
        lparams = GView.getLLParam();
        btn.setId(id);
        btn.setLayoutParams(lparams);
        btn.setOnClickListener(lis);
        btn.setScaleType(ScaleType.FIT_XY);
        btn.getTextView().setTextSize(GSet.TextSize + GSet.getScaleFloat(48));
        btn.getTextView().setTextColor(Color.WHITE);
        return btn;
    }

    public GImageIcon getBackIcon(int id) {
        RelativeLayout.LayoutParams rparams = null;
        GImageIcon btn = new GImageIcon(getActivity(),
                getLDrawable("back_icon_normal"),
                getLDrawable("back_icon_pressed"));
        rparams = GView.getRLParam();
        rparams.width = GSet.getMargin(108);
        rparams.height = GSet.getMargin(108);
        rparams.setMargins(GSet.Margin20, GSet.getMargin(100), 0, 0);
        btn.setId(id);
        btn.setLayoutParams(rparams);
        btn.setScaleType(ScaleType.FIT_XY);
        btn.getTextView().setTextSize(GSet.TextSize + GSet.getMargin(10));
        btn.getTextView().setTextColor(Color.BLACK);
        btn.getTextView().setShadowLayer(1f, 2, 2, Color.LTGRAY);
        return btn;
    }

    //
    public EditText getQRCodeET(OnKeyListener lis) {
        EditText qr_et = new EditText(getActivity());
        RelativeLayout.LayoutParams rparams = GView.getRLParam();
        rparams.width = 100;
        rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        rparams.topMargin = 200;
        qr_et.setLayoutParams(rparams);
        qr_et.setSingleLine(true);
        qr_et.setBackgroundColor(Color.TRANSPARENT);
        qr_et.setTextColor(Color.TRANSPARENT);
        qr_et.setTextSize(GSet.getScaleFloat(SmallTitleSize));
        qr_et.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        qr_et.setGravity(Gravity.CENTER);
        qr_et.setInputType(InputType.TYPE_NULL);
        qr_et.setOnKeyListener(lis);
        return qr_et;
    }

    /**
     * ------
     */
    public static float getMenuButtonSize() {
        if (Build.VERSION.SDK_INT >= 23) {
            return GSet.getScaleFloat(52);
        } else {
            return GSet.getScaleFloat(58);
        }
    }

    public StateListDrawable getPageDotsDrawable() {
        StateListDrawable states = new StateListDrawable();
        states.addState(
                new int[]{android.R.attr.state_selected},
                getShapeDrawable(GradientDrawable.OVAL,
                        getDrawablePack().PageDotsSelectedColor, 0, 0, 0));
        states.addState(
                new int[]{},
                getShapeDrawable(GradientDrawable.OVAL,
                        getDrawablePack().PageDotsNormalColor, 0, 0, 0));
        return states;
    }

    /** ----- */
    /***/
    public Drawable getSignBorderDrawable() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{}, getShapeDrawable(Color.WHITE, 0, 1, Color.BLACK));
        return states;
    }

    public Drawable getCircleDrawable(int size) {
        int p_id = Color.parseColor("#20000000");
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                getOvalDrawable(p_id, size, 1, Color.BLACK));
        states.addState(new int[]{},
                getOvalDrawable(Color.WHITE, size, 1, Color.BLACK));
        return states;
    }

    public void initGoBackPage() {
        try {
            IconParam ip = getIconPack().getIconParam("go_back_page");
            GoBackPageBTN = new GImgIconView(getActivity(), getLDrawable(ip.Name), getLDrawable(ip.Name), null, null);
            RelativeLayout.LayoutParams rparams = GView.getRLParam();
            rparams.leftMargin = GSet.Margin30;
            rparams.topMargin = GSet.getMargin(120);
            GoBackPageBTN.setLayoutParams(rparams);
            GSet.setViewSize(ip.Width, ip.Height, GoBackPageBTN);//165 36
            GoBackPageBTN.setOnClickListener(mGoBackPageListener);
            MainLayout.addView(GoBackPageBTN);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private OnClickListener mGoBackPageListener = new OnClickListener() {
        @Override
        public void onClick(View view) {
//            saveOperationEventLog(0, getOperationName() + " 點擊回上一頁按鈕", null, null);
            onBack();
        }
    };

    public ImageView initSwipeFinger(RelativeLayout layout) {
        ImageView SwipeFingerIV = new ImageView(getActivity());
        RelativeLayout.LayoutParams rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.CENTER_IN_PARENT);
        SwipeFingerIV.setLayoutParams(rparams);
        SwipeFingerIV.setVisibility(View.INVISIBLE);
        SwipeFingerIV.setImageBitmap(getLDrawableO("swipe_finger"));
        if (layout != null)
            layout.addView(SwipeFingerIV);
        return SwipeFingerIV;
    }

    public void animSwipeFinger2(ImageView iv) {
        animSwipeFinger(iv, 0f, -0.5f);
    }

    public void animSwipeFinger(ImageView iv) {
        animSwipeFinger(iv, -0.7f, -1.2f);
    }

    public void animSwipeFinger(ImageView iv, float from_y, float to_y) {
        try {
            if (iv != null) {
                iv.setVisibility(View.VISIBLE);
                Animation anim = new TranslateAnimation(Animation.RELATIVE_TO_SELF, 0
                        , Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, from_y, Animation.RELATIVE_TO_SELF, to_y);
                anim.setDuration(1500);
                anim.setRepeatMode(Animation.RESTART);
                anim.setRepeatCount(Animation.INFINITE);
                iv.startAnimation(anim);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopSwipeFinger(View iv) {
        try {
            if (iv != null && iv.getVisibility() != View.GONE) {
                iv.setVisibility(View.GONE);
                Animation anim = iv.getAnimation();
                if (anim != null) {
                    anim.cancel();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void animDownTip(View iv, float from_y, float to_y) {
        try {
            if (iv != null) {
                iv.setVisibility(View.VISIBLE);
                Animation anim = new TranslateAnimation(
                        Animation.RELATIVE_TO_SELF, 0,
                        Animation.RELATIVE_TO_SELF, 0,
                        Animation.RELATIVE_TO_SELF, from_y,
                        Animation.RELATIVE_TO_SELF, to_y);
                anim.setDuration(700);
                anim.setRepeatMode(Animation.REVERSE);
                anim.setRepeatCount(Animation.INFINITE);
                iv.startAnimation(anim);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
        if (is_removing || isRemoving()) {
        }
    }

}
