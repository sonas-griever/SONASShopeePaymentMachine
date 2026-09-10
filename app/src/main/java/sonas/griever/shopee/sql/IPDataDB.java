package sonas.griever.shopee.sql;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.sql.DBHelper.InitDBListener;
import sonas.griever.shopee.sys.GCursor;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.SysParam;

public class IPDataDB {

	public static final byte[] lock = new byte[0];

	public static final String SysParamTName = "SONAS_XAO";

	private String DB_FILE = MyPath.WebIPDBPath + "/dstv.sa";

	private Context context;

	private String[] createTable = {};

	public interface ColName {
		/** SysParamTName */
		public final String XAO_ID = "XAO02";
		public final String XAO_iValue1 = "XAO03";
		public final String XAO_sValue1 = "XAO04";
	}

	/*****/
	public IPDataDB(Context context) {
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
		if (!isTableExists(SysParamTName)) {
			CreateSysParamTable();
			SysParam sp = null;
			sp = new SysParam(SysParam.SYS_PARAM_NET_MODEL);
			sp.iValue1 = ICheckApplication.NetStaticIP;
			replaceSysParam(sp);
			sp = new SysParam(SysParam.SYS_PARAM_STATIC_IP);
			sp.sValue1 = "192.168.1.150";
			replaceSysParam(sp);
			sp = new SysParam(SysParam.SYS_PARAM_SUBNET_MASK);
			sp.sValue1 = "255.255.255.0";
			replaceSysParam(sp);
			sp = new SysParam(SysParam.SYS_PARAM_GATWAY);
			sp.sValue1 = "192.168.1.1";
			replaceSysParam(sp);
			sp = new SysParam(SysParam.SYS_PARAM_ACCOUNT);
			sp.sValue1 = "admin";
			replaceSysParam(sp);
			sp = new SysParam(SysParam.SYS_PARAM_PASSWORD);
			sp.sValue1 = "admin";
			replaceSysParam(sp);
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

	/* ---------------------------SysParamTName----------------------------- */
	private static final String SysParamSQL = "CREATE TABLE " + SysParamTName
			+ "( " + ColName.XAO_ID + " INTEGER PRIMARY KEY NOT NULL,"
			+ ColName.XAO_iValue1 + " INTEGER," + ColName.XAO_sValue1
			+ " VARCHAR(20)" + ")";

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

	public synchronized boolean replaceSysParam(SysParam obj) {
		SQLiteDatabase db = getWriteDB();
		ContentValues values = getContentValues(obj);
		db.replace(SysParamTName, null, values);
		closeDatabase(db);
		return true;
	}

	public synchronized boolean updateMachineCode(String code) {
		SQLiteDatabase db = getWriteDB();
		ContentValues values = new ContentValues();
		values.put(ColName.XAO_sValue1, code);
		db.update(SysParamTName, values, ColName.XAO_ID + " = 1", null);
		closeDatabase(db);
		return true;
	}

	public List<SysParam> getAllSysParam(String where) {
		List<SysParam> list = new ArrayList<SysParam>();
		SQLiteDatabase db = getReadDB();
		GCursor c = new GCursor(db.query(SysParamTName, null, where, null,
				null, null, null));
		if (c.moveToFirst()) {
			do {
				SysParam obj = convSysParam(c);
				if (obj != null) {
					list.add(obj);
				}
			} while (c.moveToNext());
		}
		c.close();
		closeDatabase(db);
		return list;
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

	/*******/
	public void deleteTable(String tbname) {
		SQLiteDatabase db = getWriteDB();
		Log.d("", tbname + " 刪除");
		db.execSQL("DROP TABLE IF EXISTS " + tbname);
		closeDatabase(db);
	}
}
