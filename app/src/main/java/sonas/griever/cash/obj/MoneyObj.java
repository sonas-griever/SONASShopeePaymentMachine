package sonas.griever.cash.obj;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import sonas.griever.crf.device.DCS0003.CRFShortStatus;
import sonas.griever.crf.device.RCR8300;
import sonas.griever.fengchen.device.FCKC01Tools;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.shopee.obj.param.ModuleLog;
import sonas.griever.soyal.standard.obj.HotelModule;

public class MoneyObj {

    public interface ColName {
        public final String TotalMoney = "TotalMoney";
        public final String Bill_100_Count = "B100C";
        public final String Bill_200_Count = "B200C";
        public final String Bill_500_Count = "B500C";
        public final String Bill_1000_Count = "B1000C";
        public final String Bill_2000_Count = "B2000C";
        public final String Bill_5000_Count = "B5000C";
        public final String Bill_10000_Count = "B10000C";

        public final String Coin_1_Count = "C1C";
        public final String Coin_5_Count = "C5C";
        public final String Coin_10_Count = "C10C";
        public final String Coin_50_Count = "C50C";
        public final String Coin_100_Count = "C100C";
        public final String Coin_500_Count = "C500C";

        public final String Cst1_Count = "Cst1C";
        public final String Cst2_Count = "Cst2C";
        public final String Cst3_Count = "Cst3C";
        public final String Cst4_Count = "Cst4C";
        public final String Cst1_Collection_Count = "Cst1CC";
        public final String Cst2_Collection_Count = "Cst2CC";
        public final String Cst3_Collection_Count = "Cst3CC";
        public final String Cst4_Collection_Count = "Cst4CC";

    }

    public static final int BILL_100 = 1;
    public static final int BILL_200 = 2;
    public static final int BILL_500 = 3;
    public static final int BILL_1000 = 4;
    public static final int BILL_2000 = 7;
    public static final int BILL_5000 = 12;
    public static final int BILL_10000 = 13;

    public static final int COIN_1 = 8;
    public static final int COIN_5 = 9;
    public static final int COIN_10 = 5;
    public static final int COIN_50 = 6;
    public static final int COIN_100 = 10;
    public static final int COIN_500 = 11;

    public int TotalMoney;
    public int Bill_100_Count;
    public int Bill_200_Count;
    public int Bill_500_Count;
    public int Bill_1000_Count;
    public int Bill_2000_Count;
    public int Bill_5000_Count;
    public int Bill_10000_Count;

    public int Coin_1_Count;
    public int Coin_5_Count;
    public int Coin_10_Count;
    public int Coin_50_Count;
    public int Coin_100_Count;
    public int Coin_500_Count;

    public int Cst1_Count;
    public int Cst2_Count;
    public int Cst3_Count;
    public int Cst4_Count;
    public int Cst1_Collection_Count;
    public int Cst2_Collection_Count;
    public int Cst3_Collection_Count;
    public int Cst4_Collection_Count;

    public MoneyObj parseJSON(JSONObject c) throws JSONException {
        TotalMoney = c.getInt(ColName.TotalMoney);
        Bill_100_Count = c.getInt(ColName.Bill_100_Count);
        Bill_200_Count = c.getInt(ColName.Bill_200_Count);
        Bill_500_Count = c.getInt(ColName.Bill_500_Count);
        Bill_1000_Count = c.getInt(ColName.Bill_1000_Count);
        Bill_2000_Count = c.getInt(ColName.Bill_2000_Count);
        Bill_5000_Count = c.getInt(ColName.Bill_5000_Count);
        Bill_10000_Count = c.getInt(ColName.Bill_10000_Count);

        Coin_1_Count = c.getInt(ColName.Coin_1_Count);
        Coin_5_Count = c.getInt(ColName.Coin_5_Count);
        Coin_10_Count = c.getInt(ColName.Coin_10_Count);
        Coin_50_Count = c.getInt(ColName.Coin_50_Count);
        Coin_100_Count = c.getInt(ColName.Coin_100_Count);
        Coin_500_Count = c.getInt(ColName.Coin_500_Count);

        Cst1_Count = c.getInt(ColName.Cst1_Count);
        Cst2_Count = c.getInt(ColName.Cst2_Count);
        Cst3_Count = c.getInt(ColName.Cst3_Count);
        Cst4_Count = c.getInt(ColName.Cst4_Count);
        Cst1_Collection_Count = c.getInt(ColName.Cst1_Collection_Count);
        Cst2_Collection_Count = c.getInt(ColName.Cst2_Collection_Count);
        Cst3_Collection_Count = c.getInt(ColName.Cst3_Collection_Count);
        Cst4_Collection_Count = c.getInt(ColName.Cst4_Collection_Count);
        return this;
    }

