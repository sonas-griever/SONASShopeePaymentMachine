package sonas.griever.ds.handler;

import griever.app.tools.GColor;

import java.util.List;

import sonas.griever.ds.obj.TextParam;
import sonas.griever.ds.obj.TextSlideList;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;

public class TextHolder implements GHandler {

	private List<TextSlideList> TSLList;

	private int TotalSize = 0;
	private Handler mHandler;

	private MarqueeView TV;
	private TextPlayer TxtPlayer;

	public TextHolder(MarqueeView tv, List<TextSlideList> list) {
		mHandler = new Handler(Looper.getMainLooper());
		TSLList = list;
		TotalSize = TSLList.size();
		TV = tv;
		TV.setGravity(Gravity.CENTER_VERTICAL);
		TV.getPaint().setFakeBoldText(true);
		// System.out.println("Total:" + TotalSize);
		init();
	}

	private void init() {
		if (TotalSize == 1) {
			TextSlideList tsl = TSLList.get(0);
			setTextSlide(tsl);
		} else {
			TxtPlayer = new TextPlayer();
			TxtPlayer.start();
		}
	}

	private void setTextSlide(TextSlideList tsl) {
		TV.setTypeface(Typeface.MONOSPACE, tsl.FontStyle);
		TV.setBackgroundColor(GColor.argb(tsl.BGColor, tsl.BGAlpha));
		TV.setTextColor(GColor.argb(tsl.FontColor, tsl.FontAlpha));
		TV.setText(tsl.ShowText);
		TV.setTextSize(tsl.FontSize);

		if (tsl.TextType == TextParam.TYPE_STATIC) {
			TV.setMarquee(false);
			// TV.finishSlide();
			// TV.scrollTo(0, 0);
			TV.setSingleLine(false);
		} else {
			TV.setMarquee(true);
			TV.setSingleLine();
			TV.setSpeed(tsl.Speed);
			// TV.scrollText(tsl.Speed);

		}

	}

	public class TextPlayer extends Thread {

		private boolean Stop = false;
		private long StartTime = System.currentTimeMillis();
		private int Flag = 10;
		private int DelaySec = 0;
		private int OffSet = 0;

		@Override
		public void run() {
			super.run();
			while (!Stop) {
				if (Flag >= 10) {
					checkImage();
					Flag = 0;
				} else {
					Flag++;
				}

				try {
					sleep(100);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			mHandler.post(new Runnable() {
				@Override
				public void run() {
					try {
						TV.stopThread();
					} catch (Exception e) {
					}
				}
			});
		}

		private void checkImage() {
			if ((System.currentTimeMillis() - StartTime) / 1000 >= DelaySec) {
				playNext();
			}
		}

		private void playNext() {

			if (OffSet >= TotalSize) {
				OffSet = 0;
			}

			final TextSlideList tsl = TSLList.get(OffSet);

			OffSet++;

			StartTime = System.currentTimeMillis();
			DelaySec = tsl.Sec;

			mHandler.post(new Runnable() {
				@Override
				public void run() {
					try {
						setTextSlide(tsl);
					} catch (Exception e) {
					}
				}
			});
		}

		public void setStop() {
			Stop = true;
		}

	}

	@Override
	public void destroy() {
		if (TxtPlayer != null) {
			TxtPlayer.setStop();
		}
	}

	@Override
	public void onStart() {

	}

	@Override
	public void onPause() {

	}
}
