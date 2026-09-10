package sonas.griever.shopee.listener;

public interface OnCardOutListener {

    void onInitFinish(int status);

    void onCardOut(int status, String cid, int count);

    void onCardHold();

    void onCardOutWait(boolean start);

    boolean onCheckCardDup(String cardid);

    void onWriteCardData();

    void onCardHoldWait(int sec);

}
