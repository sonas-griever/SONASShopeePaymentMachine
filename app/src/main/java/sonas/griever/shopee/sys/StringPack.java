package sonas.griever.shopee.sys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.obj.param.KioskCustomLanguage;

public class StringPack {

    public List<KioskCustomLanguage> ExtraLanguageList = new ArrayList<KioskCustomLanguage>();
    public List<Integer> PriorityList = new ArrayList<Integer>();

    public HashMap<String, String> dataHM = new HashMap<String, String>();

    public static String getString(HashMap<String, String> hm, String s_name,
                                   List<KioskCustomLanguage> list) {
        String key = null;
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_CN:
                key = s_name + "_cn";
                break;
            case ICheckApplication.LANGUAGE_ZH:
                key = s_name + "_zh";
                break;
            case ICheckApplication.LANGUAGE_JP:
                key = s_name + "_jp";
                break;
            case ICheckApplication.LANGUAGE_KR:
                key = s_name + "_kr";
                break;
            default:
                if (ICheckApplication.NowLanguage > 4) {
                    try {
                        key = s_name + "_"
                                + list.get(ICheckApplication.NowLanguage - 5).Lang;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    key = s_name + "_en";
                }
                break;
        }

        if (hm.containsKey(key)) {
            return hm.get(key);
        }
        return null;
    }

    public String getString(String s_name) {
        return getString(dataHM, s_name, ExtraLanguageList);
    }

}
