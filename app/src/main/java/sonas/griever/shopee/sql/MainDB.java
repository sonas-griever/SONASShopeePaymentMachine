package sonas.griever.shopee.sql;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.other.tools.ShopeeTools;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.obj.param.DeviceReserve;
import sonas.griever.shopee.obj.param.ICheckLog;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.shopee.obj.param.KioskErrorRecord;
import sonas.griever.shopee.obj.param.ShopeeDailyReport;
import sonas.griever.shopee.obj.param.ShopeeDailyStock;
import sonas.griever.shopee.obj.param.ShopeeSettleDetail;
import sonas.griever.shopee.obj.param.ShopeeSettleReport;
import sonas.griever.shopee.obj.param.ShopeeTransData;
import sonas.griever.shopee.obj.param.ShopeeTransDetail;
import sonas.griever.shopee.sql.DBHelper.InitDBListener;
import sonas.griever.shopee.sys.GCursor;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.sonas.obj.pms.PMSTransactionLog;
import sonas.griever.soyal.standard.obj.DataStatusMark;
import sonas.griever.soyal.standard.obj.DeviceStatus;

public class MainDB {

    public static final byte[] lock = new byte[0];


    // private String DB_FILE = MyPath.RootPath + "/ipbnb.sa";
    private String DB_FILE = MyPath.WebDBPath + "/shopee.sa";

    public static final String SysParamTName = "SONAS_XAO";
    public static final String DeviceStatusTName = "DeviceStatus";
    public static final String KioskDeviceStatusTName = "SONAS_XBD";
    public static final String DeviceReserveTName = "SONAS_XBW";
    public static final String ShopeeDailyStockTName = "ShopeeDailyStock";
    public static final String ShopeeTransDataTName = "ShopeeTransData";
    public static final String ShopeeTransDetailTName = "ShopeeTransDetail";
    public static final String KioskErrorRecordTName = "KioskErrorRecord";
    public static final String ShopeeDailyReportTName = "ShopeeDailyReport";
    public static final String ShopeeSettleReportTName = "ShopeeSettleReport";
    public static final String ShopeeSettleDetailTName = "ShopeeSettleDetail";
    public static final String ICheckLogTName = "SONAS_XBG";

    public static final String ShopeeErrorTName = "ShopeeError";


    public static final String PMSTransactionLogTName = "SONAS_XCE";


    private Context context;

    private String[] createTable = {};

    public interface ColName {

        /**
         * DeviceStatusTName
         */
        public final String DS_DeviceParamID = "DS01";
        public final String DS_ConnectStatus = "DS02";
        public final String DS_MainKeypadLockStatus = "DS03";
        public final String DS_MainDoorRelayStatus = "DS04";
        public final String DS_MainAlarmRelayStatus = "DS05";
        public final String DS_MainArmingStatus = "DS06";
        public final String DS_MainAlarmActiveStatus = "DS07";
        public final String DS_MainReservedStatus = "DS08";
        public final String DS_MainEgressStatus = "DS09";
        public final String DS_MainDoorSensorStatus = "DS10";
        public final String DS_MainForceOpenAlarmStatus = "DS11";
        public final String DS_DI07 = "DS12";
        public final String DS_DI06 = "DS13";
        public final String DS_DI05 = "DS14";
        public final String DS_DI04 = "DS15";
        public final String DS_DI03 = "DS16";
        public final String DS_DI02 = "DS17";
        public final String DS_DI01 = "DS18";
        public final String DS_DataStatus = "DS004";

        /**
         * ShopeeErrorTName
         */
        public final String SER_ID = "SER01";
        public final String SER_device_status = "SER02";
        public final String SER_error_code = "SER03";
        public final String SER_error_message = "SER04";
        public final String SER_error_type = "SER05";
        public final String SER_required_action = "SER06";
        public final String SER_device_issue_code = "SER07";
        public final String SER_device_name = "SER08";
        public final String SER_CreateDT = "SER001";
        public final String SER_DataStatus = "SER004";

        /**
         * PMSTransactionLogTName
         */
        public final String XCE_ID = "XCE01";
        public final String XCE_KioskID = "XCE02";
        public final String XCE_Type = "XCE03";
        public final String XCE_Msg = "XCE04";
        public final String XCE_CreateDT = "XCE001";
        public final String XCE_DataStatus = "XCE004";

        /**
         * ICheckLogTName
         */
        public final String XBG_ID = "XBG01";
        public final String XBG_Msg = "XBG04";
        public final String XBG_OCDateTime = "XBG05";
        public final String XBG_Type = "XBG06";
        public final String XBG_DataStatus = "XBG004";

        /**
         * ShopeeSettleDetailTName
         */
        public final String SSD_ID = "SSD01";
        public final String SSD_BusinessDate = "SSD02";//
        public final String SSD_SettleNo = "SSD03";//
        public final String SSD_SettleDate = "SSD04";//
        public final String SSD_SettleStartDT = "SSD05";//
        public final String SSD_SettleEndDT = "SSD06";//
        public final String SSD_TotalAmount = "SSD07";// 總金額
        public final String SSD_ShipAmount = "SSD08";// 總物流金額
        public final String SSD_ProductAmount = "SSD09"; // 總商品金額
        public final String SSD_DataStatus = "SSD004"; //

        /**
         * ShopeeSettleReportTName
         */
        public final String SSR_ID = "SSR01";
        public final String SSR_SettleNo = "SSR02";//
        public final String SSR_SettleDate = "SSR03";//
        public final String SSR_SettleStartDT = "SSR04";//
        public final String SSR_SettleEndDT = "SSR05";//
        public final String SSR_TotalAmount = "SSR06";// 總金額
        public final String SSR_TotalShipAmount = "SSR07";// 總物流金額
        public final String SSR_TotalProductAmount = "SSR08"; // 總商品金額
        public final String SSR_SettleAmount = "SSR09"; // 實收金額,結算應收金額-零用金
        public final String SSR_DataStatus = "SSR004"; //


        /**
         * ShopeeDailyStockTName
         */
        public final String SDS_ID = "SDS01";
        public final String SDS_TransDate = "SDS02";//
        public final String SDS_TotalAmount = "SDS03";//
        public final String SDS_Bill100 = "SDS04"; // 100數量
        public final String SDS_Bill500 = "SDS05"; // 500數量
        public final String SDS_Bill1000 = "SDS06"; // 1000數量
        public final String SDS_Coin1 = "SDS07"; // 1數量
        public final String SDS_Coin5 = "SDS08"; // 5數量
        public final String SDS_Coin10 = "SDS09"; // 10數量
        public final String SDS_Coin50 = "SDS10"; // 50數量
        public final String SDS_BillCst1 = "SDS11"; // 找鈔100數量
        public final String SDS_BillCst2 = "SDS12"; // 找鈔500數量
        public final String SDS_DataStatus = "SDS004"; //

        /**
         * ShopeeDailyReportTName
         */
        public final String SDR_ID = "SDR01";
        public final String SDR_TransDate = "SDR02";//
        public final String SDR_TotalAmount = "SDR03";//
        public final String SDR_ReceiveBill100 = "SDR04"; // 收入100數量
        public final String SDR_ReceiveBill500 = "SDR05"; // 收入500數量
        public final String SDR_ReceiveBill1000 = "SDR06"; // 收入1000數量
        public final String SDR_ReceiveCoin1 = "SDR07"; // 收入1數量
        public final String SDR_ReceiveCoin5 = "SDR08"; // 收入5數量
        public final String SDR_ReceiveCoin10 = "SDR09"; // 收入10數量
        public final String SDR_ReceiveCoin50 = "SDR10"; // 收入50數量
        public final String SDR_BackBill100 = "SDR11"; // 退鈔100數量
        public final String SDR_BackBill500 = "SDR12"; // 退鈔500數量
        public final String SDR_BackCoin1 = "SDR13"; // 退幣1元數量
        public final String SDR_BackCoin5 = "SDR14"; // 退幣5數量
        public final String SDR_BackCoin10 = "SDR15"; // 退幣10數量
        public final String SDR_BackCoin50 = "SDR16"; // 退幣50數量
        public final String SDR_DataStatus = "SDR004"; //


        /**
         * ShopeeTransDataTName
         */
        public final String STD_ID = "STD01";
        public final String STD_TransNo = "STD02";// 交易編號
        public final String STD_TransStartDT = "STD03";// 交易開始時間
        public final String STD_TransEndDT = "STD04";// 交易完成時間
        public final String STD_TransUseTime = "STD05";// 繳費時間
        public final String STD_TransStatus = "STD06";// 交易狀態
        public final String STD_SettleNo = "STD07";// 收款編號
        public final String STD_SettleDateTime = "STD08";// 收款日期時間
        public final String STD_ShopeeShipmentNo = "STD09"; // 蝦皮出貨任務編號
        public final String STD_PaymentType = "STD10"; // 付款方式
        public final String STD_TotalAmount = "STD11"; // 交易金額
        public final String STD_ReceiveBill100 = "STD12"; // 收入100數量
        public final String STD_ReceiveBill500 = "STD13"; // 收入500數量
        public final String STD_ReceiveBill1000 = "STD14"; // 收入1000數量
        public final String STD_ReceiveCoin1 = "STD15"; // 收入1數量
        public final String STD_ReceiveCoin5 = "STD16"; // 收入5數量
        public final String STD_ReceiveCoin10 = "STD17"; // 收入10數量
        public final String STD_ReceiveCoin50 = "STD18"; // 收入50數量
        public final String STD_BackBill100 = "STD19"; // 退鈔100數量
        public final String STD_BackBill500 = "STD20"; // 退鈔500數量
        public final String STD_BackCoin1 = "STD21"; // 退幣1元數量
        public final String STD_BackCoin5 = "STD22"; // 退幣5數量
        public final String STD_BackCoin10 = "STD23"; // 退幣10數量
        public final String STD_BackCoin50 = "STD24"; // 退幣50數量
        public final String STD_DataStatus = "STD004"; // 

