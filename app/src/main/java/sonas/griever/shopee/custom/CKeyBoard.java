package sonas.griever.shopee.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskSys;

public class CKeyBoard extends View {

    public static final int INPUT_NUMER_ONLY = 0;
    public static final int INPUT_NUMER_SYMBOL = 1;
    public static final int INPUT_ENGLISH = 2;
    public static final int INPUT_EN_NAME = 3;

    public static final int EVENT_COLON = 58;
    public static final int EVENT_SPACE = 32;
    public static final int EVENT_PLUS = 43;
    public static final int EVENT_SUB = 45;
    public static final int EVENT_SLASH = 47;
    public static final int EVENT_PERIOD = 46;
    public static final int EVENT_DASH = 95;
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

    public static final int EVENT_SHOW_KEYBOARD = 130;
    public static final int EVENT_HIDE_KEYBOARD = 131;

    private Paint mPaint;
    private Paint mBGPaint;
    private Paint mTextPaint;

    static final int border = 10;

    private OnKeyBoardTouchListener mListener;

    private List<KeyPad> mEnPadList = new ArrayList<KeyPad>();
    private List<KeyPad> mNumSymbolPadList = new ArrayList<KeyPad>();
    private List<KeyPad> mNumOnlyPadList = new ArrayList<KeyPad>();
    private List<KeyPad> mENNamePadList = new ArrayList<KeyPad>();

    private List<KeyPad> mEnPadRightList = new ArrayList<KeyPad>();
    private List<KeyPad> mNumSymbolRightList = new ArrayList<KeyPad>();
    private List<KeyPad> mNumOnlyPadRightList = new ArrayList<KeyPad>();
    private List<KeyPad> mENNamePadRightList = new ArrayList<KeyPad>();


    private KeyPad NowTouchKeyPad;

    private boolean CapsLock = true;
    private boolean isRightLayout = false;

    public void setRightLayout(boolean right_layout) {
        isRightLayout = right_layout;
    }

    private int InputType = INPUT_ENGLISH;

    public void setOnKeyBoardTouchListener(OnKeyBoardTouchListener listener) {
        mListener = listener;
    }

