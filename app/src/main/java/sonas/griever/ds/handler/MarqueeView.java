package sonas.griever.ds.handler;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.text.TextPaint;
import android.widget.TextView;

@SuppressLint("AppCompatCustomView")
public class MarqueeView extends TextView {

	// public MarqueeView(Context context, AttributeSet attrs, int defStyle) {
	// super(context, attrs, defStyle);
	// }

	// public MarqueeView(Context context, AttributeSet attrs) {
	// super(context, attrs);
	// }

	private boolean isMarquee;
	private int Speed = 5;
	private int Color;
	private byte[] XLock = new byte[0];
	private Handler mHandler;

	public MarqueeView(Context context) {
		super(context);
		init();
	}

	private void init() {
		mHandler = new Handler(Looper.getMainLooper());
		setFocusable(true);
	}

	private int mX = 0;

	@Override
	public void setTextColor(int color) {
		Color = color;
		super.setTextColor(color);
	}

	public void setMarquee(boolean enable) {
		isMarquee = enable;
		if (isMarquee) {
			mX = -getStrWidth();
			startThread();
		} else {
			stopThread();
			// invalidate();
		}
	}

	public void setSpeed(int speed) {
		Speed = speed;
	}

	protected void onDraw(Canvas canvas) {
		// System.out.println("onDraw:");
		if (!isMarquee) {
			super.onDraw(canvas);
		} else {
			// mPaint.setTextAlign(Paint.Align.CENTER);
			// checkX();
			TextPaint p = getPaint();
			p.setColor(Color);
			canvas.drawText(getText().toString(), mX, getMiddleHeight(), p);
			// invalidate();
		}
	}

	private void subX() {
		synchronized (XLock) {
			mX -= 1;
			int w = getStrWidth();
			if (mX < -w) {
				mX = getWidth();
			}
		}
	}

	// private void checkX() {
	// synchronized (XLock) {
	// int w = getStrWidth();
	// if (mX < -w) {
	// mX = getWidth();
	// }
	// }
	// }

	private int getMiddleHeight() {
		String text = getText().toString();
		Rect rect = new Rect();
		getPaint().getTextBounds(text, 0, text.length(), rect);
		int mh = (getHeight() - rect.height()) / 2
				+ (int) (rect.height() / 1.1f);
		return mh;
	}

	private int getStrWidth() {
		String text = getText().toString();
		Rect rect = new Rect();
		getPaint().getTextBounds(text, 0, text.length(), rect);
		return rect.width();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		// startThread();
		// System.out.println("onAttachedToWindow:" + getWidth() + ","
		// + getHeight());
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		// stopThread();
		// System.out.println("onDetachedFromWindow");
	}

	private UpdateUIThread UpdateThread;

	public synchronized void startThread() {
		try {
			if (UpdateThread == null) {
				UpdateThread = new UpdateUIThread();
				UpdateThread.start();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public synchronized void stopThread() {
		try {
			if (UpdateThread != null) {
				UpdateThread.setStop();
				UpdateThread = null;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	class UpdateUIThread extends Thread {

		private boolean Stop;
		private final int Rate = 30;
		private int Flag = Rate;

		private int SubFlag = 22;

		public void run() {
			while (!Stop) {
				try {
					if (SubFlag >= Speed) {
						subX();
						SubFlag = 0;
					} else {
						SubFlag++;
					}
					Thread.sleep(1);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				if (Flag >= Rate) {
					// System.out.println("Speed:" + Speed);
					mHandler.post(mUpdateResults);
					Flag = 0;
				} else {
					Flag++;
				}
			}
			System.out.println("UpdateUIThread over");
		}

		public void setStop() {
			Stop = true;
		}
	}

	private Runnable mUpdateResults = new Runnable() {
		public void run() {
			invalidate();
		}
	};

}
