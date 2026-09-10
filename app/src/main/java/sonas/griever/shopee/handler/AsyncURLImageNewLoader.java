package sonas.griever.shopee.handler;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Message;

import java.lang.ref.SoftReference;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.X509TrustManager;

import griever.app.tools.GBitmap;

public class AsyncURLImageNewLoader {

    private HashMap<String, SoftReference<Bitmap>> imageCache;
    private int PicSize = 1;

    public void setPicSize(int size) {
        PicSize = size;
    }

    public static ExecutorService cachedThreadPool = Executors
            .newFixedThreadPool(5);

    public AsyncURLImageNewLoader() {
        imageCache = new HashMap<String, SoftReference<Bitmap>>();
    }

    public Bitmap loadDrawable(final String tag, final String imageUrl,
                               final ImageCallback imageCallback) {
        if (imageCache.containsKey(imageUrl)) {
            SoftReference<Bitmap> softReference = imageCache.get(imageUrl);
            Bitmap drawable = softReference.get();
            if (drawable != null) {
                return drawable;
            }
        }
        final Handler handler = new Handler() {
            public void handleMessage(Message message) {
                imageCallback.imageLoaded((Bitmap) message.obj, tag, imageUrl);
            }
        };

        cachedThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap drawable = loadImageFromUrl(imageUrl);
                imageCache.put(imageUrl, new SoftReference<Bitmap>(drawable));
                Message message = handler.obtainMessage(0, drawable);
                handler.sendMessage(message);
            }
        });
        // new Thread() {
        // @Override
        // public void run() {
        // Drawable drawable = loadImageFromUrl(imageUrl);
        // imageCache.put(imageUrl, new SoftReference<Drawable>(drawable));
        // Message message = handler.obtainMessage(0, drawable);
        // handler.sendMessage(message);
        // }
        // }.start();
        return null;
    }

    public Bitmap loadImageFromUrl(String url) {
        URL m;
        Bitmap bmp = null;
        try {
            m = new URL(url);
            bmp = GBitmap.getURLBitmap(m, PicSize);
        } catch (MalformedURLException e1) {
            e1.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bmp;
    }

    public interface ImageCallback {
        public void imageLoaded(Bitmap imageDrawable, String tag, String imageUrl);
    }

    public void initHttpsURLConnection() {
        try {
            HttpsURLConnection
                    .setDefaultHostnameVerifier(new NullHostNameVerifier());
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null,
                    new X509TrustManager[]{new NullX509TrustManager()},
                    new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(context
                    .getSocketFactory());
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public class NullHostNameVerifier implements HostnameVerifier {

        @Override
        public boolean verify(String hostname, SSLSession session) {
            // Log.i("RestUtilImpl", "Approving certificate for " + hostname);
            return true;
        }

    }

    ;

    public class NullX509TrustManager implements X509TrustManager {
        /**
         * Does nothing.
         *
         * @param chain    certificate chain
         * @param authType authentication type
         */
        @Override
        public void checkClientTrusted(final X509Certificate[] chain,
                                       final String authType) throws CertificateException {
            // Does nothing
        }

        /**
         * Does nothing.
         *
         * @param chain    certificate chain
         * @param authType authentication type
         */
        @Override
        public void checkServerTrusted(final X509Certificate[] chain,
                                       final String authType) throws CertificateException {
            // Does nothing
        }

        /**
         * Gets a list of accepted issuers.
         *
         * @return empty array
         */
        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
            // Does nothing
        }
    }
}
