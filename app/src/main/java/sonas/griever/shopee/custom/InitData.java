package sonas.griever.shopee.custom;

public class InitData {

	public static String addWhere(String where, String sql) {
		if (!where.isEmpty()) {
			where += " AND ";
		}
		where += sql;
		return where;
	}

	public static boolean isChange(Object obj1, Object obj2) {

		if ((obj1 == null && obj2 != null) || (obj1 != null && obj2 == null)) {
			return true;
		}

		if (obj1 == null && obj2 == null) {
			return false;
		}

		if (obj1 instanceof Integer) {
			return ((int) (Integer) obj1 != (int) (Integer) obj2);
		} else if (obj1 instanceof String) {
			return !obj1.equals(obj2);
		} else {
			return false;
		}
	}
}
