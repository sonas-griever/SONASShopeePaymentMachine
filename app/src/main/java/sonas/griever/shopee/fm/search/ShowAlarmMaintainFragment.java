package sonas.griever.shopee.fm.search;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.fm.UIFragment;
import sonas.griever.shopee.sys.GSet;

public class ShowAlarmMaintainFragment extends UIFragment {

    private static final int NextID = 311;

    private TextView MainMsgTV;
    private TextView SubMsgTV;
    private TextView MemoMsgTV;
    private TextView NextTV;

    private String MainMsg;
    private String SubMsg;

    public void setShowMsg(String m1, String m2) {
        MainMsg = m1;
        SubMsg = m2;
    }

    public ShowAlarmMaintainFragment() {
        super(MainActivity.instance);
    }

    @SuppressLint("ValidFragment")
    public ShowAlarmMaintainFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainLayout = new RelativeLayout(getActivity());
        setComponent();
        showMsg();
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

        LinearLayout row_layout = null;
        TextView title_tv = null;

        row_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.getMargin(80);
        row_layout.setLayoutParams(lparams);
        row_layout.setGravity(Gravity.CENTER_VERTICAL);
        title_layout.addView(row_layout);

        ImageView alarm_tv = new ImageView(getActivity());
        lparams = GView.getLLParam();
        lparams.setMargins(GSet.Margin5, 0, GSet.Margin5, 0);
        alarm_tv.setLayoutParams(lparams);
        GSet.setViewSize(50, 50, alarm_tv);
        alarm_tv.setImageBitmap(getLDrawableO("alarm_mark"));
        alarm_tv.setColorFilter(getBigTitleTextColor(), PorterDuff.Mode.MULTIPLY);
        row_layout.addView(alarm_tv);

        Title_TV = new TextView(getActivity());
        lparams = GView.getLLParam();
        Title_TV.setLayoutParams(lparams);
        Title_TV.setTextColor(getBigTitleTextColor());
        Title_TV.setTextSize(GSet.getScaleFloat(BBigTitleSize));
        if (MainMsg != null) {
            Title_TV.setText(MainMsg);
        } else {
            Title_TV.setText(getLString("getErrorMemo"));
        }
        setTextBold(Title_TV);
        row_layout.addView(Title_TV);

        MainMsgTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        MainMsgTV.setLayoutParams(lparams);
        MainMsgTV.setTextColor(getNormalTextColor());
        MainMsgTV.setTextSize(GSet.getScaleFloat(BigTitleSize));
        if (SubMsg != null) {
            MainMsgTV.setText(SubMsg);
        } else {
            MainMsgTV.setText(getLString("getErrorMsg"));
        }
        setTextBold(MainMsgTV);
        title_layout.addView(MainMsgTV);

        SubMsgTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin10;
        SubMsgTV.setLayoutParams(lparams);
        SubMsgTV.setTextColor(getNormalTextColor());
        SubMsgTV.setTextSize(GSet.getScaleFloat(BigSTitleSize));
        setTextBold(SubMsgTV);
        title_layout.addView(SubMsgTV);
        SubMsgTV.setVisibility(View.GONE);

        MemoMsgTV = new TextView(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin30;
        MemoMsgTV.setLayoutParams(lparams);
        MemoMsgTV.setTextColor(getBigTitleTextColor());
        MemoMsgTV.setGravity(Gravity.CENTER);
        MemoMsgTV.setTextSize(GSet.getScaleFloat(BigSTitleSize));
        MemoMsgTV.setText(getLString("getErrorServiceMemo"));
        setTextBold(MemoMsgTV);
        title_layout.addView(MemoMsgTV);

        LinearLayout bottom_layout = new LinearLayout(getActivity());
        lparams = GView.getLLParam();
        lparams.topMargin = GSet.Margin50;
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
        NextTV.setTextSize(GSet.getScaleFloat(SubTitleSize));
        NextTV.setOnClickListener(onClickListener);
        NextTV.setPadding(GSet.Margin10, GSet.Margin5, GSet.Margin10, GSet.Margin5);
        NextTV.setText(getNextArrowLS("getConfirm"));
        NextTV.setId(NextID);
        bottom_layout.addView(NextTV);

    }


    private void showMsg() {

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

}
