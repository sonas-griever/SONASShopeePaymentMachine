package sonas.griever.shopee.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.AnimationDrawable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GBitmap;
import griever.app.tools.GView;

public class AnimView extends RelativeLayout {

	private static final int NORMAL = 0;
	private static final int PRESSED = 1;
	private static final int DISABLE = 1;

	private Bitmap NormalBmp;
	private Bitmap PressedBmp;

	private int AnimResId;

	public void setAnimResId(int resId) {
		AnimResId = resId;
	}

	private int IconStatus;
	private ImageView mIV;
	private TextView mTV;

	private int AnimW;
	private int AnimH;

	private int NormalW;
	private int NormalH;

	public void setAnimChangeSize(int nw, int nh, int aw, int ah) {
		NormalW = nw;
		NormalH = nh;
		AnimW = aw;
		AnimH = ah;
	}

	public AnimView(Context context, AttributeSet attrs) {
		super(context, attrs);
		// initByAttr(context, attrs);
	}

	public AnimView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
		// initByAttr(context, attrs);
	}

	public AnimView(Context context, int n_resId, int p_resId) {
		super(context);
		NormalBmp = GBitmap.getResSoftBitmap(context, n_resId);
		PressedBmp = GBitmap.getResSoftBitmap(context, p_resId);
		init();
	}

	public void init(int n_resId, int p_resId) {
		NormalBmp = GBitmap.getResSoftBitmap(getContext(), n_resId);
		PressedBmp = GBitmap.getResSoftBitmap(getContext(), p_resId);
		init();
	}

	public void reset(int n_resId, int p_resId) {
		NormalBmp = GBitmap.getResSoftBitmap(getContext(), n_resId);
		PressedBmp = GBitmap.getResSoftBitmap(getContext(), p_resId);
		if (!isAnim())
			if (isEnabled()) {
				refresh();
			} else {
				setImageBitmap(PressedBmp);
			}
	}

	private void refresh() {
		switch (IconStatus) {
		case NORMAL:
			setImageBitmap(NormalBmp);
			break;
		case PRESSED:
			setImageBitmap(PressedBmp);
			break;
		}
	}


	private void init() {
		LayoutParams rparams = null;

		mIV = new ImageView(getContext());
		rparams = GView.getRLParamFill();
		mIV.setLayoutParams(rparams);
		addView(mIV);

		mTV = new TextView(getContext());
		rparams = GView.getRLParam();
		rparams.width = -1;
		rparams.addRule(RelativeLayout.CENTER_IN_PARENT);
		mTV.setGravity(Gravity.CENTER);
		mTV.setLayoutParams(rparams);
		addView(mTV);

		setImageBitmap(NormalBmp);
		IconStatus = NORMAL;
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

	public TextView getTextView() {
		return mTV;
	}

	@Override
	public void setEnabled(boolean enabled) {
		super.setEnabled(enabled);
		if (!isAnim())
			setImageBitmap(enabled ? NormalBmp : PressedBmp);

	}

	public boolean isAnim() {
		return mIV.getDrawable() instanceof AnimationDrawable;
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if (!isEnabled()) {
			return false;
		}

		if (!isAnim()) {
			switch (event.getAction()) {
			case MotionEvent.ACTION_DOWN:
				IconStatus = PRESSED;
				setImageBitmap(PressedBmp);
				// return true;
				break;
			case MotionEvent.ACTION_UP:
				IconStatus = NORMAL;
				setImageBitmap(NormalBmp);
				break;
			case MotionEvent.ACTION_MOVE:
				float x = event.getX();
				float y = event.getY();
				int v_w = getWidth();
				int v_h = getHeight();
				if (!(x >= 0 && x <= v_w && y >= 0 && y <= v_h)) {
					switch (IconStatus) {
					case PRESSED:
						setImageBitmap(PressedBmp);
						break;
					}
					// setAlpha(1.0f);
				}
				break;
			}
		}
		return super.onTouchEvent(event);
	}

	public void startAnim(int animId) {
		if (mIV.getDrawable() instanceof AnimationDrawable) {
			AnimationDrawable anim = (AnimationDrawable) mIV.getDrawable();
			anim.stop();
		}
		mIV.setImageResource(animId);
		if (mIV.getDrawable() instanceof AnimationDrawable) {
			AnimationDrawable anim = (AnimationDrawable) mIV.getDrawable();
			anim.start();
		}
		getLayoutParams().width = AnimW;
		getLayoutParams().height = AnimH;
		requestLayout();
	}

	public void stopAnim() {
		if (mIV.getDrawable() instanceof AnimationDrawable) {
			AnimationDrawable anim = (AnimationDrawable) mIV.getDrawable();
			anim.stop();
		}
		refresh();
		getLayoutParams().width = NormalW;
		getLayoutParams().height = NormalH;
		requestLayout();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		stopAnim();
	}

}
