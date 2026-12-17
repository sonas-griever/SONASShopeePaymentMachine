package sonas.griever.shopee.protocol;

import android_serialport_api.SerialPort;

import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.soyal.tool.ReaderTools.SerialException;

/**
 * 皇丞 HillEver 取餐櫃控制板串接（RS485 / USB）。
 * <p>
 * 通訊：115200 8N1，資料為十六進位位元組。
 * 與 {@link sonas.griever.jcm.device.JCMID003}、{@link sonas.griever.jcm.device.JCMSH410} 相同，
 * 透過 {@link SerialPort#writeCmd(byte[], long)} 下指令並讀回應。
 * </p>
 * <p>
 * {@link #protocolVersion} 預設 {@link ProtocolVersion#V4}（Ver.4.0.2：請求加 2 bytes 累加 CRC、
 * 心跳帶標誌碼、支援 UID）。設為 {@link ProtocolVersion#V3} 時維持 Ver.3.0.0 請求格式（無 CRC）。
 * 下位機回應在兩版皆不加 CRC。設備 ID 查詢 (0x09) 兩版皆為 4 bytes，不加 CRC。
 * </p>
 */
public final class HilleverTools {

    private HilleverTools() {
    }

    /** 請求組包版本。V4 為現場新板；舊板改為 {@link ProtocolVersion#V3}。 */
    public static ProtocolVersion protocolVersion = ProtocolVersion.V4;

    public enum ProtocolVersion {
        /** Ver.3.0.0：請求無 CRC，心跳為 AA + ID + 00 + CC */
        V3,
        /** Ver.4.0.2：多數請求在尾碼前加 2 bytes 累加和 */
        V4
    }

    /** 送收間隔（毫秒），與 JCM 類設備慣例相同，可依線路與下位機調整 */
    public static int COMDelay = 200;

    /** 協定頭，固定為 0xAA */
    public static final byte FRAME_HEAD = (byte) 0xAA;

    /** 協定尾，固定為 0xCC */
    public static final byte FRAME_TAIL = (byte) 0xCC;

    /** 廣播設備 ID（僅「設備 ID 查詢」指令使用，下位機仍以自己的站號回覆） */
    public static final byte DEVICE_ID_BROADCAST = (byte) 0xFF;

    /** 命令：心跳 */
    public static final byte CMD_HEARTBEAT = 0x00;
    /** 命令：韌體版本 */
    public static final byte CMD_FIRMWARE_VERSION = 0x01;
    /** 命令：自動門狀態查詢 */
    public static final byte CMD_AUTO_DOOR_STATUS = 0x02;
    /** 命令：自動櫃門控制（DC 馬達） */
    public static final byte CMD_AUTO_DOOR_DC = 0x03;
    /** 命令：櫃格內部燈狀態 */
    public static final byte CMD_CELL_LIGHT_STATUS = 0x04;
    /** 命令：櫃格內部燈控制 */
    public static final byte CMD_CELL_LIGHT_CTRL = 0x05;
    /** 命令：廚房燈狀態 */
    public static final byte CMD_KITCHEN_LIGHT_STATUS = 0x06;
    /** 命令：廚房燈控制 */
    public static final byte CMD_KITCHEN_LIGHT_CTRL = 0x07;
    /** 命令：自動櫃錯誤代碼 */
    public static final byte CMD_AUTO_ERROR_CODE = 0x08;
    /** 命令：設備 ID 查詢（廣播） */
    public static final byte CMD_QUERY_DEVICE_ID = 0x09;
    /** 命令：自動櫃設備 Sensor 全查詢 */
    public static final byte CMD_AUTO_SENSOR_ALL = 0x0A;
    /** 命令：控制板 Reboot */
    public static final byte CMD_REBOOT = 0x0B;
    /** 命令：手動門狀態（電控鎖反饋） */
    public static final byte CMD_MANUAL_DOOR_STATUS = 0x0C;
    /** 命令：手動櫃開門 */
    public static final byte CMD_MANUAL_DOOR_OPEN = 0x0D;
    /** 命令：手動櫃設備狀態全查詢 */
    public static final byte CMD_MANUAL_SENSOR_ALL = 0x0E;
    /** 命令：自動櫃門控制（步進馬達） */
    public static final byte CMD_AUTO_DOOR_STEPPER = 0x0F;
    /** 命令：UID 讀取（V4.0.1 起） */
    public static final byte CMD_UID = 0x10;

