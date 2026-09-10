package sonas.griever.shopee.listener;

import android.content.Context;
import android.content.Intent;

public interface OnGCMMessageListener {

	void onReceive(Context context, Intent intent);
}
