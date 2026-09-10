package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.sys.AudioParam;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.LangPack;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.soyal.standard.obj.DeviceEventCode;
import sonas.griever.zxing.EPSONPrinter;

public class ShowCustomMsgFragment extends DefFragment {

    private static final int TitleID = 309;
    private static final int RetryBtnID = 312;

    private TextView SubTitleTV;
    private String TitleStr;
    private String SubTitleStr;
    private boolean backCard = false;
    private boolean CallSIP = false;
    private int DelayBackHome = 7;
    private String Audio;

    private String PrintTitleStr = "";
    private String PrintMsg;

    private TextView MsgTV;
    private TextView RetryTV;

    public void setAudio(String audio) {
        Audio = audio;
    }

    public void setCallSIP(boolean call_sip) {
        CallSIP = call_sip;
    }

    public void setTitle(String title) {
        TitleStr = title;
    }

    public void setSubTitle(String title) {
        SubTitleStr = title;
    }

    public void setBackCard(boolean back_card) {
        backCard = back_card;
    }

    public void setDelayBackHome(int delay) {
        DelayBackHome = delay;
    }

    public void setPrintMsg(String title) {
        PrintMsg = title;
    }

    public void setPrintTitle(String title) {
        PrintTitleStr = title;
    }

    public ShowCustomMsgFragment() {
        super(MainActivity.instance);
    }

    @Override
    public boolean isShowBackHomeTip() {
        return false;
    }

    @SuppressLint("ValidFragment")
    public ShowCustomMsgFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MainLayout = new RelativeLayout(getActivity());
        setComponent();
        if (backCard) {
            if (Audio != null) {
                playAudio(Audio);
            } else {
                playAudio(AudioParam.PLEASE_RECEIVE_ROOM_CARD_AND_KEEP);
            }
        }

        if (GTools.hasStringValue(PrintMsg) && ICheckApplication.Param_PrintCustomMsgReceipt == 1) {
//            showHomeIcon(false);
            MsgTV.setVisibility(View.VISIBLE);
            printRunnable();//列印小白單
        } else {
            setNewIdleSec(DelayBackHome);
            initNewIdleTimer();
//            setIdleSec(DelayBackHome);
//            initIdleTimer();
        }
//        saveOperationEventLog(0, "進入" + getOperationName(), null, SubTitleStr);

