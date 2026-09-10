package sonas.griever.ds.handler;

import griever.app.tools.GColor;
import griever.app.tools.GPatch;

import java.util.Calendar;

import sonas.griever.ds.obj.DClockParam;
import sonas.griever.ds.obj.TextSlideList;
import android.graphics.Typeface;
import android.os.Handler;
import android.view.Gravity;
import android.widget.TextView;

public class DateClockHolder implements GHandler {

	private Handler mHandler;

	private DClockParam Obj;
	private TextView TV;
	private DateClockPlayer DCPlayer;
	private Calendar mCalendar;

	public DateClockHolder(TextView tv, DClockParam obj) {
		mHandler = new Handler();
		Obj = obj;
		TV = tv;
		TV.setGravity(Gravity.CENTER_VERTICAL);
		TV.getPaint().setFakeBoldText(true);
		init();
	}

	private void init() {
		TV.setTypeface(Typeface.MONOSPACE, Obj.FontStyle);
		GColor.argb(Obj.FontColor, Obj.FontAlpha);
		// TV.setTextColor(Obj.FontColor);
		TV.setTextSize(Obj.FontSize);
		if (mCalendar == null) {
			mCalendar = Calendar.getInstance();
		}
		updateDTime();
	}

	private synchronized void initPlayer() {
		if (DCPlayer == null) {
			DCPlayer = new DateClockPlayer();
			DCPlayer.start();
		}
	}

	private synchronized void stopPlayer() {
		if (DCPlayer != null) {
			DCPlayer.setStop();
			DCPlayer = null;
		}
	}

	private synchronized void updateDTime() {
		mCalendar.setTimeInMillis(System.currentTimeMillis());
		String datetime = mCalendar.get(Calendar.YEAR) + "/"
				+ GPatch.patchZero(mCalendar.get(Calendar.MONTH) + 1, 2) + "/"
				+ GPatch.patchZero(mCalendar.get(Calendar.DAY_OF_MONTH), 2);
		datetime += "\n";
		datetime += "星期" + getWeekStr(mCalendar.get(Calendar.DAY_OF_WEEK))
				+ " "
				+ GPatch.patchZero(mCalendar.get(Calendar.HOUR_OF_DAY), 2)
				+ ":" + GPatch.patchZero(mCalendar.get(Calendar.MINUTE), 2)
				+ ":" + GPatch.patchZero(mCalendar.get(Calendar.SECOND), 2);
		TV.setText(datetime);
	}

	private String getWeekStr(int week) {
		switch (week) {
			case Calendar.SUNDAY:
				return "日";
			case Calendar.MONTH:
				return "一";
			case Calendar.TUESDAY:
				return "二";
			case Calendar.WEDNESDAY:
				return "三";
			case Calendar.THURSDAY:
				return "四";
			case Calendar.FRIDAY:
				return "五";
			case Calendar.SATURDAY:
				return "六";
			default:
				return "UnKnow";
		}
	}

	private void setTextSlide(TextSlideList tsl) {
		// if (tsl.TextType == TextParam.TYPE_STATIC) {
		// TV.setMarguee(false);
		// TV.finishSlide();
		// TV.scrollTo(0, 0);
		// TV.setSingleLine(false);
		// } else {
		// TV.setMarguee(true);
		// TV.setSingleLine();
		// TV.scrollText(8);
		// }
		//
		// TV.setTypeface(Typeface.MONOSPACE, tsl.FontStyle);
		// TV.setBackgroundColor(Color.argb(tsl.BGAlpha, Color.red(tsl.BGColor),
		// Color.blue(tsl.BGColor), Color.green(tsl.BGColor)));
		// TV.setTextColor(tsl.FontColor);
		// TV.setText(tsl.ShowText);
		// TV.setTextSize(tsl.FontSize);
	}

	public class DateClockPlayer extends Thread {

		private boolean Stop = false;

		@Override
		public void run() {
			super.run();
			while (!Stop) {

				playNext();

				try {
					sleep(1000);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}

		private void playNext() {
			mHandler.post(new Runnable() {
				@Override
				public void run() {
					try {
						updateDTime();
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
		stopPlayer();
	}

	@Override
	public void onStart() {
		initPlayer();
	}

	@Override
	public void onPause() {
		stopPlayer();
	}
}
