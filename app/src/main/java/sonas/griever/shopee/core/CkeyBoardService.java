package sonas.griever.shopee.core;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

public class CkeyBoardService extends Service {
	static CkeyBoardService instance;

	public CkeyBoardService() {
		super();
	}

	@Override
	public IBinder onBind(Intent intent) {
		return myBinder;
	}

	public class CkeyBoardBinder extends Binder {

		public CkeyBoardService getService() {
			return CkeyBoardService.this;
		}
	}

	private CkeyBoardBinder myBinder = new CkeyBoardBinder();
}
