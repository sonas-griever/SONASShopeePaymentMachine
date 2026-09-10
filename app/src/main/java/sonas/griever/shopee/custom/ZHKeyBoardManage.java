package sonas.griever.shopee.custom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.obj.PinYin;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskSys;

public class ZHKeyBoardManage {

    private ZHKeyBoard mZHKeyBoard;
    private Context mContext;
    private TextView TempENPinTV;
    public List<PinYin> mPinYinList;
    public HashMap<Object, List<PinYin>> PinYinHM = new HashMap<Object, List<PinYin>>();

    public void setTempENPinTV(TextView tv) {
        TempENPinTV = tv;
    }

    public void setENNum(boolean show) {
        mZHKeyBoard.setENShowNum(show);
    }


    /**
     * 設定鍵盤
     */
    public void setZHKeyboard(EditText et, int type, int input_type) {
        et.setInputType(input_type);
        et.setTag(type);
        et.setOnClickListener(onENClickListener);
        et.setOnFocusChangeListener(onENFocusListener);
    }

    public void setZHKeyboard(EditText et, int type) {
        setZHKeyboard(et, type, InputType.TYPE_NULL);
    }

    private View.OnClickListener onENClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            try {
                setEditText((EditText) v, (Integer) v.getTag());
                if (!isKeyBoardShow()) {
                    showKeyBoard();
                }
            } catch (Exception e) {
            }
        }
    };

    private View.OnFocusChangeListener onENFocusListener = new View.OnFocusChangeListener() {
        @Override
        public void onFocusChange(View v, boolean hasFocus) {
            try {
                if (hasFocus) {
                    setEditText((EditText) v, (Integer) v.getTag());
                    showKeyBoard();
                } else {
                    removeEditText();
                    switch (ICheckApplication.Param_ShowKeyBoardMode) {
                        case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                            hideKeyBoard();
                            break;
                    }
                    // mENkeyBoardManager.hideKeyBoard();
                }
            } catch (Exception e) {
            }
        }
    };

    /**
     * 拼音
     */
    private Lock lockPin = new ReentrantLock();
    private String[] ZHPin = new String[3];

    private void clearZHPin() {
        ZHPin[0] = null;
        ZHPin[1] = null;
        ZHPin[2] = null;
    }

    private boolean isZHPinEmpty() {
        return ZHPin[0] == null && ZHPin[1] == null & ZHPin[2] == null;
    }

    private boolean isZHPinFull() {
        return ZHPin[0] != null && ZHPin[1] != null & ZHPin[2] != null;
    }

    private void backZHPin() {
        for (int i = 2; i >= 0; i--) {
            if (ZHPin[i] != null) {
                ZHPin[i] = null;
                return;
            }
        }
    }

    public PinYin checkTempENPin(boolean is_conv) {
        PinYin obj = null;
        try {
            lockPin.lock();
            String pinyin = "";
            for (String s : ZHPin) {
                if (s != null)
                    pinyin += s;
            }

            if (is_conv) { // 是否轉換
                String wg_pinyin = ZHKeyBoard.getWGPinyin(pinyin); // 注音轉WG
                if (wg_pinyin != null && !wg_pinyin.isEmpty()) { // 有符合的WG
                    if (mEditText != null) {
                        if (mEditText.length() > 0) { // 如果前面有字且不是空白和符號則加空格
                            String o_str = mEditText.getText().toString();
                            String last_char = o_str.substring(o_str.length() - 1);
                            if (!last_char.equals(" ") && !last_char.equals("-")) {
                                mEditText.append(" ");
                            }
                        }
                        mEditText.append(wg_pinyin);
                        checkESCHighLight();
                        obj = new PinYin(pinyin, wg_pinyin, false);
                    }
                    clearZHPin();
                    pinyin = "";
                } else {
                    TempENPinTV.setSelected(true);
                }
            } else {
                TempENPinTV.setSelected(false);
            }
            TempENPinTV.setText(pinyin);
            TempENPinTV.setVisibility(pinyin.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            lockPin.unlock();
        }
        return obj;
    }

    /**
     * 目前輸入編輯框
     */
    private EditText mEditText;
    private boolean isShow = false;
    private ViewGroup MainLayout;
    private DefFragment mDefFragment;

    private WindowManager wm;
    private WindowManager.LayoutParams wmParams = new WindowManager.LayoutParams();


    @SuppressLint("WrongConstant")
    public void initZHkeyBoardManager(Context ctxt, ViewGroup main_layout, DefFragment fm) {
        mContext = ctxt;
        MainLayout = main_layout;
        mDefFragment = fm;
        switch (ICheckApplication.Param_ShowKeyBoardMode) {
            case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                mZHKeyBoard = new ZHKeyBoard(mContext);
                mZHKeyBoard.setOnZHKeyBoardTouchListener(mListener);
                break;
            default:
                wm = (WindowManager) ctxt.getSystemService(Context.WINDOW_SERVICE);
                if (Build.VERSION.SDK_INT >= 26) {// 8.0
                    wmParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
                } else if (Build.VERSION.SDK_INT > 23) {// 7.1
                    wmParams.type = WindowManager.LayoutParams.TYPE_PHONE;
                } else if (Build.VERSION.SDK_INT > 19) {
                    wmParams.type = WindowManager.LayoutParams.TYPE_TOAST;
                } else {
                    wmParams.type = 2003;
                }
                wmParams.format = PixelFormat.RGBA_8888;
                wmParams.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
                wmParams.gravity = Gravity.START | Gravity.TOP;
                wmParams.width = -1;

                int w_border = GSet.getMargin(5);
                int h_border = GSet.getMargin(5);
                int w = ZHKeyBoard.getKBWidth();
                float h_scale = ZHKeyBoard.getKBHScale();
                float total_col = 10;
                float col_w = (w - (total_col + 1) * w_border) / total_col;
                float col_h = col_w * h_scale;

                wmParams.height = (int) (col_h * 5 + 6 * h_border);
                wmParams.x = 0;
                wmParams.y = GSet.getMargin(1000);
                wmParams.windowAnimations = android.R.style.Animation_Dialog;
                mZHKeyBoard = new ZHKeyBoard(mContext);
                mZHKeyBoard.setOnZHKeyBoardTouchListener(mListener);
                mZHKeyBoard.setLayoutParams(wmParams);

                break;
        }
    }

    @SuppressLint("WrongConstant")
    public void resizeKeyboard() {
        try {
            switch (ICheckApplication.Param_ShowKeyBoardMode) {
                case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                    break;
                default:
                    if (wmParams != null && mZHKeyBoard != null) {
                        int w_border = GSet.getMargin(5);
                        int h_border = GSet.getMargin(5);
                        int w = ZHKeyBoard.getKBWidth();
                        float h_scale = ZHKeyBoard.getKBHScale();
                        float total_col = 10;
                        float col_w = (w - (total_col + 1) * w_border) / total_col;
                        float col_h = col_w * h_scale;
                        if (Build.VERSION.SDK_INT >= 26) {// 8.0
                            wmParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
                        } else if (Build.VERSION.SDK_INT > 23) {// 7.1
                            wmParams.type = WindowManager.LayoutParams.TYPE_PHONE;
                        } else if (Build.VERSION.SDK_INT > 19) {
                            wmParams.type = WindowManager.LayoutParams.TYPE_TOAST;
                        } else {
                            wmParams.type = 2003;
                        }
                        wmParams.format = PixelFormat.RGBA_8888;
                        wmParams.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                                | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
                        wmParams.gravity = Gravity.START | Gravity.TOP;
                        wmParams.width = -1;
                        wmParams.x = 0;
                        wmParams.y = GSet.getMargin(1000);
                        wmParams.windowAnimations = android.R.style.Animation_Dialog;
                        switch (mZHKeyBoard.InputType) {
                            case ZHKeyBoard.INPUT_ZH_PINYIN:
//                        changeLang(INPUT_ZH_PINYIN);
                                wmParams.height = (int) (col_h * 5 + 6 * h_border);
                                break;
                            case ZHKeyBoard.INPUT_ENGLISH:
                            case ZHKeyBoard.INPUT_ENGLISH_ONLY:
//                        changeLang(INPUT_ENGLISH);
                                if (mZHKeyBoard.isENShowNum) {
                                    wmParams.height = (int) (col_h * 5 + 6 * h_border);
                                } else {
                                    wmParams.height = (int) (col_h * 4 + 5 * h_border);
                                }
                                break;
                        }
                        Log.e("", "Keyboard CHANGE_SIZE:" + wmParams.height);
                        mZHKeyBoard.setLayoutParams(wmParams);
                    }
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setEditText(EditText et, int type) {
        mEditText = et;
        if (!PinYinHM.containsKey(et)) {
            PinYinHM.put(et, new ArrayList<PinYin>());
        }
        mPinYinList = PinYinHM.get(et);

        if (mZHKeyBoard.changeLang(type)) {
            resizeKeyboard();
        }
        clearZHPin();
        checkTempENPin(false);
    }

    public void removeEditText() {
        mEditText = null;
        mPinYinList = null;
    }

    public void showKeyBoard() {
        switch (ICheckApplication.Param_ShowKeyBoardMode) {
            case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                if (mZHKeyBoard.getParent() == null) {
                    MainLayout.addView(mZHKeyBoard);
                }
                try {
                    if (mZHKeyBoard.getParent() != null) {
                        ((ViewGroup) mZHKeyBoard.getParent()).removeView(mZHKeyBoard);
                    }
                } catch (Exception e) {
                }

                RelativeLayout.LayoutParams rparams = GView.getRLParam();
                int w = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenWidth : GSet.ScreenHeight;
                int h = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenHeight : GSet.ScreenWidth;
                int x = w / 2;
//        int y = 170 + (h - 150 - mRightKeyBoard.getCustomHeight()) / 2;
                int y = GSet.getMargin(200);
                rparams.leftMargin = x;
                rparams.topMargin = y;

                int w_border = GSet.getMargin(5);
                int h_border = GSet.getMargin(5);
                w = ZHKeyBoard.getKBWidth();
                float h_scale = ZHKeyBoard.getKBHScale();
                float total_col = 10;
                float col_w = (w - (total_col + 1) * w_border) / total_col;
                float col_h = col_w * h_scale;
                switch (mZHKeyBoard.InputType) {
                    case ZHKeyBoard.INPUT_ZH_PINYIN:
                        rparams.height = (int) (col_h * 5 + 6 * h_border);
                        break;
                    case ZHKeyBoard.INPUT_ENGLISH:
                    case ZHKeyBoard.INPUT_ENGLISH_ONLY:
                        if (mZHKeyBoard.isENShowNum) {
                            rparams.height = (int) (col_h * 5 + 6 * h_border);
                        } else {
                            rparams.height = (int) (col_h * 4 + 5 * h_border);
                        }
                        break;
                }
                System.out.println("ZHKeyBoard:" + rparams.height);

                mZHKeyBoard.setLayoutParams(rparams);
                MainLayout.addView(mZHKeyBoard);
                isShow = true;
                break;
            default:
                try {
                    if (!isShow) {
                        resizeKeyboard();
                        wm.addView(mZHKeyBoard, mZHKeyBoard.getLayoutParams());
                        isShow = true;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try {
                    if (mEditText != null) {
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
    }

    public void hideKeyBoard() {
        switch (ICheckApplication.Param_ShowKeyBoardMode) {
            case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                try {
                    if (mZHKeyBoard.getParent() != null) {
                        ((ViewGroup) mZHKeyBoard.getParent()).removeView(mZHKeyBoard);
                    }
                    clearZHPin();
                    checkTempENPin(false);
                    isShow = false;
                } catch (Exception e) {
                }
                break;
            default:
                try {
                    if (isShow) {
                        wm.removeView(mZHKeyBoard);
                        clearZHPin();
                        checkTempENPin(false);
                        isShow = false;
                    }
                    // wm.removeViewImmediate(mZHKeyBoard);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
    }

    public boolean isKeyBoardShow() {
        return isShow;
    }

    private ZHKeyBoard.OnZHKeyBoardTouchListener mListener = new ZHKeyBoard.OnZHKeyBoardTouchListener() {

        @Override
        public void OnKeyBoardTouch(ZHKeyBoard.ZHKeyPad event) {
            try {
                mDefFragment.refreshIdleTime();
                mDefFragment.refreshNewIdleTime();
                switch (event.EventCode) {
                    case ZHKeyBoard.EVENT_ESC:
                        hideKeyBoard();
                        break;
                    case ZHKeyBoard.EVENT_BACK: {
                        if (!isZHPinEmpty()) {
                            backZHPin();
                            checkTempENPin(false);
                        } else {
                            if (ICheckApplication.Param_NameSearchByPinYinMode == 1) {//顯示注音模式
                                if (mPinYinList != null && !mPinYinList.isEmpty()) {
                                    mPinYinList.remove(mPinYinList.size() - 1);
                                    refreshShowPinYin();
                                }
                            } else {
                                if (mEditText != null) {
                                    String str = mEditText.getText().toString();
                                    if (str.length() > 0)
                                        mEditText.setText(str.substring(0,
                                                str.length() - 1));
                                    checkESCHighLight();
                                }
                            }
                        }
                        break;
                    }
                    case ZHKeyBoard.EVENT_CLEAN:
                        clearZHPin();
                        checkTempENPin(false);
                        if (ICheckApplication.Param_NameSearchByPinYinMode == 1) {
                            if (mPinYinList != null)
                                mPinYinList.clear();
                        }
                        if (mEditText != null) {
                            mEditText.setText(null);
                        }
                        mZHKeyBoard.changeEscHighLight(false);
                        break;
                    case ZHKeyBoard.EVENT_CHANGE:
                        clearZHPin();
                        checkTempENPin(false);
                        mZHKeyBoard.changeLang();
//                        resizeKeyboard();
                        hideKeyBoard();
                        showKeyBoard();
                        break;
                    case ZHKeyBoard.EVENT_CAPS_LOCK:
                        mZHKeyBoard.changeCapsLock();
                        break;
                    case ZHKeyBoard.EVENT_SPACE:
                        if (mZHKeyBoard.InputType == ZHKeyBoard.INPUT_ZH_PINYIN) {
                            // 判斷是否有符合的音
                            PinYin obj = checkTempENPin(true);
                            checkAddPinYin(obj);
                        } else {
                            if (ICheckApplication.Param_NameSearchByPinYinMode == 1) {
                                checkSpaceAndSub(" ");
                            } else {
                                if (mEditText != null && mEditText.length() > 0) {
                                    String o_str = mEditText.getText().toString();
                                    String last_char = o_str
                                            .substring(o_str.length() - 1);
                                    if (!last_char.equals(" ")
                                            && !last_char.equals("-")) {
                                        mEditText.append(" ");
                                    }
                                }
                            }
                        }
                        break;
                    case ZHKeyBoard.EVENT_SUB:
                        if (ICheckApplication.Param_NameSearchByPinYinMode == 1) {
                            checkSpaceAndSub("-");
                        } else {
                            if (mEditText != null && mEditText.length() > 0) {
                                String o_str = mEditText.getText().toString();
                                String last_char = o_str.substring(o_str.length() - 1);
                                if (!last_char.equals(" ") && !last_char.equals("-")) {
                                    mEditText.append("-");
                                }
                            }
                        }
                        break;
                    case ZHKeyBoard.EVENT_ZH_TONE2:
                    case ZHKeyBoard.EVENT_ZH_TONE3:
                    case ZHKeyBoard.EVENT_ZH_TONE4:
                    case ZHKeyBoard.EVENT_ZH_TONE5: {
                        // 判斷是否有符合的音
                        PinYin obj = checkTempENPin(true);
                        checkAddPinYin(obj);
                        break;
                    }
                    default:
                        if ((event.EventCode >= ZHKeyBoard.EVENT_a
                                && event.EventCode <= ZHKeyBoard.EVENT_z)
                                || (event.EventCode >= ZHKeyBoard.EVENT_NUM_0
                                && event.EventCode <= ZHKeyBoard.EVENT_NUM_9)) {
                            if (ICheckApplication.Param_NameSearchByPinYinMode == 1) {
                                if (mPinYinList != null) {
                                    mPinYinList.add(new PinYin(event.Text));
                                    refreshShowPinYin();
                                }
                            } else {
                                if (mEditText != null) {
                                    mEditText.append(event.Text);
                                    checkESCHighLight();
                                }
                            }
                        } else if (event.EventCode >= ZHKeyBoard.FIX_FIRST + 1
                                && event.EventCode <= ZHKeyBoard.FIX_FIRST + 41) {
                            int idx = ZHKeyBoard.getZHIndex(event.Text);
                            if (idx >= 0) {
                                ZHPin[idx] = event.Text;
                            }
                            if (idx == 2 || isZHPinFull()) {
                                PinYin obj = checkTempENPin(true);
                                checkAddPinYin(obj);
                            } else {
                                checkTempENPin(false);
                            }
                        }
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    };

    // ESC顏色切回正常
    private void checkESCHighLight() {
//        String n1 = LastNameET.getText().toString();
//        String n2 = FirstNameET.getText().toString();
        boolean have_value = false;
        try {
            for (Object key : PinYinHM.keySet()) {
                String v = ((EditText) key).getText().toString();
                if (!v.isEmpty()) {
                    have_value = true;
                    break;
                }
            }
        } catch (Exception e) {
        }
        if (have_value) {
            mZHKeyBoard.changeEscHighLight(true);
        } else {
            mZHKeyBoard.changeEscHighLight(false);
        }
    }

    // 注音顯示
    private void refreshShowPinYin() {
        if (mEditText != null) {
            String show_str = "";
            String en_str = "";
            if (mPinYinList != null)
                for (PinYin obj : mPinYinList) {
                    show_str += obj.ShowText;
                    en_str += obj.ENText;
                }
            mEditText.setText(show_str);
            System.out.println("顯示:" + show_str);
            System.out.println("實際:" + en_str);
            checkESCHighLight();
        }
    }

    private String getPinYinEN(List<PinYin> list) {
        String en_str = "";
        if (list != null)
            for (PinYin obj : list) {
                en_str += obj.ENText;
            }
        return en_str.replace("-", " ").trim();
    }

    public String getPinYinEN(EditText et) {
        if (!PinYinHM.containsKey(et)) {
            return "";
        }
        return getPinYinEN(PinYinHM.get(et));
    }

    private void checkAddPinYin(PinYin obj) {
        if (ICheckApplication.Param_NameSearchByPinYinMode == KioskSys.NAME_SEARCH_BY_PIN_YIN_MODE_ZH_PINYIN) {
            if (obj != null && mPinYinList != null) {
                if (!mPinYinList.isEmpty()) {//檢查前一個是否為空白,如不是則自動增加
                    PinYin t_obj = mPinYinList.get(mPinYinList.size() - 1);
                    if (!t_obj.ENText.equals(" ")) {
                        mPinYinList.add(new PinYin(" "));
                    }
                }
                mPinYinList.add(obj);
                refreshShowPinYin();
            }
        }
    }

    private void checkSpaceAndSub(String c) {
        if (mPinYinList != null && !mPinYinList.isEmpty()) {//檢查前一個是否為空白,如不是則增加
            PinYin t_obj = mPinYinList.get(mPinYinList.size() - 1);
            if (!t_obj.ENText.equals(" ") && !t_obj.ENText.equals("-")) {
                mPinYinList.add(new PinYin(c));
                refreshShowPinYin();
            }
        }
    }


}