    public CKeyBoard(Context context) {
        super(context);
        mPaint = new Paint();
        mPaint.setColor(Color.WHITE);
        mPaint.setTextSize(24);
        mPaint.setAntiAlias(true);

        mTextPaint = new Paint();
        mTextPaint.setColor(Color.BLACK);
        mTextPaint.setTextSize(36);
        mTextPaint.setAntiAlias(true);
        mTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    public void setInputType(int type) {
        InputType = type;
    }

    public void reset() {
        requestLayout();
        invalidate();
    }

    private void drawEn() {
        if (mEnPadList.size() <= 0) {
            int w = getWidth();
            int h = getHeight();
            float col = 10;
            float row = 5;
            float col_w = (w - (col + 1) * border) / col;
            float col_h = (h - (row + 1) * border) / row;

            float offset = 0;
            int n_row = 0;
            mEnPadList.add(new KeyPad(offset + border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_1));
            mEnPadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_2));
            mEnPadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_3));
            mEnPadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_4));
            mEnPadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_5));
            mEnPadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_6));
            mEnPadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_7));
            mEnPadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_8));
            mEnPadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_9));
            mEnPadList.add(new KeyPad(offset + border * 10 + col_w * 9, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_NUM_0));
            // offset = (w - col_w * 9 - border * 8) / 2;
            n_row = 1;
            mEnPadList.add(new KeyPad(offset + border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_q));
            mEnPadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_w));
            mEnPadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_e));
            mEnPadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_r));
            mEnPadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_t));
            mEnPadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_y));
            mEnPadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_u));
            mEnPadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_i));
            mEnPadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_o));
            mEnPadList.add(new KeyPad(offset + border * 10 + col_w * 9, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_p));
            // offset = (w - col_w * 9 - border * 8) / 2;
            n_row = 2;
            mEnPadList.add(new KeyPad(offset + border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_a));
            mEnPadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_s));
            mEnPadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_d));
            mEnPadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_f));
            mEnPadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_g));
            mEnPadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_h));
            mEnPadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_j));
            mEnPadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_k));
            mEnPadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_l));
            mEnPadList.add(new KeyPad(offset + border * 10 + col_w * 9, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_SLASH));
            offset = (w - col_w * 9 - border * 8) / 2;
            n_row = 3;
            mEnPadList.add(new KeyPad(border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w * 1.5f, col_h, "caps",
                    EVENT_CAPS_LOCK));
            offset = col_w * 0.5f;
            mEnPadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_z));
            mEnPadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_x));
            mEnPadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_c));
            mEnPadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_v));
            mEnPadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_b));
            mEnPadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_n));
            mEnPadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_m));
            mEnPadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w * 1.6f, col_h, "←",
                    EVENT_BACK));

            // EVENT_PLUS
            n_row = 4;
            mEnPadList.add(new KeyPad(border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w * 1.5f, col_h, "123",
                    EVENT_CHANGE));
            offset = col_w * 0.5f;
            mEnPadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_PERIOD));
            mEnPadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_AT));
            mEnPadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_SUB));
            mEnPadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_DASH));
            mEnPadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_COLON));
            mEnPadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_PLUS));
            mEnPadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w * 1.5f, col_h,
                    "space", EVENT_SPACE));
            offset = col_w;
            mEnPadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w * 1.1f, col_h, "OK",
                    EVENT_ESC));
        }
    }

    private void drawNumSymbol() {
        if (mNumSymbolPadList.size() <= 0) {
            int w = getWidth();
            int h = getHeight();
            float row = 4;
            float col_h = (h - (row + 1) * border) / row;

            float col = 3;
            float col_w = (w - (col + 1) * border) / col;

            float offset = 0;
            int n_row = 0;
            mNumSymbolPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_1));
            mNumSymbolPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_2));
            mNumSymbolPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_3));
            n_row = 1;
            mNumSymbolPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_4));
            mNumSymbolPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_5));
            mNumSymbolPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_6));
            n_row = 2;
            mNumSymbolPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_7));
            mNumSymbolPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_8));
            mNumSymbolPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_9));
            n_row = 3;
            col = 4;
            col_w = (w - (col + 1) * border) / col;
            mNumSymbolPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h, "abc",
                    EVENT_CHANGE));
            mNumSymbolPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_0));
            mNumSymbolPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h, "←",
                    EVENT_BACK));
            mNumSymbolPadList.add(new KeyPad(offset + border * 4 + col_w * 3,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h, "OK",
                    EVENT_ESC));
        }
    }

    private void drawNumOnly() {
        if (mNumOnlyPadList.size() <= 0) {
            int w = getWidth();
            int h = getHeight();
            float row = 4;
            float col_h = (h - (row + 1) * border) / row;

            float col = 3;
            float col_w = (w - (col + 1) * border) / col;

            float offset = 0;
            int n_row = 0;
            mNumOnlyPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_1));
            mNumOnlyPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_2));
            mNumOnlyPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_3));
            n_row = 1;
            mNumOnlyPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_4));
            mNumOnlyPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_5));
            mNumOnlyPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_6));
            n_row = 2;
            mNumOnlyPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_7));
            mNumOnlyPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_8));
            mNumOnlyPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_9));
            n_row = 3;
            mNumOnlyPadList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_0));
            mNumOnlyPadList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h, "←",
                    EVENT_BACK));
            mNumOnlyPadList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h, "OK",
                    EVENT_ESC));
        }
    }

    private void drawENName() {
        if (mENNamePadList.size() <= 0) {
//            int w_border = GSet.getMargin(5);
//            int h_border = GSet.getMargin(5);
//            int w = getWidth();
//            int h = getHeight();
//            // int h = getHeight();
//            float total_col = 10;
//            float total_row = 5;
//            float col_w = (w - (total_col + 1) * w_border) / total_col;
//            // float col_h = (h - (row + 1) * border) / row;
//            float col_h = col_w * h_scale;
//            float offset = w_border;

            int w = getWidth();
            int h = getHeight();
            float col = 10;
            float row = 4;
            float col_w = (w - (col + 1) * border) / col;
            float col_h = (h - (row + 1) * border) / row;

            float offset = 0;
            int n_row = 0;

            System.out.println("w:" + w + ",col_w:"
                    + col_w);
            // ROW1
            for (int i = 0; i < 10; i++) {
                int event = EVENT_NUM_1 + i;
                if (i == 9) {
                    event -= 10;
                }
                // mENNamePadList.add(new KeyPad(
                // offset + w_border * (i) + col_w * i,// x
                // h_border,// y
                // col_w,// w
                // col_h,// h
                // event));
            }

            // ROW2
            mENNamePadList.add(new KeyPad(offset + border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_q));
            mENNamePadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_w));
            mENNamePadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_e));
            mENNamePadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_r));
            mENNamePadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_t));
            mENNamePadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_y));
            mENNamePadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_u));
            mENNamePadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_i));
            mENNamePadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_o));
            mENNamePadList.add(new KeyPad(offset + border * 10 + col_w * 9, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_p));

            // ROW3
            n_row = 1;
            mENNamePadList.add(new KeyPad(offset + border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_a));
            mENNamePadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_s));
            mENNamePadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_d));
            mENNamePadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_f));
            mENNamePadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_g));
            mENNamePadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_h));
            mENNamePadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_j));
            mENNamePadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_k));
            mENNamePadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_l));
            // mENNamePadList.add(new KeyPad(offset + w_border * (9) + col_w * 9,
            // h_border * row + col_h * (row - 1), col_w, col_h,
            // EVENT_SLASH));

            // ROW4
            offset = (w - col_w * 9 - border * 8) / 2;
            n_row = 2;
            mENNamePadList.add(new KeyPad(border * 1 + col_w * 0, border
                    * (n_row + 1) + n_row * col_h, col_w * 1.5f, col_h, "caps",
                    EVENT_CAPS_LOCK));
            offset = col_w * 0.5f;
            mENNamePadList.add(new KeyPad(offset + border * 2 + col_w * 1, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_z));
            mENNamePadList.add(new KeyPad(offset + border * 3 + col_w * 2, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_x));
            mENNamePadList.add(new KeyPad(offset + border * 4 + col_w * 3, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_c));
            mENNamePadList.add(new KeyPad(offset + border * 5 + col_w * 4, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_v));
            mENNamePadList.add(new KeyPad(offset + border * 6 + col_w * 5, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_b));
            mENNamePadList.add(new KeyPad(offset + border * 7 + col_w * 6, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_n));
            mENNamePadList.add(new KeyPad(offset + border * 8 + col_w * 7, border
                    * (n_row + 1) + n_row * col_h, col_w, col_h, EVENT_m));
            mENNamePadList.add(new KeyPad(offset + border * 9 + col_w * 8, border
                    * (n_row + 1) + n_row * col_h, col_w * 1.6f, col_h, "←",
                    EVENT_BACK));

