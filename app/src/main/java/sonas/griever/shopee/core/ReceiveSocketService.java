package sonas.griever.shopee.core;

import griever.app.tools.GTools;

import java.net.Socket;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.protocol.SonasProtocol;
import sonas.griever.soyal.standard.service.SocketReceiveListener;
import sonas.griever.soyal.standard.service.SocketReceiveService;

public class ReceiveSocketService {

	private static ReceiveSocketService instance;

	public static ReceiveSocketService instance() {
		return instance;
	}

	public static synchronized boolean isReady() {
		return SocketReceiveService.isReady();
	}

	public static synchronized void create() {
		if (instance == null) {
			instance = new ReceiveSocketService();
			SocketReceiveService.create(2109, mListener);
		}
	}

	public synchronized static void destroy() {
		if (instance != null) {
			SocketReceiveService.destroy();
			instance = null;
		}
	}

	private static SocketReceiveListener mListener = new SocketReceiveListener() {
		@Override
		public byte onNewCmd(Socket client, byte[] buffer) {
			byte[] cmds = null;
			try {
				cmds = SonasProtocol.ExtractEchoMessage(buffer);
			} catch (Exception e) {
				e.printStackTrace();
			}
			if (cmds != null) {
				try {
					switch (cmds[4]) {
					case SonasProtocol.Ack_OK:
						// System.out.println("Ack_OK");
						return 0x00;
					case SonasProtocol.REBOOT:
						ICheckApplication.cachedThreadPool
								.execute(new Runnable() {
									@Override
									public void run() {
										GTools.Sleep(1000);
										ICheckApplication.reboot();
									}
								});
						return 0x00;
					case SonasProtocol.RESET:
						ICheckApplication.cachedThreadPool
								.execute(new Runnable() {
									@Override
									public void run() {
										GTools.Sleep(1000);
										ICheckApplication.instance()
												.resetIPParam();

									}
								});
						return 0x00;
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return SonasProtocol.Ack_NOK;
		}
	};
}
