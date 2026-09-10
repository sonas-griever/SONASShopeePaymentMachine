package sonas.griever.ac.handler;

import griever.app.tools.GBitmap;

import java.io.File;
import java.util.List;

import sonas.griever.ac.obj.ACShowList;
import sonas.griever.ds.handler.GHandler;
import sonas.griever.ds.obj.VideoSlideList;
import sonas.griever.shopee.sys.MyPath;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaPlayer.OnErrorListener;
import android.media.MediaPlayer.OnInfoListener;
import android.media.MediaPlayer.OnPreparedListener;
import android.os.Handler;
import android.view.SurfaceHolder;
import android.view.SurfaceHolder.Callback;
import android.view.SurfaceView;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

public class ACListHolder implements GHandler {

	private RelativeLayout ACLayout;
	private MediaPlayer MainPlayer;
	private ImageView PhotoIV;
	private List<ACShowList> mList;

	private int OffSet = 0;
	private int TotalSize = 0;
	private int FileErrorCount;

	private SurfaceView SV;
	private SurfaceHolder SH;

	private ACShowList NowShow;
	// private ShowPlayer mShowPlayer;
	private ShowPlayer mShowPlayer;

	private boolean isSurfaceCreate = false;
	private boolean isPlay = true;

	private Context mContext;
	private Handler mHandler;

	public ACListHolder(Context context, RelativeLayout layout, ImageView iv,
			SurfaceView sv, List<ACShowList> list) {
		mHandler = new Handler();
		mContext = context;
		PhotoIV = iv;
		SV = sv;
		ACLayout = layout;

		mList = list;
		TotalSize = mList.size();

		// initMediaPlayer();
		SH = SV.getHolder();
		SH.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
		SH.addCallback(SVCallback);

		initPlayer();
	}

	private void initMediaPlayer() {
		MainPlayer = new MediaPlayer();
		MainPlayer.setOnCompletionListener(VideoCompletionListener);
		MainPlayer.setOnErrorListener(VideoErrorListener);
		MainPlayer.setOnInfoListener(VideoInfoListener);
		MainPlayer.setOnPreparedListener(VideoPreparedListener);
		// MainPlayer.setOnBufferingUpdateListener(VideoBufferListener);
		MainPlayer.setDisplay(SH);
	}

	private void playNext() {
		if (NowShow != null && NowShow.Type == ACShowList.TYPE_VIDEO) {
			String path = MyPath.getACVideo(NowShow.FileName);
			File file = new File(path);
			if (!file.exists()) {
				FileErrorCount++;
				resetShowMode();
				return;
			} else {
				try {
					MainPlayer.setDataSource(path);
					MainPlayer.prepareAsync();
				} catch (Exception e) {
					FileErrorCount++;
					resetShowMode();
					return;
				}
				FileErrorCount = 0;
			}
		} else {
			resetShowMode();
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
			// fixSize(NowVSL);
		}

	};

	private OnErrorListener VideoErrorListener = new OnErrorListener() {

		public boolean onError(MediaPlayer mp, int arg1, int arg2) {
			resetShowMode();
			return false;
		}

	};

