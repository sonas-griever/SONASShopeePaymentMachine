package sonas.griever.shopee.listener;

import sonas.griever.sonas.obj.LockCardData;
import sonas.griever.unknow.device.F3Tools;

public interface OnReceiveCardListener {

    void onReceiveCard(String cid);

    void onReadCardFail();

    void onDetectFeed();

    void onSlotFull();

    void onReceived();

    void onReceiveError(int error);

    void onReadEnd();

    void onReceiveCard(LockCardData obj);

    String onNotReadCard();

    boolean onSetReceiveCard(boolean enable, boolean result);

    void onCheckF3Status(F3Tools.F3Result status);

//    void onCheckF5Status(F5Tools.F5AllStatus status);

    boolean onDetectCardOnIdle();

}