    /** V4 心跳請求固定標誌碼 0x26 0x38 0x47 */
    public static final byte HEARTBEAT_MARK_0 = 0x26;
    public static final byte HEARTBEAT_MARK_1 = 0x38;
    public static final byte HEARTBEAT_MARK_2 = 0x47;
    /** V4 UID 請求固定標誌碼 0x22 0x66（此命令不加 CRC） */
    public static final byte UID_MARK_0 = 0x22;
    public static final byte UID_MARK_1 = 0x66;
    /** UID 回應資料長度 */
    public static final int UID_LENGTH = 13;

    /** 通道／格口索引下限（協議 0x00～0x03） */
    public static final byte CHANNEL_MIN = 0x00;
    /** 通道／格口索引上限 */
    public static final byte CHANNEL_MAX = 0x03;
    /** 全格查詢時通道欄固定填入 0xFF */
    public static final byte PLACEHOLDER_FF = (byte) 0xFF;

    /** 心跳回報之設備狀態：Ready */
    public static final byte DEVICE_STATUS_READY = 0x00;
    /** 心跳回報之設備狀態：Booting */
    public static final byte DEVICE_STATUS_BOOTING = 0x01;
    /** 心跳回報之設備狀態：Busy */
    public static final byte DEVICE_STATUS_BUSY = 0x02;
    /** 心跳回報之設備狀態：Error */
    public static final byte DEVICE_STATUS_ERROR = 0x03;

    /** 自動櫃門狀態：櫃門關閉 */
    public static final byte DOOR_STATE_CLOSED = 0x00;
    /** 自動櫃門狀態：櫃門開啟 */
    public static final byte DOOR_STATE_OPEN = 0x01;
    /** 自動櫃門狀態：櫃門忙碌 */
    public static final byte DOOR_STATE_BUSY = 0x02;
    /** 自動櫃門狀態：櫃門錯誤 */
    public static final byte DOOR_STATE_ERROR = 0x03;

    /** 自動櫃門控制：關 */
    public static final byte DOOR_CTRL_CLOSE = 0x00;
    /** 自動櫃門控制：開 */
    public static final byte DOOR_CTRL_OPEN = 0x01;
    /** 自動櫃門控制：強制關 */
    public static final byte DOOR_CTRL_FORCE_CLOSE = 0x02;
    /** 自動櫃門控制：強制開 */
    public static final byte DOOR_CTRL_FORCE_OPEN = 0x03;

    /** 燈：關 */
    public static final byte LIGHT_OFF = 0x00;
    /** 燈：開 */
    public static final byte LIGHT_ON = 0x01;
    /** 燈：閃爍（格內燈 1000ms；廚房燈依協議為短週期閃爍） */
    public static final byte LIGHT_BLINK = 0x02;

    /** 控制類指令回傳之「操作成功」代碼（0x01） */
    public static final byte RESULT_SUCCESS = 0x01;

    /** 門錯誤碼：無異常 */
    public static final int ERR_NONE = 0x00;
    /** 門錯誤碼：門位置異常（可與其他位元疊加） */
    public static final int ERR_DOOR_POSITION = 0x01;
    /** 門錯誤碼：夾到東西 */
    public static final int ERR_PINCH_OBJECT = 0x02;
    /** 門錯誤碼：門 Sensor 異常 */
    public static final int ERR_DOOR_SENSOR = 0x04;
    /** 門錯誤碼：防夾手 Sensor 異常 */
    public static final int ERR_ANTI_PINCH_SENSOR = 0x08;
    /** 門錯誤碼：門做動超時 */
    public static final int ERR_DOOR_TIMEOUT = 0x10;

    /** 自動櫃 Sensor 狀態位元：開門 Sensor（位 0） */
    public static final int SENSOR_BIT_OPEN_DOOR = 0;
    /** 自動櫃 Sensor 狀態位元：關門 Sensor（位 1） */
    public static final int SENSOR_BIT_CLOSE_DOOR = 1;
    /** 自動櫃 Sensor 狀態位元：防夾 Sensor（位 2） */
    public static final int SENSOR_BIT_ANTI_PINCH = 2;
    /** 自動櫃 Sensor 狀態位元：格內燈低位（位 3） */
    public static final int SENSOR_BITS_CELL_LIGHT_LO = 3;
    /** 自動櫃 Sensor 狀態位元：格內燈高位（位 4） */
    public static final int SENSOR_BITS_CELL_LIGHT_HI = 4;
    /** 自動櫃 Sensor 狀態位元：廚房燈低位（位 5） */
    public static final int SENSOR_BITS_KITCHEN_LIGHT_LO = 5;
    /** 自動櫃 Sensor 狀態位元：廚房燈高位（位 6） */
    public static final int SENSOR_BITS_KITCHEN_LIGHT_HI = 6;

