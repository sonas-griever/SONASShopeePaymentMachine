package sonas.griever.shopee.core;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.os.Build;

import com.pos.sisdk.SIFunctions;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.obj.ActionPackage;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.fm.MainFragment;
import sonas.griever.shopee.fm.StandbyWelcomeFragment;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.tool.ReaderTools;

public class GPIOManager {

    public static final int LED_STATUS_GREEN = 0;
    public static final int LED_STATUS_RAINBOW = 1;
    public static final int LED_STATUS_RED = 2;
    public static final int LED_STATUS_EDC_GREEN = 3; // 刷卡機亮綠燈

    class PackAction {

        public GPIOAction Action;
        public Object Obj;

        public PackAction(GPIOAction action, Object obj) {
            Action = action;
            Obj = obj;
        }

    }

    private Lock wLock = new ReentrantLock();

    private List<PackAction> ActionList = new ArrayList<PackAction>();

    private GPIOThread mGPIOThread;
    private Context mCtxt;
    private int LEDStatus = LED_STATUS_GREEN;

    public int getLEDStatus() {
        return LEDStatus;
    }

    public void ChangeLEDStatus(int status, boolean enforce) {
        if (!enforce) {
            if (status == LED_STATUS_GREEN) {
                return;
            }
            LEDStatus = status;
        } else {
            LEDStatus = status;
        }
    }

    public void ChangeLEDStatus(int status) {
        ChangeLEDStatus(status, false);
    }

    public GPIOManager(Context ctxt) {
        mCtxt = ctxt;
        mGPIOThread = new GPIOThread();
        mGPIOThread.start();
    }

