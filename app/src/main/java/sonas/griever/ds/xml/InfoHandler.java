package sonas.griever.ds.xml;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import sonas.griever.ds.obj.DClockParam;
import sonas.griever.ds.obj.ImageParam;
import sonas.griever.ds.obj.PPTParam;
import sonas.griever.ds.obj.TextParam;
import sonas.griever.ds.obj.VideoParam;

public class InfoHandler extends DefaultHandler {

	private List<VideoParam> VPList;
	private List<ImageParam> IPList;
	private List<TextParam> TPList;
	private List<DClockParam> DCPList;
	private List<PPTParam> PPTPList;

	private XmlReadListener Listener;
	private File xmlFile;

	public InfoHandler(File f, XmlReadListener listener) {
		xmlFile = f;
		Listener = listener;
	}

	@Override
	public void startDocument() throws SAXException {
		VPList = new ArrayList<VideoParam>();
		IPList = new ArrayList<ImageParam>();
		TPList = new ArrayList<TextParam>();
		DCPList = new ArrayList<DClockParam>();
		PPTPList = new ArrayList<PPTParam>();
	}

	@Override
	public void endDocument() throws SAXException {

		if (Listener != null) {
			Listener.OnReadFinish(xmlFile, VPList, IPList, TPList, DCPList,
					PPTPList);
			Listener = null;
		}

		return;
	}

	@Override
	public void startElement(String uri, String localName, String qName,
			Attributes attributes) throws SAXException {
		if (localName.equals("VideoParam")) {
			VideoParam obj = new VideoParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.FileName = attributes.getValue("FileName");
			obj.FilePath = attributes.getValue("FilePath");
			VPList.add(obj);
			return;
		}

		if (localName.equals("ImageParam")) {
			ImageParam obj = new ImageParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.FileName = attributes.getValue("FileName");
			obj.FilePath = attributes.getValue("FilePath");
			IPList.add(obj);
			return;
		}

		if (localName.equals("TextParam")) {
			TextParam obj = new TextParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.ShowText = attributes.getValue("ShowText");
			obj.Type = Integer.parseInt(attributes.getValue("Type"));
			obj.FontColor = Integer.parseInt(attributes.getValue("FontColor"));
			obj.FontSize = Integer.parseInt(attributes.getValue("FontSize"));
			obj.BGColor = Integer.parseInt(attributes.getValue("BGColor"));
			obj.FontAlpha = Integer.parseInt(attributes.getValue("FontAlpha"));
			obj.BGAlpha = Integer.parseInt(attributes.getValue("BGAlpha"));
			obj.FontStyle = Integer.parseInt(attributes.getValue("FontStyle"));
			obj.Speed = Integer.parseInt(attributes.getValue("Speed"));
			TPList.add(obj);
			return;
		}

		if (localName.equals("DClockParam")) {
			DClockParam obj = new DClockParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.FontColor = Integer.parseInt(attributes.getValue("FontColor"));
			obj.FontSize = Integer.parseInt(attributes.getValue("FontSize"));
			obj.FontAlpha = Integer.parseInt(attributes.getValue("FontAlpha"));
			obj.FontStyle = Integer.parseInt(attributes.getValue("FontStyle"));
			DCPList.add(obj);
			return;
		}

		if (localName.equals("PPTParam")) {
			PPTParam obj = new PPTParam();
			obj.ID = Integer.parseInt(attributes.getValue("ID"));
			obj.Name = attributes.getValue("Name");
			obj.FileName = attributes.getValue("FileName");
			obj.FilePath = attributes.getValue("FilePath");
			PPTPList.add(obj);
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
