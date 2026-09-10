package sonas.griever.ds.xml;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import sonas.griever.ds.obj.ImageSlideList;
import sonas.griever.ds.obj.PPTSlideList;
import sonas.griever.ds.obj.TextSlideList;
import sonas.griever.ds.obj.VideoSlideList;

public class ListHandler extends DefaultHandler {

	private List<VideoSlideList> VList;
	private List<ImageSlideList> IList;
	private List<TextSlideList> TList;
	private List<PPTSlideList> PPTList;

	private XmlReadListener Listener;
	private File xmlFile;

	public ListHandler(File f, XmlReadListener listener) {
		xmlFile = f;
		Listener = listener;
	}

	@Override
	public void startDocument() throws SAXException {
		VList = new ArrayList<VideoSlideList>();
		IList = new ArrayList<ImageSlideList>();
		TList = new ArrayList<TextSlideList>();
		PPTList = new ArrayList<PPTSlideList>();
	}

	@Override
	public void endDocument() throws SAXException {

		if (Listener != null) {
			Listener.OnReadFinish(xmlFile, VList, IList, TList, PPTList);
			Listener = null;
		}

		return;
	}

	@Override
	public void startElement(String uri, String localName, String qName,
			Attributes attributes) throws SAXException {
		if (localName.equals("VideoSlideList")) {
			VideoSlideList obj = new VideoSlideList();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.GroupID = Integer.parseInt(attributes.getValue("GroupID"));
			obj.VideoID = Integer.parseInt(attributes.getValue("VideoID"));
			obj.Sec = Integer.parseInt(attributes.getValue("Sec"));
			obj.Priority = Integer.parseInt(attributes.getValue("Priority"));
			VList.add(obj);
			return;
		}

		if (localName.equals("ImageSlideList")) {
			ImageSlideList obj = new ImageSlideList();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.GroupID = Integer.parseInt(attributes.getValue("GroupID"));
			obj.ImageID = Integer.parseInt(attributes.getValue("ImageID"));
			obj.Sec = Integer.parseInt(attributes.getValue("Sec"));
			obj.Priority = Integer.parseInt(attributes.getValue("Priority"));
			IList.add(obj);
			return;
		}

		if (localName.equals("TextSlideList")) {
			TextSlideList obj = new TextSlideList();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.GroupID = Integer.parseInt(attributes.getValue("GroupID"));
			obj.TextID = Integer.parseInt(attributes.getValue("TextID"));
			obj.Sec = Integer.parseInt(attributes.getValue("Sec"));
			obj.Priority = Integer.parseInt(attributes.getValue("Priority"));
			TList.add(obj);
			return;
		}

		if (localName.equals("PPTSlideList")) {
			PPTSlideList obj = new PPTSlideList();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.GroupID = Integer.parseInt(attributes.getValue("GroupID"));
			obj.PPTID = Integer.parseInt(attributes.getValue("PPTID"));
			obj.Sec = Integer.parseInt(attributes.getValue("Sec"));
			obj.Priority = Integer.parseInt(attributes.getValue("Priority"));
			PPTList.add(obj);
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
