package sonas.griever.shopee.sys.params;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import sonas.griever.xml.XmlReadListener;

public class HotelPermissionHandler extends DefaultHandler {

	private XmlReadListener Listener;
	private HotelPermissionPack obj;

	public HotelPermissionPack getData() {
		return obj;
	}

	public HotelPermissionHandler(XmlReadListener listener) {
		Listener = listener;
		obj = new HotelPermissionPack();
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
			if (localName.equals("permission")) {
				String col_value = attributes.getValue("col");
				String str_value = attributes.getValue("enable");
				if (col_value != null && str_value != null) {
					boolean value = Boolean.parseBoolean(str_value);
					obj.dataHM.put(col_value, value);
				}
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
