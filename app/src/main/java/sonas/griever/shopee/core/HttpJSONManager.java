package sonas.griever.shopee.core;

import android.content.Context;

import org.apache.http.impl.DefaultConnectionReuseStrategy;
import org.apache.http.impl.DefaultHttpResponseFactory;
import org.apache.http.impl.DefaultHttpServerConnection;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.BasicHttpProcessor;
import org.apache.http.protocol.HttpRequestHandlerRegistry;
import org.apache.http.protocol.HttpService;
import org.apache.http.protocol.ResponseConnControl;
import org.apache.http.protocol.ResponseContent;
import org.apache.http.protocol.ResponseDate;
import org.apache.http.protocol.ResponseServer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import sonas.griever.shopee.http.UpdateDSTVXMLHandler;
import sonas.griever.shopee.http.UploadDSTVFileHandler;

public class HttpJSONManager {

    private static HttpJSONManager instance;

    public static HttpJSONManager instance() {
        return instance;
    }

    public static synchronized boolean isReady() {
        return instance != null;
    }

    public static synchronized void create(Context context) {
        if (instance == null) {
            instance = new HttpJSONManager(context);
            instance.start();
        }
    }

    public static synchronized void destroy() {
        if (instance != null) {
            instance.stop();
            instance = null;
        }
    }

    public static synchronized void reStart() {
        if (instance != null) {
            instance.stop();
            instance.start();
        }
    }

    private Context mContext;

    public HttpJSONManager(Context context) {
        mContext = context;
        initWebServer();
    }

    public void start() {
        if (serverSocket == null) {
            new Thread() {
                public void run() {
                    startServer();
                }

                ;
            }.start();
        }
    }

    public void stop() {
        if (serverSocket != null) {
            stopServer();
        }
    }

    public static boolean RUNNING = false;
    public static int serverPort = 8097;

    private static final String UPLOAD_DSTV_FILE_PATTERN = "/uploadDSTVFileHandler";
    private static final String UPDATE_DSTV_XML_PATTERN = "/updateDSTVXMLHandler";


    private BasicHttpProcessor httpproc = null;
    private BasicHttpContext httpContext = null;
    private HttpService httpService = null;
    private HttpRequestHandlerRegistry registry = null;

    public static ExecutorService cachedThreadPool = Executors
            .newCachedThreadPool();

    public void initWebServer() {
        httpproc = new BasicHttpProcessor();
        httpContext = new BasicHttpContext();
        httpproc.addInterceptor(new ResponseDate());
        httpproc.addInterceptor(new ResponseServer());
        httpproc.addInterceptor(new ResponseContent());
        httpproc.addInterceptor(new ResponseConnControl());
        httpService = new HttpService(httpproc,
                new DefaultConnectionReuseStrategy(),
                new DefaultHttpResponseFactory());
        registry = new HttpRequestHandlerRegistry();
        registry.register(UPLOAD_DSTV_FILE_PATTERN, new UploadDSTVFileHandler(mContext));
        registry.register(UPDATE_DSTV_XML_PATTERN, new UpdateDSTVXMLHandler(mContext));
        httpService.setHandlerResolver(registry);
    }

    private ServerSocket serverSocket;

    public void runServer() {
        try {
            serverSocket = new ServerSocket(serverPort);
            serverSocket.setReuseAddress(true);
            while (RUNNING) {
                try {
                    final Socket socket = serverSocket.accept();
                    cachedThreadPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            DefaultHttpServerConnection serverConnection = new DefaultHttpServerConnection();
                            try {
                                serverConnection.bind(socket,
                                        new BasicHttpParams());
                                httpService.handleRequest(serverConnection,
                                        httpContext);
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                try {
                                    serverConnection.shutdown();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                try {
                                    serverConnection.close();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            stopServer();
        } catch (SocketException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        RUNNING = false;
    }

    public void startServer() {
        RUNNING = true;
        runServer();
    }

    public synchronized void stopServer() {
        RUNNING = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            serverSocket = null;
        }
    }

}
