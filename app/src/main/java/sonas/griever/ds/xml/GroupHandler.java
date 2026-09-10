package sonas.griever.ds.xml;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import sonas.griever.ds.obj.GroupParam;

public class GroupHandler extends DefaultHandler {

	private List<GroupParam> VGList;
	private List<GroupParam> IGList;
	private List<GroupParam> TGList;
	private List<GroupParam> PPTGList;

	private XmlReadListener Listener;
	private File xmlFile;

	public GroupHandler(File f, XmlReadListener listener) {
		xmlFile = f;
		Listener = listener;
	}

	@Override
	public void startDocument() throws SAXException {
		VGList = new ArrayList<GroupParam>();
		IGList = new ArrayList<GroupParam>();
		TGList = new ArrayList<GroupParam>();
		PPTGList = new ArrayList<GroupParam>();
	}

	@Override
	public void endDocument() throws SAXException {

		if (Listener != null) {
			Listener.OnReadFinish(xmlFile, VGList, IGList, TGList, PPTGList);
			Listener = null;
		}

		return;
	}

	@Override
	public void startElement(String uri, String localName, String qName,
			Attributes attributes) throws SAXException {
		if (localName.equals("VideoGroup")) {
			GroupParam obj = new GroupParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.isSlide = Integer.parseInt(attributes.getValue("isSlide")) == 1;
			VGList.add(obj);
			return;
		}

		if (localName.equals("ImageGroup")) {
			GroupParam obj = new GroupParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.isSlide = Integer.parseInt(attributes.getValue("isSlide")) == 1;
			IGList.add(obj);
			return;
		}

		if (localName.equals("TextGroup")) {
			GroupParam obj = new GroupParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.isSlide = Integer.parseInt(attributes.getValue("isSlide")) == 1;
			TGList.add(obj);
			return;
		}

		if (localName.equals("PPTGroup")) {
			GroupParam obj = new GroupParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.isSlide = Integer.parseInt(attributes.getValue("isSlide")) == 1;
			PPTGList.add(obj);
			return;
		}
	}

	@Override
	public void endElement(String uri, String localName, String qName)
			throws SAXException {
		// if (localName.equals("Household")) {
		// return;
		// }
	}

	@Override
	public void characters(char[] ch, int start, int length)
			throws SAXException {

	}
}