    public JSONObject convJSON() throws JSONException {
        JSONObject c = new JSONObject();
        c.put(ColName.TotalMoney, TotalMoney);
        c.put(ColName.Bill_100_Count, Bill_100_Count);
        c.put(ColName.Bill_200_Count, Bill_200_Count);
        c.put(ColName.Bill_500_Count, Bill_500_Count);
        c.put(ColName.Bill_1000_Count, Bill_1000_Count);
        c.put(ColName.Bill_2000_Count, Bill_2000_Count);
        c.put(ColName.Bill_5000_Count, Bill_5000_Count);
        c.put(ColName.Bill_10000_Count, Bill_10000_Count);
        c.put(ColName.Coin_1_Count, Coin_1_Count);
        c.put(ColName.Coin_5_Count, Coin_5_Count);
        c.put(ColName.Coin_10_Count, Coin_10_Count);
        c.put(ColName.Coin_50_Count, Coin_50_Count);
        c.put(ColName.Coin_100_Count, Coin_100_Count);
        c.put(ColName.Coin_500_Count, Coin_500_Count);
        c.put(ColName.Cst1_Count, Cst1_Count);
        c.put(ColName.Cst2_Count, Cst2_Count);
        c.put(ColName.Cst3_Count, Cst3_Count);
        c.put(ColName.Cst4_Count, Cst4_Count);
        c.put(ColName.Cst1_Collection_Count, Cst1_Collection_Count);
        c.put(ColName.Cst2_Collection_Count, Cst2_Collection_Count);
        c.put(ColName.Cst3_Collection_Count, Cst3_Collection_Count);
        c.put(ColName.Cst4_Collection_Count, Cst4_Collection_Count);
        return c;
    }

    public MoneyObj() {

    }

    public static int convMoneyType(int money) {
        switch (money) {
            case 1:
                return COIN_1;
            case 5:
                return COIN_5;
            case 10:
                return COIN_10;
            case 50:
                return COIN_50;
            case 100:
                return BILL_100;
            case 200:
                return BILL_200;
            case 500:
                return BILL_500;
            case 1000:
                return BILL_1000;
            case 2000:
                return BILL_2000;
            case 5000:
                return BILL_5000;
            case 10000:
                return BILL_10000;
            default:
                return 0;
        }
    }

    public synchronized void clearMoney() {
        TotalMoney = 0;
        Bill_100_Count = 0;
        Bill_200_Count = 0;
        Bill_500_Count = 0;
        Bill_1000_Count = 0;
        Bill_2000_Count = 0;
        Bill_5000_Count = 0;
        Bill_10000_Count = 0;

        Coin_1_Count = 0;
        Coin_5_Count = 0;
        Coin_10_Count = 0;
        Coin_50_Count = 0;
        Coin_100_Count = 0;
        Coin_500_Count = 0;
        Cst1_Count = 0;
        Cst2_Count = 0;
        Cst3_Count = 0;
        Cst4_Count = 0;
        Cst1_Collection_Count = 0;
        Cst2_Collection_Count = 0;
        Cst3_Collection_Count = 0;
        Cst4_Collection_Count = 0;
    }

