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
import sonas.griever.shopee.sys.GSet;

/**
 * 換補時同時開關上門電插鎖、下門電插鎖、上門磁吸鎖。
 */
public class ChoosePatchLockCtrlFragment extends UIFragment {

    private static final int CancelID = 310;
    private static final int OpenID = 312;
    private static final int CloseID = 313;

    public ChoosePatchLockCtrlFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public ChoosePatchLockCtrlFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
    }

    private void setComponent() {
        RelativeLayout.LayoutParams rparams;
        LinearLayout.LayoutParams lparams;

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
        Title_TV.setText(getLString("getPatchLockCtrl"));
        Title_TV.setGravity(Gravity.CENTER);
        setTextBold(Title_TV);
        title_layout.addView(Title_TV);

        LinearLayout menu_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.getMargin(130);
        menu_layout.setLayoutParams(lparams);
        menu_layout.setOrientation(LinearLayout.HORIZONTAL);
        menu_layout.setGravity(Gravity.CENTER);
        title_layout.addView(menu_layout);

        TextView openTV = getButton(OpenID, getLString("getPatchLockOpen"));
        lparams = (LinearLayout.LayoutParams) openTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        menu_layout.addView(openTV);

        TextView closeTV = getButton(CloseID, getLString("getPatchLockClose"));
        lparams = (LinearLayout.LayoutParams) closeTV.getLayoutParams();
        lparams.leftMargin = GSet.Margin10;
        lparams.rightMargin = GSet.Margin10;
        menu_layout.addView(closeTV);

        LinearLayout bottom_layout = new LinearLayout(getActivity());
        rparams = GView.getRLParam();
        rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottom_layout.setLayoutParams(rparams);
        bottom_layout.setOrientation(LinearLayout.HORIZONTAL);
        bottom_layout.setGravity(Gravity.CENTER);
        bottom_layout.setPadding(GSet.Margin50, 0, GSet.Margin10, GSet.Margin30);
        MainLayout.addView(bottom_layout);

        TextView backTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        backTV.setLayoutParams(lparams);
        backTV.setGravity(Gravity.CENTER);
        backTV.setTextColor(getDrawablePack().DefBackBtnTextColor);
        setBackground(backTV, getDefBackBtnBGDrawable());
        backTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        backTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        backTV.setText(getBackArrowLS("getPrePage"));
        backTV.setId(CancelID);
        backTV.setOnClickListener(onClickListener);
        bottom_layout.addView(backTV);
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
                case OpenID:
                case CloseID:
                    final boolean open = view.getId() == OpenID;
                    final String name = ((TextView) view).getText().toString();
                    new Thread() {
                        @Override
                        public void run() {
                            super.run();
                            try {
                                boolean ok = false;
                                SerialCoreManager.SerialPortThread thread = SerialCoreManager.instance().lockCtrlThread;
                                if (thread != null) {
                                    ok = thread.ctrlPatchDoorLocks(open);
                                }
                                final boolean success = ok;
                                mHandler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (success) {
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
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
    }
}
