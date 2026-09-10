package sonas.griever.shopee.fm;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Handler;

import com.pos.cardispsdk.CardispFunctions;
import com.pos.poslibusb.MCS7840Driver;
import com.pos.poslibusb.PosLibUsb;
import com.pos.poslibusb.UsbDeviceFilter;
import com.pos.poslibusb.Utils;
import com.pos.printersdk.PrinterFunctions;
import com.pos.scannersdk.ScannerFunctions;
import com.pos.scannersdk.ScannerReceiveListener;
import com.pos.serialportsdk.SerialPortFunctions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import android_serialport_api.SerialPort;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.listener.OnQRCodeScanListener;
import sonas.griever.soyal.tool.ReaderTools;

public class PosiflexDeviceManager {


    public static final int PARITY_NONE = 0;
    public static final int PARITY_ODD = 1;
    public static final int PARITY_EVEN = 2;

    private Handler mHandler = null;
    private MainActivity mActivity;
    public boolean isInitPrinterPermission;
    public boolean isInitQRCodeDevicePermission;
    public boolean isInitCardDevicePermission;
    public boolean isInitLEDDevicePermission;

    public PosiflexDeviceManager(MainActivity act, Handler handler) {
        mActivity = act;
        mHandler = handler;
//        mSerialPortDriver = new SerialPortDriver(mActivity);
        init();
        System.out.println("posiflex PosiflexDeviceManager mSerialPortDriver:" + (MCS7840 != null));
    }

    public boolean init() {
        if (MCS7840 == null) {
            MCS7840 = new MCS7840Driver(mActivity);
//            if (MCS7840 != null) {
//                detectMCS7840Ports();
//            }
        }
        return MCS7840 != null;
    }

    public int checkPrinterPermission() {
        System.out.println("posiflex PosiflexDeviceManager checkPrinterPermission mSerialPortDriver:" + (MCS7840 != null));

        if (MCS7840 == null) {
            return 1;
        }
        scanDevices();
        final UsbDevice printer_device = findPrinterDevice();
        if (printer_device == null) {
            return 3;
        }

        PosLibUsb.Callback callback = new PosLibUsb.Callback(mUsbManager, MCS7840);
        PosLibUsb.setCallback(callback);

        PrinterFunctions.Callback printerFunctionsCallback = new PrinterFunctions.Callback(mActivity);
        PrinterFunctions.setCallback(printerFunctionsCallback);

        if (!mUsbManager.hasPermission(printer_device)) {
            PendingIntent it = PendingIntent.getBroadcast(mActivity, 0, new Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_ONE_SHOT);
            mUsbManager.requestPermission(printer_device, it);
            System.out.println("posiflex requestPermission " + printer_device.getDeviceName());
            return 4;
        }

        if (!MCS7840.MCS7840HasAllDevicePermission(mUsbManager)) {
            System.out.println("posiflex check MCS7840AskAllDevicePermission");
            MCS7840.MCS7840AskAllDevicePermission(mUsbManager, mPermissionIntent);
            return 5;
        }

        final int port = MCS7840.MCS7840Detect(mUsbManager);
        isInitPrinterPermission = true;

        return 0;
    }

    public int checkQRCodePermission() {
        if (MCS7840 == null) {
            return 1;
        }
        scanDevices();
        final UsbDevice qrcode_device = findQRCodeDevice();
        if (qrcode_device == null) {
            return 3;
        }

        PosLibUsb.Callback callback = new PosLibUsb.Callback(mUsbManager, MCS7840);
        PosLibUsb.setCallback(callback);

        /**NewVCom*/
//        HenexDriver henexDriver = new HenexDriver(mActivity.getApplication());
//        ScannerFunctions.setHenexDriver(henexDriver);
        ScannerFunctions.setReceiveEventListener(mScannerReceiveListener);
        if (!mUsbManager.hasPermission(qrcode_device)) {
            mUsbManager.requestPermission(qrcode_device, mPermissionIntent);
            System.out.println("posiflex requestPermission " + qrcode_device.getDeviceName());
            return 4;
        }

        if (!MCS7840.MCS7840HasAllDevicePermission(mUsbManager)) {
            System.out.println("posiflex check MCS7840AskAllDevicePermission");
            MCS7840.MCS7840AskAllDevicePermission(mUsbManager, mPermissionIntent);
            return 5;
        }

        final int port = MCS7840.MCS7840Detect(mUsbManager);
        isInitQRCodeDevicePermission = true;
        return 0;
    }

