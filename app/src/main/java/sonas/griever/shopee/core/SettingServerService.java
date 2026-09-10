package sonas.griever.shopee.core;

import griever.app.obj.ActionPackage;
import griever.app.tools.RandomKey;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.HashMap;

import org.json.JSONObject;

import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.protocol.SonasProtocol;
import sonas.griever.shopee.sys.SysParam;
import sonas.griever.soyal.standard.obj.SCMParam;
import sonas.griever.soyal.tool.ReaderTools;

public class SettingServerService {

	private static SettingServerService instance;

	public static SettingServerService instance() {
		return instance;
	}

	public static synchronized boolean isReady() {
		return instance != null;
	}

	public static synchronized void create() {
		if (instance == null) {
			instance = new SettingServerService();
			instance.start();
		}
	}

	public synchronized static void destroy() {
		if (instance != null) {
			instance.stop();
			instance = null;
		}
	}

	private HashMap<Integer, SCMCThread> SCMC_HM = new HashMap<Integer, SCMCThread>();

	private byte[] scm_lock = new byte[0];

	private SCMSThread mSCMSThread;

	private int SCMSPort = 2210;

	private void start() {

		if (mSCMSThread == null) {
			try {
				// initSSL();
				mSCMSThread = new SCMSThread(new ServerSocket(SCMSPort));
				mSCMSThread.start();
				// MainFrame.mSCManageFrame.addSCMString(new SCMString(
				// "Server Start Port: " + SCMSPort));
				System.out.println("Server Start Port: " + SCMSPort);
			} catch (Exception e) {
				e.printStackTrace();
				mSCMSThread = null;
			}
		}
	}

	private void stop() {
		if (mSCMSThread != null) {
			mSCMSThread.destroy();
			mSCMSThread = null;
			System.out.println("Server Stop Port: " + SCMSPort);
			for (int key : SCMC_HM.keySet()) {
				SCMC_HM.get(key).destroy();
			}
			SCMC_HM.clear();
		}
	}

	/* SCM Server */
	class SCMSThread extends Thread {

		private boolean Stop = false;
		private ServerSocket mSocket;
		private final String Key = "AQHOTGRIEVERSCMS";
		private int SocketTimeOut = 60 * 1000;

		public SCMSThread(ServerSocket socket) {
			mSocket = socket;
		}

		public void setStop() {
			Stop = true;
		}

