package sonas.griever.shopee.sys;

import android.database.Cursor;

public class GCursor {

	public Cursor c;

	public boolean isNull(String col_name) {
		return c.isNull(c.getColumnIndex(col_name));
	}

	public GCursor(Cursor c) {
		this.c = c;
	}
	
	public int getCount() {
		return c.getCount();
	}

	public int getInt(String col_name) {
		return c.getInt(c.getColumnIndex(col_name));
	}

	public Integer getInteger(String col_name) {
		if (isNull(col_name))
			return null;
		return c.getInt(c.getColumnIndex(col_name));
	}

	public long getLong(String col_name) {
		return c.getLong(c.getColumnIndex(col_name));
	}

	public String getString(String col_name) {
		return c.getString(c.getColumnIndex(col_name));
	}

	public Double getDouble(String col_name) {
		return c.getDouble(c.getColumnIndex(col_name));
	}

	public boolean getBool(String col_name) {
		return c.getInt(c.getColumnIndex(col_name)) == 1;
	}

	public boolean moveToFirst() {
		return c.moveToFirst();
	}

	public boolean moveToNext() {
		return c.moveToNext();
	}

	public void close() {
		c.close();
	}

}
