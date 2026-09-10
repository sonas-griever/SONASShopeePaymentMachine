package sonas.griever.shopee.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.RelativeLayout;

import java.util.Timer;
import java.util.TimerTask;

import griever.app.tools.GBitmap;
import griever.app.tools.GView;

public class MemoAnimView extends RelativeLayout {

    private int[] AnimArray;

    private ImageView mIV;
    private Handler mHandler;

    public MemoAnimView(Context context, AttributeSet attrs) {
        super(context, attrs);
        // initByAttr(context, attrs);
    }

    public MemoAnimView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        // initByAttr(context, attrs);
    }

    public MemoAnimView(Context context, int... res_id) {
        super(context);
        mHandler = new Handler(Looper.getMainLooper());
        AnimArray = res_id;
        init();
    }

    public void reset(int... res_id) {
        if (res_id == null || res_id.length == 0) {
            return;
        }
        releaseAnimTimer();
        AnimArray = res_id;
        NowPosition = 0;
        initAnimTimer();
    }

    private void init() {
        LayoutParams rparams = null;
        mIV = new ImageView(getContext());
        rparams = GView.getRLParamFill();
        mIV.setLayoutParams(rparams);
        addView(mIV);
    }

    private void setImageBitmap(Bitmap bmp) {
        mIV.setImageBitmap(bmp);
    }

    public void setScaleType(ScaleType st) {
        mIV.setScaleType(st);
    }

    public ImageView getImageView() {
        return mIV;
    }

    /***/
    private Timer animTimer;
    private int NowPosition;

    private boolean initAnimTimer() {
        if (animTimer != null) {
            return false;
        }
        NowPosition = 0;
        animTimer = new Timer();
        animTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    int temp = NowPosition;
                    final int resId = AnimArray[temp];
                    NowPosition++;
                    if (NowPosition >= AnimArray.length) {
                        NowPosition = 0;
                    }
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                setImageBitmap(GBitmap.getResSoftBitmap(
                                        getContext(), resId));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 0, 1000);
        return true;
    }

    // @Override
    // public void setLayoutParams(android.view.ViewGroup.LayoutParams params) {
    // super.setLayoutParams(params);
    // GSet.setViewSize(576, 393, this);
    // }

    private boolean releaseAnimTimer() {
        try {
            if (animTimer == null) {
                return false;
            }
            animTimer.cancel();
            animTimer = null;
        } catch (Exception e) {
        }
        return true;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);

    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        initAnimTimer();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        releaseAnimTimer();
        try {
            mIV.setImageBitmap(null);
            if (!keepIV)
                mIV = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean keepIV;

    public void setKeepIV(boolean keep) {
        keepIV = keep;
    }
}