    public synchronized void subMoneyCountOnly(int type, int count) {
        switch (type) {
            case BILL_100:
                Bill_100_Count -= 1;
                break;
            case BILL_200:
                Bill_200_Count -= 1;
                break;
            case BILL_500:
                Bill_500_Count -= 1;
                break;
            case BILL_1000:
                Bill_1000_Count -= 1;
                break;
            case BILL_2000:
                Bill_2000_Count -= 1;
                break;
            case BILL_5000:
                Bill_5000_Count -= 1;
                break;
            case BILL_10000:
                Bill_10000_Count -= 1;
                break;
            case COIN_1:
                Coin_1_Count -= 1;
                break;
            case COIN_5:
                Coin_5_Count -= 1;
                break;
            case COIN_10:
                Coin_10_Count -= 1;
                break;
            case COIN_50:
                Coin_50_Count -= 1;
                break;
            case COIN_100:
                Coin_100_Count -= 1;
                break;
            case COIN_500:
                Coin_500_Count -= 1;
                break;
        }
    }

    public synchronized void setMoney(int type, int count) {
        switch (type) {
            case COIN_1:
                Coin_1_Count = count;
                break;
            case COIN_5:
                Coin_5_Count = count;
                break;
            case COIN_10:
                Coin_10_Count = count;
                break;
            case COIN_50:
                Coin_50_Count = count;
                break;
        }
        countCoins();
    }

    public synchronized void countCoins() {
        TotalMoney = 0;
        TotalMoney += Coin_1_Count;
        TotalMoney += Coin_5_Count * 5;
        TotalMoney += Coin_10_Count * 10;
        TotalMoney += Coin_50_Count * 50;
    }

    public synchronized void addMoney(int type, int count) {
        switch (type) {
            case BILL_100:
                Bill_100_Count += 1;
                TotalMoney += 100;
                break;
            case BILL_200:
                Bill_200_Count += 1;
                TotalMoney += 200;
                break;
            case BILL_500:
                Bill_500_Count += 1;
                TotalMoney += 500;
                break;
            case BILL_1000:
                Bill_1000_Count += 1;
                TotalMoney += 1000;
                break;
            case BILL_2000:
                Bill_2000_Count += 1;
                TotalMoney += 2000;
                break;
            case BILL_5000:
                Bill_5000_Count += 1;
                TotalMoney += 5000;
                break;
            case BILL_10000:
                Bill_10000_Count += 1;
                TotalMoney += 10000;
                break;
            case COIN_1:
                Coin_1_Count += 1;
                TotalMoney += 1;
                break;
            case COIN_5:
                Coin_5_Count += 1;
                TotalMoney += 5;
                break;
            case COIN_10:
                Coin_10_Count += 1;
                TotalMoney += 10;
                break;
            case COIN_50:
                Coin_50_Count += 1;
                TotalMoney += 50;
                break;
            case COIN_100:
                Coin_100_Count += 1;
                TotalMoney += 100;
                break;
            case COIN_500:
                Coin_500_Count += 1;
                TotalMoney += 500;
                break;
        }
    }

    public void setJPMoney(CRFShortStatus obj) {

        String pre = "Deposit";

        int five_hundred_count = obj.DepositACount;
        int one_hundred_count = obj.DepositBCount + obj.DepositCCount;
        int fifty_count = obj.DepositDCount;
        int ten_count = obj.DepositECount + obj.DepositFCount;
        int five_count = obj.DepositGCount;
        int one_count = obj.DepositHCount;

        if (Coin_500_Count != five_hundred_count) {
            int temp_count = Coin_500_Count;
            Coin_500_Count = five_hundred_count;
            insertMoney(pre, five_hundred_count - temp_count, 500);
        }

        if (Coin_100_Count != one_hundred_count) {
            int temp_count = Coin_100_Count;
            Coin_100_Count = one_hundred_count;
            insertMoney(pre, one_hundred_count - temp_count, 100);
        }

        if (Coin_50_Count != fifty_count) {
            int temp_count = Coin_50_Count;
            Coin_50_Count = fifty_count;
            insertMoney(pre, fifty_count - temp_count, 50);
        }

        if (Coin_10_Count != ten_count) {
            int temp_count = Coin_10_Count;
            Coin_10_Count = ten_count;
            insertMoney(pre, ten_count - temp_count, 10);
        }

        if (Coin_5_Count != five_count) {
            int temp_count = Coin_5_Count;
            Coin_5_Count = five_count;
            insertMoney(pre, five_count - temp_count, 5);
        }

        if (Coin_1_Count != one_count) {
            int temp_count = Coin_1_Count;
            Coin_1_Count = one_count;
            insertMoney(pre, one_count - temp_count, 1);
        }

    }

