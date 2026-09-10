package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.custom.CKeyBoard;
import sonas.griever.shopee.custom.CRightKeyBoard;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.soyal.standard.obj.KioskSys;

public class DefFragment extends FlowFragment {

    public static final int QUERY_METHOD_BY_BR_PMS_NO = 0;
    public static final int QUERY_METHOD_INPUT_NO = 1;
    public static final int QUERY_METHOD_RV_UPSELL = 2;
    public static final int QUERY_METHOD_IHOTEL_HUB = 3;
    public static final int QUERY_METHOD_NOT_ASSIGN_ROOM = 4;
    public static final int QUERY_METHOD_AUTO_ASSIGN_NOT_ASSIGN_ROOM = 5;
    public static final int QUERY_METHOD_AUTO_ASSIGN_DIRTY_ROOM = 6;
    public static final int QUERY_METHOD_ABOVE_CI_RE_SEARCH = 7; //　入住前重新確認訂單
    public static final int QUERY_METHOD_ADVANCE_CI_CONV_CI = 8; //　預先登記轉入住重新確認訂單
    public static final int QUERY_METHOD_PMS_ASSIGN_RE_SEARCH = 9; //　KUNLUN檢查房間重新房排同步
    public static final int QUERY_METHOD_AUTO_ASSIGN_MULTI_BOOKING_NOT_ASSIGN = 10;// 多單排房重查

    public static final int PMS_VALUE_TYPE_PMS_NO = 0;// PMS No
    public static final int PMS_VALUE_TYPE_NAME = 1;//
    public static final int PMS_VALUE_TYPE_MOBILE = 2;//

    public DefFragment() {
        super();
    }

    @SuppressLint("ValidFragment")
    public DefFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    // 右側鍵盤需切割左右Layout
    public RelativeLayout MainContentLayout;

    public void initMainContentLayoutByRightKB() {
        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        MainContentLayout = new RelativeLayout(getActivity());
        switch (ICheckApplication.Param_ShowKeyBoardMode) {
            case KioskSys.SHOW_KEY_BOARD_MODE_RIGHT:
                LinearLayout temp_layout = new LinearLayout(getActivity());
                rparams = GView.getRLParam();
                rparams.width = -1;
                rparams.height = -1;
                temp_layout.setLayoutParams(rparams);
                MainLayout.addView(temp_layout);

                lparams = GView.getLLParam();
                lparams.width = 0;
                lparams.height = -1;
                lparams.weight = 1;
                MainContentLayout.setLayoutParams(lparams);
                temp_layout.addView(MainContentLayout);

                LinearLayout space_layout = new LinearLayout(getActivity());
                lparams.width = 0;
                lparams.height = -1;
                lparams.weight = 1;
                space_layout.setLayoutParams(lparams);
                temp_layout.addView(space_layout);
                break;
            default:
                rparams = GView.getRLParam();
                rparams.width = -1;
                rparams.height = -1;
                MainContentLayout.setLayoutParams(rparams);
                MainLayout.addView(MainContentLayout);
                break;
        }
    }

    // 畫面右側鍵盤
    private CRightKeyBoard mRightKeyBoard;
    private EditText mRightKeyBoardEditText;

    public void initRightKeyBoard(ViewGroup main_layout) {
        mRightKeyBoard = new CRightKeyBoard(mContext);
        mRightKeyBoard.setOnKeyBoardTouchListener(mListener);
    }

    public void setRightKeyboard(EditText et, int type, int input_type) {
        et.setInputType(input_type);
        et.setTag(type);
        et.setOnClickListener(onEditTextClickListener);
        et.setOnFocusChangeListener(onEditTextFocusListener);
    }

    public void setRightKeyboard(EditText et, int type) {
        setRightKeyboard(et, type, InputType.TYPE_NULL);
    }

