package sonas.griever.shopee.protocol;

import android_serialport_api.SerialPort;

import org.json.JSONObject;

import sonas.griever.shopee.protocol.HilleverTools.AutoCabinetSlot;
import sonas.griever.shopee.protocol.HilleverTools.HilleverPack;
import sonas.griever.soyal.tool.ReaderTools.SerialException;

/**
 * 蝦皮繳費機與皇丞控制板的接點語意。
 * <p>
 * 底層仍是取餐櫃協議的通道與燈控指令，這裡依接點表改成機台功能名稱。
 * 請求格式跟隨 {@link HilleverTools#protocolVersion}（V3 或 V4）。
 * </p>
 * <p>
 * {@code 0x0A} Sensor 狀態位元組與接點：
 * 位 0 開門 Sensor = pin3、pin14；
 * 位 1 關門 Sensor = pin1、pin12；
 * 位 2 防夾 Sensor = pin9、pin16。
 * 位元為 1 表示該 Sensor 觸發。異常開啟把上門、下門的回饋位元 1 視為開。
 * </p>
 */
public final class HilleverMachineIo {

    private HilleverMachineIo() {
    }

    /** Port 1，協議第一格 */
    public static final int SLOT_PORT_1 = 0;
    /** Port 2，協議第二格 */
    public static final int SLOT_PORT_2 = 1;
    /** Port 3，協議第三格 */
    public static final int SLOT_PORT_3 = 2;
    /** Port 4，協議第四格 */
    public static final int SLOT_PORT_4 = 3;

    /** Printer 門鎖：手動櫃門控制／狀態，通道 0 */
    public static final int CH_PRINTER_LOCK = 0;
    /** 上門電插鎖：格內燈控，通道 0。0x01 開、0x00 關 */
    public static final int CH_UPPER_ELECTRIC_LOCK = 0;
    /** 下門電插鎖：廚房燈控，通道 0。0x01 開、0x00 關 */
    public static final int CH_LOWER_ELECTRIC_LOCK = 0;
    /** 上門磁吸鎖：格內燈控，通道 1。接點與協議相反，送 0x00 為開、0x01 為關 */
    public static final int CH_UPPER_MAGNETIC_LOCK = 1;
    /**
     * 遠端斷電：手動櫃門控制。接點表命令通道為 0x03
     * （該列位置標成第三格，與 0x00／0x01 的 0-based 通道不一致，此處照命令位元組）。
     */
    public static final int CH_REMOTE_POWER_CUT = 3;

    /**
     * 一次 {@code 0x0A} 查詢解出的數位輸入。各欄為對應 Sensor 位元是否為 1。
     */
    public static final class SensorInputs {
        /** Port 1／pin3、pin14：上門電插鎖回饋 */
        public final boolean upperElectricLock;
        /** Port 1／pin9、pin16：下門電插鎖回饋 */
        public final boolean lowerElectricLock;
        /** Port 2／pin1、pin12：上門磁吸鎖回饋 */
        public final boolean upperMagneticLock;
        /** Port 2／pin3、pin14：震動感測 */
        public final boolean vibration;
        /** Port 2／pin9、pin16：水侵感測 */
        public final boolean waterIntrusion;
        /** Port 3／pin1、pin12：斷電告知 */
        public final boolean powerCutNotify;
        /** Port 3／pin3、pin14：流道板金 switch（外） */
        public final boolean chuteOuterSwitch;
        /** Port 3／pin9、pin16：流道板金 switch（內） */
        public final boolean chuteInnerSwitch;
        /** Port 4／pin1、pin12：Hopper 大盤定位 */
        public final boolean hopperPlatePosition;

        public SensorInputs(boolean upperElectricLock, boolean lowerElectricLock,
                            boolean upperMagneticLock, boolean vibration, boolean waterIntrusion,
                            boolean powerCutNotify, boolean chuteOuterSwitch, boolean chuteInnerSwitch,
                            boolean hopperPlatePosition) {
            this.upperElectricLock = upperElectricLock;
            this.lowerElectricLock = lowerElectricLock;
            this.upperMagneticLock = upperMagneticLock;
            this.vibration = vibration;
            this.waterIntrusion = waterIntrusion;
            this.powerCutNotify = powerCutNotify;
            this.chuteOuterSwitch = chuteOuterSwitch;
            this.chuteInnerSwitch = chuteInnerSwitch;
            this.hopperPlatePosition = hopperPlatePosition;
        }
    }

