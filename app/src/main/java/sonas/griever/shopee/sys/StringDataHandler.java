package sonas.griever.shopee.sys;

import org.json.JSONArray;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import sonas.griever.shopee.obj.param.KioskCustomLanguage;
import sonas.griever.xml.XmlReadListener;

public class StringDataHandler extends DefaultHandler {

    private XmlReadListener Listener;
    private StringPack obj;
    private boolean isStartAdd;

    public StringPack getData() {
        return obj;
    }

    public StringDataHandler(XmlReadListener listener) {
        Listener = listener;
        obj = new StringPack();
    }

    @Override
    public void startDocument() throws SAXException {

    }

    @Override
    public void endDocument() throws SAXException {
        if (Listener != null) {
            Listener.OnReadFinish(obj);
            Listener = null;
        }
        return;
    }

    @Override
    public void startElement(String uri, String localName, String qName,
                             Attributes attributes) throws SAXException {
        try {
//            System.out.println("localName:" + localName + "," + qName);
            if (localName.equals("language")) {
                KioskCustomLanguage t_obj = parseKioskCustomLanguage(attributes);
                if (t_obj != null) {
                    obj.ExtraLanguageList.add(t_obj);
                }
            } else if (localName.equals("priority")) {
                String value = attributes.getValue("value");
//                System.out.println("string language priority value:" + value);
                JSONArray jary = new JSONArray(value);
                for (int i = 0; i < jary.length(); i++) {
                    obj.PriorityList.add(jary.getInt(i));
//                    System.out.println("string language priority:" + jary.getInt(i));
                }

//                if () {
//                }

            } else if (localName.equals("resources")) {
                isStartAdd = true;
            }
            if (isStartAdd) {
                putData(attributes, localName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public KioskCustomLanguage parseKioskCustomLanguage(Attributes attributes) {
        KioskCustomLanguage obj = new KioskCustomLanguage();
        try {
            obj.ID = Integer.parseInt(attributes.getValue("id"));
            if (obj.ID < 5) {
                obj.ID += 5;
            }
            obj.Name = attributes.getValue("name");
            obj.Lang = attributes.getValue("lang");
            obj.AudioLang = attributes.getValue("audio_lang");
            System.out.println("parseKioskCustomLanguage:" + obj.Name + " > " + obj.Lang + " > " + obj.ID);
            if (obj.Lang != null)
                return obj;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void putData(Attributes attributes, String s_name) {
        putData(attributes, s_name, "en");
        putData(attributes, s_name, "zh");
        putData(attributes, s_name, "kr");
        putData(attributes, s_name, "jp");
        putData(attributes, s_name, "cn");
        if (obj.ExtraLanguageList != null) {
            try {
                for (KioskCustomLanguage l : obj.ExtraLanguageList) {
                    putData(attributes, s_name, l.Lang);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void putData(Attributes attributes, String s_name, String lang) {
        try {
            String val = attributes.getValue(lang);
            if (val != null) {
                obj.dataHM.put(s_name + "_" + lang, val);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void endElement(String uri, String localName, String qName)
            throws SAXException {
    }

    @Override
    public void characters(char[] ch, int start, int length)
            throws SAXException {

    }

}
