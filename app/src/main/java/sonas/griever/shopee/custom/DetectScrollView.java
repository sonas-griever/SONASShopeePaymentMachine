package sonas.griever.shopee.custom;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ScrollView;

public class DetectScrollView extends ScrollView {

    public boolean isScrollBottom;

    private ScrollBottomListener scrollBottomListener;

    public void setScrollBottomListener(ScrollBottomListener listener) {
        scrollBottomListener = listener;
    }

    public interface ScrollBottomListener {
        void onScrollBottomListener();

        void onScrollInitNotBottom();

        void onScrollChanged();
    }

    public DetectScrollView(Context context) {
        super(context);
        setScrollBarStyle(View.SCROLLBARS_OUTSIDE_INSET);
        setScrollbarFadingEnabled(false);
    }

    public DetectScrollView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setScrollBarStyle(View.SCROLLBARS_OUTSIDE_INSET);
        setScrollbarFadingEnabled(false);
    }

    @Override
    protected void onScrollChanged(int l, int t, int oldl, int oldt) {
        View view = (View) getChildAt(getChildCount() - 1);
        int d = view.getBottom();
        d -= (getHeight() + getScrollY());

        if (scrollBottomListener != null) {
            scrollBottomListener.onScrollChanged();
        }

        if (d == 0) {
            isScrollBottom = true;
            if (scrollBottomListener != null) {
                scrollBottomListener.onScrollBottomListener();
            }
        }
        System.out.println("onScrollChanged (" + view.getBottom() + "," + getHeight() + "," + getScrollY() + ")," + (d));

        super.onScrollChanged(l, t, oldl, oldt);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        try {
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        View view = (View) getChildAt(getChildCount() - 1);
                        System.out.println("onAttachedToWindow onScrollChanged (" + view.getBottom() + "," + getHeight() + "," + getScrollY() + ")");
                        if (view.getBottom() <= getHeight()) {
                            isScrollBottom = true;
                            if (scrollBottomListener != null) {
                                scrollBottomListener.onScrollBottomListener();
                            }
                        } else {
                            if (scrollBottomListener != null) {
                                scrollBottomListener.onScrollInitNotBottom();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, 500);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}