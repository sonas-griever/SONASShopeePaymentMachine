package sonas.griever.shopee.core;

import android.content.Context;

import java.util.List;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.listener.MqttOperateListener;
import sonas.griever.shopee.obj.ResPack;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.obj.param.KioskErrorRecord;
import sonas.griever.shopee.obj.param.ShopeeDailyReport;
import sonas.griever.shopee.obj.param.ShopeeDailyStock;
import sonas.griever.shopee.obj.param.ShopeeSettleDetail;
import sonas.griever.shopee.obj.param.ShopeeSettleReport;
import sonas.griever.shopee.obj.param.ShopeeTransData;
import sonas.griever.shopee.obj.param.ShopeeTransDetail;
import sonas.griever.sonas.obj.pms.PMSTransactionLog;
import sonas.griever.soyal.standard.obj.DataStatusMark;
import sonas.griever.soyal.tool.ReaderTools;

public class UploadIOTDataService {

    private static UploadIOTDataService instance;

    private UpdateSyncDataThread UDThread;

    public static UploadIOTDataService instance() {
        return instance;
    }

    public static synchronized boolean isReady() {
        return instance != null;
    }

    public static synchronized void create(Context context) {
        if (instance == null) {
            instance = new UploadIOTDataService(context);
            instance.start();
        }
    }

    public synchronized static void destroy() {
        if (instance != null) {
            instance.stop();
            instance = null;
        }
    }

    private Context mContext;

    public UploadIOTDataService(Context context) {
        mContext = context;
    }

    public void start() {
        if (UDThread == null) {
            UDThread = new UpdateSyncDataThread();
            UDThread.start();
        }

    }

    public void stop() {
        if (UDThread != null) {
            UDThread.setStop();
            while (!UDThread.isOver) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            UDThread = null;
        }
    }

    public static synchronized void CheckDataNow() {
        try {
            if (instance != null && instance.UDThread != null) {
                instance.UDThread.CheckDataNow();
            }
        } catch (Exception e) {
        }
    }

    public class UpdateSyncDataThread extends Thread {

        private boolean Stop = false;
        private boolean isOver = false;
        private boolean checkDataNow = false;

        private final int PRate = 600;

        public UpdateSyncDataThread() {
        }