	private OnCompletionListener VideoCompletionListener = new OnCompletionListener() {

		public void onCompletion(MediaPlayer mp) {
			resetShowMode();
		}
	};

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
			System.out.println("surfaceDestroyed");
			isSurfaceCreate = false;
			releaseMP();
			// showAlert("surfaceDestroyed");
		}

	};

	private void fixSize(VideoSlideList vsl) {
		try {
			int width = SV.getWidth();
			int height = SV.getHeight();

			if (width == 0 || height == 0) {
				return;
			}

			if (vsl.Sec == 1) {
				SV.getHolder().setFixedSize(width, height);
			} else {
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
					return;
				}

				SV.getHolder().setFixedSize(scale_w, scale_h);
				// System.out.println((int) (videoWidth * fix_scale) + " , "
				// + (int) (videoHeight * fix_scale) + ":" + fix_w + " , "
				// + fix_h);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void setIsPlay(boolean play) {
		isPlay = play;
	}

	private void initMP() {
		if (isSurfaceCreate) {
			if (MainPlayer == null) {
				initMediaPlayer();
				playNext();
			}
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

	private static final int MODE_SLIDE = 0;
	private static final int MODE_VIDEO_PLAYING = 1;

	/* 輪播 */
	public class ShowPlayer extends Thread {

		private int Mode;
		private boolean Stop = false;
		private long StartTime = System.currentTimeMillis();
		private int Flag = 10;
		private int DelaySec = 0;
		// private int OffSet = 0;
		private int FileErrorCount;

		public ShowPlayer() {
			Mode = MODE_SLIDE;
		}

		@Override
		public void run() {
			super.run();
			while (!Stop) {
				switch (Mode) {
				case MODE_SLIDE:
					if (Flag >= 10) {
						polling();
						Flag = 0;
					} else {
						Flag++;
					}
					break;
				case MODE_VIDEO_PLAYING:
					break;
				}

				try {
					sleep(100);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}

		private void polling() {
			if ((System.currentTimeMillis() - StartTime) / 1000 >= DelaySec) {
				showNext();
			}
		}

		private void showNext() {

			if (OffSet >= TotalSize) {
				OffSet = 0;
			}

			if (FileErrorCount >= TotalSize) {
				Stop = true;
				return;
			}

			ACShowList obj = mList.get(OffSet);
			NowShow = obj;

			OffSet++;

			File f;
			switch (obj.Type) {
			case ACShowList.TYPE_IMAGE:
				f = new File(MyPath.getACImage(obj.FileName));
				if (!f.exists()) {
					FileErrorCount++;
					return;
				}
				try {
					StartTime = System.currentTimeMillis();
					DelaySec = obj.Sec;
					final Bitmap bmp = GBitmap.getSoftBitmap(GBitmap
							.getPathBitmap(MyPath.getACImage(obj.FileName)));
					if (bmp == null) {
						throw new Exception("bmp null");
					}
					mHandler.post(new Runnable() {
						@Override
						public void run() {
							try {
								if (PhotoIV.getParent() == null) {
									ACLayout.removeAllViews();
									ACLayout.addView(PhotoIV);
								}
								PhotoIV.setImageBitmap(bmp);
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
					FileErrorCount++;
				}
				break;
			case ACShowList.TYPE_VIDEO:
				f = new File(MyPath.getACVideo(obj.FileName));
				if (!f.exists()) {
					FileErrorCount++;
					return;
				}
				try {
					Mode = MODE_VIDEO_PLAYING;
					StartTime = System.currentTimeMillis();
					DelaySec = obj.Sec;
					mHandler.post(new Runnable() {
						@Override
						public void run() {
							try {
								if (SV.getParent() == null) {
									ACLayout.removeAllViews();
									ACLayout.addView(SV);
								} else {
									resetMediaPlayer();
								}
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
					FileErrorCount++;
				}
				break;
			}
		}

		public void setStop() {
			Stop = true;
		}

		public void resetMode() {
			Mode = MODE_SLIDE;
		}
	}

	private void resetShowMode() {
		if (mShowPlayer != null) {
			mShowPlayer.resetMode();
		}
	}

	private void releasePlayer() {
		if (mShowPlayer != null) {
			mShowPlayer.setStop();
			mShowPlayer = null;
			System.out.println("releasePlayer");
		}
	}

	private void initPlayer() {
		if (mShowPlayer == null) {
			mShowPlayer = new ShowPlayer();
			mShowPlayer.start();
			System.out.println("initPlayer");
		}
	}

	/**/
	@Override
	public void destroy() {
		isPlay = false;
		releasePlayer();
		releaseMP();
	}

	@Override
	public void onStart() {
		// System.out.println(VideoHolder.class.getName() + " onStart");
		isPlay = true;
		initPlayer();
	}

	@Override
	public void onPause() {
		isPlay = false;
		releasePlayer();
		releaseMP();
	}

}