    public boolean setTWMoneyCustom(CRFShortStatus obj) {
        String pre = "Deposit";
        int fifty_count = 0;
        int five_count = 0;
        int ten_count = 0;
        int one_count = 0;
        for (int i = 0; i < 8; i++) {
            int count = getCRFDepositCount(obj, i);
            switch (ICheckApplication.Param_CRFHopperSettings[i]) {
                case 50:
                    fifty_count += count;
                    break;
                case 10:
                    ten_count += count;
                    break;
                case 5:
                    five_count += count;
                    break;
                case 1:
                    one_count += count;
                    break;
            }
        }
        return checkMoney(pre, fifty_count, five_count, ten_count, one_count);
    }

    private int getCRFDepositCount(CRFShortStatus obj, int hopper) {
        switch (hopper) {
            case 0:
                return obj.DepositACount;
            case 1:
                return obj.DepositBCount;
            case 2:
                return obj.DepositCCount;
            case 3:
                return obj.DepositDCount;
            case 4:
                return obj.DepositECount;
            case 5:
                return obj.DepositFCount;
            case 6:
                return obj.DepositGCount;
            case 7:
                return obj.DepositHCount;
            default:
                return 0;
        }
    }


    public boolean addTWMoney(FCKC01Tools.CreditLog rios) {

        if (rios.isCredit()) {
            int m = rios.getTWD();
            if (m > 0) {
                String pre = "Deposit";
                int count = 0;
                switch (m) {
                    case 1:
                        Coin_1_Count++;
                        count = Coin_1_Count;
                        break;
                    case 5:
                        Coin_5_Count++;
                        count = Coin_5_Count;
                        break;
                    case 10:
                        Coin_10_Count++;
                        count = Coin_10_Count;
                        break;
                    case 50:
                        Coin_50_Count++;
                        count = Coin_50_Count;
                        break;
                }
                insertMoney(pre, 1, m);
                return true;
            }
        }
        return false;
    }

    public boolean setTWMoney(CRFShortStatus obj) {
        String pre = "Deposit";
        int fifty_count = obj.DepositACount + obj.DepositBCount + obj.DepositCCount;
        int five_count = obj.DepositDCount;
        int ten_count = obj.DepositECount + obj.DepositFCount + obj.DepositGCount;
        int one_count = obj.DepositHCount;
        return checkMoney(pre, fifty_count, five_count, ten_count, one_count);

        // if (Coin_50_Count != fifty_count) {
        // int temp_count = Coin_50_Count;
        // Coin_50_Count = fifty_count;
        // insertMoney(pre, fifty_count - temp_count, 50);
        // }
        // if (Coin_5_Count != five_count) {
        // int temp_count = Coin_5_Count;
        // Coin_5_Count = five_count;
        // insertMoney(pre, five_count - temp_count, 5);
        // }
        // if (Coin_10_Count != ten_count) {
        // int temp_count = Coin_10_Count;
        // Coin_10_Count = ten_count;
        // insertMoney(pre, ten_count - temp_count, 10);
        // }
        // if (Coin_1_Count != one_count) {
        // int temp_count = Coin_1_Count;
        // Coin_1_Count = one_count;
        // insertMoney(pre, one_count - temp_count, 1);
        // }

    }

