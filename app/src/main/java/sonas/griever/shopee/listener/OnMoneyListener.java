package sonas.griever.shopee.listener;

import sonas.griever.soyal.tool.HotelModuleTools;
import sonas.griever.soyal.tool.HotelModuleTools.BillDispenseStatusF53;
import sonas.griever.soyal.tool.HotelModuleTools.MoneyStatus;
import sonas.griever.soyal.tool.HotelModuleTools.PayOutStatusCRF;

public interface OnMoneyListener {

    void onReceiveCoinEnd();

    void onReceiveBillEnd();

    void onBillDispense(BillDispenseStatusF53 pos, int action);

    void onBillDispensing(PayOutStatusCRF pos);

    void onReceiveCoinStatus(MoneyStatus money);

    void onReceiveBill(MoneyStatus money);

    void onReceiveCoin(MoneyStatus money);

    void onCoinDispensing(int type, MoneyStatus money);
    void onCoinDispense(int type, MoneyStatus money, int action);

    void onMainReceiveBill(MoneyStatus money);

    void onMainReceiveBillEnd();

    void onMainBillDispense(HotelModuleTools.PayOutStatusCRF pos, int action);

    void onMainBillDispensing(PayOutStatusCRF pos);

    void onBillCollect(int space,PayOutStatusCRF pos);

    void onBillCollecting(int space,PayOutStatusCRF pos);

    /**
     * ESCROW階段詢問目前頁面是否要收下這張鈔票(主收鈔機)，收下前呼叫，可依業務規則退回鈔票
     */
    boolean needReceiveMainBill(int moneyType);

    /**
     * ESCROW階段詢問目前頁面是否要收下這張鈔票(備用收鈔機)，收下前呼叫，可依業務規則退回鈔票
     */
    boolean needReceiveBackupBill(int moneyType);
}
