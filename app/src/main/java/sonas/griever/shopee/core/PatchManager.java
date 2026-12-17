package sonas.griever.shopee.core;

import android.content.Context;

import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import griever.app.tools.GPref;
import sonas.griever.fengchen.device.FCKC01Tools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.obj.AWSIotPublishLog;
import sonas.griever.shopee.obj.param.DeviceReserve;
import sonas.griever.soyal.standard.obj.KioskPatch;

public class PatchManager extends KioskPatch {

    private static final Lock lock = new ReentrantLock();

    /** 滿幣通知，與缺幣通知分開 */
    public static final int DEVICE_BACK_ONE_COIN_FULL_NOTIFY = 802;
    public static final int DEVICE_BACK_FIVE_COIN_FULL_NOTIFY = 803;
    public static final int DEVICE_BACK_TEN_COIN_FULL_NOTIFY = 801;
    public static final int DEVICE_BACK_FIFTY_COIN_FULL_NOTIFY = 804;
    public static final int DEFAULT_TEN_COIN_FULL_NOTIFY = 1100;
    public static final int DEFAULT_TEN_COIN_FULL_STOP = 1400;
    /** 依硬幣體積從 10 元回推：1 元較小，約 2 倍顆數 */
    public static final int DEFAULT_ONE_COIN_FULL_NOTIFY = 2200;
    public static final int DEFAULT_ONE_COIN_FULL_STOP = 2800;
    /** 5 元體積約為 10 元的 0.57 倍 */
    public static final int DEFAULT_FIVE_COIN_FULL_NOTIFY = 1950;
    public static final int DEFAULT_FIVE_COIN_FULL_STOP = 2500;
    /** 50 元較大較厚，顆數約為 10 元的 0.68 倍 */
    public static final int DEFAULT_FIFTY_COIN_FULL_NOTIFY = 750;
    public static final int DEFAULT_FIFTY_COIN_FULL_STOP = 950;
    /** 主收鈔現金箱、備用收鈔現金箱未設定滿鈔張數時的預設值 */
    public static final int DEFAULT_MAIN_BILL_FULL_COUNT = 1000;
    public static final int DEFAULT_BILL_FULL_COUNT = 1000;

    /** 數量達到停止收取參數。參數為 0 時不限制。 */
    public static boolean isCoinFull(Context ctxt, int countPref, int stopPref, String stopDefault) {
        int stop = parseCount(GPref.getPrefString(ctxt, stopPref, stopDefault));
        int count = parseCount(GPref.getPrefString(ctxt, countPref, "0"));
        return stop > 0 && count >= stop;
    }

    /**
     * 目前可收幣別遮罩。已滿的幣別會從遮罩拿掉。
     */
    public static int coinAcceptMask(Context ctxt) {
        int mask = FCKC01Tools.INHIBIT_ACCEPT_MASK;
        if (isCoinFull(ctxt, R.string.pref_one_coin_count, R.string.pref_one_coin_full_stop_count,
                String.valueOf(DEFAULT_ONE_COIN_FULL_STOP))) {
            mask &= ~FCKC01Tools.INHIBIT_ONE_YUAN_BIT;
        }
        if (isCoinFull(ctxt, R.string.pref_five_coin_count, R.string.pref_five_coin_full_stop_count,
                String.valueOf(DEFAULT_FIVE_COIN_FULL_STOP))) {
            mask &= ~FCKC01Tools.INHIBIT_FIVE_YUAN_BIT;
        }
        if (isCoinFull(ctxt, R.string.pref_ten_coin_count, R.string.pref_ten_coin_full_stop_count,
                String.valueOf(DEFAULT_TEN_COIN_FULL_STOP))) {
            mask &= ~FCKC01Tools.INHIBIT_TEN_YUAN_BIT;
        }
        if (isCoinFull(ctxt, R.string.pref_fifty_coin_count, R.string.pref_fifty_coin_full_stop_count,
                String.valueOf(DEFAULT_FIFTY_COIN_FULL_STOP))) {
            mask &= ~FCKC01Tools.INHIBIT_FIFTY_YUAN_BIT;
        }
        return mask;
    }

