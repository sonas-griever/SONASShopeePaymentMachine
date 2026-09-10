package sonas.griever.zxing;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.Gravity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android_serialport_api.SerialPort;
import griever.app.tools.GBitmap;
import griever.app.tools.GDate;
import griever.app.tools.GPatch;
import griever.app.tools.GTools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.fm.BaseFragment;
import sonas.griever.shopee.obj.SettleAccountingPack;
import sonas.griever.shopee.sys.params.ExtraSysParamPack;
import sonas.griever.sonas.obj.account.CashAccountData;
import sonas.griever.sonas.obj.account.CreditCardAccountData;
import sonas.griever.sonas.obj.account.EWalletAccountData;
import sonas.griever.sonas.paytool.obj.GlobalPaymentsA920;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.standard.service.DefSonasProtocol;
import sonas.griever.soyal.tool.ReaderTools;

public class EPSONPrinter {

    public static final String SPLIT_MSG = "------------------------------------------------------------------------------------------";
    public static final String ESCPOS_SPLIT_MSG = "------------------------------";
    public static final String ESCPOS_CASH_SPLIT_MSG = "===============================";

    public static class PrintPack implements WinPosObj {

        public int TotalLen;
        public Bitmap Bmp;
        public String WinPosMerNo;
        public List<ESCPOSString> mESCPOSList;

        public PrintPack(String mer_no) {
            WinPosMerNo = mer_no;
        }

        @Override
        public String getWinPosMerNo() {
            return WinPosMerNo;
        }

    }

    public static final int BOOKING_DETAIL = 550;
    public static final int BOOKING_DETAIL_V2 = 350;
    // + 100
    public static final int CHECK_IN_DETAIL = 1530;

    public static final int PRE_CHECK_IN_ABB_DETAIL = 1300;
    public static final int PRE_CHECK_IN_CARD_ONLY_DETAIL = 600;
    public static final int CO_LUGGAGE_DETAIL = 1000;
    public static final int PARKING_QRCODE_DETAIL = 650;

