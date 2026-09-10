package sonas.griever.shopee.custom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.GestureDetector.SimpleOnGestureListener;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.Scroller;

import java.util.ArrayList;
import java.util.List;

import griever.app.cview.GImageIcon;
import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.fm.DefFragment;
import sonas.griever.shopee.listener.LanguagePagerListener;
import sonas.griever.shopee.obj.param.KioskCustomLanguage;
import sonas.griever.shopee.sys.GSet;

public class LanguagePager extends LinearLayout {

    private List<KioskCustomLanguage> KCLList = new ArrayList<KioskCustomLanguage>();
    private int RowAmount;
    private int OriginLangAmount;
    private int LanguagePage;
    private int NowPage;
    private GestureDetector mDetector;
    private Scroller mScroller;
    private DefFragment mDefFragment;

    public void setRowAmount(int amount) {
        RowAmount = amount;
    }

    //
    private LanguagePagerListener mLanguagePagerListener;

    public void releaseData() {
        mDefFragment = null;
    }

    public void setLanguagePagerListener(LanguagePagerListener lis) {
        mLanguagePagerListener = lis;
    }

    public static KioskCustomLanguage getDefaultLang(int lang) {
        KioskCustomLanguage t_obj = new KioskCustomLanguage();
        t_obj.ID = lang;
        switch (lang) {
            case ICheckApplication.LANGUAGE_ZH:
                t_obj.Lang = "zh";
                t_obj.Name = "繁中";
                break;
            case ICheckApplication.LANGUAGE_CN:
                t_obj.Lang = "cn";
                t_obj.Name = "簡中";
                break;
            case ICheckApplication.LANGUAGE_JP:
                t_obj.Lang = "jp";
                t_obj.Name = "日文";
                break;
            case ICheckApplication.LANGUAGE_KR:
                t_obj.Lang = "kr";
                t_obj.Name = "韓文";
                break;
            case ICheckApplication.LANGUAGE_EN:
                t_obj.Lang = "en";
                t_obj.Name = "英文";
                break;
            default:
                return null;
        }
        return t_obj;
    }


    public LanguagePager(DefFragment context, List<KioskCustomLanguage> list, int row_amount,
                         int... ids) {
        super(context.getActivity());
        mDefFragment = context;
        RowAmount = row_amount;
        if (ids != null) {
            OriginLangAmount = ids.length;
            for (int id : ids) {
                KioskCustomLanguage t_obj = new KioskCustomLanguage();
                t_obj.ID = id;
                switch (id) {
                    case ICheckApplication.LANGUAGE_ZH:
                        t_obj.Lang = "zh";
                        t_obj.Name = "繁中";
                        break;
                    case ICheckApplication.LANGUAGE_CN:
                        t_obj.Lang = "cn";
                        t_obj.Name = "簡中";
                        break;
                    case ICheckApplication.LANGUAGE_JP:
                        t_obj.Lang = "jp";
                        t_obj.Name = "日文";
                        break;
                    case ICheckApplication.LANGUAGE_KR:
                        t_obj.Lang = "kr";
                        t_obj.Name = "韓文";
                        break;
                    case ICheckApplication.LANGUAGE_EN:
                        t_obj.Lang = "en";
                        t_obj.Name = "英文";
                        break;
                }
                KCLList.add(t_obj);
            }
        }
        KCLList.addAll(list);
        initView();
    }

