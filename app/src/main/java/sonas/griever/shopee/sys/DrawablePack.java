package sonas.griever.shopee.sys;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;

import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;

import java.io.File;
import java.io.StringWriter;

import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.sax.SAXTransformerFactory;
import javax.xml.transform.sax.TransformerHandler;
import javax.xml.transform.stream.StreamResult;

import griever.app.tools.GBitmap;
import griever.app.tools.GPatch;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.R;

public class DrawablePack {

    public boolean TextShadowEnable = false;
    public int TextShadowColor = 0x80000000;

    // 數字按鍵
    public int DefPadBtnTextColor = 0XFFFFFFFF;
    public int DefPadBtnBGNormalColor = 0XFF7E909A;
    public int DefPadBtnBGPressedColor = 0XFF4E595F;
    public int DefPadBtnBGDisableColor = 0x407E909A;

    public int DefPadBtnRadius = 15;
    public int DefPadBtnBorderSize = 0;
    public int DefPadBtnBorderNormalColor = 0x00000000;
    public int DefPadBtnBorderPressedColor = 0x00000000;
    public int DefPadBtnBorderDisableColor = 0x00000000;

    // 下一步按鍵
    public int DefNextBtnTextColor = 0XFFFFFFFF;
    public int DefNextBtnBGNormalColor = 0XFF26AB9A;
    public int DefNextBtnBGPressedColor = 0XFF13534B;
    public int DefNextBtnBGDisableColor = 0x4026AB9A;

    public int DefNextBtnRadius = 15;
    public int DefNextBtnBorderSize = 0;
    public int DefNextBtnBorderNormalColor = 0x00000000;
    public int DefNextBtnBorderPressedColor = 0x00000000;
    public int DefNextBtnBorderDisableColor = 0x00000000;

    // 返回按鍵
    public int DefBackBtnTextColor = 0XFFD20620;
    public int DefBackBtnBGNormalColor = 0X00000000;
    public int DefBackBtnBGPressedColor = 0X00000000;
    public int DefBackBtnBGDisableColor = 0X00000000;

    public int DefBackBtnRadius = 15;
    public int DefBackBtnBorderSize = 1;
    public int DefBackBtnBorderNormalColor = 0XFFD20620;
    public int DefBackBtnBorderPressedColor = 0X90D20620;
    public int DefBackBtnBorderDisableColor = 0X90D20620;

    // 選單按鍵
    public int DefMenuBtnTextColor = 0XFFFFFFFF;
    public int DefMenuBtnBGNormalColor = 0XFFFFDD44;
    public int DefMenuBtnBGPressedColor = 0X90FFDD44;
    public int DefMenuBtnBGDisableColor = 0X90FFDD44;

    public int DefMenuBtnRadius = 15;
    public int DefMenuBtnBorderSize = 0;
    public int DefMenuBtnBorderNormalColor = 0XFFD20620;
    public int DefMenuBtnBorderPressedColor = 0X90D20620;
    public int DefMenuBtnBorderDisableColor = 0X90D20620;

    public int TipTextColor = 0XFFABABAB;//提示文字顏色
    public int PackageRowTextColor = 0XFFABABAB;//

    public int AlarmNoticeBGColor = 0xFFDC0000;


    //
    public int MenuBtnShapeType = GradientDrawable.RECTANGLE;
    public int MenuBtnRadius = 0;
    public int MenuBtnBorderSize = 0;
    public int MenuBtnBorderNormalColor = 0x00000000;
    public int MenuBtnBorderPressedColor = 0x00000000;
    public int MenuBtnBorderDisableColor = 0x00000000;
    public int MenuBtnBorderSelectedColor = 0x00000000;
    public boolean MenuBtnImgUseColorFilter = false;
    public int MenuBtnImgNormalFilterColor = 0xFFFFFFFF;
    public int MenuBtnImgPressedFilterColor = 0xFFFFFFFF;
    public int MenuBtnImgDisableFilterColor = 0xFFFFFFFF;
    public int MenuBtnPaddingSize = 0;

