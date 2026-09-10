package sonas.griever.other.tools;

import com.pos.serialportsdk.SerialPortFunctions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.unknow.device.CRT591YTools;

public class PosiflexCRT591YTools {

    public static boolean DumpLog = false;

    public static byte[] readByte(String com, byte[] buffer) throws IOException {
        int len = SerialPortFunctions.Read(com, buffer);
        if (len > 0) {
            return Arrays.copyOfRange(buffer, 0, len);
        }
        return null;
    }

    public static byte[] readByte(String com, long delay) throws IOException {
        return readByte(com, 64, delay);
    }

    public static byte[] readByte(String com, int buffer_len, long delay) throws IOException {
        byte[] buffer = new byte[buffer_len];
        long st = System.currentTimeMillis() + delay;
        while (System.currentTimeMillis() - st < delay) {
            int len = SerialPortFunctions.Read(com, buffer);
            if (len > 0) {
                return Arrays.copyOfRange(buffer, 0, len);
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static void write(String com, byte[] cmds) {
        SerialPortFunctions.Write(com, cmds);
    }

    public static byte[] writeAndRead(String com, byte[] cmds, long delay) throws Exception {
        return writeAndRead(com, cmds, delay, DumpLog);
    }

    public static byte[] writeAndRead(String com, byte[] cmds, long delay, boolean show_log)
            throws Exception {
        write(com, cmds);
        if (show_log) {
            System.out.println("posiflex 591Y tools cost send:" + ReaderTools.ConvHex(cmds));
        }
        byte[] buffer = new byte[64];
        List<Byte> list = new ArrayList<Byte>();
        long st = System.currentTimeMillis();
        boolean is_check_first = false;
        do {
            Arrays.fill(buffer, (byte) 0x0);
            byte[] res = readByte(com, buffer);
            if (res != null) {
                if (show_log) {
                    System.out.println("posiflex 591Y tools cost recv:" + ReaderTools.ConvHex(res));
                }
                for (int i = 0; i < res.length; i++) {
                    if (is_check_first) {
                        list.add(res[i]);
                    }
                    if (!is_check_first) {
                        if (res[i] == (byte) 0xF2) {
                            is_check_first = true;
                            list.add(res[i]);
                        } else if (res[i] == CRT591YTools.NAK) {
                            return null;
                        } else {
                            continue;
                        }
                    }
                }
                st = System.currentTimeMillis();
            }
            try {
                if (CRT591YTools.checkCmds(list)) {
                    write(com, new byte[]{CRT591YTools.ACK});
                    buffer = new byte[list.size()];
                    for (int i = 0; i < buffer.length; i++) {
                        buffer[i] = list.get(i);
                    }
                    return buffer;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            ReaderTools.Sleep(10);
        } while (System.currentTimeMillis() - st <= delay);

        if (show_log) {
            System.out.println("posiflex 591Y tools check cmd fail send DLE EOT");
        }

        write(com,new byte[]{CRT591YTools.DLE, CRT591YTools.EOT});
        st = System.currentTimeMillis();
        boolean resp = false;
        do {
            byte[] res = readByte(com, buffer);
            if (res != null) {
                if (show_log) {
                    System.out.println("posiflex 591Y tools wait EOT recv:" + ReaderTools.ConvHex(res));
                }
                if (res[0] == CRT591YTools.EOT) {
                    resp = true;
                    break;
                }
            }
            ReaderTools.Sleep(100);
        } while (System.currentTimeMillis() - st <= 4000); // 4秒

        if (show_log) {
            System.out.println("posiflex 591Y tools wait EOT end :" + resp);
        }
        return null;
    }


    // 30H 初始化
    public static CRT591YTools.CRT591YResult initDevice(String com, byte pm)
            throws Exception {
        byte cmd = CRT591YTools.CM_INITIALIZE;
        byte[] cmds = CRT591YTools.createCmds(cmd, pm, null);
        byte[] res = writeAndRead(com, cmds, 10 * 1000, true);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 31H 30H 查詢狀態
    public static CRT591YTools.CRT591YResult QueryStatus(String com) throws Exception {
        byte cmd = CRT591YTools.CM_STATUS_REQUEST;
        byte[] cmds = CRT591YTools.createCmds(cmd,
                CRT591YTools.PM_STATUS_REQUEST_SIMPLELY_CHECK_ICRW_STATUS, null);
        byte[] res = writeAndRead(com, cmds, 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 31H-31 查詢狀態// 31H 31H 查詢狀態
    public static CRT591YTools.CRT591YResult QuerySensorStatus(String com)
            throws Exception {
        byte cmd = CRT591YTools.CM_STATUS_REQUEST;
        byte[] cmds = CRT591YTools.createCmds(cmd,
                CRT591YTools. PM_STATUS_REQUEST_ICRW_STATUS_WITH_SE_PARAMETER, null);
        byte[] res = writeAndRead(com, cmds, 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // LED控制
    public static CRT591YTools.CRT591YResult LEDCtrl(String com, byte pm, int ctrl)
            throws Exception {
        byte cmd = CRT591YTools.CM_LED_CTRL;
        byte[] params = new byte[2];
        switch (ctrl){
            case CRT591YTools.CTRL_LED_ON:
                params[0] = 0x31;
                params[1] = 0x30;
                break;
            case CRT591YTools.CTRL_LED_FLASH_BY_500MS:
                params[0] = 0x31;
                params[1] = 0x31;
                break;
            case CRT591YTools.CTRL_LED_FLASH_BY_1000MS:
                params[0] = 0x32;
                params[1] = 0x32;
                break;
            case CRT591YTools.CTRL_LED_FLASH_BY_1500MS:
                params[0] = 0x33;
                params[1] = 0x33;
                break;
            case CRT591YTools.CTRL_LED_FLASH_BY_2000MS:
                params[0] = 0x34;
                params[1] = 0x34;
                break;
            case CRT591YTools.CTRL_LED_OFF:
            default:
                params[0] = 0x30;
                params[1] = 0x30;
                break;
        }
        byte[] cmds = CRT591YTools.createCmds(cmd, pm, params);
        byte[] res = writeAndRead(com, cmds, 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 32H 前面進卡// 33H 進卡操作
    public static CRT591YTools.CRT591YResult FrontEntry(String com, byte pm)
            throws Exception {
        byte cmd = CRT591YTools.CM_FRONT_ENTRY_SETTING;
        byte[] cmds = CRT591YTools.createCmds(cmd, pm, null);
        byte[] res = writeAndRead(com, cmds, 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    public static CRT591YTools.CRT591YResult SendCommand(String com, byte cmd, byte pm)
            throws Exception {
        byte[] cmds = CRT591YTools.createCmds(cmd, pm, null);
        byte[] res = writeAndRead(com, cmds, 10 * 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 32H 移動卡片(包含發卡)
    public static CRT591YTools.CRT591YResult MoveCard(String com, byte pm)
            throws Exception {
        byte cmd = CRT591YTools.CM_MOVE_CARD;
        byte[] cmds = CRT591YTools.createCmds(cmd, pm, null);
        byte[] res = writeAndRead(com, cmds, 10000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 41H 讀取版本
    public static CRT591YTools.CRT591YResult ReadVersion(String com) throws Exception {
        byte cmd = CRT591YTools.CM_READ_VERSION;
        byte[] cmds = CRT591YTools.createCmds(cmd, CRT591YTools.PM_READ_VERSION_READ_VERSION_NUMBER, null);
        byte[] res = writeAndRead(com, cmds, 2000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 5AH
    public static CRT591YTools.CRT591YResult RFCardCommand(String com, byte pm,
                                                           byte[] params) throws Exception {
        return RFCardCommand(com, pm, params, true);
    }

    public static CRT591YTools.CRT591YResult RFCardCommand(String com, byte pm, byte[] params, boolean show_log) throws Exception {
        byte cmd = CRT591YTools.CM_OPERATE_MIFARE_S50_CARD;
        byte[] cmds = CRT591YTools.createCmds(cmd, pm, params);
        byte[] res = writeAndRead(com, cmds, 10000, show_log);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // Activate 讀取卡號
    public static CRT591YTools.CRT591YResult RFCardActivate(String com) throws Exception {
        return RFCardCommand(com, CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_ACTIVATE,
                new byte[]{(byte) 0x4D, (byte) 0x41, (byte) 0x42}, false);
    }

    // Deactivate
    public static CRT591YTools.CRT591YResult RFCardDeactivate(String com)
            throws Exception {
        return RFCardCommand(com, CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_DEACTIVATE, null, false);
    }

    // 檢查Activate狀態
    public static CRT591YTools.CRT591YResult RFCardCheckStatus(String com)
            throws Exception {
        return RFCardCommand(com, CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_INQUIRY_STATUS,
                null);
    }

    // 下載Key
    public static CRT591YTools.CRT591YResult RFCardLoadKey(String com, byte keyAB,
                                                           int sector, byte[] key) throws Exception {
        int p = 0;
        byte[] params = new byte[9];
        params[p++] = CRT591YTools.FC_OPERATE_MIFARE_S50_CARD_LOAD_KEY;
        params[p++] = keyAB;
        params[p++] = (byte) (sector);
        for (int i = 0; i < 6; i++) {
            params[p++] = key[i];
        }
        return RFCardCommand(com, CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION,
                params);
    }

    // KeyCertified
    public static CRT591YTools.CRT591YResult RFCardKeyCertified(String com, byte keyAB,
                                                                int sector) throws Exception {
        int p = 0;
        byte[] params = new byte[3];
        params[p++] = CRT591YTools.FC_OPERATE_MIFARE_S50_CARD_VALIDATION_KEY;
        params[p++] = keyAB;
        params[p++] = (byte) (sector);
        return RFCardCommand(com, CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION,
                params);
    }

    // 讀Block 0~3
    public static CRT591YTools.CRT591YResult RFCardReadBlock(String com, byte block) throws Exception {
        int p = 0;
        byte[] params = new byte[2];
        params[p++] = CRT591YTools.FC_OPERATE_MIFARE_S50_CARD_READ_DATA;
        params[p++] = block;
        return RFCardCommand(com, CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION,
                params);
    }

    // 寫Block
    public static CRT591YTools.CRT591YResult RFCardWriteBlock(String com, int block,
                                                              byte[] data) throws Exception {
        int p = 0;
        byte[] params = new byte[18];
        params[p++] = CRT591YTools.FC_OPERATE_MIFARE_S50_CARD_WRITE_DATA;
        params[p++] = (byte) block;
        for (byte b : data) {
            params[p++] = b;
            if (p >= params.length) {
                break;
            }
        }
        return RFCardCommand(com, CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION,
                params);
    }

    //ValidationKey
    public static CRT591YTools.CRT591YResult SelectKey(String com, byte key, byte block)
            throws Exception {
        byte cmd = CRT591YTools.CM_OPERATE_MIFARE_S50_CARD;
        byte[] params = new byte[8];
        int p = 0;
        params[p++] = (byte) CRT591YTools.FC_OPERATE_MIFARE_S50_CARD_VALIDATION_KEY;
        params[p++] = (byte) key;// KeyA:0x01,KeyB:0x02
        params[p++] = (byte) block;// 需要+1,Block0=1,Block1=2,...
        byte[] cmds = CRT591YTools.createCmds(cmd,
                CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION, params);
        System.out.println("SelectKey:" + ReaderTools.ConvHex(cmds));
        byte[] res = writeAndRead(com, cmds, 1 * 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 3BH 要先偵測卡片或讀UID才能使用
    public static CRT591YTools.CRT591YResult SetKeyA(String com, int block, byte[] key)
            throws Exception {
        byte cmd = CRT591YTools.CM_OPERATE_MIFARE_S50_CARD;
        byte[] params = new byte[8];
        int p = 0;
        params[p++] = (byte) CRT591YTools.FC_OPERATE_MIFARE_S50_CARD_VALIDATION_KEY;
        params[p++] = (byte) 0x30;
        for (byte k : key) {
            params[p++] = k;
        }
        byte[] cmds = CRT591YTools.createCmds(cmd,
                CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION, params);
        System.out.println("SetKeyA:" + ReaderTools.ConvHex(cmds));
        byte[] res = writeAndRead(com, cmds, 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 3BH 讀block,設定Key才能使用
    public static CRT591YTools.CRT591YResult ReadSOR(String com, int block)
            throws Exception {
        byte cmd = CRT591YTools.CM_OPERATE_MIFARE_S50_CARD;
        byte[] params = new byte[1];
        int p = 0;
        params[p++] = (byte) block;
        byte[] cmds = CRT591YTools.createCmds(cmd,
                CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION, params);
        System.out.println("讀Block:" + ReaderTools.ConvHex(cmds));
        byte[] res = writeAndRead(com, cmds, 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }

    // 3BH 寫block,設定Key才能使用
    public static CRT591YTools.CRT591YResult WriteSOR(String com, int block, byte[] data)
            throws Exception {
        if (data == null || data.length != 16) {
            return null;
        }
        byte cmd = CRT591YTools.CM_OPERATE_MIFARE_S50_CARD;
        byte[] params = new byte[17];
        int p = 0;
        params[p++] = (byte) block;
        for (byte b : data) {
            params[p++] = b;
        }
        byte[] cmds = CRT591YTools.createCmds(cmd,
                CRT591YTools.PM_OPERATE_MIFARE_S50_CARD_CARD_COMMUNICATION, params);
        System.out.println("寫Block:" + ReaderTools.ConvHex(cmds));
        byte[] res = writeAndRead(com, cmds, 1000);
        if (res != null) {
            return new CRT591YTools.CRT591YResult(res);
        }
        return null;
    }





}