    public boolean setTWBill(RCR8300.RCR8300Status obj, RCR8300.RCR8300Status pre_obj, int[] cst_settings) {
        String pre = "Deposit Bill";
        boolean change = false;
        int bill_2000 = obj.BillACount - pre_obj.BillACount;
        int bill_1000 = obj.BillBCount - pre_obj.BillBCount;
        int bill_500 = obj.BillCCount - pre_obj.BillCCount;
        int bill_200 = obj.BillDCount - pre_obj.BillDCount;
        int bill_100 = obj.BillECount - pre_obj.BillECount;
        int bill_rc1 = obj.BillRC1Count - pre_obj.BillRC1Count;
        int bill_rc2 = obj.BillRC2Count - pre_obj.BillRC2Count;
        int bill_rc3 = obj.BillRC3Count - pre_obj.BillRC3Count;
        int bill_rc4 = obj.BillRC4Count - pre_obj.BillRC4Count;

        if (Bill_2000_Count != bill_2000) {
            change |= true;
            int temp_count = Bill_2000_Count;
            Bill_2000_Count = bill_2000;
            int dif_c = bill_2000 - temp_count;
            insertBill(pre, dif_c, 2000);
        }

        if (Bill_1000_Count != bill_1000) {
            change |= true;
            int temp_count = Bill_1000_Count;
            Bill_1000_Count = bill_1000;
            int dif_c = bill_1000 - temp_count;
            insertBill(pre, dif_c, 1000);
        }

        if (Bill_500_Count != bill_500) {
            change |= true;
            int temp_count = Bill_500_Count;
            Bill_500_Count = bill_500;
            int dif_c = bill_500 - temp_count;
            insertBill(pre, dif_c, 500);
        }

        if (Bill_200_Count != bill_200) {
            change |= true;
            int temp_count = Bill_200_Count;
            Bill_200_Count = bill_200;
            int dif_c = bill_200 - temp_count;
            insertBill(pre, dif_c, 200);
        }
        if (Bill_100_Count != bill_100) {
            change |= true;
            int temp_count = Bill_100_Count;
            Bill_100_Count = bill_100;
            int dif_c = bill_100 - temp_count;
            insertBill(pre, dif_c, 100);
        }

        if (Cst1_Count != bill_rc1) {
            change |= true;
            int temp_count = Cst1_Count;
            Cst1_Count = bill_rc1;
            int dif_c = bill_rc1 - temp_count;
            insertBill(pre, 0, dif_c, cst_settings);
//            checkDepositCst(0, dif_c, cst_settings);
        }
        if (Cst2_Count != bill_rc2) {
            change |= true;
            int temp_count = Cst2_Count;
            Cst2_Count = bill_rc2;
            int dif_c = bill_rc2 - temp_count;
            insertBill(pre, 1, dif_c, cst_settings);
//            checkDepositCst(1, dif_c, cst_settings);
        }
        if (Cst3_Count != bill_rc3) {
            change |= true;
            int temp_count = Cst3_Count;
            Cst3_Count = bill_rc3;
            int dif_c = bill_rc3 - temp_count;
            insertBill(pre, 2, dif_c, cst_settings);
//            checkDepositCst(2, dif_c, cst_settings);
        }
        if (Cst4_Count != bill_rc4) {
            change |= true;
            int temp_count = Cst4_Count;
            Cst4_Count = bill_rc4;
            int dif_c = bill_rc4 - temp_count;
            insertBill(pre, 3, dif_c, cst_settings);
//            checkDepositCst(3, dif_c, cst_settings);
        }

        return change;

    }

