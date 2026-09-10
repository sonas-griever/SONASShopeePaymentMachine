package sonas.griever.standby.dstv;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import sonas.griever.shopee.sys.MyPath;
import android.app.AlertDialog;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnBufferingUpdateListener;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaPlayer.OnErrorListener;
import android.media.MediaPlayer.OnInfoListener;
import android.media.MediaPlayer.OnPreparedListener;
import android.view.SurfaceHolder;
import android.view.SurfaceHolder.Callback;
import android.view.SurfaceView;
import android.view.View;
import android.widget.LinearLayout;

public class DSTVVideoHolder implements DSTVHandler {

	private DSTVBlock mDSTVBlock;
	private MediaPlayer MainPlayer;

	private int OffSet = 0;
	private int TotalSize = 0;
	private int FileErrorCount;

	private SurfaceView SV;
	private SurfaceHolder SH;

	// private VideoSlideList NowVSL;

	private boolean isSurfaceCreate = false;
	private boolean isPlay = true;

	private int FillWidth;
	private int FillHeight;

	public DSTVVideoHolder(SurfaceView sv, DSTVBlock obj) {
		mDSTVBlock = obj;
		TotalSize = obj.FileList.size();
		SV = sv;
		SH = SV.getHolder();
		SH.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
		SH.addCallback(SVCallback);
	}

	private void initMediaPlayer() {
		MainPlayer = new MediaPlayer();
		MainPlayer.setOnCompletionListener(VideoCompletionListener);
		MainPlayer.setOnErrorListener(VideoErrorListener);
		MainPlayer.setOnInfoListener(VideoInfoListener);
		MainPlayer.setOnPreparedListener(VideoPreparedListener);
		MainPlayer.setOnBufferingUpdateListener(VideoBufferListener);
		MainPlayer.setDisplay(SH);
	}

	private OnBufferingUpdateListener VideoBufferListener = new OnBufferingUpdateListener() {

		@Override
		public void onBufferingUpdate(MediaPlayer mp, int percent) {
			// System.out.println(mp.getDuration() + " percent:" + percent);
		}

	};

	private void playNext() {

		if (OffSet >= TotalSize) {
			OffSet = 0;
		}
		DSTVFile vsl = mDSTVBlock.FileList.get(OffSet);
		String path = vsl.getFilePath();
		OffSet++;
		// System.out.println("Play:" + path);
		if (FileErrorCount > TotalSize + 2) {
			writeToFile("FileErrorCount > TotalSize");
			return;
		}
		File file = new File(path);
		if (!file.exists()) {
			// writeToFile(file.getPath() + " not found");
			FileErrorCount++;
			playNext();
			return;
		} else {
			try {
				MainPlayer.setDataSource(path);
				MainPlayer.prepareAsync();
			} catch (Exception e) {
				// writeToFile(e(e));
				FileErrorCount++;
				resetMediaPlayer();
				return;
			}
			FileErrorCount = 0;
			// fixSize(vsl);
		}

	}

	private void resetMediaPlayer() {
		SV.setVisibility(View.GONE);
		SV.setVisibility(View.VISIBLE);
		// releaseMP();
		// initMediaPlayer();
		// playNext();
	}

	private OnInfoListener VideoInfoListener = new OnInfoListener() {

		public boolean onInfo(MediaPlayer arg0, int arg1, int arg2) {
			return false;
		}

	};

	private OnPreparedListener VideoPreparedListener = new OnPreparedListener() {

		public void onPrepared(MediaPlayer mp) {
			mp.start();
			fixSize();
		}

	};

	private OnErrorListener VideoErrorListener = new OnErrorListener() {

		public boolean onError(MediaPlayer mp, int arg1, int arg2) {
			// try {
			// mp.stop();
			// } catch (Exception e) {
			// }
			// mp.release();
			// showAlert("VideoErrorListener");
			// System.exit(0);
			writeToFile("VideoError:" + arg1 + "," + arg2);
			// releaseMP();
			// initMediaPlayer();
			// playNext();
			resetMediaPlayer();
			return false;
		}

	};

	private static String e(Exception e) {
		StringBuilder sb = new StringBuilder();
		sb.append(e.toString());
		for (StackTraceElement element : e.getStackTrace()) {
			sb.append(element.toString());
			sb.append("\n");
		}
		sb.append("\n");
		System.out.println(sb.toString());
		return sb.toString();
	}

	private static String getDateTime() {
		SimpleDateFormat formatter;
		formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String date = formatter.format(new Date());
		return date;
	}