    /**
     * Printer 門鎖開（手動櫃門控制，通道 0）。協議只有開，沒有關。
     */
    public static HilleverPack openPrinterLock(SerialPort sp, int deviceId) throws SerialException {
        return HilleverTools.openManualDoor(sp, deviceId, CH_PRINTER_LOCK);
    }

    /**
     * Printer 門鎖回饋（手動門狀態，通道 0）。
     *
     * @return 0=關、1=開，失敗時 -1
     */
    public static int queryPrinterLock(SerialPort sp, int deviceId) throws SerialException {
        return HilleverTools.getManualLockState(
                HilleverTools.queryManualDoorLockStatus(sp, deviceId, CH_PRINTER_LOCK));
    }

    /**
     * 上門電插鎖。{@code open} 為 true 送開（燈控 0x01），false 送關（0x00）。
     */
    public static HilleverPack setUpperElectricLock(SerialPort sp, int deviceId, boolean open)
            throws SerialException {
        return HilleverTools.controlCellLight(sp, deviceId, CH_UPPER_ELECTRIC_LOCK, light(open));
    }

    /**
     * 下門電插鎖。{@code open} 為 true 送開，false 送關。
     */
    public static HilleverPack setLowerElectricLock(SerialPort sp, int deviceId, boolean open)
            throws SerialException {
        return HilleverTools.controlKitchenLight(sp, deviceId, CH_LOWER_ELECTRIC_LOCK, light(open));
    }

    /**
     * 上門磁吸鎖。{@code open} 為 true 送開，false 送關。
     * 廠商接點開、關與協議相反，這裡把燈控位元對調。
     */
    public static HilleverPack setUpperMagneticLock(SerialPort sp, int deviceId, boolean open)
            throws SerialException {
        return HilleverTools.controlCellLight(sp, deviceId, CH_UPPER_MAGNETIC_LOCK, light(!open));
    }

    /**
     * 遠端斷電（手動櫃門控制，通道見 {@link #CH_REMOTE_POWER_CUT}）。
     */
    public static HilleverPack remotePowerCut(SerialPort sp, int deviceId) throws SerialException {
        return HilleverTools.openManualDoor(sp, deviceId, CH_REMOTE_POWER_CUT);
    }

    /**
     * 送一次自動櫃 Sensor 全查詢（0x0A），並依接點表拆成機台輸入。
     *
     * @return 四格都解析到時才有值，否則 null
     */
    public static SensorInputs querySensorInputs(SerialPort sp, int deviceId) throws SerialException {
        return parseSensorInputs(HilleverTools.queryAutoCabinetSensors(sp, deviceId));
    }

    /**
     * 解析既有的 0x0A 回應，不再送指令。
     */
    public static SensorInputs parseSensorInputs(HilleverPack pack) {
        AutoCabinetSlot[] slots = HilleverTools.parseAutoCabinetSensors(pack);
        AutoCabinetSlot port1 = HilleverTools.findAutoSlot(slots, SLOT_PORT_1);
        AutoCabinetSlot port2 = HilleverTools.findAutoSlot(slots, SLOT_PORT_2);
        AutoCabinetSlot port3 = HilleverTools.findAutoSlot(slots, SLOT_PORT_3);
        AutoCabinetSlot port4 = HilleverTools.findAutoSlot(slots, SLOT_PORT_4);
        if (port1 == null || port2 == null || port3 == null || port4 == null) {
            return null;
        }
        return new SensorInputs(
                port1.isBitOn(HilleverTools.SENSOR_BIT_OPEN_DOOR),
                port1.isBitOn(HilleverTools.SENSOR_BIT_ANTI_PINCH),
                port2.isBitOn(HilleverTools.SENSOR_BIT_CLOSE_DOOR),
                port2.isBitOn(HilleverTools.SENSOR_BIT_OPEN_DOOR),
                port2.isBitOn(HilleverTools.SENSOR_BIT_ANTI_PINCH),
                port3.isBitOn(HilleverTools.SENSOR_BIT_CLOSE_DOOR),
                port3.isBitOn(HilleverTools.SENSOR_BIT_OPEN_DOOR),
                port3.isBitOn(HilleverTools.SENSOR_BIT_ANTI_PINCH),
                port4.isBitOn(HilleverTools.SENSOR_BIT_CLOSE_DOOR));
    }