    // RCR8300用,因為DepositBillCount是看收入幣值數量不分是否為Cst的
    public void checkDepositCst(int cst, int dif_c, int[] cst_settings) {
        try {
            int money = cst_settings[cst];
            if (money > 0) {
                switch (money) {
                    case 2000:
//                        Bill_2000_Count -= dif_c;
                        TotalMoney -= 2000;
                        break;
                    case 1000:
//                        Bill_1000_Count -= dif_c;
                        TotalMoney -= 1000;
                        break;
                    case 500:
//                        Bill_500_Count -= dif_c;
                        TotalMoney -= 500;
                        break;
                    case 200:
//                        Bill_200_Count -= dif_c;
                        TotalMoney -= 200;
                        break;
                    case 100:
//                        Bill_100_Count -= dif_c;
                        TotalMoney -= 100;
                        break;
                }
            }
        } catch (Exception e) {
        }

    }


    public void setDispenseJPMoney(CRFShortStatus obj) {
        String pre = "Dispense";
        int five_hundred_count = obj.DispenseACount;
        int one_hundred_count = obj.DispenseBCount + obj.DispenseCCount;
        int fifty_count = obj.DispenseDCount;
        int ten_count = obj.DispenseECount + obj.DispenseFCount;
        int five_count = obj.DispenseGCount;
        int one_count = obj.DispenseHCount;

        if (Coin_500_Count != five_hundred_count) {
            int temp_count = Coin_500_Count;
            Coin_500_Count = five_hundred_count;
            insertMoney(pre, five_hundred_count - temp_count, 500);
        }

        if (Coin_100_Count != one_hundred_count) {
            int temp_count = Coin_100_Count;
            Coin_100_Count = one_hundred_count;
            insertMoney(pre, one_hundred_count - temp_count, 100);
        }

        if (Coin_50_Count != fifty_count) {
            int temp_count = Coin_50_Count;
            Coin_50_Count = fifty_count;
            insertMoney(pre, fifty_count - temp_count, 50);
        }

        if (Coin_10_Count != ten_count) {
            int temp_count = Coin_10_Count;
            Coin_10_Count = ten_count;
            insertMoney(pre, ten_count - temp_count, 10);
        }

        if (Coin_5_Count != five_count) {
            int temp_count = Coin_5_Count;
            Coin_5_Count = five_count;
            insertMoney(pre, five_count - temp_count, 5);
        }

        if (Coin_1_Count != one_count) {
            int temp_count = Coin_1_Count;
            Coin_1_Count = one_count;
            insertMoney(pre, one_count - temp_count, 1);
        }

    }

    public boolean setDispenseTWMoneyCustom(CRFShortStatus obj) {
        String pre = "Dispense";
        int fifty_count = 0;
        int five_count = 0;
        int ten_count = 0;
        int one_count = 0;
        for (int i = 0; i < 8; i++) {
            int count = getCRFDispenseCount(obj, i);
            switch (ICheckApplication.Param_CRFHopperSettings[i]) {
                case 50:
                    fifty_count += count;
                    break;
                case 10:
                    ten_count += count;
                    break;
                case 5:
                    five_count += count;
                    break;
                case 1:
                    one_count += count;
                    break;
            }
        }
        return checkMoney(pre, fifty_count, five_count, ten_count, one_count);
    }

    private int getCRFDispenseCount(CRFShortStatus obj, int hopper) {
        switch (hopper) {
            case 0:
                return obj.DispenseACount;
            case 1:
                return obj.DispenseBCount;
            case 2:
                return obj.DispenseCCount;
            case 3:
                return obj.DispenseDCount;
            case 4:
                return obj.DispenseECount;
            case 5:
                return obj.DispenseFCount;
            case 6:
                return obj.DispenseGCount;
            case 7:
                return obj.DispenseHCount;
            default:
                return 0;
        }
    }

    public boolean setDispenseTWMoney(Context ctxt, int[] cs) {
        String pre = "Dispense";
        int fifty_count = cs[3];
        int five_count = cs[1];
        int ten_count = cs[2];
        int one_count = cs[0];
        return checkMoney(ctxt, pre, fifty_count, five_count, ten_count, one_count, true);
    }


