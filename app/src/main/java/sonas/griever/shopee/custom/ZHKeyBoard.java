package sonas.griever.shopee.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import griever.app.tools.GBitmap;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskSys;

public class ZHKeyBoard extends View {

    public static final int INPUT_ZH_PINYIN = 0;
    public static final int INPUT_ENGLISH = 1;
    public static final int INPUT_ENGLISH_ONLY = 2;

    public static final int FIX_FIRST = 500;
    public static final int EVENT_ZH_TONE1 = 32;// SPACE
    public static final int EVENT_ZH_TONE2 = FIX_FIRST + 6;// ˊ
    public static final int EVENT_ZH_TONE3 = FIX_FIRST + 3;// ˇ
    public static final int EVENT_ZH_TONE4 = FIX_FIRST + 4;// ˋ
    public static final int EVENT_ZH_TONE5 = FIX_FIRST + 7;// ˙

    public static final int EVENT_SPACE = 32;
    public static final int EVENT_COMMA = 44;
    public static final int EVENT_SUB = 45;
    public static final int EVENT_PERIOD = 46;
    public static final int EVENT_SLASH = 47;
    public static final int EVENT_UNDER_LINE = 95;
    public static final int EVENT_AT = 64;
    public static final int EVENT_a = 65;
    public static final int EVENT_b = 66;
    public static final int EVENT_c = 67;
    public static final int EVENT_d = 68;
    public static final int EVENT_e = 69;
    public static final int EVENT_f = 70;
    public static final int EVENT_g = 71;
    public static final int EVENT_h = 72;
    public static final int EVENT_i = 73;
    public static final int EVENT_j = 74;
    public static final int EVENT_k = 75;
    public static final int EVENT_l = 76;
    public static final int EVENT_m = 77;
    public static final int EVENT_n = 78;
    public static final int EVENT_o = 79;
    public static final int EVENT_p = 80;
    public static final int EVENT_q = 81;
    public static final int EVENT_r = 82;
    public static final int EVENT_s = 83;
    public static final int EVENT_t = 84;
    public static final int EVENT_u = 85;
    public static final int EVENT_v = 86;
    public static final int EVENT_w = 87;
    public static final int EVENT_x = 88;
    public static final int EVENT_y = 89;
    public static final int EVENT_z = 90;

    public static final int EVENT_NUM_1 = 49;
    public static final int EVENT_NUM_2 = 50;
    public static final int EVENT_NUM_3 = 51;
    public static final int EVENT_NUM_4 = 52;
    public static final int EVENT_NUM_5 = 53;
    public static final int EVENT_NUM_6 = 54;
    public static final int EVENT_NUM_7 = 55;
    public static final int EVENT_NUM_8 = 56;
    public static final int EVENT_NUM_9 = 57;
    public static final int EVENT_NUM_0 = 48;

    public static final int EVENT_BACK = 8;

    public static final int EVENT_ESC = 27;
    public static final int EVENT_CAPS_LOCK = 128;
    public static final int EVENT_CHANGE = 129;
    public static final int EVENT_CLEAN = 132;
    public static final int EVENT_S_CHAR = 133;

    public static final int EVENT_SHOW_KEYBOARD = 130;
    public static final int EVENT_HIDE_KEYBOARD = 131;

    private Paint mPaint;
    private Paint mBorderPaint;
    private Paint mBGPaint;
    private Paint mTextPaint;

    // static final int border = 10;

    private OnZHKeyBoardTouchListener mListener;

    private List<ZHKeyPad> mENPadList = new ArrayList<ZHKeyPad>();
    private List<ZHKeyPad> mZHPadList = new ArrayList<ZHKeyPad>();

    private ZHKeyPad NowTouchKeyPad;

    public boolean isENShowNum;
    private boolean CapsLock = true;

    public int InputType = INPUT_ZH_PINYIN;

    public void setOnZHKeyBoardTouchListener(OnZHKeyBoardTouchListener listener) {
        mListener = listener;
    }

    private int BackgroundColor = Color.WHITE;
    private int ButtonTextNormalColor = Color.parseColor("#000000");
    private int ButtonTextPressedColor = Color.WHITE;
    private int ButtonBGNormalColor = Color.WHITE;
    private int ButtonBGHighLightColor = 0xFFFF8C00;
    private int ButtonBGPressedColor = Color.parseColor("#000000");
    private int ButtonBorderNormalColor = Color.parseColor("#000000");
    private int ButtonBorderPressedColor = Color.parseColor("#000000");
    private float ButtonBorderRadius = 4;

    public ZHKeyBoard(Context context) {
        super(context);
        // setLayerType(View.LAYER_TYPE_HARDWARE, null);
        mPaint = new Paint();
        mPaint.setColor(Color.WHITE);
        mPaint.setTextSize(24);
        mPaint.setAntiAlias(true);

        mBorderPaint = new Paint();
        mBorderPaint.setColor(Color.BLACK);
        mBorderPaint.setAntiAlias(true);
        mBorderPaint.setStyle(Paint.Style.STROKE);
        // mBorderPaint.setStrokeWidth(0.25f);
        mBorderPaint.setStrokeMiter(10);
        mBorderPaint.setStrokeJoin(Paint.Join.ROUND);
        // mBorderPaint.setStrokeMiter(miter)

        mTextPaint = new Paint();
        mTextPaint.setColor(Color.BLACK);
        if (Build.VERSION.SDK_INT >= 23) {
            mTextPaint.setTextSize(GSet.getScaleFloat(32));
        } else {
            mTextPaint.setTextSize(GSet.getScaleFloat(24));
        }
        mTextPaint.setAntiAlias(true);
        // mTextPaint.setTypeface(Typeface.DEFAULT_BOLD);

    }

    public void setInputType(int type) {
        InputType = type;
    }

    public void setENShowNum(boolean show) {
        isENShowNum = show;
    }

    public void reset() {
        // requestLayout();
        invalidate();
    }

    public static int getKBWidth() {
        int w = GSet.ScreenWidth;
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_LANDSCAPE:
                break;
            case KioskSys.MT_PORTRAIT:
            default:
                w = GSet.ScreenHeight;
                break;
        }

        switch (ICheckApplication.Param_ShowKeyBoardMode) {
            case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                int screen_w = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenWidth
                        : GSet.ScreenHeight;
                w = screen_w / 2;
                break;
            default:
                break;
        }