    public static boolean printBitmap(Socket client, Bitmap bmp) {
        try {
            if (client != null) {
                byte[] data = new byte[]{0x1B, 0x33, 0x00};
                OutputStream socketOut = client.getOutputStream();
                socketOut.write(data);
                data[0] = (byte) 0x00;
                data[1] = (byte) 0x00;
                data[2] = (byte) 0x00; //
                int pixelColor;
                byte[] escBmp = new byte[]{0x1B, 0x2A, 0x00, 0x00, 0x00};
                escBmp[2] = (byte) 0x21;
                // nL, nH
                escBmp[3] = (byte) (bmp.getWidth() % 256);
                escBmp[4] = (byte) (bmp.getWidth() / 256);
                for (int i = 0; i < bmp.getHeight() / 24 + 1; i++) {
                    socketOut.write(escBmp);
                    for (int j = 0; j < bmp.getWidth(); j++) {
                        for (int k = 0; k < 24; k++) {
                            if (((i * 24) + k) < bmp.getHeight()) {
                                pixelColor = bmp.getPixel(j, (i * 24) + k);
                                int r = Color.red(pixelColor);
                                // if (pixelColor != -1) {
                                if (r == 0
                                        || (r <= 200
                                        && Math.abs(r
                                        - Color.green(pixelColor)) < 10 && Math
                                        .abs(r - Color.blue(pixelColor)) < 10)) {
                                    data[k / 8] += (byte) (128 >> (k % 8));
                                }
                            }
                        }
                        socketOut.write(data);
                        data[0] = (byte) 0x00;
                        data[1] = (byte) 0x00;
                        data[2] = (byte) 0x00;
                    }
                    byte[] byte_send1 = new byte[2];
                    byte_send1[0] = 0x0d;
                    byte_send1[1] = 0x0a;
                    socketOut.write(byte_send1);
                }
                byte[] byte_send1 = new byte[2];
                byte_send1[0] = 0x0d;
                byte_send1[1] = 0x0a;
                socketOut.write(byte_send1);
                socketOut.write(new byte[]{(byte) 0x1d, (byte) 0x56,
                        (byte) 0x42, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                        (byte) 0x00, (byte) 0x00, (byte) 0x1d, (byte) 0x28,
                        (byte) 0x48, (byte) 0x06, (byte) 0x00, (byte) 0x30,
                        (byte) 0x30, (byte) 0x30, (byte) 0x30, (byte) 0x30,
                        (byte) 0x30});
                socketOut.flush();
                InputStream is = client.getInputStream();
                int len = is.read(new byte[16]);
                if (len > 0) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (client != null) {
                try {
                    client.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                client = null;
            }
        }
        return false;
    }

    public static boolean printBitmap(String ip, Bitmap bmp) {
        Socket client = null;
        try {
            client = DefSonasProtocol.CreateSocket(ip, 9100);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return printBitmap(client, bmp);
    }

    public static int getPrintTitleSize() {
        return MainActivity.instance.mExtraSysParamPack.getIntExtraSysParam(
                ExtraSysParamPack.PrintTitleSize, 44);
    }

    public static int getQRCodeH(Bitmap b, int h) {
        if (b.getHeight() > h) {
            return b.getHeight();
        } else {
            return h;
        }
    }

    /**
     * 小白單
     */
    public static PrintPack getSettleAccountingBmp(Object header, SettleAccountingPack o) {
        try {
            int w;
            int max_w = getMaxWdith();
            int default_h = 600;
            int max_h = default_h;

            int title_size = ICheckApplication.Param_CIDetailInfoPrintTitleSize;
            int content_size = ICheckApplication.Param_CIDetailInfoPrintContentSize;
            int title_line_h = title_size + 7;
            int content_line_h = content_size + 7;
            int content_row_h = content_size + 13;

            max_h += 3 * content_row_h;

            Paint p = new Paint();

            if (header != null) {
                if (header instanceof String) {
                    p.setTextSize(title_size);
                    List<EPSONString> title_list = getStringList(p, (String) header, title_line_h);
                    for (EPSONString temp_obj : title_list) {
                        max_h += temp_obj.Height;
                    }
                } else if (header instanceof Bitmap) {
                    Bitmap logo_bmp = (Bitmap) header;
                    max_h += logo_bmp.getHeight();
                    logo_bmp = null;
                }
            }

            p.setTextSize(content_size);

            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            p.setColor(Color.BLACK);
            int h = 0;
            p.setTextSize(title_size);
            // 旅店名稱或Logo
            if (header != null) {
                if (header instanceof String) {
                    p.setTextSize(title_size);
                    List<EPSONString> title_list = getStringList(p, (String) header, title_line_h);
                    for (EPSONString temp_obj : title_list) {
                        msg = temp_obj.Value;//
                        h += temp_obj.Height;
                        w = getTextWidth(msg, p);
                        canvas.drawText(msg, (max_w - w) / 2, h, p);
                    }

                } else if (header instanceof Bitmap) {
                    Bitmap logo_bmp = (Bitmap) header;
                    Paint bmp_paint = new Paint();
                    ColorMatrix colorMatrix = new ColorMatrix();
                    colorMatrix.setSaturation(0f);
                    ColorMatrixColorFilter colorMatrixColorFilter = new ColorMatrixColorFilter(colorMatrix);
                    bmp_paint.setColorFilter(colorMatrixColorFilter);
                    canvas.drawBitmap(logo_bmp, (max_w - logo_bmp.getWidth()) / 2, h, bmp_paint);
                    h += logo_bmp.getHeight();
                    bmp_paint = null;
                    logo_bmp = null;
                }
            }

            p.setTextSize(title_size);

            msg = "清帳總表";
            h += title_line_h;
            w = getTextWidth(msg, p);
            canvas.drawText(msg, (max_w - w) / 2, h, p);


            h += content_row_h;

            p.setTextSize(content_size);


            msg = "硬幣1元";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.Coin1Amount + "個";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "硬幣5元";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.Coin5Amount + "個";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "硬幣10元";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.Coin10Amount + "個";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "硬幣50元";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.Coin50Amount + "個";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "循環收鈔錢箱100";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.UBABill100Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "循環收鈔錢箱500";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.UBABill500Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "循環收鈔錢箱1000";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.UBABill1000Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);


            msg = "備用收鈔錢箱100";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.DBVBill100Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "備用收鈔錢箱500";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.DBVBill500Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "備用收鈔錢箱1000";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.DBVBill1000Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "備用找鈔箱1";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.F53Box1Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "備用找鈔箱2";
            h += content_row_h;
            drawText(canvas, p, msg, h);
            msg = o.F53Box2Amount + "張";
            w = getTextWidth(msg, p);
            drawText(canvas, p, msg, h, Gravity.RIGHT);

//            msg = SPLIT_MSG;//
//            h += content_row_h;
//            w = getTextWidth(msg, p);
//            canvas.drawText(msg, (max_w - w) / 2, h, p);
//            h += content_row_h;

            p.setTextSize(20);

            h += 15;

            // 列印時間
            p.setTextSize(14);
            msg = GDate.GetDateTime();//
            h += content_row_h;
            w = getTextWidth(msg, p);
            canvas.drawText(msg, (max_w - w) / 2, h, p);

//            p.setTextSize(12);
//            canvas.drawCircle(max_w / 2, max_h - 1, 1, p);


            PrintPack pack = new PrintPack(ICheckApplication.getMerchantTradeNo());
            pack.TotalLen = h;
            pack.Bmp = bmp;

            return pack;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static PrintPack getSettleAccountingTypeBmp(Object header, SettleAccountingPack o, int type) {
        try {
            int w;
            int max_w = getMaxWdith();
            int max_h = 400;

            switch (type) {
                case SettleAccountingPack.TYPE_DEVICE_COIN_DISPENSE:
                    max_h = 380;
                    break;
                case SettleAccountingPack.TYPE_DEVICE_UBA:
                    max_h = 330;
                    break;
                case SettleAccountingPack.TYPE_DEVICE_DBV:
                    max_h = 330;
                    break;
                case SettleAccountingPack.TYPE_DEVICE_F53:
                    max_h = 280;
                    break;
            }

            int title_size = ICheckApplication.Param_CIDetailInfoPrintTitleSize;
            int content_size = ICheckApplication.Param_CIDetailInfoPrintContentSize;
            int title_line_h = title_size + 7;
            int content_line_h = content_size + 7;
            int content_row_h = content_size + 13;

            max_h += 3 * content_row_h;

            Paint p = new Paint();

            if (header != null) {
                if (header instanceof String) {
                    p.setTextSize(title_size);
                    List<EPSONString> title_list = getStringList(p, (String) header, title_line_h);
                    for (EPSONString temp_obj : title_list) {
                        max_h += temp_obj.Height;
                    }
                } else if (header instanceof Bitmap) {
                    Bitmap logo_bmp = (Bitmap) header;
                    max_h += logo_bmp.getHeight();
                    logo_bmp = null;
                }
            }

            p.setTextSize(content_size);

            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            p.setColor(Color.BLACK);
            int h = 0;
            p.setTextSize(title_size);
            // 旅店名稱或Logo
            if (header != null) {
                if (header instanceof String) {
                    p.setTextSize(title_size);
                    List<EPSONString> title_list = getStringList(p, (String) header, title_line_h);
                    for (EPSONString temp_obj : title_list) {
                        msg = temp_obj.Value;//
                        h += temp_obj.Height;
                        w = getTextWidth(msg, p);
                        canvas.drawText(msg, (max_w - w) / 2, h, p);
                    }

                } else if (header instanceof Bitmap) {
                    Bitmap logo_bmp = (Bitmap) header;
                    Paint bmp_paint = new Paint();
                    ColorMatrix colorMatrix = new ColorMatrix();
                    colorMatrix.setSaturation(0f);
                    ColorMatrixColorFilter colorMatrixColorFilter = new ColorMatrixColorFilter(colorMatrix);
                    bmp_paint.setColorFilter(colorMatrixColorFilter);
                    canvas.drawBitmap(logo_bmp, (max_w - logo_bmp.getWidth()) / 2, h, bmp_paint);
                    h += logo_bmp.getHeight();
                    bmp_paint = null;
                    logo_bmp = null;
                }
            }

            p.setTextSize(title_size);
            switch (type) {
                case SettleAccountingPack.TYPE_DEVICE_COIN_DISPENSE:
                    msg = "硬幣機";
                    h += title_line_h;
                    w = getTextWidth(msg, p);
                    canvas.drawText(msg, (max_w - w) / 2, h, p);
                    break;
                case SettleAccountingPack.TYPE_DEVICE_UBA:
                    msg = "循環收鈔機";
                    h += title_line_h;
                    w = getTextWidth(msg, p);
                    canvas.drawText(msg, (max_w - w) / 2, h, p);
                    break;
                case SettleAccountingPack.TYPE_DEVICE_DBV:
                    msg = "備用收鈔機";
                    h += title_line_h;
                    w = getTextWidth(msg, p);
                    canvas.drawText(msg, (max_w - w) / 2, h, p);
                    break;
                case SettleAccountingPack.TYPE_DEVICE_F53:
                    msg = "備用找鈔機";
                    h += title_line_h;
                    w = getTextWidth(msg, p);
                    canvas.drawText(msg, (max_w - w) / 2, h, p);
                    break;
            }

            h += content_row_h;
            p.setTextSize(content_size);

            switch (type) {
                case SettleAccountingPack.TYPE_DEVICE_COIN_DISPENSE:
                    msg = "硬幣1元";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.Coin1Amount + "個";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "硬幣5元";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.Coin5Amount + "個";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "硬幣10元";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.Coin10Amount + "個";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "硬幣50元";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.Coin50Amount + "個";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);
                    break;
                case SettleAccountingPack.TYPE_DEVICE_UBA:
                    msg = "循環收鈔錢箱100";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.UBABill100Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "循環收鈔錢箱500";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.UBABill500Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "循環收鈔錢箱1000";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.UBABill1000Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);
                    break;
                case SettleAccountingPack.TYPE_DEVICE_DBV:
                    msg = "備用收鈔錢箱100";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.DBVBill100Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "備用收鈔錢箱500";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.DBVBill500Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "備用收鈔錢箱1000";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.DBVBill1000Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);
                    break;
                case SettleAccountingPack.TYPE_DEVICE_F53:
                    msg = "備用找鈔箱1";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.F53Box1Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);

                    msg = "備用找鈔箱2";
                    h += content_row_h;
                    drawText(canvas, p, msg, h);
                    msg = o.F53Box2Amount + "張";
                    w = getTextWidth(msg, p);
                    drawText(canvas, p, msg, h, Gravity.RIGHT);
                    break;
            }

//            msg = SPLIT_MSG;//
//            h += content_row_h;
//            w = getTextWidth(msg, p);
//            canvas.drawText(msg, (max_w - w) / 2, h, p);
//            h += content_row_h;

            p.setTextSize(20);

            h += 15;

            // 列印時間
            p.setTextSize(14);
            msg = GDate.GetDateTime();//
            h += content_row_h;
            w = getTextWidth(msg, p);
            canvas.drawText(msg, (max_w - w) / 2, h, p);

//            p.setTextSize(12);
//            canvas.drawCircle(max_w / 2, max_h - 1, 1, p);

            PrintPack pack = new PrintPack(ICheckApplication.getMerchantTradeNo());
            pack.TotalLen = h;
            pack.Bmp = bmp;

            return pack;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static PrintPack getExInformationBmp(Object header, String title, String notice) {
        return getExInformationBmp(header, title, notice, true);
    }

    /**
     * 小白單
     */
    public static PrintPack getExInformationBmp(Object header, String title, String notice, boolean print_qr_code) {
        try {
            int w;
            int max_w = getMaxWdith();
            int default_h = 300;
            int max_h = default_h;

            int title_size = ICheckApplication.Param_CIDetailInfoPrintTitleSize;
            int content_size = ICheckApplication.Param_CIDetailInfoPrintContentSize;
            int title_line_h = title_size + 7;
            int content_line_h = content_size + 7;
            int content_row_h = content_size + 13;

            max_h += 3 * content_row_h;

            Paint p = new Paint();

            if (header != null) {
                if (header instanceof String) {
                    p.setTextSize(title_size);
                    List<EPSONString> title_list = getStringList(p, (String) header, title_line_h);
                    for (EPSONString temp_obj : title_list) {
                        max_h += temp_obj.Height;
                    }
                } else if (header instanceof Bitmap) {
                    Bitmap logo_bmp = (Bitmap) header;
                    max_h += logo_bmp.getHeight();
                    logo_bmp = null;
                }
            }

            p.setTextSize(content_size);
            List<EPSONString> list = getStringList(p, notice, content_line_h);
            if (list != null) {
                for (EPSONString es : list) {
                    max_h += es.Height;
                }
            }
            p.setTextSize(content_size);
            List<EPSONString> list2 = getStringList(p, title, content_line_h);
            if (list2 != null) {
                for (EPSONString es : list2) {
                    max_h += es.Height;
                }
            }

            Bitmap qr_code_memo = null;
            if (print_qr_code) {
                qr_code_memo = BaseFragment.getQRCodeBitmap();
                if (qr_code_memo != null) {
                    max_h += getQRCodeH(qr_code_memo, 180) - 180;
                } else {
//                    max_h += 180;
                }
            }

            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            p.setColor(Color.BLACK);
            int h = 0;
            p.setTextSize(title_size);
            // 旅店名稱或Logo
            if (header != null) {
                if (header instanceof String) {
                    p.setTextSize(title_size);
                    List<EPSONString> title_list = getStringList(p, (String) header, title_line_h);
                    for (EPSONString temp_obj : title_list) {
                        msg = temp_obj.Value;//
                        h += temp_obj.Height;
                        w = getTextWidth(msg, p);
                        canvas.drawText(msg, (max_w - w) / 2, h, p);
                    }

                } else if (header instanceof Bitmap) {
                    Bitmap logo_bmp = (Bitmap) header;
                    Paint bmp_paint = new Paint();
                    ColorMatrix colorMatrix = new ColorMatrix();
                    colorMatrix.setSaturation(0f);
                    ColorMatrixColorFilter colorMatrixColorFilter = new ColorMatrixColorFilter(colorMatrix);
                    bmp_paint.setColorFilter(colorMatrixColorFilter);
                    canvas.drawBitmap(logo_bmp, (max_w - logo_bmp.getWidth()) / 2, h, bmp_paint);
                    h += logo_bmp.getHeight();
                    bmp_paint = null;
                    logo_bmp = null;
                }
            }


            if (list2 != null) {
                p.setTextSize(content_size);
                msg = SPLIT_MSG;//
                h += content_row_h;
                w = getTextWidth(msg, p);
                canvas.drawText(msg, (max_w - w) / 2, h, p);
                p.setTextSize(content_size);
                for (EPSONString es : list2) {
                    switch (es.Type) {
                        case EPSONString.TYPE_QRCODE: {
                            h += 5;
                            Bitmap qr_code = QRCodeGenerate.generateQRCode(
                                    es.Value, 200, 0);
                            canvas.drawBitmap(qr_code,
                                    (max_w - qr_code.getWidth()) / 2, h, null);
                            h += es.Height;
                            h += 5;
                            break;
                        }
                        case EPSONString.TYPE_IMAGE: {
                            Paint mpaint = new Paint(); // 建立畫筆
                            mpaint.setDither(true); // 獲取跟清晰的圖像採樣
                            mpaint.setFilterBitmap(true);// 過濾一些
                            // mpaint.setAlpha(100);
                            h += 15;
                            int b_w = es.Image.getWidth();
                            int b_h = es.Image.getHeight();
                            if (b_w > max_w) {
                                float s_rate = ((float) max_w) / b_w;
                                b_w = (int) (b_w * s_rate);
                                b_h = (int) (b_h * s_rate);
                            }
                            int last_x = (max_w - b_w) / 2;
                            Rect dstRectForRender = new Rect(last_x, h, last_x
                                    + b_w, b_h + h);
                            canvas.drawBitmap(es.Image, null, dstRectForRender,
                                    mpaint);
                            h += es.Height;
                            h += 15;
                            break;
                        }
                        default:
                            h += es.Height;
                            msg = es.Value;
                            canvas.drawText(msg, 0, h, p);
                            break;
                    }
                }
            }

            if (list != null) {
                p.setTextSize(content_size);
                msg = SPLIT_MSG;//
                h += content_row_h;
                w = getTextWidth(msg, p);
                canvas.drawText(msg, (max_w - w) / 2, h, p);
                h += 5;
                p.setTextSize(content_size);
                for (EPSONString es : list) {
                    switch (es.Type) {
                        case EPSONString.TYPE_QRCODE: {
                            h += 5;
                            Bitmap qr_code = QRCodeGenerate.generateQRCode(
                                    es.Value, 200, 0);
                            canvas.drawBitmap(qr_code,
                                    (max_w - qr_code.getWidth()) / 2, h, null);
                            h += es.Height;
                            h += 5;
                            break;
                        }
                        case EPSONString.TYPE_IMAGE: {
                            Paint mpaint = new Paint(); // 建立畫筆
                            mpaint.setDither(true); // 獲取跟清晰的圖像採樣
                            mpaint.setFilterBitmap(true);// 過濾一些
                            // mpaint.setAlpha(100);
                            h += 15;
                            int b_w = es.Image.getWidth();
                            int b_h = es.Image.getHeight();
                            if (b_w > max_w) {
                                float s_rate = ((float) max_w) / b_w;
                                b_w = (int) (b_w * s_rate);
                                b_h = (int) (b_h * s_rate);
                            }
                            int last_x = (max_w - b_w) / 2;
                            Rect dstRectForRender = new Rect(last_x, h, last_x
                                    + b_w, b_h + h);
                            canvas.drawBitmap(es.Image, null, dstRectForRender,
                                    mpaint);
                            h += es.Height;
                            h += 15;
                            break;
                        }
                        default:
                            h += es.Height;
                            msg = es.Value;
                            canvas.drawText(msg, 0, h, p);
                            break;
                    }
                }
            }
            msg = SPLIT_MSG;//
            h += content_row_h;
            w = getTextWidth(msg, p);
            canvas.drawText(msg, (max_w - w) / 2, h, p);
            h += content_row_h;

            p.setTextSize(20);
//            if (MainActivity.instance.mExtraSysParamPack.getBoolExtraSysParam(
//                    ExtraSysParamPack.PrintSONASBuild, true)) {
//                msg = "本系統由松山科技研發股份有限公司建置";//
//                w = getTextWidth(msg, p);
//                canvas.drawText(msg, (max_w - w) / 2, h, p);
//            }
            h += 15;

            if (qr_code_memo != null) {
                canvas.drawBitmap(qr_code_memo, (max_w - qr_code_memo.getWidth()) / 2, h,
                        null);
                h += getQRCodeH(qr_code_memo, 180);
            } else {
                h += 180;
            }


            // 列印時間
            p.setTextSize(14);
            msg = GDate.GetDateTime();//
            w = getTextWidth(msg, p);
            canvas.drawText(msg, (max_w - w) / 2, max_h - 20, p);

            p.setTextSize(12);
            canvas.drawCircle(max_w / 2, max_h - 1, 1, p);


            PrintPack pack = new PrintPack(ICheckApplication.getMerchantTradeNo());
            pack.TotalLen = h;
            pack.Bmp = bmp;

            return pack;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void drawText(Canvas canvas, Paint p, String msg, int h) {
        drawText(canvas, p, msg, h, Gravity.LEFT);
    }

    public static boolean PrintLog = false;

    public static int getMaxWdith() {
        switch (ICheckApplication.Param_PrinterPaperWidth) {
            case KioskSys.PRINTER_PAPER_WIDTH_80:
                return 520;
            case KioskSys.PRINTER_PAPER_WIDTH_57:
            default:
                return 400;
        }
    }

    public static void drawText(Canvas canvas, Paint p, String msg, int h, int gravity) {
        int max_w = getMaxWdith();
        int x = 5;
        int w = getTextWidth(msg, p);
        switch (gravity) {
            case Gravity.RIGHT:
                x += max_w - w - 30;
                break;
            case Gravity.CENTER:
                x += (max_w - w) / 2;
                break;
            case Gravity.LEFT:
            default:
                break;
        }
        if (PrintLog) {
            System.out.println("draw:" + msg + " x:" + x + " w:" + w + " h:" + h);
        }
        canvas.drawText(msg, x, h, p);
    }


    /**
     * 台新信用卡機結帳
     */
    public static PrintPack getCCSettlePrintPack(String print_info) {
        try {
            String[] info = print_info.split("\r\n");

            List<EPSONString> e_list = parseTaishinS300(info);

            PrintPack pack_obj = new PrintPack(ICheckApplication.getMerchantTradeNo());

            int w;
            int max_w = getMaxWdith() - 20;
            int max_h = 100;

            if (e_list != null) {
                for (EPSONString t_obj : e_list) {
                    max_h += t_obj.Height;
                }
            }

            pack_obj.TotalLen = max_h;

            Paint p = new Paint();
            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h,
                    Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            p.setColor(Color.BLACK);

            int h = 0;

            p.setTextSize(40);
            msg = "台新銀行";
            h += 50;
            w = getTextWidth(msg, p);
            canvas.drawText(msg, (max_w - w) / 2, h, p);

            h += 10;

            if (e_list != null) {
                for (EPSONString t_obj : e_list) {
                    h += t_obj.Height;
                    msg = t_obj.Value;
                    p.setFakeBoldText(t_obj.isBold);
                    p.setTextSize(t_obj.TextSize);
                    drawText(canvas, p, msg, h, t_obj.TextGravity);
                }
            }

            p.setTextSize(12);
            canvas.drawCircle(max_w / 2, max_h - 1, 1, p);

            pack_obj.Bmp = bmp;

            return pack_obj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 現金關帳明細
     */
    public static PrintPack getCashAccountDataPrintPack(List<CashAccountData> list) {
        try {
            float text_times = 1.0f;
            PrintPack pack_obj = new PrintPack(
                    ICheckApplication.getMerchantTradeNo());
            int w;
            int max_w = getMaxWdith() - 20;
            int max_h = 1050;// 29個

            final int h_space = 34;

            boolean is_print_0 = true;

            int r_bill_2000 = 0;
            int r_bill_1000 = 0;
            int r_bill_500 = 0;
            int r_bill_200 = 0;
            int r_bill_100 = 0;

            int d_bill_1000 = 0;
            int d_bill_500 = 0;
            int d_bill_200 = 0;
            int d_bill_100 = 0;

            int coin_50 = 0;
            int coin_10 = 0;
            int coin_5 = 0;
            int coin_1 = 0;

            CashAccountData obj = list.get(0);
            for (CashAccountData t_obj : list) {

                boolean is_negative = false;
                switch (t_obj.TransType) {
                    case CashAccountData.TYPE_DISPENSE_BILL:
                    case CashAccountData.TYPE_DISPENSE_COIN:
                    case CashAccountData.TYPE_BACK_COIN:
                    case CashAccountData.TYPE_BILL_RECEIVE_BACK:
                    case CashAccountData.TYPE_BILL_DISPENSE_BACK:
                        is_negative = true;
                        break;
                }

                int fix = is_negative ? -1 : 1;

                switch (t_obj.TransType) {
                    case CashAccountData.TYPE_RECEIVE_BILL:
                    case CashAccountData.TYPE_BILL_RECEIVE_STORE:
                    case CashAccountData.TYPE_BILL_RECEIVE_BACK:
                        r_bill_2000 += t_obj.Bill_2000 * fix;
                        r_bill_1000 += t_obj.Bill_1000 * fix;
                        r_bill_500 += t_obj.Bill_500 * fix;
                        r_bill_200 += t_obj.Bill_200 * fix;
                        r_bill_100 += t_obj.Bill_100 * fix;
                        break;
                    case CashAccountData.TYPE_DISPENSE_BILL:
                    case CashAccountData.TYPE_BILL_DISPENSE_STORE:
                    case CashAccountData.TYPE_BILL_DISPENSE_BACK:
                        d_bill_1000 += t_obj.Bill_1000 * fix;
                        d_bill_500 += t_obj.Bill_500 * fix;
                        d_bill_200 += t_obj.Bill_200 * fix;
                        d_bill_100 += t_obj.Bill_100 * fix;
                        break;
                    case CashAccountData.TYPE_RECEIVE_COIN:
                    case CashAccountData.TYPE_DISPENSE_COIN:
                    case CashAccountData.TYPE_STORE_COIN:
                    case CashAccountData.TYPE_BACK_COIN:
                        coin_50 += t_obj.Coin_50 * fix;
                        coin_10 += t_obj.Coin_10 * fix;
                        coin_5 += t_obj.Coin_5 * fix;
                        coin_1 += t_obj.Coin_1 * fix;
                        break;
                }
            }

            int r_bill_total = 0;
            int d_bill_total = 0;
            int coin_total = 0;
            int total_sum = 0;

            r_bill_total += r_bill_2000 * 2000;
            r_bill_total += r_bill_1000 * 1000;
            r_bill_total += r_bill_500 * 500;
            r_bill_total += r_bill_200 * 200;
            r_bill_total += r_bill_100 * 100;

            d_bill_total += d_bill_1000 * 1000;
            d_bill_total += d_bill_500 * 500;
            d_bill_total += d_bill_200 * 200;
            d_bill_total += d_bill_100 * 100;

            coin_total += coin_50 * 50;
            coin_total += coin_10 * 10;
            coin_total += coin_5 * 5;
            coin_total += coin_1 * 1;

            total_sum = r_bill_total + d_bill_total + coin_total;

            // if (r_bill_2000 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (r_bill_1000 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (r_bill_500 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (r_bill_100 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            //
            // if (d_bill_1000 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (d_bill_500 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (d_bill_100 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            //
            // if (coin_50 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (coin_10 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (coin_5 != 0 || is_print_0) {
            // max_h += h_space;
            // }
            // if (coin_1 != 0 || is_print_0) {
            // max_h += h_space;
            // }

            pack_obj.TotalLen = max_h;
            Paint p = new Paint();

            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h,
                    Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            p.setColor(Color.BLACK);

            int h = 0;
            // p.setTextSize(48 * text_times);

            String pre = "";

            p.setTextSize(24 * text_times);
            switch (obj.TransType) {
                case CashAccountData.TYPE_BILL_RECEIVE_STORE:
                case CashAccountData.TYPE_BILL_RECEIVE_BACK:
                case CashAccountData.TYPE_BILL_DISPENSE_STORE:
                case CashAccountData.TYPE_BILL_DISPENSE_BACK:
                case CashAccountData.TYPE_STORE_COIN:
                case CashAccountData.TYPE_BACK_COIN:
                    msg = "現金異動明細";
                    pre = "異動";
                    break;
                default:
                    msg = "訂單編號：" + obj.OrderNo + "(" + obj.RoomNo + ")";//
                    pre = "交易";
                    break;
            }
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "開帳序號：" + obj.AccountNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = pre + "時間：" + obj.TransDatetime.replace("-", "/");//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "交易序號：" + obj.AccountSerialNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "列印時間：" + GDate.GetDateTime("/", ":").substring(0, 16);//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "==================================";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            /** 紙鈔收入模組 */
            msg = "紙鈔收入模組";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "-2000元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = r_bill_2000 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (r_bill_2000 * 2000) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-1000元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = r_bill_1000 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (r_bill_1000 * 1000) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-500元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = r_bill_500 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (r_bill_500 * 500) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-200元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = r_bill_200 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (r_bill_200 * 200) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-100元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = r_bill_100 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (r_bill_100 * 100) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "小計 " + r_bill_total + "元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            /** 紙鈔找鈔模組 */
            h += h_space;
            msg = "紙鈔找鈔模組";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "-1000元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = d_bill_1000 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (d_bill_1000 * 1000) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-500元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = d_bill_500 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (d_bill_500 * 500) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-100元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = d_bill_100 + "張";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (d_bill_100 * 100) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "小計 " + d_bill_total + "元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            /***/
            h += h_space;
            msg = "硬幣收付模組";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "-50元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = coin_50 + "枚";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (coin_50 * 50) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-10元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = coin_10 + "枚";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (coin_10 * 10) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-5元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = coin_5 + "枚";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (coin_5 * 5) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "-1元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);
            msg = coin_1 + "枚";//
            drawText(canvas, p, msg, h, Gravity.CENTER);
            msg = (coin_1 * 1) + "元";//
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            msg = "小計 " + coin_total + "元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h, Gravity.RIGHT);

            h += h_space * text_times;
            msg = "總計";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "現　金 " + String.valueOf(total_sum) + "元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "==================================";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            p.setTextSize(12);
            canvas.drawCircle(max_w / 2, max_h - 1, 1, p);

            pack_obj.Bmp = bmp;
            return pack_obj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static int getESCPOSX(int gravity) {
        switch (gravity) {
            case Gravity.CENTER:
                return 150;
            case Gravity.RIGHT:
                return 260;
            default:
                return 0;
        }
    }

    /**
     * 現金關帳明細EPOS
     */
    public static PrintPack getCashAccountDataESCPOSPrintPack(List<CashAccountData> list) {
        try {
            PrintPack pack_obj = new PrintPack(ICheckApplication.getMerchantTradeNo());
            int w;
            int max_w = getMaxWdith() - 20;
            String msg = null;

            int center_x = getESCPOSX(Gravity.CENTER);
            int right_x = getESCPOSX(Gravity.RIGHT);

            pack_obj.mESCPOSList = new ArrayList<ESCPOSString>();

            int r_bill_2000 = 0;
            int r_bill_1000 = 0;
            int r_bill_500 = 0;
            int r_bill_200 = 0;
            int r_bill_100 = 0;

            int d_bill_1000 = 0;
            int d_bill_500 = 0;
            int d_bill_200 = 0;
            int d_bill_100 = 0;

            int coin_50 = 0;
            int coin_10 = 0;
            int coin_5 = 0;
            int coin_1 = 0;

            CashAccountData obj = list.get(0);
            for (CashAccountData t_obj : list) {

                boolean is_negative = false;
                switch (t_obj.TransType) {
                    case CashAccountData.TYPE_DISPENSE_BILL:
                    case CashAccountData.TYPE_DISPENSE_COIN:
                    case CashAccountData.TYPE_BACK_COIN:
                    case CashAccountData.TYPE_BILL_RECEIVE_BACK:
                    case CashAccountData.TYPE_BILL_DISPENSE_BACK:
                        is_negative = true;
                        break;
                }

                int fix = is_negative ? -1 : 1;

                switch (t_obj.TransType) {
                    case CashAccountData.TYPE_RECEIVE_BILL:
                    case CashAccountData.TYPE_BILL_RECEIVE_STORE:
                    case CashAccountData.TYPE_BILL_RECEIVE_BACK:
                        r_bill_2000 += t_obj.Bill_2000 * fix;
                        r_bill_1000 += t_obj.Bill_1000 * fix;
                        r_bill_500 += t_obj.Bill_500 * fix;
                        r_bill_200 += t_obj.Bill_200 * fix;
                        r_bill_100 += t_obj.Bill_100 * fix;
                        break;
                    case CashAccountData.TYPE_DISPENSE_BILL:
                    case CashAccountData.TYPE_BILL_DISPENSE_STORE:
                    case CashAccountData.TYPE_BILL_DISPENSE_BACK:
                        d_bill_1000 += t_obj.Bill_1000 * fix;
                        d_bill_500 += t_obj.Bill_500 * fix;
                        d_bill_200 += t_obj.Bill_200 * fix;
                        d_bill_100 += t_obj.Bill_100 * fix;
                        break;
                    case CashAccountData.TYPE_RECEIVE_COIN:
                    case CashAccountData.TYPE_DISPENSE_COIN:
                    case CashAccountData.TYPE_STORE_COIN:
                    case CashAccountData.TYPE_BACK_COIN:
                        coin_50 += t_obj.Coin_50 * fix;
                        coin_10 += t_obj.Coin_10 * fix;
                        coin_5 += t_obj.Coin_5 * fix;
                        coin_1 += t_obj.Coin_1 * fix;
                        break;
                }
            }

            int r_bill_total = 0;
            int d_bill_total = 0;
            int coin_total = 0;
            int total_sum = 0;

            r_bill_total += r_bill_2000 * 2000;
            r_bill_total += r_bill_1000 * 1000;
            r_bill_total += r_bill_500 * 500;
            r_bill_total += r_bill_200 * 200;
            r_bill_total += r_bill_100 * 100;

            d_bill_total += d_bill_1000 * 1000;
            d_bill_total += d_bill_500 * 500;
            d_bill_total += d_bill_200 * 200;
            d_bill_total += d_bill_100 * 100;

            coin_total += coin_50 * 50;
            coin_total += coin_10 * 10;
            coin_total += coin_5 * 5;
            coin_total += coin_1 * 1;

            total_sum = r_bill_total + d_bill_total + coin_total;

            String pre = "";

            switch (obj.TransType) {
                case CashAccountData.TYPE_BILL_RECEIVE_STORE:
                case CashAccountData.TYPE_BILL_RECEIVE_BACK:
                case CashAccountData.TYPE_BILL_DISPENSE_STORE:
                case CashAccountData.TYPE_BILL_DISPENSE_BACK:
                case CashAccountData.TYPE_STORE_COIN:
                case CashAccountData.TYPE_BACK_COIN:
                    msg = "現金異動明細";
                    pre = "異動";
                    break;
                default:
                    msg = "訂單編號：" + obj.OrderNo + "(" + obj.RoomNo + ")";//
                    pre = "交易";
                    break;
            }
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = "開帳序號：" + obj.AccountNo;//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = pre + "時間：" + obj.TransDatetime.replace("-", "/");//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = "交易序號：" + obj.AccountSerialNo;//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = "列印時間：" + GDate.GetDateTime("/", ":").substring(0, 16);//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = ESCPOS_CASH_SPLIT_MSG;//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            /** 紙鈔收入模組 */
            msg = "紙鈔收入模組";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = "-2000元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = r_bill_2000 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (r_bill_2000 * 2000) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-1000元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = r_bill_1000 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (r_bill_1000 * 1000) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-500元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = r_bill_500 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (r_bill_500 * 500) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-200元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = r_bill_200 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (r_bill_200 * 200) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-100元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = r_bill_100 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (r_bill_100 * 100) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "小計 " + r_bill_total + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            /** 紙鈔找鈔模組 */
            pack_obj.mESCPOSList.add(new ESCPOSString(null));
            msg = "紙鈔找鈔模組";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = "-1000元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = d_bill_1000 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (d_bill_1000 * 1000) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-500元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = d_bill_500 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (d_bill_500 * 500) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-100元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = d_bill_100 + "張";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (d_bill_100 * 100) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "小計 " + d_bill_total + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            /***/
            pack_obj.mESCPOSList.add(new ESCPOSString(null));
            msg = "硬幣收付模組";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = "-50元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = coin_50 + "枚";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (coin_50 * 50) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-10元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = coin_10 + "枚";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (coin_10 * 10) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-5元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = coin_5 + "枚";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (coin_5 * 5) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "-1元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setSkipLine(true));
            msg = coin_1 + "枚";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(center_x).setSkipLine(true));
            msg = (coin_1 * 1) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            msg = "小計 " + coin_total + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg).setX(right_x));

            pack_obj.mESCPOSList.add(new ESCPOSString(null));
            msg = "總計";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = "現　金 " + String.valueOf(total_sum) + "元";//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            msg = ESCPOS_CASH_SPLIT_MSG;//
            pack_obj.mESCPOSList.add(new ESCPOSString(msg));

            return pack_obj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    /**
     * 信用卡關帳明細
     */
    public static PrintPack getCreditCardAccountDataPrintPack(List<CreditCardAccountData> list) {
        try {
            float text_times = 1.0f;
            PrintPack pack_obj = new PrintPack(
                    ICheckApplication.getMerchantTradeNo());
            int w;
            int max_w = getMaxWdith() - 20;
            int max_h = 670;// 目前19個 h_space*次數再取整數

            final int h_space = 34;

            pack_obj.TotalLen = max_h;
            Paint p = new Paint();

            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h,
                    Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            p.setColor(Color.BLACK);

            int h = 0;
            // p.setTextSize(48 * text_times);

            CreditCardAccountData obj = list.get(0);

            p.setTextSize(24 * text_times);

            msg = "訂單編號：" + obj.OrderNo + "(" + obj.RoomNo + ")";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "開帳序號：" + obj.AccountNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "交易時間：" + obj.TransDatetime.replace("-", "/");//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "交易序號：" + obj.AccountSerialNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "列印時間：" + GDate.GetDateTime("/", ":").substring(0, 16);//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "==================================";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "簽單序號：" + obj.ReceiptNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            msg = "卡 　 別：" + obj.CardType;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            msg = "授 權 碼：" + obj.ApprovalNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            String cc_no = obj.CardNo;
            if (cc_no != null && cc_no.length() >= 13) {
                try {
                    cc_no = cc_no.substring(0, 6) + "******"
                            + cc_no.substring(12, cc_no.length());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            msg = "信用卡號：" + cc_no;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            switch (obj.TransType) {
                case CreditCardAccountData.SALE:
                    msg = "交易別：" + "一般交易";//
                    break;
                case CreditCardAccountData.CANCEL:
                    msg = "交易別：" + "取消交易";//
                    break;
                default:
                    msg = "交易別：" + obj.TransType;//
                    break;
            }
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            msg = "總計";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "信用卡 " + BaseFragment.convMoney(obj.getPrice()) + "元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "==================================";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            p.setTextSize(12);
            canvas.drawCircle(max_w / 2, max_h - 1, 1, p);

            pack_obj.Bmp = bmp;
            return pack_obj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 電子錢包關帳明細
     */
    public static PrintPack getEWalletAccountDataPrintPack(List<EWalletAccountData> list) {
        try {
            float text_times = 1.0f;
            PrintPack pack_obj = new PrintPack(
                    ICheckApplication.getMerchantTradeNo());
            int w;
            int max_w = getMaxWdith() - 20;
            int max_h = 670;// 目前19個 h_space*次數再取整數

            final int h_space = 34;

            pack_obj.TotalLen = max_h;
            Paint p = new Paint();

            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h,
                    Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            p.setColor(Color.BLACK);

            int h = 0;
            // p.setTextSize(48 * text_times);

            EWalletAccountData obj = list.get(0);

            p.setTextSize(24 * text_times);

            msg = "訂單編號：" + obj.OrderNo + "(" + obj.RoomNo + ")";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "開帳序號：" + obj.AccountNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "交易時間：" + obj.TransDatetime.replace("-", "/");//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "交易序號：" + obj.AccountSerialNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "列印時間：" + GDate.GetDateTime("/", ":").substring(0, 16);//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "==================================";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "交易單號：" + obj.TransNo;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            msg = "交易閘道：" + obj.Gateway;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            msg = "終端機代號：" + obj.TerminalID;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            String barcode = obj.Barcode;
            if (barcode != null && barcode.length() >= 4) {
                try {
                    barcode = barcode.substring(0, 4)
                            + GPatch.patchChar("", barcode.substring(4)
                            .length(), "*");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            msg = "條 　 碼：" + barcode;//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            switch (obj.TransType) {
                case CreditCardAccountData.SALE:
                    msg = "交易別：" + "一般交易";//
                    break;
                case CreditCardAccountData.CANCEL:
                    msg = "交易別：" + "取消交易";//
                    break;
                default:
                    msg = "交易別：" + obj.TransType;//
                    break;
            }
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            h += h_space * text_times;

            msg = "總計";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "電子錢包 " + String.valueOf(obj.Price) + "元";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            msg = "==================================";//
            h += h_space * text_times;
            drawText(canvas, p, msg, h);

            p.setTextSize(12);
            canvas.drawCircle(max_w / 2, max_h - 1, 1, p);

            pack_obj.Bmp = bmp;
            return pack_obj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static int getTextWidth(String str, Paint p) {
        Rect bounds = new Rect();
        p.getTextBounds(str, 0, str.length(), bounds);
        return bounds.width();
    }

    public static String getStr(String str) {
        if (str == null)
            return "";
        return str;
    }

    public static void printRow(GlobalPaymentsA920.SettleRow o, Canvas canvas, Paint p, int h) {
        String msg = null;
        int max_w = getMaxWdith() - 20;

        msg = o.Name;//
        drawText(canvas, p, msg, h);

        msg = String.valueOf(o.Count);//
        int w = getTextWidth(msg, p);
        canvas.drawText(msg, (max_w - w) / 2, h, p);
        msg = BaseFragment.getCurrency() + GTools.formatDecimalStr(o.Total, 2);//
        drawText(canvas, p, msg, h, Gravity.RIGHT);
    }

    public static PrintPack getTS300PrintPack(String print_infomation) {
        try {
            String[] info = print_infomation.split("\\r?\\n");

            int w;
            int max_w = getMaxWdith() - 20;
            int max_h = 60;

            for (String nl : info) {
                if (nl.indexOf("[@@]") == -1 || nl.indexOf("[$$]") < 0) {
                    String part[] = nl.split("::");
                    if (part.length > 1) {
                        switch (part[0]) {
                            case "TT":
                                max_h += 60;
                                break;
                            case "11":
                                max_h += 20;
                                break;
                            case "12":
                                max_h += 40;
                                break;
                            case "13":
                                max_h += 50;
                                break;
                            case "16":
                                max_h += 60;
                                break;
                            case "17":
                                max_h += 60;
                                break;
                            case "20":
                                max_h += 40;
                                break;
                            case "21":
                                max_h += 40;
                                break;
                            case "23":
                                max_h += 40;
                                break;
                            case "28":
                                max_h += 60;
                                break;
                            case "30":
                                max_h += 60;
                                break;
                            case "40":
                                max_h += 40;
                                break;
                        }
                    }
                }
            }

            String msg = null;
            Bitmap bmp = Bitmap.createBitmap(max_w, max_h,
                    Bitmap.Config.RGB_565);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            Paint p = new Paint();
            p.setColor(Color.BLACK);

            int font_tiny = 18;
            int font_small = 24;
            int font_middle = 30;
            int font_large = 40;

            int h = 0;

            p.setTextSize(font_large);
            msg = "台新銀行";
            h += 44;
            w = getTextWidth(msg, p);
            canvas.drawText(msg, (max_w - w) / 2, h, p);

            for (String nl : info) {
                if (nl.indexOf("[@@]") == -1 || nl.indexOf("[$$]") < 0) {
                    String part[] = nl.split("::");
                    if (part.length > 1) {
                        switch (part[0]) {
                            case "TT":
                                p.setTextSize(font_middle);
                                msg = part[1].replace(" ", "");
                                h += 60;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, (max_w - w) / 2, h, p);
                                break;
                            case "11":
                                p.setTextSize(font_tiny);
                                msg = part[1];
                                h += 20;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "12":
                                p.setTextSize(font_small);
                                msg = part[1];
                                h += 40;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "13":
                                p.setTextSize(font_middle);
                                msg = part[1];
                                h += 50;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, (max_w - w) / 2, h, p);
                                break;
                            case "16":
                                p.setTextSize(font_large);
                                msg = part[1];
                                h += 60;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "17":
                                p.setTextSize(font_large);
                                msg = part[1];
                                h += 60;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "20":
                                p.setTextSize(font_small);
                                msg = part[1].replace("||", "  ");
                                h += 40;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "21":
                                p.setTextSize(font_small);
                                msg = part[1].replace("||", "  ");
                                h += 40;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "23":
                                p.setTextSize(font_small);
                                msg = part[1].replace("||", "  ");
                                h += 40;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "28":
                                p.setTextSize(font_large);
                                msg = part[1].replace("||", "  ");
                                h += 60;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "30":
                                p.setTextSize(font_large);
                                msg = part[1].replace("||", "  ");
                                h += 60;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                            case "40":
                                p.setTextSize(font_small);
                                msg = part[1].replace("||", "  ");
                                h += 40;
                                w = getTextWidth(msg, p);
                                canvas.drawText(msg, 0, h, p);
                                break;
                        }
                    }
                }
            }

            PrintPack pack = new PrintPack(
                    ICheckApplication.getMerchantTradeNo());
            pack.Bmp = bmp;
            pack.TotalLen = max_h;

            return pack;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 台新S300 ESCPOS
    public static PrintPack getTaishinESCPOSPrintPack(String print_infomation) {
        try {
            PrintPack pack = new PrintPack(ICheckApplication.getMerchantTradeNo());

            String[] info = print_infomation.split("\\r?\\n");
            int w;
            int max_w = getMaxWdith() - 20;
            String msg = null;

            pack.mESCPOSList = new ArrayList<ESCPOSString>();

            if (GTools.hasStringValue(ICheckApplication.Param_HotelName)) {
                pack.mESCPOSList.add(new ESCPOSString(ICheckApplication.Param_HotelName, 0, Gravity.CENTER));
            }

            msg = "台新銀行";
            pack.mESCPOSList.add(new ESCPOSString(msg, 0, Gravity.CENTER));

            pack.mESCPOSList.addAll(parseTaishinS300ESCPOS(info));

            return pack;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /***/
    private static List<EPSONString> getBreakfastCouponNoticeHeight(Paint paint, String notice) {
        return getBreakfastCouponNoticeHeight(paint, notice, 29);
    }

    private static List<EPSONString> getBreakfastCouponNoticeHeight(Paint paint, String notice, int h) {
        if (notice == null || notice.isEmpty()) {
            return null;
        }
        int max_w = getMaxWdith() - 15;
        List<EPSONString> list = new ArrayList<EPSONString>();
        String[] notices = notice.split("\n");
//        paint.setTextSize(size);
        for (String line : notices) {
            // line = line.replace("\r", "").replace("\n", "");
            if (line.startsWith(EPSONString.MARK_QRCODE_ST)
                    && line.contains(EPSONString.MARK_QRCODE_ED)) {
                String msg = line.substring(
                        line.indexOf(EPSONString.MARK_QRCODE_ST)
                                + EPSONString.MARK_QRCODE_ST.length(),
                        line.indexOf(EPSONString.MARK_QRCODE_ED));
                EPSONString obj = new EPSONString();
                obj.Type = EPSONString.TYPE_QRCODE;
                obj.Value = msg;
                obj.Height = 200;
                list.add(obj);
            } else if (line.startsWith(EPSONString.MARK_URLI_ST)
                    && line.contains(EPSONString.MARK_URLI_ED)) {
                String msg = line.substring(
                        line.indexOf(EPSONString.MARK_URLI_ST)
                                + EPSONString.MARK_URLI_ST.length(),
                        line.indexOf(EPSONString.MARK_URLI_ED));
                Bitmap img = null;
                try {
                    img = GBitmap.getURLBitmap(new URL(msg));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (img != null) {
                    int b_w = img.getWidth();
                    int b_h = img.getHeight();
                    if (b_w > max_w) {
                        float s_rate = ((float) max_w) / b_w;
                        b_w = (int) (b_w * s_rate);
                        b_h = (int) (b_h * s_rate);
                    }
                    EPSONString obj = new EPSONString();
                    obj.Type = EPSONString.TYPE_IMAGE;
                    obj.Value = msg;
                    obj.Image = img;
                    obj.Height = b_h;
                    list.add(obj);
                }
            } else {
                int len = line.length();
                int p = 0;
                boolean is_st = true;
                StringBuilder sb = new StringBuilder();
                while (p < len) {
                    String s = line.substring(p, p + 1);
                    String temp = sb.toString() + s;
                    if (getTextWidth(temp, paint) > max_w) {
                        EPSONString obj = new EPSONString();
                        if (is_st) {
                            is_st = false;
                            obj.Height = h + 5;
                        } else {
                            obj.Height = h;
                        }
//                        obj.Height = h;
                        obj.Value = sb.toString();
                        list.add(obj);
                        sb.setLength(0);
                    }
                    sb.append(s);
                    p++;
                }
                if (sb.length() > 0) {
                    EPSONString obj = new EPSONString();
                    if (is_st) {
                        is_st = false;
                        obj.Height = h + 5;
                    } else {
                        obj.Height = h;
                    }
                    obj.Height = h;
                    obj.Value = sb.toString();
                    list.add(obj);
                    sb.setLength(0);
                }
            }
        }
        return list;
    }

    private static List<EPSONString> parseTaishinS300(String[] info) {
        final String pattrn = "^[0-9A-Z]{2}[:]{2}.*$";
        final int font_tiny = 18;
        final int font_small = 24;
        final int font_middle = 32;
        final int font_large = 40;
        List<EPSONString> list = new ArrayList<EPSONString>();
        for (String nl : info) {
            EPSONString obj = new EPSONString();
            if (nl.matches(pattrn)) {
                String part[] = nl.split("::");
                if (part != null && part.length > 1) {
                    switch (part[0]) {
                        case "TT":// 一般文字
                            obj.Value = part[1];
                            obj.TextSize = font_small;
                            obj.Height = (int) (obj.TextSize + 10);
                            break;
                        case "TD":// 粗體放大
                            obj.Value = part[1];
                            obj.TextSize = font_middle;
                            obj.Height = (int) (obj.TextSize + 10);
                            obj.isBold = true;
                            break;
                        case "11":
                            obj.Value = part[1];
                            obj.TextSize = font_tiny;
                            obj.Height = (int) (obj.TextSize + 10);
                            break;
                        case "12":
                            obj.Value = part[1];
                            obj.TextSize = font_tiny;
                            obj.Height = (int) (obj.TextSize + 10);
                            break;
                        case "13":
                            obj.Value = part[1];
                            obj.TextSize = font_small;
                            obj.Height = (int) (obj.TextSize + 10);
                            obj.TextGravity = Gravity.CENTER;
                            break;
                        case "16":
                            obj.Value = part[1];
                            obj.TextSize = font_middle;
                            obj.Height = (int) (obj.TextSize + 10);
                            obj.isBold = true;
                            break;
                        case "17":
                            obj.Value = part[1];
                            obj.TextSize = font_middle;
                            obj.Height = (int) (obj.TextSize + 10);
                            break;
                        case "HH":
                            break;
                        case "GG":
                            if (part[1].contains("TsbLogo")) {
                                // obj.Value = part[1];
                                // obj.TextSize = font_middle;
                                // obj.Height = (int) (obj.TextSize + 10);
                                // obj.TextGravity = Gravity.CENTER;
                            } else {
                                // obj.Value = " ";
                                // obj.TextSize = font_small;
                                // obj.Height = (int) (obj.TextSize + 10);
                            }
                            break;
                        case "20":
                        case "21":
                        case "23":
                        default:
                            obj.Value = part[1].replace("||", "  ");
                            obj.TextSize = font_small;
                            obj.Height = (int) (obj.TextSize + 10);
                            break;
                    }

                    if (obj.Value != null) {
                        list.add(obj);
                    }

                }
            } else {
                try {
                    if (nl.indexOf("[@@]") >= 0) {
                        obj.Value = " ";
                        obj.TextSize = font_small;
                        obj.Height = (int) (obj.TextSize + 10);
                        list.add(obj);
                    } else if (nl.startsWith("[//]")) {
                        obj.Value = " ";
                        obj.TextSize = font_small;
                        obj.Height = (int) (obj.TextSize + 10);
                        list.add(obj);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return list;
    }

    public static class EPSONString {

        public static final String MARK_QRCODE_ST = "[QRCODE]";
        public static final String MARK_QRCODE_ED = "[/QRCODE]";

        public static final String MARK_IMG_ST = "[IMG]";
        public static final String MARK_IMG_ED = "[/IMG]";

        public static final String MARK_URLI_ST = "[URLI]";
        public static final String MARK_URLI_ED = "[/URLI]";

        public static final int TYPE_TEXT = 0;
        public static final int TYPE_QRCODE = 1;
        public static final int TYPE_IMAGE = 2;

        public int Type;
        public int Size;
        public int X;

        public int Height;
        public String Value;
        public Bitmap Image;

        public float TextSize;
        public boolean isBold;
        public int TextGravity = Gravity.LEFT;

    }

    /***/
    public static List<EPSONString> getStringList(Paint paint, String notice) {
        return getStringList(paint, notice, 50);
    }

    public static List<EPSONString> getStringList(Paint paint, String notice, int h) {
        if (notice == null) {
            notice = "";
        }
        int max_w = getMaxWdith() - 20;
        List<EPSONString> list = new ArrayList<EPSONString>();
        String[] notices = notice.split("\n");
        // paint.setTextSize(24);
        for (String line : notices) {
            int len = line.length();
            int p = 0;
            boolean is_st = true;
            StringBuilder sb = new StringBuilder();
            while (p < len) {
                String s = line.substring(p, p + 1);
                String temp = sb.toString() + s;
                if (getTextWidth(temp, paint) > max_w) {
                    if (isEnglish(s)) {// 是否為英文句型
//                        temp = sb.toString();
                        int index = -1;
                        for (int i = temp.length(); i > 0; i--) {
//                            System.out.println("S:" + temp.substring(i - 1, i));
                            String space = temp.substring(i - 1, i);
                            if (isEnglishSpace(space)) {// 從空白或逗點或據點後切割英文,防止斷行
                                index = i;
                                break;
                            }
                        }
                        if (index > 0) {//有找到可切割處
                            sb.setLength(0);
                            sb.append(temp.substring(0, index));
                            s = temp.substring(index);
                        }
                    }

                    EPSONString obj = new EPSONString();
//                    obj.Height = h;
                    if (is_st) {
                        is_st = false;
                        obj.Height = h + 5;
                    } else {
                        obj.Height = h;
                    }
                    obj.Value = sb.toString();
                    list.add(obj);
                    sb.setLength(0);
                }
                sb.append(s);
                p++;
            }
            if (sb.length() > 0) {
                EPSONString obj = new EPSONString();
//                obj.Height = h;
                if (is_st) {
                    is_st = false;
                    obj.Height = h + 5;
                } else {
                    obj.Height = h;
                }
                obj.Value = sb.toString();
                list.add(obj);
                sb.setLength(0);
            }
        }
        return list;
    }

    public static boolean isEnglish(String s) {
        boolean result = s.matches("[.,a-zA-Z]+");
        return result;
    }

    public static boolean isEnglishSpace(String s) {
        return s.equals(" ") || s.equals(",") || s.equals(".") || !s.matches("[a-zA-Z]+");
    }


    public static class ESCPOSString {

        public int Type;
        public int Size;
        public int X;

        public String Value;

        //        public float TextSize;
        public boolean isBold;
        public int TextGravity = Gravity.LEFT;
        public boolean skipLine;

        public ESCPOSString() {
        }

        public ESCPOSString(String v) {
            Value = v;
        }

        public ESCPOSString(String v, int size) {
            Value = v;
            Size = size;
        }

        public ESCPOSString(String v, int size, int gravity) {
            Value = v;
            Size = size;
            TextGravity = gravity;
        }

        public ESCPOSString(int type, String v, int gravity) {
            Type = type;
            Value = v;
            TextGravity = gravity;
        }

        public ESCPOSString setText(String v) {
            Value = v;
            return this;
        }

        public ESCPOSString setBold(boolean b) {
            isBold = b;
            return this;
        }

        public ESCPOSString setSkipLine(boolean b) {
            skipLine = b;
            return this;
        }

        public ESCPOSString setSize(int s) {
            Size = s;
            return this;
        }

        public ESCPOSString setGravity(int g) {
            TextGravity = g;
            return this;
        }

        public ESCPOSString setX(int x) {
            X = x;
            return this;
        }

        public static ESCPOSString build() {
            return new ESCPOSString();
        }
    }

    private static List<ESCPOSString> parseTaishinS300ESCPOS(String[] info) {
        final String pattrn = "^[0-9A-Z]{2}[:]{2}.*$";
//        final int font_tiny = 18;
//        final int font_small = 24;
//        final int font_middle = 32;
//        final int font_large = 40;
        List<ESCPOSString> list = new ArrayList<ESCPOSString>();
        for (String nl : info) {
            ESCPOSString obj = new ESCPOSString();
            if (nl.matches(pattrn)) {
                String part[] = nl.split("::");
                if (part != null && part.length > 1) {
                    switch (part[0]) {
                        case "TT":// 一般文字
                            obj.Value = part[1];
                            break;
                        case "TD":// 粗體放大
                            obj.Value = part[1];
                            obj.isBold = true;
                            break;
                        case "11":
                            obj.Value = part[1];
                            break;
                        case "12":
                            obj.Value = part[1];
                            break;
                        case "13":
                            obj.Value = part[1];
                            obj.TextGravity = Gravity.CENTER;
                            break;
                        case "16":
                            obj.Value = part[1];
                            obj.isBold = true;
                            break;
                        case "17":
                            obj.Value = part[1];
                            break;
                        case "HH":
                            break;
                        case "GG":
                            if (part[1].contains("TsbLogo")) {
                                // obj.Value = part[1];
                                // obj.TextSize = font_middle;
                                // obj.Height = (int) (obj.TextSize + 10);
                                // obj.TextGravity = Gravity.CENTER;
                            } else {
                                // obj.Value = " ";
                                // obj.TextSize = font_small;
                                // obj.Height = (int) (obj.TextSize + 10);
                            }
                            break;
                        case "20":
                        case "21":
                        case "23":
                        default:
                            obj.Value = part[1].replace("||", "  ");
                            break;
                    }

                    if (obj.Value != null) {
                        try {
                            final int fix_len = 32;
                            byte[] bs = obj.Value.getBytes("BIG5");
                            if (bs.length > fix_len) {
                                int need_len = bs.length - fix_len;
                                List<Integer> rm_l = new ArrayList<Integer>();
                                for (int i = 0; i < bs.length; i++) {
                                    int p = bs.length - i - 1;
                                    if (isSpareSymbol(bs[p])) {
                                        boolean same_both = false;
                                        if (p - 1 >= 0) {
                                            if (isSpareSymbol(bs[p - 1])) {
                                                same_both = true;
                                            }
                                        }
                                        if (p + 1 <= bs.length - 1) {
                                            if (isSpareSymbol(bs[p + 1])) {
                                                same_both = true;
                                            }
                                        }
                                        if (same_both) {
                                            rm_l.add(p);
                                            need_len--;
                                        }
                                    }
                                    if (need_len == 0) {
                                        break;
                                    }
                                }
                                if (!rm_l.isEmpty() && need_len == 0) {
                                    for (int p : rm_l) {
                                        if (p == 0) {
                                            bs = Arrays.copyOfRange(bs, 1, bs.length);
                                        } else if (p >= bs.length - 1) {
                                            bs = Arrays.copyOfRange(bs, 0, bs.length - 1);
                                        } else {
                                            byte[] n_bs = new byte[bs.length - 1];
                                            int t_p = 0;
                                            for (int i = 0; i < bs.length; i++) {
                                                if (i == p)
                                                    continue;
                                                n_bs[t_p++] = bs[i];
                                            }
                                            bs = n_bs;
                                        }
                                    }
                                    obj.Value = new String(bs, "BIG5");
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        list.add(obj);
                    }
                }
            } else {
                try {
                    if (nl.indexOf("[@@]") >= 0) {
                        obj.Value = " ";
                        list.add(obj);
                    } else if (nl.startsWith("[//]")) {
                        obj.Value = " ";
                        list.add(obj);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return list;
    }


    public static boolean isSpareSymbol(byte b) {
        return b == (byte) 0x3D || b == (byte) 0x2A || b == (byte) 0x2D
                || b == (byte) 0x20 || b == (byte) 0x5F;
    }

//    public static List<ESCPOSString> convESCPOSString(String value) {
//    }

    // ESCPOS列印圖片
    public static boolean printImage(SerialPort sp, Bitmap image) {
        if (sp == null) {
            return false;
        }
        try {
            // 1. 載入圖片
            int width = (int) image.getWidth();
            int height = (int) image.getHeight();

            // 2. 準備列印指令
            ByteArrayOutputStream commands = new ByteArrayOutputStream();

            // 初始化印表機
            commands.write(new byte[]{0x1B, 0x40}); // ESC @
//            commands.write(new byte[]{0x1D, 0x4C, 0x0A});

            // 選擇點陣圖模式
            commands.write(new byte[]{0x1D, 0x76, 0x30, 0x00});

            // 設定圖片寬度和高度（以點為單位）
            int widthBytes = (width + 7) / 8; // 轉換為字節寬度
            commands.write(widthBytes & 0xFF);
            commands.write((widthBytes >> 8) & 0xFF);
            commands.write(height & 0xFF);
            commands.write((height >> 8) & 0xFF);

            // 3. 轉換圖片數據
            byte[] imageData = convertImageData(image);
            commands.write(imageData);

            // 4. 換行和切紙
//            commands.write(new byte[]{0x0A}); // 換行
            commands.write(new byte[]{0x1D, 0x56, 0x41, 0x00}); // 切紙

//            commands.write(new byte[]{0x1B, 0x4A, 0x01}); // 最小進紙
//            commands.write(new byte[]{0x1D, 0x56, 0x01}); // 切紙


            // 5. 發送數據到印表機
            byte[] dataToSend = commands.toByteArray();
            sp.writeCmdNoR(dataToSend);

            boolean pr = queryPrinterStatus(sp) != null;

//            long st = System.currentTimeMillis();
//            while (System.currentTimeMillis() - st < 5000) {
////                byte[] r = sp.readByte(64);
////                if (r != null) {
////                    break;
////                }
////                if (System.currentTimeMillis() - st > 3000) {
////                    break;
////                }
//                byte[] STATUS_COMMAND = {0x10, 0x04, 0x01};
//                byte[] r = sp.writeCmdAndRead(STATUS_COMMAND, 100);
//                if (r != null) {
//                    System.out.println(ReaderTools.ConvHex(r));
//                    pr = true;
//                    break;
//                }
//                ReaderTools.Sleep(100);
//            }


//            while (true) {
//                byte[] r =sp.writeCmdAndRead(STATUS_COMMAND, 3000);
////                byte[] r = sp.readByte(64);

//                ReaderTools.Sleep(100);
//            }
//            if (bytesWritten != dataToSend.length) {
//                System.err.println("數據發送不完整");
//            }

            // 等待數據發送完成
//            Thread.sleep(1000);
            return pr;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
//            if (sp != null) {
//                sp.close();
//            }
        }
        return false;
    }

    public static byte[] queryPrinterStatus(SerialPort sp) throws Exception {
        byte[] res = null;
        long st = System.currentTimeMillis();
        int err_c = 0;
        while (System.currentTimeMillis() - st < 5000) {
            byte[] STATUS_COMMAND = {0x10, 0x04, 0x01};
            byte[] r = sp.writeCmdAndRead(STATUS_COMMAND, 200);
            if (r != null) {
                System.out.println("queryPrinterStatus:" + ReaderTools.ConvHex(r));
                res = r;
                break;
            }
            ReaderTools.Sleep(100);
            err_c++;
            System.out.println(System.currentTimeMillis() + " queryPrinterStatus: null wait retry " + err_c);
        }
        ReaderTools.Sleep(100);
        return res;
    }

    public static byte[] convertImageData(android.graphics.Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int widthBytes = (width + 7) / 8;
        byte[] imageData = new byte[widthBytes * height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = bitmap.getPixel(x, y);
                // 計算灰度值
                int grayScale = (((argb >> 16) & 0xff) +
                        ((argb >> 8) & 0xff) +
                        (argb & 0xff)) / 3;

                // 設定對應的位
                int byteIndex = y * widthBytes + (x / 8);
                int bitIndex = 7 - (x % 8);
                if (grayScale < 128) { // 黑色點
                    imageData[byteIndex] |= (1 << bitIndex);
                }
            }
        }
        return imageData;
    }

    public static class PrinterStatus {
        public boolean isOnline;
        public boolean isCoverClose;
        public boolean isCutterOK;
        public boolean isPaperOut; // 是否有紙

        public static PrinterStatus parse(byte[] res) {
            if (res == null) {
                return null;
            }
            byte status = res[0];
            PrinterStatus o = new PrinterStatus();
            o.isOnline = (status & 0x01) == 0;
            o.isCoverClose = (status & 0x02) != 0;
            o.isCutterOK = (status & 0x04) != 0;
            o.isPaperOut = (status & 0x08) == 0;
            return o;
        }
    }

}
