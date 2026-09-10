package sonas.griever.shopee.core;

import sonas.griever.shopee.amain.ICheckApplication;

public class MainCore {

	public static byte[] socketLock = new byte[0];

	public static synchronized boolean StartService() {
		System.out.println("StartService");
		try {
			if (!SerialCoreManager.isReady()) {
				SerialCoreManager.create(ICheckApplication.instance());
			}
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	public static synchronized boolean StopService() {
		System.out.println("StopService");
		try {

			if (!SerialCoreManager.isReady()) {
				SerialCoreManager.destroy();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	public static synchronized boolean RestartReaderService() {
		System.out.println("RestartReaderService");
		try {
			SerialCoreManager.destroy();
			SerialCoreManager.create(ICheckApplication.instance());
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	public static synchronized boolean ReloadSystemParams() {
		System.out.println("ReloadSystemParams");
		try {
			ICheckApplication.instance().resetSysParam();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

}
