package sonas.griever.shopee.fm.maintain;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.custom.ShowDialog;
import sonas.griever.shopee.fm.UIFragment;
import sonas.griever.shopee.protocol.HilleverTools;
import sonas.griever.shopee.sys.GSet;

public class ChooseLockCtrlFragment extends UIFragment {

    private static final int CancelID = 310;
    private static final int NextID = 311;
    private static final int ManualOpenID = 312;
    private static final int ECLock1OpenID = 313;
    private static final int ECLock1CloseID = 314;
    private static final int ECLock2OpenID = 315;
    private static final int ECLock2CloseID = 316;


    public ChooseLockCtrlFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public ChooseLockCtrlFragment(Context context) {
        super(context);
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
    }

    private void setComponent() {

        RelativeLayout.LayoutParams rparams = null;
        LinearLayout.LayoutParams lparams = null;

        // Title
        LinearLayout title_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.width = -1;
        rparams.setMargins(GSet.Margin50, getTitleTop(), GSet.Margin50, 0);
        title_layout.setLayoutParams(rparams);
        title_layout.setOrientation(LinearLayout.VERTICAL);
        title_layout.setGravity(Gravity.CENTER);
        MainLayout.addView(title_layout);

        Title_TV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.getMargin(80);
        Title_TV.setLayoutParams(lparams);
        Title_TV.setTextColor(getBigTitleTextColor());
        Title_TV.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        Title_TV.setText(getLString("getChooseMaintainAction"));
        Title_TV.setGravity(Gravity.CENTER);
        setTextBold(Title_TV);
        title_layout.addView(Title_TV);

        TextView title_tv = null;

        LinearLayout menu_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.getMargin(30);
        menu_layout.setLayoutParams(lparams);
        menu_layout.setOrientation(LinearLayout.VERTICAL);
        menu_layout.setGravity(Gravity.CENTER);
        title_layout.addView(menu_layout);

        TextView ManualOpenTV = getButton(ManualOpenID, getLString("getManualOpen"));
        lparams = (LinearLayout.LayoutParams) ManualOpenTV.getLayoutParams();
        lparams.topMargin = GSet.getMargin(100);
        menu_layout.addView(ManualOpenTV);

        LinearLayout row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        row_layout.setLayoutParams(lparams);
        menu_layout.addView(row_layout);

        TextView ECLock1OpenTV = getButton(ECLock1OpenID, getLString("getECLock1Open"));
        lparams = (LinearLayout.LayoutParams) ECLock1OpenTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        row_layout.addView(ECLock1OpenTV);

        TextView ECLock1CloseTV = getButton(ECLock1CloseID, getLString("getECLock1Close"));
        lparams = (LinearLayout.LayoutParams) ECLock1CloseTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        row_layout.addView(ECLock1CloseTV);

        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        row_layout.setLayoutParams(lparams);
        menu_layout.addView(row_layout);

        TextView ECLock2OpenTV = getButton(ECLock2OpenID, getLString("getECLock2Open"));
        lparams = (LinearLayout.LayoutParams) ECLock2OpenTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        row_layout.addView(ECLock2OpenTV);

        TextView ECLock2CloseTV = getButton(ECLock2CloseID, getLString("getECLock2Close"));
        lparams = (LinearLayout.LayoutParams) ECLock2CloseTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        row_layout.addView(ECLock2CloseTV);

        LinearLayout bottom_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rparams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        bottom_layout.setLayoutParams(rparams);
        bottom_layout.setOrientation(LinearLayout.HORIZONTAL);
        bottom_layout.setGravity(Gravity.CENTER);
        bottom_layout.setPadding(GSet.Margin10, 0, GSet.Margin50, GSet.Margin30);
        MainLayout.addView(bottom_layout);

        // 回首頁
        bottom_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottom_layout.setLayoutParams(rparams);
        bottom_layout.setOrientation(LinearLayout.HORIZONTAL);
        bottom_layout.setGravity(Gravity.CENTER);
        bottom_layout.setPadding(GSet.Margin50, 0, GSet.Margin10, GSet.Margin30);
        MainLayout.addView(bottom_layout);

        TextView BackTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        BackTV.setLayoutParams(lparams);
        BackTV.setGravity(Gravity.CENTER);
        BackTV.setTextColor(getDrawablePack().DefBackBtnTextColor);
        setBackground(BackTV, getDefBackBtnBGDrawable());
        BackTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        BackTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        BackTV.setText(getBackArrowLS("getPrePage"));
        BackTV.setId(CancelID);
        BackTV.setOnClickListener(onClickListener);
        bottom_layout.addView(BackTV);

    }

    public TextView getButton(int id, String txt) {
        TextView btn = new TextView(getActivity());
        ViewGroup.LayoutParams lparams = GView.getLLParam();
        btn.setLayoutParams(lparams);
        btn.setGravity(Gravity.CENTER);
        btn.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(btn, getDefMenuBtnBGDrawable());
        btn.setTextSize(GSet.getScaleFloat(BigTitleSize));
        btn.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20, GSet.Margin10);
        btn.setText(txt);
        btn.setId(id);
        btn.setOnClickListener(onClickListener);
        return btn;
    }

    private void goChooseMaintainAction() {
        MainActivity.popBack();
        ChooseMaintainActionFragment fm = new ChooseMaintainActionFragment(mContext);
        MainActivity.changeFragment(fm, ChooseMaintainActionFragment.class);
    }

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            refreshNewIdleTime();
            switch (view.getId()) {
                case CancelID:
                    goChooseMaintainAction();
                    break;
                case NextID:
                    break;
                case ManualOpenID:
                case ECLock1OpenID:
                case ECLock1CloseID:
                case ECLock2OpenID:
                case ECLock2CloseID:
                    new Thread() {
                        @Override
                        public void run() {
                            super.run();
                            try {
                                HilleverTools.HilleverPack res = null;
                                final String name = ((TextView) view).getText().toString();
                                switch (view.getId()) {
                                    case ManualOpenID:
                                        res = SerialCoreManager.instance().lockCtrlThread.ctrlManualDoor();
                                        break;
                                    case ECLock1OpenID:
                                        res = SerialCoreManager.instance().lockCtrlThread.ctrlCellLight(true);
                                        break;
                                    case ECLock1CloseID:
                                        res = SerialCoreManager.instance().lockCtrlThread.ctrlCellLight(false);
                                        break;
                                    case ECLock2OpenID:
                                        res = SerialCoreManager.instance().lockCtrlThread.ctrlKitchenLight(true);
                                        break;
                                    case ECLock2CloseID:
                                        res = SerialCoreManager.instance().lockCtrlThread.ctrlKitchenLight(false);
                                        break;
                                }
                                if (res != null && res.isFormatOk()) {
                                    mHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            ShowDialog.showToastView(name + "成功", true);
                                        }
                                    });
                                } else {
                                    mHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            ShowDialog.showToastView(name + "失敗");
                                        }
                                    });
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }.start();
                    break;
            }
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        startNewIdleProgress();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

}
