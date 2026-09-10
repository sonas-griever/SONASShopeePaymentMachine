package sonas.griever.shopee.sql;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.ac.obj.ACShowList;
import sonas.griever.shopee.sys.GCursor;
import sonas.griever.shopee.sys.MyPath;

public class ACDB {

	public static final String ACGroupParamTName = "SONAS_XSA";
	public static final String ACShowListTName = "SONAS_XSB";

	private String DB_FILE = MyPath.RootPath + "/ac.db";
	// private String DB_FILE = "dstv.db";

	private Context context;

	private String[] createTable = {};

	public void init() {
		if (!isTableExists(ACShowListTName)) {
			CreateACShowListTable();
		}
	}

	public interface ColName {
		/** ACShowListTName */
		public final String XSB_ID = "XSB01";
		public final String XSB_ACGroupParamID = "XSB02";
		public final String XSB_Name = "XSB03";
		public final String XSB_Type = "XSB04";
		public final String XSB_Sec = "XSB05";
		public final String XSB_FileName = "XSB06";
		public final String XSB_Priority = "XSB07";
		public final String XSB_CreateDT = "XSB001";
		public final String XSB_LastEditDT = "XSB002";
		public final String XSB_IsDelete = "XSB003";
	}

	public ACDB(Context context) {
		this.context = context;
	}

	private SQLiteDatabase getWriteDB() {
		DBHelper QRCodeDBHP = new DBHelper(context, DB_FILE, null, 1, null,
				createTable);
		return QRCodeDBHP.getWritableDatabase();
	}

	private SQLiteDatabase getReadDB() {
		DBHelper dbhp = new DBHelper(context, DB_FILE, null, 1, null,
				createTable);
		return dbhp.getReadableDatabase();
	}

	private void closeDatabase(SQLiteDatabase db) {
		try {
			db.close();
		} catch (Exception e) {
		}
	}

	/***************************** Param *******************************/
	/* ---------------------------ACShowListTName----------------------------- */
	public static final String ACShowListSQL = "CREATE TABLE "
			+ ACShowListTName + "( " + ColName.XSB_ID
			+ " INTEGER PRIMARY KEY NOT NULL," + ColName.XSB_ACGroupParamID
			+ " INTEGER NOT NULL," + ColName.XSB_Name + " VARCHAR(50),"
			+ ColName.XSB_Type + " TINYINT NOT NULL," + ColName.XSB_Sec
			+ " INTEGER NOT NULL," + ColName.XSB_FileName
			+ " VARCHAR(255) NOT NULL," + ColName.XSB_Priority
			+ " TINYINT NOT NULL," + ColName.XSB_CreateDT
			+ " DATETIME NOT NULL," + ColName.XSB_LastEditDT
			+ " DATETIME NOT NULL," + ColName.XSB_IsDelete
			+ " TINYINT NOT NULL" + ")";

	public boolean CreateACShowListTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(ACShowListSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(ACShowList obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.XSB_ID, obj.ID);
		values.put(ColName.XSB_ACGroupParamID, obj.ACGroupParamID);
		values.put(ColName.XSB_Name, obj.Name);
		values.put(ColName.XSB_Type, obj.Type);
		values.put(ColName.XSB_Sec, obj.Sec);
		values.put(ColName.XSB_FileName, obj.FileName);
		values.put(ColName.XSB_Priority, obj.Priority);
		values.put(ColName.XSB_CreateDT, obj.CreateDT);
		values.put(ColName.XSB_LastEditDT, obj.LastEditDT);
		values.put(ColName.XSB_IsDelete, obj.isDelete ? 1 : 0);
		return values;
	}

	private ACShowList convACShowList(GCursor c) {
		ACShowList obj = new ACShowList();
		try {
			obj.ID = c.getInt(ColName.XSB_ID);
			obj.ACGroupParamID = c.getInt(ColName.XSB_ACGroupParamID);
			obj.Name = c.getString(ColName.XSB_Name);
			obj.Type = c.getInt(ColName.XSB_Type);
			obj.Sec = c.getInt(ColName.XSB_Sec);
			obj.FileName = c.getString(ColName.XSB_FileName);
			obj.Priority = c.getInt(ColName.XSB_Priority);
			obj.CreateDT = c.getString(ColName.XSB_CreateDT);
			obj.LastEditDT = c.getString(ColName.XSB_LastEditDT);
			obj.isDelete = c.getInt(ColName.XSB_IsDelete) == 1;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceACShowList(List<ACShowList> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (ACShowList obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(ACShowListTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<ACShowList> getAllACShowList() {
		List<ACShowList> list = new ArrayList<ACShowList>();
		SQLiteDatabase db = getReadDB();
		GCursor c = new GCursor(db.query(ACShowListTName, null, null, null,
				null, null, null));
		if (c.moveToFirst()) {
			do {
				ACShowList obj = convACShowList(c);
				if (obj != null) {
					list.add(obj);
				}
			} while (c.moveToNext());
		}
		c.close();
		closeDatabase(db);
		return list;
	}

	public List<ACShowList> getAllACShowListByGroup(int id) {
		List<ACShowList> list = new ArrayList<ACShowList>();
		SQLiteDatabase db = getReadDB();
		GCursor c = new GCursor(db.query(ACShowListTName, null,
				ColName.XSB_ACGroupParamID + " = " + id + " AND "
						+ ColName.XSB_IsDelete + " = 0", null, null, null,
				ColName.XSB_Priority + " ASC"));
		if (c.moveToFirst()) {
			do {
				ACShowList obj = convACShowList(c);
				if (obj != null) {
					list.add(obj);
				}
			} while (c.moveToNext());
		}
		c.close();
		closeDatabase(db);
		return list;
	}

	/*******/
	private void deleteTable(String tbname) {
		SQLiteDatabase db = getWriteDB();
		Log.d("", tbname + " 刪除");
		db.execSQL("DROP TABLE IF EXISTS " + tbname);
		closeDatabase(db);
	}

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

}