    public LanguagePager(Context context, AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public LanguagePager(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    public int getTotalPage() {
        return LanguagePage;
    }

    public int getNowPage() {
        return NowPage;
    }

    private void initView() {
        int row_amount = RowAmount;
        LanguagePage = KCLList.size() / row_amount;
        if (KCLList.size() % row_amount != 0) {
            LanguagePage++;
        }
        for (int i = 0; i < LanguagePage; i++) {
            LinearLayout layout = new LinearLayout(getContext());
            layout.setGravity(Gravity.CENTER);
            for (int j = 0; j < row_amount; j++) {
                int p = i * row_amount + j;
                if (p >= KCLList.size()) {
                    // break;
                    View v = new View(getContext());
                    LinearLayout.LayoutParams lparams = GView.getLLParam();
                    lparams.width = GSet.getMargin(120);
                    lparams.height = GSet.getMargin(110);
                    lparams.setMargins(GSet.Margin5, 0, GSet.Margin5, 0);
                    v.setLayoutParams(lparams);
                    v.setVisibility(View.INVISIBLE);
                    layout.addView(v);
                } else {
                    KioskCustomLanguage t_obj = KCLList.get(p);
                    System.out.println("add language " + t_obj.Lang + " " + t_obj.Name + " " + t_obj.ID+" "+p);
                    layout.addView(getLanguageIcon(t_obj.ID, t_obj.Lang + "_normal", t_obj.Lang + "_pressed"));
                }
            }
            this.addView(layout);
        }
        mDetector = new GestureDetector(new SimpleOnGestureListener() {
            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2,
                                    float distanceX, float distanceY) {
                isOnScroll = true;
                scrollBy((int) distanceX, 0);
                return super.onScroll(e1, e2, distanceX, distanceY);
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2,
                                   float velocityX, float velocityY) {
                FlingX = velocityX;
                isOnFling = true;
                // System.out.println("onFling:" + velocityX + "," + velocityY);
                return super.onFling(e1, e2, velocityX, velocityY);
            }
        });
        mScroller = new Scroller(getContext());
    }

    private GImageIcon getLanguageIcon(int id, String n_resId, String p_resId) {
        LinearLayout.LayoutParams lparams = null;
        GImageIcon btn = new GImageIcon(getContext(),
                mDefFragment.getLDrawableO(n_resId),
                mDefFragment.getLDrawableO(p_resId));
        lparams = GView.getLLParam();
        lparams.width = GSet.getMargin(120);
        lparams.height = GSet.getMargin(110);
        lparams.setMargins(GSet.Margin5, 0, GSet.Margin5, 0);
        btn.setId(id);
        btn.setLayoutParams(lparams);
        btn.setOnClickListener(IconClickListener);
        btn.setScaleType(ScaleType.FIT_XY);
        btn.getTextView().setTextSize(GSet.TextSize + GSet.getMargin(10));
        btn.getTextView().setTextColor(Color.BLACK);
        btn.getTextView().setShadowLayer(1f, 2, 2, Color.LTGRAY);
        btn.setDuplicateParentStateEnabled(true);
        return btn;
    }

    private OnClickListener IconClickListener = new OnClickListener() {

        @SuppressLint("ResourceType")
        @Override
        public void onClick(View v) {
            if (!isOnScroll && !isOnFling) {// 不是滑動動作才歸為語系點擊事件
                if (mLanguagePagerListener != null)
                    if (v.getId() < 5) {
                        mLanguagePagerListener.onOriginLanguageChanged(KCLList
                                .get(v.getId()).ID);
                    } else {
                        mLanguagePagerListener.onCustomLanguageChanged(v.getId());
                    }
            }
        }
    };

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        // System.out.println("onLayout:" + l + "," + t + "," + r + "," + b +
        // ","
        // + getWidth() + "," + getHeight());
        for (int i = 0; i < LanguagePage; i++) {
            // System.out.println("onLayout getChildAt:" + i * getWidth() + ","
            // + t + "," + (i + 1) * getWidth() + "," + b);
            // this.getChildAt(i).layout(i * getWidth(), t, (i + 1) *
            // getWidth(),
            // b);
            this.getChildAt(i).layout(i * getWidth(), 0, (i + 1) * getWidth(),
                    getHeight());
        }
    }

    int downX = 0;
    int downY = 0;
    private boolean isOnScroll;
    private boolean isOnFling;
    private float FlingX;

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        mDetector.onTouchEvent(event);
        boolean is_down = false;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                isOnScroll = false;
                isOnFling = false;
                is_down = true;
                break;
            case MotionEvent.ACTION_MOVE:
                break;
            case MotionEvent.ACTION_UP:
                int scrollX = getScrollX();
                int now_page = NowPage;
                // int pos = (scrollX + getWidth() / 2) / getWidth();
                // if (pos >= LanguagePage) {
                // pos = LanguagePage - 1;
                // }
                if (isOnFling) {
                    if (FlingX < 0) {// 左拉
                        if (now_page < LanguagePage) {
                            now_page++;
                            if (now_page >= LanguagePage) {
                                now_page = LanguagePage - 1;
                            }
                        }
                    } else {// 右拉
                        if (now_page > 0) {
                            now_page--;
                        }
                    }
                }
                changePage(now_page);
                // NowPage = pos;
                // if (now_page != pos) {
                // if (mLanguagePagerListener != null)
                // mLanguagePagerListener.onPageChange(NowPage);
                // }
                // mScroller.startScroll(scrollX, 0, pos * getWidth() - scrollX, 0,
                // Math.abs(getWidth()));
                // invalidate();
                break;
        }
        boolean isDispatch = super.dispatchTouchEvent(event);
        // System.out.println("onTouchEvent isDispatch:" + isDispatch);
        return isDispatch || is_down;

    }

    // @Override
    // public boolean onTouchEvent(MotionEvent event) {
    // System.out.println("onTouchEvent:" + event.getAction());
    // mDetector.onTouchEvent(event);
    // switch (event.getAction()) {
    // case MotionEvent.ACTION_DOWN:
    // break;
    // case MotionEvent.ACTION_MOVE:
    // break;
    // case MotionEvent.ACTION_UP:
    // int scrollX = getScrollX();
    // int pos = (scrollX + getWidth() / 2) / getWidth();
    // if (pos >= LanguagePage) {
    // pos = LanguagePage - 1;
    // }
    // mScroller.startScroll(scrollX, 0, pos * getWidth() - scrollX, 0,
    // Math.abs(pos * getWidth()));
    // invalidate();
    // break;
    // }
    // return true;
    // }

    public void nextItem() {
        setCurrentItem(NowPage + 1);
    }

    public void preItem() {
        setCurrentItem(NowPage - 1);
    }

    public void setCurrentItem(int p) {
        if (NowPage == p) {
            return;
        }
        if (p < 0 || p > LanguagePage - 1) {
            return;
        }
        changePage(p);
    }

    private void changePage(int p) {
        int abs = p - NowPage;
        if (abs == 0) {
            abs = 1;
        }
        boolean is_change = NowPage != p;
        NowPage = p;
        if (is_change && mLanguagePagerListener != null)
            mLanguagePagerListener.onPageChange(NowPage);
        mScroller.startScroll(getScrollX(), 0, p * getWidth() - getScrollX(),
                0, Math.abs(abs * getWidth()));
        invalidate();
    }

    @Override
    public void computeScroll() {
        if (mScroller.computeScrollOffset()) {
            scrollTo(mScroller.getCurrX(), 0);
            postInvalidate();
        }
    }

}
