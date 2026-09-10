package sonas.griever.shopee.sys;

import android.content.Context;
import android.graphics.Bitmap;

import org.json.JSONObject;

import java.io.File;
import java.util.HashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.tools.GBitmap;
import griever.app.tools.GDate;
import griever.app.tools.GFile;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.soyal.standard.obj.KioskSys;

public class RecoveryCore {

    public static final Lock lock = new ReentrantLock();

    public static final String Rec1 = "rec1.txt";//復原用
    public static final String Rec2 = "rec2.txt";//恢復步驟用

    public static class RecoveryParam {

        public int RecoveryStep;
        public String RecoveryStepName;
        public int EventAction;
        public HashMap<String, Object> DataHM;
        public String SaveDT;

        public RecoveryParam() {
        }

        public RecoveryParam(BaseFragment f) {
            this(0, f);
        }

        public RecoveryParam(int v, BaseFragment f) {
            RecoveryStep = v;
            RecoveryStepName = f.getClass().getSimpleName();
            EventAction = f.EventAction;
            DataHM = f.ExtraParamHM;
        }

        // 取出暫存資料
        public <T extends Object> T getExParam(String col, Class<T> c) {
            return getExParam(col, c, false);
        }

        public <T extends Object> T getExParam(String col, Class<T> c,
                                               boolean can_null) {
            if (can_null && !DataHM.containsKey(col)) {
                return null;
            }
            return c.cast(DataHM.get(col));
        }

        // 以Class名稱取暫存資料
        public <T extends Object> T getExParam(Class<T> c) {
            return c.cast(DataHM.get(c.getSimpleName()));
        }

        // 取Int暫存資料
        public int getExParamInt(String col) {
            return (int) DataHM.get(col);
        }

        // 取String暫存資料
        public String getExParamStr(String col) {
            return (String) DataHM.get(col);
        }

        // 是否存在Class名稱的暫存資料
        public boolean isExistsExParam(Class<?> c) {
            return DataHM.containsKey(c.getSimpleName());
        }

        // 是否存在暫存資料
        public boolean isExistsExParam(String name) {
            return DataHM.containsKey(name);
        }

        public String getLog() {
            StringBuilder sb = new StringBuilder();
            sb.append("存檔時間:" + SaveDT);
            sb.append("，");
            sb.append("步驟名稱:" + RecoveryStepName);
            if (isExistsExParam(SysParam.BookingRoom)) {
            }
            return sb.toString();
        }
    }

    // 儲存格式,有新增傳遞參數需加入
    public static JSONObject convRecoveryJSONObject(RecoveryParam obj) throws Exception {
        int v = obj.RecoveryStep;
        String name = obj.RecoveryStepName;
        int event_action = obj.EventAction;
        HashMap<String, Object> hm = obj.DataHM;
        JSONObject jobj = new JSONObject();
        jobj.put(SysParam.RecoveryStep, v);
        jobj.put(SysParam.RecoveryStepName, name);
        jobj.put(SysParam.EventAction, event_action);
        jobj.put(SysParam.SaveDT, obj.SaveDT);
        for (String key : hm.keySet()) {
            Object o = hm.get(key);
            if (o instanceof Integer) {
                jobj.put(key, o);
            } else if (o instanceof Boolean) {
                jobj.put(key, o);
            } else if (o instanceof String) {
                jobj.put(key, o);
            } else if (o instanceof Bitmap) {
                jobj.put(key, KioskSys.e64(GBitmap.getBytesFromBitmap((Bitmap) o)));
            }
        }
        return jobj;
    }

    // 儲存檔案
    public static synchronized boolean save(RecoveryParam obj) {
        boolean def = false;
        try {
            if (ICheckApplication.Param_EnableRecovery == 0) {
                def = true;
            }
//            lock.lock();
            obj.SaveDT = GDate.GetDateTime();
            JSONObject jobj = convRecoveryJSONObject(obj);
            if (ICheckApplication.Param_EnableRecovery != 0) {
                GFile.writeTxtToFile(jobj.toString(), MyPath.getRoot(Rec1));
            }
            GFile.writeTxtToFile(jobj.toString(), MyPath.getRoot(Rec2));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
//            lock.unlock();
        }
        return def;
    }

    // 刪除檔案
    public static synchronized void delete() {
        try {
            if (ICheckApplication.Param_EnableRecovery == 0) {
                return;
            }
//            lock.lock();
            File f = new File(MyPath.getRoot(Rec1));
            if (f.exists()) {
                f.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
//            lock.unlock();
        }
    }

    // 讀取檔案
    public static synchronized RecoveryParam load(String file_name) {
        try {
//            lock.lock();
            StringBuilder sb = GFile.loadTxt(file_name);
            System.out.println("read Recovery StringBuilder " + (sb != null));
            if (sb != null) {
//                return parseRecoveryJSONObject(sb.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
//            lock.unlock();
        }
        return null;
    }

    public static RecoveryParam loadRec1() {
        if (ICheckApplication.Param_EnableRecovery == 0) {
            return null;
        }
        return load(MyPath.getRoot(Rec1));
    }

    public static RecoveryParam loadRec2() {
        if (ICheckApplication.Param_EnableRecovery == 0) {
            return null;
        }
        return load(MyPath.getRoot(Rec2));
    }

    // 復原步驟判斷
    public static void startRecovery(RecoveryParam mRecoveryParam, Context mContext) {
        try {
            HashMap<String, Object> ExtraParamHM = mRecoveryParam.DataHM;
            int EventAction = mRecoveryParam.EventAction;
            MainActivity.popBack();
            switch (mRecoveryParam.RecoveryStepName) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean getIsPatchMode(HashMap<String, Object> ExtraParamHM) {
        boolean isPatchMode = false;
        if (ExtraParamHM.containsKey(SysParam.isPatchMode)) {
            isPatchMode = ((int) ExtraParamHM.get(SysParam.isPatchMode)) == 1;
        }
        return isPatchMode;
    }

}