    /** 手動櫃狀態位元：門鎖（位 0） */
    public static final int MANUAL_SENSOR_BIT_LOCK = 0;
    /** 手動櫃狀態位元：格內燈低位（位 1） */
    public static final int MANUAL_SENSOR_BITS_CELL_LIGHT_LO = 1;
    /** 手動櫃狀態位元：格內燈高位（位 2） */
    public static final int MANUAL_SENSOR_BITS_CELL_LIGHT_HI = 2;
    /** 手動櫃狀態位元：廚房燈低位（位 3） */
    public static final int MANUAL_SENSOR_BITS_KITCHEN_LIGHT_LO = 3;
    /** 手動櫃狀態位元：廚房燈高位（位 4） */
    public static final int MANUAL_SENSOR_BITS_KITCHEN_LIGHT_HI = 4;

    /**
     * 單次下位機回應封包（原始位元組），供檢查格式與後續解析。
     */
    public static class HilleverPack {
        /** 下位機回傳的完整緩衝區（含頭尾） */
        public byte[] Res;

        /**
         * @param res {@link SerialPort#writeCmd(byte[], long)} 回傳的位元組陣列，可為 null
         */
        public HilleverPack(byte[] res) {
            Res = res;
        }

        /**
         * 檢查是否為合法最小影格：長度至少 4，且首尾為 {@link #FRAME_HEAD}、{@link #FRAME_TAIL}。
         * 設備 ID 查詢 (0x09) 的回應僅四個位元組 {@code AA ?? 09 CC}，無額外資料欄，亦為合法。
         *
         * @return true 表示可安全讀取索引 1（設備 ID）、2（命令 ID）
         */
        public boolean isFormatOk() {
            return Res != null && Res.length >= 4
                    && Res[0] == FRAME_HEAD
                    && Res[Res.length - 1] == FRAME_TAIL;
        }

        /**
         * @return 回應中的設備 ID（影格索引 1）；格式不正確時回傳 0
         */
        public byte getDeviceId() {
            return isFormatOk() ? Res[1] : 0;
        }

        /**
         * @return 回應中的命令 ID（影格索引 2）；格式不正確時回傳 0
         */
        public byte getCmdId() {
            return isFormatOk() ? Res[2] : 0;
        }
    }

    /**
     * 判斷「帶操作結果」之指令是否執行成功（回應中結果欄為 {@link #RESULT_SUCCESS}）。
     * <p>
     * 僅適用：自動／步進門控、格內燈／廚房燈控制、手動開門、Reboot。
     * 不可用於心跳 (0x00)，以免將設備狀態 {@link #DEVICE_STATUS_BOOTING}（0x01）誤判為成功。
     * </p>
     *
     * @param p 下位機回應封包
     * @return 該指令定義之成功時為 true
     */
    public static boolean isOperationSuccess(HilleverPack p) {
        if (!p.isFormatOk() || p.Res.length < 5) {
            return false;
        }
        byte cmd = p.getCmdId();
        switch (cmd) {
            case CMD_AUTO_DOOR_DC:
            case CMD_AUTO_DOOR_STEPPER:
            case CMD_CELL_LIGHT_CTRL:
            case CMD_KITCHEN_LIGHT_CTRL:
            case CMD_MANUAL_DOOR_OPEN:
                return p.Res.length >= 6 && p.Res[4] == RESULT_SUCCESS;
            case CMD_REBOOT:
                return p.Res.length >= 5 && p.Res[3] == RESULT_SUCCESS;
            default:
                return false;
        }
    }

    /**
     * 是否為「設備 ID 查詢」之合法回應（協議為固定 4 bytes：AA、站號、09、CC）。
     *
     * @param p 回應封包
     */
    public static boolean isQueryDeviceIdResponse(HilleverPack p) {
        return p != null && p.isFormatOk()
                && p.Res.length == 4
                && p.getCmdId() == CMD_QUERY_DEVICE_ID;
    }