    public OnQRCodeScanListener mOnQRCodeScanListener;

    public void setOnQRCodeScanListener(OnQRCodeScanListener listener) {
        mOnQRCodeScanListener = listener;
    }

    public void removeOnQRCodeScanListener() {
        mOnQRCodeScanListener = null;
    }

    public ScannerReceiveListener mScannerReceiveListener = new ScannerReceiveListener() {

        @Override
        public void onScanReceive(byte[] bytes, int i, int i1) {
            try {
                System.out.println("scan qr posiflex onScanReceive:" + ReaderTools.ConvHex(bytes));
                if (mOnQRCodeScanListener != null) {
                    String data = new String(bytes);
                    mOnQRCodeScanListener.onScanned(data);
                }
            } catch (Exception e) {
            }
        }
    };

    public int checkCardDevicePermission() {
        if (MCS7840 == null) {
            return 1;
        }
        scanDevices();
        final UsbDevice card_device = findCardDevice();
        if (card_device == null) {
            return 3;
        }

        PosLibUsb.Callback callback = new PosLibUsb.Callback(mUsbManager, MCS7840);
        PosLibUsb.setCallback(callback);

        PrinterFunctions.Callback printerFunctionsCallback = new PrinterFunctions.Callback(mActivity);
        PrinterFunctions.setCallback(printerFunctionsCallback);

        if (!mUsbManager.hasPermission(card_device)) {
            mUsbManager.requestPermission(card_device, mPermissionIntent);
            System.out.println("posiflex requestPermission " + card_device.getDeviceName());
            return 4;
        }

        if (!MCS7840.MCS7840HasAllDevicePermission(mUsbManager)) {
            System.out.println("posiflex check MCS7840AskAllDevicePermission");
            MCS7840.MCS7840AskAllDevicePermission(mUsbManager, mPermissionIntent);
            return 5;
        }

        final int port = MCS7840.MCS7840Detect(mUsbManager);
        isInitCardDevicePermission = true;
        return 0;
    }

    public int checkLEDDevicePermission() {
        if (MCS7840 == null) {
            return 1;
        }
        scanDevices();
        final UsbDevice led_device = findSIDevice();
        if (led_device == null) {
            return 3;
        }

        PosLibUsb.Callback callback = new PosLibUsb.Callback(mUsbManager, MCS7840);
        PosLibUsb.setCallback(callback);

        PrinterFunctions.Callback printerFunctionsCallback = new PrinterFunctions.Callback(mActivity);
        PrinterFunctions.setCallback(printerFunctionsCallback);

        if (!mUsbManager.hasPermission(led_device)) {
            mUsbManager.requestPermission(led_device, mPermissionIntent);
            System.out.println("posiflex requestPermission " + led_device.getDeviceName());
            return 4;
        }

        if (!MCS7840.MCS7840HasAllDevicePermission(mUsbManager)) {
            System.out.println("posiflex check MCS7840AskAllDevicePermission");
            MCS7840.MCS7840AskAllDevicePermission(mUsbManager, mPermissionIntent);
            return 5;
        }

        isInitLEDDevicePermission = true;
        return 0;
    }

    public MainActivity getActivity() {
        return mActivity;
    }

    private MCS7840Driver MCS7840;
    //    private SerialPortDriver mSerialPortDriver;
    private UsbManager mUsbManager = null;
    private ArrayList<UsbDevice> mMatchPrinterDevice = null;
    private ArrayList<UsbDevice> mMatchQRCodeDevice = null;
    private ArrayList<UsbDevice> mMatchCardDevice = null;
    private ArrayList<UsbDevice> mMatchSIDevice = null;
    protected PendingIntent mPermissionIntent;
    protected static final String ACTION_USB_PERMISSION = "com.android.hardware.USB_PERMISSION";
    protected static final String ACTION_USB_DEVICE_ATTACHED = "android.hardware.usb.action.USB_DEVICE_ATTACHED";
    protected static final String ACTION_USB_DEVICE_DETACHED = "android.hardware.usb.action.USB_DEVICE_DETACHED";

    protected static final String ACTION_PRINTER_USB_PERMISSION = "posiflex.printer.USB_PERMISSION";
    protected static final String ACTION_PRINTER_ALL_PERMISSION = "posiflex.printer.ALL_PERMISSION";

    protected static final String ACTION_QRCODE_USB_PERMISSION = "posiflex.qrcode.USB_PERMISSION";
    protected static final String ACTION_QRCODE_ALL_PERMISSION = "posiflex.qrcode.ALL_PERMISSION";

