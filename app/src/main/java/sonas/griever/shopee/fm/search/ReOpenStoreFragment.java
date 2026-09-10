package sonas.griever.shopee.fm.search;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.other.tools.PDFToBitmap;
import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.fm.UIFragment;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.sys.GSet;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.zxing.EPSONPrinter;

public class ReOpenStoreFragment extends UIFragment {

    private static final int CancelID = 310;
    private static final int NextID = 311;

    private TextView NextTV;

    public ReOpenStoreFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public ReOpenStoreFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
        processRequest();
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        // Title
        LinearLayout title_layout = new LinearLayout(getActivity());
//        title_layout.setId(TitleID);
        rparams = GView.getRLParam();
        rparams.width = -1;
        rparams.setMargins(GSet.Margin50, getTitleTop(), GSet.Margin50, 0);
        title_layout.setLayoutParams(rparams);
        title_layout.setOrientation(LinearLayout.VERTICAL);
        title_layout.setGravity(Gravity.CENTER);
        MainLayout.addView(title_layout);

        Title_TV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        Title_TV.setLayoutParams(lparams);
        Title_TV.setTextColor(getNormalTextColor());
        Title_TV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        Title_TV.setText(getLString("getReOpenFinish"));
        setTextBold(Title_TV);
        title_layout.addView(Title_TV);

        TextView title_tv = null;

        title_tv = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        title_tv.setLayoutParams(lparams);
        title_tv.setTextColor(getBigTitleTextColor());
        title_tv.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        title_tv.setText(getLString("getReOpenTipMemo"));
        setTextBold(title_tv);
        title_layout.addView(title_tv);

        ImageView memo_tv = new ImageView(getActivity());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.setMargins(GSet.Margin50, GSet.Margin30, GSet.Margin50, GSet.Margin10);
        memo_tv.setLayoutParams(lparams);
        memo_tv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        memo_tv.setImageBitmap(getLDrawableO("reopen_receipt_memo"));
        title_layout.addView(memo_tv);


        LinearLayout bottom_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        lparams.width = -1;
        bottom_layout.setLayoutParams(lparams);
        bottom_layout.setOrientation(LinearLayout.VERTICAL);
        bottom_layout.setGravity(Gravity.CENTER);
        title_layout.addView(bottom_layout);

        NextTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        NextTV.setLayoutParams(lparams);
        NextTV.setGravity(Gravity.CENTER);
        NextTV.setTextColor(getDrawablePack().DefNextBtnTextColor);
        setBackground(NextTV, getDefNextBtnBGDrawable());
        NextTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        NextTV.setOnClickListener(onClickListener);
        NextTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        NextTV.setText(getNextArrowLS("getHome"));
        NextTV.setId(NextID);
        bottom_layout.addView(NextTV);

        NextTV.setVisibility(View.GONE);

    }

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            switch (view.getId()) {
                case NextID:
                    MainActivity.popBack();
                    break;
            }
        }
    };

    /**
     * 查詢訂單
     */
    private Runnable processRunnable;

    public synchronized void processRequest() {
        if (processRunnable != null) {
            return;
        }
        showWaitingDialog();
        processRunnable = requestRunnable;
        ICheckApplication.cachedThreadPool.execute(processRunnable);
    }

    private Runnable requestRunnable = new Runnable() {
        @Override
        public void run() {
            ShopeeTools.ShopeeComplete c_obj = null;
            try {
                c_obj = getExParam(SysParam.ShopeeComplete, ShopeeTools.ShopeeComplete.class);
                for (int i = 0; i < c_obj.print_info_list.size(); i++) {
                    EPSONPrinter.PrintPack pack = PDFToBitmap.getPrintPackByPDFData(c_obj.print_info_list.get(i));
                    if (pack != null) {
                        printDocument(pack);
                    }
                    GTools.Sleep(200);
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    ShopeeTools.ShopeeBooking b_obj = getExParam(SysParam.ShopeeBooking, ShopeeTools.ShopeeBooking.class);
                    ICheckLog.insertICheckLog("列印失敗:" + b_obj.outbound_task_id, ICheckLog.TYPE_ERROR);
//                    saveOperationEventLog(0, getOperationName() + " " + "請求失敗", null, desc);
                } catch (Exception e2) {
                }
            } finally {
                dismissWaitingDialog();
                processRunnable = null;
                setIdleSec(20);
                initIdleTimer();
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        NextTV.setVisibility(View.VISIBLE);
                    }
                });
            }
        }
    };

}
