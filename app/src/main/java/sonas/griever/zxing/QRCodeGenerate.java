package sonas.griever.zxing;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Rect;
import android.graphics.RectF;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.HashMap;
import java.util.Hashtable;

public class QRCodeGenerate {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLACK = 0xFF000000;

    public static Bitmap generateQRCode(String contents, int w)
            throws WriterException {
        return generateQRCode(contents, w, -1);
    }

    public static Bitmap generateBarcode(String contents, int w, int h)
            throws WriterException {
        try {

            // HashMap<EncodeHintType, String> hints = null;
            HashMap<EncodeHintType, Object> hints = new HashMap<EncodeHintType, Object>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            // String encoding = guessAppropriateEncoding(contents);
            // if (encoding != null) {
            // hints = new HashMap<EncodeHintType, String>(2);
            // hints.put(EncodeHintType.CHARACTER_SET, encoding);
            // }
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix result = writer.encode(contents, BarcodeFormat.CODE_39,
                    w, h, hints);
            int width = result.getWidth();
            int height = result.getHeight();

            int[] pixels = new int[width * height];
            // All are 0, or black, by default
            int start_x = 0;
            int end_x = 0;
            for (int y = 0; y < height; y++) {
                int offset = y * width;
                for (int x = 0; x < width; x++) {
                    // if (result.get(x, y)) {
                    // System.out.println(x + "," + y + " BLACK");
                    // }
                    boolean is_black = result.get(x, y);
                    pixels[offset + x] = is_black ? BLACK : WHITE;
                    if (is_black) {
                        if (start_x == 0 || x < start_x) {
                            start_x = x;
                        }
                        if (end_x == 0 || x > end_x) {
                            end_x = x;
                        }
                    }
                }
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height,
                    Bitmap.Config.RGB_565);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);

            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Bitmap generateNewBarcode(String contents, int w, int h)
            throws WriterException {
        try {

            // HashMap<EncodeHintType, String> hints = null;
            HashMap<EncodeHintType, Object> hints = new HashMap<EncodeHintType, Object>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            // String encoding = guessAppropriateEncoding(contents);
            // if (encoding != null) {
            // hints = new HashMap<EncodeHintType, String>(2);
            // hints.put(EncodeHintType.CHARACTER_SET, encoding);
            // }
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix result = writer.encode(contents, BarcodeFormat.CODE_39,
                    w, h, hints);
            int width = result.getWidth();
            int height = result.getHeight();

            int[] pixels = new int[width * height];
            // All are 0, or black, by default
            int start_x = 0;
            int end_x = 0;
            for (int y = 0; y < height; y++) {
                int offset = y * width;
                for (int x = 0; x < width; x++) {
                    // if (result.get(x, y)) {
                    // System.out.println(x + "," + y + " BLACK");
                    // }
                    boolean is_black = result.get(x, y);
                    pixels[offset + x] = is_black ? BLACK : WHITE;
                    if (is_black) {
                        if (start_x == 0 || x < start_x) {
                            start_x = x;
                        }
                        if (end_x == 0 || x > end_x) {
                            end_x = x;
                        }
                    }
                }
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);

            PaintFlagsDrawFilter pfd = new PaintFlagsDrawFilter(0, Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            Paint bmp_paint = new Paint();
//            ColorMatrix colorMatrix = new ColorMatrix();
//            colorMatrix.setSaturation(0f);
//            ColorMatrixColorFilter colorMatrixColorFilter = new ColorMatrixColorFilter(
//                    colorMatrix);
//            bmp_paint.setColorFilter(colorMatrixColorFilter);


            Bitmap bmp = Bitmap.createBitmap(end_x - start_x + 2, height, Bitmap.Config.RGB_565);
            Canvas saveCanvas = new Canvas(bmp);
//            saveCanvas.setDrawFilter(pfd);
            saveCanvas.drawColor(Color.WHITE);
            saveCanvas.drawBitmap(bitmap, new Rect(start_x - 1, 0, end_x + 1, height)
                    , new RectF(1, 0, bmp.getWidth() - 1, height), bmp_paint);

            float scale = w / ((float) bmp.getWidth());
            int scale_w = (int) (scale * bmp.getWidth());
            int scale_h = (int) (scale * bmp.getHeight());
            Bitmap s_bmp = Bitmap.createScaledBitmap(bmp, scale_w, scale_h, false);
//
            Bitmap new_bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            saveCanvas = new Canvas(new_bmp);
//            saveCanvas.setDrawFilter(pfd);
            saveCanvas.drawColor(Color.WHITE);
            saveCanvas.drawBitmap(s_bmp, null, new RectF(0, 0, s_bmp.getWidth(), s_bmp.getHeight()), null);

            return new_bmp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Bitmap getResizedBitmap(Bitmap bm, int newWidth, int newHeight) {
        int width = bm.getWidth();
        int height = bm.getHeight();
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        return Bitmap.createBitmap(bm, 0, 0, width, height, matrix, false);
    }


    public static Bitmap generateQRCodeEx(String contents, int w, int border)
            throws WriterException {
        try {
            Hashtable<EncodeHintType, Object> hints = new Hashtable<EncodeHintType, Object>();
            hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            // hints.put(EncodeHintType.MARGIN, 1);
            BitMatrix matrix = new QRCodeWriter().encode(contents,
                    BarcodeFormat.QR_CODE, w, w, hints);
            matrix = deleteWhite(matrix);//
            int width = matrix.getWidth();
            int height = matrix.getHeight();
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (matrix.get(x, y)) {
                        pixels[y * width + x] = Color.BLACK;
                    } else {
                        pixels[y * width + x] = Color.WHITE;
                    }
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height,
                    Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static BitMatrix deleteWhite(BitMatrix matrix) {
        int[] rec = matrix.getEnclosingRectangle();
        int resWidth = rec[2] + 1;
        int resHeight = rec[3] + 1;

        BitMatrix resMatrix = new BitMatrix(resWidth, resHeight);
        resMatrix.clear();
        for (int i = 0; i < resWidth; i++) {
            for (int j = 0; j < resHeight; j++) {
                if (matrix.get(i + rec[0], j + rec[1]))
                    resMatrix.set(i, j);
            }
        }
        return resMatrix;
    }

    public static Bitmap generateQRCode(String contents, int w, int border)
            throws WriterException {
        try {

            // HashMap<EncodeHintType, String> hints = null;
            HashMap<EncodeHintType, Object> hints = new HashMap<EncodeHintType, Object>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            // String encoding = guessAppropriateEncoding(contents);
            // if (encoding != null) {
            // hints = new HashMap<EncodeHintType, String>(2);
            // hints.put(EncodeHintType.CHARACTER_SET, encoding);
            // }
            Writer writer = null;
            if (border > 0) {
                writer = new QRCodeWriterX();
                ((QRCodeWriterX) writer).setZoneSize(border);
            } else {
                writer = new QRCodeWriter();
            }

            BitMatrix result = writer.encode(contents, BarcodeFormat.QR_CODE, w, w, hints);
            int width = result.getWidth();
            int height = result.getHeight();

            int pixelsize = w / width;
            if (pixelsize > w / height) {
                pixelsize = w / height;
            }

            int[] pixels = new int[w * w];
            // All are 0, or black, by default
            for (int y = 0; y < height; y++) {
                int offset = y * w * pixelsize;

                // scaling pixel height
                for (int pixelsizeHeight = 0; pixelsizeHeight < pixelsize; pixelsizeHeight++, offset += w) {
                    for (int x = 0; x < width; x++) {
                        int color = result.get(x, y) ? BLACK : WHITE;

                        // scaling pixel width
                        for (int pixelsizeWidth = 0; pixelsizeWidth < pixelsize; pixelsizeWidth++) {
                            pixels[offset + x * pixelsize + pixelsizeWidth] = color;
                        }
                    }
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(w, w, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, w, 0, 0, w, w);

            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String guessAppropriateEncoding(CharSequence contents) {
        // Very crude at the moment
        for (int i = 0; i < contents.length(); i++) {
            // Log.i("contents", i + "," + contents.charAt(i));
            if (contents.charAt(i) > 0xFF) {
                // Log.i("contents", "" + true);
                return "utf-8";
            }
        }
        return null;
    }

}
