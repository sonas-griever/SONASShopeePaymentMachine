package sonas.griever.standby.dstv;

import android.graphics.Bitmap;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;

import java.io.File;
import java.lang.ref.SoftReference;

import griever.app.tools.GBitmap;

public class DSTVImageHolder implements DSTVHandler {

	private DSTVBlock mDSTVBlock;

	private int TotalSize = 0;
	private Handler mHandler;

	private ImageView IV;
	private ImagePlayer ImgPlayer;

	public DSTVImageHolder(ImageView iv, DSTVBlock obj) {
		mHandler = new Handler();
		mDSTVBlock = obj;
		TotalSize = obj.FileList.size();
		IV = iv;
		// System.out.println("Total:" + TotalSize);
		init();
	}

	private void init() {
		if (TotalSize < 1) {
		} else if (TotalSize == 1) {
			DSTVFile isl = mDSTVBlock.FileList.get(0);
			String path = isl.getFilePath();
			File file = new File(path);
			if (file.exists()) {
				try {
					IV.setScaleType(isl.getScaleType());
					IV.setImageBitmap(getBitmap(path));
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		} else {
			ImgPlayer = new ImagePlayer();
			ImgPlayer.start();
		}
	}

	private Bitmap getBitmap(String path) {
		Bitmap bmp = GBitmap.getPathBitmap(path);
		SoftReference<Bitmap> sbmp = null;
		if (bmp != null) {
			sbmp = new SoftReference<Bitmap>(bmp);
			bmp = null;
		}
		bmp = null;
		if (sbmp != null) {
			return sbmp.get();
		}

		return null;
	}

	public class ImagePlayer extends Thread {

		private boolean Stop = false;
		private long StartTime = System.currentTimeMillis();
		private int Flag = 10;
		private int DelaySec = 0;
		private int OffSet = 0;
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

			final DSTVFile isl = mDSTVBlock.FileList.get(OffSet);
			final String path = isl.getFilePath();

			OffSet++;

			if (FileErrorCount >= TotalSize) {
				Stop = true;
				return;
			}

			File file = new File(path);
			if (!file.exists()) {
				FileErrorCount++;
				playNext();
				return;
			} else {
				try {
					StartTime = System.currentTimeMillis();
					DelaySec = isl.DelaySec;
					final Bitmap bmp = getBitmap(path);
					mHandler.post(new Runnable() {
						@Override
						public void run() {
							try {
								IV.setScaleType(isl.getScaleType());
								IV.setImageBitmap(bmp);
							} catch (Exception e) {
							}
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
					FileErrorCount++;
					playNext();
					return;
				}
				FileErrorCount = 0;
			}
		}

		public void setStop() {
			Stop = true;
		}

	}

	private void releasePlayer() {
		if (ImgPlayer != null) {
			ImgPlayer.setStop();
			ImgPlayer = null;
		}
	}

	private void initPlayer() {
		if (ImgPlayer == null) {
			ImgPlayer = new ImagePlayer();
			ImgPlayer.start();
		}
	}

	@Override
	public void destroy() {
		releasePlayer();
	}

	@Override
	public void onStart() {
		if (TotalSize != 1) {
			initPlayer();
		}
	}

	@Override
	public void onPause() {
		releasePlayer();
	}

	@Override
	public View getView() {
		return IV;
	}

}
