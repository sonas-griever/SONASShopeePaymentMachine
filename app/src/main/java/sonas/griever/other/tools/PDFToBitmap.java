package sonas.griever.other.tools;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.IOException;

import griever.app.tools.GFile;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.sys.MyPath;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.zxing.EPSONPrinter;

public class PDFToBitmap {

    public static EPSONPrinter.PrintPack getPrintPackByPDFData(String pdf_data) {
        Bitmap bmp = pdfConvBitmap(pdf_data);
        if (bmp != null) {
            EPSONPrinter.PrintPack pack = new EPSONPrinter.PrintPack(ICheckApplication.getMerchantTradeNo());
            pack.Bmp = bmp;
            pack.TotalLen = bmp.getHeight();
            return pack;
        }
        return null;
    }

    public static Bitmap pdfConvBitmap(String pdf_data) {
        String pdf_path = MyPath.getTemp(ICheckApplication.getMerchantTradeNo() + ".pdf");
        File f = new File(pdf_path);
        boolean save = GFile.saveByteFile(SysParam.p64(pdf_data), pdf_path);
        if (save) {
            Bitmap bmp = null;
            try {
                bmp = convertPdfPageToBitmap(f, 0);
                bmp = cropWhiteSpace(bmp);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return bmp;
        }
        return null;
    }

    public static Bitmap cropWhiteSpace(Bitmap original) {
        int width = original.getWidth();
        int height = original.getHeight();

        // 找到第一個非白色像素的行
        int top = 0;
        for (int y = 0; y < height; y++) {
            boolean hasContent = false;
            for (int x = 0; x < width; x++) {
                int pixel = original.getPixel(x, y);
                if (pixel != Color.WHITE && Color.alpha(pixel) > 0) {
                    hasContent = true;
                    break;
                }
            }
            if (hasContent) {
                top = y;
                break;
            }
        }

        // 找到最後一個非白色像素的行
        int bottom = height - 1;
        for (int y = height - 1; y >= 0; y--) {
            boolean hasContent = false;
            for (int x = 0; x < width; x++) {
                int pixel = original.getPixel(x, y);
                if (pixel != Color.WHITE && Color.alpha(pixel) > 0) {
                    hasContent = true;
                    break;
                }
            }
            if (hasContent) {
                bottom = y;
                break;
            }
        }

        return Bitmap.createBitmap(original, 0, top, width, bottom - top + 200);
    }

    public static Bitmap convertPdfPageToBitmap(File pdfFile, int pageIndex) throws IOException {
        ParcelFileDescriptor parcelFileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
        PdfRenderer pdfRenderer = new PdfRenderer(parcelFileDescriptor);
        System.out.println("PDF pages:" + pdfRenderer.getPageCount());

        PdfRenderer.Page page = pdfRenderer.openPage(pageIndex);
        System.out.println("PDF size:" + page.getWidth() + "x" + page.getHeight());

        float scale = 400f / page.getWidth();
        int scaledHeight = (int) (page.getHeight() * scale);

        Bitmap bitmap = Bitmap.createBitmap(400, scaledHeight, Bitmap.Config.ARGB_8888);
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

        Bitmap rgb565Bitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(rgb565Bitmap);
        canvas.drawColor(Color.WHITE); // 白色背景
        canvas.drawBitmap(bitmap, 0, 0, null);
        bitmap.recycle();
        bitmap = null;

        page.close();
        pdfRenderer.close();
        parcelFileDescriptor.close();

        return rgb565Bitmap;
    }
}
