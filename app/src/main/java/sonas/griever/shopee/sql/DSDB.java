package sonas.griever.shopee.sql;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.ds.obj.BlockParam;
import sonas.griever.ds.obj.DClockParam;
import sonas.griever.ds.obj.FrameParam;
import sonas.griever.ds.obj.GroupParam;
import sonas.griever.ds.obj.ImageParam;
import sonas.griever.ds.obj.ImageSlideList;
import sonas.griever.ds.obj.PPTParam;
import sonas.griever.ds.obj.PPTSlideList;
import sonas.griever.ds.obj.TextParam;
import sonas.griever.ds.obj.TextSlideList;
import sonas.griever.ds.obj.VideoParam;
import sonas.griever.ds.obj.VideoSlideList;
import sonas.griever.shopee.sys.MyPath;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class DSDB {

	public static final String FrameParamTName = "frame_param";
	public static final String BlockParamTName = "block_param";

	public static final String VideoParamTName = "video_param";
	public static final String ImageParamTName = "image_param";
	public static final String TextParamTName = "text_param";
	public static final String DClockParamTName = "dclock_param";
	public static final String PPTParamTName = "ppt_param";

	public static final String VideoGroupTName = "video_group";
	public static final String ImageGroupTName = "image_group";
	public static final String TextGroupTName = "text_group";
	public static final String PPTGroupTName = "ppt_group";

	public static final String VideoSlideListTName = "video_slide_list";
	public static final String ImageSlideListTName = "image_slide_list";
	public static final String TextSlideListTName = "text_slide_list";
	public static final String PPTSlideListTName = "ppt_slide_list";

	private String DB_FILE = MyPath.RootPath + "/dstv.db";
	// private String DB_FILE = "dstv.db";

	private Context context;

	private String[] createTable = {};

	public void init() {

		if (!isTableExists(FrameParamTName)) {
			CreateFrameParamTable();
		}
		if (!isTableExists(BlockParamTName)) {
			CreateBlockParamTable();
		}

		if (!isTableExists(VideoParamTName)) {
			CreateVideoParamTable();
		}
		if (!isTableExists(ImageParamTName)) {
			CreateImageParamTable();
		}
		if (!isTableExists(TextParamTName)) {
			CreateTextParamTable();
		}
		if (!isTableExists(DClockParamTName)) {
			CreateDClockParamTable();
		}
		if (!isTableExists(PPTParamTName)) {
			CreatePPTParamTable();
		}

		if (!isTableExists(VideoGroupTName)) {
			CreateVideoGroupTable();
		}
		if (!isTableExists(ImageGroupTName)) {
			CreateImageGroupTable();
		}
		if (!isTableExists(TextGroupTName)) {
			CreateTextGroupTable();
		}
		if (!isTableExists(PPTGroupTName)) {
			CreatePPTGroupTable();
		}

		if (!isTableExists(VideoSlideListTName)) {
			CreateVideoSlideListTable();
		}
		if (!isTableExists(ImageSlideListTName)) {
			CreateImageSlideListTable();
		}
		if (!isTableExists(TextSlideListTName)) {
			CreateTextSlideListTable();
		}
		if (!isTableExists(PPTSlideListTName)) {
			CreatePPTSlideListTable();
		}
	}

	public interface ColName {
		/** FrameParamTName */
		public final String ID = "id";
		public final String Name = "name";
		public final String Orientation = "orientation";

		/** BlockParamTName */
		// public final String ID = "id";
		// public final String Name = "name";
		public final String FrameID = "frame_id";
		public final String Link = "link";
		// public final String Orientation = "orientation";
		public final String Type = "type";
		public final String Weight = "weight";
		public final String GroupID = "group_id";

		/** VideoParamTName */
		// public final String ID = "id";
		// public final String Name = "name";
		public final String FileName = "file_name";
		public final String FilePath = "file_path";

		/** ImageParamTName */
		// public final String ID = "id";
		// public final String Name = "name";
		// public final String FileName = "filename";

		/** TextParamTName */
		// public final String ID = "id";
		// public final String Name = "name";
		public final String ShowText = "show_text";
		// public final String Type = "type";
		public final String FontColor = "font_color";
		public final String FontSize = "font_size";
		public final String BGColor = "bg_color";
		public final String FontAlpha = "font_alpha";
		public final String BGAlpha = "bg_alpha";
		public final String FontStyle = "font_style";
		public final String Speed = "speed";

		/** GroupTName */
		// public final String ID = "id";
		// public final String Name = "name";
		public final String isSlide = "is_slide";

		/** VideoSlideListTName */
		// public final String ID = "id";
		// public final String GroupID = "group_id";
		public final String VideoID = "video_id";
		public final String Sec = "sec";
		public final String Priority = "priority";

		/** ImageSlideListTName */
		// public final String ID = "id";
		// public final String GroupID = "group_id";
		public final String ImageID = "image_id";
		// public final String Sec = "sec";
		// public final String Priority = "priority";

		/** TextSlideListTName */
		// public final String ID = "id";
		// public final String GroupID = "group_id";
		public final String TextID = "text_id";
		// public final String Sec = "sec";
		// public final String Priority = "priority";

		/** PPTSlideListTName */
		// public final String ID = "id";
		// public final String GroupID = "group_id";
		public final String PPTID = "ppt_id";
		// public final String Sec = "sec";
		// public final String Priority = "priority";

	}

	public DSDB(Context context) {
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
	/* ---------------------------FrameParamTName----------------------------- */
	public static final String FrameParamSQL = "CREATE TABLE "
			+ FrameParamTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.Name + " VARCHAR(255)," + ColName.Orientation
			+ " Integer default 0" + ")";

	public boolean CreateFrameParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(FrameParamSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(FrameParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.Orientation, obj.Orientation);
		return values;
	}

	private FrameParam convFrameParam(Cursor c) {
		FrameParam obj = new FrameParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.Orientation = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceFrameParam(List<FrameParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (FrameParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(FrameParamTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public FrameParam getFrameParamByID(int fid) {
		FrameParam obj = null;
		String where = ColName.ID + " = " + fid + " LIMIT 1";
		SQLiteDatabase db = getReadDB();
		Cursor c = db.query(FrameParamTName, null, where, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return obj;
		}
		obj = convFrameParam(c);
		c.close();
		closeDatabase(db);
		return obj;
	}

	public List<FrameParam> getAllFrameParam() {

		List<FrameParam> list = new ArrayList<FrameParam>();

		SQLiteDatabase db = getReadDB();
		Cursor c = db
				.query(FrameParamTName, null, null, null, null, null, null);

		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			FrameParam obj = convFrameParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public boolean deleteFrameNotIn(List<FrameParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					FrameParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(FrameParamTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------BlockParamTName----------------------------- */
	public static final String BlockParamSQL = "CREATE TABLE "
			+ BlockParamTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.Name + " VARCHAR(255)," + ColName.Link + " Integer,"
			+ ColName.FrameID + " Integer," + ColName.Orientation
			+ " Integer default 0," + ColName.Type + " Integer,"
			+ ColName.GroupID + " Integer," + ColName.Weight
			+ " Integer default 1," + ColName.BGColor + " Integer,"
			+ ColName.BGAlpha + " Integer" + ")";

	public boolean CreateBlockParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(BlockParamSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(BlockParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.FrameID, obj.FrameID);
		values.put(ColName.Link, obj.Link);
		values.put(ColName.Orientation, obj.Orientation);
		values.put(ColName.Type, obj.Type);
		values.put(ColName.Weight, obj.Weight);
		values.put(ColName.GroupID, obj.GroupID);
		values.put(ColName.BGColor, obj.BGColor);
		values.put(ColName.BGAlpha, obj.BGAlpha);
		return values;
	}

	private BlockParam convBlockParam(Cursor c) {
		BlockParam obj = new BlockParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.Link = c.getInt(offset++);
			obj.FrameID = c.getInt(offset++);
			obj.Orientation = c.getInt(offset++);
			obj.Type = c.getInt(offset++);
			obj.GroupID = c.getInt(offset++);
			obj.Weight = c.getInt(offset++);
			obj.BGColor = c.getInt(offset++);
			obj.BGAlpha = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceBlockParam(List<BlockParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (BlockParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(BlockParamTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<BlockParam> getAllBlockParam() {
		List<BlockParam> list = new ArrayList<BlockParam>();
		SQLiteDatabase db = getReadDB();
		Cursor c = db
				.query(BlockParamTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}
		do {
			BlockParam obj = convBlockParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());
		c.close();
		closeDatabase(db);
		return list;
	}

	public BlockParam getRootBlock(int fid) {
		BlockParam obj = null;
		String where = ColName.FrameID + " = " + fid + " AND " + ColName.Link
				+ " = 0 Limit 1";
		SQLiteDatabase db = getReadDB();
		Cursor c = db.query(BlockParamTName, null, where, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return obj;
		}
		obj = convBlockParam(c);
		c.close();
		closeDatabase(db);
		return obj;
	}

	public List<BlockParam> getLeafBlock(int fid, int link) {
		List<BlockParam> list = new ArrayList<BlockParam>();
		String where = ColName.FrameID + " = " + fid + " AND " + ColName.Link
				+ " = " + link;
		String orderBy = ColName.ID + " ASC";
		SQLiteDatabase db = getReadDB();
		Cursor c = db.query(BlockParamTName, null, where, null, null, null,
				orderBy);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}
		do {
			BlockParam obj = convBlockParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());
		c.close();
		closeDatabase(db);
		return list;
	}

	public boolean deleteBlockNotIn(List<BlockParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					BlockParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(BlockParamTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------VideoParamTName----------------------------- */
	public static final String VideoParamSQL = "CREATE TABLE "
			+ VideoParamTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.Name + " VARCHAR(255)," + ColName.FilePath
			+ " VARCHAR(255)," + ColName.FileName + " VARCHAR(255)" + ")";

	public boolean CreateVideoParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(VideoParamSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(VideoParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.FileName, obj.FileName);
		values.put(ColName.FilePath, obj.FilePath);
		return values;
	}

	private VideoParam convVideoParam(Cursor c) {
		VideoParam obj = new VideoParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.FilePath = c.getString(offset++);
			obj.FileName = c.getString(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceVideoParam(List<VideoParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (VideoParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(VideoParamTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public boolean isVideoExist(String fname) {
		boolean exist = false;
		SQLiteDatabase db = getReadDB();
		String where = ColName.FileName + " = '" + fname + "'";
		Cursor c = db.query(VideoParamTName, null, where, null, null, null,
				null);
		exist = c.moveToFirst();
		c.close();
		closeDatabase(db);
		return exist;
	}

	public List<VideoParam> getAllVideoParam() {

		List<VideoParam> list = new ArrayList<VideoParam>();

		SQLiteDatabase db = getReadDB();
		Cursor c = db
				.query(VideoParamTName, null, null, null, null, null, null);

		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			VideoParam obj = convVideoParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public boolean deleteVPNotIn(List<VideoParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					VideoParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(VideoParamTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------ImageParamTName----------------------------- */
	public static final String ImageParamSQL = "CREATE TABLE "
			+ ImageParamTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.Name + " VARCHAR(255)," + ColName.FilePath
			+ " VARCHAR(255)," + ColName.FileName + " VARCHAR(255)" + ")";

	public boolean CreateImageParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(ImageParamSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(ImageParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.FilePath, obj.FilePath);
		values.put(ColName.FileName, obj.FileName);
		return values;
	}

	private ImageParam convImageParam(Cursor c) {
		ImageParam obj = new ImageParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.FilePath = c.getString(offset++);
			obj.FileName = c.getString(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceImageParam(List<ImageParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (ImageParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(ImageParamTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public boolean isImageExist(String fname) {
		boolean exist = false;
		SQLiteDatabase db = getReadDB();
		String where = ColName.FileName + " = '" + fname + "'";
		Cursor c = db.query(ImageParamTName, null, where, null, null, null,
				null);
		exist = c.moveToFirst();
		c.close();
		closeDatabase(db);
		return exist;
	}

	public List<ImageParam> getAllImageParam() {

		List<ImageParam> list = new ArrayList<ImageParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db
				.query(ImageParamTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			ImageParam obj = convImageParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public boolean deleteIPNotIn(List<ImageParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					ImageParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(ImageParamTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------TextParamTName----------------------------- */
	public static final String TextParamSQL = "CREATE TABLE " + TextParamTName
			+ "( " + ColName.ID + " INTEGER PRIMARY KEY," + ColName.Name
			+ " VARCHAR(255)," + ColName.ShowText + " VARCHAR(255),"
			+ ColName.Type + " Integer," + ColName.FontColor + " Integer,"
			+ ColName.FontSize + " Integer," + ColName.BGColor + " Integer,"
			+ ColName.FontAlpha + " Integer," + ColName.BGAlpha + " Integer,"
			+ ColName.FontStyle + " Integer," + ColName.Speed + " Integer"
			+ ")";

	public boolean CreateTextParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(TextParamSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(TextParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.ShowText, obj.ShowText);
		values.put(ColName.Type, obj.Type);
		values.put(ColName.FontColor, obj.FontColor);
		values.put(ColName.FontSize, obj.FontSize);
		values.put(ColName.BGColor, obj.BGColor);
		values.put(ColName.FontAlpha, obj.FontAlpha);
		values.put(ColName.BGAlpha, obj.BGAlpha);
		values.put(ColName.FontStyle, obj.FontStyle);
		values.put(ColName.Speed, obj.Speed);
		return values;
	}

	private TextParam convTextParam(Cursor c) {
		TextParam obj = new TextParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.ShowText = c.getString(offset++);
			obj.Type = c.getInt(offset++);
			obj.FontColor = c.getInt(offset++);
			obj.FontSize = c.getInt(offset++);
			obj.BGColor = c.getInt(offset++);
			obj.FontAlpha = c.getInt(offset++);
			obj.BGAlpha = c.getInt(offset++);
			obj.FontStyle = c.getInt(offset++);
			obj.Speed = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceTextParam(List<TextParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (TextParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(TextParamTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<TextParam> getAllTextParam() {

		List<TextParam> list = new ArrayList<TextParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(TextParamTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			TextParam obj = convTextParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public boolean deleteTPNotIn(List<TextParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					TextParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(TextParamTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------DClockParamTName----------------------------- */
	public static final String DClockParamSQL = "CREATE TABLE "
			+ DClockParamTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.Name + " VARCHAR(255)," + ColName.FontColor + " Integer,"
			+ ColName.FontSize + " Integer," + ColName.FontAlpha + " Integer,"
			+ ColName.FontStyle + " Integer" + ")";

	public boolean CreateDClockParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(DClockParamSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(DClockParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.FontColor, obj.FontColor);
		values.put(ColName.FontSize, obj.FontSize);
		values.put(ColName.FontAlpha, obj.FontAlpha);
		values.put(ColName.FontStyle, obj.FontStyle);
		return values;
	}

	private DClockParam convDClockParam(Cursor c) {
		DClockParam obj = new DClockParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.FontColor = c.getInt(offset++);
			obj.FontSize = c.getInt(offset++);
			obj.FontAlpha = c.getInt(offset++);
			obj.FontStyle = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceDClockParam(List<DClockParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (DClockParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(DClockParamTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<DClockParam> getAllDClockParam() {

		List<DClockParam> list = new ArrayList<DClockParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(DClockParamTName, null, null, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			DClockParam obj = convDClockParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public DClockParam getDClockParamByID(int id) {
		DClockParam obj = null;
		String where = ColName.ID + " = " + id + " Limit 1";
		SQLiteDatabase db = getReadDB();
		Cursor c = db.query(DClockParamTName, null, where, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return obj;
		}
		obj = convDClockParam(c);
		c.close();
		closeDatabase(db);
		return obj;
	}

	public boolean deleteDCPNotIn(List<DClockParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					DClockParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(DClockParamTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------PPTParamTName----------------------------- */
	public static final String PPTParamSQL = "CREATE TABLE " + PPTParamTName
			+ "( " + ColName.ID + " INTEGER PRIMARY KEY," + ColName.Name
			+ " VARCHAR(255)," + ColName.FilePath + " VARCHAR(255),"
			+ ColName.FileName + " VARCHAR(255)" + ")";

	public boolean CreatePPTParamTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(PPTParamSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(PPTParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.FilePath, obj.FilePath);
		values.put(ColName.FileName, obj.FileName);
		return values;
	}

	private PPTParam convPPTParam(Cursor c) {
		PPTParam obj = new PPTParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.FilePath = c.getString(offset++);
			obj.FileName = c.getString(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replacePPTParam(List<PPTParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (PPTParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(PPTParamTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public boolean isPPTExist(String fname) {
		boolean exist = false;
		SQLiteDatabase db = getReadDB();
		String where = ColName.FileName + " = '" + fname + "'";
		Cursor c = db.query(PPTParamTName, null, where, null, null, null, null);
		exist = c.moveToFirst();
		c.close();
		closeDatabase(db);
		return exist;
	}

	public List<PPTParam> getAllPPTParam() {

		List<PPTParam> list = new ArrayList<PPTParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(PPTParamTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			PPTParam obj = convPPTParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public boolean deletePPTPNotIn(List<PPTParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					PPTParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(PPTParamTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/************************** Group ****************************/
	/* ---------------------------VideoGroupTName----------------------------- */
	public static final String VideoGroupSQL = "CREATE TABLE "
			+ VideoGroupTName + "( " + ColName.ID + " INTEGER PRIMARY KEY ,"
			+ ColName.Name + " VARCHAR(255)," + ColName.isSlide + " INTEGER"
			+ ")";

	public boolean CreateVideoGroupTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(VideoGroupSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(GroupParam obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.Name, obj.Name);
		values.put(ColName.isSlide, obj.isSlide);
		return values;
	}

	private GroupParam convGroupParam(Cursor c) {
		GroupParam obj = new GroupParam();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.Name = c.getString(offset++);
			obj.isSlide = c.getInt(offset++) == 1;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceVideoGroup(List<GroupParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (GroupParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(VideoGroupTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<GroupParam> getAllVideoGroup() {

		List<GroupParam> list = new ArrayList<GroupParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db
				.query(VideoGroupTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			GroupParam obj = convGroupParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public GroupParam getVideoGroupByID(int id) {
		GroupParam obj = null;
		String where = ColName.ID + " = " + id + " Limit 1";
		SQLiteDatabase db = getReadDB();
		Cursor c = db.query(VideoGroupTName, null, where, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return obj;
		}
		obj = convGroupParam(c);
		c.close();
		closeDatabase(db);
		return obj;
	}

	public boolean deleteVGNotIn(List<GroupParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					GroupParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(VideoGroupTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------ImageGroupTName----------------------------- */
	public static final String ImageGroupSQL = "CREATE TABLE "
			+ ImageGroupTName + "( " + ColName.ID + " INTEGER PRIMARY KEY ,"
			+ ColName.Name + " VARCHAR(255)," + ColName.isSlide + " INTEGER"
			+ ")";

	public boolean CreateImageGroupTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(ImageGroupSQL);
		closeDatabase(db);
		return true;
	}

	public boolean replaceImageGroup(List<GroupParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (GroupParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(ImageGroupTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<GroupParam> getAllImageGroup() {

		List<GroupParam> list = new ArrayList<GroupParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db
				.query(ImageGroupTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			GroupParam obj = convGroupParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public GroupParam getImageGroupByID(int id) {
		GroupParam obj = null;
		String where = ColName.ID + " = " + id + " Limit 1";
		SQLiteDatabase db = getReadDB();
		Cursor c = db.query(ImageGroupTName, null, where, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return obj;
		}
		obj = convGroupParam(c);
		c.close();
		closeDatabase(db);
		return obj;
	}

	public boolean deleteIGNotIn(List<GroupParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					GroupParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(ImageGroupTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------TextGroupTName----------------------------- */
	public static final String TextGroupSQL = "CREATE TABLE " + TextGroupTName
			+ "( " + ColName.ID + " INTEGER PRIMARY KEY ," + ColName.Name
			+ " VARCHAR(255)," + ColName.isSlide + " INTEGER" + ")";

	public boolean CreateTextGroupTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(TextGroupSQL);
		closeDatabase(db);
		return true;
	}

	public boolean replaceTextGroup(List<GroupParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (GroupParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(TextGroupTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<GroupParam> getAllTextGroup() {

		List<GroupParam> list = new ArrayList<GroupParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(TextGroupTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			GroupParam obj = convGroupParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public GroupParam getTextGroupByID(int id) {
		GroupParam obj = null;
		String where = ColName.ID + " = " + id + " Limit 1";
		SQLiteDatabase db = getReadDB();
		Cursor c = db
				.query(TextGroupTName, null, where, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return obj;
		}
		obj = convGroupParam(c);
		c.close();
		closeDatabase(db);
		return obj;
	}

	public boolean deleteTGNotIn(List<GroupParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					GroupParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(TextGroupTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* ---------------------------PPTGroupTName----------------------------- */
	public static final String PPTGroupSQL = "CREATE TABLE " + PPTGroupTName
			+ "( " + ColName.ID + " INTEGER PRIMARY KEY ," + ColName.Name
			+ " VARCHAR(255)," + ColName.isSlide + " INTEGER" + ")";

	public boolean CreatePPTGroupTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(PPTGroupSQL);
		closeDatabase(db);
		return true;
	}

	public boolean replacePPTGroup(List<GroupParam> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (GroupParam obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(PPTGroupTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<GroupParam> getAllPPTGroup() {

		List<GroupParam> list = new ArrayList<GroupParam>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(PPTGroupTName, null, null, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			GroupParam obj = convGroupParam(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public GroupParam getPPTGroupByID(int id) {
		GroupParam obj = null;
		String where = ColName.ID + " = " + id + " Limit 1";
		SQLiteDatabase db = getReadDB();
		Cursor c = db.query(PPTGroupTName, null, where, null, null, null, null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return obj;
		}
		obj = convGroupParam(c);
		c.close();
		closeDatabase(db);
		return obj;
	}

	public boolean deletePPTGNotIn(List<GroupParam> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					GroupParam obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(PPTGroupTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/******************************* List ****************************/
	/* -------------------------VideoSlideListTName--------------------------- */
	public static final String VideoSlideListSQL = "CREATE TABLE "
			+ VideoSlideListTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.GroupID + " INTEGER," + ColName.VideoID + " INTEGER,"
			+ ColName.Sec + " INTEGER," + ColName.Priority + " INTEGER" + ")";

	public boolean CreateVideoSlideListTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(VideoSlideListSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(VideoSlideList obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.GroupID, obj.GroupID);
		values.put(ColName.VideoID, obj.VideoID);
		values.put(ColName.Sec, obj.Sec);
		values.put(ColName.Priority, obj.Priority);
		return values;
	}

	private VideoSlideList convVideoSlideList(Cursor c) {
		VideoSlideList obj = new VideoSlideList();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.GroupID = c.getInt(offset++);
			obj.VideoID = c.getInt(offset++);
			obj.Sec = c.getInt(offset++);
			obj.Priority = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceVideoSlideList(List<VideoSlideList> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (VideoSlideList obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(VideoSlideListTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<VideoSlideList> getAllVideoSlideList() {

		List<VideoSlideList> list = new ArrayList<VideoSlideList>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(VideoSlideListTName, null, null, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			VideoSlideList obj = convVideoSlideList(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public List<VideoSlideList> getAllVideoSlideList(int group) {
		List<VideoSlideList> list = new ArrayList<VideoSlideList>();

		String sql = "SELECT " + "MT.id," + "group_id," + "video_id," + "sec,"
				+ "priority," + "file_name," + "name "
				+ "FROM video_slide_list as MT "
				+ "LEFT JOIN video_param as T_VP on MT.video_id = T_VP.ID";
		sql += " WHERE " + ColName.GroupID + " = " + group + " AND "
				+ ColName.FileName + " is not null order by "
				+ ColName.Priority + " ASC," + "MT.id ASC";

		SQLiteDatabase db = getReadDB();

		Cursor c = db.rawQuery(sql, null);

		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}
		do {
			VideoSlideList obj = convVideoSlideList(c);
			if (obj != null) {
				obj.VideoFileName = c.getString(5);
				list.add(obj);
			}
		} while (c.moveToNext());
		c.close();
		closeDatabase(db);
		return list;
	}

	public boolean deleteVSLNotIn(List<VideoSlideList> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					VideoSlideList obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(VideoSlideListTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* -------------------------ImageSlideListTName--------------------------- */
	public static final String ImageSlideListSQL = "CREATE TABLE "
			+ ImageSlideListTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.GroupID + " INTEGER," + ColName.ImageID + " INTEGER,"
			+ ColName.Sec + " INTEGER," + ColName.Priority + " INTEGER" + ")";

	public boolean CreateImageSlideListTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(ImageSlideListSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(ImageSlideList obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.GroupID, obj.GroupID);
		values.put(ColName.ImageID, obj.ImageID);
		values.put(ColName.Sec, obj.Sec);
		values.put(ColName.Priority, obj.Priority);
		return values;
	}

	private ImageSlideList convImageSlideList(Cursor c) {
		ImageSlideList obj = new ImageSlideList();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.GroupID = c.getInt(offset++);
			obj.ImageID = c.getInt(offset++);
			obj.Sec = c.getInt(offset++);
			obj.Priority = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceImageSlideList(List<ImageSlideList> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (ImageSlideList obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(ImageSlideListTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<ImageSlideList> getAllImageSlideList() {

		List<ImageSlideList> list = new ArrayList<ImageSlideList>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(ImageSlideListTName, null, null, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			ImageSlideList obj = convImageSlideList(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public List<ImageSlideList> getAllImageSlideList(int group) {
		List<ImageSlideList> list = new ArrayList<ImageSlideList>();

		String sql = "SELECT " + "MT.id," + "group_id," + "image_id," + "sec,"
				+ "priority," + "file_name," + "name "
				+ "FROM image_slide_list as MT "
				+ "LEFT JOIN image_param as T_IP on MT.image_id = T_IP.ID";
		sql += " WHERE " + ColName.GroupID + " = " + group + " AND "
				+ ColName.FileName + " is not null order by "
				+ ColName.Priority + " ASC," + "MT.id ASC";
		;

		SQLiteDatabase db = getReadDB();

		Cursor c = db.rawQuery(sql, null);

		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}
		do {
			ImageSlideList obj = convImageSlideList(c);
			if (obj != null) {
				obj.ImageFileName = c.getString(5);
				list.add(obj);
			}
		} while (c.moveToNext());
		c.close();
		closeDatabase(db);
		return list;
	}

	public boolean deleteISLNotIn(List<ImageSlideList> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					ImageSlideList obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(ImageSlideListTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* -------------------------TextSlideListTName--------------------------- */
	public static final String TextSlideListSQL = "CREATE TABLE "
			+ TextSlideListTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.GroupID + " INTEGER," + ColName.TextID + " INTEGER,"
			+ ColName.Sec + " INTEGER," + ColName.Priority + " INTEGER" + ")";

	public boolean CreateTextSlideListTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(TextSlideListSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(TextSlideList obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.GroupID, obj.GroupID);
		values.put(ColName.TextID, obj.TextID);
		values.put(ColName.Sec, obj.Sec);
		values.put(ColName.Priority, obj.Priority);
		return values;
	}

	private TextSlideList convTextSlideList(Cursor c) {
		TextSlideList obj = new TextSlideList();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.GroupID = c.getInt(offset++);
			obj.TextID = c.getInt(offset++);
			obj.Sec = c.getInt(offset++);
			obj.Priority = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replaceTextSlideList(List<TextSlideList> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (TextSlideList obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(TextSlideListTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<TextSlideList> getAllTextSlideList() {

		List<TextSlideList> list = new ArrayList<TextSlideList>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(TextSlideListTName, null, null, null, null, null,
				null);

		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			TextSlideList obj = convTextSlideList(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public List<TextSlideList> getAllTextSlideList(int group) {
		List<TextSlideList> list = new ArrayList<TextSlideList>();

		String sql = "SELECT MT.id," + "group_id," + "text_id," + "sec,"
				+ "priority," + "show_text," + "type," + "font_color,"
				+ "font_size," + "bg_color," + "font_alpha," + "bg_alpha,"
				+ "font_style," + "speed," + "name "
				+ "FROM text_slide_list as MT "
				+ "LEFT JOIN text_param as T_TP on MT.text_id = T_TP.ID";

		sql += " WHERE " + ColName.GroupID + " = " + group + " AND "
				+ ColName.Name + " is not null order by " + ColName.Priority
				+ " ASC," + "MT.id ASC";
		;

		SQLiteDatabase db = getReadDB();

		Cursor c = db.rawQuery(sql, null);

		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}
		do {
			TextSlideList obj = convTextSlideList(c);
			if (obj != null) {
				int offset = 5;
				obj.ShowText = c.getString(offset++);
				obj.TextType = c.getInt(offset++);
				obj.FontColor = c.getInt(offset++);
				obj.FontSize = c.getInt(offset++);
				obj.BGColor = c.getInt(offset++);
				obj.FontAlpha = c.getInt(offset++);
				obj.BGAlpha = c.getInt(offset++);
				obj.FontStyle = c.getInt(offset++);
				obj.Speed = c.getInt(offset++);
				list.add(obj);
			}
		} while (c.moveToNext());
		c.close();
		closeDatabase(db);
		return list;
	}

	public boolean deleteTSLNotIn(List<TextSlideList> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					TextSlideList obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(TextSlideListTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/* -------------------------PPTSlideListTName--------------------------- */
	public static final String PPTSlideListSQL = "CREATE TABLE "
			+ PPTSlideListTName + "( " + ColName.ID + " INTEGER PRIMARY KEY,"
			+ ColName.GroupID + " INTEGER," + ColName.PPTID + " INTEGER,"
			+ ColName.Sec + " INTEGER," + ColName.Priority + " INTEGER" + ")";

	public boolean CreatePPTSlideListTable() {
		SQLiteDatabase db = getWriteDB();
		db.execSQL(PPTSlideListSQL);
		closeDatabase(db);
		return true;
	}

	private ContentValues getContentValues(PPTSlideList obj) {
		ContentValues values = new ContentValues();
		values.put(ColName.ID, obj.ID);
		values.put(ColName.GroupID, obj.GroupID);
		values.put(ColName.PPTID, obj.PPTID);
		values.put(ColName.Sec, obj.Sec);
		values.put(ColName.Priority, obj.Priority);
		return values;
	}

	private PPTSlideList convPPTSlideList(Cursor c) {
		PPTSlideList obj = new PPTSlideList();
		int offset = 0;
		try {
			obj.ID = c.getInt(offset++);
			obj.GroupID = c.getInt(offset++);
			obj.PPTID = c.getInt(offset++);
			obj.Sec = c.getInt(offset++);
			obj.Priority = c.getInt(offset++);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}

	public boolean replacePPTSlideList(List<PPTSlideList> list) {
		SQLiteDatabase db = getWriteDB();
		db.beginTransaction();
		for (PPTSlideList obj : list) {
			ContentValues values = getContentValues(obj);
			db.replace(PPTSlideListTName, null, values);
		}
		db.setTransactionSuccessful();
		db.endTransaction();
		closeDatabase(db);
		return true;
	}

	public List<PPTSlideList> getAllPPTSlideList() {

		List<PPTSlideList> list = new ArrayList<PPTSlideList>();

		SQLiteDatabase db = getReadDB();

		Cursor c = db.query(PPTSlideListTName, null, null, null, null, null,
				null);
		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}

		do {
			PPTSlideList obj = convPPTSlideList(c);
			if (obj != null) {
				list.add(obj);
			}
		} while (c.moveToNext());

		c.close();
		closeDatabase(db);

		return list;
	}

	public List<PPTSlideList> getAllPPTSlideList(int group) {
		List<PPTSlideList> list = new ArrayList<PPTSlideList>();

		String sql = "SELECT " + "MT.id," + "group_id," + "ppt_id," + "sec,"
				+ "priority," + "file_name," + "name "
				+ "FROM ppt_slide_list as MT "
				+ "LEFT JOIN ppt_param as T_IP on MT.ppt_id = T_IP.ID";
		sql += " WHERE " + ColName.GroupID + " = " + group + " AND "
				+ ColName.FileName + " is not null order by "
				+ ColName.Priority + " ASC," + "MT.id ASC";

		SQLiteDatabase db = getReadDB();

		Cursor c = db.rawQuery(sql, null);

		if (!c.moveToFirst()) {
			c.close();
			closeDatabase(db);
			return list;
		}
		do {
			PPTSlideList obj = convPPTSlideList(c);
			if (obj != null) {
				obj.PPTName = c.getString(5);
				list.add(obj);
			}
		} while (c.moveToNext());
		c.close();
		closeDatabase(db);
		return list;
	}

	public boolean deletePPTSLNotIn(List<PPTSlideList> list) {
		try {
			String where;
			int size = list.size();
			if (size != 0) {
				where = ColName.ID + " NOT IN (";
				for (int i = 0; i < size; i++) {
					PPTSlideList obj = list.get(i);
					where += obj.ID;
					if (i != size - 1) {
						where += ",";
					}
				}
				where += ")";
			} else {
				where = null;
			}

			SQLiteDatabase db = getWriteDB();
			db.delete(PPTSlideListTName, where, null);
			closeDatabase(db);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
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