        return w;
    }

    public static float getKBHScale() {
        float h_scale = 1.2f;
        switch (ICheckApplication.getMachineType()) {
            case KioskSys.MT_LANDSCAPE:
                if (Build.VERSION.SDK_INT >= 23) {
                    h_scale = 0.5f;
                } else {
                    h_scale = 0.6f;
                }
                break;
            case KioskSys.MT_PORTRAIT:
            default:
                break;
        }
        switch (ICheckApplication.Param_ShowKeyBoardMode) {
            case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                h_scale = 1f;
                break;
            default:
                break;
        }
        return h_scale;
    }

    private void drawEN() {
        if (mENPadList.size() <= 0) {
            int w_border = GSet.getMargin(5);
            int h_border = GSet.getMargin(5);
            int w = getKBWidth();
            float h_scale = getKBHScale();
            // int h = getHeight();
            float total_col = 10;
            float total_row = 5;
            float col_w = (w - (total_col + 1) * w_border) / total_col;
            // float col_h = (h - (row + 1) * border) / row;
            float col_h = col_w * h_scale;
            float offset = w_border;

            System.out.println("w:" + w + ",w_border:" + w_border + ",col_w:"
                    + col_w);

            int row = 0;
            // ROW1
            if (isENShowNum) {
                row++;
                for (int i = 0; i < 10; i++) {
                    int event = EVENT_NUM_1 + i;
                    if (i == 9) {
                        event -= 10;
                    }
                    mENPadList.add(new ZHKeyPad(
                            offset + w_border * (i) + col_w * i,// x
                            h_border * row + col_h * (row - 1),// y
                            col_w,// w
                            col_h,// h
                            event));
                }

            }

            // ROW2
            row++;
            mENPadList.add(new ZHKeyPad(offset + w_border * (0) + col_w * 0,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_q));
            mENPadList.add(new ZHKeyPad(offset + w_border * (1) + col_w * 1,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_w));
            mENPadList.add(new ZHKeyPad(offset + w_border * (2) + col_w * 2,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_e));
            mENPadList.add(new ZHKeyPad(offset + w_border * (3) + col_w * 3,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_r));
            mENPadList.add(new ZHKeyPad(offset + w_border * (4) + col_w * 4,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_t));
            mENPadList.add(new ZHKeyPad(offset + w_border * (5) + col_w * 5,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_y));
            mENPadList.add(new ZHKeyPad(offset + w_border * (6) + col_w * 6,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_u));
            mENPadList.add(new ZHKeyPad(offset + w_border * (7) + col_w * 7,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_i));
            mENPadList.add(new ZHKeyPad(offset + w_border * (8) + col_w * 8,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_o));
            mENPadList.add(new ZHKeyPad(offset + w_border * (9) + col_w * 9,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_p));

            // ROW3
            row++;
            mENPadList.add(new ZHKeyPad(offset + w_border * (0) + col_w * 0,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_a));
            mENPadList.add(new ZHKeyPad(offset + w_border * (1) + col_w * 1,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_s));
            mENPadList.add(new ZHKeyPad(offset + w_border * (2) + col_w * 2,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_d));
            mENPadList.add(new ZHKeyPad(offset + w_border * (3) + col_w * 3,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_f));
            mENPadList.add(new ZHKeyPad(offset + w_border * (4) + col_w * 4,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_g));
            mENPadList.add(new ZHKeyPad(offset + w_border * (5) + col_w * 5,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_h));
            mENPadList.add(new ZHKeyPad(offset + w_border * (6) + col_w * 6,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_j));
            mENPadList.add(new ZHKeyPad(offset + w_border * (7) + col_w * 7,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_k));
            mENPadList.add(new ZHKeyPad(offset + w_border * (8) + col_w * 8,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_l));
            // mENPadList.add(new ZHKeyPad(offset + w_border * (9) + col_w * 9,
            // h_border * row + col_h * (row - 1), col_w, col_h,
            // EVENT_SLASH));

            // ROW4
            row++;
            mENPadList.add(new ZHKeyPad(offset + w_border * (0) + col_w * 0,
                    h_border * row + col_h * (row - 1), col_w, col_h, GBitmap
                    .getResSoftBitmap(getContext(),
                            R.drawable.caps_lock_normal), GBitmap
                    .getResSoftBitmap(getContext(),
                            R.drawable.caps_lock_pressed),
                    EVENT_CAPS_LOCK));
            mENPadList.add(new ZHKeyPad(offset + w_border * (1) + col_w * 1,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_z));
            mENPadList.add(new ZHKeyPad(offset + w_border * (2) + col_w * 2,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_x));
            mENPadList.add(new ZHKeyPad(offset + w_border * (3) + col_w * 3,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_c));
            mENPadList.add(new ZHKeyPad(offset + w_border * (4) + col_w * 4,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_v));
            mENPadList.add(new ZHKeyPad(offset + w_border * (5) + col_w * 5,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_b));
            mENPadList.add(new ZHKeyPad(offset + w_border * (6) + col_w * 6,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_n));
            mENPadList.add(new ZHKeyPad(offset + w_border * (7) + col_w * 7,
                    h_border * row + col_h * (row - 1), col_w, col_h, EVENT_m));
            // mENPadList
            // .add(new ZHKeyPad(offset + w_border * (8) + col_w * 8,
            // h_border * row + col_h * (row - 1), col_w, col_h,
            // EVENT_AT));
            mENPadList.add(new ZHKeyPad(offset + w_border * (8) + col_w * 8,
                    h_border * row + col_h * (row - 1), col_w * 2 + w_border
                    * 1, col_h, GBitmap.getResSoftBitmap(getContext(),
                    R.drawable.keyboard_delete_normal), GBitmap
                    .getResSoftBitmap(getContext(),
                            R.drawable.keyboard_delete_pressed),
                    EVENT_BACK));

            // ROW5
            row++;
            mENPadList.add(new ZHKeyPad(offset + w_border * (0) + col_w * 0,
                    h_border * row + col_h * (row - 1), col_w * 2 + w_border
                    * 1, col_h, GBitmap.getResSoftBitmap(getContext(),
                    R.drawable.keyboard_lang_normal), GBitmap
                    .getResSoftBitmap(getContext(),
                            R.drawable.keyboard_lang_pressed),
                    EVENT_CHANGE));

            mENPadList
                    .add(new ZHKeyPad(offset + w_border * (2) + col_w * 2,
                            h_border * row + col_h * (row - 1), col_w, col_h,
                            EVENT_SUB));
            // mENPadList
            // .add(new ZHKeyPad(offset + w_border * (3) + col_w * 3,
            // h_border * row + col_h * (row - 1), col_w, col_h,
            // EVENT_UNDER_LINE));
            // mENPadList.add(new ZHKeyPad(offset + w_border * (4) + col_w * 4,
            // h_border * row + col_h * (row - 1), col_w, col_h,
            // EVENT_PERIOD));
            mENPadList.add(new ZHKeyPad(offset + w_border * (3) + col_w * 3,
                    h_border * row + col_h * (row - 1), col_w * 5 + w_border
                    * 4, col_h, "space", EVENT_SPACE));
            // mENPadList.add(new ZHKeyPad(offset + w_border * (4) + col_w * 4,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_g));
            // mENPadList.add(new ZHKeyPad(offset + w_border * (5) + col_w * 5,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_h));
            // mENPadList.add(new ZHKeyPad(offset + w_border * (6) + col_w * 6,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_j));
            // mENPadList.add(new ZHKeyPad(offset + w_border * (7) + col_w * 7,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_k));
            // mENPadList.add(new ZHKeyPad(offset + w_border * (8) + col_w * 8,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_l));
            mENPadList.add(new ZHKeyPad(offset + w_border * (8) + col_w * 8,
                    h_border * row + col_h * (row - 1), col_w * 2 + w_border
                    * 1, col_h, "OK", EVENT_ESC));
        }
    }

    private void drawZH() {
        if (mZHPadList.size() <= 0) {
            int w_border = GSet.getMargin(5);
            int h_border = GSet.getMargin(5);

            int w = getKBWidth();
            float h_scale = getKBHScale();
            // int h = getHeight();
            float total_col = 10;
            float total_row = 5;
            float col_w = (w - (total_col + 1) * w_border) / total_col;
            // float col_h = (h - (row + 1) * border) / row;
            float col_h = col_w * h_scale;
            float offset = w_border;

            int row = 0;
            for (int i = 0; i < 40; i++) {
                mZHPadList.add(new ZHKeyPad(offset + (w_border + col_w)
                        * (i % 10), h_border * (row) + row * col_h + offset,
                        col_w, col_h, FIX_FIRST + i + 1, true));
                if (i % 10 == 9)
                    row++;
            }
            row = 5;
            mZHPadList.add(new ZHKeyPad(offset + w_border * (0) + col_w * 0,
                    h_border * row + col_h * (row - 1), col_w * 2 + w_border
                    * 1, col_h, GBitmap.getResSoftBitmap(getContext(),
                    R.drawable.keyboard_lang_normal), GBitmap
                    .getResSoftBitmap(getContext(),
                            R.drawable.keyboard_lang_pressed),
                    EVENT_CHANGE));
            mZHPadList.add(new ZHKeyPad(offset + w_border * (2) + col_w * 2,
                    h_border * row + col_h * (row - 1), col_w, col_h,
                    FIX_FIRST + 41, true));
            mZHPadList
                    .add(new ZHKeyPad(offset + w_border * (3) + col_w * 3,
                            h_border * row + col_h * (row - 1), col_w, col_h,
                            EVENT_SUB));
            mZHPadList.add(new ZHKeyPad(offset + w_border * (4) + col_w * 4,
                    h_border * row + col_h * (row - 1), col_w * 2 + w_border
                    * 1, col_h, "space", EVENT_SPACE));
            mZHPadList.add(new ZHKeyPad(offset + w_border * (6) + col_w * 6,
                    h_border * row + col_h * (row - 1), col_w * 2 + w_border
                    * 1, col_h, GBitmap.getResSoftBitmap(getContext(),
                    R.drawable.keyboard_delete_normal), GBitmap
                    .getResSoftBitmap(getContext(),
                            R.drawable.keyboard_delete_pressed),
                    EVENT_BACK));
            mZHPadList.add(new ZHKeyPad(offset + w_border * (8) + col_w * 8,
                    h_border * row + col_h * (row - 1), col_w * 2 + w_border
                    * 1, col_h, "OK", EVENT_ESC));

        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawColor(Color.WHITE);
        List<ZHKeyPad> list = null;
        switch (InputType) {
            case INPUT_ENGLISH:
            case INPUT_ENGLISH_ONLY: {
//                int w_border = GSet.getMargin(5);
//                int h_border = GSet.getMargin(5);
//                int w = getKBWidth();
//                float h_scale = getKBHScale();
//                // int h = getHeight();
//                float total_col = 10;
//                float total_row = 5;
//                float col_w = (w - (total_col + 1) * w_border) / total_col;
//                // float col_h = (h - (row + 1) * border) / row;
//                float col_h = col_w * h_scale;
//                float offset = w_border;
//                Paint p = new Paint();
//                p.setColor(Color.WHITE);
//                p.setStyle(Paint.Style.FILL);
//                canvas.drawRect(0, col_h, 1920, 1920, p);
                drawEN();
                list = mENPadList;
                break;
            }
            case INPUT_ZH_PINYIN: {
                drawZH();
                list = mZHPadList;
                break;
            }
            default:
                return;
        }

        for (ZHKeyPad obj : list) {
            switch (InputType) {
                case INPUT_ENGLISH_ONLY:
                    if (obj.EventCode == EVENT_CHANGE)
                        continue;
                    break;
                default:
                    break;
            }
            obj.draw(canvas);
        }

    }

    private void onTouchChange(boolean touch) {
        NowTouchKeyPad.isTouched = touch;
        postInvalidate((int) NowTouchKeyPad.X - 5, (int) NowTouchKeyPad.Y - 5,
                (int) NowTouchKeyPad.getWidthPoint() + 5,
                (int) NowTouchKeyPad.getHeightPoint() + 5);
    }

    private void refreshKeyboard() {
        requestLayout();
        invalidate();
    }

    public void changeCapsLock() {
        CapsLock = !CapsLock;
        refreshKeyboard();
    }

    public boolean changeLang(int type) {
        if (InputType != type) {
            InputType = type;
            refreshKeyboard();
            return true;
        }
        return false;
    }

    public boolean changeLang() {
        switch (InputType) {
            case INPUT_ENGLISH:
            case INPUT_ENGLISH_ONLY:
                changeLang(INPUT_ZH_PINYIN);
                break;
            case INPUT_ZH_PINYIN:
                changeLang(INPUT_ENGLISH);
                break;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        List<ZHKeyPad> list = null;
        switch (InputType) {
            case INPUT_ENGLISH:
            case INPUT_ENGLISH_ONLY:
                list = mENPadList;
                break;
            case INPUT_ZH_PINYIN:
                list = mZHPadList;
                break;
            default:
                return true;
        }
        switch (event.getAction() & event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // System.out.println("ACTION_DOWN");
                for (ZHKeyPad obj : list) {
                    if (obj.EventCode == -1) {
                        continue;
                    }
                    switch (InputType) {
                        case INPUT_ENGLISH_ONLY:
                            if (obj.EventCode == EVENT_CHANGE)
                                continue;
                            break;
                        default:
                            break;
                    }
                    if (obj.isOnTouch(event)) {
                        switch (obj.EventCode) {
                            case EVENT_CHANGE:
                                // switch (InputType) {
                                // case INPUT_ENGLISH:
                                // InputType = INPUT_ZH_PINYIN;
                                // refreshKeyboard();
                                // break;
                                // case INPUT_ZH_PINYIN:
                                // InputType = INPUT_ENGLISH;
                                // refreshKeyboard();
                                // break;
                                // }
                                // if (mListener != null) {
                                // mListener.OnKeyBoardTouch(obj);
                                // }
                                // return false;
                                break;
                            case EVENT_ESC:
                                break;
                            default:
                                break;
                        }
                        NowTouchKeyPad = obj;
                        onTouchChange(true);
                        // if (obj.EventCode == EVENT_ESC) {
                        // onTouchChange(false);
                        // NowTouchKeyPad = null;
                        // return false;
                        // }
                        break;
                    }
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (NowTouchKeyPad != null) {
                    if (!NowTouchKeyPad.isOnTouch(event)) {
                        onTouchChange(false);
                        NowTouchKeyPad = null;
                    }
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (NowTouchKeyPad != null) {
                    onTouchChange(false);
                    if (mListener != null) {
                        mListener.OnKeyBoardTouch(NowTouchKeyPad);
                    }
                    NowTouchKeyPad = null;
                }
                return true;
        }

        return super.onTouchEvent(event);
        // return false;
    }

    public interface OnZHKeyBoardTouchListener {
        void OnKeyBoardTouch(ZHKeyPad event);
    }

    private boolean isEscHighLight;

    public void changeEscHighLight(boolean change) {
        try {
            if (isEscHighLight == change) {
                return;
            }
            isEscHighLight = change;
            postInvalidate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public class ZHKeyPad {
        final static int TYPE_TEXT = 1;
        final static int TYPE_IMAGE = 2;

        public float X;
        public float Y;
        public float Width;
        public float Height;
        public int ShowType;
        public Bitmap ImageNormal;
        public Bitmap ImagePressed;
        public String Text;
        public int EventCode;
        public boolean isTouched;
        public RectF RectBox;

        public ZHKeyPad() {
        }

        public ZHKeyPad(float x, float y, float w, float h, int code) {
            this(x, y, w, h, "" + (char) code, code);
        }

        public ZHKeyPad(float x, float y, float w, float h, int code, boolean zh) {
            this(x, y, w, h, zh ? getZHChar(code) : ("" + (char) code), code);
        }

        public ZHKeyPad(float x, float y, float w, float h, String text,
                        int code) {
            this(x, y, w, h, TYPE_TEXT, text, null, null, code);
        }

        public ZHKeyPad(float x, float y, float w, float h, Bitmap img_normal,
                        Bitmap img_pressed, int code) {
            this(x, y, w, h, TYPE_IMAGE, null, img_normal, img_pressed, code);
        }

        public ZHKeyPad(float x, float y, float w, float h, int type,
                        String text, Bitmap img_normal, Bitmap img_pressed, int code) {
            X = x;
            Y = y;
            Width = w;
            Height = h;
            ShowType = type;
            Text = text;
            ImageNormal = img_normal;
            ImagePressed = img_pressed;
            EventCode = code;
            RectBox = new RectF(X, Y, X + Width, Y + Height);
        }

        public void draw(Canvas canvas) {
            if (isEscHighLight && EventCode == EVENT_ESC) {
                mPaint.setColor(isTouched ? ButtonBGPressedColor
                        : ButtonBGHighLightColor);
            } else {
                mPaint.setColor(isTouched ? ButtonBGPressedColor
                        : ButtonBGNormalColor);
            }
            // canvas.drawRect(X, Y, X + Width, Y + Height, mPaint);
            canvas.drawRoundRect(RectBox, ButtonBorderRadius,
                    ButtonBorderRadius, mPaint);

            mBorderPaint.setColor(isTouched ? ButtonBorderPressedColor
                    : ButtonBorderNormalColor);
            // canvas.drawRect(X, Y, X + Width, Y + Height, mBorderPaint);
            canvas.drawRoundRect(RectBox, ButtonBorderRadius,
                    ButtonBorderRadius, mBorderPaint);

            switch (ShowType) {
                case TYPE_TEXT:
                    if (Text != null) {
                        if (EventCode >= EVENT_a && EventCode <= EVENT_z) {
                            Text = CapsLock ? Text.toUpperCase() : Text
                                    .toLowerCase();
                        }
                        Rect str_rect = new Rect();
                        mTextPaint.setColor(isTouched ? ButtonTextPressedColor
                                : ButtonTextNormalColor);
                        mTextPaint.getTextBounds(Text, 0, Text.length(), str_rect);
                        int str_w = str_rect.right - str_rect.left;
                        int str_h = str_rect.bottom - str_rect.top;
                        canvas.drawText(Text, X + (Width - str_w) / 2, Y
                                + (Height - str_h) / 2 + str_h, mTextPaint);
                    }
                    break;
                case TYPE_IMAGE:
                    Bitmap Image = null;
                    if (isTouched) {
                        Image = ImagePressed;
                    } else {
                        Image = ImageNormal;
                    }
                    if (Image != null) {
                        // Rect str_rect = new Rect();
                        float w = Image.getWidth();
                        float h = Image.getHeight();
                        switch (ICheckApplication.getMachineType()) {
                            case KioskSys.MT_LANDSCAPE: {
                                w = w / 1.5f;
                                h = h / 1.5f;
                                float x_offset = (Width - w) / 2;
                                float y_offset = (Height - h) / 2;
                                canvas.drawBitmap(Image, null, new RectF(X + x_offset,
                                        Y + y_offset, X + w + x_offset, Y + h
                                        + y_offset), mTextPaint);
                                break;
                            }
                            case KioskSys.MT_PORTRAIT:
                            default: {
                                float x_offset = (Width - w) / 2;
                                float y_offset = (Height - h) / 2;
                                canvas.drawBitmap(Image, null, new RectF(X + x_offset,
                                        Y + y_offset, X + w + x_offset, Y + h
                                        + y_offset), mTextPaint);
                                break;
                            }
                        }

                    }
                    break;
            }

        }

        public boolean isOnTouch(MotionEvent event) {
            return event.getX() > X && event.getX() < (X + Width)
                    && event.getY() > Y && event.getY() < (Y + Height);
        }

        public float getWidthPoint() {
            return X + Width;
        }

        public float getHeightPoint() {
            return Y + Height;
        }

    }

    public static String getZHChar(int first) {
        switch (first) {
            case FIX_FIRST + 1:
                return "ㄅ";
            case FIX_FIRST + 2:
                return "ㄉ";
            case FIX_FIRST + 3:
                return "ˇ";
            case FIX_FIRST + 4:
                return "ˋ";
            case FIX_FIRST + 5:
                return "ㄓ";
            case FIX_FIRST + 6:
                return "ˊ";
            case FIX_FIRST + 7:
                return "˙";
            case FIX_FIRST + 8:
                return "ㄚ";
            case FIX_FIRST + 9:
                return "ㄞ";
            case FIX_FIRST + 10:
                return "ㄢ";
            //
            case FIX_FIRST + 11:
                return "ㄆ";
            case FIX_FIRST + 12:
                return "ㄊ";
            case FIX_FIRST + 13:
                return "ㄍ";
            case FIX_FIRST + 14:
                return "ㄐ";
            case FIX_FIRST + 15:
                return "ㄔ";
            case FIX_FIRST + 16:
                return "ㄗ";
            case FIX_FIRST + 17:
                return "ㄧ";
            case FIX_FIRST + 18:
                return "ㄛ";
            case FIX_FIRST + 19:
                return "ㄟ";
            case FIX_FIRST + 20:
                return "ㄣ";
            //
            case FIX_FIRST + 21:
                return "ㄇ";
            case FIX_FIRST + 22:
                return "ㄋ";
            case FIX_FIRST + 23:
                return "ㄎ";
            case FIX_FIRST + 24:
                return "ㄑ";
            case FIX_FIRST + 25:
                return "ㄕ";
            case FIX_FIRST + 26:
                return "ㄘ";
            case FIX_FIRST + 27:
                return "ㄨ";
            case FIX_FIRST + 28:
                return "ㄜ";
            case FIX_FIRST + 29:
                return "ㄠ";
            case FIX_FIRST + 30:
                return "ㄤ";
            //
            case FIX_FIRST + 31:
                return "ㄈ";
            case FIX_FIRST + 32:
                return "ㄌ";
            case FIX_FIRST + 33:
                return "ㄏ";
            case FIX_FIRST + 34:
                return "ㄒ";
            case FIX_FIRST + 35:
                return "ㄖ";
            case FIX_FIRST + 36:
                return "ㄙ";
            case FIX_FIRST + 37:
                return "ㄩ";
            case FIX_FIRST + 38:
                return "ㄝ";
            case FIX_FIRST + 39:
                return "ㄡ";
            case FIX_FIRST + 40:
                return "ㄥ";
            //
            case FIX_FIRST + 41:
                return "ㄦ";
            default:
                return "";
        }
    }

    // WG威妥瑪
    public static String getWGPinyin(String str) {
        switch (str) {
            case "ㄅㄚ":
                return "PA";
            case "ㄅㄛ":
                return "PO";
            case "ㄅㄞ":
                return "PAI";
            case "ㄅㄟ":
                return "PEI";
            case "ㄅㄠ":
                return "PAO";
            case "ㄅㄢ":
                return "PAN";
            case "ㄅㄣ":
                return "PEN";
            case "ㄅㄤ":
                return "PANG";
            case "ㄅㄥ":
                return "PENG";
            case "ㄅㄧ":
                return "PI";
            case "ㄅㄧㄝ":
                return "PIEH";
            case "ㄅㄧㄠ":
                return "PIAO";
            case "ㄅㄧㄢ":
                return "PIEN";
            case "ㄅㄧㄣ":
                return "PIN";
            case "ㄅㄧㄥ":
                return "PING";
            case "ㄅㄨ":
                return "PU";
            case "ㄆㄚ":
                return "PA";
            case "ㄆㄛ":
                return "PO";
            case "ㄆㄞ":
                return "PAI";
            case "ㄆㄟ":
                return "PEI";
            case "ㄆㄠ":
                return "PAO";
            case "ㄆㄡ":
                return "POU";
            case "ㄆㄢ":
                return "PAN";
            case "ㄆㄣ":
                return "PEN";
            case "ㄆㄤ":
                return "PANG";
            case "ㄆㄥ":
                return "PENG";
            case "ㄆㄧ":
                return "PI";
            case "ㄆㄧㄝ":
                return "PIEH";
            case "ㄆㄧㄠ":
                return "PIAO";
            case "ㄆㄧㄢ":
                return "PIEN";
            case "ㄆㄧㄣ":
                return "PIN";
            case "ㄆㄧㄥ":
                return "PING";
            case "ㄆㄨ":
                return "PU";
            case "ㄇㄚ":
                return "MA";
            case "ㄇㄛ":
                return "MO";
            case "ㄇㄞ":
                return "MAI";
            case "ㄇㄟ":
                return "MEI";
            case "ㄇㄠ":
                return "MAO";
            case "ㄇㄡ":
                return "MOU";
            case "ㄇㄢ":
                return "MAN";
            case "ㄇㄣ":
                return "MEN";
            case "ㄇㄤ":
                return "MANG";
            case "ㄇㄥ":
                return "MENG";
            case "ㄇㄧ":
                return "MI";
            case "ㄇㄧㄝ":
                return "MIEH";
            case "ㄇㄧㄠ":
                return "MIAO";
            case "ㄇㄧㄡ":
                return "MIU";
            case "ㄇㄧㄢ":
                return "MIEN";
            case "ㄇㄧㄣ":
                return "MIN";
            case "ㄇㄧㄥ":
                return "MING";
            case "ㄇㄨ":
                return "MU";
            case "ㄈㄚ":
                return "FA";
            case "ㄈㄛ":
                return "FO";
            case "ㄈㄟ":
                return "FEI";
            case "ㄈㄡ":
                return "FOU";
            case "ㄈㄢ":
                return "FAN";
            case "ㄈㄣ":
                return "FEN";
            case "ㄈㄤ":
                return "FANG";
            case "ㄈㄥ":
                return "FENG";
            case "ㄈㄨ":
                return "FU";
            case "ㄉㄚ":
                return "TA";
            case "ㄉㄜ":
                return "TE";
            case "ㄉㄞ":
                return "TAI";
            case "ㄉㄟ":
                return "TEI";
            case "ㄉㄠ":
                return "TAO";
            case "ㄉㄡ":
                return "TOU";
            case "ㄉㄢ":
                return "TAN";
            case "ㄉㄤ":
                return "TANG";
            case "ㄉㄥ":
                return "TENG";
            case "ㄉㄧ":
                return "TI";
            case "ㄉㄧㄝ":
                return "TIEH";
            case "ㄉㄧㄠ":
                return "TIAO";
            case "ㄉㄧㄡ":
                return "TIU";
            case "ㄉㄧㄢ":
                return "TIEN";
            case "ㄉㄧㄥ":
                return "TING";
            case "ㄉㄨ":
                return "TU";
            case "ㄉㄨㄛ":
                return "TO";
            case "ㄉㄨㄟ":
                return "TUI";
            case "ㄉㄨㄢ":
                return "TUAN";
            case "ㄉㄨㄣ":
                return "TUN";
            case "ㄉㄨㄥ":
                return "TUNG";
            case "ㄊㄚ":
                return "TA";
            case "ㄊㄜ":
                return "TE";
            case "ㄊㄞ":
                return "TAI";
            case "ㄊㄠ":
                return "TAO";
            case "ㄊㄡ":
                return "TOU";
            case "ㄊㄢ":
                return "TAN";
            case "ㄊㄤ":
                return "TANG";
            case "ㄊㄥ":
                return "TENG";
            case "ㄊㄧ":
                return "TI";
            case "ㄊㄧㄝ":
                return "TIEH";
            case "ㄊㄧㄠ":
                return "TIAO";
            case "ㄊㄧㄢ":
                return "TIEN";
            case "ㄊㄧㄥ":
                return "TING";
            case "ㄊㄨ":
                return "TU";
            case "ㄊㄨㄛ":
                return "TO";
            case "ㄊㄨㄟ":
                return "TUI";
            case "ㄊㄨㄢ":
                return "TUAN";
            case "ㄊㄨㄣ":
                return "TUN";
            case "ㄊㄨㄥ":
                return "TUNG";
            case "ㄋㄚ":
                return "NA";
            case "ㄋㄞ":
                return "NAI";
            case "ㄋ":
                return "NEI";
            case "ㄋㄠ":
                return "NAO";
            case "ㄋㄡ":
                return "NOU";
            case "ㄋㄢ":
                return "NAN";
            case "ㄋㄣ":
                return "NEN";
            case "ㄋㄤ":
                return "NANG";
            case "ㄋㄥ":
                return "NENG";
            case "ㄋㄧ":
                return "NI";
            case "ㄋㄧㄝ":
                return "NIEH";
            case "ㄋㄧㄠ":
                return "NIAO";
            case "ㄋㄧㄡ":
                return "NIU";
            case "ㄋㄧㄢ":
                return "NIEN";
            case "ㄋㄧㄣ":
                return "NIN";
            case "ㄋㄧㄤ":
                return "NIANG";
            case "ㄋㄧㄥ":
                return "NING";
            case "ㄋㄨ":
                return "NU";
            case "ㄋㄨㄛ":
                return "NO";
            case "ㄋㄨㄢ":
                return "NUAN";
            case "ㄋㄨㄣ":
                return "NUN";
            case "ㄋㄨㄥ":
                return "NUNG";
            case "ㄋㄩ":
                return "NU";
            case "ㄋㄩㄝ":
                return "NUEH";
            case "ㄌㄚ":
                return "LA";
            case "ㄌㄜ":
                return "LE";
            case "ㄌㄞ":
                return "LAI";
            case "ㄌㄟ":
                return "LEI";
            case "ㄌㄠ":
                return "LAO";
            case "ㄌㄡ":
                return "LOU";
            case "ㄌㄢ":
                return "LAN";
            case "ㄌㄤ":
                return "LANG";
            case "ㄌㄥ":
                return "LENG";
            case "ㄌㄧ":
                return "LI";
            case "ㄌㄧㄚ":
                return "LIA";
            case "ㄌㄧㄝ":
                return "LIEH";
            case "ㄌㄧㄠ":
                return "LIAO";
            case "ㄌㄧㄡ":
                return "LIU";
            case "ㄌㄧㄢ":
                return "LIEN";
            case "ㄌㄧㄣ":
                return "LIN";
            case "ㄌㄧㄤ":
                return "LIANG";
            case "ㄌㄧㄥ":
                return "LING";
            case "ㄌㄨ":
                return "LU";
            case "ㄌㄨㄛ":
                return "LO";
            case "ㄌㄨㄢ":
                return "LUAN";
            case "ㄌㄨㄣ":
                return "LUN";
            case "ㄌㄨㄥ":
                return "LUNG";
            case "ㄌㄩ":
                return "LU";
            case "ㄌㄩㄝ":
                return "LUEH";
            case "ㄌㄩㄢ":
                return "LUAN";
            case "ㄍㄚ":
                return "KA";
            case "ㄍㄜ":
                return "KE";
            case "ㄍㄞ":
                return "KAI";
            case "ㄍㄟ":
                return "KEI";
            case "ㄍㄠ":
                return "KAO";
            case "ㄍㄡ":
                return "KOU";
            case "ㄍㄢ":
                return "KAN";
            case "ㄍㄣ":
                return "KEN";
            case "ㄍㄤ":
                return "KANG";
            case "ㄍㄥ":
                return "KENG";
            case "ㄍㄨ":
                return "KU";
            case "ㄍㄨㄚ":
                return "KUA";
            case "ㄍㄨㄛ":
                return "KUO";
            case "ㄍㄨㄞ":
                return "KUAI";
            case "ㄍㄨㄟ":
                return "KUEI";
            case "ㄍㄨㄢ":
                return "KUAN";
            case "ㄍㄨㄣ":
                return "KUN";
            case "ㄍㄨㄤ":
                return "KUANG";
            case "ㄍㄨㄥ":
                return "KUNG";
            case "ㄎㄚ":
                return "KA";
            case "ㄎㄜ":
                return "KE";
            case "ㄎㄞ":
                return "KAI";
            case "ㄎㄠ":
                return "KAO";
            case "ㄎㄡ":
                return "KOU";
            case "ㄎㄢ":
                return "KAN";
            case "ㄎㄣ":
                return "KEN";
            case "ㄎㄤ":
                return "KANG";
            case "ㄎㄥ":
                return "KENG";
            case "ㄎㄨ":
                return "KU";
            case "ㄎㄨㄚ":
                return "KUA";
            case "ㄎㄨㄛ":
                return "KUO";
            case "ㄎㄨㄞ":
                return "KUAI";
            case "ㄎㄨㄟ":
                return "KUEI";
            case "ㄎㄨㄢ":
                return "KUAN";
            case "ㄎㄨㄣ":
                return "KUN";
            case "ㄎㄨㄤ":
                return "KUANG";
            case "ㄎㄨㄥ":
                return "KUNG";
            case "ㄏㄚ":
                return "HA";
            case "ㄏㄜ":
                return "HE";
            case "ㄏㄞ":
                return "HAI";
            case "ㄏㄟ":
                return "HEI";
            case "ㄏㄠ":
                return "HAO";
            case "ㄏㄡ":
                return "HOU";
            case "ㄏㄢ":
                return "HAN";
            case "ㄏㄣ":
                return "HEN";
            case "ㄏㄤ":
                return "HANG";
            case "ㄏㄥ":
                return "HENG";
            case "ㄏㄨ":
                return "HU";
            case "ㄏㄨㄚ":
                return "HUA";
            case "ㄏㄨㄛ":
                return "HUO";
            case "ㄏㄨㄞ":
                return "HUAI";
            case "ㄏㄨㄟ":
                return "HUI";
            case "ㄏㄨㄢ":
                return "HUAN";
            case "ㄏㄨㄣ":
                return "HUN";
            case "ㄏㄨㄤ":
                return "HUANG";
            case "ㄏㄨㄥ":
                return "HUNG";
            case "ㄐㄧ":
                return "CHI";
            case "ㄐㄧㄚ":
                return "CHIA";
            case "ㄐㄧㄝ":
                return "CHIEH";
            case "ㄐㄧㄠ":
                return "CHIAO";
            case "ㄐㄧㄡ":
                return "CHIU";
            case "ㄐㄧㄢ":
                return "CHIEN";
            case "ㄐㄧㄣ":
                return "CHIN";
            case "ㄐㄧㄤ":
                return "CHIANG";
            case "ㄐㄧㄥ":
                return "CHING";
            case "ㄐㄩ":
                return "CHU";
            case "ㄐㄩㄝ":
                return "CHUEH";
            case "ㄐㄩㄢ":
                return "CHUAN";
            case "ㄐㄩㄣ":
                return "CHUN";
            case "ㄐㄩㄥ":
                return "CHIUNG";
            case "ㄑㄧ":
                return "CHI";
            case "ㄑㄧㄚ":
                return "CHIA";
            case "ㄑㄧㄝ":
                return "CHIEH";
            case "ㄑㄧㄠ":
                return "CHIAO";
            case "ㄑㄧㄡ":
                return "CHIU";
            case "ㄑㄧㄢ":
                return "CHIEN";
            case "ㄑㄧㄣ":
                return "CHIN";
            case "ㄑㄧㄤ":
                return "CHIANG";
            case "ㄑㄧㄥ":
                return "CHING";
            case "ㄑㄩ":
                return "CHU";
            case "ㄑㄩㄝ":
                return "CHUEH";
            case "ㄑㄩㄢ":
                return "CHUAN";
            case "ㄑㄩㄣ":
                return "CHUN";
            case "ㄑㄩㄥ":
                return "CHIUNG";
            case "ㄒㄧ":
                return "HSI";
            case "ㄒㄧㄚ":
                return "HSIA";
            case "ㄒㄧㄝ":
                return "HSIEH";
            case "ㄒㄧㄠ":
                return "HSIAO";
            case "ㄒㄧㄡ":
                return "HSIU";
            case "ㄒㄧㄢ":
                return "HSIEN";
            case "ㄒㄧㄣ":
                return "HSIN";
            case "ㄒㄧㄤ":
                return "HSIANG";
            case "ㄒㄧㄥ":
                return "HSING";
            case "ㄒㄩ":
                return "HSU";
            case "ㄒㄩㄝ":
                return "HSUEH";
            case "ㄒㄩㄢ":
                return "HSUAN";
            case "ㄒㄩㄣ":
                return "HSUN";
            case "ㄒㄩㄥ":
                return "HSIUNG";
            case "ㄓ":
                return "CHIH";
            case "ㄓㄚ":
                return "CHA";
            case "ㄓㄜ":
                return "CHE";
            case "ㄓㄞ":
                return "CHAI";
            case "ㄓㄟ":
                return "CHEI";
            case "ㄓㄠ":
                return "CHAO";
            case "ㄓㄡ":
                return "CHOU";
            case "ㄓㄢ":
                return "CHAN";
            case "ㄓㄣ":
                return "CHEN";
            case "ㄓㄤ":
                return "CHANG";
            case "ㄓㄥ":
                return "CHENG";
            case "ㄓㄨ":
                return "CHU";
            case "ㄓㄨㄚ":
                return "CHUA";
            case "ㄓㄨㄛ":
                return "CHO";
            case "ㄓㄨㄞ":
                return "CHUAI";
            case "ㄓㄨㄟ":
                return "CHUI";
            case "ㄓㄨㄢ":
                return "CHUAN";
            case "ㄓㄨㄣ":
                return "CHUN";
            case "ㄓㄨㄤ":
                return "CHUANG";
            case "ㄓㄨㄥ":
                return "CHUNG";
            case "ㄔ":
                return "CHIH";
            case "ㄔㄚ":
                return "CHA";
            case "ㄔㄜ":
                return "CHE";
            case "ㄔㄞ":
                return "CHAI";
            case "ㄔㄠ":
                return "CHAO";
            case "ㄔㄡ":
                return "CHOU";
            case "ㄔㄢ":
                return "CHAN";
            case "ㄔㄣ":
                return "CHEN";
            case "ㄔㄤ":
                return "CHANG";
            case "ㄔㄥ":
                return "CHENG";
            case "ㄔㄨ":
                return "CHU";
            case "ㄔㄨㄚ":
                return "CHUA";
            case "ㄔㄨㄛ":
                return "CHO";
            case "ㄔㄨㄞ":
                return "CHUAI";
            case "ㄔㄨㄟ":
                return "CHUI";
            case "ㄔㄨㄢ":
                return "CHUAN";
            case "ㄔㄨㄣ":
                return "CHUN";
            case "ㄔㄨㄤ":
                return "CHUANG";
            case "ㄔㄨㄥ":
                return "CHUNG";
            case "ㄕ":
                return "SHIH";
            case "ㄕㄚ":
                return "SHA";
            case "ㄕㄜ":
                return "SHE";
            case "ㄕㄞ":
                return "SHAI";
            case "ㄕㄟ":
                return "SHEI";
            case "ㄕㄠ":
                return "SHAO";
            case "ㄕㄡ":
                return "SHOU";
            case "ㄕㄢ":
                return "SHAN";
            case "ㄕㄣ":
                return "SHEN";
            case "ㄕㄤ":
                return "SHANG";
            case "ㄕㄥ":
                return "SHENG";
            case "ㄕㄨ":
                return "SHU";
            case "ㄕㄨㄚ":
                return "SHUA";
            case "ㄕㄨㄛ":
                return "SHUO";
            case "ㄕㄨㄞ":
                return "SHUAI";
            case "ㄕㄨㄟ":
                return "SHUI";
            case "ㄕㄨㄢ":
                return "SHUAN";
            case "ㄕㄨㄣ":
                return "SHUN";
            case "ㄕㄨㄤ":
                return "SHUANG";
            case "ㄖ":
                return "JIH";
            case "ㄖㄜ":
                return "JE";
            case "ㄖㄠ":
                return "JAO";
            case "ㄖㄡ":
                return "JOU";
            case "ㄖㄢ":
                return "JAN";
            case "ㄖㄣ":
                return "JEN";
            case "ㄖㄤ":
                return "JANG";
            case "ㄖㄥ":
                return "JENG";
            case "ㄖㄨ":
                return "JU";
            case "ㄖㄨㄛ":
                return "JO";
            case "ㄖㄨㄟ":
                return "JUI";
            case "ㄖㄨㄢ":
                return "JUAN";
            case "ㄖㄨㄣ":
                return "JUN";
            case "ㄖㄨㄥ":
                return "JUNG";
            case "ㄗ":
                return "TZU";
            case "ㄗㄚ":
                return "TSA";
            case "ㄗㄜ":
                return "TSE";
            case "ㄗㄞ":
                return "TSAI";
            case "ㄗㄟ":
                return "TSEI";
            case "ㄗㄠ":
                return "TSAO";
            case "ㄗㄡ":
                return "TSOU";
            case "ㄗㄢ":
                return "TSAN";
            case "ㄗㄣ":
                return "TSEN";
            case "ㄗㄤ":
                return "TSANG";
            case "ㄗㄥ":
                return "TSENG";
            case "ㄗㄨ":
                return "TSU";
            case "ㄗㄨㄛ":
                return "TSO";
            case "ㄗㄨㄟ":
                return "TSUI";
            case "ㄗㄨㄢ":
                return "TSUAN";
            case "ㄗㄨㄣ":
                return "TSUN";
            case "ㄗㄨㄥ":
                return "TSUNG";
            case "ㄘ":
                return "TZU";
            case "ㄘㄚ":
                return "TSA";
            case "ㄘㄜ":
                return "TSE";
            case "ㄘㄞ":
                return "TSAI";
            case "ㄘㄠ":
                return "TSAO";
            case "ㄘㄡ":
                return "TSOU";
            case "ㄘㄢ":
                return "TSAN";
            case "ㄘㄣ":
                return "TSEN";
            case "ㄘㄤ":
                return "TSANG";
            case "ㄘㄥ":
                return "TSENG";
            case "ㄘㄨ":
                return "TSU";
            case "ㄘㄨㄛ":
                return "TSO";
            case "ㄘㄨㄟ":
                return "TSUI";
            case "ㄘㄨㄢ":
                return "TSUAN";
            case "ㄘㄨㄣ":
                return "TSUN";
            case "ㄘㄨㄥ":
                return "TSUNG";
            case "ㄙ":
                return "SSU";
            case "ㄙㄚ":
                return "SA";
            case "ㄙㄜ":
                return "SE";
            case "ㄙㄞ":
                return "SAI";
            case "ㄙㄠ":
                return "SAO";
            case "ㄙㄡ":
                return "SOU";
            case "ㄙㄢ":
                return "SAN";
            case "ㄙㄣ":
                return "SEN";
            case "ㄙㄤ":
                return "SANG";
            case "ㄙㄥ":
                return "SENG";
            case "ㄙㄨ":
                return "SU";
            case "ㄙㄨㄛ":
                return "SO";
            case "ㄙㄨㄟ":
                return "SUI";
            case "ㄙㄨㄢ":
                return "SUAN";
            case "ㄙㄨㄣ":
                return "SUN";
            case "ㄙㄨㄥ":
                return "SUNG";
            case "ㄧ":
                return "YI";
            case "ㄧㄚ":
                return "YA";
            case "ㄧㄝ":
                return "YEH";
            case "ㄧㄞ":
                return "YAI";
            case "ㄧㄠ":
                return "YAO";
            case "ㄧㄡ":
                return "YU";
            case "ㄧㄢ":
                return "YEN";
            case "ㄧㄣ":
                return "YIN";
            case "ㄧㄤ":
                return "YANG";
            case "ㄧㄥ":
                return "YING";
            case "ㄨ":
                return "WU";
            case "ㄨㄚ":
                return "WA";
            case "ㄨㄛ":
                return "WO";
            case "ㄨㄞ":
                return "WAI";
            case "ㄨㄟ":
                return "WEI";
            case "ㄨㄢ":
                return "WAN";
            case "ㄨㄣ":
                return "WEN";
            case "ㄨㄤ":
                return "WANG";
            case "ㄨㄥ":
                return "WENG";
            case "ㄩ":
                return "YU";
            case "ㄩㄝ":
                return "YUEH";
            case "ㄩㄢ":
                return "YUAN";
            case "ㄩㄣ":
                return "YUN";
            case "ㄩㄥ":
                return "YUNG";
            case "ㄚ":
                return "A";
            case "ㄜ":
                return "E";
            case "ㄞ":
                return "AI";
            case "ㄠ":
                return "AO";
            case "ㄡ":
                return "OU";
            case "ㄢ":
                return "AN";
            case "ㄣ":
                return "EN";
            case "ㄤ":
                return "ANG";
            case "ㄦ":
                return "ERH";
            default:
                return "";
        }
    }

    // 漢語拼音
    public static String getHanyuPinyin(String str) {
        switch (str) {
            case "ㄅㄚ":
                return "BA";
            case "ㄅㄛ":
                return "BO";
            case "ㄅㄞ":
                return "BAI";
            case "ㄅㄟ":
                return "BEI";
            case "ㄅㄠ":
                return "BAO";
            case "ㄅㄢ":
                return "BAN";
            case "ㄅㄣ":
                return "BEN";
            case "ㄅㄤ":
                return "BANG";
            case "ㄅㄥ":
                return "BENG";
            case "ㄅㄧ":
                return "BI";
            case "ㄅㄧㄝ":
                return "BIE";
            case "ㄅㄧㄠ":
                return "BIAO";
            case "ㄅㄧㄢ":
                return "BIAN";
            case "ㄅㄧㄣ":
                return "BIN";
            case "ㄅㄧㄥ":
                return "BING";
            case "ㄅㄨ":
                return "BU";
            case "ㄆㄚ":
                return "PA";
            case "ㄆㄛ":
                return "PO";
            case "ㄆㄞ":
                return "PAI";
            case "ㄆㄟ":
                return "PEI";
            case "ㄆㄠ":
                return "PAO";
            case "ㄆㄡ":
                return "POU";
            case "ㄆㄢ":
                return "PAN";
            case "ㄆㄣ":
                return "PEN";
            case "ㄆㄤ":
                return "PANG";
            case "ㄆㄥ":
                return "PENG";
            case "ㄆㄧ":
                return "PI";
            case "ㄆㄧㄝ":
                return "PIE";
            case "ㄆㄧㄠ":
                return "PIAO";
            case "ㄆㄧㄢ":
                return "PIAN";
            case "ㄆㄧㄣ":
                return "PIN";
            case "ㄆㄧㄥ":
                return "PING";
            case "ㄆㄨ":
                return "PU";
            case "ㄇㄚ":
                return "MA";
            case "ㄇㄛ":
                return "MO";
            case "ㄇㄜ"://WG無
                return "ME";
            case "ㄇㄞ":
                return "MAI";
            case "ㄇㄟ":
                return "MEI";
            case "ㄇㄠ":
                return "MAO";
            case "ㄇㄡ":
                return "MOU";
            case "ㄇㄢ":
                return "MAN";
            case "ㄇㄣ":
                return "MEN";
            case "ㄇㄤ":
                return "MANG";
            case "ㄇㄥ":
                return "MENG";
            case "ㄇㄧ":
                return "MI";
            case "ㄇㄧㄝ":
                return "MIE";
            case "ㄇㄧㄠ":
                return "MIAO";
            case "ㄇㄧㄡ":
                return "MIU";
            case "ㄇㄧㄢ":
                return "MIAN";
            case "ㄇㄧㄣ":
                return "MIN";
            case "ㄇㄧㄥ":
                return "MING";
            case "ㄇㄨ":
                return "MU";
            case "ㄈㄚ":
                return "FA";
            case "ㄈㄛ":
                return "FO";
            case "ㄈㄟ":
                return "FEI";
            case "ㄈㄡ":
                return "FOU";
            case "ㄈㄢ":
                return "FAN";
            case "ㄈㄣ":
                return "FEN";
            case "ㄈㄤ":
                return "FANG";
            case "ㄈㄥ":
                return "FENG";
            case "ㄈㄨ":
                return "FU";
            case "ㄉㄚ":
                return "DA";
            case "ㄉㄜ":
                return "DE";
            case "ㄉㄞ":
                return "DAI";
            case "ㄉㄟ":
                return "DEI";
            case "ㄉㄠ":
                return "DAO";
            case "ㄉㄡ":
                return "DOU";
            case "ㄉㄢ":
                return "DAN";
            case "ㄉㄤ":
                return "DANG";
            case "ㄉㄥ":
                return "DENG";
            case "ㄉㄧ":
                return "DI";
            case "ㄉㄧㄝ":
                return "DIE";
            case "ㄉㄧㄠ":
                return "DIAO";
            case "ㄉㄧㄡ":
                return "DIU";
            case "ㄉㄧㄢ":
                return "DIAN";
            case "ㄉㄧㄥ":
                return "DING";
            case "ㄉㄨ":
                return "DU";
            case "ㄉㄨㄛ":
                return "DUO";
            case "ㄉㄨㄟ":
                return "DUI";
            case "ㄉㄨㄢ":
                return "DUAN";
            case "ㄉㄨㄣ":
                return "DUN";
            case "ㄉㄨㄥ":
                return "DONG";
            case "ㄊㄚ":
                return "TA";
            case "ㄊㄜ":
                return "TE";
            case "ㄊㄞ":
                return "TAI";
            case "ㄊㄠ":
                return "TAO";
            case "ㄊㄡ":
                return "TOU";
            case "ㄊㄢ":
                return "TAN";
            case "ㄊㄤ":
                return "TANG";
            case "ㄊㄥ":
                return "TENG";
            case "ㄊㄧ":
                return "TI";
            case "ㄊㄧㄝ":
                return "TIE";
            case "ㄊㄧㄠ":
                return "TIAO";
            case "ㄊㄧㄢ":
                return "TIAN";
            case "ㄊㄧㄥ":
                return "TING";
            case "ㄊㄨ":
                return "TU";
            case "ㄊㄨㄛ":
                return "TUO";
            case "ㄊㄨㄟ":
                return "TUI";
            case "ㄊㄨㄢ":
                return "TUAN";
            case "ㄊㄨㄣ":
                return "TUN";
            case "ㄊㄨㄥ":
                return "TONG";
            case "ㄋㄚ":
                return "NA";
            case "ㄋㄜ"://WG無
                return "NE";
            case "ㄋㄞ":
                return "NAI";
            case "ㄋ":
                return "NEI";
            case "ㄋㄠ":
                return "NAO";
            case "ㄋㄡ":
                return "NOU";
            case "ㄋㄢ":
                return "NAN";
            case "ㄋㄣ":
                return "NEN";
            case "ㄋㄤ":
                return "NANG";
            case "ㄋㄥ":
                return "NENG";
            case "ㄋㄧ":
                return "NI";
            case "ㄋㄧㄝ":
                return "NIE";
            case "ㄋㄧㄠ":
                return "NIAO";
            case "ㄋㄧㄡ":
                return "NIU";
            case "ㄋㄧㄢ":
                return "NIAN";
            case "ㄋㄧㄣ":
                return "NIN";
            case "ㄋㄧㄤ":
                return "NIANG";
            case "ㄋㄧㄥ":
                return "NING";
            case "ㄋㄨ":
                return "NU";
            case "ㄋㄨㄛ":
                return "NUO";
            case "ㄋㄨㄢ":
                return "NUAN";
//            case "ㄋㄨㄣ":
//                return "NUN";
            case "ㄋㄨㄥ":
                return "NONG";
            case "ㄋㄩ":
                return "NU";
            case "ㄋㄩㄝ":
                return "NUE";
            case "ㄌㄚ":
                return "LA";
            case "ㄌㄜ":
                return "LE";
            case "ㄌㄞ":
                return "LAI";
            case "ㄌㄟ":
                return "LEI";
            case "ㄌㄠ":
                return "LAO";
            case "ㄌㄡ":
                return "LOU";
            case "ㄌㄢ":
                return "LAN";
            case "ㄌㄤ":
                return "LANG";
            case "ㄌㄥ":
                return "LENG";
            case "ㄌㄧ":
                return "LI";
            case "ㄌㄧㄚ":
                return "LIA";
            case "ㄌㄧㄝ":
                return "LIE";
            case "ㄌㄧㄠ":
                return "LIAO";
            case "ㄌㄧㄡ":
                return "LIU";
            case "ㄌㄧㄢ":
                return "LIAN";
            case "ㄌㄧㄣ":
                return "LIN";
            case "ㄌㄧㄤ":
                return "LIANG";
            case "ㄌㄧㄥ":
                return "LING";
            case "ㄌㄨ":
                return "LU";
            case "ㄌㄨㄛ":
                return "LO";
            case "ㄌㄨㄢ":
                return "LUAN";
            case "ㄌㄨㄣ":
                return "LUN";
            case "ㄌㄨㄥ":
                return "LONG";
            case "ㄌㄩ":
                return "LU";
            case "ㄌㄩㄝ":
                return "LUE";
            case "ㄌㄩㄢ":
                return "LUAN";
            case "ㄍㄚ":
                return "GA";
            case "ㄍㄜ":
                return "GE";
            case "ㄍㄞ":
                return "GAI";
            case "ㄍㄟ":
                return "GEI";
            case "ㄍㄠ":
                return "GAO";
            case "ㄍㄡ":
                return "GOU";
            case "ㄍㄢ":
                return "GAN";
            case "ㄍㄣ":
                return "GEN";
            case "ㄍㄤ":
                return "GANG";
            case "ㄍㄥ":
                return "GENG";
            case "ㄍㄨ":
                return "GU";
            case "ㄍㄨㄚ":
                return "GUA";
            case "ㄍㄨㄛ":
                return "GUO";
            case "ㄍㄨㄞ":
                return "GUAI";
            case "ㄍㄨㄟ":
                return "GUI";
            case "ㄍㄨㄢ":
                return "GUAN";
            case "ㄍㄨㄣ":
                return "GUN";
            case "ㄍㄨㄤ":
                return "GUANG";
            case "ㄍㄨㄥ":
                return "GONG";
            case "ㄎㄚ":
                return "KA";
            case "ㄎㄜ":
                return "KE";
            case "ㄎㄞ":
                return "KAI";
            case "ㄎㄠ":
                return "KAO";
            case "ㄎㄡ":
                return "KOU";
            case "ㄎㄢ":
                return "KAN";
            case "ㄎㄣ":
                return "KEN";
            case "ㄎㄤ":
                return "KANG";
            case "ㄎㄥ":
                return "KENG";
            case "ㄎㄨ":
                return "KU";
            case "ㄎㄨㄚ":
                return "KUA";
            case "ㄎㄨㄛ":
                return "KUO";
            case "ㄎㄨㄞ":
                return "KUAI";
            case "ㄎㄨㄟ":
                return "KUI";
            case "ㄎㄨㄢ":
                return "KUAN";
            case "ㄎㄨㄣ":
                return "KUN";
            case "ㄎㄨㄤ":
                return "KUANG";
            case "ㄎㄨㄥ":
                return "KONG";
            case "ㄏㄚ":
                return "HA";
            case "ㄏㄜ":
                return "HE";
            case "ㄏㄞ":
                return "HAI";
            case "ㄏㄟ":
                return "HEI";
            case "ㄏㄠ":
                return "HAO";
            case "ㄏㄡ":
                return "HOU";
            case "ㄏㄢ":
                return "HAN";
            case "ㄏㄣ":
                return "HEN";
            case "ㄏㄤ":
                return "HANG";
            case "ㄏㄥ":
                return "HENG";
            case "ㄏㄨ":
                return "HU";
            case "ㄏㄨㄚ":
                return "HUA";
            case "ㄏㄨㄛ":
                return "HUO";
            case "ㄏㄨㄞ":
                return "HUAI";
            case "ㄏㄨㄟ":
                return "HUI";
            case "ㄏㄨㄢ":
                return "HUAN";
            case "ㄏㄨㄣ":
                return "HUN";
            case "ㄏㄨㄤ":
                return "HUANG";
            case "ㄏㄨㄥ":
                return "HONG";
            case "ㄐㄧ":
                return "JI";
            case "ㄐㄧㄚ":
                return "JIA";
            case "ㄐㄧㄝ":
                return "JIE";
            case "ㄐㄧㄠ":
                return "JIAO";
            case "ㄐㄧㄡ":
                return "JIU";
            case "ㄐㄧㄢ":
                return "JIAN";
            case "ㄐㄧㄣ":
                return "JIN";
            case "ㄐㄧㄤ":
                return "JIANG";
            case "ㄐㄧㄥ":
                return "JING";
            case "ㄐㄩ":
                return "JU";
            case "ㄐㄩㄝ":
                return "JUE";
            case "ㄐㄩㄢ":
                return "JUAN";
            case "ㄐㄩㄣ":
                return "JUN";
            case "ㄐㄩㄥ":
                return "JIONG";
            case "ㄑㄧ":
                return "QI";
            case "ㄑㄧㄚ":
                return "QIA";
            case "ㄑㄧㄝ":
                return "QIE";
            case "ㄑㄧㄠ":
                return "QIAO";
            case "ㄑㄧㄡ":
                return "QIU";
            case "ㄑㄧㄢ":
                return "QIAN";
            case "ㄑㄧㄣ":
                return "QIN";
            case "ㄑㄧㄤ":
                return "QIANG";
            case "ㄑㄧㄥ":
                return "QING";
            case "ㄑㄩ":
                return "QU";
            case "ㄑㄩㄝ":
                return "QUE";
            case "ㄑㄩㄢ":
                return "QUAN";
            case "ㄑㄩㄣ":
                return "QUN";
            case "ㄑㄩㄥ":
                return "QIONG";
            case "ㄒㄧ":
                return "XI";
            case "ㄒㄧㄚ":
                return "XIA";
            case "ㄒㄧㄝ":
                return "XIE";
            case "ㄒㄧㄠ":
                return "XIAO";
            case "ㄒㄧㄡ":
                return "XIU";
            case "ㄒㄧㄢ":
                return "XIAN";
            case "ㄒㄧㄣ":
                return "XIN";
            case "ㄒㄧㄤ":
                return "XIANG";
            case "ㄒㄧㄥ":
                return "XING";
            case "ㄒㄩ":
                return "XU";
            case "ㄒㄩㄝ":
                return "XUE";
            case "ㄒㄩㄢ":
                return "XUAN";
            case "ㄒㄩㄣ":
                return "XUN";
            case "ㄒㄩㄥ":
                return "XIONG";
            case "ㄓ":
                return "ZHI";
            case "ㄓㄚ":
                return "ZHA";
            case "ㄓㄜ":
                return "ZHE";
            case "ㄓㄞ":
                return "ZHAI";
            case "ㄓㄟ":
                return "ZHEI";
            case "ㄓㄠ":
                return "ZHAO";
            case "ㄓㄡ":
                return "ZHOU";
            case "ㄓㄢ":
                return "ZHAN";
            case "ㄓㄣ":
                return "ZHEN";
            case "ㄓㄤ":
                return "ZHANG";
            case "ㄓㄥ":
                return "ZHENG";
            case "ㄓㄨ":
                return "ZHU";
            case "ㄓㄨㄚ":
                return "ZHUA";
            case "ㄓㄨㄛ":
                return "ZHUO";
            case "ㄓㄨㄞ":
                return "ZHUAI";
            case "ㄓㄨㄟ":
                return "ZHUI";
            case "ㄓㄨㄢ":
                return "ZHUAN";
            case "ㄓㄨㄣ":
                return "ZHUN";
            case "ㄓㄨㄤ":
                return "ZHUANG";
            case "ㄓㄨㄥ":
                return "ZHONG";
            case "ㄔ":
                return "CHI";
            case "ㄔㄚ":
                return "CHA";
            case "ㄔㄜ":
                return "CHE";
            case "ㄔㄞ":
                return "CHAI";
            case "ㄔㄠ":
                return "CHAO";
            case "ㄔㄡ":
                return "CHOU";
            case "ㄔㄢ":
                return "CHAN";
            case "ㄔㄣ":
                return "CHEN";
            case "ㄔㄤ":
                return "CHANG";
            case "ㄔㄥ":
                return "CHENG";
            case "ㄔㄨ":
                return "CHU";
//            case "ㄔㄨㄚ":
//                return "CHUA";
            case "ㄔㄨㄛ":
                return "CHUO";
            case "ㄔㄨㄞ":
                return "CHUAI";
            case "ㄔㄨㄟ":
                return "CHUI";
            case "ㄔㄨㄢ":
                return "CHUAN";
            case "ㄔㄨㄣ":
                return "CHUN";
            case "ㄔㄨㄤ":
                return "CHUANG";
            case "ㄔㄨㄥ":
                return "CHONG";
            case "ㄕ":
                return "SHI";
            case "ㄕㄚ":
                return "SHA";
            case "ㄕㄜ":
                return "SHE";
            case "ㄕㄞ":
                return "SHAI";
            case "ㄕㄟ":
                return "SHEI";
            case "ㄕㄠ":
                return "SHAO";
            case "ㄕㄡ":
                return "SHOU";
            case "ㄕㄢ":
                return "SHAN";
            case "ㄕㄣ":
                return "SHEN";
            case "ㄕㄤ":
                return "SHANG";
            case "ㄕㄥ":
                return "SHENG";
            case "ㄕㄨ":
                return "SHU";
            case "ㄕㄨㄚ":
                return "SHUA";
            case "ㄕㄨㄛ":
                return "SHUO";
            case "ㄕㄨㄞ":
                return "SHUAI";
            case "ㄕㄨㄟ":
                return "SHUI";
            case "ㄕㄨㄢ":
                return "SHUAN";
            case "ㄕㄨㄣ":
                return "SHUN";
            case "ㄕㄨㄤ":
                return "SHUANG";
            case "ㄖ":
                return "RI";
            case "ㄖㄜ":
                return "RE";
            case "ㄖㄠ":
                return "RAO";
            case "ㄖㄡ":
                return "ROU";
            case "ㄖㄢ":
                return "RAN";
            case "ㄖㄣ":
                return "REN";
            case "ㄖㄤ":
                return "RANG";
            case "ㄖㄥ":
                return "RENG";
            case "ㄖㄨ":
                return "RU";
            case "ㄖㄨㄛ":
                return "RUO";
            case "ㄖㄨㄟ":
                return "RUI";
            case "ㄖㄨㄢ":
                return "RUAN";
            case "ㄖㄨㄣ":
                return "RUN";
            case "ㄖㄨㄥ":
                return "RONG";
            case "ㄗ":
                return "ZI";
            case "ㄗㄚ":
                return "ZA";
            case "ㄗㄜ":
                return "ZE";
            case "ㄗㄞ":
                return "ZAI";
            case "ㄗㄟ":
                return "ZEI";
            case "ㄗㄠ":
                return "ZAO";
            case "ㄗㄡ":
                return "ZOU";
            case "ㄗㄢ":
                return "ZAN";
            case "ㄗㄣ":
                return "ZEN";
            case "ㄗㄤ":
                return "ZANG";
            case "ㄗㄥ":
                return "ZENG";
            case "ㄗㄨ":
                return "ZU";
            case "ㄗㄨㄛ":
                return "ZUO";
            case "ㄗㄨㄟ":
                return "ZUI";
            case "ㄗㄨㄢ":
                return "ZUAN";
            case "ㄗㄨㄣ":
                return "ZUN";
            case "ㄗㄨㄥ":
                return "ZONG";
            case "ㄘ":
                return "CI";
            case "ㄘㄚ":
                return "CA";
            case "ㄘㄜ":
                return "CE";
            case "ㄘㄞ":
                return "CAI";
            case "ㄘㄠ":
                return "CAO";
            case "ㄘㄡ":
                return "COU";
            case "ㄘㄢ":
                return "CAN";
            case "ㄘㄣ":
                return "CEN";
            case "ㄘㄤ":
                return "CANG";
            case "ㄘㄥ":
                return "CENG";
            case "ㄘㄨ":
                return "CU";
            case "ㄘㄨㄛ":
                return "CUO";
            case "ㄘㄨㄟ":
                return "CUI";
            case "ㄘㄨㄢ":
                return "CUAN";
            case "ㄘㄨㄣ":
                return "CUN";
            case "ㄘㄨㄥ":
                return "CONG";
            case "ㄙ":
                return "SI";
            case "ㄙㄚ":
                return "SA";
            case "ㄙㄜ":
                return "SE";
            case "ㄙㄞ":
                return "SAI";
            case "ㄙㄠ":
                return "SAO";
            case "ㄙㄡ":
                return "SOU";
            case "ㄙㄢ":
                return "SAN";
            case "ㄙㄣ":
                return "SEN";
            case "ㄙㄤ":
                return "SANG";
            case "ㄙㄥ":
                return "SENG";
            case "ㄙㄨ":
                return "SU";
            case "ㄙㄨㄛ":
                return "SUO";
            case "ㄙㄨㄟ":
                return "SUI";
            case "ㄙㄨㄢ":
                return "SUAN";
            case "ㄙㄨㄣ":
                return "SUN";
            case "ㄙㄨㄥ":
                return "SONG";
            case "ㄧ":
                return "YI";
            case "ㄧㄚ":
                return "YA";
            case "ㄧㄛ"://WG無
                return "YO";
            case "ㄧㄝ":
                return "YE";
            case "ㄧㄞ":
                return "YAI";
            case "ㄧㄠ":
                return "YAO";
            case "ㄧㄡ":
                return "YOU";
            case "ㄧㄢ":
                return "YAN";
            case "ㄧㄣ":
                return "YIN";
            case "ㄧㄤ":
                return "YANG";
            case "ㄧㄥ":
                return "YING";
            case "ㄨ":
                return "WU";
            case "ㄨㄚ":
                return "WA";
            case "ㄨㄛ":
                return "WO";
            case "ㄨㄞ":
                return "WAI";
            case "ㄨㄟ":
                return "WEI";
            case "ㄨㄢ":
                return "WAN";
            case "ㄨㄣ":
                return "WUN";
            case "ㄨㄤ":
                return "WANG";
            case "ㄨㄥ":
                return "WONG";
            case "ㄩ":
                return "YU";
            case "ㄩㄝ":
                return "YUE";
            case "ㄩㄢ":
                return "YUAN";
            case "ㄩㄣ":
                return "YUN";
            case "ㄩㄥ":
                return "YONG";
            case "ㄚ":
                return "A";
            case "ㄜ":
                return "E";
            case "ㄞ":
                return "AI";
            case "ㄠ":
                return "AO";
            case "ㄡ":
                return "OU";
            case "ㄢ":
                return "AN";
            case "ㄣ":
                return "EN";
            case "ㄤ":
                return "ANG";
            case "ㄥ":// WG無
                return "ENG";
            case "ㄦ":
                return "ER";
            default:
                return "";
        }
    }

    public static int getZHIndex(String str) {
        if (str == null || str.isEmpty()) {
            return -1;
        }
        if ("ㄅㄆㄇㄈㄉㄊㄋㄌㄍㄎㄏㄐㄑㄒㄓㄔㄕㄖㄗㄘㄙ".contains(str)) {
            return 0;
        } else if ("ㄧㄨㄩ".contains(str)) {
            return 1;
        } else if ("ㄚㄛㄜㄝㄞㄟㄠㄡㄢㄣㄤㄥㄦ".contains(str)) {
            return 2;
        } else {
            return -1;
        }
    }


}