    public boolean setDispenseTWMoney(CRFShortStatus obj) {
        String pre = "Dispense";

        int fifty_count = obj.DispenseACount + obj.DispenseBCount
                + obj.DispenseCCount;
        int five_count = obj.DispenseDCount;
        int ten_count = obj.DispenseECount + obj.DispenseFCount
                + obj.DispenseGCount;
        int one_count = obj.DispenseHCount;
        return checkMoney(pre, fifty_count, five_count, ten_count, one_count);

        // if (Coin_50_Count != fifty_count) {
        // int temp_count = Coin_50_Count;
        // Coin_50_Count = fifty_count;
        // insertMoney(pre, fifty_count - temp_count, 50);
        // }
        //
        // if (Coin_5_Count != five_count) {
        // int temp_count = Coin_5_Count;
        // Coin_5_Count = five_count;
        // insertMoney(pre, five_count - temp_count, 5);
        // }
        //
        // if (Coin_10_Count != ten_count) {
        // int temp_count = Coin_10_Count;
        // Coin_10_Count = ten_count;
        // insertMoney(pre, ten_count - temp_count, 10);
        // }
        //
        // if (Coin_1_Count != one_count) {
        // int temp_count = Coin_1_Count;
        // Coin_1_Count = one_count;
        // insertMoney(pre, one_count - temp_count, 1);
        // }

    }

    public boolean setDispenseBill(RCR8300.RCR8300Status obj, int[] cst_currency) {
        String pre = "Dispense Bill";

        boolean change = false;
        int rc1 = obj.DispenseBillRC1Count;
        int rc2 = obj.DispenseBillRC2Count;
        int rc3 = obj.DispenseBillRC3Count;
        int rc4 = obj.DispenseBillRC4Count;
        int rc5 = obj.DispenseBillRC5Count;
        int rc6 = obj.DispenseBillRC6Count;
        int rc7 = obj.DispenseBillRC7Count;
        int rc8 = obj.DispenseBillRC8Count;

        if (Cst1_Count != rc1) {
            change |= true;
            int temp_count = Cst1_Count;
            Cst1_Count = rc1;
            int dif_c = rc1 - temp_count;
            insertBill(pre + " Cst1", dif_c, cst_currency[0]);
        }
        if (Cst2_Count != rc2) {
            change |= true;
            int temp_count = Cst2_Count;
            Cst2_Count = rc2;
            int dif_c = rc2 - temp_count;
            insertBill(pre + " Cst2", dif_c, cst_currency[1]);
        }
        if (Cst3_Count != rc3) {
            change |= true;
            int temp_count = Cst3_Count;
            Cst3_Count = rc3;
            int dif_c = rc3 - temp_count;
            insertBill(pre + " Cst3", dif_c, cst_currency[2]);
        }
        if (Cst4_Count != rc4) {
            change |= true;
            int temp_count = Cst4_Count;
            Cst4_Count = rc4;
            int dif_c = rc4 - temp_count;
            insertBill(pre + " Cst4", dif_c, cst_currency[3]);
        }
        return change;
    }

    public boolean checkMoney(String pre, int fifty_count, int five_count, int ten_count, int one_count) {

        return checkMoney(null, pre, fifty_count, five_count, ten_count, one_count, false);
    }

