package sonas.griever.standby.dstv;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.tools.GBitmap;
import griever.app.tools.GDate;
import griever.app.tools.GPatch;
import griever.app.tools.GTools;
import griever.app.tools.GView;
import sonas.griever.shopee.obj.param.TicketParam;

public class DSTVTicketViewHolder implements DSTVHandler {

    private DSTVBlock mDSTVBlock;
    private MediaPlayer MainPlayer;
    private Context mContext;
    private Handler mHandler;


    private LinearLayout TicketLayout;
    private TextView WaitingAmountTV;// 等待人數
    private TextView NowSavingTV;// 現在叫號
    private LinearLayout LineView;//

    private TicketParam NowTicketParam;
    private List<TicketParam> WaitCallTicketList = new ArrayList<TicketParam>();
    private ReentrantLock lock = new ReentrantLock();

    public DSTVTicketViewHolder(Context ctxt, LinearLayout sv, DSTVBlock obj) {
        mContext = ctxt;
        mHandler = new Handler(Looper.getMainLooper());
        mDSTVBlock = obj;
        TicketLayout = sv;
        try {
//            NowTicketParam = ICheckApplication.getMainDB().getTicketParamByDate(GDate.GetDateString("-"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (NowTicketParam == null) {
            NowTicketParam = TicketParam.newTicket(GDate.GetDateString("-"));
        }
        init();
    }

    public void init() {
        TicketLayout.setOrientation(LinearLayout.VERTICAL);
        TicketLayout.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL);

        RelativeLayout rl_layout = new RelativeLayout(mContext);
        rl_layout.setLayoutParams(GView.getLLParamFill());
        TicketLayout.addView(rl_layout);

        ImageView bg_iv = new ImageView(mContext);
        bg_iv.setLayoutParams(GView.getRLParamFill());
        bg_iv.setScaleType(ImageView.ScaleType.FIT_XY);
        rl_layout.addView(bg_iv);