    /**
     * 由 {@link #toStatusJson} 還原。解析失敗回 null。
     */
    public static SensorInputs fromStatusJson(String json) {
        if (json == null || !json.startsWith("{")) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(json);
            return new SensorInputs(
                    o.optInt("upperElectricLock") == 1,
                    o.optInt("lowerElectricLock") == 1,
                    o.optInt("upperMagneticLock") == 1,
                    o.optInt("vibration") == 1,
                    o.optInt("waterIntrusion") == 1,
                    o.optInt("powerCutNotify") == 1,
                    o.optInt("chuteOuterSwitch") == 1,
                    o.optInt("chuteInnerSwitch") == 1,
                    o.optInt("hopperPlatePosition") == 1);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 商流流道信號為 0：Port 3 pin3、pin14 沒有信號。
     */
    public static boolean isMerchantChuteReady(SensorInputs in) {
        return in != null && !in.chuteOuterSwitch;
    }

    /**
     * 找零流道信號為 1：Port 3 pin9、pin16 有信號。
     */
    public static boolean isChangeChuteReady(SensorInputs in) {
        return in != null && in.chuteInnerSwitch;
    }

    /** 可按清帳：商流信號 0，且找零信號 1。 */
    public static boolean canStartClearing(SensorInputs in) {
        return isMerchantChuteReady(in) && isChangeChuteReady(in);
    }

    /** 清帳結束可回首頁：商流信號 1，且找零信號 0。 */
    public static boolean canFinishClearing(SensorInputs in) {
        return in != null && in.chuteOuterSwitch && !in.chuteInnerSwitch;
    }

    /**
     * 給操作紀錄看的流道微動開關。只標實際信號 0 或 1。
     */
    public static String describeChuteSwitches(SensorInputs in) {
        if (in == null) {
            return "(pin3、pin14) bit 0無資料 (pin9、pin16) bit 2無資料";
        }
        return "(pin3、pin14) bit 0=" + bit(in.chuteOuterSwitch)
                + " (pin9、pin16) bit 2=" + bit(in.chuteInnerSwitch);
    }

    /**
     * 固定欄位順序的狀態字串，供比對是否變化，以及寫進設備狀態後回傳 server。
     * printerLock 為手動門回饋：0 關、1 開。其餘為 Sensor 位元：1 觸發、0 未觸發。
     */
    public static String toStatusJson(SensorInputs in, int printerLock) {
        return "{\"printerLock\":" + printerLock
                + ",\"upperElectricLock\":" + bit(in.upperElectricLock)
                + ",\"lowerElectricLock\":" + bit(in.lowerElectricLock)
                + ",\"upperMagneticLock\":" + bit(in.upperMagneticLock)
                + ",\"vibration\":" + bit(in.vibration)
                + ",\"waterIntrusion\":" + bit(in.waterIntrusion)
                + ",\"powerCutNotify\":" + bit(in.powerCutNotify)
                + ",\"chuteOuterSwitch\":" + bit(in.chuteOuterSwitch)
                + ",\"chuteInnerSwitch\":" + bit(in.chuteInnerSwitch)
                + ",\"hopperPlatePosition\":" + bit(in.hopperPlatePosition)
                + "}";
    }

    private static int bit(boolean on) {
        return on ? 1 : 0;
    }

    private static int light(boolean open) {
        return open ? HilleverTools.LIGHT_ON : HilleverTools.LIGHT_OFF;
    }
}
