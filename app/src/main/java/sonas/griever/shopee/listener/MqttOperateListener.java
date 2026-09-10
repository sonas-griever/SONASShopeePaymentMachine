package sonas.griever.shopee.listener;

public interface MqttOperateListener {

    public void onResult(String topic, int result, boolean success);
}
