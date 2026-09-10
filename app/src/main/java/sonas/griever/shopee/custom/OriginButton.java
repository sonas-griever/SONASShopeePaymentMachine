package sonas.griever.shopee.custom;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.RelativeLayout;
import android.widget.TextView;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sys.GSet;

public class OriginButton extends RelativeLayout {

	private static final int ImageID = 101;
	private static final int NameID = 102;
	private ImageView mImageView;
	private TextView mNameView;

	private boolean HasIcon;

	public OriginButton(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	public OriginButton(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public OriginButton(Context context, boolean has_icon) {
		super(context);
		HasIcon = has_icon;
		init();
	}

	private void init() {

		LayoutParams rparams;
		setBackgroundResource(R.drawable.btn_black_trans50);

		if (HasIcon) {
			mImageView = new ImageView(getContext());
			rparams = GView.getRLParam();
			rparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
			rparams.setMargins(0, GSet.Margin20, 0, 0);
			mImageView.setLayoutParams(rparams);
			mImageView.setScaleType(ScaleType.FIT_XY);
			mImageView.setId(ImageID);
			GSet.setViewSize(150, 150, mImageView);
			addView(mImageView);
		}

		mNameView = new TextView(getContext());
		if (HasIcon) {
			rparams = GView.getRLParam();
			rparams.width = -1;
			rparams.addRule(RelativeLayout.BELOW, ImageID);
			rparams.setMargins(GSet.Margin10, GSet.Margin10, GSet.Margin10, 0);
		} else {
			rparams = GView.getRLParamFill();
			rparams.setMargins(GSet.Margin10, GSet.Margin10, GSet.Margin10,
					GSet.Margin10);
		}
		mNameView.setLayoutParams(rparams);
		mNameView.setId(NameID);
		mNameView.setTextSize(GSet.TextSize5);
		mNameView.setTextColor(Color.BLACK);
		mNameView.setGravity(Gravity.CENTER);
		// mNameView.setY(GSet.getMargin(95));
		// param.setMargins(0, 0, 0, GSet.getMargin(20));
		// GSet.setViewWidth(160, mNameView);
		addView(mNameView);
	}

	public void setIconImage(Bitmap icon_bmp) {
		mImageView.setImageBitmap(icon_bmp);
	}

	public void setIconImage(int resId) {
		mImageView.setImageResource(resId);
	}

	public void setText(String name) {
		mNameView.setText(name);
	}

	public void setTextSize(float size) {
		mNameView.setTextSize(size);
	}

	public void setTextColor(int color) {
		mNameView.setTextColor(color);
	}

	public void setTextColor(ColorStateList color) {
		mNameView.setTextColor(color);
	}

	public void initImage(int w, int h, int resID) {
		mImageView = new ImageView(getContext());
		LayoutParams params = new LayoutParams(
				LayoutParams.WRAP_CONTENT,
				LayoutParams.WRAP_CONTENT);
		params.addRule(RelativeLayout.CENTER_IN_PARENT);
		params.width = w;
		params.height = h;
		mImageView.setScaleType(ScaleType.CENTER_INSIDE);
		mImageView.setLayoutParams(params);
		mImageView.setImageResource(resID);
		addView(mImageView);
	}

	public void initNum(int w, int h, int resID) {
		mImageView = new ImageView(getContext());
		LayoutParams params = new LayoutParams(
				LayoutParams.WRAP_CONTENT,
				LayoutParams.WRAP_CONTENT);
		params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
		params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
		params.width = w;
		params.height = h;
		mImageView.setScaleType(ScaleType.CENTER_INSIDE);
		mImageView.setLayoutParams(params);
		mImageView.setImageResource(resID);
		addView(mImageView);
	}

	public TextView getTextView(){
		return mNameView;
	}
}
