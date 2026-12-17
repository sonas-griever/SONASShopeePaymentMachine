package sonas.griever.shopee.fm.maintain;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.fm.UIFragment;
import sonas.griever.shopee.sys.GSet;

public class ChooseMaintainActionFragment extends UIFragment {

    private static final int CancelID = 310;
    private static final int NextID = 311;
    private static final int MaintainID = 312;
    private static final int PatchCashID = 313;
    private static final int LockCtrlID = 314;
    private static final int PatchLockCtrlID = 315;


    public ChooseMaintainActionFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public ChooseMaintainActionFragment(Context context) {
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

        TextView LockCtrlTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.getMargin(100);
        LockCtrlTV.setLayoutParams(lparams);
        LockCtrlTV.setGravity(Gravity.CENTER);
        LockCtrlTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(LockCtrlTV, getDefMenuBtnBGDrawable());
        LockCtrlTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        LockCtrlTV.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20, GSet.Margin10);
        LockCtrlTV.setText(getLString("getLockCtrl"));
        LockCtrlTV.setId(LockCtrlID);
        LockCtrlTV.setOnClickListener(onClickListener);
        menu_layout.addView(LockCtrlTV);

        TextView PatchLockCtrlTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        PatchLockCtrlTV.setLayoutParams(lparams);
        PatchLockCtrlTV.setGravity(Gravity.CENTER);
        PatchLockCtrlTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(PatchLockCtrlTV, getDefMenuBtnBGDrawable());
        PatchLockCtrlTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        PatchLockCtrlTV.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20, GSet.Margin10);
        PatchLockCtrlTV.setText(getLString("getPatchLockCtrl"));
        PatchLockCtrlTV.setId(PatchLockCtrlID);
        PatchLockCtrlTV.setOnClickListener(onClickListener);
        menu_layout.addView(PatchLockCtrlTV);

        TextView MaintainTV = new TextView(getActivity());
        lparams = GView.getLLParam();
//        lparams.topMargin = GSet.getMargin(100);
        lparams.topMargin = GSet.Margin50;
        MaintainTV.setLayoutParams(lparams);
        MaintainTV.setGravity(Gravity.CENTER);
        MaintainTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(MaintainTV, getDefMenuBtnBGDrawable());
        MaintainTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        MaintainTV.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20, GSet.Margin10);
        MaintainTV.setText(getLString("getMaintain"));
        MaintainTV.setId(MaintainID);
        MaintainTV.setOnClickListener(onClickListener);
        menu_layout.addView(MaintainTV);

        TextView PatchCashTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        PatchCashTV.setLayoutParams(lparams);
        PatchCashTV.setGravity(Gravity.CENTER);
        PatchCashTV.setTextColor(getDrawablePack().DefMenuBtnTextColor);
        setBackground(PatchCashTV, getDefMenuBtnBGDrawable());
        PatchCashTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        PatchCashTV.setPadding(GSet.Margin20, GSet.Margin10, GSet.Margin20, GSet.Margin10);
        PatchCashTV.setText(getLString("getPatchCash"));
        PatchCashTV.setId(PatchCashID);
        PatchCashTV.setOnClickListener(onClickListener);
        menu_layout.addView(PatchCashTV);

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
        BackTV.setText(getBackArrowLS("getHome"));
        BackTV.setId(CancelID);
        BackTV.setOnClickListener(onClickListener);
        bottom_layout.addView(BackTV);

    }

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            refreshNewIdleTime();
            switch (view.getId()) {
                case CancelID:
                    MainActivity.popBack();
                    break;
                case NextID:
                    break;
                case LockCtrlID:
                    goChooseLockCtrl();
                    break;
                case PatchLockCtrlID:
                    goChoosePatchLockCtrl();
                    break;
                 case MaintainID:
                    goCashModuleFlowDispenseTest();
                    break;
                case PatchCashID:
                    goGuardSettleAccounting();
                    break;
            }
        }
    };

    public void goChooseLockCtrl() {
        MainActivity.popBack();
        ChooseLockCtrlFragment fm = new ChooseLockCtrlFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, ChooseLockCtrlFragment.class);
    }

    public void goChoosePatchLockCtrl() {
        MainActivity.popBack();
        ChoosePatchLockCtrlFragment fm = new ChoosePatchLockCtrlFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, ChoosePatchLockCtrlFragment.class);
    }

    public void goCashModuleFlowDispenseTest() {
        MainActivity.popBack();
        CashModuleTestDispenseFragment fm = new CashModuleTestDispenseFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, CashModuleTestDispenseFragment.class);

//        CashModuleFlowReceiveTestFragment fm = new CashModuleFlowReceiveTestFragment(mContext);
//        fm.putExParam(ExtraParamHM);
//        MainActivity.changeFragment(fm, CashModuleFlowReceiveTestFragment.class);
    }

    public void goGuardSettleAccounting() {
        MainActivity.popBack();
        GuardSettleAccountingFragment fm = new GuardSettleAccountingFragment(mContext);
        fm.putExParam(ExtraParamHM);
        MainActivity.changeFragment(fm, GuardSettleAccountingFragment.class);
    }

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
