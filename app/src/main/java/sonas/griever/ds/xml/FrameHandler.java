package sonas.griever.ds.xml;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import sonas.griever.ds.obj.BlockParam;
import sonas.griever.ds.obj.FrameParam;

public class FrameHandler extends DefaultHandler {

	private List<FrameParam> FPList;
	private List<BlockParam> BPList;

	private XmlReadListener Listener;
	private File xmlFile;

	public FrameHandler(File f, XmlReadListener listener) {
		xmlFile = f;
		Listener = listener;
	}

	@Override
	public void startDocument() throws SAXException {
		FPList = new ArrayList<FrameParam>();
		BPList = new ArrayList<BlockParam>();
	}

	@Override
	public void endDocument() throws SAXException {

		// System.out
		// .println("frame:" + FPList.size() + " block:" + BPList.size());
		if (Listener != null) {
			Listener.OnReadFinish(xmlFile, FPList, BPList);
			Listener = null;
		}

		return;
	}

	@Override
	public void startElement(String uri, String localName, String qName,
			Attributes attributes) throws SAXException {
		if (localName.equals("FrameParam")) {
			FrameParam fp = new FrameParam();
			fp.ID = Integer.parseInt(attributes.getValue("ID"));
			fp.Name = attributes.getValue("Name");
			fp.Orientation = Integer.parseInt(attributes
					.getValue("Orientation"));
			FPList.add(fp);
			return;
		}

		if (localName.equals("BlockParam")) {
			BlockParam bp = new BlockParam();
			bp.ID = Integer.parseInt(attributes.getValue("ID"));
			bp.FrameID = Integer.parseInt(attributes.getValue("FrameID"));
			bp.Link = Integer.parseInt(attributes.getValue("Link"));
			bp.Name = attributes.getValue("Name");
			bp.Orientation = Integer.parseInt(attributes
					.getValue("Orientation"));
			bp.Type = Integer.parseInt(attributes.getValue("Type"));
			bp.Weight = Integer.parseInt(attributes.getValue("Weight"));
			bp.GroupID = Integer.parseInt(attributes.getValue("GroupID"));
			bp.BGColor = Integer.parseInt(attributes.getValue("BGColor"));
			bp.BGAlpha = Integer.parseInt(attributes.getValue("BGAlpha"));
			BPList.add(bp);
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