        try {
            if (GTools.hasStringValue(mDSTVBlock.BGFileName)) {
                String file_path = mDSTVBlock.getBGFilePath();
                File f = new File(file_path);
                if (f.exists()) {
                    Bitmap bmp = GBitmap.getPathBitmap(file_path);
                    bg_iv.setImageBitmap(bmp);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        LinearLayout root_layout = new LinearLayout(mContext);
        root_layout.setOrientation(LinearLayout.VERTICAL);
        root_layout.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL);
        root_layout.setLayoutParams(GView.getRLParamFill());
        rl_layout.addView(root_layout);

//        LinearLayout title_layout = getRowLayout();
//        TicketLayout.addView(title_layout);

        TextView title_tv = getTextView(mDSTVBlock.TitleTextSize, mDSTVBlock.TitleTextColor, 0);
        title_tv.setText("等待人數");
        root_layout.addView(title_tv);

        title_tv = getTextView(mDSTVBlock.ENTitleTextSize, mDSTVBlock.TitleTextColor, 30);
        title_tv.setText("Now Waiting");
        root_layout.addView(title_tv);

        WaitingAmountTV = getTextView(mDSTVBlock.ContentTextSize, mDSTVBlock.ContentTextColor, 30);
        root_layout.addView(WaitingAmountTV);

        LineView = getRowLayout();
        LineView.getLayoutParams().height = 1;
        ((LinearLayout.LayoutParams) LineView.getLayoutParams()).bottomMargin = 30;
        LineView.setBackgroundColor(mDSTVBlock.TitleTextColor);
        root_layout.addView(LineView);

        title_tv = getTextView(mDSTVBlock.TitleTextSize, mDSTVBlock.TitleTextColor, 0);
        title_tv.setText("目前號碼");
        root_layout.addView(title_tv);

        title_tv = getTextView(mDSTVBlock.ENTitleTextSize, mDSTVBlock.TitleTextColor, 30);
        title_tv.setText("Now Serving");
        root_layout.addView(title_tv);

        NowSavingTV = getTextView(mDSTVBlock.ContentTextSize, mDSTVBlock.ContentTextColor, 30);
        setFlashColor(NowSavingTV);
        root_layout.addView(NowSavingTV);

        refreshTicket();

        mCheckThread = new CheckThread();
        mCheckThread.start();
    }

    private void refreshTicket() {
        try {
            NowSavingTV.setText(GPatch.patchZero(NowTicketParam.CallNumber, 3));
            WaitingAmountTV.setText(String.valueOf((NowTicketParam.TakeNumber - NowTicketParam.CallNumber)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void flashServing(boolean flash) {
        try {
            NowSavingTV.setSelected(flash);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void callTicket(TicketParam obj) {
        try {
            lock.lock();
            WaitCallTicketList.add(obj);
        } finally {
            lock.unlock();
        }
    }

    public void updateTicket(TicketParam obj, boolean replace) {
        try {
            boolean refresh = false;
            if (replace) {
                NowTicketParam = obj;
                refresh = true;
            } else {
                if (obj.OCDate.equals(NowTicketParam.OCDate)) {
                    if (NowTicketParam.TakeNumber != obj.TakeNumber) {
                        NowTicketParam.TakeNumber = obj.TakeNumber;
                        refresh = true;
                    }
                }
            }
            if (refresh) {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshTicket();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private LinearLayout getRowLayout() {
        LinearLayout l = new LinearLayout(mContext);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        l.setLayoutParams(lparams);
        return l;
    }

    private TextView getTextView(float size, int color, int bottom) {
        TextView tv = new TextView(mContext);
        LinearLayout.LayoutParams lparams = GView.getLLParam();
        lparams.bottomMargin = bottom;
        tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tv.getPaint().setFakeBoldText(true);
        tv.setSingleLine(false);
        tv.setLayoutParams(lparams);
        tv.setTextSize(size);
        tv.setTextColor(color);
        return tv;
    }

    private void setFlashColor(TextView v) {
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_selected}, // selected
                new int[]{} // enabled
        };
        int[] colors = new int[]{mDSTVBlock.FlashContentTextColor,
                mDSTVBlock.ContentTextColor};
        ColorStateList myList = new ColorStateList(states, colors);
        v.setTextColor(myList);
    }


    private CheckThread mCheckThread;

    public class CheckThread extends Thread {

        private boolean Stop = false;
        private long StartTime = System.currentTimeMillis();
        private int Flag = 10;
        private int DelaySec = 5;

        @Override
        public void run() {
            super.run();
            while (!Stop) {
                try {
                    checkImage();
                    sleep(100);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private boolean FlashFlag = false;
        private int FlashSleep = 0;

        private void checkImage() {
            if ((System.currentTimeMillis() - StartTime) / 1000 >= DelaySec) {
                // 超過閃爍時間
                if (!WaitCallTicketList.isEmpty()) {
                    TicketParam obj = null;
                    try {
                        lock.lock();
                        obj = WaitCallTicketList.get(0);
                        WaitCallTicketList.remove(0);
                    } finally {
                        lock.unlock();
                    }
//                    if (obj.CallNumber != NowTicketParam.CallNumber) {
                    StartTime = System.currentTimeMillis();
                    FlashFlag = false;
                    FlashSleep = 0;
                    NowTicketParam.CallNumber = obj.CallNumber;
//                    }
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            refreshTicket();
                        }
                    });
                } else {
                    if (FlashFlag) {
                        FlashFlag = false;
                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                flashServing(false);
                            }
                        });
                    }
                }
            } else {
                //閃爍
                FlashSleep++;
                if (FlashSleep % 3 == 0) {
                    FlashSleep = 0;
                    FlashFlag = !FlashFlag;
                    final boolean flash = FlashFlag;
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            flashServing(flash);
                        }
                    });
                }
            }
        }

        public void setStop() {
            Stop = true;
        }

    }


    @Override
    public void destroy() {
        try {
            if (mCheckThread != null) {
                mCheckThread.setStop();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onStart() {
        try {
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        LineView.getLayoutParams().width = WaitingAmountTV.getLayoutParams().width;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, 1000);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPause() {
    }

    @Override
    public View getView() {
        return TicketLayout;
    }

}
