package sonas.griever.standby.dstv;

import sonas.griever.ds.handler.MarqueeView;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;

public class DSTVTextHolder implements DSTVHandler {

	private DSTVBlock mDSTVBlock;

	private int TotalSize = 0;
	private Handler mHandler;

	private MarqueeView TV;
	private TextPlayer TxtPlayer;

	public DSTVTextHolder(MarqueeView tv, DSTVBlock obj) {
		mHandler = new Handler();
		mDSTVBlock = obj;
		TotalSize = mDSTVBlock.FileList.size();
		TV = tv;
		TV.setGravity(Gravity.CENTER_VERTICAL);
		TV.getPaint().setFakeBoldText(true);
		// System.out.println("Total:" + TotalSize);
		init();
	}

	private void init() {
		if (TotalSize == 1) {
			DSTVFile tsl = mDSTVBlock.FileList.get(0);
			setTextSlide(tsl);
		} else {
			TxtPlayer = new TextPlayer();
			TxtPlayer.start();
		}
	}

	private void setTextSlide(DSTVFile tsl) {
		// TV.setTypeface(Typeface.MONOSPACE, tsl.FontStyle);
		// TV.setBackgroundColor(GColor.argb(tsl.BGColor, tsl.BGAlpha));
		TV.setTextColor(tsl.TextColor);
		TV.setText(tsl.FileName);
		TV.setTextSize(tsl.TextSize);
		if (tsl.TextType.equals(DSTVFile.TEXT_TYPE_STATIC)) {
			TV.setGravity(tsl.getGravity());
			System.out.println("TEXT_TYPE_STATIC");
			TV.setMarquee(false);
			// TV.finishSlide();
			// TV.scrollTo(0, 0);
			TV.setSingleLine(false);
		} else {
			System.out.println("TEXT_TYPE_MARQUEE");
			TV.setGravity(Gravity.LEFT);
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
		private int NowOffset = -2;
		private int FileErrorCount;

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

			final DSTVFile tsl = mDSTVBlock.FileList.get(OffSet);

			OffSet++;

			if (FileErrorCount >= TotalSize) {
				FileErrorCount = 0;
				StartTime = System.currentTimeMillis() + 60 * 1000;
				// Stop = true;
				return;
			}

			if ((OffSet - 1) == NowOffset) {
				StartTime = System.currentTimeMillis();
				return;
			}

			NowOffset = OffSet - 1;
			StartTime = System.currentTimeMillis();
			DelaySec = tsl.DelaySec;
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

	@Override
	public View getView() {
		return TV;
	}
}