    public boolean checkMoney(Context ctxt, String pre, int fifty_count, int five_count, int ten_count, int one_count, boolean edit_patch) {
        boolean change = false;
        if (Coin_50_Count != fifty_count) {
            change |= true;
            int temp_count = Coin_50_Count;
            Coin_50_Count = fifty_count;
            int dif_c = fifty_count - temp_count;
            insertMoney(pre, dif_c, 50);
            if (ctxt != null && edit_patch) {
                if (dif_c > 0) {
                    PatchManager.subBoth(ctxt, PatchManager.DEVICE_BACK_FIFTY_COIN, dif_c);
                }
            }
        }

        if (Coin_5_Count != five_count) {
            change |= true;
            int temp_count = Coin_5_Count;
            Coin_5_Count = five_count;
            int dif_c = five_count - temp_count;
            insertMoney(pre, dif_c, 5);
            if (ctxt != null && edit_patch) {
                if (dif_c > 0) {
                    PatchManager.subBoth(ctxt, PatchManager.DEVICE_BACK_FIVE_COIN, dif_c);
                }
            }
        }

        if (Coin_10_Count != ten_count) {
            change |= true;
            int temp_count = Coin_10_Count;
            Coin_10_Count = ten_count;
            int dif_c = ten_count - temp_count;
            insertMoney(pre, dif_c, 10);
            if (ctxt != null && edit_patch) {
                if (dif_c > 0) {
                    PatchManager.subBoth(ctxt, PatchManager.DEVICE_BACK_TEN_COIN, dif_c);
                }
            }
        }

        if (Coin_1_Count != one_count) {
            change |= true;
            int temp_count = Coin_1_Count;
            Coin_1_Count = one_count;
            int dif_c = one_count - temp_count;
            insertMoney(pre, dif_c, 1);
            if (ctxt != null && edit_patch) {
                if (dif_c > 0) {
                    PatchManager.subBoth(ctxt, PatchManager.DEVICE_BACK_ONE_COIN, dif_c);
                }
            }
        }
        return change;
    }

    public void insertMoney(String pre, int count, int money) {
        if (count > 0)
            for (int i = 0; i < count; i++) {
                TotalMoney += money;
                ModuleLog.insertModuleLog(pre + " Coin:" + money + " Count:" + count,
                        HotelModule.MODULE_CRF_DCS00_03);
            }
    }

    public void insertBill(String pre, int count, int money) {
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                TotalMoney += money;
                ModuleLog.insertModuleLog(pre + " Bill:" + money + " Count:" + count,
                        HotelModule.MODULE_CRF_DCS00_03);
            }
        }
    }

    public void insertBill(String pre, int cst, int count, int[] cst_settings) {
        if (count > 0) {
            try {
                int money = cst_settings[cst];
                for (int i = 0; i < count; i++) {
                    TotalMoney += money;
                    ModuleLog.insertModuleLog(pre + " Cst:" + (cst + 1) + " Bill:" + money + " Count:" + count,
                            HotelModule.MODULE_CRF_DCS00_03);
                }
            } catch (Exception e) {
            }

        }
    }

    public MoneyObj getCopyMoneyObj() {
        MoneyObj obj = new MoneyObj();
        obj.TotalMoney = TotalMoney;
        obj.Bill_100_Count = Bill_100_Count;
        obj.Bill_200_Count = Bill_200_Count;
        obj.Bill_500_Count = Bill_500_Count;
        obj.Bill_1000_Count = Bill_1000_Count;
        obj.Bill_2000_Count = Bill_2000_Count;
        obj.Bill_5000_Count = Bill_5000_Count;
        obj.Bill_10000_Count = Bill_10000_Count;
        obj.Coin_1_Count = Coin_1_Count;
        obj.Coin_5_Count = Coin_5_Count;
        obj.Coin_10_Count = Coin_10_Count;
        obj.Coin_50_Count = Coin_50_Count;
        obj.Coin_100_Count = Coin_100_Count;
        obj.Coin_500_Count = Coin_500_Count;
        obj.Cst1_Count = Cst1_Count;
        obj.Cst2_Count = Cst2_Count;
        obj.Cst3_Count = Cst3_Count;
        obj.Cst4_Count = Cst4_Count;
        obj.Cst1_Collection_Count = Cst1_Collection_Count;
        obj.Cst2_Collection_Count = Cst2_Collection_Count;
        obj.Cst3_Collection_Count = Cst3_Collection_Count;
        obj.Cst4_Collection_Count = Cst4_Collection_Count;
        return obj;
    }

    public String getDumpStr() {
        StringBuilder sb = new StringBuilder();
        sb.append("總收入:" + TotalMoney);
        return sb.toString();
    }

}