        @Override
        public void run() {
            int flag = PRate;
            while (!Stop) {

                if (checkDataNow) {
                    checkDataNow = false;
                    Polling();
                } else {
                    if (flag >= PRate) {
                        Polling();
                        flag = 0;
                    } else {
                        flag++;
                    }
                }

                try {
                    sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            isOver = true;
        }

        private void Polling() {
            try {
                checkUpload();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void checkUpload() {
            uploadShopeeDailyStock();
            uploadShopeeTransData();
            uploadShopeeTransDetail();
            uploadShopeeDailyReport();
            uploadShopeeSettleReport();
            uploadShopeeSettleDetail();
            uploadKioskErrorRecord();
            uploadKioskLogRecord();
            uploadKioskAPILogRecord();
        }

        private boolean uploadShopeeDailyReport() {
            List<ShopeeDailyReport> list = ICheckApplication.getMainDB().getAllShopeeDailyReportUpload();
            if (list.size() > 0) {
                for (ShopeeDailyReport obj : list) {
                    System.out.println("uploadShopeeDailyReport " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskDailyReportTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().updateShopeeDailyReportStatus(obj, DataStatusMark.NONE);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean uploadKioskAPILogRecord() {
            List<Integer> list = null;
            int limit = 3;
            do {
                list = ICheckApplication.getMainDB().getAllPMSTransactionLogUploadIDs(limit);
                if (list.size() > 0) {
                    for (int id : list) {
                        PMSTransactionLog obj = ICheckApplication.getMainDB().getPMSTransactionLogByID(id);
                        if (obj != null) {
                            boolean result = false;
                            try {
                                result = publishData(AwsIotMqttService.getKioskAPILogTopic(), obj.convIOTJSON().toString());
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            System.out.println("uploadPMSTransactionLog " + obj.ID + " " + result);
                            if (result) {
                                ICheckApplication.getMainDB().deletePMSTransactionLogByID(obj);
                            } else {
                                return false;
                            }
                        } else {
                            ICheckLog.insertICheckLog("訊息太大無法取出,自動刪除:" + id, ICheckLog.TYPE_NORMAL);
                            ICheckApplication.getMainDB().deletePMSTransactionLogByID(id);
                        }

                    }
                }
            } while (list.size() >= limit);
            return true;
        }

        private boolean uploadKioskLogRecord() {
            List<ICheckLog> list = ICheckApplication.getMainDB().getAllICheckLogUpload();
            if (list.size() > 0) {
                for (ICheckLog obj : list) {
                    System.out.println("uploadICheckLog " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskLogTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().deleteICheckLogByID(obj);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean uploadKioskErrorRecord() {
            List<KioskErrorRecord> list = ICheckApplication.getMainDB().getAllKioskErrorRecordUpload();
            if (list.size() > 0) {
                for (KioskErrorRecord obj : list) {
                    System.out.println("uploadKioskErrorRecord " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskErrorRecordTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().updateKioskErrorRecordStatus(obj, DataStatusMark.NONE);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean uploadShopeeTransDetail() {
            List<ShopeeTransDetail> list = ICheckApplication.getMainDB().getAllShopeeTransDetailUpload();
            if (list.size() > 0) {
                for (ShopeeTransDetail obj : list) {
                    System.out.println("uploadShopeeTransDetail " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskTranslogDetailTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().updateShopeeTransDetailStatus(obj, DataStatusMark.NONE);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean uploadShopeeTransData() {
            List<ShopeeTransData> list = ICheckApplication.getMainDB().getAllShopeeTransDataUpload();
            if (list.size() > 0) {
                for (ShopeeTransData obj : list) {
                    System.out.println("uploadShopeeTransData " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskTranslogTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().updateShopeeTransDataStatus(obj, DataStatusMark.NONE);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean uploadShopeeSettleReport() {
            List<ShopeeSettleReport> list = ICheckApplication.getMainDB().getAllShopeeSettleReportUpload();
            if (list.size() > 0) {
                for (ShopeeSettleReport obj : list) {
                    System.out.println("uploadShopeeSettleReport " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskSettleReportTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().updateShopeeSettleReportStatus(obj, DataStatusMark.NONE);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean uploadShopeeSettleDetail() {
            List<ShopeeSettleDetail> list = ICheckApplication.getMainDB().getAllShopeeSettleDetailUpload();
            if (list.size() > 0) {
                for (ShopeeSettleDetail obj : list) {
                    System.out.println("uploadShopeeSettleDetail " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskSettleDetailTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().updateShopeeSettleDetailStatus(obj, DataStatusMark.NONE);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean uploadShopeeDailyStock() {
            List<ShopeeDailyStock> list = ICheckApplication.getMainDB().getAllShopeeDailyStockUpload();
            if (list.size() > 0) {
                for (ShopeeDailyStock obj : list) {
                    System.out.println("uploadShopeeDailyStock " + obj.ID);
                    boolean res = false;
                    try {
                        res = publishData(AwsIotMqttService.getKioskCashDailyStockTopic(), obj.convIOTJSON().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (res) {
                        ICheckApplication.getMainDB().updateShopeeDailyStockStatus(obj, DataStatusMark.NONE);
                    } else {
                        return false;
                    }
                }
            }
            return true;
        }

        public boolean publishData(String topic, String content) {
            final ResPack res_o = new ResPack();
            try {
                boolean res = AwsIotMqttService.instance().UDThread.mqttPublish(content, topic, new MqttOperateListener() {
                    @Override
                    public void onResult(String topic, int result, boolean success) {
                        res_o.Result = success;
                        res_o.isFinish = true;
                        System.out.println("mqttPublish publishData onResult " + success);
                    }
                });
                if (res) {
                    long st = System.currentTimeMillis();
                    while (!res_o.isFinish) {
                        ReaderTools.Sleep(10);
                        if (System.currentTimeMillis() - st > 60 * 1000) {
                            break;
                        }
                    }
                }
                System.out.println("mqttPublish publishData finish");
            } catch (Exception e) {
                e.printStackTrace();
            }
            return res_o.Result;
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

}
