package sonas.griever.shopee.sql;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.shopee.obj.param.ActionParam;
import sonas.griever.shopee.sql.DBHelper.InitDBListener;
import sonas.griever.shopee.sys.GCursor;
import sonas.griever.shopee.sys.MyPath;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class ActionDB {

	public static final byte[] lock = new byte[0];

	public static final String ActionParamTName = "SONAS_XXX";

	private String DB_FILE = MyPath.RootPath + "/action.sa";

	private Context context;

	private String[] createTable = {};

	public interface ColName {

		/** ActionParamTName */
		public final String XXX_ID = "XXX01";
		public final String XXX_Action = "XXX02";
		public final String XXX_ReaderParamID = "XXX03";
		public final String XXX_Value01 = "XXX04";
		public final String XXX_Value02 = "XXX05";
		public final String XXX_Value03 = "XXX06";
		public final String XXX_Value04 = "XXX07";
	}

	/*****/
	public ActionDB(Context context) {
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
		if (!isTableExists(ActionParamTName)) {
			CreateActionParamTable();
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

	/* ---------------------------ActionParamTName----------------------------- */
	private static final String ActionParamSQL = "CREATE TABLE "
			+ ActionParamTName + "( " + ColName.XXX_ID
			+ " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
			+ ColName.XXX_Action + " INTEGER NOT NULL,"
			+ ColName.XXX_ReaderParamID + " INTEGER NOT NULL,"
			+ ColName.XXX_Value01 + " INTEGER NOT NULL," + ColName.XXX_Value02
			+ " INTEGER NOT NULL," + ColName.XXX_Value03 + " INTEGER NOT NULL,"
			+ ColName.XXX_Value04 + " INTEGER NOT NULL" + ")";

	public boolean CreateActionParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(ActionParamSQL);
		closeDatabase(db);
		return true;
	}

	private ActionParam convActionParam(GCursor c) {
		ActionParam obj = new ActionParam();
		try {
			obj.ID = c.getInt(ColName.XXX_ID);
			obj.ReaderParamID = c.getInt(ColName.XXX_ReaderParamID);
			obj.Action = c.getInt(ColName.XXX_Action);
			obj.Value01 = c.getInt(ColName.XXX_Value01);
			obj.Value02 = c.getInt(ColName.XXX_Value02);
			obj.Value03 = c.getInt(ColName.XXX_Value03);
			obj.Value04 = c.getInt(ColName.XXX_Value04);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	private ContentValues getContentValues(ActionParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.XXX_ReaderParamID, obj.ReaderParamID);
		values.put(ColName.XXX_Action, obj.Action);
		values.put(ColName.XXX_Value01, obj.Value01);
		values.put(ColName.XXX_Value02, obj.Value02);
		values.put(ColName.XXX_Value03, obj.Value03);
		values.put(ColName.XXX_Value04, obj.Value04);
		return values;
	}

	public List<ActionParam> getAllActionParam() {
		List<ActionParam> list = new ArrayList<ActionParam>();
		SQLiteDatabase db = getReadDB();
		GCursor c = new GCursor(db.query(ActionParamTName, null, null, null,
				null, null, null));
		if (c.moveToFirst()) {
			do {
				ActionParam obj = convActionParam(c);
				if (obj != null) {
					list.add(obj);
				}
			} while (c.moveToNext());
		}
		c.close();
		closeDatabase(db);
		return list;
	}

	public synchronized boolean insertActionParam(ActionParam obj) {
		SQLiteDatabase db = getWriteDB();
		ContentValues values = getContentValues(obj);
		db.insert(ActionParamTName, null, values);
		closeDatabase(db);
		return true;
	}

	public boolean isActionExist(ActionParam obj) {
		String where = ColName.XXX_ReaderParamID + " = " + obj.ReaderParamID
				+ " AND " + ColName.XXX_Action + " = " + obj.Action + " AND "
				+ ColName.XXX_Value01 + " = " + obj.Value01 + " AND "
				+ ColName.XXX_Value02 + " = " + obj.Value02 + " AND "
				+ ColName.XXX_Value03 + " = " + obj.Value03 + " AND "
				+ ColName.XXX_Value04 + " = " + obj.Value04 + "";
		return isActionExist(where);
	}

	public boolean isActionExist(String where) {
		boolean exist = true;
		where += " LIMIT 1";
		SQLiteDatabase db = getReadDB();
		GCursor c = new GCursor(db.query(ActionParamTName, null, where, null,
				null, null, null));
		exist = c.moveToFirst();
		c.close();
		closeDatabase(db);
		return exist;
	}

	public synchronized boolean clearAction() {
		SQLiteDatabase db = getWriteDB();
		db.delete(ActionParamTName, null, null);
		closeDatabase(db);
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

	/*******/
	public void deleteTable(String tbname) {
		SQLiteDatabase db = getWriteDB();
		Log.d("", tbname + " 刪除");
		db.execSQL("DROP TABLE IF EXISTS " + tbname);
		closeDatabase(db);
	}
}
