package sonas.griever.shopee.sql;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

	public String[] sqlCreateTable;
	private InitDBListener initDBListener;

	public DBHelper(Context context, String name, CursorFactory factory,
			int version, InitDBListener listener, String... sql_create) {
		super(context, name, factory, version);
		// TODO Auto-generated constructor stub
		initDBListener = listener;
		sqlCreateTable = sql_create;
	}

	@Override
	public void onCreate(SQLiteDatabase db) {
		// TODO Auto-generated method stub
		if (sqlCreateTable != null) {
			for (String sql : sqlCreateTable) {
				db.execSQL(sql);
			}
		}

		if (initDBListener != null) {
			initDBListener.onInitDB(db);
		}
	}

	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
		// TODO Auto-generated method stub
	}

	interface InitDBListener {
		public void onInitDB(SQLiteDatabase db);
	}
}