//            mENNamePadList.add(new KeyPad(offset + border * (8) + col_w * 8,
//                    border * row + col_h * (row - 1), col_w * 2 + border
//                    * 1, col_h, GBitmap.getResSoftBitmap(getContext(),
//                    R.drawable.keyboard_delete_normal), GBitmap
//                    .getResSoftBitmap(getContext(),
//                            R.drawable.keyboard_delete_pressed),
//                    EVENT_BACK));

            // ROW5
            n_row = 3;
            offset = 0;
            mENNamePadList
                    .add(new KeyPad(border * 1 + col_w * 0, border
                            * (n_row + 1) + n_row * col_h, col_w, col_h,
                            EVENT_SUB));
            // mENNamePadList
            // .add(new KeyPad(offset + w_border * (3) + col_w * 3,
            // h_border * row + col_h * (row - 1), col_w, col_h,
            // EVENT_UNDER_LINE));
            // mENNamePadList.add(new KeyPad(offset + w_border * (4) + col_w * 4,
            // h_border * row + col_h * (row - 1), col_w, col_h,
            // EVENT_PERIOD));
            mENNamePadList.add(new KeyPad(offset + border * (2) + col_w * 1,
                    border * (n_row + 1) + col_h * n_row, col_w * 7 + border
                    * 6, col_h, "space", EVENT_SPACE));
            // mENNamePadList.add(new KeyPad(offset + w_border * (4) + col_w * 4,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_g));
            // mENNamePadList.add(new KeyPad(offset + w_border * (5) + col_w * 5,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_h));
            // mENNamePadList.add(new KeyPad(offset + w_border * (6) + col_w * 6,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_j));
            // mENNamePadList.add(new KeyPad(offset + w_border * (7) + col_w * 7,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_k));
            // mENNamePadList.add(new KeyPad(offset + w_border * (8) + col_w * 8,
            // h_border * row + col_h * (row - 1), col_w, col_h, EVENT_l));
            mENNamePadList.add(new KeyPad(offset + border * (9) + col_w * 8,
                    border * (n_row + 1) + col_h * n_row, col_w * 2 + border
                    * 1, col_h, "OK", EVENT_ESC));
        }
    }

    private void drawEnPadRight() {

    }

    private void drawNumOnlyPadRight() {
        if (mNumOnlyPadRightList.size() <= 0) {
            int w = getWidth();
            int h = getHeight();
            float row = 4;
            float col_h = (h - (row + 1) * border) / row;

            float col = 3;
            float col_w = (w - (col + 1) * border) / col;

            float offset = 0;
            int n_row = 0;
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_1));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_2));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_3));
            n_row = 1;
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_4));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_5));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_6));
            n_row = 2;
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_7));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_8));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_9));
            n_row = 3;
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 1 + col_w * 0,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h,
                    EVENT_NUM_0));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 2 + col_w * 1,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h, "←",
                    EVENT_BACK));
            mNumOnlyPadRightList.add(new KeyPad(offset + border * 3 + col_w * 2,
                    border * (n_row + 1) + n_row * col_h, col_w, col_h, "OK",
                    EVENT_ESC));
        }
    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawColor(Color.LTGRAY);

        List<KeyPad> list = null;
        if (!isRightLayout) {
            switch (InputType) {
                case INPUT_ENGLISH:
                    drawEn();
                    list = mEnPadList;
                    break;
                case INPUT_NUMER_ONLY:
                    drawNumOnly();
                    list = mNumOnlyPadList;
                    break;
                case INPUT_NUMER_SYMBOL:
                    drawNumSymbol();
                    list = mNumSymbolPadList;
                    break;
                case INPUT_EN_NAME:
                    drawENName();
                    list = mENNamePadList;
                    break;
                default:
                    return;
            }
        } else {
            switch (InputType) {
                case INPUT_ENGLISH:
//                    drawEn();
//                    list = mEnPadList;
                    break;
                case INPUT_NUMER_ONLY:
                    drawNumOnlyPadRight();
                    list = mNumOnlyPadRightList;
//                    drawNumOnly();
//                    list = mNumOnlyPadList;
                    break;
                case INPUT_NUMER_SYMBOL:
//                    drawNumSymbol();
//                    list = mNumSymbolPadList;
                    break;
                case INPUT_EN_NAME:
//                    drawENName();
//                    list = mENNamePadList;
                    break;
                default:
                    return;
            }
        }
        if (list != null)
            for (KeyPad obj : list) {
//                System.out.println("CKeyBoard draw:" + obj.Text + "(" + obj.X + "," + obj.Y + ")");
                obj.draw(canvas);
            }

        // mPaint.setColor(Color.GRAY);
        // mPaint.setStrokeWidth(2);
        // canvas.drawRect(30, 30, 80, 80, mPaint);
        // mPaint.setStrokeWidth(0);
        // mPaint.setColor(Color.WHITE);
        // canvas.drawRect(33, 60, 150, 77, mPaint);

    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = getCustomHeight() ;
        int screen_h = GSet.ScreenWidth;
        int screen_w = GSet.ScreenHeight;