		public void destroy() {
			Stop = true;
			try {
				mSocket.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		@Override
		public void run() {
			super.run();
			System.out.println("start");
			while (!Stop) {
				try {
					Socket client = mSocket.accept();
					System.out.println("SCM IP: "
							+ client.getInetAddress().toString() + " 連線");
					dealClient(client);
				} catch (Exception e) {
					e.printStackTrace();
					ReaderTools.Sleep(1000);
				}
			}
		}

		private void dealClient(final Socket scm_client) {
			new Thread() {
				@Override
				public void run() {
					try {
						// scm_client.setKeepAlive(true);
						byte[] buffer = new byte[128];
						InputStream is = scm_client.getInputStream();
						int len = is.read(buffer);
						if (len > 0) {
							byte[] data = Arrays.copyOfRange(buffer, 0, len);
							// System.out.println(ReaderTools.ConvHex(data));
							String app_id = decodeAppId(data);
							System.out.println("AppId:" + app_id);
							if (app_id != null) {
								// iCheckParam param = DataDB
								// .getICheckParam(app_id);
								// // System.out.println("hotel_id:" +
								// hotel_id);
								// if (param != null) {
								String key = RandomKey.generateKey(16);
								// System.out.println("Key:"
								// + key.getBytes().length);

								if (handShake(scm_client, key)) {
									addSCMCThread(new SCMCThread(scm_client, 1,
											key));
									return;
								}
								// }
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}

					try {
						scm_client.close();
					} catch (Exception e) {
						e.printStackTrace();
					}

				};
			}.start();
		}

		private boolean handShake(Socket scm_client, String key)
				throws IOException, Exception {
			scm_client.setSoTimeout(SocketTimeOut);
			byte[] hs_echo = SonasProtocol.SendCmd(scm_client, SonasProtocol
					.CreateSonasCmdFormat(SonasProtocol.GenerateKey, SysParam
							.e_aes(key, Key).getBytes()));
			if (hs_echo != null && hs_echo[4] == SonasProtocol.HandShake) {
				try {
					byte[] data = Arrays.copyOfRange(hs_echo, 5,
							hs_echo.length - 2);
					String hello = SysParam.p_ase(new String(data), key);
					// System.out.println(hello);
					if (hello.equals("HELLO")) {
						SonasProtocol.SendCmdOnly(scm_client, SonasProtocol
								.CreateAckFormat(SonasProtocol.Ack_OK));
						return true;
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return false;
		}

		private String decodeAppId(byte[] data) throws Exception {
			data = SonasProtocol.ExtractEchoMessage(data);
			if (data == null || data.length < 7
					|| data[4] != SonasProtocol.RegistSCM) {
				return null;
			}
			try {
				String json = new String(Arrays.copyOfRange(data, 5,
						data.length - 2));
				JSONObject json_obj = new JSONObject(SysParam.p_ase(json, Key));
				return json_obj.getString("MCode");
			} catch (Exception e) {
				e.printStackTrace();
			}
			return null;
		}

	}

	enum SCMCAction {
		SendCmd, SendAlive
	}

	/* SCM Client Thread */
	class SCMCThread extends Thread {

		private Socket mSocket;
		private boolean Stop = false;
		private String IP = "Unknow";
		public int ID;
		private String Key;

		class SCMCPack {
			public SCMCAction Action;
			public ActionPackage Obj;

			public SCMCPack() {
			}

			public SCMCPack(SCMCAction action, ActionPackage obj) {
				Action = action;
				Obj = obj;
			}
		}

		public SCMCThread(Socket client, int id, String key) {
			mSocket = client;
			Key = key;
			ID = id;
			try {
				IP = mSocket.getInetAddress().toString().replace("/", "");
			} catch (Exception e) {
			}
		}

		@Override
		public void run() {
			super.run();
			// MainFrame.mSCManageFrame.addSCMString(new SCMString("Hotel:"
			// + mParam.HotelID + ",id:" + mParam.ID + ",Key:" + Key));
			System.out.println("id:" + ID + ",Key:" + Key);

			while (!Stop) {
				try {
					byte[] buffer = new byte[512];
					InputStream reader = mSocket.getInputStream();
					int len = reader.read(buffer);
					// System.out.println("IP: "
					// + Client.getInetAddress().toString() + " len:"
					// + len);
					if (len == -1) {
						try {
							mSocket.sendUrgentData(0xFF);
						} catch (Exception ex) {
							break;
						}
						continue;
					}

					// System.out.println("IP: "
					// + Client.getInetAddress().toString() + " "
					// + ReaderTools.ConvHex(buffer) + "\n");

					buffer = SonasProtocol.ExtractEchoMessage(buffer);

					if (buffer == null || buffer.length < 7) {
						continue;
					}

					OutputStream writer = mSocket.getOutputStream();

					// System.out.println(GTools.ConvHex(buffer));

					byte error_code = 0x01;

					switch (buffer[4]) {
						case SonasProtocol.SCMLen:
							int total_len = ReaderTools.BytesConvInt(buffer[5],
									buffer[6], buffer[7], buffer[8]);
							System.out.println("total_len:" + total_len);
							SonasProtocol.SendCmdOnly(mSocket,
									SonasProtocol.AckOKPackage);
							buffer = readCmd(mSocket, total_len);
							error_code = parseJSON(buffer);
							break;
						case SonasProtocol.SCMCmd:
							error_code = parseJSON(buffer);
							break;
						default:
							break;
					}

					byte[] cmd;

					if (error_code == 0x00) {
						cmd = SonasProtocol
								.CreateAckFormat(SonasProtocol.Ack_OK);
					} else {
						cmd = SonasProtocol.CreateSonasCmdFormat(
								SonasProtocol.Ack_NOK,
								new byte[] { error_code });
					}

					writer.write(cmd);
					writer.flush();

				} catch (Exception e) {
					// e.printStackTrace();
					break;
				}
			}

			closeSocket();
			// System.out.println("IP " + IP + " End:"
			// + (System.currentTimeMillis() - NewTime));
			removeSCMCThread(this);
		}

		private byte[] readCmd(Socket client, int total_len) throws IOException {
			try {
				client.setSoTimeout(15000);
			} catch (Exception e) {
				e.printStackTrace();
			}
			int now_len = 0;
			InputStream read = client.getInputStream();
			byte[] buffer = new byte[64];
			byte[] total_byte = new byte[total_len];

			while (now_len < total_len) {
				int len = read.read(buffer);
				if (len == -1) {
					throw new IOException();
				}
				for (int i = 0; i < len; i++) {
					total_byte[now_len + i] = buffer[i];
				}
				now_len += len;
			}
			try {
				client.setSoTimeout(0);
			} catch (Exception e) {
				e.printStackTrace();
			}
			return total_byte;
		}

		private byte parseJSON(byte[] echo) throws Exception {
			String json = SCMParam.p_ase(
					new String(Arrays.copyOfRange(echo, 5, echo.length - 2)),
					Key);
			System.out.println(json);
			try {
				final JSONObject json_obj = new JSONObject(json);
				try {
					return dealJSON(json_obj);
				} catch (Exception e) {
					e.printStackTrace();
				}
				// System.out.println("Action:"
				// + json_obj.getString("Action"));
			} catch (Exception e) {
				e.printStackTrace();
			}

			return 0x02;
		}

		private synchronized byte dealJSON(JSONObject json_obj) {
			try {
				String action = json_obj.getString("Action");
				if (action != null) {
					int cmd = Integer.parseInt(action);
					switch (cmd) {
						case SonasProtocol.JSON_CMD_SET_MCODE:
							String mcode = json_obj.getString("MCode");
							// int mode = json_obj.getInt("Mode");
							SysParam obj = new SysParam(SysParam.SYS_PARAM_MCODE);
							// obj.iValue1 = mode;
							obj.sValue1 = mcode;
							ICheckApplication.getMainDB().replaceSysParam(obj);
							return 0x00;
						default:
							break;
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return 0x02;
		}

		public boolean SendCmdBool(Socket client, byte[] cmd)
				throws DisconnectException, Exception {
			byte[] buffer = new byte[12];
			InputStream reader = client.getInputStream();
			OutputStream writer = client.getOutputStream();
			writer.write(cmd);
			writer.flush();
			int len = reader.read(buffer);
			if (len < 0) {
				throw new DisconnectException();
			}
			buffer = SonasProtocol.ExtractEchoMessage(buffer);
			if (buffer == null) {
				return false;
			}
			return buffer[4] == 0x04;
		}

		private void closeSocket() {
			if (mSocket != null) {

				try {
					if (!mSocket.isClosed())
						mSocket.shutdownOutput();
					// System.out.println(Key + " shutdownOutput");
				} catch (Exception e) {
					e.printStackTrace();
				}
				try {
					mSocket.close();
					// System.out.println(Key + " Socket close");
					// MainFrame.mSCManageFrame.addSCMString(new SCMString(
					// "Hotel:" + mParam.HotelID + ",id:" + mParam.ID
					// + ",Key:" + Key + " Socket close"));
				} catch (Exception e) {
					e.printStackTrace();
				}
				mSocket = null;
			}
		}

		public void destroy() {
			Stop = true;
			closeSocket();
		}

	}

	class DisconnectException extends IOException {

	}

	// 加入 SCM Client Thread
	public void addSCMCThread(SCMCThread thread) {
		try {
			synchronized (scm_lock) {
				int key = thread.ID;
				if (SCMC_HM.containsKey(key)) {
					SCMC_HM.get(key).destroy();
					SCMC_HM.remove(key);
				}
				thread.start();
				SCMC_HM.put(key, thread);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// 移除 SCM Client Thread
	public void removeSCMCThread(SCMCThread thread) {
		try {
			synchronized (scm_lock) {
				int key = thread.ID;
				if (SCMC_HM.containsKey(key)) {
					SCMCThread temp = SCMC_HM.get(key);
					if (temp == thread) {
						SCMC_HM.remove(key);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
