package sonas.griever.shopee.custom;

import android.content.Context;
import android.graphics.Color;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.UpdateAppearance;
import android.view.MotionEvent;
import android.widget.TextView;

import sonas.griever.shopee.amain.R;

public class OnTouchSpan extends CharacterStyle implements UpdateAppearance {

	private int color;
	private Context mContext;

	public OnTouchSpan(Context context) {
		mContext = context;
		color = context.getResources().getColor(R.color.dark_red);
	}

	public void setSelected(boolean selected) {
		color = selected ? Color.BLUE : mContext.getResources().getColor(
				R.color.dark_red);
	}

	@Override
	public void updateDrawState(TextPaint ds) {
		ds.setUnderlineText(true);
		ds.setAntiAlias(true);
		ds.setColor(color);
	}

	public void onTouch(TextView view, MotionEvent event) {
		switch (event.getAction()) {
		case MotionEvent.ACTION_DOWN:
			setSelected(true);
			view.invalidate();
			break;
		case MotionEvent.ACTION_UP:
		case MotionEvent.ACTION_HOVER_EXIT:
			setSelected(false);
			view.invalidate();
			break;
		}
	}

}