//        System.out.println("CKeyBoard onMeasure:" + screen_h + "," + screen_w);
        if (Build.VERSION.SDK_INT >= 23) {
            switch (ICheckApplication.getMachineType()) {
                case KioskSys.MT_PORTRAIT:
                    break;
                case KioskSys.MT_LANDSCAPE:
                default:
                    screen_h = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenHeight
                            : GSet.ScreenWidth;
                    screen_w = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenWidth
                            : GSet.ScreenHeight;
                    if (isRightLayout) {
                        w = screen_w / 2;
                    }
                    break;
            }
        }
//        System.out.println("CKeyBoard W/H:" + w + "," + h);
        setMeasuredDimension(w, h);
    }

    public int getCustomHeight() {
        int h = 1;
        int screen_h = GSet.ScreenWidth;
        int screen_w = GSet.ScreenHeight;
        switch (InputType) {
            case INPUT_ENGLISH:
                h = screen_h / 16 * 5;
                break;
            case INPUT_NUMER_ONLY:
                h = screen_h / 4;
                break;
            case INPUT_NUMER_SYMBOL:
                h = screen_h / 4;
                break;
            case INPUT_EN_NAME:
                h = screen_h / 4;
                break;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            switch (ICheckApplication.getMachineType()) {
                case KioskSys.MT_PORTRAIT:
                    // screen_h = GSet.ScreenWidth > GSet.ScreenHeight ?
                    // GSet.ScreenWidth
                    // : GSet.ScreenHeight;
                    break;
                case KioskSys.MT_LANDSCAPE:
                default:
                    screen_h = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenHeight
                            : GSet.ScreenWidth;
                    switch (InputType) {
                        case INPUT_ENGLISH:
                            h = screen_h / 16 * 7;
                            break;
                        case INPUT_NUMER_ONLY:
                            h = screen_h / 3;
                            break;
                        case INPUT_NUMER_SYMBOL:
                            h = screen_h / 3;
                            break;
                        case INPUT_EN_NAME:
                            h = screen_h / 3;
                            break;
                    }
                    break;
            }
        }
        return h;
    }

    private void onTouchChange(boolean touch) {
        NowTouchKeyPad.isTouched = touch;
        postInvalidate((int) NowTouchKeyPad.X - 5, (int) NowTouchKeyPad.Y - 5,
                (int) NowTouchKeyPad.getWidthPoint() + 5,
                (int) NowTouchKeyPad.getHeightPoint() + 5);
    }

    private void refreshKeyboard() {
        if (mListener != null) {
            KeyPad pad = new KeyPad(0, 0, 0, 0, EVENT_HIDE_KEYBOARD);
            mListener.OnKeyBoardTouch(pad);
        }
        requestLayout();
        invalidate();
        if (mListener != null) {
            KeyPad pad = new KeyPad(0, 0, 0, 0, EVENT_SHOW_KEYBOARD);
            mListener.OnKeyBoardTouch(pad);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        List<KeyPad> list = null;
        switch (InputType) {
            case INPUT_ENGLISH:
                list = mEnPadList;
                break;
            case INPUT_NUMER_ONLY:
                list = mNumOnlyPadList;
                break;
            case INPUT_NUMER_SYMBOL:
                list = mNumSymbolPadList;
                break;
            case INPUT_EN_NAME:
                list = mENNamePadList;
                break;
            default:
                return true;
        }

        if (!isRightLayout) {
            switch (InputType) {
                case INPUT_ENGLISH:
                    list = mEnPadList;
                    break;
                case INPUT_NUMER_ONLY:
                    list = mNumOnlyPadList;
                    break;
                case INPUT_NUMER_SYMBOL:
                    list = mNumSymbolPadList;
                    break;
                case INPUT_EN_NAME:
                    list = mENNamePadList;
                    break;
                default:
                    return true;
            }
        } else {
            switch (InputType) {
                case INPUT_ENGLISH:
//                    list = mEnPadList;
                    break;
                case INPUT_NUMER_ONLY:
                    list = mNumOnlyPadRightList;
                    break;
                case INPUT_NUMER_SYMBOL:
//                    list = mNumSymbolPadList;
                    break;
                case INPUT_EN_NAME:
//                    list = mENNamePadList;
                    break;
                default:
                    return true;
            }
        }

        switch (event.getAction() & event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // System.out.println("ACTION_DOWN");
                for (KeyPad obj : list) {
                    if (obj.EventCode == -1) {
                        continue;
                    }
                    if (obj.isOnTouch(event)) {
                        switch (obj.EventCode) {
                            case EVENT_CAPS_LOCK:
                                CapsLock = !CapsLock;
                                refreshKeyboard();
                                return false;
                            case EVENT_CHANGE:
                                switch (InputType) {
                                    case INPUT_ENGLISH:
                                        InputType = INPUT_NUMER_SYMBOL;
                                        refreshKeyboard();
                                        break;
                                    case INPUT_NUMER_SYMBOL:
                                        InputType = INPUT_ENGLISH;
                                        refreshKeyboard();
                                        break;
                                }
                                return false;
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

    public interface OnKeyBoardTouchListener {
        void OnKeyBoardTouch(KeyPad event);
    }

    public class KeyPad {
        final static int TYPE_TEXT = 1;
        final static int TYPE_IMAGE = 2;

        public float X;
        public float Y;
        public float Width;
        public float Height;
        public int ShowType;
        public Bitmap Image;
        public String Text;
        public int EventCode;
        public boolean isTouched;

        public KeyPad() {
        }

        public KeyPad(float x, float y, float w, float h, int code) {
            this(x, y, w, h, "" + (char) code, code);
        }

        public KeyPad(float x, float y, float w, float h, String text, int code) {
            this(x, y, w, h, TYPE_TEXT, text, null, code);
        }

        public KeyPad(float x, float y, float w, float h, Bitmap img, int code) {
            this(x, y, w, h, TYPE_IMAGE, null, img, code);
        }

        public KeyPad(float x, float y, float w, float h, int type,
                      String text, Bitmap img, int code) {
            X = x;
            Y = y;
            Width = w;
            Height = h;
            ShowType = type;
            Text = text;
            Image = img;
            EventCode = code;
        }

        public void draw(Canvas canvas) {
            mPaint.setColor(isTouched ? Color.LTGRAY : Color.WHITE);
            canvas.drawRect(X, Y, X + Width, Y + Height, mPaint);
            switch (ShowType) {
                case TYPE_TEXT:
                    if (Text != null) {
                        Rect str_rect = new Rect();
                        if (EventCode >= EVENT_a && EventCode <= EVENT_z
                                || EventCode == EVENT_CAPS_LOCK) {
                            Text = CapsLock ? Text.toUpperCase() : Text
                                    .toLowerCase();
                        }
                        mTextPaint.getTextBounds(Text, 0, Text.length(), str_rect);
                        int str_w = str_rect.right - str_rect.left;
                        int str_h = str_rect.bottom - str_rect.top;
                        canvas.drawText(Text, X + (Width - str_w) / 2, Y
                                + (Height - str_h) / 2 + str_h, mTextPaint);
                    }
                    break;
                case TYPE_IMAGE:
                    if (Image != null) {
                        // Rect str_rect = new Rect();
                        int w = Image.getWidth();
                        int h = Image.getHeight();

                        float x_offset = (Width - w) / 2;
                        float y_offset = (Height - h) / 2;

                        canvas.drawBitmap(Image, null, new RectF(X + x_offset, Y
                                        + y_offset, X + w + x_offset, Y + h + y_offset),
                                mTextPaint);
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

}