        /**
         * ShopeeTransDetailTName
         */
        public final String STDL_ID = "STDL01";
        public final String STDL_TransNo = "STDL02";// 交易編號
        public final String STDL_TransStartDT = "STDL03";// 交易開始時間
        public final String STDL_TransEndDT = "STDL04";// 交易完成時間
        public final String STDL_TransStatus = "STDL06";// 交易狀態
        public final String STDL_SettleNo = "STDL07";// 收款編號
        public final String STDL_SettleDateTime = "STDL08";// 收款日期時間
        public final String STDL_ShopeeShipmentNo = "STDL09"; // 蝦皮出貨任務編號
        public final String STDL_ShopeeBookingNo = "STDL10"; // 付款方式
        public final String STDL_BookingAmount = "STDL11"; // 交易金額
        public final String STDL_DataStatus = "STDL004"; //

        /**
         * KioskErrorRecordTName
         */
        public final String KER_ID = "KER01";
        public final String KER_OCDateTime = "KER02";// 交易編號
        public final String KER_ErrorCode = "KER03";// 交易開始時間
        public final String KER_ErrorMsg = "KER04";// 交易完成時間
        public final String KER_Memo = "KER06";// 交易狀態
        public final String KER_DataStatus = "KER004"; //


        /**
         * SysParamTName
         */
        public final String XAO_ID = "XAO02";
        public final String XAO_iValue1 = "XAO03";
        public final String XAO_sValue1 = "XAO04";

        /**
         * DeviceReserveTName
         */
        public final String XBW_DeviceID = "XBW02";
        public final String XBW_Count = "XBW03";
        public final String XBW_Extend04 = "XBW04";
        public final String XBW_Extend05 = "XBW05";
        public final String XBW_DataStatus = "XBW004";

        /**
         * DeviceStatusListTName
         */
        public final String XBD_DeviceParamID = "XBD01";
        public final String XBD_ConnectStatus = "XBD02";
        public final String XBD_OtherStatus1 = "XBD03";
        public final String XBD_OtherStatus2 = "XBD04";
        public final String XBD_OtherStatus3 = "XBD05";
        public final String XBD_OtherStatus4 = "XBD08";
        public final String XBD_ErrorStatus = "XBD06";
        public final String XBD_ErrorMsg = "XBD07";
        public final String XBD_DataStatus = "XBD004";

    }

    /*****/
    public MainDB(Context context) {
        this.context = context;
    }

    private SQLiteDatabase getWriteDB() {
        DBHelper dbHelper = new DBHelper(context, DB_FILE, null, 1,
                initDBListener, createTable);
        return dbHelper.getWritableDatabase();
    }

    private SQLiteDatabase getReadDB() {
        DBHelper dbhp = new DBHelper(context, DB_FILE, null, 1, initDBListener,
                createTable);
        return dbhp.getReadableDatabase();
    }

    public void init() {

        if (!isTableExists(DeviceStatusTName)) {
            CreateDeviceStatusTable();
        }

        if (!isTableExists(ShopeeErrorTName)) {
            CreateShopeeErrorTable();
        }

        if (!isTableExists(ICheckLogTName)) {
            CreateICheckLogTable();
        }

        if (!isTableExists(PMSTransactionLogTName)) {
            CreatePMSTransactionLogTable();
        }

        if (!isTableExists(SysParamTName)) {
            CreateSysParamTable();
        }
//        deleteTable(KioskDeviceStatusTName);
        if (!isTableExists(KioskDeviceStatusTName)) {
            CreateDeviceStatusListTable();
        }
        if (!isTableExists(DeviceReserveTName)) {
            CreateDeviceReserveTable();
        }

        if (!isTableExists(ShopeeTransDataTName)) {
            CreateShopeeTransDataTable();
        }

        if (!isTableExists(ShopeeTransDetailTName)) {
            CreateShopeeTransDetailTable();
        }

        if (!isTableExists(KioskErrorRecordTName)) {
            CreateKioskErrorRecordTable();
        }

        if (!isTableExists(ShopeeSettleDetailTName)) {
            CreateShopeeSettleDetailTable();
        }

        if (!isTableExists(ShopeeSettleReportTName)) {
            CreateShopeeSettleReportTable();
        }

        if (!isTableExists(ShopeeDailyReportTName)) {
            CreateShopeeDailyReportTable();
        }

        if (!isTableExists(ShopeeDailyStockTName)) {
            CreateShopeeDailyStockTable();
        }

    }

    public void checkVersionFix(int old_v) {
    }

    public void addTableColName(String table, String col, String params) {
        if (!isTableColNameExists(table, col)) {
            alterTableColName(table, col, params);
        }
    }

    private InitDBListener initDBListener = new InitDBListener() {

        @Override
        public void onInitDB(SQLiteDatabase db) {

        }

    };

    private void closeDatabase(SQLiteDatabase db) {
        try {
            db.close();
        } catch (Exception e) {
        }
    }

