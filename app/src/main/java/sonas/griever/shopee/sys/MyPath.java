package sonas.griever.shopee.sys;

import android.os.Environment;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import griever.app.tools.GDate;

public class MyPath {

    public static final String SDPath = Environment
            .getExternalStorageDirectory().getPath();
    public static final String RootPath = SDPath + "/SONAS_shopee";
    public static final String WebDBPath = SDPath + "/htdocs/aqsingle/application/db";
    public static final String WebIPDBPath = SDPath + "/htdocs/dstv/application/db";
    public static final String WebPath = SDPath + "/htdocs";

    public static final String TempDirectory = RootPath + "/temp";
    public static final String CerDirectory = RootPath + "/cer";
    public static final String UpdateDirectory = RootPath + "/update";
    public static final String PhotoDirectory = RootPath + "/photo";
    public static final String VideoDirectory = RootPath + "/video";
    public static final String ImageDirectory = RootPath + "/image";
    public static final String PPTDirectory = RootPath + "/ppt";
    public static final String SIPDirectory = RootPath + "/sip";
    public static final String ErrorLogPath = RootPath + "/error.txt";
    public static final String DrawableDirectory = RootPath + "/drawables";
    public static final String DSTVFileDirectory = RootPath + "/dstvfile";
    public static final String ParamsDirectory = RootPath + "/params";
    public static final String FloorMapPhotoDirectory = RootPath + "/floor_map_photo";

    public static final String OCRDirectory = RootPath + "/ocr";

    public static final String TessdataDirectory = Environment
            .getExternalStorageDirectory().getPath() + "/tessdata";
    public static final String AudioDirectory = RootPath + "/audio";
    public static final String MAudioDirectory = Environment
            .getExternalStorageDirectory().getPath() + "/maudio";

    public static final String ACVideoDirectory = RootPath + "/acvideo";
    public static final String ACImageDirectory = RootPath + "/acimage";

    public static String getTemp(String filename) {
        return TempDirectory + "/" + filename;
    }

    public static String getCer(String filename) {
        return CerDirectory + "/" + filename;
    }

    public static String getUpdate(String filename) {
        return UpdateDirectory + "/" + filename;
    }

    public static void writeToFile(String data, String path) {
        File txtfile = new File(path);
        if (!txtfile.exists()) {
            try {
                txtfile.createNewFile();
            } catch (IOException e) {
            }
        }

        FileWriter fw = null;
        BufferedWriter bw = null;

        try {
            fw = new FileWriter(txtfile, true);
            bw = new BufferedWriter(fw);
            bw.write(GDate.GetDateTime("-", ":") + "\t" + data);
            bw.newLine();
            bw.flush();
        } catch (IOException e) {

        } finally {
            if (fw != null) {
                try {
                    fw.close();
                } catch (IOException e) {
                }
            }

            if (bw != null) {
                try {
                    bw.close();
                } catch (IOException e) {
                }
            }
        }

    }

    public static String e(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.toString());
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append(element.toString());
            sb.append("\n");
        }
        sb.append("\n");
        // System.out.println(sb.toString());
        return sb.toString();
    }

    public static String getPhotoPath(String name) {
        return PhotoDirectory + "/" + name;
    }

    public static String getFloorMapPhotoPath(String name) {
        return FloorMapPhotoDirectory + "/" + name;
    }

    public static String getRoot(String filename) {
        return RootPath + "/" + filename;
    }

    public static String getVideo(String filename) {
        return VideoDirectory + "/" + filename;
    }

    public static String getImage(String filename) {
        return ImageDirectory + "/" + filename;
    }

    public static String getPPT(String filename) {
        return PPTDirectory + "/" + filename;
    }

    public static String getACVideo(String filename) {
        return ACVideoDirectory + "/" + filename;
    }

    public static String getACImage(String filename) {
        return ACImageDirectory + "/" + filename;
    }

    public static String getOCR(String filename) {
        return OCRDirectory + "/" + filename;
    }

    public static String getDrawable(String filename) {
        return DrawableDirectory + "/" + filename;
    }

    public static String getParams(String filename) {
        return ParamsDirectory + "/" + filename;
    }

    public static String SaveImage(byte[] image) {
        FileOutputStream stream = null;
        try {
            SimpleDateFormat formatter;
            formatter = new SimpleDateFormat("yyyyMMddHHmmssSSS");
            String date = formatter.format(new Date());
            String imageName = date + ".jpg";
            String path = MyPath.getOCR(imageName);
            stream = new FileOutputStream(path);
            stream.write(image);
            stream.flush();
            return imageName;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }

}