    private static void checkCoinFullNotify(Context ctxt, int countPref, int notifyPref, String notifyDefault, int notifyId) {
        int count = parseCount(GPref.getPrefString(ctxt, countPref, "0"));
        int notify = parseCount(GPref.getPrefString(ctxt, notifyPref, notifyDefault));
        SerialCoreManager.instance().setDevicePatchNotice(notifyId, notify > 0 && count >= notify);
    }

    private static int parseCount(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

    public static boolean isMainBillFull(Context ctxt) {
        try {
            int total = 0;
            String v = null;
            v = GPref.getPrefString(ctxt, R.string.pref_main_bill_100_count, "0");
            total += Integer.parseInt(v);
            v = GPref.getPrefString(ctxt, R.string.pref_main_bill_500_count, "0");
            total += Integer.parseInt(v);
            v = GPref.getPrefString(ctxt, R.string.pref_main_bill_1000_count, "0");
            total += Integer.parseInt(v);
            String av = GPref.getPrefString(ctxt, R.string.pref_alarm_main_bill_count, String.valueOf(DEFAULT_MAIN_BILL_FULL_COUNT));
            System.out.println("isMainBillFull:" + (total + " > " + av));
            return total >= Integer.parseInt(av);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    public static boolean isBackupBillFull(Context ctxt) {
        try {
            int total = 0;
            String v = null;
            v = GPref.getPrefString(ctxt, R.string.pref_bill_100_count, "0");
            total += Integer.parseInt(v);
            v = GPref.getPrefString(ctxt, R.string.pref_bill_200_count, "0");
            total += Integer.parseInt(v);
            v = GPref.getPrefString(ctxt, R.string.pref_bill_500_count, "0");
            total += Integer.parseInt(v);
            v = GPref.getPrefString(ctxt, R.string.pref_bill_1000_count, "0");
            total += Integer.parseInt(v);
            v = GPref.getPrefString(ctxt, R.string.pref_bill_2000_count, "0");
            total += Integer.parseInt(v);
            String av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_count, String.valueOf(DEFAULT_BILL_FULL_COUNT));
            return total >= Integer.parseInt(av);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }


    public static void checkStatus(Context ctxt, int id) {
        try {
            lock.lock();
            String v;
            String v2;
            String av;
            switch (id) {
                case DEVICE_PRINT_PAPER:
                    v = GPref.getPrefString(ctxt, R.string.pref_print_paper_len, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_print_paper_len, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) >= Integer.parseInt(av));
                    break;
                case DEVICE_MAIN_BILL_100:
                case DEVICE_MAIN_BILL_500:
                case DEVICE_MAIN_BILL_1000: {
                    int total = 0;
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_100_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_500_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_1000_count, "0");
                    total += Integer.parseInt(v);
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_main_bill_count, String.valueOf(DEFAULT_MAIN_BILL_FULL_COUNT));
                    SerialCoreManager.instance().setDevicePatchNotice(id, total >= Integer.parseInt(av));
                    break;
                }
                case DEVICE_MAIN_BILL_DISPENSE_CST1:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_1_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST2:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_2_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST3:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_3_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST4:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_4_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_BILL_100:
                case DEVICE_BILL_200:
                case DEVICE_BILL_500:
                case DEVICE_BILL_1000:
                case DEVICE_BILL_2000:
                case DEVICE_BILL_5000:
                case DEVICE_BILL_10000: {
                    int total = 0;
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_100_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_200_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_500_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_1000_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_2000_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_5000_count, "0");
                    total += Integer.parseInt(v);
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_10000_count, "0");
                    total += Integer.parseInt(v);
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_count, String.valueOf(DEFAULT_BILL_FULL_COUNT));
                    SerialCoreManager.instance().setDevicePatchNotice(id, total >= Integer.parseInt(av));
                    break;
                }
                case DEVICE_BILL_DISPENSE_CST1:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_1_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_BILL_DISPENSE_CST2:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_2_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_BILL_DISPENSE_CST3:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_3_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_BILL_DISPENSE_CST4:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_4_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_bill_dispense_cassette_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    break;
                case DEVICE_CARD_OUT_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_card_out_device_clean_notify, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) >= Integer.parseInt(av));
                    break;
                case DEVICE_CARD_STOCK_COUNT:
                case DEVICE_CARD_STOCK_2_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_count, "0");
                    v2 = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_2_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_alarm_notify, "0");
                    boolean need_split = false;
