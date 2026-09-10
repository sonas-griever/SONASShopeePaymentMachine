package sonas.griever.ac.handler;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaPlayer.OnErrorListener;
import android.media.MediaPlayer.OnInfoListener;
import android.media.MediaPlayer.OnPreparedListener;
import android.view.SurfaceHolder;
import android.view.SurfaceHolder.Callback;
import android.view.SurfaceView;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import java.io.File;
import java.util.List;

import griever.app.tools.GBitmap;
import sonas.griever.ac.obj.ACShowList;
import sonas.griever.ds.handler.GHandler;
import sonas.griever.ds.obj.VideoSlideList;
import sonas.griever.shopee.sys.MyPath;

public class ACSingleHolder implements GHandler {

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

	private boolean isSurfaceCreate = false;
	private boolean isPlay = true;

	private Context mContext;

	public ACSingleHolder(Context context, RelativeLayout layout, ImageView iv,
						  SurfaceView sv, List<ACShowList> list) {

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

		init();
	}

	private void init() {
		initView(mList.get(0));
	}

	private void initView(ACShowList obj) {
		NowShow = obj;
		File f;
		switch (obj.Type) {
			case ACShowList.TYPE_IMAGE:
				f = new File(MyPath.getACImage(obj.FileName));
				if (!f.exists()) {
					return;
				}
				if (PhotoIV.getParent() == null) {
					ACLayout.removeAllViews();
					ACLayout.addView(PhotoIV);
				}
				try {
					PhotoIV.setImageBitmap(GBitmap.getSoftBitmap(GBitmap
							.getPathBitmap(MyPath.getACImage(obj.FileName))));
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ACShowList.TYPE_VIDEO:
				f = new File(MyPath.getACVideo(obj.FileName));
				if (!f.exists()) {
					return;
				}
				if (SV.getParent() == null) {
					ACLayout.removeAllViews();
					ACLayout.addView(SV);
					// initMediaPlayer();
				} else {
					resetMediaPlayer();
				}
				break;
			default:
				ACLayout.removeAllViews();
				break;
		}
	}

	/* 影片播放 */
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

		if (FileErrorCount > 2) {
			return;
		}

		if (NowShow != null && NowShow.Type == ACShowList.TYPE_VIDEO) {
			String path = MyPath.getACVideo(NowShow.FileName);
			File file = new File(path);
			if (!file.exists()) {
				FileErrorCount++;
				// playNext();
				return;
			} else {
				try {
					MainPlayer.setDataSource(path);
					MainPlayer.prepareAsync();
					// MainPlayer.prepare();
					// MainPlayer.start();
				} catch (Exception e) {
					FileErrorCount++;
					resetMediaPlayer();
					return;
				}
				FileErrorCount = 0;
				// fixSize(vsl);
			}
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
			resetMediaPlayer();
			return false;
		}

	};

	private OnCompletionListener VideoCompletionListener = new OnCompletionListener() {

		public void onCompletion(MediaPlayer mp) {
			resetMediaPlayer();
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
			isSurfaceCreate = false;
			releaseMP();
			System.out.println("surfaceDestroyed");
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

	/**/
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
		// resetMediaPlayer();
		// initMP();
		initView(mList.get(0));
	}

	@Override
	public void onPause() {
		isPlay = false;
		releaseMP();
	}

}
