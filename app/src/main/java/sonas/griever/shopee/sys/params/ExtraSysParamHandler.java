package sonas.griever.shopee.sys.params;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import sonas.griever.xml.XmlReadListener;

public class ExtraSysParamHandler extends DefaultHandler {

    private XmlReadListener Listener;
    private ExtraSysParamPack obj;

    public ExtraSysParamPack getData() {
        return obj;
    }

    public ExtraSysParamHandler(XmlReadListener listener) {
        Listener = listener;
        obj = new ExtraSysParamPack();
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
            String str_value = attributes.getValue("value");
            if (str_value != null) {
                System.out.println("load ExtraSysParamPack " + localName + " " + str_value);
                obj.dataHM.put(localName, str_value);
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