    /**
     * ---------------------ShopeeErrorTName-----------------------
     */
    private static final String ShopeeErrorSQL = "CREATE TABLE "
            + ShopeeErrorTName + "( " + ColName.SER_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.SER_device_name + " VARCHAR(255) DEFAULT NULL,"
            + ColName.SER_device_status + " INTEGER NOT NULL,"
            + ColName.SER_error_code + " INTEGER NOT NULL,"
            + ColName.SER_error_message + " TEXT DEFAULT NULL,"
            + ColName.SER_error_type + " INTEGER NOT NULL,"
            + ColName.SER_required_action + " TEXT DEFAULT NULL,"
            + ColName.SER_device_issue_code + " VARCHAR(100) DEFAULT NULL,"
            + ColName.SER_CreateDT + " DATETIME NOT NULL,"
            + ColName.SER_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateShopeeErrorTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ShopeeErrorSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ShopeeTools.ShopeeError obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.SER_ID, obj.ID);
        values.put(ColName.SER_device_name, obj.device_name);
        values.put(ColName.SER_device_status, obj.device_status);
        values.put(ColName.SER_error_code, obj.error_code);
        values.put(ColName.SER_error_message, obj.error_message);
        values.put(ColName.SER_error_type, obj.error_type);
        values.put(ColName.SER_required_action, obj.required_action);
        values.put(ColName.SER_device_issue_code, obj.device_issue_code);
        values.put(ColName.SER_CreateDT, obj.CreateDT);
        values.put(ColName.SER_DataStatus, obj.DataStatus);
        return values;
    }

    private ShopeeTools.ShopeeError convShopeeError(GCursor c) {
        ShopeeTools.ShopeeError obj = new ShopeeTools.ShopeeError();
        try {
            obj.ID = c.getInt(ColName.SER_ID);
            obj.device_name = c.getString(ColName.SER_device_name);
            obj.device_status = c.getInt(ColName.SER_device_status);
            obj.error_code = c.getInt(ColName.SER_error_code);
            obj.error_message = c.getString(ColName.SER_error_message);
            obj.error_type = c.getInt(ColName.SER_error_type);
            obj.required_action = c.getString(ColName.SER_required_action);
            obj.device_issue_code = c.getString(ColName.SER_device_issue_code);
            obj.CreateDT = c.getString(ColName.SER_CreateDT);
            obj.DataStatus = c.getInt(ColName.SER_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertShopeeError(ShopeeTools.ShopeeError obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.SER_DataStatus, DataStatusMark.NEW);
            db.insert(ShopeeErrorTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<ShopeeTools.ShopeeError> getAllShopeeErrorUpload() {
        String where = ColName.SER_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllShopeeError(where);
    }

    public List<ShopeeTools.ShopeeError> getAllShopeeError(String where) {
        List<ShopeeTools.ShopeeError> list = new ArrayList<ShopeeTools.ShopeeError>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + ShopeeErrorTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    ShopeeTools.ShopeeError obj = convShopeeError(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteShopeeErrorByID(ShopeeTools.ShopeeError obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ShopeeErrorTName, ColName.SER_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateShopeeErrorStatus(ShopeeTools.ShopeeError obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.SER_DataStatus, status);
            db.update(ShopeeErrorTName, values, ColName.SER_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }


    /* ---------------------ICheckLogTName----------------------- */
    private static final String ICheckLogSQL = "CREATE TABLE " + ICheckLogTName
            + "( " + ColName.XBG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.XBG_Msg + " TEXT NOT NULL,"
            + ColName.XBG_OCDateTime + " DATETIME NOT NULL,"
            + ColName.XBG_Type + " TINYINT NOT NULL,"
            + ColName.XBG_DataStatus + " TINYINT NOT NULL" + ")";

    public boolean CreateICheckLogTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ICheckLogSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ICheckLog obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.XBG_Msg, obj.Msg);
        values.put(ColName.XBG_OCDateTime, obj.OCDateTime);
        values.put(ColName.XBG_Type, obj.Type);
        values.put(ColName.XBG_DataStatus, obj.DataStatus);
        return values;
    }

    private ICheckLog convICheckLog(GCursor c) {
        ICheckLog obj = new ICheckLog();
        try {
            obj.ID = c.getInt(ColName.XBG_ID);
            obj.Msg = c.getString(ColName.XBG_Msg);
            obj.OCDateTime = c.getString(ColName.XBG_OCDateTime);
            obj.Type = c.getInt(ColName.XBG_Type);
            obj.DataStatus = c.getInt(ColName.XBG_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertICheckLog(ICheckLog obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            db.insert(ICheckLogTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return true;
    }

    public List<ICheckLog> getAllICheckLogUpload() {
        String where = ColName.XBG_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ")";
        return getAllICheckLog(where);
    }

    public List<ICheckLog> getAllICheckLog(String where) {
        List<ICheckLog> list = new ArrayList<ICheckLog>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(ICheckLogTName, null, where, null, null,
                    null, null));
            if (c.moveToFirst()) {
                do {
                    ICheckLog obj = convICheckLog(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteICheckLogByID(ICheckLog obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ICheckLogTName, ColName.XBG_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    /* ---------------------PMSTransactionLogTName----------------------- */
    private static final String PMSTransactionLogSQL = "CREATE TABLE "
            + PMSTransactionLogTName + "( " + ColName.XCE_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + ColName.XCE_Type
            + " INTEGER NOT NULL," + ColName.XCE_Msg + " TEXT NOT NULL,"
            + ColName.XCE_CreateDT + " DATETIME NOT NULL,"
            + ColName.XCE_DataStatus + " TINYINT NOT NULL" + ")";

    public boolean CreatePMSTransactionLogTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(PMSTransactionLogSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(PMSTransactionLog obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.XCE_Type, obj.Type);
        values.put(ColName.XCE_Msg, obj.Msg);
        values.put(ColName.XCE_CreateDT, obj.CreateDT);
        values.put(ColName.XCE_DataStatus, obj.DataStatus);
        return values;
    }

    private PMSTransactionLog convPMSTransactionLog(GCursor c) {
        PMSTransactionLog obj = new PMSTransactionLog();
        try {
            obj.ID = c.getInt(ColName.XCE_ID);
            obj.Type = c.getInt(ColName.XCE_Type);
            obj.Msg = c.getString(ColName.XCE_Msg);
            obj.CreateDT = c.getString(ColName.XCE_CreateDT);
            obj.DataStatus = c.getInt(ColName.XCE_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return obj;
    }

    public synchronized boolean insertPMSTransactionLog(PMSTransactionLog obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            db.insert(PMSTransactionLogTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }

        return true;
    }


    public List<Integer> getAllPMSTransactionLogUploadIDs(int limit) {
        String where = ColName.XCE_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT " + limit;
        return getAllPMSTransactionLogIDs(where);
    }

    public List<Integer> getAllPMSTransactionLogIDs(String where) {
        List<Integer> list = new ArrayList<Integer>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            String sql = "SELECT XCE01 FROM " + PMSTransactionLogTName;
            if (where != null) {
                sql += " WHERE " + where;
            }
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    int id = -1;
                    try {
                        id = c.getInt(ColName.XCE_ID);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (id > 0) {
                        list.add(id);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null)
                closeDatabase(db);
        }
        return list;
    }

    public List<PMSTransactionLog> getAllPMSTransactionLogUpload(int limit) {
        String where = ColName.XCE_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT " + limit;
        return getAllPMSTransactionLog(where);
    }

    public PMSTransactionLog getPMSTransactionLogByID(int id) {
        String where = ColName.XCE_ID + " = " + id;
        return getPMSTransactionLog(where);
    }

    public PMSTransactionLog getPMSTransactionLog(String where) {
        PMSTransactionLog obj = null;
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(PMSTransactionLogTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                obj = convPMSTransactionLog(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null)
                closeDatabase(db);
        }
        return obj;
    }

    public List<PMSTransactionLog> getAllPMSTransactionLog(String where) {
        List<PMSTransactionLog> list = new ArrayList<PMSTransactionLog>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(PMSTransactionLogTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                do {
                    PMSTransactionLog obj = convPMSTransactionLog(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null)
                closeDatabase(db);
        }
        return list;
    }

    public synchronized boolean deletePMSTransactionLogByID(PMSTransactionLog obj) {
        return deletePMSTransactionLogByID(obj.ID);
    }

    public synchronized boolean deletePMSTransactionLogByID(int id) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(PMSTransactionLogTName, ColName.XCE_ID + " = " + id
                    + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }

    public synchronized boolean deletePMSTransactionLogLastID() {
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getWriteDB();
            String sql = "DELETE FROM " + PMSTransactionLogTName + " WHERE 1 LIMIT 1 ";
            c = new GCursor(db.rawQuery(sql, null));
//            WHERE column_name operator value;
//            db.delete(PMSTransactionLogTName, 1   + " LIMIT 1", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }


    /**
     * ---------------------ShopeeDailyStockTName-----------------------
     */
    private static final String ShopeeDailyStockSQL = "CREATE TABLE "
            + ShopeeDailyStockTName + "( " + ColName.SDS_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.SDS_TransDate + " VARCHAR(100) DEFAULT NULL,"
            + ColName.SDS_TotalAmount + " INTEGER NOT NULL,"
            + ColName.SDS_Bill100 + " INTEGER NOT NULL,"
            + ColName.SDS_Bill500 + " INTEGER NOT NULL,"
            + ColName.SDS_Bill1000 + " INTEGER NOT NULL,"
            + ColName.SDS_Coin1 + " INTEGER NOT NULL,"
            + ColName.SDS_Coin5 + " INTEGER NOT NULL,"
            + ColName.SDS_Coin10 + " INTEGER NOT NULL,"
            + ColName.SDS_Coin50 + " INTEGER NOT NULL,"
            + ColName.SDS_BillCst1 + " INTEGER NOT NULL,"
            + ColName.SDS_BillCst2 + " INTEGER NOT NULL,"
            + ColName.SDS_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateShopeeDailyStockTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ShopeeDailyStockSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ShopeeDailyStock obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.SDS_ID, obj.ID);
        values.put(ColName.SDS_TransDate, obj.TransDate);
        values.put(ColName.SDS_TotalAmount, obj.TotalAmount);
        values.put(ColName.SDS_Bill1000, obj.Bill1000);
        values.put(ColName.SDS_Bill500, obj.Bill500);
        values.put(ColName.SDS_Bill100, obj.Bill100);
        values.put(ColName.SDS_Coin1, obj.Coin1);
        values.put(ColName.SDS_Coin5, obj.Coin5);
        values.put(ColName.SDS_Coin10, obj.Coin10);
        values.put(ColName.SDS_Coin50, obj.Coin50);
        values.put(ColName.SDS_BillCst1, obj.BillCst1);
        values.put(ColName.SDS_BillCst2, obj.BillCst2);
        values.put(ColName.SDS_DataStatus, obj.DataStatus);
        return values;
    }

    private ShopeeDailyStock convShopeeDailyStock(GCursor c) {
        ShopeeDailyStock obj = new ShopeeDailyStock();
        try {
            obj.ID = c.getInt(ColName.SDS_ID);
            obj.TransDate = c.getString(ColName.SDS_TransDate);
            obj.TotalAmount = c.getInt(ColName.SDS_TotalAmount);
            obj.Bill100 = c.getInt(ColName.SDS_Bill100);
            obj.Bill500 = c.getInt(ColName.SDS_Bill500);
            obj.Bill1000 = c.getInt(ColName.SDS_Bill1000);
            obj.Coin1 = c.getInt(ColName.SDS_Coin1);
            obj.Coin5 = c.getInt(ColName.SDS_Coin5);
            obj.Coin10 = c.getInt(ColName.SDS_Coin10);
            obj.Coin50 = c.getInt(ColName.SDS_Coin50);
            obj.BillCst1 = c.getInt(ColName.SDS_BillCst1);
            obj.BillCst2 = c.getInt(ColName.SDS_BillCst2);
            obj.DataStatus = c.getInt(ColName.SDS_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertShopeeDailyStock(ShopeeDailyStock obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.SDS_DataStatus, DataStatusMark.NEW);
            db.insert(ShopeeDailyStockTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<ShopeeDailyStock> getAllShopeeDailyStockUpload() {
        String where = ColName.SDS_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllShopeeDailyStock(where);
    }

    public List<ShopeeDailyStock> getAllShopeeDailyStock(String where) {
        List<ShopeeDailyStock> list = new ArrayList<ShopeeDailyStock>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + ShopeeDailyStockTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    ShopeeDailyStock obj = convShopeeDailyStock(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteShopeeDailyStockByID(ShopeeDailyStock obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ShopeeDailyStockTName, ColName.SDS_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateShopeeDailyStockStatus(ShopeeDailyStock obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.SDS_DataStatus, status);
            db.update(ShopeeDailyStockTName, values, ColName.SDS_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }


    /**
     * --------------------- ShopeeSettleDetailTName -----------------------
     */
    private static final String ShopeeSettleDetailSQL = "CREATE TABLE "
            + ShopeeSettleDetailTName + "( " + ColName.SSD_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.SSD_BusinessDate + " VARCHAR(30) DEFAULT NULL,"
            + ColName.SSD_SettleNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.SSD_SettleDate + " VARCHAR(30) DEFAULT NULL,"
            + ColName.SSD_SettleStartDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.SSD_SettleEndDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.SSD_TotalAmount + " INTEGER NOT NULL,"
            + ColName.SSD_ShipAmount + " INTEGER NOT NULL,"
            + ColName.SSD_ProductAmount + " INTEGER NOT NULL,"
            + ColName.SSD_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateShopeeSettleDetailTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ShopeeSettleDetailSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ShopeeSettleDetail obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.SSD_ID, obj.ID);
        values.put(ColName.SSD_BusinessDate, obj.BusinessDate);
        values.put(ColName.SSD_SettleNo, obj.SettleNo);
        values.put(ColName.SSD_SettleDate, obj.SettleDate);
        values.put(ColName.SSD_SettleStartDT, obj.SettleStartDT);
        values.put(ColName.SSD_SettleEndDT, obj.SettleEndDT);
        values.put(ColName.SSD_TotalAmount, obj.TotalAmount);
        values.put(ColName.SSD_ShipAmount, obj.ShipAmount);
        values.put(ColName.SSD_ProductAmount, obj.ProductAmount);
        values.put(ColName.SSD_DataStatus, obj.DataStatus);
        return values;
    }

    private ShopeeSettleDetail convShopeeSettleDetail(GCursor c) {
        ShopeeSettleDetail obj = new ShopeeSettleDetail();
        try {
            obj.ID = c.getInt(ColName.SSD_ID);
            obj.BusinessDate = c.getString(ColName.SSD_BusinessDate);
            obj.SettleNo = c.getString(ColName.SSD_SettleNo);
            obj.SettleDate = c.getString(ColName.SSD_SettleDate);
            obj.SettleStartDT = c.getString(ColName.SSD_SettleStartDT);
            obj.SettleEndDT = c.getString(ColName.SSD_SettleEndDT);
            obj.TotalAmount = c.getInt(ColName.SSD_TotalAmount);
            obj.ShipAmount = c.getInt(ColName.SSD_ShipAmount);
            obj.ProductAmount = c.getInt(ColName.SSD_ProductAmount);
            obj.DataStatus = c.getInt(ColName.SSD_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertShopeeSettleDetail(ShopeeSettleDetail obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.SSD_DataStatus, DataStatusMark.NEW);
            db.insert(ShopeeSettleDetailTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<ShopeeSettleDetail> getAllShopeeSettleDetailUpload() {
        String where = ColName.SSD_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllShopeeSettleDetail(where);
    }

    public List<ShopeeSettleDetail> getAllShopeeSettleDetail(String where) {
        List<ShopeeSettleDetail> list = new ArrayList<ShopeeSettleDetail>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + ShopeeSettleDetailTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    ShopeeSettleDetail obj = convShopeeSettleDetail(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteShopeeSettleDetailByID(ShopeeSettleDetail obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ShopeeSettleDetailTName, ColName.SSD_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateShopeeSettleDetailStatus(ShopeeSettleDetail obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.SSD_DataStatus, status);
            db.update(ShopeeSettleDetailTName, values, ColName.SSD_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }


    /**
     * ---------------------ShopeeSettleReportTName-----------------------
     */
    private static final String ShopeeSettleReportSQL = "CREATE TABLE "
            + ShopeeSettleReportTName + "( " + ColName.SSR_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.SSR_SettleNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.SSR_SettleDate + " VARCHAR(30) DEFAULT NULL,"
            + ColName.SSR_SettleStartDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.SSR_SettleEndDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.SSR_TotalAmount + " INTEGER NOT NULL,"
            + ColName.SSR_TotalShipAmount + " INTEGER NOT NULL,"
            + ColName.SSR_TotalProductAmount + " INTEGER NOT NULL,"
            + ColName.SSR_SettleAmount + " INTEGER NOT NULL,"
            + ColName.SSR_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateShopeeSettleReportTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ShopeeSettleReportSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ShopeeSettleReport obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.SSR_ID, obj.ID);
        values.put(ColName.SSR_SettleNo, obj.SettleNo);
        values.put(ColName.SSR_SettleDate, obj.SettleDate);
        values.put(ColName.SSR_SettleStartDT, obj.SettleStartDT);
        values.put(ColName.SSR_SettleEndDT, obj.SettleEndDT);
        values.put(ColName.SSR_TotalAmount, obj.TotalAmount);
        values.put(ColName.SSR_TotalShipAmount, obj.TotalShipAmount);
        values.put(ColName.SSR_TotalProductAmount, obj.TotalProductAmount);
        values.put(ColName.SSR_SettleAmount, obj.SettleAmount);
        values.put(ColName.SSR_DataStatus, obj.DataStatus);
        return values;
    }

    private ShopeeSettleReport convShopeeSettleReport(GCursor c) {
        ShopeeSettleReport obj = new ShopeeSettleReport();
        try {
            obj.ID = c.getInt(ColName.SSR_ID);
            obj.SettleNo = c.getString(ColName.SSR_SettleNo);
            obj.SettleDate = c.getString(ColName.SSR_SettleDate);
            obj.SettleStartDT = c.getString(ColName.SSR_SettleStartDT);
            obj.SettleEndDT = c.getString(ColName.SSR_SettleEndDT);
            obj.TotalAmount = c.getInt(ColName.SSR_TotalAmount);
            obj.TotalShipAmount = c.getInt(ColName.SSR_TotalShipAmount);
            obj.TotalProductAmount = c.getInt(ColName.SSR_TotalProductAmount);
            obj.SettleAmount = c.getInt(ColName.SSR_SettleAmount);
            obj.DataStatus = c.getInt(ColName.SSR_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertShopeeSettleReport(ShopeeSettleReport obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.SSR_DataStatus, DataStatusMark.NEW);
            db.insert(ShopeeSettleReportTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<ShopeeSettleReport> getAllShopeeSettleReportUpload() {
        String where = ColName.SSR_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllShopeeSettleReport(where);
    }

    public List<ShopeeSettleReport> getAllShopeeSettleReport(String where) {
        List<ShopeeSettleReport> list = new ArrayList<ShopeeSettleReport>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + ShopeeSettleReportTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    ShopeeSettleReport obj = convShopeeSettleReport(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteShopeeSettleReportByID(ShopeeSettleReport obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ShopeeSettleReportTName, ColName.SSR_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateShopeeSettleReportStatus(ShopeeSettleReport obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.SSR_DataStatus, status);
            db.update(ShopeeSettleReportTName, values, ColName.SSR_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }


    /**
     * ---------------------ShopeeDailyReportTName-----------------------
     */
    private static final String ShopeeDailyReportSQL = "CREATE TABLE "
            + ShopeeDailyReportTName + "( " + ColName.SDR_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.SDR_TransDate + " VARCHAR(100) DEFAULT NULL,"
            + ColName.SDR_TotalAmount + " INTEGER NOT NULL,"
            + ColName.SDR_ReceiveBill100 + " INTEGER NOT NULL,"
            + ColName.SDR_ReceiveBill500 + " INTEGER NOT NULL,"
            + ColName.SDR_ReceiveBill1000 + " INTEGER NOT NULL,"
            + ColName.SDR_ReceiveCoin1 + " INTEGER NOT NULL,"
            + ColName.SDR_ReceiveCoin5 + " INTEGER NOT NULL,"
            + ColName.SDR_ReceiveCoin10 + " INTEGER NOT NULL,"
            + ColName.SDR_ReceiveCoin50 + " INTEGER NOT NULL,"
            + ColName.SDR_BackBill100 + " INTEGER NOT NULL,"
            + ColName.SDR_BackBill500 + " INTEGER NOT NULL,"
            + ColName.SDR_BackCoin1 + " INTEGER NOT NULL,"
            + ColName.SDR_BackCoin5 + " INTEGER NOT NULL,"
            + ColName.SDR_BackCoin10 + " INTEGER NOT NULL,"
            + ColName.SDR_BackCoin50 + " INTEGER NOT NULL,"
            + ColName.SDR_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateShopeeDailyReportTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ShopeeDailyReportSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ShopeeDailyReport obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.SDR_ID, obj.ID);
        values.put(ColName.SDR_TransDate, obj.TransDate);
        values.put(ColName.SDR_TotalAmount, obj.TotalAmount);
        values.put(ColName.SDR_ReceiveBill1000, obj.ReceiveBill1000);
        values.put(ColName.SDR_ReceiveBill500, obj.ReceiveBill500);
        values.put(ColName.SDR_ReceiveBill100, obj.ReceiveBill100);
        values.put(ColName.SDR_ReceiveCoin1, obj.ReceiveCoin1);
        values.put(ColName.SDR_ReceiveCoin5, obj.ReceiveCoin5);
        values.put(ColName.SDR_ReceiveCoin10, obj.ReceiveCoin10);
        values.put(ColName.SDR_ReceiveCoin50, obj.ReceiveCoin50);
        values.put(ColName.SDR_BackBill100, obj.BackBill100);
        values.put(ColName.SDR_BackBill500, obj.BackBill500);
        values.put(ColName.SDR_BackCoin1, obj.BackCoin1);
        values.put(ColName.SDR_BackCoin5, obj.BackCoin5);
        values.put(ColName.SDR_BackCoin10, obj.BackCoin10);
        values.put(ColName.SDR_BackCoin50, obj.BackCoin50);
        values.put(ColName.SDR_DataStatus, obj.DataStatus);
        return values;
    }

    private ShopeeDailyReport convShopeeDailyReport(GCursor c) {
        ShopeeDailyReport obj = new ShopeeDailyReport();
        try {
            obj.ID = c.getInt(ColName.SDR_ID);
            obj.TransDate = c.getString(ColName.SDR_TransDate);
            obj.TotalAmount = c.getInt(ColName.SDR_TotalAmount);
            obj.ReceiveBill100 = c.getInt(ColName.SDR_ReceiveBill100);
            obj.ReceiveBill500 = c.getInt(ColName.SDR_ReceiveBill500);
            obj.ReceiveBill1000 = c.getInt(ColName.SDR_ReceiveBill1000);
            obj.ReceiveCoin1 = c.getInt(ColName.SDR_ReceiveCoin1);
            obj.ReceiveCoin5 = c.getInt(ColName.SDR_ReceiveCoin5);
            obj.ReceiveCoin10 = c.getInt(ColName.SDR_ReceiveCoin10);
            obj.ReceiveCoin50 = c.getInt(ColName.SDR_ReceiveCoin50);
            obj.BackBill100 = c.getInt(ColName.SDR_BackBill100);
            obj.BackBill500 = c.getInt(ColName.SDR_BackBill500);
            obj.BackCoin1 = c.getInt(ColName.SDR_BackCoin1);
            obj.BackCoin5 = c.getInt(ColName.SDR_BackCoin5);
            obj.BackCoin10 = c.getInt(ColName.SDR_BackCoin10);
            obj.BackCoin50 = c.getInt(ColName.SDR_BackCoin50);
            obj.DataStatus = c.getInt(ColName.SDR_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertShopeeDailyReport(ShopeeDailyReport obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.SDR_DataStatus, DataStatusMark.NEW);
            db.insert(ShopeeDailyReportTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<ShopeeDailyReport> getAllShopeeDailyReportUpload() {
        String where = ColName.SDR_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllShopeeDailyReport(where);
    }

    public List<ShopeeDailyReport> getAllShopeeDailyReport(String where) {
        List<ShopeeDailyReport> list = new ArrayList<ShopeeDailyReport>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + ShopeeDailyReportTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    ShopeeDailyReport obj = convShopeeDailyReport(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteShopeeDailyReportByID(ShopeeDailyReport obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ShopeeDailyReportTName, ColName.SDR_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateShopeeDailyReportStatus(ShopeeDailyReport obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.SDR_DataStatus, status);
            db.update(ShopeeDailyReportTName, values, ColName.SDR_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }


    /**
     * ---------------------ShopeeTransDataTName-----------------------
     */
    private static final String ShopeeTransDataSQL = "CREATE TABLE "
            + ShopeeTransDataTName + "( " + ColName.STD_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.STD_TransNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.STD_TransStartDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.STD_TransEndDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.STD_TransUseTime + " VARCHAR(30) DEFAULT NULL,"
            + ColName.STD_TransStatus + " INTEGER NOT NULL,"
            + ColName.STD_SettleNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.STD_SettleDateTime + " VARCHAR(30) DEFAULT NULL,"
            + ColName.STD_ShopeeShipmentNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.STD_PaymentType + " INTEGER NOT NULL,"
            + ColName.STD_TotalAmount + " INTEGER NOT NULL,"
            + ColName.STD_ReceiveBill100 + " INTEGER NOT NULL,"
            + ColName.STD_ReceiveBill500 + " INTEGER NOT NULL,"
            + ColName.STD_ReceiveBill1000 + " INTEGER NOT NULL,"
            + ColName.STD_ReceiveCoin1 + " INTEGER NOT NULL,"
            + ColName.STD_ReceiveCoin5 + " INTEGER NOT NULL,"
            + ColName.STD_ReceiveCoin10 + " INTEGER NOT NULL,"
            + ColName.STD_ReceiveCoin50 + " INTEGER NOT NULL,"
            + ColName.STD_BackBill100 + " INTEGER NOT NULL,"
            + ColName.STD_BackBill500 + " INTEGER NOT NULL,"
            + ColName.STD_BackCoin1 + " INTEGER NOT NULL,"
            + ColName.STD_BackCoin5 + " INTEGER NOT NULL,"
            + ColName.STD_BackCoin10 + " INTEGER NOT NULL,"
            + ColName.STD_BackCoin50 + " INTEGER NOT NULL,"
            + ColName.STD_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateShopeeTransDataTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ShopeeTransDataSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ShopeeTransData obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.STD_ID, obj.ID);
        values.put(ColName.STD_TransNo, obj.TransNo);
        values.put(ColName.STD_TransStartDT, obj.TransStartDT);
        values.put(ColName.STD_TransEndDT, obj.TransEndDT);
        values.put(ColName.STD_TransUseTime, obj.TransUseTime);
        values.put(ColName.STD_TransStatus, obj.TransStatus);
        values.put(ColName.STD_SettleNo, obj.SettleNo);
        values.put(ColName.STD_SettleDateTime, obj.SettleDateTime);
        values.put(ColName.STD_ShopeeShipmentNo, obj.ShopeeShipmentNo);
        values.put(ColName.STD_PaymentType, obj.PaymentType);
        values.put(ColName.STD_TotalAmount, obj.TotalAmount);
        values.put(ColName.STD_ReceiveBill1000, obj.ReceiveBill1000);
        values.put(ColName.STD_ReceiveBill500, obj.ReceiveBill500);
        values.put(ColName.STD_ReceiveBill100, obj.ReceiveBill100);
        values.put(ColName.STD_ReceiveCoin1, obj.ReceiveCoin1);
        values.put(ColName.STD_ReceiveCoin5, obj.ReceiveCoin5);
        values.put(ColName.STD_ReceiveCoin10, obj.ReceiveCoin10);
        values.put(ColName.STD_ReceiveCoin50, obj.ReceiveCoin50);
        values.put(ColName.STD_BackBill100, obj.BackBill100);
        values.put(ColName.STD_BackBill500, obj.BackBill500);
        values.put(ColName.STD_BackCoin1, obj.BackCoin1);
        values.put(ColName.STD_BackCoin5, obj.BackCoin5);
        values.put(ColName.STD_BackCoin10, obj.BackCoin10);
        values.put(ColName.STD_BackCoin50, obj.BackCoin50);
        values.put(ColName.STD_DataStatus, obj.DataStatus);
        return values;
    }

    private ShopeeTransData convShopeeTransData(GCursor c) {
        ShopeeTransData obj = new ShopeeTransData();
        try {
            obj.ID = c.getInt(ColName.STD_ID);
            obj.TransNo = c.getString(ColName.STD_TransNo);
            obj.TransStartDT = c.getString(ColName.STD_TransStartDT);
            obj.TransEndDT = c.getString(ColName.STD_TransEndDT);
            obj.TransUseTime = c.getString(ColName.STD_TransUseTime);
            obj.TransStatus = c.getInt(ColName.STD_TransStatus);
            obj.SettleNo = c.getString(ColName.STD_SettleNo);
            obj.SettleDateTime = c.getString(ColName.STD_SettleDateTime);
            obj.ShopeeShipmentNo = c.getString(ColName.STD_ShopeeShipmentNo);
            obj.PaymentType = c.getInt(ColName.STD_PaymentType);
            obj.TotalAmount = c.getInt(ColName.STD_TotalAmount);
            obj.ReceiveBill100 = c.getInt(ColName.STD_ReceiveBill100);
            obj.ReceiveBill500 = c.getInt(ColName.STD_ReceiveBill500);
            obj.ReceiveBill1000 = c.getInt(ColName.STD_ReceiveBill1000);
            obj.ReceiveCoin1 = c.getInt(ColName.STD_ReceiveCoin1);
            obj.ReceiveCoin5 = c.getInt(ColName.STD_ReceiveCoin5);
            obj.ReceiveCoin10 = c.getInt(ColName.STD_ReceiveCoin10);
            obj.ReceiveCoin50 = c.getInt(ColName.STD_ReceiveCoin50);
            obj.BackBill100 = c.getInt(ColName.STD_BackBill100);
            obj.BackBill500 = c.getInt(ColName.STD_BackBill500);
            obj.BackCoin1 = c.getInt(ColName.STD_BackCoin1);
            obj.BackCoin5 = c.getInt(ColName.STD_BackCoin5);
            obj.BackCoin10 = c.getInt(ColName.STD_BackCoin10);
            obj.BackCoin50 = c.getInt(ColName.STD_BackCoin50);
            obj.DataStatus = c.getInt(ColName.STD_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized int insertShopeeTransData(ShopeeTransData obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.STD_DataStatus, DataStatusMark.NEW);
            return (int) db.insert(ShopeeTransDataTName, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return -1;
    }

    public synchronized int updateShopeeTransData(ShopeeTransData obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.STD_DataStatus, DataStatusMark.UPDATE);
            db.update(ShopeeTransDataTName, values, ColName.STD_ID + " = " + obj.ID + "", null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return -1;
    }

    public List<ShopeeTransData> getAllShopeeTransDataByTransNo(String no) {
        String where = ColName.STD_TransNo + " = '" + no + "'";
        return getAllShopeeTransData(where);
    }

    public List<ShopeeTransData> getAllShopeeTransDataUpload() {
        String where = ColName.STD_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllShopeeTransData(where);
    }

    public List<ShopeeTransData> getAllShopeeTransDataBySettleNo(String s_no) {
        String where = ColName.STD_SettleNo + " = '" + s_no + "'";
        return getAllShopeeTransData(where);
    }

    public List<ShopeeTransData> getAllShopeeTransData(String where) {
        List<ShopeeTransData> list = new ArrayList<ShopeeTransData>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + ShopeeTransDataTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    ShopeeTransData obj = convShopeeTransData(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteShopeeTransDataByID(ShopeeTransData obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ShopeeTransDataTName, ColName.STD_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateShopeeTransDataStatus(ShopeeTransData obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.STD_DataStatus, status);
            db.update(ShopeeTransDataTName, values, ColName.STD_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }

    /**
     * ---------------------ShopeeTransDetailTName-----------------------
     */
    private static final String ShopeeTransDetailSQL = "CREATE TABLE "
            + ShopeeTransDetailTName + "( " + ColName.STDL_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.STDL_TransNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.STDL_TransStartDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.STDL_TransEndDT + " VARCHAR(30) DEFAULT NULL,"
            + ColName.STDL_TransStatus + " INTEGER NOT NULL,"
            + ColName.STDL_SettleNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.STDL_SettleDateTime + " VARCHAR(30) DEFAULT NULL,"
            + ColName.STDL_ShopeeShipmentNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.STDL_ShopeeBookingNo + " VARCHAR(100) DEFAULT NULL,"
            + ColName.STDL_BookingAmount + " INTEGER NOT NULL,"
            + ColName.STDL_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateShopeeTransDetailTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(ShopeeTransDetailSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(ShopeeTransDetail obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.STDL_ID, obj.ID);
        values.put(ColName.STDL_TransNo, obj.TransNo);
        values.put(ColName.STDL_TransStartDT, obj.TransStartDT);
        values.put(ColName.STDL_TransEndDT, obj.TransEndDT);
        values.put(ColName.STDL_TransStatus, obj.TransStatus);
        values.put(ColName.STDL_SettleNo, obj.SettleNo);
        values.put(ColName.STDL_SettleDateTime, obj.SettleDateTime);
        values.put(ColName.STDL_ShopeeShipmentNo, obj.ShopeeShipmentNo);
        values.put(ColName.STDL_ShopeeBookingNo, obj.ShopeeBookingNo);
        values.put(ColName.STDL_BookingAmount, obj.BookingAmount);
        values.put(ColName.STDL_DataStatus, obj.DataStatus);
        return values;
    }

    private ShopeeTransDetail convShopeeTransDetail(GCursor c) {
        ShopeeTransDetail obj = new ShopeeTransDetail();
        try {
            obj.ID = c.getInt(ColName.STDL_ID);
            obj.TransNo = c.getString(ColName.STDL_TransNo);
            obj.TransStartDT = c.getString(ColName.STDL_TransStartDT);
            obj.TransEndDT = c.getString(ColName.STDL_TransEndDT);
            obj.TransStatus = c.getInt(ColName.STDL_TransStatus);
            obj.SettleNo = c.getString(ColName.STDL_SettleNo);
            obj.SettleDateTime = c.getString(ColName.STDL_SettleDateTime);
            obj.ShopeeShipmentNo = c.getString(ColName.STDL_ShopeeShipmentNo);
            obj.ShopeeBookingNo = c.getString(ColName.STDL_ShopeeBookingNo);
            obj.BookingAmount = c.getInt(ColName.STDL_BookingAmount);
            obj.DataStatus = c.getInt(ColName.STDL_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertShopeeTransDetail(ShopeeTransDetail obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.STDL_DataStatus, DataStatusMark.NEW);
            db.insert(ShopeeTransDetailTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<ShopeeTransDetail> getAllShopeeTransDetailByTransNo(String no) {
        String where = ColName.STDL_TransNo + " = '" + no + "'";
        return getAllShopeeTransDetail(where);
    }

    public List<ShopeeTransDetail> getAllShopeeTransDetailUpload() {
        String where = ColName.STDL_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllShopeeTransDetail(where);
    }

    public List<ShopeeTransDetail> getAllShopeeTransDetail(String where) {
        List<ShopeeTransDetail> list = new ArrayList<ShopeeTransDetail>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + ShopeeTransDetailTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    ShopeeTransDetail obj = convShopeeTransDetail(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteShopeeTransDetailByID(ShopeeTransDetail obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(ShopeeTransDetailTName, ColName.STDL_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateShopeeTransDetail(ShopeeTransDetail obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.STDL_DataStatus, DataStatusMark.UPDATE);
            db.update(ShopeeTransDetailTName, values, ColName.STDL_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateShopeeTransDetailStatus(ShopeeTransDetail obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.STDL_DataStatus, status);
            db.update(ShopeeTransDetailTName, values, ColName.STDL_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }

    /**
     * ---------------------KioskErrorRecordTName-----------------------
     */
    private static final String KioskErrorRecordSQL = "CREATE TABLE "
            + KioskErrorRecordTName + "( " + ColName.KER_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + ColName.KER_OCDateTime + " VARCHAR(100) DEFAULT NULL,"
            + ColName.KER_ErrorCode + " VARCHAR(100) DEFAULT NULL,"
            + ColName.KER_ErrorMsg + " VARCHAR(255) DEFAULT NULL,"
            + ColName.KER_Memo + " TEXT DEFAULT NULL,"
            + ColName.KER_DataStatus + " INTEGER DEFAULT 0)";

    public boolean CreateKioskErrorRecordTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(KioskErrorRecordSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(KioskErrorRecord obj) {
        ContentValues values = new ContentValues();
        // values.put(ColName.KER_ID, obj.ID);
        values.put(ColName.KER_OCDateTime, obj.OCDateTime);
        values.put(ColName.KER_ErrorCode, obj.ErrorCode);
        values.put(ColName.KER_ErrorMsg, obj.ErrorMsg);
        values.put(ColName.KER_Memo, obj.Memo);
        values.put(ColName.KER_DataStatus, obj.DataStatus);
        return values;
    }

    private KioskErrorRecord convKioskErrorRecord(GCursor c) {
        KioskErrorRecord obj = new KioskErrorRecord();
        try {
            obj.ID = c.getInt(ColName.KER_ID);
            obj.OCDateTime = c.getString(ColName.KER_OCDateTime);
            obj.ErrorCode = c.getString(ColName.KER_ErrorCode);
            obj.ErrorMsg = c.getString(ColName.KER_ErrorMsg);
            obj.Memo = c.getString(ColName.KER_Memo);
            obj.DataStatus = c.getInt(ColName.KER_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean insertKioskErrorRecord(KioskErrorRecord obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            values.put(ColName.KER_DataStatus, DataStatusMark.NEW);
            db.insert(KioskErrorRecordTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<KioskErrorRecord> getAllKioskErrorRecordUpload() {
        String where = ColName.KER_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ") LIMIT 20";
        return getAllKioskErrorRecord(where);
    }

    public List<KioskErrorRecord> getAllKioskErrorRecord(String where) {
        List<KioskErrorRecord> list = new ArrayList<KioskErrorRecord>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            String sql = "SELECT * FROM " + KioskErrorRecordTName + " ";
            if (where != null) {
                sql += "WHERE " + where;
            }
            db = getReadDB();
            c = new GCursor(db.rawQuery(sql, null));
            if (c.moveToFirst()) {
                do {
                    KioskErrorRecord obj = convKioskErrorRecord(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    public synchronized boolean deleteKioskErrorRecordByID(KioskErrorRecord obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            db.delete(KioskErrorRecordTName, ColName.KER_ID + " = " + obj.ID + "",
                    null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateKioskErrorRecordStatus(KioskErrorRecord obj, int status) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.KER_DataStatus, status);
            db.update(KioskErrorRecordTName, values, ColName.KER_ID + " = " + obj.ID + "", null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                closeDatabase(db);
        }
        return false;
    }


    /**
     * -----------------------DeviceReserveTName--------------------------
     */
    private static final String DeviceReserveSQL = "CREATE TABLE "
            + DeviceReserveTName + "( " + ColName.XBW_DeviceID
            + " INTEGER PRIMARY KEY NOT NULL," + ColName.XBW_Count
            + " INTEGER NOT NULL DEFAULT 0," + ColName.XBW_Extend04
            + " INTEGER NOT NULL DEFAULT 0," + ColName.XBW_Extend05
            + " INTEGER NOT NULL DEFAULT 0," + ColName.XBW_DataStatus
            + " TINYINT NOT NULL DEFAULT 0" + ")";

    public boolean CreateDeviceReserveTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(DeviceReserveSQL);
        closeDatabase(db);
        return true;
    }

    private DeviceReserve convDeviceReserve(GCursor c) {
        DeviceReserve obj = new DeviceReserve();
        try {
            obj.DeviceID = c.getInt(ColName.XBW_DeviceID);
            obj.Count = c.getInt(ColName.XBW_Count);
            obj.Extend04 = c.getInt(ColName.XBW_Extend04);
            obj.Extend05 = c.getInt(ColName.XBW_Extend05);
            obj.DataStatus = c.getInt(ColName.XBW_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public boolean isDeviceReserveExist(int device_id) {
        boolean exist = false;
        String where = ColName.XBW_DeviceID + " = " + device_id + " LIMIT 1";
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(DeviceReserveTName, null, where, null,
                    null, null, null));
            exist = c.moveToFirst();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return exist;
    }

    public synchronized boolean updateDeviceReserveNone(DeviceReserve obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.XBW_DataStatus, DataStatusMark.NONE);
            db.update(DeviceReserveTName, values, ColName.XBW_DeviceID + " = "
                    + obj.DeviceID + "", null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return true;
    }

    public synchronized boolean updateAllDeviceReserveUpdate() {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.XBW_DataStatus, DataStatusMark.UPDATE);
            db.update(DeviceReserveTName, values, null, null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateDeviceReserveStatus(DeviceReserve obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.XBW_Count, obj.Count);
        values.put(ColName.XBW_Extend04, obj.Extend04);
        values.put(ColName.XBW_Extend05, obj.Extend05);
        values.put(ColName.XBW_DataStatus, DataStatusMark.UPDATE);
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            if (isDeviceReserveExist(obj.DeviceID)) {
                db.update(DeviceReserveTName, values, ColName.XBW_DeviceID
                        + " = " + obj.DeviceID + "", null);
            } else {
                values.put(ColName.XBW_DeviceID, obj.DeviceID);
                db.insert(DeviceReserveTName, null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<DeviceReserve> getAllDeviceReserveUpload() {
        String where = ColName.XBW_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ")";
        return getAllDeviceReserve(where);
    }

    public List<DeviceReserve> getAllDeviceReserveCashStock() {
        StringBuilder sb = new StringBuilder();
        sb.append(ColName.XBW_DeviceID);
        sb.append(" in (");
        sb.append(PatchManager.DEVICE_BILL_100);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BILL_500);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BILL_1000);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BILL_DISPENSE_CST1);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BILL_DISPENSE_CST2);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BACK_ONE_COIN);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BACK_FIVE_COIN);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BACK_TEN_COIN);
        sb.append(",");
        sb.append(PatchManager.DEVICE_BACK_FIFTY_COIN);
        sb.append(",");
        sb.append(PatchManager.DEVICE_MAIN_BILL_100);
        sb.append(",");
        sb.append(PatchManager.DEVICE_MAIN_BILL_500);
        sb.append(",");
        sb.append(PatchManager.DEVICE_MAIN_BILL_1000);
        sb.append(",");
        sb.append(PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST1);
        sb.append(",");
        sb.append(PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST2);
        sb.append(",");
        sb.append(PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST3);
        sb.append(",");
        sb.append(PatchManager.DEVICE_MAIN_BILL_DISPENSE_CST4);
        sb.append(")");
        return getAllDeviceReserve(sb.toString());
    }

    public List<DeviceReserve> getAllDeviceReserve(String where) {
        List<DeviceReserve> list = new ArrayList<DeviceReserve>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(DeviceReserveTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                do {
                    DeviceReserve obj = convDeviceReserve(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return list;
    }

    public DeviceReserve getDeviceReserveByID(int id) {
        return getDeviceReserveBy(ColName.XBW_DeviceID + " = " + id);
    }

    private DeviceReserve getDeviceReserveBy(String where) {
        DeviceReserve obj = null;
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(DeviceReserveTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                obj = convDeviceReserve(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return obj;
    }

    public synchronized boolean updateDeviceReserveStatusNone(DeviceReserve obj) {

        String where = ColName.XBW_DeviceID + " = " + obj.DeviceID;
        where += " AND " + ColName.XBW_Count + " = " + obj.Count;
        where += " AND " + ColName.XBW_Extend04 + " = " + obj.Extend04;
        where += " AND " + ColName.XBW_Extend05 + " = " + obj.Extend05;

        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.XBW_DataStatus, DataStatusMark.NONE);
            db.update(DeviceReserveTName, values, where, null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }


    /**
     * -----------------------KioskDeviceStatusTName--------------------------
     */
    private static final String DeviceStatusListSQL = "CREATE TABLE "
            + KioskDeviceStatusTName + "( " + ColName.XBD_DeviceParamID
            + " INTEGER PRIMARY KEY NOT NULL," + ColName.XBD_ConnectStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.XBD_OtherStatus1
            + " VARCHAR(200) DEFAULT NULL," + ColName.XBD_OtherStatus2
            + " VARCHAR(200) DEFAULT NULL," + ColName.XBD_OtherStatus3
            + " VARCHAR(200) DEFAULT NULL," + ColName.XBD_OtherStatus4
            + " VARCHAR(200) DEFAULT NULL," + ColName.XBD_ErrorStatus
            + " VARCHAR(200) DEFAULT NULL," + ColName.XBD_ErrorMsg
            + " VARCHAR(200) DEFAULT NULL," + ColName.XBD_DataStatus
            + " TINYINT NOT NULL DEFAULT 0" + ")";

    public boolean CreateDeviceStatusListTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(DeviceStatusListSQL);
        closeDatabase(db);
        return true;
    }

    private KioskDeviceStatus convKioskDeviceStatus(GCursor c) {
        KioskDeviceStatus obj = new KioskDeviceStatus();
        try {
            obj.DeviceParamID = c.getInt(ColName.XBD_DeviceParamID);
            obj.ConnectStatus = c.getInt(ColName.XBD_ConnectStatus) == 1;
            obj.OtherStatus1 = c.getString(ColName.XBD_OtherStatus1);
            obj.OtherStatus2 = c.getString(ColName.XBD_OtherStatus2);
            obj.OtherStatus3 = c.getString(ColName.XBD_OtherStatus3);
            obj.OtherStatus4 = c.getString(ColName.XBD_OtherStatus4);
            obj.ErrorStatus = c.getString(ColName.XBD_ErrorStatus);
            obj.ErrorMsg = c.getString(ColName.XBD_ErrorMsg);
            obj.DataStatus = c.getInt(ColName.XBD_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public boolean isKioskDeviceStatusExist(int device_id) {
        boolean exist = false;
        SQLiteDatabase db = null;
        Cursor c = null;
        try {
            db = getReadDB();
            String where = ColName.XBD_DeviceParamID + " = " + device_id + " LIMIT 1";
            c = db.query(KioskDeviceStatusTName, null, where, null, null, null, null);
            exist = c.moveToFirst();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return exist;
    }

    public synchronized boolean updateKioskDeviceStatusConnectStatus(KioskDeviceStatus obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.XBD_ConnectStatus, obj.ConnectStatus);
        values.put(ColName.XBD_DataStatus, DataStatusMark.UPDATE);
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            if (isKioskDeviceStatusExist(obj.DeviceParamID)) {
                db.update(KioskDeviceStatusTName, values,
                        ColName.XBD_DeviceParamID + " = " + obj.DeviceParamID
                                + "", null);
            } else {
                values.put(ColName.XBD_DeviceParamID, obj.DeviceParamID);
                db.insert(KioskDeviceStatusTName, null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateKioskDeviceStatusListStatusNone(KioskDeviceStatus obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.XBD_DataStatus, DataStatusMark.NONE);
            db.update(KioskDeviceStatusTName, values, ColName.XBD_DeviceParamID
                    + " = " + obj.DeviceParamID + "", null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateAllKioskDeviceStatus() {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.XBD_ConnectStatus, 0);
            values.put(ColName.XBD_DataStatus, DataStatusMark.UPDATE);
            db.update(KioskDeviceStatusTName, values, null, null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateKioskDeviceStatus(KioskDeviceStatus obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.XBD_OtherStatus1, obj.OtherStatus1);
        values.put(ColName.XBD_OtherStatus2, obj.OtherStatus2);
        values.put(ColName.XBD_OtherStatus3, obj.OtherStatus3);
        values.put(ColName.XBD_OtherStatus4, obj.OtherStatus4);
        values.put(ColName.XBD_ErrorStatus, obj.ErrorStatus);
        values.put(ColName.XBD_ErrorMsg, obj.ErrorMsg);
        values.put(ColName.XBD_DataStatus, DataStatusMark.UPDATE);
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            if (isKioskDeviceStatusExist(obj.DeviceParamID)) {
                db.update(KioskDeviceStatusTName, values,
                        ColName.XBD_DeviceParamID + " = " + obj.DeviceParamID
                                + "", null);
            } else {
                values.put(ColName.XBD_DeviceParamID, obj.DeviceParamID);
                db.insert(KioskDeviceStatusTName, null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<KioskDeviceStatus> getAllKioskDeviceStatusUpload() {
        String where = ColName.XBD_DataStatus + " in (" + DataStatusMark.NEW
                + "," + DataStatusMark.UPDATE + ")";
        return getAllKioskDeviceStatus(where);
    }

    public List<KioskDeviceStatus> getAllKioskDeviceStatus(String where) {
        List<KioskDeviceStatus> list = new ArrayList<KioskDeviceStatus>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(KioskDeviceStatusTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                do {
                    KioskDeviceStatus obj = convKioskDeviceStatus(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return list;
    }

    public KioskDeviceStatus getKioskDeviceStatusByID(int id) {
        return getKioskDeviceStatusBy(ColName.XBD_DeviceParamID + " = " + id);
    }

    private KioskDeviceStatus getKioskDeviceStatusBy(String where) {
        KioskDeviceStatus obj = null;
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(KioskDeviceStatusTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                obj = convKioskDeviceStatus(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return obj;
    }

    public String getWhereStr(String col, String v) {
        if (v != null) {
            return col + " = '" + v + "'";
        } else {
            return col + " IS NULL";
        }
    }

    public synchronized boolean updateKioskDeviceStatusNone(KioskDeviceStatus obj) {
        String where = ColName.XBD_DeviceParamID + " = " + obj.DeviceParamID;
        where += " AND " + ColName.XBD_ConnectStatus + " = " + (obj.ConnectStatus ? 1 : 0);
        where += " AND " + getWhereStr(ColName.XBD_OtherStatus1, obj.OtherStatus1);
        where += " AND " + getWhereStr(ColName.XBD_OtherStatus2, obj.OtherStatus2);
        where += " AND " + getWhereStr(ColName.XBD_OtherStatus3, obj.OtherStatus3);
        where += " AND " + getWhereStr(ColName.XBD_OtherStatus4, obj.OtherStatus4);
        where += " AND " + getWhereStr(ColName.XBD_ErrorStatus, obj.ErrorStatus);
        where += " AND " + getWhereStr(ColName.XBD_ErrorMsg, obj.ErrorMsg);
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.XBD_DataStatus, DataStatusMark.NONE);
            db.update(KioskDeviceStatusTName, values, where, null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return true;
    }

    /* ---------------------------SysParamTName----------------------------- */
    private static final String SysParamSQL = "CREATE TABLE " + SysParamTName
            + "( " + ColName.XAO_ID + " INTEGER PRIMARY KEY NOT NULL,"
            + ColName.XAO_iValue1 + " INTEGER," + ColName.XAO_sValue1 + " TEXT"
            + ")";

    public boolean CreateSysParamTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(SysParamSQL);
        closeDatabase(db);
        return true;
    }

    private ContentValues getContentValues(SysParam obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.XAO_ID, obj.ID);
        values.put(ColName.XAO_iValue1, obj.iValue1);
        values.put(ColName.XAO_sValue1, obj.sValue1);
        return values;
    }

    private SysParam convSysParam(GCursor c) {
        SysParam obj = new SysParam();
        try {
            obj.ID = c.getInt(ColName.XAO_ID);
            obj.iValue1 = c.getInt(ColName.XAO_iValue1);
            obj.sValue1 = c.getString(ColName.XAO_sValue1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public synchronized boolean replaceSysParam(int id, int v) {
        SysParam obj = new SysParam(id);
        obj.iValue1 = v;
        return replaceSysParam(obj);
    }

    public synchronized boolean replaceSysParam(SysParam obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = getContentValues(obj);
            db.replace(SysParamTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean updateMachineCode(String code) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.XAO_ID, SysParam.SYS_PARAM_MCODE);
            values.put(ColName.XAO_iValue1, 0);
            values.put(ColName.XAO_sValue1, code);
            db.replace(SysParamTName, null, values);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }


    public SysParam getSysParamByID(int id) {
        SysParam o = null;
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(SysParamTName, null, ColName.XAO_ID
                    + " = " + id, null, null, null, null));
            if (c.moveToFirst()) {
                o = convSysParam(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return o;
    }

    public String getSysParamMCode() {
        String mcode = null;
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(SysParamTName, null, ColName.XAO_ID
                    + " = " + SysParam.SYS_PARAM_MCODE, null, null, null, null));
            if (c.moveToFirst()) {
                mcode = c.getString(ColName.XAO_sValue1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return mcode;
    }

    public List<SysParam> getAllSysParam(String where) {
        List<SysParam> list = new ArrayList<SysParam>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(SysParamTName, null, where, null, null,
                    null, null));
            if (c.moveToFirst()) {
                do {
                    SysParam obj = convSysParam(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return list;
    }

    /*-----------------------DeviceStatusTName--------------------------*/
    private static final String DeviceStatusSQL = "CREATE TABLE "
            + DeviceStatusTName + "( " + ColName.DS_DeviceParamID
            + " INTEGER NOT NULL," + ColName.DS_ConnectStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainKeypadLockStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainDoorRelayStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainAlarmRelayStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainArmingStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainAlarmActiveStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainReservedStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainEgressStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainDoorSensorStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_MainForceOpenAlarmStatus
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DI07
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DI06
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DI05
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DI04
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DI03
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DI02
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DI01
            + " TINYINT NOT NULL DEFAULT 0," + ColName.DS_DataStatus
            + " TINYINT NOT NULL DEFAULT 0" + ")";

    public boolean CreateDeviceStatusTable() {
        SQLiteDatabase db = getWriteDB();
        db.execSQL(DeviceStatusSQL);
        closeDatabase(db);
        return true;
    }

    private DeviceStatus convDeviceStatus(GCursor c) {
        DeviceStatus obj = new DeviceStatus();
        try {
            obj.DeviceParamID = c.getInt(ColName.DS_DeviceParamID);
            obj.ConnectStatus = c.getInt(ColName.DS_ConnectStatus) == 1;
            obj.MainKeypadLockStatus = c.getInt(ColName.DS_MainKeypadLockStatus) == 1;
            obj.MainDoorRelayStatus = c.getInt(ColName.DS_MainDoorRelayStatus) == 1;
            obj.MainAlarmRelayStatus = c.getInt(ColName.DS_MainAlarmRelayStatus) == 1;
            obj.MainArmingStatus = c.getInt(ColName.DS_MainArmingStatus) == 1;
            obj.MainAlarmActiveStatus = c.getInt(ColName.DS_MainAlarmActiveStatus) == 1;
            obj.MainReservedStatus = c.getInt(ColName.DS_MainReservedStatus) == 1;
            obj.MainEgressStatus = c.getInt(ColName.DS_MainEgressStatus) == 1;
            obj.MainDoorSensorStatus = c.getInt(ColName.DS_MainDoorSensorStatus) == 1;
            obj.MainForceOpenAlarmStatus = c.getInt(ColName.DS_MainForceOpenAlarmStatus) == 1;
            obj.DI01 = c.getInt(ColName.DS_DI01) == 1;
            obj.DI02 = c.getInt(ColName.DS_DI02) == 1;
            obj.DI03 = c.getInt(ColName.DS_DI03) == 1;
            obj.DI04 = c.getInt(ColName.DS_DI04) == 1;
            obj.DI05 = c.getInt(ColName.DS_DI05) == 1;
            obj.DI06 = c.getInt(ColName.DS_DI06) == 1;
            obj.DI07 = c.getInt(ColName.DS_DI07) == 1;
            obj.DSDataStatus = c.getInt(ColName.DS_DataStatus);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public boolean isDeviceStatusExist(int device_id) {
        boolean exist = false;
        SQLiteDatabase db = null;
        Cursor c = null;
        try {
            db = getReadDB();
            String where = ColName.DS_DeviceParamID + " = " + device_id + " LIMIT 1";
            c = db.query(DeviceStatusTName, null, where, null, null, null, null);
            exist = c.moveToFirst();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return exist;
    }

    public synchronized boolean updateDeviceStatusConnectStatus(DeviceStatus obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.DS_ConnectStatus, obj.ConnectStatus);
        values.put(ColName.DS_DataStatus, DataStatusMark.UPDATE);
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            if (isDeviceStatusExist(obj.DeviceParamID)) {
                db.update(DeviceStatusTName, values,
                        ColName.DS_DeviceParamID + " = " + obj.DeviceParamID
                                + "", null);
            } else {
                values.put(ColName.DS_DeviceParamID, obj.ID);
                db.insert(DeviceStatusTName, null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateDeviceStatusStatusNone(DeviceStatus obj) {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.DS_DataStatus, DataStatusMark.NONE);
            db.update(DeviceStatusTName, values, ColName.DS_DeviceParamID
                    + " = " + obj.ID + "", null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateAllDeviceStatusStatus() {
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.DS_DataStatus, DataStatusMark.UPDATE);
            db.update(DeviceStatusTName, values, null, null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public synchronized boolean updateDeviceStatusRelayStatus(DeviceStatus obj) {
        ContentValues values = new ContentValues();
        values.put(ColName.DS_MainKeypadLockStatus, obj.MainKeypadLockStatus);
        values.put(ColName.DS_MainDoorRelayStatus, obj.MainDoorRelayStatus);
        values.put(ColName.DS_MainAlarmRelayStatus, obj.MainAlarmRelayStatus);
        values.put(ColName.DS_MainArmingStatus, obj.MainArmingStatus);
        values.put(ColName.DS_MainAlarmActiveStatus, obj.MainAlarmActiveStatus);
        values.put(ColName.DS_MainReservedStatus, obj.MainReservedStatus);
        values.put(ColName.DS_MainEgressStatus, obj.MainEgressStatus);
        values.put(ColName.DS_MainForceOpenAlarmStatus, obj.MainForceOpenAlarmStatus);
        values.put(ColName.DS_MainDoorSensorStatus, obj.MainDoorSensorStatus);
        values.put(ColName.DS_DI01, obj.DI01);
        values.put(ColName.DS_DI02, obj.DI02);
        values.put(ColName.DS_DI03, obj.DI03);
        values.put(ColName.DS_DI04, obj.DI04);
        values.put(ColName.DS_DI05, obj.DI05);
        values.put(ColName.DS_DI06, obj.DI06);
        values.put(ColName.DS_DI07, obj.DI07);
        values.put(ColName.DS_DataStatus, DataStatusMark.UPDATE);
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            if (isDeviceStatusExist(obj.DeviceParamID)) {
                db.update(DeviceStatusTName, values, ColName.DS_DeviceParamID + " = " + obj.DeviceParamID + "", null);
            } else {
                values.put(ColName.DS_DeviceParamID, obj.DeviceParamID);
                db.insert(DeviceStatusTName, null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    public List<DeviceStatus> getAllDeviceStatusUpload() {
        String where = ColName.DS_DataStatus + " in (" + DataStatusMark.NEW + "," + DataStatusMark.UPDATE + ")";
        return getAllDeviceStatus(where);
    }

    public List<DeviceStatus> getAllDeviceStatus(String where) {
        List<DeviceStatus> list = new ArrayList<DeviceStatus>();
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(DeviceStatusTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                do {
                    DeviceStatus obj = convDeviceStatus(c);
                    if (obj != null) {
                        list.add(obj);
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return list;
    }

    public DeviceStatus getDeviceStatusByID(int id) {
        return getDeviceStatusBy(ColName.DS_DeviceParamID + " = " + id);
    }

    private DeviceStatus getDeviceStatusBy(String where) {
        DeviceStatus obj = null;
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.query(DeviceStatusTName, null, where, null,
                    null, null, null));
            if (c.moveToFirst()) {
                obj = convDeviceStatus(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return obj;
    }

    public synchronized boolean updateDeviceStatusNone(DeviceStatus obj) {
        String where = ColName.DS_DeviceParamID + " = " + obj.DeviceParamID;
        where += " AND " + ColName.DS_ConnectStatus + " = " + (obj.ConnectStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainKeypadLockStatus + " = " + (obj.MainKeypadLockStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainDoorRelayStatus + " = " + (obj.MainDoorRelayStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainAlarmRelayStatus + " = " + (obj.MainAlarmRelayStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainArmingStatus + " = " + (obj.MainArmingStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainAlarmActiveStatus + " = " + (obj.MainAlarmActiveStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainReservedStatus + " = " + (obj.MainReservedStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainEgressStatus + " = " + (obj.MainEgressStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainForceOpenAlarmStatus + " = " + (obj.MainForceOpenAlarmStatus ? 1 : 0);
        where += " AND " + ColName.DS_MainDoorSensorStatus + " = " + (obj.MainDoorSensorStatus ? 1 : 0);
        where += " AND " + ColName.DS_DI01 + " = " + (obj.DI01 ? 1 : 0);
        where += " AND " + ColName.DS_DI02 + " = " + (obj.DI02 ? 1 : 0);
        where += " AND " + ColName.DS_DI03 + " = " + (obj.DI03 ? 1 : 0);
        where += " AND " + ColName.DS_DI04 + " = " + (obj.DI04 ? 1 : 0);
        where += " AND " + ColName.DS_DI05 + " = " + (obj.DI05 ? 1 : 0);
        where += " AND " + ColName.DS_DI06 + " = " + (obj.DI06 ? 1 : 0);
        where += " AND " + ColName.DS_DI07 + " = " + (obj.DI07 ? 1 : 0);
        SQLiteDatabase db = null;
        try {
            db = getWriteDB();
            ContentValues values = new ContentValues();
            values.put(ColName.DS_DataStatus, DataStatusMark.NONE);
            db.update(DeviceStatusTName, values, where, null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }

        return true;
    }


    /**/
    public boolean isTableExists(String tableName) {
        SQLiteDatabase db = getReadDB();
        Cursor cursor = db.rawQuery(
                "select DISTINCT tbl_name from sqlite_master where tbl_name = '"
                        + tableName + "'", null);
        if (cursor != null) {
            if (cursor.getCount() > 0) {
                cursor.close();
                closeDatabase(db);
                return true;
            }
        }
        cursor.close();
        closeDatabase(db);
        return false;
    }

    public boolean isTableColNameExists(String tableName, String col) {
        SQLiteDatabase db = null;
        GCursor c = null;
        try {
            db = getReadDB();
            c = new GCursor(db.rawQuery(
                    "select sql from sqlite_master where type = 'table' and name = '"
                            + tableName + "' AND sql like '%" + col + "%'",
                    null));
            if (c != null) {
                if (c.getCount() > 0) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                }
            }
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return false;
    }

    public synchronized boolean alterTableColName(String tableName, String col, String col_type) {
        SQLiteDatabase db = null;
        try {
            String sql = "ALTER TABLE '" + tableName + "' ADD '" + col + "' "
                    + col_type;
            db = getWriteDB();
            db.execSQL(sql);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                closeDatabase(db);
                db = null;
            }
        }
        return true;
    }

    /*******/
    public void deleteTable(String tbname) {
        SQLiteDatabase db = getWriteDB();
        Log.d("", tbname + " 刪除");
        db.execSQL("DROP TABLE IF EXISTS " + tbname);
        closeDatabase(db);
    }

}
