package sonas.griever.standby.dstv;

import android.os.Handler;
import android.view.View;
import android.webkit.WebView;

public class DSTVUrlHolder implements DSTVHandler {

    private DSTVBlock mDSTVBlock;

    private int TotalSize = 0;
    private Handler mHandler;

    private WebView mWebView;
    private WebPlayer webPlayer;

    public DSTVUrlHolder(WebView v, DSTVBlock obj) {
        mHandler = new Handler();
        mDSTVBlock = obj;
        TotalSize = mDSTVBlock.FileList.size();
        mWebView = v;
        init();
    }

    private void init() {
        if (TotalSize == 1) {
            String path = mDSTVBlock.FileList.get(0).UrlPath;
            try {
                if (path != null)
                    mWebView.loadUrl(path);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            webPlayer = new WebPlayer();
            webPlayer.start();
        }
    }

    public class WebPlayer extends Thread {

        private boolean Stop = false;
        private long StartTime = System.currentTimeMillis();
        private int Flag = 10;
        private int DelaySec = 0;
        private int OffSet = 0;
        private int FileErrorCount;
        private int NowOffset = -2;

        @Override
        public void run() {
            super.run();
            while (!Stop) {

                if (Flag >= 10) {
                    checkTime();
                    Flag = 0;
                } else {
                    Flag++;
                }

                try {
                    sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    break;
                }
            }
            System.out.println("WebPlayer release");
        }

        private void checkTime() {
            if ((System.currentTimeMillis() - StartTime) / 1000 >= DelaySec) {
                playNext();
            }
        }

        private void playNext() {

            if (OffSet >= TotalSize) {
                OffSet = 0;
            }

            DSTVFile isl = mDSTVBlock.FileList.get(OffSet);
            OffSet++;
            // System.out.println(isl.WebUrlPath + " " + isl.isShowTime());
            if (FileErrorCount >= TotalSize) {
                // Stop = true;
                FileErrorCount = 0;
                StartTime = System.currentTimeMillis() + 60 * 1000;
                return;
            }

            if ((OffSet - 1) == NowOffset) {
                StartTime = System.currentTimeMillis();
                return;
            }

            final String path = isl.UrlPath;

            try {
                StartTime = System.currentTimeMillis();
                DelaySec = isl.DelaySec;
                NowOffset = OffSet - 1;
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            mWebView.loadUrl(path);
                            mWebView.clearHistory();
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

        public void setStop() {
            Stop = true;
        }

    }

    @Override
    public void destroy() {
        if (webPlayer != null) {
            webPlayer.setStop();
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
        return mWebView;
    }
}