    public int DefBtnRadius = 0;
    public int DefBtnBorderSize = 0;
    public int DefBtnBorderNormalColor = 0x00000000;
    public int DefBtnBorderPressedColor = 0x00000000;
    public int DefBtnBorderDisableColor = 0x00000000;

    public int TimeColor = 0xff000000; //時間文字顏色
    public int MenuBtnTextColor = 0xffffffff;
    public int MenuBtnBGNormalColor = 0xFF3FAD9F;
    public int MenuBtnBGPressedColor = 0xFF1E8D7E;
    public int MenuBtnBGDisableColor = 0x40959595;
    public int MenuBtnBGSelectedColor = 0xFFFFA800;

    public int BigTitleTextColor = 0XFFED4D2D;//大標題文字顏色
    public int SubTitleTextColor = 0XFFED4D2D;//標題文字顏色
    public int NormalTextColor = 0xff000000;//一般文字顏色
    public int WhiteBGTextColor = 0xff000000;//一般文字顏色
    public int AlarmNoticeTextColor = 0xFF7d0000;
    public int WIDateBlockBGColor = 0xCC000000;
    public int WIDateBlockTextColor = 0xFFFFFFFF;
    public int MainPointTextColor = 0xFFFF0000;
    public int DefBtnTextColor = 0xffffffff;
    public int DefBtnBGNormalColor = 0xff000000;
    public int DefBtnBGPressedColor = 0x80000000;
    public int DefBtnBGDisableColor = 0x40959595;



    public boolean DefBtnTextColorByStatus = false;
    public int DefBtnTextColorByStatusNormal = 0xffffffff;
    public int DefBtnTextColorByStatusPressed = 0xffffffff;
    public int DefBtnTextColorByStatusDisable = 0xffffffff;

    public int BottomMaskColor = 0x80000000;

    /**
     * 預設輸入框
     */
    public int DefETRadius = 0;
    public int DefETBorderSize = 1;
    public int DefETBorderFocusedSize = 1;
    public int DefETBorderDisableSize = 1;
    public int DefETBorderNormalColor = 0xff202020;
    public int DefETBorderFocusedColor = 0xff000000;
    public int DefETBorderDisableColor = 0x80999999;

    public int DefETTextColor = 0xff000000;
    public int DefETBGNormalColor = 0x00000000;
    public int DefETBGFocusedColor = 0x20999999;
    public int DefETBGDisableColor = 0x80999999;

    public boolean DefETTextColorByStatus = true;
    public int DefETTextColorByStatusNormal = 0xff000000;
    public int DefETTextColorByStatusFocused = 0xff000000;
    public int DefETTextColorByStatusDisable = 0xAA999999;

    public int DataBlockBGColor = 0xFFFFFFFF;

    public int MainBGColorColor = 0xFFE5E5E5;

    public int NoticeBGColor = 0x00000000;
    public int NoticeBorderColor = 0xFF000000;

    public int ScrollBarThumbColor = 0xFF000000;

    /* JP */
    public int DefJPBtnRadius = 75;
    public int DefJPBtnBorderSize = 2;
    public int DefJPBtnBorderNormalColor = 0xFFFFFFFF;
    public int DefJPBtnBorderPressedColor = 0xFFFFFFFF;
    public int DefJPBtnBorderDisableColor = 0xFF2DC4AD;
    public int DefJPBtnBGNormalColor = 0xFF00AA90;
    public int DefJPBtnBGPressedColor = 0xFFFFFFFF;
    public int DefJPBtnBGDisableColor = 0xFF00AA90;

    public boolean DefJPBtnTextColorByStatus = true;
    public int DefJPBtnTextNormalColor = 0xFFFFFFFF;
    public int DefJPBtnTextPressedColor = 0xFF00AA90;
    public int DefJPBtnTextDisableColor = 0xFF2DC4AD;

    /**
     * 選擇按鈕
     */
    public int DefSelectBtnRadius = 5;
    public int DefSelectBtnBorderSize = 1;
    public int DefSelectBtnBorderSelectColor = 0xFF000000;
    public int DefSelectBtnBorderDisableColor = 0x30A0A0A0;
    public int DefSelectBtnBorderNormalColor = 0xFF000000;