    public void addAction(GPIOAction action, Object obj) {
        try {
            wLock.lock();
            ActionList.add(new PackAction(action, obj));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                wLock.unlock();
            } catch (Exception e) {
            }
        }
    }

    public void destroy() {
        if (mGPIOThread != null)
            mGPIOThread.setStop();
        mGPIOThread = null;
    }

    public enum GPIOAction {
        CtrlGPIOPulse,
    }

    /* GPIO Thread */
    class GPIOThread extends Thread {

        public static final int LED_EX_OFF = -1;
        public static final int LED_EX_FLASH_NONE = 0;
        public static final int LED_EX_FLASH_GREEN_10_3 = 1;// 綠燈每10秒閃三下
        public static final int LED_EX_FLASH_RED_5_1 = 2;// 紅燈每5秒閃一下
        public static final int LED_EX_FLASH_ALWAYS = 3;// 一直閃爍
        public static final int LED_EX_ON_ALWAYS = 4;// 常亮

        private boolean Stop = false;
        private boolean isOver = false;
        private long LastChangeTime;
        private int NowLedStatus = -2;

        private int LEDExMode;
        private long FlashSTime;
        private int FlashCount;
        private boolean FlashStatus;//false:on,true:off
        private long LastFlashTime;
        private long FinalFlashTime;

        public GPIOThread() {

        }

        public int getPFlag() {
            int pflag = 1;
            return pflag;
        }

        @Override
        public void run() {
            checkStatus(true);
            SerialCoreManager.setOnStatusChangeListener(mOnStatusChangeListener);
            if (Build.VERSION.SDK_INT >= 23) {
                int flag = getPFlag();
                try {
                    initLEDDevice();
                    while (!Stop) {
                        if (ActionList.size() > 0) {
                            switch (ICheckApplication.Param_EnableRGBLed) {
                                case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
                                case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
                                    try {
                                        Object obj = ActionList.get(0).Obj;
                                        switch (ActionList.get(0).Action) {
                                            case CtrlGPIOPulse:
                                                CtrlLEDPulse(obj);
                                                break;
                                            default:
                                                break;
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                            }
                            try {
                                wLock.lock();
                                ActionList.remove(0);
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                try {
                                    wLock.unlock();
                                } catch (Exception e) {
                                }
                            }
                        }

                        if (flag > getPFlag()) {
                            switch (ICheckApplication.Param_EnableRGBLed) {
                                case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
                                case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
                                    Polling();
                                    break;
                            }
                            flag = 0;
                        } else {
                            flag++;
                        }

                        try {
                            sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            SerialCoreManager.removeOnStatusChangeListener(mOnStatusChangeListener);
            try {
                if (PosiflexOpenPort) {
                    UsbDevice si_device = findPosiflexLED();
                    if (si_device != null) {
                        int res = -1;
                        res = SIFunctions.ClosePort(si_device.getDeviceName());
                        PosiflexOpenPort = false;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            isOver = true;
        }

        private void checkF5() {
            boolean is_needflash = false;
//            int rec_s = SerialCoreManager.instance().getReceiveStatus();
//            switch (rec_s) {
//                case SerialCoreManager.RECEIVE_STATUS_WAIT_TAKE_CARD:// 等待取卡
//                case SerialCoreManager.RECEIVE_STATUS_READ_CARD:// 等待收卡
//                    if (LEDExMode != LED_EX_FLASH_ALWAYS)
//                        LEDExMode = LED_EX_FLASH_ALWAYS;
//                    is_needflash = true;
//                    break;
//            }
//            boolean is_card_hold = SerialCoreManager.instance().isCardHold;
//            if (is_card_hold) {
//                if (LEDExMode != LED_EX_FLASH_ALWAYS)
//                    LEDExMode = LED_EX_FLASH_ALWAYS;
//                is_needflash = true;
//            }

//            boolean on_feed = SerialCoreManager.instance().DeviceCardOutStatus.DI07;
//            if (on_feed) {
//                if (LEDExMode != LED_EX_FLASH_ALWAYS)
//                    LEDExMode = LED_EX_FLASH_ALWAYS;
//                is_needflash = true;
//            }

            if (isIdle()) {
//                boolean capture_full = SerialCoreManager.instance().DevicePatchNoticeStatus.DI03;
//                if (capture_full) {
//                    if (LEDExMode != LED_EX_FLASH_ALWAYS)
//                        LEDExMode = LED_EX_FLASH_ALWAYS;
//                    is_needflash = true;
//                }
            }

            if (!is_needflash && LEDExMode == LED_EX_FLASH_ALWAYS) {
                checkStatus(false);
            }
//            System.out.println("GPIO NowLedStatus:" + NowLedStatus + " ReceiveStatus:" + rec_s
//                    + " LEDExMode:" + LEDExMode + " isCardHold:" + is_card_hold);
//            if (LEDStatus != LED_EX_FLASH_ALWAYS) {
//                flashF5(LED_EX_FLASH_ALWAYS);
//            }
            switch (LEDExMode) {
                case LED_EX_FLASH_GREEN_10_3://任一卡閘沒有卡片或缺少卡匣
                    checkLEDExMode(7, 3, 500, GPIOManager.LED_STATUS_GREEN);
                    break;
                case LED_EX_FLASH_RED_5_1://卡紙或沒紙
                    checkLEDExMode(3, 2, 500, GPIOManager.LED_STATUS_RED);
                    break;
                case LED_EX_FLASH_ALWAYS:// 卡槽即滿
                    if (NowLedStatus != LED_EX_FLASH_ALWAYS) {
                        flashF5(LED_EX_FLASH_ALWAYS);
                    }
                    break;
                case LED_EX_ON_ALWAYS:// 卡槽即滿
                    if (NowLedStatus != LED_EX_ON_ALWAYS) {
                        ctrlF5(LED_EX_ON_ALWAYS);
                    }
                    break;
                case LED_EX_FLASH_NONE:
                    if (LEDStatus == LED_STATUS_RED) {
                        if (NowLedStatus != LED_EX_ON_ALWAYS) {
                            ctrlF5(LED_EX_ON_ALWAYS);
                        }
                    } else {
                        if (NowLedStatus != LED_EX_OFF) {
                            stopF5LED();
                        }
                    }
                    break;
            }
        }


        private void Polling() {
            try {
                switch (ICheckApplication.Param_EnableRGBDevice) {
                    case KioskSys.ENABLE_RGB_DEVICE_F5:
                        checkF5();
                        return;
                }

                switch (LEDExMode) {
                    case LED_EX_FLASH_GREEN_10_3:
                        checkLEDExMode(7, 3, 500, GPIOManager.LED_STATUS_GREEN);
                        break;
                    case LED_EX_FLASH_RED_5_1:
                        checkLEDExMode(3, 2, 500, GPIOManager.LED_STATUS_RED);
                        break;
                    case LED_EX_FLASH_NONE:
                    default:
                        if (System.currentTimeMillis() - LastChangeTime > 3 * 1000) {
                            System.out.println("GPIO SET " + LEDStatus + " NowLedStatus:" + NowLedStatus);
                            int led_io = LEDStatus;
                            if (led_io == LED_STATUS_EDC_GREEN) {
                                switch (ICheckApplication.Param_EDCPaymentShowLEDMode) {
                                    case KioskSys.EDC_PAYMENT_SHOW_LED_MODE_GREEN:
                                        led_io = 0;
                                        break;
                                    case KioskSys.EDC_PAYMENT_SHOW_LED_MODE_RAINBOW:
                                        led_io = 1;
                                        break;
                                }
                            }

                            switch (ICheckApplication.Param_EnableRGBDevice) {
                                case KioskSys.ENABLE_RGB_DEVICE_POSIFLEX:
                                    switch (ICheckApplication.Param_EnableRGBLed) {
                                        case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
                                            if (led_io != NowLedStatus) {
                                                ctrlPosiflex(led_io);
                                            }
//                                            if (mGPIO.gpioRead(led_io) == 1) {
//                                                ctrlGPIO(led_io);
//                                            }
                                            break;
                                        case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
                                            if (LEDStatus == LED_STATUS_GREEN) {
                                                if (NowLedStatus != -1) {
                                                    stopPosiflexLED();
                                                }
                                            } else {
                                                if (led_io != NowLedStatus) {
                                                    ctrlPosiflex(led_io);
                                                }
                                            }
                                            break;
                                    }
                                    break;
                                case KioskSys.ENABLE_RGB_DEVICE_GPIO:
                                    switch (ICheckApplication.Param_EnableRGBLed) {
                                        case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
//                                            if (mGPIO.gpioRead(led_io) == 1) {
//                                                ctrlGPIO(led_io);
//                                            }
                                            break;
                                        case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
                                            if (LEDStatus == LED_STATUS_GREEN) {
                                                offGPIO();
                                            } else {
//                                                if (mGPIO.gpioRead(led_io) == 1) {
//                                                    ctrlGPIO(led_io);
//                                                }
                                            }
                                            break;
                                    }
                                    break;
                            }
                        }
                        break;
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
            }
        }

        private boolean isIdle() {
            if ((MainFragment.getInstance() != null && MainFragment.getInstance().isNowTopView)
                    || StandbyWelcomeFragment.getInstance() != null) {
                return true;
            }
            return false;
        }

        public void checkLEDExMode(int all_sec, int flash_count, long flash_m_sec, int led) {
            switch (ICheckApplication.Param_EnableRGBDevice) {
                case KioskSys.ENABLE_RGB_DEVICE_F5:
                    if (!isIdle()) {
                        if (NowLedStatus != -1) {
                            stopF5LED();
                        }
                        return;
                    }
                    break;
            }

            if (System.currentTimeMillis() - LastFlashTime >= all_sec * 1000) {
                resetFlash();
            }
            if (FlashCount < (flash_count) || ((FlashCount >= flash_count) && !FlashStatus)) {
                long t = System.currentTimeMillis() - LastFlashTime;
                if (t >= flash_m_sec) {
                    FlashStatus = !FlashStatus;
                    if (FlashStatus) {
                        switch (ICheckApplication.Param_EnableRGBDevice) {
                            case KioskSys.ENABLE_RGB_DEVICE_F5:
                                stopF5LED();
                                break;
                            case KioskSys.ENABLE_RGB_DEVICE_POSIFLEX:
                                stopPosiflexLED();
                                break;
                            case KioskSys.ENABLE_RGB_DEVICE_GPIO:
                                offGPIO();
                                break;
                        }
//                        FlashCount++;
                        switch (ICheckApplication.Param_EnableRGBLed) {
                            case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
                                break;
                            case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
                                FlashCount++;
                                break;
                        }
                    } else {
                        switch (ICheckApplication.Param_EnableRGBDevice) {
                            case KioskSys.ENABLE_RGB_DEVICE_F5:
                                ctrlF5(led);
                                break;
                            case KioskSys.ENABLE_RGB_DEVICE_POSIFLEX:
                                ctrlPosiflex(led);
                                break;
                            case KioskSys.ENABLE_RGB_DEVICE_GPIO:
                                ctrlGPIO(led);
                                break;
                        }
                        switch (ICheckApplication.Param_EnableRGBLed) {
                            case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
                                FlashCount++;
                                break;
                            case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
                                break;
                        }
                    }
                    LastFlashTime = System.currentTimeMillis();
                }
            }
        }

        public void changeLEDExMode(int mode) {
            if (LEDExMode == mode) {
                return;
            }
            LEDExMode = mode;
            resetFlash();
        }

        public void resetFlash() {
            FlashSTime = System.currentTimeMillis();
            LastFlashTime = System.currentTimeMillis();
            FinalFlashTime = System.currentTimeMillis();
            FlashCount = 0;
            switch (ICheckApplication.Param_EnableRGBLed) {
                case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
                    FlashStatus = false;
                    break;
                case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
                    FlashStatus = true;
                    break;
            }
        }

        public void checkStatus(boolean check_core) {
            try {
                if (check_core) {
                    while (!Stop && SerialCoreManager.instance() == null) {
                        ReaderTools.Sleep(100);
                    }
                }

//                boolean near_full = SerialCoreManager.instance().DevicePatchNoticeStatus.DI04;
//                boolean near_low = SerialCoreManager.instance().DevicePatchNoticeStatus.DI07;

                int led_ex_mode = 0;
//                switch (ICheckApplication.Param_IssueCardModule) {
//                    case KioskSys.ISSUE_CARD_MODULE_PRINT_PIN:
//                    case KioskSys.ISSUE_CARD_MODULE_PRINT_QRCODE:
//                    case KioskSys.ISSUE_CARD_MODULE_PRINT_URL_QRCODE:
//                    case KioskSys.ISSUE_CARD_MODULE_PRINT_HUNDURE_QRCODE:
//                    case KioskSys.ISSUE_CARD_MODULE_NONE:
//                        break;
//                    case KioskSys.ISSUE_CARD_MODULE_F5:
//                        if (!cst1_low || !cst2_low) {
//                            led_ex_mode = LED_EX_FLASH_GREEN_10_3;
//                        }
////                        if (capture_full) {
////                            led_ex_mode = LED_EX_FLASH_ALWAYS;
////                        }
//                        if (!SerialCoreManager.instance().DeviceCloudBOXStatus.ConnectStatus) {
//                            led_ex_mode = LED_EX_ON_ALWAYS;
//                        }
//                        if (!SerialCoreManager.instance().DeviceReaderOutStatus.ConnectStatus) {
//                            led_ex_mode = LED_EX_ON_ALWAYS;
//                        }
//                        if (!SerialCoreManager.instance().DevicePrinterStatus.ConnectStatus) {
//                            led_ex_mode = LED_EX_ON_ALWAYS;
//                        }
//                        break;
//                    case KioskSys.ISSUE_CARD_MODULE_F3:
//                    case KioskSys.ISSUE_CARD_MODULE_F3_IP:
//                    case KioskSys.ISSUE_CARD_MODULE_F3_EX:
//                    case KioskSys.ISSUE_CARD_MODULE_F3_EX_IP:
//                    case KioskSys.ISSUE_CARD_MODULE_F3_KIOSK_MODULE:
//                    case KioskSys.ISSUE_CARD_MODULE_POSIFLEX:
//                    case KioskSys.ISSUE_CARD_MODULE_CRT_591Y:
//                    case KioskSys.ISSUE_CARD_MODULE_NEW_CRT_591Y:
//                        switch (ICheckApplication.Param_EnableRGBDevice) {
//                            case KioskSys.ENABLE_RGB_DEVICE_F5:
//                                switch (ICheckApplication.Param_IssueCardModule) {
//                                    case KioskSys.ISSUE_CARD_MODULE_CRT_591Y:
//                                    case KioskSys.ISSUE_CARD_MODULE_NEW_CRT_591Y:
//                                        if (!has_card) {
//                                            led_ex_mode = LED_EX_ON_ALWAYS;
//                                        }
//                                        if (!SerialCoreManager.instance().DeviceCloudBOXStatus.ConnectStatus) {
//                                            led_ex_mode = LED_EX_ON_ALWAYS;
//                                        }
//                                        if (!SerialCoreManager.instance().DeviceReaderOutStatus.ConnectStatus) {
//                                            led_ex_mode = LED_EX_ON_ALWAYS;
//                                        }
//                                        if (!SerialCoreManager.instance().DevicePrinterStatus.ConnectStatus) {
//                                            led_ex_mode = LED_EX_ON_ALWAYS;
//                                        }
//                                        System.out.println("LEDRGB " + has_card + " " + SerialCoreManager.instance().DeviceCloudBOXStatus.ConnectStatus
//                                                + " " + SerialCoreManager.instance().DeviceReaderOutStatus.ConnectStatus
//                                                + " " + SerialCoreManager.instance().DevicePrinterStatus.ConnectStatus
//                                        );
//                                        break;
//                                    default:
//                                        break;
//                                }
//                                break;
//                            case KioskSys.ENABLE_RGB_DEVICE_POSIFLEX:
//                            case KioskSys.ENABLE_RGB_DEVICE_GPIO:
//                            default:
//                                if (!has_card) {
//                                    led_ex_mode = LED_EX_FLASH_GREEN_10_3;
//                                }
//                                if (card_full) {
//                                    led_ex_mode = LED_EX_FLASH_GREEN_10_3;
//                                }
//                                if (near_low) {
//                                    led_ex_mode = LED_EX_FLASH_GREEN_10_3;
//                                }
//                                if (near_full) {
//                                    led_ex_mode = LED_EX_FLASH_GREEN_10_3;
//                                }
//                                break;
//                        }
//                        break;
//                    default:
//                        if (!has_card) {
//                            led_ex_mode = LED_EX_FLASH_GREEN_10_3;
//                        }
//                        break;
//                }

                switch (ICheckApplication.Param_PrinterModule) {
                    case KioskSys.PRINTER_MODULE_RS232LIB:
                    case KioskSys.PRINTER_MODULE_USBLIB:
                    case KioskSys.PRINTER_MODULE_POSIFLEX:
                        try {
//                            boolean alarm = SerialCoreManager.instance().DevicePatchNoticeStatus.MainAlarmRelayStatus;
//                            if (alarm) {
//                                led_ex_mode = LED_EX_FLASH_RED_5_1;
//                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                }
                changeLEDExMode(led_ex_mode);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void initLEDDevice() {
            switch (ICheckApplication.Param_EnableRGBDevice) {
                case KioskSys.ENABLE_RGB_DEVICE_POSIFLEX:
                    break;
                case KioskSys.ENABLE_RGB_DEVICE_GPIO:
                    initGPIO();
                    break;
            }
        }


        public void CtrlLEDPulse(Object obj) {
            ActionPackage ap = (ActionPackage) obj;
            int gpio = (int) ap.Obj1;
            LastChangeTime = System.currentTimeMillis();
            switch (ICheckApplication.Param_EnableRGBDevice) {
                case KioskSys.ENABLE_RGB_DEVICE_POSIFLEX:
                    ctrlPosiflex(gpio);
                    break;
                case KioskSys.ENABLE_RGB_DEVICE_GPIO:
                    ctrlGPIO(gpio);
                    break;
            }
            NowLedStatus = gpio;
        }

        //
        public boolean flashF5(int gpio) {
            boolean result = false;
            try {
//                switch (ICheckApplication.Param_IssueCardModule) {
//                    case KioskSys.ISSUE_CARD_MODULE_F5:
//                        result = SerialCoreManager.instance().cardOutThread.F5LEDCtrl(F5Tools.PM_LED_INDICATOR_FLASH);
//                        break;
//                    case KioskSys.ISSUE_CARD_MODULE_CRT_591Y:
//                    case KioskSys.ISSUE_CARD_MODULE_NEW_CRT_591Y:
//                        result = SerialCoreManager.instance().cardOutThread.CRT591YLEDCtrl(CRT591YTools.PM_LED_GREEN, CRT591YTools.CTRL_LED_FLASH_BY_500MS);
//                        break;
//                }
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            if (result)
                NowLedStatus = gpio;
            return result;
        }

        public boolean ctrlF5(int gpio) {
            boolean result = false;
            try {
//                switch (ICheckApplication.Param_IssueCardModule) {
//                    case KioskSys.ISSUE_CARD_MODULE_F5:
//                        result = SerialCoreManager.instance().cardOutThread.F5LEDCtrl(F5Tools.PM_LED_INDICATOR_ON);
//                        break;
//                    case KioskSys.ISSUE_CARD_MODULE_CRT_591Y:
//                    case KioskSys.ISSUE_CARD_MODULE_NEW_CRT_591Y:
//                        byte led_pm = CRT591YTools.PM_LED_GREEN;
//                        switch (gpio) {
//                            case LED_STATUS_RED:
//                                led_pm = CRT591YTools.PM_LED_RED;
//                                break;
//                            case LED_STATUS_RAINBOW:
//                                led_pm = CRT591YTools.PM_LED_ORANGE;
//                                break;
//                            case LED_STATUS_GREEN:
//                            default:
//                                break;
//                        }
//                        result = SerialCoreManager.instance().cardOutThread.CRT591YLEDCtrl(led_pm, CRT591YTools.CTRL_LED_ON);
//                        break;
//                }
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            if (result)
                NowLedStatus = gpio;
            return result;
        }

        public boolean stopF5LED() {
            boolean result = false;
            try {
//                switch (ICheckApplication.Param_IssueCardModule) {
//                    case KioskSys.ISSUE_CARD_MODULE_F5:
//                        result = SerialCoreManager.instance().cardOutThread.F5LEDCtrl(F5Tools.PM_LED_INDICATOR_OFF);
//                        break;
//                    case KioskSys.ISSUE_CARD_MODULE_CRT_591Y:
//                    case KioskSys.ISSUE_CARD_MODULE_NEW_CRT_591Y:
//                        result = SerialCoreManager.instance().cardOutThread.CRT591YLEDCtrl(CRT591YTools.PM_LED_GREEN, CRT591YTools.CTRL_LED_OFF);
//                        break;
//                }
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            if (result)
                NowLedStatus = -1;
            return result;
        }

        //Posiflex
        private UsbDevice findPosiflexLED() {
            try {
                MainActivity act = MainActivity.instance;
                if (act == null) return null;

                if (!act.mPosiflexDeviceManager.isInitLEDDevicePermission) return null;

                return act.mPosiflexDeviceManager.findSIDevice();
            } catch (Exception e) {
            }
            return null;
        }

        public void ctrlPosiflex(int gpio) {
            try {
                UsbDevice led_device = findPosiflexLED();
                if (led_device == null) return;

                switch (gpio) {
                    case LED_STATUS_GREEN:
                        showPosiflexLEDColor(led_device, 0, 255, 0);
                        break;
                    case LED_STATUS_RAINBOW:
                        showPosiflexLEDColor(led_device, 0, 0, 255);
                        break;
                    case LED_STATUS_RED:
                        showPosiflexLEDColor(led_device, 255, 0, 0);
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            NowLedStatus = gpio;
        }

        private static final int SI_BAUDRATE = 115200;
        public boolean PosiflexOpenPort = false;

        public boolean showPosiflexLEDColor(UsbDevice si_device, int r, int g, int b) {
            if (si_device == null) return false;
            boolean result = false;
            try {
                int res = -1;
                if (!PosiflexOpenPort) {
                    res = SIFunctions.OpenPort(si_device.getDeviceName(), SI_BAUDRATE);
                    PosiflexOpenPort = true;
                }
                res = SIFunctions.SetLedColor(si_device.getDeviceName(),
                        r, g, b, 0, 0, 0);
//                res = SIFunctions.ClosePort(si_device.getDeviceName());
                result = true;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return result;
        }


        public boolean stopPosiflexLED() {
            UsbDevice si_device = findPosiflexLED();
            if (si_device == null) return false;
            boolean result = false;
            try {
                int res = -1;
                if (!PosiflexOpenPort) {
                    res = SIFunctions.OpenPort(si_device.getDeviceName(), SI_BAUDRATE);
                    PosiflexOpenPort = true;
                }
                res = SIFunctions.SetStop(si_device.getDeviceName());
//                res = SIFunctions.ClosePort(si_device.getDeviceName());
                result = true;
            } catch (Exception e) {
                e.printStackTrace();
            }
            NowLedStatus = -1;
            return result;
        }

        // GPIO
        private void initGPIO() {
            try {
//                mGPIO = new Gpio(mCtxt);
//                mGPIO.gpioDirection(3, 1, 1);
//                mGPIO.gpioDirection(2, 1, 1);
//                mGPIO.gpioDirection(1, 1, 1);
//                switch (ICheckApplication.Param_EnableRGBLed) {
//                    case KioskSys.ENABLE_RGB_LED_NORMAL_ON:
//                        mGPIO.gpioDirection(0, 1, 0);
//                        break;
//                    case KioskSys.ENABLE_RGB_LED_NORMAL_OFF:
//                    case KioskSys.ENABLE_RGB_LED_DISABLE:
//                    default:
//                        mGPIO.gpioDirection(0, 1, 1);
//                        break;
//                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void closeGPIO(int gpio) {
//            int io = mGPIO.gpioRead(gpio);
//            if (io == 0) {
//                mGPIO.gpioWrite(gpio, 1);
//            }
        }

        public void offGPIO() {
            try {
                closeGPIO(0);
                closeGPIO(1);
                closeGPIO(2);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public void ctrlGPIO(int gpio) {
            try {
                closeGPIO(0);
                closeGPIO(1);
                closeGPIO(2);
//                mGPIO.gpioWrite(gpio, 0);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public void setStop() {
            Stop = true;
        }

        private OnStatusChangeListener mOnStatusChangeListener = new OnStatusChangeListener() {
            @Override
            public void onStatusChange(int device, KioskDeviceStatus obj) {
                checkStatus(false);
            }
        };

    }

}