    public CRightKeyBoard.OnKeyBoardTouchListener mListener = new CRightKeyBoard.OnKeyBoardTouchListener() {

        @Override
        public void OnKeyBoardTouch(CRightKeyBoard.KeyPad event) {
            try {
                switch (event.EventCode) {
                    case CKeyBoard.EVENT_BACK:
                        if (mRightKeyBoardEditText != null) {
                            String str = mRightKeyBoardEditText.getText().toString();
                            if (str.length() > 0) {
                                mRightKeyBoardEditText.setText(str.substring(0, str.length() - 1));
                            }
                        }
                        break;
                    case CKeyBoard.EVENT_ESC:
//                        removeEditText();
                        break;
                    case CKeyBoard.EVENT_CAPS_LOCK:

                        break;
                    case CKeyBoard.EVENT_CHANGE:

                        break;
                    case CKeyBoard.EVENT_SPACE:
                        if (mRightKeyBoardEditText != null)
                            mRightKeyBoardEditText.append(" ");
                        break;
                    case CKeyBoard.EVENT_SHOW_KEYBOARD:
//                        showKeyBoard();
                        break;
                    case CKeyBoard.EVENT_HIDE_KEYBOARD:
//                        hideKeyBoard();
                        break;
                    default:
                        if (mRightKeyBoardEditText != null) {
                            mRightKeyBoardEditText.append(event.Text);
                        }
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    public View.OnClickListener onEditTextClickListener = new View.OnClickListener() {

        @Override
        public void onClick(View v) {
            setRightKeyBoardEditText((EditText) v, (Integer) v.getTag());
        }
    };

    public View.OnFocusChangeListener onEditTextFocusListener = new View.OnFocusChangeListener() {

        @Override
        public void onFocusChange(final View v, final boolean hasFocus) {
            if (hasFocus) {
                setRightKeyBoardEditText((EditText) v, (Integer) v.getTag());
            } else {
                removeRightKeyBoardEditText();
            }
        }
    };

    public void setRightKeyBoardEditText(EditText et, int type) {
        mRightKeyBoardEditText = et;
        mRightKeyBoard.setInputType(type);
        mRightKeyBoard.reset();
        showRightKeyBoard();
    }

    public void removeRightKeyBoardEditText() {
        hideRightKeyBoard();
    }

    public void showRightKeyBoard() {
        if (mRightKeyBoard.getParent() == null) {
            MainLayout.addView(mRightKeyBoard);
        }
        try {
            if (mRightKeyBoard.getParent() != null) {
                ((ViewGroup) mRightKeyBoard.getParent()).removeView(mRightKeyBoard);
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
        mRightKeyBoard.setLayoutParams(rparams);
        System.out.println("RightKeyBoard " + x + "," + y + " " + mRightKeyBoard.getCustomHeight());
        MainLayout.addView(mRightKeyBoard);
    }

    public void hideRightKeyBoard() {
        try {
            if (mRightKeyBoard.getParent() != null) {
                ((ViewGroup) mRightKeyBoard.getParent()).removeView(mRightKeyBoard);
            }
        } catch (Exception e) {
        }
    }

    public boolean needCountCCSettle(int mode) {
        switch (mode) {// 注意信用卡機需新增
            case KioskSys.CREDIT_CARD_TAISHIN_CCM:
            case KioskSys.CREDIT_CARD_NCCC_CCM:
            case KioskSys.CREDIT_CARD_FIRST_BANK_CCM:
            case KioskSys.CREDIT_CARD_LAND_BANK_API:
            case KioskSys.CREDIT_CARD_FIRST_BANK_API:
            case KioskSys.CREDIT_CARD_HITRUST:
            case KioskSys.CREDIT_CARD_CTBCBANK:
            case KioskSys.CREDIT_CARD_STRIPE:
            case KioskSys.CREDIT_CARD_NCCC_WEB:
            case KioskSys.CREDIT_CARD_TAISHIN_WEB:
            case KioskSys.CREDIT_CARD_ESUN_WEB:
            case KioskSys.CREDIT_CARD_TAISHIN_CCM_BY_PASS_CCTOOL:
            case KioskSys.CREDIT_CARD_BBPOS_CCM:
            case KioskSys.CREDIT_CARD_TCB_V3C_CCM:
            case KioskSys.CREDIT_CARD_GLOBAL_PAY_S300_CCM:
            case KioskSys.CREDIT_CARD_FOCAS_WI:
            case KioskSys.CREDIT_CARD_GLOBAL_PAY_S300_CCM_BY_CCTOOL:
            case KioskSys.CREDIT_CARD_TCB_V3C_CCM_BY_CCTOOL:
            case KioskSys.CREDIT_CARD_SHIFT4_GATEWAY_API:
            case KioskSys.CREDIT_CARD_NCCC_VEGA3000_CCM:
            case KioskSys.CREDIT_CARD_TAISHIN_S300_CCM_RS232:
            case KioskSys.CREDIT_CARD_NCCC_VEGA3000_CCM_BY_CCTOOL:
            case KioskSys.CREDIT_CARD_PAYNOW_CCM:
            case KioskSys.CREDIT_CARD_CATHAY_BK_AS350_CCM_RS232:
            case KioskSys.CREDIT_CARD_GLOBAL_PAY_A80_CCM_RS232:
            case KioskSys.CREDIT_CARD_CTBC_BK_AS350_CCM_RS232:
            case KioskSys.CREDIT_CARD_LAND_BK_V3C_CCM_RS232:
            case KioskSys.CREDIT_CARD_SINO_PAC_BK_VX520_CCM_RS232:
            case KioskSys.CREDIT_CARD_MEGA_BANK_UPT1000F_CCM_RS232:
            case KioskSys.CREDIT_CARD_UBOT_S300_CCM_RS232:
            case KioskSys.CREDIT_CARD_GLOBALPAYMENTS_A920_CCM_TCP:
                return true;
        }
        return false;
    }

}
