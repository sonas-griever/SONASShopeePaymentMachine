package sonas.griever.shopee.sys;

import java.util.HashMap;

import sonas.griever.shopee.obj.IconParam;


public class IconPack {

//	public List<IconParam> IconParamList = new ArrayList<IconParam>();

    public HashMap<String, IconParam> dataHM = new HashMap<String, IconParam>();

    public static IconParam getIconParam(HashMap<String, IconParam> hm, String s_name) {
        String key = s_name;
//		switch (ICheckApplication.NowLanguage) {
//		case ICheckApplication.LANGUAGE_CN:
//			key = s_name + "_cn";
//			break;
//		case ICheckApplication.LANGUAGE_ZH:
//			key = s_name + "_zh";
//			break;
//		case ICheckApplication.LANGUAGE_JP:
//			key = s_name + "_jp";
//			break;
//		case ICheckApplication.LANGUAGE_KR:
//			key = s_name + "_kr";
//			break;
//		default:
//			if (ICheckApplication.NowLanguage > 4) {
//				try {
//					key = s_name + "_"
//							+ list.get(ICheckApplication.NowLanguage - 5).Lang;
//				} catch (Exception e) {
//					e.printStackTrace();
//				}
//			} else {
//				key = s_name + "_en";
//			}
//			break;
//		}

        if (hm.containsKey(key)) {
            return hm.get(key);
        }

        return new IconParam(key, IconParam.getDefWidth(key), IconParam.getDefHeight(key));
    }

    public IconParam getIconParam(String s_name) {
        return getIconParam(dataHM, s_name);
    }

}