	private void writeToFile(String data) {
		File txtfile = new File(MyPath.ErrorLogPath);
		if (!txtfile.exists()) {
			try {
				txtfile.createNewFile();
			} catch (IOException e) {
			}
		}

		FileWriter fw = null;
		BufferedWriter bw = null;

		try {
			fw = new FileWriter(txtfile, true);
			bw = new BufferedWriter(fw);
			bw.write(getDateTime() + "\t" + data);
			bw.newLine();
			bw.flush();
		} catch (IOException e) {

		} finally {
			if (fw != null) {
				try {
					fw.close();
				} catch (IOException e) {
				}
			}

			if (bw != null) {
				try {
					bw.close();
				} catch (IOException e) {
				}
			}
		}

	}

	private OnCompletionListener VideoCompletionListener = new OnCompletionListener() {

		public void onCompletion(MediaPlayer mp) {
			resetMediaPlayer();
		}
	};

	private void fixSize() {
		try {
			int width = SV.getWidth();
			int height = SV.getHeight();

			System.out.println("fixSize:" + width + "," + height);
			if (width == 0 || height == 0) {
				return;
			}

			// if (vsl.Sec == 1) {
			// SV.getHolder().setFixedSize(width, height);
			// } else {
			int videoWidth = MainPlayer.getVideoWidth();
			int videoHeight = MainPlayer.getVideoHeight();
			float fix_w = width / (float) videoWidth;
			float fix_h = height / (float) videoHeight;
			float fix_scale;
			if (fix_w > fix_h) {
				fix_scale = fix_h;
			} else {
				fix_scale = fix_w;
			}

			int scale_w = (int) (videoWidth * fix_scale);
			int scale_h = (int) (videoHeight * fix_scale);

			if (scale_w == 0 || scale_h == 0) {
				SV.getHolder().setFixedSize(width, height);
				LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) SV
						.getLayoutParams();
				lparams.width = width;
				lparams.height = height;
				SV.setLayoutParams(lparams);
				System.out.println("fixSize f1:" + width + "," + height);
				return;
			}

			SV.getHolder().setFixedSize(scale_w, scale_h);

			LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) SV
					.getLayoutParams();
			lparams.width = scale_w;
			lparams.height = scale_h;
			SV.setLayoutParams(lparams);

			System.out.println("fixSize f2:" + scale_w + "," + scale_h);
			// System.out.println((int) (videoWidth * fix_scale) + " , "
			// + (int) (videoHeight * fix_scale) + ":" + fix_w + " , "
			// + fix_h);
			// }

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void showAlert(String message) {
		AlertDialog.Builder builder = new AlertDialog.Builder(SV.getContext());
		builder.setTitle("test");
		if (message != null)
			builder.setMessage(message);
		builder.create().show();
	}

	private Callback SVCallback = new Callback() {

		@Override
		public void surfaceChanged(SurfaceHolder holder, int format, int width,
				int height) {
			isSurfaceCreate = true;
			// if (MainPlayer != null) {
			// MainPlayer.setDisplay(holder);
			// }
		}

		@Override
		public void surfaceCreated(SurfaceHolder holder) {
			System.out.println("surfaceCreated");
			isSurfaceCreate = true;
			SH = holder;
			if (MainPlayer == null) {
				if (isPlay)
					initMP();
			}
		}

		@Override
		public void surfaceDestroyed(SurfaceHolder holder) {
			isSurfaceCreate = false;
			releaseMP();
			System.out.println("surfaceDestroyed");
			// showAlert("surfaceDestroyed");
		}

	};

	public void setIsPlay(boolean play) {
		isPlay = play;
	}

	private void initMP() {
		if (isSurfaceCreate)
			if (MainPlayer == null) {
				// MainPlayer.setDisplay(holder);
				// playNext();
				// } else {
				// showAlert("surfaceCreated MainPlayer is null");
				initMediaPlayer();
				playNext();
			}
	}

	private void releaseMP() {
		if (MainPlayer != null) {
			try {
				MainPlayer.stop();
			} catch (Exception e) {
			}
			MainPlayer.release();
			MainPlayer = null;
		}
	}

	@Override
	public void destroy() {
		// showAlert("destroy");
		isPlay = false;
		releaseMP();
	}

	@Override
	public void onStart() {
		// System.out.println(VideoHolder.class.getName() + " onStart");
		isPlay = true;
		initMP();

	}

	@Override
	public void onPause() {
		isPlay = false;
		releaseMP();
	}

	@Override
	public View getView() {
		return SV;
	}

}
