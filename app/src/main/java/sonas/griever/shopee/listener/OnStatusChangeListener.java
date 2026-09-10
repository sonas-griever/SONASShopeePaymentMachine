package sonas.griever.shopee.listener;

import sonas.griever.shopee.obj.param.KioskDeviceStatus;

public interface OnStatusChangeListener {

	void onStatusChange(int device, KioskDeviceStatus obj);

}