//                    switch (ICheckApplication.Param_IssueCardModule) {
//                        case KioskSys.ISSUE_CARD_MODULE_F5:
//                            if (ICheckApplication.Param_CardStockCountMode == KioskSys.CARD_STOCK_COUNT_MODE_SEPARATE) {
//                                need_split = true;
//                            } else {
//                                try {
//                                    v = String.valueOf(Integer.parseInt(v) + Integer.parseInt(v2));
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                }
//                            }
//                            break;
//                        default:
//                            break;
//                    }
                    if (need_split) {
                        SerialCoreManager.instance().setDevicePatchNotice(id,
                                Integer.parseInt(v) <= Integer.parseInt(av) ||
                                        Integer.parseInt(v2) <= Integer.parseInt(av));
                        System.out.println("DEVICE_CARD_STOCK_COUNT:" + v + "," + v2 + ">" + av);
                    } else {
                        SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                        System.out.println("DEVICE_CARD_STOCK_COUNT:" + v + ">" + av);
                    }
                    av = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_full_alarm_notify, "200");
                    if (need_split) {
                        SerialCoreManager.instance().setDevicePatchNotice(DEVICE_CARD_STOCK_FULL_COUNT,
                                Integer.parseInt(v) >= Integer.parseInt(av) ||
                                        Integer.parseInt(v2) >= Integer.parseInt(av));
                        System.out.println("DEVICE_CARD_STOCK_FULL_COUNT:" + v + "," + v2 + ">" + av);
                    } else {
                        SerialCoreManager.instance().setDevicePatchNotice(DEVICE_CARD_STOCK_FULL_COUNT,
                                Integer.parseInt(v) >= Integer.parseInt(av));
                        System.out.println("DEVICE_CARD_STOCK_FULL_COUNT:" + v + ">" + av);
                    }
                    break;
                case DEVICE_CARD_CAPTURE_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_capture_stock_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_card_out_capture_stock_alarm_notify, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) >= Integer.parseInt(av));
                    System.out.println("DEVICE_CARD_CAPTURE_COUNT:" + v + ">" + av);
                    break;
                case DEVICE_BACK_TEN_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_ten_coin_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_ten_coin_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    checkCoinFullNotify(ctxt, R.string.pref_ten_coin_count, R.string.pref_alarm_ten_coin_full_notify_count,
                            String.valueOf(DEFAULT_TEN_COIN_FULL_NOTIFY), DEVICE_BACK_TEN_COIN_FULL_NOTIFY);
                    break;
                case DEVICE_BACK_FIFTY_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_fifty_coin_count, "0");
                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_fifty_coin_count, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    checkCoinFullNotify(ctxt, R.string.pref_fifty_coin_count, R.string.pref_alarm_fifty_coin_full_notify_count,
                            String.valueOf(DEFAULT_FIFTY_COIN_FULL_NOTIFY), DEVICE_BACK_FIFTY_COIN_FULL_NOTIFY);
                    break;

                case DEVICE_BACK_ONE_COIN:
                    v = GPref.getPrefString(ctxt, KioskPatch.PREF_ONE_COIN_COUNT, "0");
                    av = GPref.getPrefString(ctxt, KioskPatch.PREF_ALARM_ONE_COIN_COUNT, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    checkCoinFullNotify(ctxt, R.string.pref_one_coin_count, R.string.pref_alarm_one_coin_full_notify_count,
                            String.valueOf(DEFAULT_ONE_COIN_FULL_NOTIFY), DEVICE_BACK_ONE_COIN_FULL_NOTIFY);
                    break;
                case DEVICE_BACK_FIVE_COIN:
                    v = GPref.getPrefString(ctxt, KioskPatch.PREF_FIVE_COIN_COUNT, "0");
                    av = GPref.getPrefString(ctxt, KioskPatch.PREF_ALARM_FIVE_COIN_COUNT, "0");
                    SerialCoreManager.instance().setDevicePatchNotice(id, Integer.parseInt(v) <= Integer.parseInt(av));
                    checkCoinFullNotify(ctxt, R.string.pref_five_coin_count, R.string.pref_alarm_five_coin_full_notify_count,
                            String.valueOf(DEFAULT_FIVE_COIN_FULL_NOTIFY), DEVICE_BACK_FIVE_COIN_FULL_NOTIFY);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            lock.unlock();
        }
    }

    public static void checkStatusAll(Context ctxt) {
        checkStatus(ctxt, KioskPatch.DEVICE_PRINT_PAPER);
        checkStatus(ctxt, KioskPatch.DEVICE_BILL_100);
        checkStatus(ctxt, KioskPatch.DEVICE_BILL_DISPENSE_CST1);
        checkStatus(ctxt, KioskPatch.DEVICE_BILL_DISPENSE_CST2);
        checkStatus(ctxt, KioskPatch.DEVICE_BILL_DISPENSE_CST3);
        checkStatus(ctxt, KioskPatch.DEVICE_BILL_DISPENSE_CST4);

        checkStatus(ctxt, KioskPatch.DEVICE_CARD_STOCK_COUNT);
        checkStatus(ctxt, KioskPatch.DEVICE_CARD_OUT_COUNT);
        checkStatus(ctxt, KioskPatch.DEVICE_CARD_CAPTURE_COUNT);

        checkStatus(ctxt, KioskPatch.DEVICE_BACK_ONE_COIN);
        checkStatus(ctxt, KioskPatch.DEVICE_BACK_FIVE_COIN);
        checkStatus(ctxt, KioskPatch.DEVICE_BACK_TEN_COIN);
        checkStatus(ctxt, KioskPatch.DEVICE_BACK_FIFTY_COIN);

        checkStatus(ctxt, KioskPatch.DEVICE_RECEIVE_ONE_COIN);
        checkStatus(ctxt, KioskPatch.DEVICE_RECEIVE_FIVE_COIN);
        checkStatus(ctxt, KioskPatch.DEVICE_RECEIVE_TEN_COIN);
        checkStatus(ctxt, KioskPatch.DEVICE_RECEIVE_FIFTY_COIN);
    }

    public static void addPatch(Context ctxt, int id, int count) {
        try {
            String v;
            String av;
            switch (id) {
                case DEVICE_BACK_ONE_COIN:
                    v = GPref.getPrefString(ctxt, KioskPatch.PREF_ONE_COIN_COUNT, "0");
                    GPref.putStr(ctxt, KioskPatch.PREF_ONE_COIN_COUNT, String.valueOf(Integer.parseInt(v) + count));
//                    av = GPref.getPrefString(ctxt, KioskPatch.PREF_ALARM_ONE_COIN_COUNT, "0");
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_FIVE_COIN:
                    v = GPref.getPrefString(ctxt, KioskPatch.PREF_FIVE_COIN_COUNT, "0");
                    GPref.putStr(ctxt, KioskPatch.PREF_FIVE_COIN_COUNT, String.valueOf(Integer.parseInt(v) + count));
//                    av = GPref.getPrefString(ctxt, KioskPatch.PREF_ALARM_FIVE_COIN_COUNT, "0");
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_TEN_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_ten_coin_count, "0");
                    GPref.putStr(ctxt, R.string.pref_ten_coin_count, String.valueOf(Integer.parseInt(v) + count));
//                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_ten_coin_count, "0");
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_FIFTY_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_fifty_coin_count, "0");
                    GPref.putStr(ctxt, R.string.pref_fifty_coin_count, String.valueOf(Integer.parseInt(v) + count));
//                    av = GPref.getPrefString(ctxt, R.string.pref_alarm_fifty_coin_count, "0");
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_RECEIVE_ONE_COIN:
                    v = GPref.getPrefString(ctxt, KioskPatch.PREF_TEN_COIN_RECEIVE_COUNT, "0");
                    GPref.putStr(ctxt, KioskPatch.PREF_TEN_COIN_RECEIVE_COUNT, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_RECEIVE_FIVE_COIN:
                    v = GPref.getPrefString(ctxt, KioskPatch.PREF_FIVE_COIN_RECEIVE_COUNT, "0");
                    GPref.putStr(ctxt, KioskPatch.PREF_FIVE_COIN_RECEIVE_COUNT, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_RECEIVE_TEN_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_ten_coin_receive_count, "0");
                    GPref.putStr(ctxt, R.string.pref_ten_coin_receive_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_RECEIVE_FIFTY_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_fifty_coin_receive_count, "0");
                    GPref.putStr(ctxt, R.string.pref_fifty_coin_receive_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_CARD_OUT_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_count, "0");
                    GPref.putStr(ctxt, R.string.pref_card_out_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_PRINT_PAPER:
                    v = GPref.getPrefString(ctxt, R.string.pref_print_paper_len, "0");
                    GPref.putStr(ctxt, R.string.pref_print_paper_len, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_100:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_100_count, "0");
                    GPref.putStr(ctxt, R.string.pref_main_bill_100_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_500:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_500_count, "0");
                    GPref.putStr(ctxt, R.string.pref_main_bill_500_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_1000:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_1000_count, "0");
                    GPref.putStr(ctxt, R.string.pref_main_bill_1000_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_100:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_100_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_100_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_200:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_200_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_200_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_500:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_500_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_500_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_1000:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_1000_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_1000_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_2000:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_2000_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_2000_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_5000:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_5000_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_5000_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_10000:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_10000_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_10000_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_CARD_STOCK_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_count, "0");
                    GPref.putStr(ctxt, R.string.pref_card_out_stock_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_CARD_STOCK_2_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_2_count, "0");
                    GPref.putStr(ctxt, R.string.pref_card_out_stock_2_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_CARD_CAPTURE_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_capture_stock_count, "0");
                    GPref.putStr(ctxt, R.string.pref_card_out_capture_stock_count, String.valueOf(Integer.parseInt(v) + count));
                    checkStatus(ctxt, id);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void subDispense(Context ctxt, int id, int count) {
        try {
            String v;
            switch (id) {
                case DEVICE_BACK_ONE_COIN:
                    v = GPref.getPrefString(ctxt, PREF_ONE_COIN_COUNT, "0");
                    GPref.putStr(ctxt, PREF_ONE_COIN_COUNT, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_FIVE_COIN:
                    v = GPref.getPrefString(ctxt, PREF_FIVE_COIN_COUNT, "0");
                    GPref.putStr(ctxt, PREF_FIVE_COIN_COUNT, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_TEN_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_ten_coin_count, "0");
                    GPref.putStr(ctxt, R.string.pref_ten_coin_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_FIFTY_COIN:
                    v = GPref.getPrefString(ctxt, R.string.pref_fifty_coin_count, "0");
                    GPref.putStr(ctxt, R.string.pref_fifty_coin_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_CARD_STOCK_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_count, "0");
                    GPref.putStr(ctxt, R.string.pref_card_out_stock_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_CARD_STOCK_2_COUNT:
                    v = GPref.getPrefString(ctxt, R.string.pref_card_out_stock_2_count, "0");
                    GPref.putStr(ctxt, R.string.pref_card_out_stock_2_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST1:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_1_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_1_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST2:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_2_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_2_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST3:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_3_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_3_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST4:
                    v = GPref.getPrefString(ctxt, R.string.pref_bill_dispense_cassette_4_count, "0");
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_4_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST1:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_1_count, "0");
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_1_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST2:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_2_count, "0");
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_2_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST3:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_3_count, "0");
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_3_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST4:
                    v = GPref.getPrefString(ctxt, R.string.pref_main_bill_dispense_cassette_4_count, "0");
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_4_count, String.valueOf(Integer.parseInt(v) - count));
                    checkStatus(ctxt, id);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setReserve(Context ctxt, int id, int count) {
        try {
            String v;
            switch (id) {
                case DEVICE_BACK_ONE_COIN:
                    GPref.putStr(ctxt, R.string.pref_one_coin_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_FIVE_COIN:
                    GPref.putStr(ctxt, R.string.pref_five_coin_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_TEN_COIN:
                    GPref.putStr(ctxt, R.string.pref_ten_coin_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BACK_FIFTY_COIN:
                    GPref.putStr(ctxt, R.string.pref_fifty_coin_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_100:
                    GPref.putStr(ctxt, R.string.pref_bill_100_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_500:
                    GPref.putStr(ctxt, R.string.pref_bill_500_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_1000:
                    GPref.putStr(ctxt, R.string.pref_bill_1000_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_100:
                    GPref.putStr(ctxt, R.string.pref_main_bill_100_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_500:
                    GPref.putStr(ctxt, R.string.pref_main_bill_500_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_1000:
                    GPref.putStr(ctxt, R.string.pref_main_bill_1000_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST1:
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_1_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST2:
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_2_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST3:
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_3_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_BILL_DISPENSE_CST4:
                    GPref.putStr(ctxt, R.string.pref_bill_dispense_cassette_4_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST1:
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_1_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST2:
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_2_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST3:
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_3_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST4:
                    GPref.putStr(ctxt, R.string.pref_main_bill_dispense_cassette_4_count, String.valueOf(count));
                    checkStatus(ctxt, id);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static final Lock lock_device = new ReentrantLock();

    public static void addDeviceReserve(Context ctxt, int id, int count, int action) {
        try {
            lock_device.lock();
            DeviceReserve obj = ICheckApplication.getMainDB().getDeviceReserveByID(id);
            if (obj == null) {
                obj = new DeviceReserve(id);
            }
            switch (action) {
                case ACTION_SET:
                    obj.Count = count;
                    break;
                case ACTION_ADD:
                    obj.Count += count;
                    break;
                case ACTION_SUB:
                    obj.Count -= count;
                    break;
            }
            ICheckApplication.getMainDB().updateDeviceReserveStatus(obj);
//            UpdateReaderStatusService.CheckDataNow();
            countCashStock();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            lock_device.unlock();
        }
    }

    public static JSONObject packCashStock() {
        List<DeviceReserve> list = ICheckApplication.getMainDB().getAllDeviceReserveCashStock();
        int bill_100 = 0;
        int bill_500 = 0;
        int bill_1000 = 0;
        int bill_cst1 = 0;
        int bill_cst2 = 0;
        int coin_1 = 0;
        int coin_5 = 0;
        int coin_10 = 0;
        int coin_50 = 0;
//        int main_bill_100 = 0;
//        int main_bill_500 = 0;
//        int main_bill_1000 = 0;
        int main_bill_cst1 = 0;
        int main_bill_cst2 = 0;
        int main_bill_cst3 = 0;
        int main_bill_cst4 = 0;


        for (DeviceReserve obj : list) {
            switch (obj.DeviceID) {
                case DEVICE_BILL_100:
                    bill_100 += obj.Count;
                    break;
                case DEVICE_BILL_500:
                    bill_500 += obj.Count;
                    break;
                case DEVICE_BILL_1000:
                    bill_1000 += obj.Count;
                    break;
                case DEVICE_MAIN_BILL_100:
                    bill_100 += obj.Count;
                    break;
                case DEVICE_MAIN_BILL_500:
                    bill_500 += obj.Count;
                    break;
                case DEVICE_MAIN_BILL_1000:
                    bill_1000 += obj.Count;
                    break;
                case DEVICE_BILL_DISPENSE_CST1:
                    bill_cst1 = obj.Count;
                    break;
                case DEVICE_BILL_DISPENSE_CST2:
                    bill_cst2 = obj.Count;
                    break;
                case DEVICE_BACK_ONE_COIN:
                    coin_1 = obj.Count;
                    break;
                case DEVICE_BACK_FIVE_COIN:
                    coin_5 = obj.Count;
                    break;
                case DEVICE_BACK_TEN_COIN:
                    coin_10 = obj.Count;
                    break;
                case DEVICE_BACK_FIFTY_COIN:
                    coin_50 = obj.Count;
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST1:
                    main_bill_cst1 = obj.Count;
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST2:
                    main_bill_cst2 = obj.Count;
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST3:
                    main_bill_cst3 = obj.Count;
                    break;
                case DEVICE_MAIN_BILL_DISPENSE_CST4:
                    main_bill_cst4 = obj.Count;
                    break;
            }
        }

        int total = 0;
        total += 100 * bill_100;
        total += 500 * bill_500;
        total += 1000 * bill_1000;
        total += 100 * bill_cst1;
        total += 500 * bill_cst2;
        total += 1 * coin_1;
        total += 5 * coin_5;
        total += 10 * coin_10;
        total += 50 * coin_50;
//        total += 100 * main_bill_100;
//        total += 500 * main_bill_500;
//        total += 1000 * main_bill_1000;
        total += 100 * main_bill_cst1;
        total += 100 * main_bill_cst2;
        total += 500 * main_bill_cst3;
        total += 500 * main_bill_cst4;


        try {
            JSONObject jobj = new JSONObject();
            jobj.put("TotalAmount", total);
            jobj.put("Bill_100", bill_100);
            jobj.put("Bill_500", bill_500);
            jobj.put("Bill_1000", bill_1000);
            jobj.put("Coin_1", coin_1);
            jobj.put("Coin_5", coin_5);
            jobj.put("Coin_10", coin_10);
            jobj.put("Coin_50", coin_50);
            jobj.put("BillCst1", bill_cst1);
            jobj.put("BillCst2", bill_cst2);
            jobj.put("MainBillCst1", main_bill_cst1);
            jobj.put("MainBillCst2", main_bill_cst2);
            jobj.put("MainBillCst3", main_bill_cst3);
            jobj.put("MainBillCst4", main_bill_cst4);
            return jobj;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void countCashStock() {
        try {
            JSONObject jobj = packCashStock();
            AWSIotPublishLog obj = new AWSIotPublishLog();
            obj.Topic = AwsIotMqttService.getKioskCashStockTopic();
            JSONObject c = jobj;
            obj.JSONObj = c;
            AwsIotMqttService.addPushLog(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 增加值
    public static void addBoth(Context ctxt, int id, int count) {
        PatchManager.addPatch(ctxt, id, count);
        PatchManager.addDeviceReserve(ctxt, id, count, PatchManager.ACTION_ADD);
    }

    // 減少值
    public static void subBoth(Context ctxt, int id, int count) {
        PatchManager.subDispense(ctxt, id, count);
        PatchManager.addDeviceReserve(ctxt, id, count, PatchManager.ACTION_SUB);
    }

    // 設定值
    public static void setBoth(Context ctxt, int id, int count) {
        PatchManager.setReserve(ctxt, id, count);
        PatchManager.addDeviceReserve(ctxt, id, count, PatchManager.ACTION_SET);
    }

}