    public int DefSelectBtnBGNormalColor = 0x00000000;
    public int DefSelectBtnBGDisableColor = 0x30A0A0A0;
    public int DefSelectBtnBGSelectColor = 0xFFFF8C00;

    public boolean DefSelectBtnTextColorByStatus = true;
    public int DefSelectBtnTextColorByStatusDisable = 0xFF808080;
    public int DefSelectBtnTextColorByStatusSelect = 0xFF000000;
    public int DefSelectBtnTextColorByStatusNormal = 0xFF000000;
    public int DefSelectBtnTextColor = 0xFF000000;

    /**
     * 選擇按鈕
     */
    public int HomeInsertCardTipLocationTextColor = 0xFFFFFFFF;
    public int HomeInsertCardTipLocationBG = 0x80000000;

    public int OutOfServiceTextColor = 0xFF7d0000;

    public int PageDotsNormalColor = 0x40F2F2F2;
    public int PageDotsSelectedColor = 0xA0F2F2F2;

    public int DisableTextColor = 0xFF828282;

    //	public boolean IdleCountDownBGFilter = false;
//	public int IdleCountDownBGFilterColor = 0xFFFFFFFF;
    public int IdleCountDownTextColor = 0xFF3FAD9F;
    public int NotifyCountBGColor = 0xFFFF0000;
    public int NotifyCountTextColor = 0xFFFFFFFF;
    public int DefETHintTextColor = 0xCC303030;
    /**
     * New
     */
    public int LineColor = 0xFF000000;

    public int WhiteTColor = 0x60FFFFFF;

    public static int getResIdByName(Context context, String resource_name) {
        return context.getResources().getIdentifier(resource_name, "drawable",
                context.getPackageName());
    }

    public static String getLangDName(String resource_name, String custom_lang) {
        String d_name = null;
        switch (ICheckApplication.NowLanguage) {
            case ICheckApplication.LANGUAGE_ZH:
                d_name = resource_name + "_zh";
                break;
            case ICheckApplication.LANGUAGE_CN:
                d_name = resource_name + "_cn";
                break;
            case ICheckApplication.LANGUAGE_JP:
                d_name = resource_name + "_jp";
                break;
            case ICheckApplication.LANGUAGE_KR:
                d_name = resource_name + "_kr";
                break;
            default:
                if (ICheckApplication.NowLanguage > 4) {
                    d_name = resource_name + "_" + custom_lang;
                } else {
                    d_name = resource_name + "_en";
                }
                break;
        }
        return d_name;
    }

    public static Bitmap getBitmap(Context ctxt, String drawable, String custom_lang) {
        return getBitmapO(ctxt, getLangDName(drawable, custom_lang));
    }

