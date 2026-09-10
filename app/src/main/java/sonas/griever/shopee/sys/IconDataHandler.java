package sonas.griever.shopee.sys;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import sonas.griever.shopee.obj.IconParam;
import sonas.griever.xml.XmlReadListener;

public class IconDataHandler extends DefaultHandler {

    private XmlReadListener Listener;
    private IconPack obj;

    public IconDataHandler(XmlReadListener listener) {
        Listener = listener;
        obj = new IconPack();
    }

    public IconPack getData() {
        return obj;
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
            if (localName.equals("go_back_page")) {
                int w = Integer.parseInt(attributes.getValue("width"));
                int h = Integer.parseInt(attributes.getValue("height"));
                IconParam o = new IconParam(localName, w, h);
                obj.dataHM.put(localName, o);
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
