package sonas.griever.shopee.sys.params;

import java.util.HashMap;

public class HotelPermissionPack {

	public HashMap<String, Boolean> dataHM = new HashMap<String, Boolean>();

	public boolean havePermission(int key) {
		return havePermission(key, true);
	}

	public boolean havePermission(int key, boolean def) {
		return havePermission(String.valueOf(key), def);
	}

	public boolean havePermission(String key) {
		return havePermission(key, true);
	}

	public boolean havePermission(String key, boolean def) {
		if (dataHM.containsKey(key)) {
			return dataHM.get(key);
		}
		// 預設回傳有權限
		return def;
	}

}
