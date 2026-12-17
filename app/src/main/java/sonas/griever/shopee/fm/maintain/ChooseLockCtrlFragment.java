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
    private static final int PrinterOpenID = 312;
    private static final int UpperElectricOpenID = 313;
    private static final int UpperElectricCloseID = 314;
    private static final int LowerElectricOpenID = 315;
    private static final int LowerElectricCloseID = 316;
    private static final int UpperMagneticOpenID = 317;
    private static final int UpperMagneticCloseID = 318;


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
        Title_TV.setText(getLString("getLockCtrl"));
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

        TextView printerOpenTV = getButton(PrinterOpenID, getLString("getPrinterLockOpen"));
        lparams = (LinearLayout.LayoutParams) printerOpenTV.getLayoutParams();
        lparams.topMargin = GSet.getMargin(100);
        menu_layout.addView(printerOpenTV);

        addLockRow(menu_layout, UpperElectricOpenID, getLString("getUpperElectricLockOpen"),
                UpperElectricCloseID, getLString("getUpperElectricLockClose"));
        addLockRow(menu_layout, LowerElectricOpenID, getLString("getLowerElectricLockOpen"),
                LowerElectricCloseID, getLString("getLowerElectricLockClose"));
        addLockRow(menu_layout, UpperMagneticOpenID, getLString("getUpperMagneticLockOpen"),
                UpperMagneticCloseID, getLString("getUpperMagneticLockClose"));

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

    private void addLockRow(LinearLayout menu_layout, int openId, String openText, int closeId, String closeText) {
        LinearLayout row_layout = new LinearLayout(getActivity());
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
        row_layout.setLayoutParams(lparams);
        menu_layout.addView(row_layout);

        TextView openTV = getButton(openId, openText);
        lparams = (LinearLayout.LayoutParams) openTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        row_layout.addView(openTV);

        TextView closeTV = getButton(closeId, closeText);
        lparams = (LinearLayout.LayoutParams) closeTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        row_layout.addView(closeTV);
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
                case PrinterOpenID:
                case UpperElectricOpenID:
                case UpperElectricCloseID:
                case LowerElectricOpenID:
                case LowerElectricCloseID:
                case UpperMagneticOpenID:
                case UpperMagneticCloseID:
                    new Thread() {
                        @Override
                        public void run() {
                            super.run();
                            try {
                                HilleverTools.HilleverPack res = null;
                                final String name = ((TextView) view).getText().toString();
                                SerialCoreManager.SerialPortThread thread = SerialCoreManager.instance().lockCtrlThread;
                                if (thread != null) {
                                    switch (view.getId()) {
                                        case PrinterOpenID:
                                            res = thread.ctrlPrinterLock();
                                            break;
                                        case UpperElectricOpenID:
                                            res = thread.ctrlUpperElectricLock(true);
                                            break;
                                        case UpperElectricCloseID:
                                            res = thread.ctrlUpperElectricLock(false);
                                            break;
                                        case LowerElectricOpenID:
                                            res = thread.ctrlLowerElectricLock(true);
                                            break;
                                        case LowerElectricCloseID:
                                            res = thread.ctrlLowerElectricLock(false);
                                            break;
                                        case UpperMagneticOpenID:
                                            res = thread.ctrlUpperMagneticLock(true);
                                            break;
                                        case UpperMagneticCloseID:
                                            res = thread.ctrlUpperMagneticLock(false);
                                            break;
                                    }
                                }
                                final boolean ok = res != null && HilleverTools.isOperationSuccess(res);
                                mHandler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (ok) {
                                            ShowDialog.showToastView(name + "成功", true);
                                        } else {
                                            ShowDialog.showToastView(name + "失敗");
                                        }
                                    }
                                });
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
