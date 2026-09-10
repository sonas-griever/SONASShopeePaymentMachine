package sonas.griever.shopee.core;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import sonas.griever.shopee.amain.initActivity;

public class BootUpReceiver extends BroadcastReceiver {

	public void onReceive(Context context, Intent intent) {
		Intent i = new Intent(context, initActivity.class);
		i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		context.startActivity(i);
	}

}