    public static Bitmap getBitmapO(Context ctxt, String drawable) {
        String d_name = drawable;
        Bitmap bmp = null;
        try {
            String path = getPath(d_name);
            if (path != null) {
                bmp = GBitmap.getPathBitmap(path);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (bmp == null) {
                int d_id = getResIdByName(ctxt, d_name);
                if (d_id > 0)
                    bmp = GBitmap.getResBitmap(ctxt, d_id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (bmp != null)
                bmp = GBitmap.getSoftBitmap(bmp);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bmp;
    }

    public static String getPath(String name) {
        if (name != null) {
            String path = MyPath.getDrawable(name);
            try {
                File f = new File(path + ".png");
                if (f.exists()) {
                    return f.getPath();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                File f = new File(path + ".jpg");
                if (f.exists()) {
                    return f.getPath();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /*****/
    public static Bitmap getBitmap(Context ctxt, int drawable) {
        Bitmap bmp = null;
        try {
            String path = getPath(drawable);
            if (path != null) {
                bmp = GBitmap.getPathBitmap(path);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            if (bmp == null)
                bmp = GBitmap.getResBitmap(ctxt, drawable);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (bmp != null)
                bmp = GBitmap.getSoftBitmap(bmp);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bmp;
    }

    public static String getPath(int drawable) {
        return getPath(getName(drawable));
    }

    private static String getName(int drawable) {
        switch (drawable) {
            /**/
            case R.drawable.def_hotel_logo:
                return "def_hotel_logo";
            case R.drawable.home_normal:
                return "home_normal";
            case R.drawable.home_normal_en:
                return "home_normal_en";
            case R.drawable.home_pressed:
                return "home_pressed";
            case R.drawable.home_pressed_en:
                return "home_pressed_en";
            case R.drawable.main_bg:
                return "main_bg";
            default:
                return null;
        }
    }

    private void a() {
        // case R.drawable.call_frontdesk_l_anim1:
        // return "call_frontdesk_l_anim1";
        // case R.drawable.call_frontdesk_l_anim1_en:
        // return "call_frontdesk_l_anim1_en";
        // case R.drawable.call_frontdesk_l_anim1_jp:
        // return "call_frontdesk_l_anim1_jp";
        // case R.drawable.call_frontdesk_l_anim2:
        // return "call_frontdesk_l_anim2";
        // case R.drawable.call_frontdesk_l_anim2_en:
        // return "call_frontdesk_l_anim2_en";
        // case R.drawable.call_frontdesk_l_anim2_jp:
        // return "call_frontdesk_l_anim2_jp";
        // case R.drawable.call_frontdesk_l_normal:
        // return "call_frontdesk_l_normal";
        // case R.drawable.call_frontdesk_l_normal_en:
        // return "call_frontdesk_l_normal_en";
        // case R.drawable.call_frontdesk_l_normal_jp:
        // return "call_frontdesk_l_normal_jp";
        // case R.drawable.call_frontdesk_l_pressed:
        // return "call_frontdesk_l_pressed";
        // case R.drawable.call_frontdesk_l_pressed_en:
        // return "call_frontdesk_l_pressed_en";
        // case R.drawable.call_frontdesk_l_pressed_jp:
        // return "call_frontdesk_l_pressed_jp";
    }

    public String generateDrawablePackXML() {
        String xmlStr = null;
        try {
            // 輸出檔案
            // Result resultXml = new StreamResult(output);
            // 輸出字串
            StringWriter writerStr = new StringWriter();
            Result resultStr = new StreamResult(writerStr);
            // SAX
            SAXTransformerFactory sff = (SAXTransformerFactory) SAXTransformerFactory
                    .newInstance();
            // 監聽轉換器 SAX ContentHandler
            // 解析事件 Result
            TransformerHandler th = sff.newTransformerHandler();
            //
            Transformer transformer = th.getTransformer();
            // 邊碼
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            // 是否縮進
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            // 只能使用輸出字串或輸出檔案其中一個
            // th.setResult(resultXml);
            th.setResult(resultStr);
            // 創建根元素設定屬性為空
            th.startDocument();
            AttributesImpl attr = new AttributesImpl();
            // 子元素,設定屬性
            attr.clear();
            th.startElement("", "", "resources", attr);
            // 子元素,設定屬性
            attr.clear();
            /* 顏色 */
            addColor(th, attr, "TimeColor", TimeColor);
            addColor(th, attr, "MenuBtnTextColor", MenuBtnTextColor);
            addColor(th, attr, "MenuBtnBGNormalColor", MenuBtnBGNormalColor);
            addColor(th, attr, "MenuBtnBGPressedColor", MenuBtnBGPressedColor);
            addColor(th, attr, "MenuBtnBGDisableColor", MenuBtnBGDisableColor);
            addColor(th, attr, "MenuBtnBGSelectedColor", MenuBtnBGSelectedColor);
            addColor(th, attr, "SubTitleTextColor", SubTitleTextColor);
            addColor(th, attr, "BigTitleTextColor", BigTitleTextColor);
            addColor(th, attr, "WIDateBlockBGColor", WIDateBlockBGColor);
            addColor(th, attr, "WIDateBlockTextColor", WIDateBlockTextColor);
            addColor(th, attr, "NormalTextColor", NormalTextColor);
            addColor(th, attr, "WhiteBGTextColor", WhiteBGTextColor);
            addColor(th, attr, "TipTextColor", TipTextColor);
            addColor(th, attr, "AlarmNoticeTextColor", AlarmNoticeTextColor);
            addColor(th, attr, "DefBtnTextColor", DefBtnTextColor);
            addColor(th, attr, "DefBtnBGNormalColor", DefBtnBGNormalColor);
            addColor(th, attr, "DefBtnBGPressedColor", DefBtnBGPressedColor);
            addColor(th, attr, "DefBtnBGDisableColor", DefBtnBGDisableColor);
            addColor(th, attr, "BottomMaskColor", BottomMaskColor);
            addColor(th, attr, "MenuBtnBorderNormalColor", MenuBtnBorderNormalColor);
            addColor(th, attr, "MenuBtnBorderPressedColor", MenuBtnBorderPressedColor);
            addColor(th, attr, "MenuBtnBorderDisableColor", MenuBtnBorderDisableColor);
            addColor(th, attr, "MenuBtnBorderSelectedColor", MenuBtnBorderSelectedColor);
            addColor(th, attr, "DefBtnBorderNormalColor", DefBtnBorderNormalColor);
            addColor(th, attr, "DefBtnBorderPressedColor", DefBtnBorderPressedColor);
            addColor(th, attr, "DefBtnBorderDisableColor", DefBtnBorderDisableColor);
            addColor(th, attr, "TextShadowColor", TextShadowColor);
            addColor(th, attr, "DefBtnTextColorByStatusNormal", DefBtnTextColorByStatusNormal);
            addColor(th, attr, "DefBtnTextColorByStatusPressed", DefBtnTextColorByStatusPressed);
            addColor(th, attr, "DefBtnTextColorByStatusDisable", DefBtnTextColorByStatusDisable);
            addColor(th, attr, "DataBlockBGColor", DataBlockBGColor);
            addColor(th, attr, "DefJPBtnBorderNormalColor", DefJPBtnBorderNormalColor);
            addColor(th, attr, "DefJPBtnBorderPressedColor", DefJPBtnBorderPressedColor);
            addColor(th, attr, "DefJPBtnBorderDisableColor", DefJPBtnBorderDisableColor);
            addColor(th, attr, "DefJPBtnBGNormalColor", DefJPBtnBGNormalColor);
            addColor(th, attr, "DefJPBtnBGPressedColor", DefJPBtnBGPressedColor);
            addColor(th, attr, "DefJPBtnBGDisableColor", DefJPBtnBGDisableColor);
            addColor(th, attr, "DefJPBtnTextNormalColor", DefJPBtnTextNormalColor);
            addColor(th, attr, "DefJPBtnTextPressedColor", DefJPBtnTextPressedColor);
            addColor(th, attr, "DefJPBtnTextDisableColor", DefJPBtnTextDisableColor);
            addColor(th, attr, "MainBGColorColor", MainBGColorColor);
            addColor(th, attr, "DefETBorderNormalColor", DefETBorderNormalColor);
            addColor(th, attr, "DefETBorderFocusedColor", DefETBorderFocusedColor);
            addColor(th, attr, "DefETBorderDisableColor", DefETBorderDisableColor);
            addColor(th, attr, "DefETTextColor", DefETTextColor);
            addColor(th, attr, "DefETBGNormalColor", DefETBGNormalColor);
            addColor(th, attr, "DefETBGFocusedColor", DefETBGFocusedColor);
            addColor(th, attr, "DefETBGDisableColor", DefETBGDisableColor);
            addColor(th, attr, "DefETTextColorByStatusNormal", DefETTextColorByStatusNormal);
            addColor(th, attr, "DefETTextColorByStatusFocused", DefETTextColorByStatusFocused);
            addColor(th, attr, "DefETTextColorByStatusDisable", DefETTextColorByStatusDisable);
            addColor(th, attr, "NoticeBGColor", NoticeBGColor);
            addColor(th, attr, "NoticeBorderColor", NoticeBorderColor);
            addColor(th, attr, "HomeInsertCardTipLocationTextColor", HomeInsertCardTipLocationTextColor);
            addColor(th, attr, "HomeInsertCardTipLocationBG", HomeInsertCardTipLocationBG);
            addColor(th, attr, "OutOfServiceTextColor", OutOfServiceTextColor);
            addColor(th, attr, "MenuBtnImgNormalFilterColor", MenuBtnImgNormalFilterColor);
            addColor(th, attr, "MenuBtnImgPressedFilterColor", MenuBtnImgPressedFilterColor);
            addColor(th, attr, "MenuBtnImgDisableFilterColor", MenuBtnImgDisableFilterColor);
            /* Size */
            addSize(th, attr, "MenuBtnRadius", MenuBtnRadius);
            addSize(th, attr, "MenuBtnBorderSize", MenuBtnBorderSize);
            addSize(th, attr, "DefBtnRadius", DefBtnRadius);
            addSize(th, attr, "DefBtnBorderSize", DefBtnBorderSize);
            addSize(th, attr, "DefJPBtnRadius", DefJPBtnRadius);
            addSize(th, attr, "DefJPBtnBorderSize", DefJPBtnBorderSize);
            addSize(th, attr, "DefETRadius", DefETRadius);
            addSize(th, attr, "DefETBorderSize", DefETBorderSize);
            addSize(th, attr, "DefETBorderFocusedSize", DefETBorderFocusedSize);
            addSize(th, attr, "DefETBorderDisableSize", DefETBorderDisableSize);
            addSize(th, attr, "MenuBtnPaddingSize", MenuBtnPaddingSize);
            /* Type */
            addType(th, attr, "MenuBtnShapeType", MenuBtnShapeType);
            /* Bool */
            addBool(th, attr, "TextShadowEnable", TextShadowEnable);
            addBool(th, attr, "DefBtnTextColorByStatus", DefBtnTextColorByStatus);
            addBool(th, attr, "DefJPBtnTextColorByStatus", DefJPBtnTextColorByStatus);
            addBool(th, attr, "DefETTextColorByStatus", DefETTextColorByStatus);
            addBool(th, attr, "MenuBtnImgUseColorFilter", MenuBtnImgUseColorFilter);
            th.endElement("", "", "resources");
            th.endDocument();
            xmlStr = writerStr.getBuffer().toString();

        } catch (TransformerConfigurationException e) {
            // Log.e("TEST", "" + e.toString());
        } catch (SAXException e) {
            // Log.e("TEST", "" + e.toString());
        } catch (Exception e) {
            // Log.e("TEST", "" + e.toString());
        }
        // System.out.println("生成的" + xmlStr.replace("\n", ""));
        return xmlStr;
    }

    private static void addColor(TransformerHandler th, AttributesImpl attr, String name, int color) throws SAXException {
        String c = Integer.toHexString(color);
        c = "0x" + GPatch.patchZero(c, 8);
        addAttribute(attr, "color", c);
        addSingleElement(th, attr, name);
    }

    private static void addBool(TransformerHandler th, AttributesImpl attr, String name, boolean v) throws SAXException {
        addAttribute(attr, "value", v ? "true" : "false");
        addSingleElement(th, attr, name);
    }

    private static void addSize(TransformerHandler th, AttributesImpl attr, String name, int v) throws SAXException {
        addAttribute(attr, "size", String.valueOf(v));
        addSingleElement(th, attr, name);
    }

    private static void addType(TransformerHandler th, AttributesImpl attr, String name, int type) throws SAXException {
        addAttribute(attr, "type", String.valueOf(type));
        addSingleElement(th, attr, name);
    }


    private static void addAttribute(AttributesImpl attr, String name,
                                     String value) throws SAXException {
        attr.addAttribute("", name, name, "", value);
    }

    private static void addSingleElement(TransformerHandler th,
                                         AttributesImpl attr, String name) throws SAXException {
        addSingleElement(th, attr, name, null);
    }

    private static void addSingleElement(TransformerHandler th,
                                         AttributesImpl attr, String name, String value) throws SAXException {
        th.startElement("", "", name, attr);
        if (value != null)
            th.characters(value.toCharArray(), 0, value.length());
        th.endElement("", "", name);
        attr.clear();
    }


}