    protected static final String ACTION_LED_USB_PERMISSION = "posiflex.led.USB_PERMISSION";
    protected static final String ACTION_LED_ALL_PERMISSION = "posiflex.led.ALL_PERMISSION";

    protected static final String ACTION_CARD_ISSUER_USB_PERMISSION = "posiflex.cardissuer.USB_PERMISSION";
    protected static final String ACTION_CARD_ISSUER_ALL_PERMISSION = "posiflex.cardissuer.ALL_PERMISSION";

    // 找熱感機
    public UsbDevice findPrinterDevice() {
        if (mMatchPrinterDevice != null && !mMatchPrinterDevice.isEmpty()) {
            for (UsbDevice obj : mMatchPrinterDevice) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    if (obj.getProductName() != null && (obj.getProductName().startsWith("PP-7900") || obj.getProductName().startsWith("PP-7600"))) {
                        return obj;
                    }
                }
            }
        }
        return null;
    }

    // 找QRCode
    public UsbDevice findQRCodeDevice() {
        if (mMatchQRCodeDevice != null && !mMatchQRCodeDevice.isEmpty()) {
            for (UsbDevice obj : mMatchQRCodeDevice) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    if (obj.getProductName() != null && (obj.getProductName().contains("Reader") || obj.getProductName().contains("GadGet"))) {
                        return obj;
                    }
                }
//                System.out.println("Posiflex findQRCodeDevice:" + obj.getProductName());
            }
        }
        return null;
    }

    // LED
    public UsbDevice findSIDevice() {
        if (mMatchSIDevice != null && !mMatchSIDevice.isEmpty()) {
            for (UsbDevice obj : mMatchSIDevice) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    if (obj.getProductName() != null && obj.getProductName().startsWith("SI100")) {
                        return obj;
                    }
                }
            }
        }
        return null;
    }

    // 找發卡機
    public UsbDevice findCardDevice() {
        if (mMatchCardDevice != null && !mMatchCardDevice.isEmpty()) {
            for (UsbDevice obj : mMatchCardDevice) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    System.out.println("findCardDevice:" + obj.getProductName());
                    if (obj.getProductName() != null && obj.getProductName().startsWith("AX781")) {
                        return obj;
                    }
                }
            }
        }
        return null;
    }

    // 掃描設備
    public void scanDevices() {
        try {
            mUsbManager = (UsbManager) getActivity().getSystemService(Context.USB_SERVICE);
            mMatchPrinterDevice = UsbDeviceFilter.getMatchingHostDevices(mActivity, R.xml.printer_device_filter);
            mMatchQRCodeDevice = UsbDeviceFilter.getMatchingHostDevices(mActivity, R.xml.scanner_device_filter);
            mMatchCardDevice = UsbDeviceFilter.getMatchingHostDevices(mActivity, R.xml.serial_port_device_filter);
            mMatchSIDevice = UsbDeviceFilter.getMatchingHostDevices(mActivity, R.xml.si_device_filter);
            System.out.println("posiflex scanDevices mMatchPrinterDevice = " + mMatchPrinterDevice);
            System.out.println("posiflex scanDevices mMatchQRCodeDevice = " + mMatchQRCodeDevice);
            System.out.println("posiflex scanDevices mMatchCardDevice = " + mMatchCardDevice);
            System.out.println("posiflex scanDevices mMatchSIDevice = " + mMatchSIDevice);
        } catch (Exception e) {
            System.out.println("posiflex Failed to parse devices.xml: " + e.getMessage());
        }
    }

    public int detectPorts() {
//        System.out.println("posiflex Do detectMCS7840Ports()");
        if (MCS7840 == null)
            return 0;

        int numberOfPorts = MCS7840.MCS7840Detect(mUsbManager);
//        System.out.println("posiflex Detect numberOfPorts = " + numberOfPorts);

        return numberOfPorts;
    }

    // SerialPort同步鎖
    public static Lock Seriallock = new ReentrantLock();


    // 開SerialPort
    public static boolean OpenSerialPort(String com, int port) {
        if (!CardispFunctions.IsOpenPort(com)) {
//            CrtDriveFunctions.SelectDevice(CrtDriveFunctions.CRT_DEVICE_TOKEN_DEF.CRT_DEVICE_CRT571);
            int res = -1;
//            switch (ICheckApplication.Param_IssueCardMode) {
//                case KioskSys.ISSUE_CARD_MODE_POSIFLEX_591Y:
//                    res = CardispFunctions.OpenPortCrt591Y(com, port);
//                    break;
//                case KioskSys.ISSUE_CARD_MODE_POSIFLEX:
//                default:
//                    res = CardispFunctions.OpenPortCrt571(com, port, (byte) 0x00);
//                    break;
//            }
            res = CardispFunctions.OpenPort(com, port);
            return res == 0;
//            CrtDriveFunctions.OpenPort(com, port) == 0;
        } else {
            return true;
        }
    }

    // 關SerialPort
    public static boolean CloseSerialPort(String com) {
        if (CardispFunctions.IsOpenPort(com)) {
            return CardispFunctions.ClosePort(com) == 0;
        } else {
            return true;
        }
    }

    public static class SerialExeResult {
        public int Result;
        public byte[] ResData;
        public int ErrorCode;

        public boolean haveData() {
            return ResData != null;
        }
    }

    // 執行CrtDrive指令
    public static SerialExeResult SerialExeCommand(String com, String commandStr) {
        return SerialExeCommand(com, commandStr, false);
    }

    public static SerialExeResult SerialExeCommand(String com, String commandStr, boolean dump_log) {
        int rc = Utils.RESULT_TOKEN_DEF.RESULT_ERROR;


        if (dump_log) {
            System.out.println("posiflex " + "Send：" + commandStr);
        }

        String InStr = commandStr;
        byte[] InBuf = hexToByte(InStr);

        int[] InBufLen = new int[2];
        int length = InStr.length() / 2;
        InBufLen[0] = length;
        InBufLen[1] = 0;

        byte[] OutBuf = new byte[64];
        int[] OutBufLen = new int[2];
        int[] exeErrCode = new int[1];
        OutBufLen[0] = 0x00;
        OutBufLen[1] = 0x00;
        if (dump_log) {
            System.out.println("posiflex " + "Send bytes:" + ReaderTools.ConvHex(InBuf));
        }

//        try {
//            Seriallock.lock();
        if (CardispFunctions.IsOpenPort(com)) {
            rc = CardispFunctions.ExeCommand(com, 115200, InBuf, length, OutBuf, OutBufLen, exeErrCode);
        }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            Seriallock.unlock();
//        }
//        System.out.println("Posiflex_X exe " + commandStr + " res:" + rc);


        int iRecvLen = (OutBufLen[0] << 8) + OutBufLen[1];

        if (dump_log) {
            System.out.println("posiflex " + "res：" + iRecvLen + " res:" + rc);
            System.out.println("posiflex " + "OutBufLen：" + iRecvLen);
            System.out.println("posiflex " + "OutBuf：" + ReaderTools.ByteToHexString(OutBuf[0]));
            System.out.println("posiflex " + "OutData：" + ReaderTools.ConvHex(Arrays.copyOfRange(OutBuf, 0, iRecvLen)));
        }


        if (rc == Utils.RESULT_TOKEN_DEF.RESULT_SUCCESS) {

//            System.out.println("posiflex " + "Recv：" + ReaderTools.ConvHex(Arrays.copyOfRange(OutBuf, 0, iRecvLen)));
            if (OutBuf[0] == PACKAGE_DATA_TOKEN_DEF.POSITIVE) {
//                System.out.println("posiflex " + "POSITIVE");
            } else {
                System.out.println("posiflex " + "Error code:" + (char) OutBuf[3] + (char) OutBuf[4]);
            }
            if (iRecvLen > 0) {
                SerialExeResult obj = new SerialExeResult();
                obj.ResData = Arrays.copyOfRange(OutBuf, 0, iRecvLen);
                obj.Result = rc;
//                System.out.println("Posiflex_X resv " + ReaderTools.ConvHex(obj.ResData));
                return obj;
            }
        } else {
            if (rc == Utils.RESULT_TOKEN_DEF.RESULT_ERROR) {
//                System.out.println("posiflex " + "Recv：" + ReaderTools.ConvHex(Arrays.copyOfRange(OutBuf, 0, iRecvLen)) + " exeCommandErrorCode:" + exeErrCode[0]);
                if (iRecvLen > 0) {
                    SerialExeResult obj = new SerialExeResult();
                    obj.ResData = Arrays.copyOfRange(OutBuf, 0, iRecvLen);
                    obj.Result = rc;
                    obj.ErrorCode = exeErrCode[0];
//                    System.out.println("Posiflex_X resv err:" + ReaderTools.ConvHex(obj.ResData));
                    return obj;
                }
            }
//            System.out.println("posiflex " + "Fail");
        }
        return null;
    }

    public static byte[] hexToByte(String hex) {
        int m = 0, n = 0;
        int byteLen = hex.length() / 2; // Every two characters describe a byte
        byte[] ret = new byte[byteLen];
        for (int i = 0; i < byteLen; i++) {
            m = i * 2 + 1;
            n = m + 1;
            int intVal = Integer.decode("0x" + hex.substring(i * 2, m) + hex.substring(m, n));
            ret[i] = Byte.valueOf((byte) intVal);
        }
        return ret;
    }

    public static final class PACKAGE_DATA_TOKEN_DEF {
        public static final int COMMAND = 0x43; // C: Command
        public static final int POSITIVE = 0x50; // P: Positive response
        public static final int NEGATIVE = 0x4E; // N: Negative response
    }

    public static boolean OpenSerialCOM(String com) {
        return OpenSerialCOM(com, 9600);
    }

    public static boolean OpenSerialCOM(String com, int baudrate) {
        return OpenSerialCOM(com, baudrate, 8, 1, SerialPort.PARITY_NONE, 0);
    }

    public static boolean OpenSerialCOM(String com, int baudrate, int databits, int stopbits, int parity, int flow) {
        if (!SerialPortFunctions.IsOpenPort(com)) {
            int res = SerialPortFunctions.OpenPortAndSetup(com, baudrate, databits, stopbits, parity, flow);
            return res == 0;
        } else {
            return true;
        }
    }

    public static boolean CloseSerialCOM(String com) {
        try {
            if (SerialPortFunctions.IsOpenPort(com)) {
                return SerialPortFunctions.ClosePort(com) == 0;
            } else {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static class SerialQueue {
        public List<Byte> Buffer = new ArrayList<Byte>();
        public Lock lock = new ReentrantLock();

        public boolean isOver = false;
        public String PortName;

        public SerialQueue(String port) {
            PortName = port;
            new Thread() {
                @Override
                public void run() {
                    super.run();
                    try {
                        int len = 0;
                        byte[] buffer = new byte[1024];
                        while (!isOver && SerialPortFunctions.IsOpenPort(PortName)) {
//                            Arrays.fill(cr_st, (byte) 0x0);
                            Arrays.fill(buffer, (byte) 0x0);
                            len = SerialPortFunctions.Read(PortName, buffer);

                            if (len > 0) {
                                addQueue(buffer, len);
                                try {
                                    final String msg = "Posiflex " + PortName + " 接收 len:" + len + " > " + ReaderTools.ConvHex(buffer, 0, len, " ");
                                    ICheckApplication.saveLogThreadPool.execute(new Runnable() {
                                        @Override
                                        public void run() {
                                            System.out.println(msg);
//                                            ICheckLog.insertICheckLog(msg, ICheckLog.TYPE_NORMAL);
                                        }
                                    });
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            try {
                                Thread.sleep(200);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }.start();
        }

        public void addQueue(byte[] buffer, int len) {
            try {
                lock.lock();
                for (int i = 0; i < len; i++) {
                    Buffer.add(buffer[i]);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public void clearQueue() {
            try {
                lock.lock();
                if (!Buffer.isEmpty()) {
                    try {
                        final String msg = "Posiflex " + PortName + " 清除 Buffer:" + Buffer.size();
//                        System.out.println(msg);
//                        ICheckLog.insertICheckLog(msg, ICheckLog.TYPE_NORMAL);
                        ICheckApplication.saveLogThreadPool.execute(new Runnable() {
                            @Override
                            public void run() {
                                System.out.println(msg);
//                                ICheckLog.insertICheckLog(msg, ICheckLog.TYPE_NORMAL);
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Buffer.clear();
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }


        public byte[] readQueue(int len) {
            try {
                lock.lock();
                if (Buffer.isEmpty()) {
                    return null;
                }
                if (Buffer.size() < len) {
                    len = Buffer.size();
                }
                byte[] buf = new byte[len];
                for (int i = 0; i < len; i++) {
                    buf[i] = Buffer.get(i);
                }
                for (int i = 0; i < len; i++) {
                    Buffer.remove(0);
                }
                return buf;
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    lock.unlock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return null;
        }

        public boolean isOver() {
            return isOver;
        }

        public void setOver() {
            isOver = true;
        }

    }

}
