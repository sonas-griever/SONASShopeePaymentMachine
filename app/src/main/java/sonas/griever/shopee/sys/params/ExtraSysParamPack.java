package sonas.griever.shopee.sys.params;

import java.util.HashMap;

public class ExtraSysParamPack {

	public static final String EnableLanguageCN = "lang_cn";
	public static final String EnableLanguageKR = "lang_kr";
	public static final String EnableLanguageJP = "lang_jp";
	public static final String PrintSONASBuild = "print_sonas_build";
	public static final String PrintTitleSize = "print_title_size";
	public static final String FaceDetectLive = "face_detect_live";
	public static final String UseExtraKCSYSHttpsUrl = "use_extra_kcsys_https_url";
	public static final String UseExtraKCSYSUrl = "use_extra_kcsys_url";
	public static final String ExtraKCSYSUrl = "extra_kcsys_url";
	public static final String UseExtraWIHttpsUrl = "use_extra_wi_https_url";
	public static final String UseExtraWIUrl = "use_extra_wi_url";
	public static final String ExtraWIUrl = "extra_wi_url";
	public static final String WILoadingDelayDismissSec = "wi_loading_delay_dismiss_sec";
	public static final String WaitAnimPack = "wait_anim_pack";
	public static final String ScreenOrientation = "screen_orientation";

	public HashMap<String, String> dataHM = new HashMap<String, String>();

	public void clear(){
		dataHM.clear();
	}

	public int getIntExtraSysParam(int key, int def_v) {
		return getIntExtraSysParam(String.valueOf(key), def_v);
	}

	public int getIntExtraSysParam(String key, int def_v) {
		try {
			return Integer .parseInt(getExtraSysParam(key, String.valueOf(def_v)));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return def_v;
	}

	public boolean getBoolExtraSysParam(int key, boolean def_v) {
		return getBoolExtraSysParam(String.valueOf(key), def_v);
	}

	public boolean getBoolExtraSysParam(String key, boolean def_v) {
		try {
			return Boolean.parseBoolean(getExtraSysParam(key,
					String.valueOf(def_v)));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return def_v;
	}

	public String getExtraSysParam(int key, String def_v) {
		return getExtraSysParam(String.valueOf(key), def_v);
	}

	public String getExtraSysParam(String key, String def_v) {
		if (dataHM.containsKey(key)) {
			return dataHM.get(key);
		}
		return def_v;
	}

}