        ExtraParamHM.remove(SysParam.BookingData);
        ExtraParamHM.remove(SysParam.AthenaWIOrderRes);
        ExtraParamHM.remove(SysParam.AthenaCIOrderRes);

    }

    @Override
    protected void onNewIdleFinish() {
//        super.onNewIdleFinish();
        MainActivity.popBack();
    }

    @Override
    public String getOperationName() {
        return "顯示訊息頁";
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        // Title
        LinearLayout title_layout = new LinearLayout(getActivity());
        title_layout.setId(TitleID);
        rparams = GView.getRLParam();
        rparams.width = -1;
        rparams.setMargins(GSet.getMargin(100), GSet.getMargin(150), GSet.getMargin(100), 0);
        title_layout.setLayoutParams(rparams);
        title_layout.setOrientation(LinearLayout.VERTICAL);
        title_layout.setGravity(Gravity.CENTER);
        MainLayout.addView(title_layout);

        SubTitleTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        SubTitleTV.setLayoutParams(lparams);
        SubTitleTV.setTextColor(getSubTitleTextColor());
        SubTitleTV.setTextSize(GSet.getScaleFloat(BigSTitleSize));
        SubTitleTV.setText(SubTitleStr);
        SubTitleTV.setGravity(Gravity.LEFT);
        if (isShadow()) {
            SubTitleTV.setShadowLayer(1, 0, 3.5f, getShadowColor());
        }
        SubTitleTV.setLineSpacing(GSet.Margin30, 1);
        title_layout.addView(SubTitleTV);


        MsgTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.setMargins(GSet.getMargin(120), GSet.Margin30, GSet.getMargin(120), 0);
        MsgTV.setLayoutParams(lparams);
        MsgTV.setTextColor(getNormalTextColor());
        MsgTV.setGravity(Gravity.LEFT);
        MsgTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        MsgTV.setText(LangPack.getPrinting());
        MsgTV.setVisibility(View.GONE);
        title_layout.addView(MsgTV);

        LinearLayout center_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.topMargin = GSet.Margin20;
        center_layout.setLayoutParams(lparams);
        center_layout.setGravity(Gravity.CENTER);
        title_layout.addView(center_layout);

        RetryTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        RetryTV.setTextSize(GSet.getScaleFloat(SmallTitleSize));
        RetryTV.setTextColor(getDefBtnTextColor());
        RetryTV.setGravity(Gravity.CENTER);
        RetryTV.setBackground(getDefBtnBGDrawable());
        RetryTV.setLayoutParams(lparams);
        RetryTV.setPadding(GSet.Margin50, GSet.Margin20, GSet.Margin50, GSet.Margin20);
        RetryTV.setId(RetryBtnID);
        RetryTV.setText(LangPack.getReprint());
        RetryTV.setOnClickListener(IconClickListener);
        RetryTV.setVisibility(View.GONE);
        center_layout.addView(RetryTV);

    }


    private View.OnClickListener IconClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case RetryBtnID:
                    Retry();
                    break;
            }
        }
    };

    public void atRetry() {
        if (RetryTV.getVisibility() == View.VISIBLE) {
            Retry();
        }
    }

    private void Retry() {
        releaseIdleTimer();
        showHomeIcon(false);
        RetryTV.setVisibility(View.INVISIBLE);
        MsgTV.setText(LangPack.getPrinting());
        MsgTV.setTextColor(getSubTitleTextColor());
        printRunnable();
        // OnViewSyncSend();
    }

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
        if (isAlreadyRemove) {
//            showHomeIcon(true);
        }
    }

    private Runnable printRunnable;

    /* 資料 */
    public synchronized void printRunnable() {
        if (printRunnable != null) {
            return;
        }
        printRunnable = mPrintRunnable;
        ICheckApplication.cachedThreadPool.execute(printRunnable);
    }

    private Runnable mPrintRunnable = new Runnable() {

        @Override
        public void run() {
            try {
                boolean print = false;
                // if (!is_print_invoice) {
                print = printExInfo();
                // }

                if (!print) {
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            showHomeIcon(true);
                            RetryTV.setVisibility(View.VISIBLE);
                            String msg = "Error Code:"
                                    + DeviceEventCode.EVENT_CODE_PRINTING_EX_INFO_FAIL
                                    + "\n" + LangPack.getPrintingFailure();
                            MsgTV.setTextColor(getErrorNoticeTextColor());
                            MsgTV.setText(msg);
                            try {
                                String desc = "列印小白單失敗:" + PrintMsg;
//                                ICheckLog.insertICheckLog(desc, ICheckLog.TYPE_ERROR);
                            } catch (Exception e2) {
                            }
                        }
                    });
                } else {
//                    setIdleSec(DelayBackHome);
//                    initIdleTimer();
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setNewIdleSec(DelayBackHome);
                            initNewIdleTimer();
                            MsgTV.setText(null);
                        }
                    });
                }
            } catch (Exception e) {
            } finally {
                printRunnable = null;
            }

        }
    };

    private boolean printExInfo() {

        int error = 0;
        boolean result = false;

        EPSONPrinter.PrintPack pack = null;

        try {
            pack = EPSONPrinter.getExInformationBmp(PrintTitleStr, SubTitleStr, PrintMsg);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (pack == null) {
            return false;
        }

        result = printDocument(pack);

        return result;
    }

    @Override
    protected void onIdleFinish() {
//        super.onIdleFinish();
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                    ShowCustomMsgFragment.super.onIdleFinish();
            }
        });
    }

}
