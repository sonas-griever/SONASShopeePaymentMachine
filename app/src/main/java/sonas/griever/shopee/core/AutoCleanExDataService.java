package sonas.griever.shopee.core;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import griever.app.tools.GPatch;
import sonas.griever.shopee.amain.ICheckApplication;

public class AutoCleanExDataService {

    private static AutoCleanExDataService instance;

    private CheckThread mCheckThread;

    public static AutoCleanExDataService instance() {
        return instance;
    }

    public static synchronized boolean isReady() {
        return instance != null;
    }

    public static synchronized void create() {
        if (instance == null) {
            instance = new AutoCleanExDataService();
            instance.start();
        }
    }

    public synchronized static void destroy() {
        if (instance != null) {
            instance.stop();
            instance = null;
        }
    }

    public AutoCleanExDataService() {

    }

    public void start() {
        if (mCheckThread == null) {
            mCheckThread = new CheckThread();
            mCheckThread.start();
        }

    }

    public void stop() {
        if (mCheckThread != null) {
            mCheckThread.setStop();
            while (!mCheckThread.isOver) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            mCheckThread = null;
        }

    }

    public static synchronized void CheckDataNow() {
        try {
            if (instance != null && instance.mCheckThread != null) {
                instance.mCheckThread.CheckDataNow();
            }
        } catch (Exception e) {
        }
    }

    class CheckThread extends Thread {

        private boolean Stop = false;
        private boolean isOver = false;
        private boolean checkDataNow = true;

        private int Min = -1;
        private final int PRate = 10;

        public CheckThread() {

        }

        @Override
        public void run() {
            int flag = 10;
            while (!Stop) {
                try {
                    if (checkDataNow) {
                        checkDataNow = false;
                        checkDataNow();
                    } else {
                        if (flag >= PRate) {
                            Date date = new Date();
                            MyTime mt = GetIntTime(date);
                            if (Min != mt.Min) {
                                Min = mt.Min;
                                Polling(date, mt);
                                flag = -1;
                            }
                            flag = 0;
                        } else {
                            flag++;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                try {
                    sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            isOver = true;
        }

        private void Polling(Date date, MyTime mt) {
            try {
                if (mt.Hour == 0 && mt.Min == 0) {
                    checkDataNow();
//					startAction(date, mt);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public void checkDataNow() {
            try {
                File logDir = ICheckApplication.instance().getExternalFilesDir(null);
                System.out.println("準備清除:" + logDir.getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public MyTime GetIntTime(Date date) {
            SimpleDateFormat h_sdf = new SimpleDateFormat("HH");
            SimpleDateFormat m_sdf = new SimpleDateFormat("mm");
            return new MyTime(Integer.parseInt(h_sdf.format(date)),
                    Integer.parseInt(m_sdf.format(date)));
        }

        public boolean isOver() {
            return isOver;
        }

        public void setStop() {
            Stop = true;
        }

        public void CheckDataNow() {
            checkDataNow = true;
        }
    }

    class MyTime {

        public int Hour;
        public int Min;

        public MyTime() {
        }

        public MyTime(int h, int m) {
            Hour = h;
            Min = m;
        }

        public String toTime() {
            return GPatch.patchZero(Hour, 2) + ":" + GPatch.patchZero(Min, 2);
        }

    }

}