    /** 將 0～255 的邏輯站號轉成單一位元組設備 ID */
    private static byte id(int deviceId) {
        return (byte) (deviceId & 0xFF);
    }

    /**
     * V4 請求是否要在協定尾前附加 CRC。設備 ID 查詢與 UID 讀取依協議不加 CRC。
     */
    private static boolean appendCrc(byte cmdId) {
        if (protocolVersion != ProtocolVersion.V4) {
            return false;
        }
        return cmdId != CMD_QUERY_DEVICE_ID && cmdId != CMD_UID;
    }

    /**
     * 累加和，取低 16 bits，高位元組在前。例：AA+05+00+26+38+47 = 0x0154。
     */
    public static int checksum16(byte[] bytes, int length) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += bytes[i] & 0xFF;
        }
        return sum & 0xFFFF;
    }

    /**
     * 組裝下位機請求影格。
     * V3：頭 + 設備 ID + 命令 ID + payload + 尾。
     * V4：同上，並在尾前加 2 bytes CRC；0x09、0x10 不加 CRC。
     *
     * @param deviceId 站號（廣播查 ID 時使用 {@link #DEVICE_ID_BROADCAST}）
     * @param cmdId    命令 ID
     * @param payload  命令附帶的位元組（如通道、控制碼、標誌碼），可為零長度
     */
    private static byte[] buildFrame(byte deviceId, byte cmdId, byte... payload) {
        int bodyLen = 3 + payload.length;
        boolean crc = appendCrc(cmdId);
        byte[] frame = new byte[bodyLen + (crc ? 2 : 0) + 1];
        frame[0] = FRAME_HEAD;
        frame[1] = deviceId;
        frame[2] = cmdId;
        if (payload.length > 0) {
            System.arraycopy(payload, 0, frame, 3, payload.length);
        }
        int tailIndex = bodyLen;
        if (crc) {
            int sum = checksum16(frame, bodyLen);
            frame[bodyLen] = (byte) ((sum >> 8) & 0xFF);
            frame[bodyLen + 1] = (byte) (sum & 0xFF);
            tailIndex = bodyLen + 2;
        }
        frame[tailIndex] = FRAME_TAIL;
        return frame;
    }

    /**
     * 經序列埠送出指令並讀取回應，使用 {@link #COMDelay} 作為讀寫間隔。
     *
     * @param sp  已開啟之序列埠（鮑率等需符合協議）
     * @param cmd 完整請求影格
     * @return 下位機回傳的位元組陣列
     * @throws SerialException 寫入失敗、讀取為 null 等
     */
    private static byte[] transceive(SerialPort sp, byte[] cmd) throws SerialException {
        byte[] buffer;
        try {
//            System.out.println("send:" + ReaderTools.ConvHex(cmd));
            buffer = sp.writeCmd(cmd, COMDelay);
        } catch (Exception e) {
            throw new SerialException("write error");
        }
        if (buffer != null) {
//            System.out.println("recv:" + ReaderTools.ConvHex(buffer));
            return buffer;
        }
        throw new SerialException("read error");
    }

    /**
     * 心跳（命令 0x00）：查詢控制板是否在線及目前設備狀態。
     * V3 請求為 {@code AA ID 00 CC}；V4 請求為 {@code AA ID 00 26 38 47 CRC CC}。
     * 回應兩版相同，為 5 bytes（含設備狀態）。
     *
     * @param sp       序列埠
     * @param deviceId 站號 0～255
     */
    public static HilleverPack heartbeat(SerialPort sp, int deviceId) throws SerialException {
        byte[] frame;
        if (protocolVersion == ProtocolVersion.V4) {
            frame = buildFrame(id(deviceId), CMD_HEARTBEAT,
                    HEARTBEAT_MARK_0, HEARTBEAT_MARK_1, HEARTBEAT_MARK_2);
        } else {
            frame = buildFrame(id(deviceId), CMD_HEARTBEAT);
        }
        return new HilleverPack(transceive(sp, frame));
    }

    /**
     * 由心跳回應取出「設備狀態」位元組（索引 3）。
     *
     * @return {@link #DEVICE_STATUS_READY} 等常數，失敗時 -1
     */
    public static int getHeartbeatDeviceStatus(HilleverPack p) {
        if (!p.isFormatOk() || p.Res.length < 5 || p.getCmdId() != CMD_HEARTBEAT) {
            return -1;
        }
        return ReaderTools.ByteToInt(p.Res[3]);
    }

    /**
     * 韌體版本查詢（命令 0x01）。
     *
     * @param sp       序列埠
     * @param deviceId 站號 0～255
     */
    public static HilleverPack requestFirmwareVersion(SerialPort sp, int deviceId) throws SerialException {
        return new HilleverPack(transceive(sp, buildFrame(id(deviceId), CMD_FIRMWARE_VERSION)));
    }

    /**
     * 解析韌體版本回應：產品名稱 3 字元 ASCII + 版本 6 字元 ASCII（協議範例 YYMMDD，如 240402）。
     *
     * @param p {@link #requestFirmwareVersion} 的回應
     * @return {@code [0]} 品名、{@code [1]} 版本數字字串；格式不符時 null
     */
    public static String[] parseFirmwareVersion(HilleverPack p) {
        if (!p.isFormatOk() || p.getCmdId() != CMD_FIRMWARE_VERSION || p.Res.length < 13) {
            return null;
        }
        byte[] b = p.Res;
        String name = new String(b, 3, 3);
        String verDigits = new String(b, 6, 6);
        return new String[]{name, verDigits};
    }

    /**
     * 自動門狀態查詢（命令 0x02）。
     *
     * @param sp       序列埠
     * @param deviceId 站號
     * @param channel  門通道 0～3
     */
    public static HilleverPack queryAutoDoorStatus(SerialPort sp, int deviceId, int channel) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_AUTO_DOOR_STATUS, id(channel))));
    }

    /**
     * 自動門狀態回應：櫃門開關狀態（索引 4）。
     *
     * @return {@link #DOOR_STATE_CLOSED} 等，失敗時 -1
     */
    public static int getAutoDoorState(HilleverPack p) {
        if (!p.isFormatOk() || p.getCmdId() != CMD_AUTO_DOOR_STATUS || p.Res.length < 7) {
            return -1;
        }
        return ReaderTools.ByteToInt(p.Res[4]);
    }

    /**
     * 自動門狀態回應：錯誤代碼（索引 5，可為多錯誤位元疊加）。
     *
     * @return 錯誤旗標組合，失敗時 -1
     */
    public static int getAutoDoorErrorFlags(HilleverPack p) {
        if (!p.isFormatOk() || p.getCmdId() != CMD_AUTO_DOOR_STATUS || p.Res.length < 7) {
            return -1;
        }
        return ReaderTools.ByteToInt(p.Res[5]);
    }

    /**
     * 自動櫃門控制—DC 馬達（命令 0x03）。
     *
     * @param sp       序列埠
     * @param deviceId 站號
     * @param channel  門通道 0～3
     * @param control  {@link #DOOR_CTRL_CLOSE}、{@link #DOOR_CTRL_OPEN} 等
     */
    public static HilleverPack controlAutoDoorDc(SerialPort sp, int deviceId, int channel, int control) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_AUTO_DOOR_DC, id(channel), id(control))));
    }

    /**
     * 自動櫃門控制—步進馬達（命令 0x0F），參數意義同 DC 門控。
     */
    public static HilleverPack controlAutoDoorStepper(SerialPort sp, int deviceId, int channel, int control) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_AUTO_DOOR_STEPPER, id(channel), id(control))));
    }

    /**
     * 櫃格內部燈狀態查詢（命令 0x04）。
     */
    public static HilleverPack queryCellLightStatus(SerialPort sp, int deviceId, int channel) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_CELL_LIGHT_STATUS, id(channel))));
    }

    /**
     * 櫃格內部燈控制（命令 0x05）。
     *
     * @param lightMode {@link #LIGHT_OFF}、{@link #LIGHT_ON}、{@link #LIGHT_BLINK}
     */
    public static HilleverPack controlCellLight(SerialPort sp, int deviceId, int channel, int lightMode) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_CELL_LIGHT_CTRL, id(channel), id(lightMode))));
    }

    /**
     * 廚房燈狀態查詢（命令 0x06）。
     */
    public static HilleverPack queryKitchenLightStatus(SerialPort sp, int deviceId, int channel) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_KITCHEN_LIGHT_STATUS, id(channel))));
    }

    /**
     * 廚房燈控制（命令 0x07）。
     */
    public static HilleverPack controlKitchenLight(SerialPort sp, int deviceId, int channel, int lightMode) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_KITCHEN_LIGHT_CTRL, id(channel), id(lightMode))));
    }

    /**
     * 自動櫃錯誤代碼查詢（命令 0x08）。
     */
    public static HilleverPack queryAutoErrorCode(SerialPort sp, int deviceId, int channel) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_AUTO_ERROR_CODE, id(channel))));
    }

    /**
     * 設備 ID 查詢（命令 0x09）：以廣播站號 {@link #DEVICE_ID_BROADCAST} 送出，由線上板回覆自身站號。
     * 回應長度依協議為 4 bytes，請一併使用 {@link #isQueryDeviceIdResponse(HilleverPack)} 或
     * {@link HilleverPack#getDeviceId()}（於 {@link HilleverPack#isFormatOk()} 為 true 時有效）。
     */
    public static HilleverPack queryDeviceId(SerialPort sp) throws SerialException {
        return new HilleverPack(transceive(sp, buildFrame(DEVICE_ID_BROADCAST, CMD_QUERY_DEVICE_ID)));
    }

    /**
     * UID 讀取（命令 0x10，V4）。請求固定 {@code AA ID 10 22 66 CC}，不加 CRC。
     * 回應為 13 bytes UID，可用 {@link #parseUid(HilleverPack)}。
     */
    public static HilleverPack requestUid(SerialPort sp, int deviceId) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_UID, UID_MARK_0, UID_MARK_1)));
    }

    /**
     * @return 13 bytes UID；格式不符時 null
     */
    public static byte[] parseUid(HilleverPack p) {
        if (p == null || !p.isFormatOk() || p.getCmdId() != CMD_UID || p.Res.length < 4 + UID_LENGTH) {
            return null;
        }
        byte[] uid = new byte[UID_LENGTH];
        System.arraycopy(p.Res, 3, uid, 0, UID_LENGTH);
        return uid;
    }

    /**
     * 自動櫃四格 Sensor 狀態一次查詢（命令 0x0A，通道欄固定 0xFF）。
     */
    public static HilleverPack queryAutoCabinetSensors(SerialPort sp, int deviceId) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_AUTO_SENSOR_ALL, PLACEHOLDER_FF)));
    }

    /**
     * 要求控制板在回應後約 2 秒重啟（命令 0x0B）。
     */
    public static HilleverPack rebootBoard(SerialPort sp, int deviceId) throws SerialException {
        return new HilleverPack(transceive(sp, buildFrame(id(deviceId), CMD_REBOOT)));
    }

    /**
     * 手動櫃門鎖狀態／反饋查詢（命令 0x0C）。
     */
    public static HilleverPack queryManualDoorLockStatus(SerialPort sp, int deviceId, int channel) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_MANUAL_DOOR_STATUS, id(channel))));
    }

    /**
     * 手動櫃開門（命令 0x0D）。
     */
    public static HilleverPack openManualDoor(SerialPort sp, int deviceId, int channel) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_MANUAL_DOOR_OPEN, id(channel))));
    }

    /**
     * 手動櫃四格設備狀態一次查詢（命令 0x0E，通道欄固定 0xFF）。
     */
    public static HilleverPack queryManualCabinetSensors(SerialPort sp, int deviceId) throws SerialException {
        return new HilleverPack(transceive(sp,
                buildFrame(id(deviceId), CMD_MANUAL_SENSOR_ALL, PLACEHOLDER_FF)));
    }

    /**
     * 自動櫃 0x0A 回應中，單一格口的解讀結果（格口編號、Sensor 狀態位元組、錯誤代碼）。
     */
    public static class AutoCabinetSlot {
        /** 格口索引 */
        public final int slotIndex;
        /** Sensor 狀態（依協議各位元代表開門／關門／防夾／燈態等） */
        public final int sensorStatus;
        /** 錯誤代碼（可疊加） */
        public final int errorCode;

        public AutoCabinetSlot(int slotIndex, int sensorStatus, int errorCode) {
            this.slotIndex = slotIndex;
            this.sensorStatus = sensorStatus;
            this.errorCode = errorCode;
        }

        /**
         * @param bit 位元編號，0 為最低位（開門 Sensor）
         * @return 該位為 1
         */
        public boolean isBitOn(int bit) {
            return (sensorStatus & (1 << bit)) != 0;
        }
    }

    /**
     * 解析 {@link #queryAutoCabinetSensors} 回應中連續 12 bytes 之格口資料（4×3 bytes）。
     */
    public static AutoCabinetSlot[] parseAutoCabinetSensors(HilleverPack p) {
        if (!p.isFormatOk() || p.getCmdId() != CMD_AUTO_SENSOR_ALL || p.Res.length < 16) {
            return null;
        }
        AutoCabinetSlot[] slots = new AutoCabinetSlot[4];
        for (int i = 0; i < 4; i++) {
            int o = 3 + i * 3;
            slots[i] = new AutoCabinetSlot(
                    ReaderTools.ByteToInt(p.Res[o]),
                    ReaderTools.ByteToInt(p.Res[o + 1]),
                    ReaderTools.ByteToInt(p.Res[o + 2]));
        }
        return slots;
    }

    /**
     * 依格口編號取出 {@link #parseAutoCabinetSensors} 的某一格。
     */
    public static AutoCabinetSlot findAutoSlot(AutoCabinetSlot[] slots, int slotIndex) {
        if (slots == null) {
            return null;
        }
        for (AutoCabinetSlot slot : slots) {
            if (slot != null && slot.slotIndex == slotIndex) {
                return slot;
            }
        }
        return null;
    }

    /**
     * 手動櫃 0x0E 回應中，單一格口（格口編號、Sensor 狀態位元組）。
     */
    public static class ManualCabinetSlot {
        public final int slotIndex;
        public final int sensorStatus;

        public ManualCabinetSlot(int slotIndex, int sensorStatus) {
            this.slotIndex = slotIndex;
            this.sensorStatus = sensorStatus;
        }
    }

    /**
     * 解析 {@link #queryManualCabinetSensors} 回應中連續 8 bytes 之格口資料（4×2 bytes）。
     */
    public static ManualCabinetSlot[] parseManualCabinetSensors(HilleverPack p) {
        if (!p.isFormatOk() || p.getCmdId() != CMD_MANUAL_SENSOR_ALL || p.Res.length < 12) {
            return null;
        }
        ManualCabinetSlot[] slots = new ManualCabinetSlot[4];
        for (int i = 0; i < 4; i++) {
            int o = 3 + i * 2;
            slots[i] = new ManualCabinetSlot(
                    ReaderTools.ByteToInt(p.Res[o]),
                    ReaderTools.ByteToInt(p.Res[o + 1]));
        }
        return slots;
    }

    /**
     * 由「格內燈狀態」或「廚房燈狀態」查詢回應取出燈態（索引 4）。
     *
     * @return {@link #LIGHT_OFF} 等，失敗時 -1
     */
    public static int getLightModeFromQuery(HilleverPack p) {
        if (!p.isFormatOk() || p.Res.length < 6) {
            return -1;
        }
        byte cmd = p.getCmdId();
        if (cmd != CMD_CELL_LIGHT_STATUS && cmd != CMD_KITCHEN_LIGHT_STATUS) {
            return -1;
        }
        return ReaderTools.ByteToInt(p.Res[4]);
    }

    /**
     * 手動門狀態查詢回應：門鎖開／關（索引 4）。
     *
     * @return 協議 0=關、1=開，失敗時 -1
     */
    public static int getManualLockState(HilleverPack p) {
        if (!p.isFormatOk() || p.getCmdId() != CMD_MANUAL_DOOR_STATUS || p.Res.length < 6) {
            return -1;
        }
        return ReaderTools.ByteToInt(p.Res[4]);
    }

    /**
     * 心跳設備狀態數值轉英文說明（除錯／日誌用）。
     */
    public static String deviceStatusToString(int status) {
        switch (status) {
            case DEVICE_STATUS_READY:
                return "Ready";
            case DEVICE_STATUS_BOOTING:
                return "Booting";
            case DEVICE_STATUS_BUSY:
                return "Busy";
            case DEVICE_STATUS_ERROR:
                return "Error";
            default:
                return "Unknown(" + status + ")";
        }
    }

    /**
     * 自動門狀態數值轉中文說明（除錯／日誌用）。
     */
    public static String autoDoorStateToString(int state) {
        switch (state) {
            case DOOR_STATE_CLOSED:
                return "櫃門關閉";
            case DOOR_STATE_OPEN:
                return "櫃門開啟";
            case DOOR_STATE_BUSY:
                return "櫃門忙碌";
            case DOOR_STATE_ERROR:
                return "櫃門錯誤";
            default:
                return "Unknown(" + state + ")";
        }
    }

}
