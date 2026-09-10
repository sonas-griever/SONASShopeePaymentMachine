package sonas.griever.shopee.sys;

import android.graphics.Color;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import sonas.griever.xml.XmlReadListener;

public class ColorDataHandler extends DefaultHandler {

    private XmlReadListener Listener;
    private DrawablePack obj;

    public ColorDataHandler(XmlReadListener listener) {
        Listener = listener;
        obj = new DrawablePack();
    }

    public DrawablePack getData() {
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
            String str_color = attributes.getValue("color");
            if (str_color != null) {
                str_color = str_color.replace("0x", "#");
                int color = Color.parseColor(str_color);
                if (localName.equals("TimeColor")) {
                    obj.TimeColor = color;
                } else if (localName.equals("MenuBtnTextColor")) {
                    obj.MenuBtnTextColor = color;
                } else if (localName.equals("MenuBtnBGNormalColor")) {
                    obj.MenuBtnBGNormalColor = color;
                } else if (localName.equals("MenuBtnBGPressedColor")) {
                    obj.MenuBtnBGPressedColor = color;
                } else if (localName.equals("MenuBtnBGDisableColor")) {
                    obj.MenuBtnBGDisableColor = color;
                } else if (localName.equals("MenuBtnBGSelectedColor")) {
                    obj.MenuBtnBGSelectedColor = color;
                } else if (localName.equals("SubTitleTextColor")) {
                    obj.SubTitleTextColor = color;
                }  else if (localName.equals("BigTitleTextColor")) {
                    obj.BigTitleTextColor = color;
                } else if (localName.equals("NormalTextColor")) {
                    obj.NormalTextColor = color;
                } else if (localName.equals("WhiteBGTextColor")) {
                    obj.WhiteBGTextColor = color;
                } else if (localName.equals("MainPointTextColor")) {
                    obj.MainPointTextColor = color;
                } else if (localName.equals("WIDateBlockBGColor")) {
                    obj.WIDateBlockBGColor = color;
                } else if (localName.equals("WIDateBlockTextColor")) {
                    obj.WIDateBlockTextColor = color;
                } else if (localName.equals("TipTextColor")) {
                    obj.TipTextColor = color;
                } else if (localName.equals("AlarmNoticeTextColor")) {
                    obj.AlarmNoticeTextColor = color;
                } else if (localName.equals("DefBtnTextColor")) {
                    obj.DefBtnTextColor = color;
                } else if (localName.equals("DefBtnBGNormalColor")) {
                    obj.DefBtnBGNormalColor = color;
                } else if (localName.equals("DefBtnBGPressedColor")) {
                    obj.DefBtnBGPressedColor = color;
                } else if (localName.equals("DefBtnBGDisableColor")) {
                    obj.DefBtnBGDisableColor = color;
                } else if (localName.equals("BottomMaskColor")) {
                    obj.BottomMaskColor = color;
                } else if (localName.equals("MenuBtnBorderNormalColor")) {
                    obj.MenuBtnBorderNormalColor = color;
                } else if (localName.equals("MenuBtnBorderPressedColor")) {
                    obj.MenuBtnBorderPressedColor = color;
                } else if (localName.equals("MenuBtnBorderDisableColor")) {
                    obj.MenuBtnBorderDisableColor = color;
                } else if (localName.equals("MenuBtnBorderSelectedColor")) {
                    obj.MenuBtnBorderSelectedColor = color;
                } else if (localName.equals("DefBtnBorderNormalColor")) {
                    obj.DefBtnBorderNormalColor = color;
                } else if (localName.equals("DefBtnBorderPressedColor")) {
                    obj.DefBtnBorderPressedColor = color;
                } else if (localName.equals("DefBtnBorderDisableColor")) {
                    obj.DefBtnBorderDisableColor = color;
                } else if (localName.equals("TextShadowColor")) {
                    obj.TextShadowColor = color;
                } else if (localName.equals("DefBtnTextColorByStatusNormal")) {
                    obj.DefBtnTextColorByStatusNormal = color;
                } else if (localName.equals("DefBtnTextColorByStatusPressed")) {
                    obj.DefBtnTextColorByStatusPressed = color;
                } else if (localName.equals("DefBtnTextColorByStatusDisable")) {
                    obj.DefBtnTextColorByStatusDisable = color;
                } else if (localName.equals("DataBlockBGColor")) {
                    obj.DataBlockBGColor = color;
                } else if (localName.equals("DefJPBtnBorderNormalColor")) {
                    obj.DefJPBtnBorderNormalColor = color;
                } else if (localName.equals("DefJPBtnBorderPressedColor")) {
                    obj.DefJPBtnBorderPressedColor = color;
                } else if (localName.equals("DefJPBtnBorderDisableColor")) {
                    obj.DefJPBtnBorderDisableColor = color;
                } else if (localName.equals("DefJPBtnBGNormalColor")) {
                    obj.DefJPBtnBGNormalColor = color;
                } else if (localName.equals("DefJPBtnBGPressedColor")) {
                    obj.DefJPBtnBGPressedColor = color;
                } else if (localName.equals("DefJPBtnBGDisableColor")) {
                    obj.DefJPBtnBGDisableColor = color;
                } else if (localName.equals("DefJPBtnTextNormalColor")) {
                    obj.DefJPBtnTextNormalColor = color;
                } else if (localName.equals("DefJPBtnTextPressedColor")) {
                    obj.DefJPBtnTextPressedColor = color;
                } else if (localName.equals("DefJPBtnTextDisableColor")) {
                    obj.DefJPBtnTextDisableColor = color;
                } else if (localName.equals("MainBGColorColor")) {
                    obj.MainBGColorColor = color;
                } else if (localName.equals("DefETBorderNormalColor")) {
                    obj.DefETBorderNormalColor = color;
                } else if (localName.equals("DefETBorderFocusedColor")) {
                    obj.DefETBorderFocusedColor = color;
                } else if (localName.equals("DefETBorderDisableColor")) {
                    obj.DefETBorderDisableColor = color;
                } else if (localName.equals("DefETTextColor")) {
                    obj.DefETTextColor = color;
                } else if (localName.equals("DefETBGNormalColor")) {
                    obj.DefETBGNormalColor = color;
                } else if (localName.equals("DefETBGFocusedColor")) {
                    obj.DefETBGFocusedColor = color;
                } else if (localName.equals("DefETBGDisableColor")) {
                    obj.DefETBGDisableColor = color;
                } else if (localName.equals("DefETTextColorByStatusNormal")) {
                    obj.DefETTextColorByStatusNormal = color;
                } else if (localName.equals("DefETTextColorByStatusFocused")) {
                    obj.DefETTextColorByStatusFocused = color;
                } else if (localName.equals("DefETTextColorByStatusDisable")) {
                    obj.DefETTextColorByStatusDisable = color;
                } else if (localName.equals("NoticeBGColor")) {
                    obj.NoticeBGColor = color;
                } else if (localName.equals("NoticeBorderColor")) {
                    obj.NoticeBorderColor = color;
                    // } else if (localName.equals("NotPaidPriceColor")) {
                    // obj.NotPaidPriceColor = color;
                    // } else if (localName.equals("ScanIDCheckNormal")) {
                    // obj.ScanIDCheckNormal = color;
                    // } else if (localName.equals("ScanIDCheckSelect")) {
                    // obj.ScanIDCheckSelect = color;
                } else if (localName
                        .equals("HomeInsertCardTipLocationTextColor")) {
                    obj.HomeInsertCardTipLocationTextColor = color;
                } else if (localName.equals("HomeInsertCardTipLocationBG")) {
                    obj.HomeInsertCardTipLocationBG = color;
                } else if (localName.equals("OutOfServiceTextColor")) {
                    obj.OutOfServiceTextColor = color;
                } else if (localName.equals("MenuBtnImgNormalFilterColor")) {
                    obj.MenuBtnImgNormalFilterColor = color;
                } else if (localName.equals("MenuBtnImgPressedFilterColor")) {
                    obj.MenuBtnImgPressedFilterColor = color;
                } else if (localName.equals("MenuBtnImgDisableFilterColor")) {
                    obj.MenuBtnImgDisableFilterColor = color;
                } else if (localName.equals("NotifyCountBGColor")) {
                    obj.NotifyCountBGColor = color;
                } else if (localName.equals("NotifyCountTextColor")) {
                    obj.NotifyCountTextColor = color;
                } else if (localName.equals("IdleCountDownTextColor")) {
                    obj.IdleCountDownTextColor = color;
                } else if (localName.equals("DefETHintTextColor")) {
                    obj.DefETHintTextColor = color;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            String str_size = attributes.getValue("size");
            if (str_size != null) {
                int size = Integer.parseInt(str_size);
                if (localName.equals("MenuBtnRadius")) {
                    obj.MenuBtnRadius = size;
                } else if (localName.equals("MenuBtnBorderSize")) {
                    obj.MenuBtnBorderSize = size;
                } else if (localName.equals("DefBtnRadius")) {
                    obj.DefBtnRadius = size;
                } else if (localName.equals("DefBtnBorderSize")) {
                    obj.DefBtnBorderSize = size;
                } else if (localName.equals("DefJPBtnRadius")) {
                    obj.DefJPBtnRadius = size;
                } else if (localName.equals("DefJPBtnBorderSize")) {
                    obj.DefJPBtnBorderSize = size;
                } else if (localName.equals("DefETRadius")) {
                    obj.DefETRadius = size;
                } else if (localName.equals("DefETBorderSize")) {
                    obj.DefETBorderSize = size;
                } else if (localName.equals("DefETBorderFocusedSize")) {
                    obj.DefETBorderFocusedSize = size;
                } else if (localName.equals("DefETBorderDisableSize")) {
                    obj.DefETBorderDisableSize = size;
                } else if (localName.equals("MenuBtnPaddingSize")) {
                    obj.MenuBtnPaddingSize = size;
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String str_type = attributes.getValue("type");
            if (str_type != null) {
                int type = Integer.parseInt(str_type);
                if (localName.equals("MenuBtnShapeType")) {
                    obj.MenuBtnShapeType = type;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String str_value = attributes.getValue("value");
            if (str_value != null) {
                boolean value = Boolean.parseBoolean(str_value);
                if (localName.equals("TextShadowEnable")) {
                    obj.TextShadowEnable = value;
                } else if (localName.equals("DefBtnTextColorByStatus")) {
                    obj.DefBtnTextColorByStatus = value;
                } else if (localName.equals("DefJPBtnTextColorByStatus")) {
                    obj.DefJPBtnTextColorByStatus = value;
                } else if (localName.equals("DefETTextColorByStatus")) {
                    obj.DefETTextColorByStatus = value;
                } else if (localName.equals("MenuBtnImgUseColorFilter")) {
                    obj.MenuBtnImgUseColorFilter = value;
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
