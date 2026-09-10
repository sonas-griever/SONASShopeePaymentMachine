package sonas.griever.shopee.protocol;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import griever.app.tools.GTools;

public class SonasProtocol {

	public static final byte Ack_OK = 0x04;
	public static final byte Ack_NOK = 0x05;

	/* SCM */
	public static final byte Alive_ = (byte) 0x47;
	public static final byte GenerateKey = (byte) 0x48;
	public static final byte HandShake = (byte) 0x49;
	public static final byte RegistSCM = (byte) 0x50;

	public static final byte PHPCmd = (byte) 0x70;
	public static final byte PHPLen = (byte) 0x71;

	public static final byte SCMCmd = (byte) 0x77;
	public static final byte SCMLen = (byte) 0x78;

	/* Self */
	public static final byte SetRTC = (byte) 0x23;
	public static final byte RelayControl = (byte) 0x21;
	public static final byte RestartReaderService = (byte) 0x81;
	public static final byte WriteCard = (byte) 0x83;
	public static final byte WriteCardBindReader = (byte) 0x84;

	public static final byte SetControllerParameters = (byte) 0x20;
	public static final byte SetTimeZone = (byte) 0x2A;
	public static final byte SetHolidays = (byte) 0x2C;
	public static final byte SetReaderParams = (byte) 0x00;
	public static final byte SetAutoOpenTime = (byte) 0x01;

	public static final byte Reboot = (byte) 0x32;

	public static final byte REBOOT = (byte) 0x32;
	public static final byte RESET = (byte) 0x81;

	/**/
	public static final int JSON_CMD_SET_MCODE = 1005;

	public static final int Timeout = 10000;

	public static final byte[] KeepLivePackage = CreateSonasCmdFormat(Alive_);

	// public static final byte[] KeepLivePackage =
	// CreateSonasCmdFormat(REQUEST,
	// new byte[] { 0x00 });
	public static final byte[] AckOKPackage = CreateSonasCmdFormat(Ack_OK);

	public static Socket CreateSocket(String ip, int port) {
		return CreateSocket(ip, port, Timeout);
	}

	public static Socket CreateSocket(String ip, int port, int timeout) {
		return CreateSocket(ip, port, timeout, timeout);
	}

	public static Socket CreateSocket(String ip, int port, int co_t, int so_t) {
		try {
			Socket client = new Socket();
			client.setSoTimeout(so_t);
			InetSocketAddress remoteaddr = new InetSocketAddress(ip, port);
			client.connect(remoteaddr, co_t);
			return client;
		} catch (IOException e) {
			System.out.println("IOException " + e.toString());
			return null;
		}
	}

	public static boolean SendCmdBool(Socket client, byte[] cmd)
			throws Exception {
		byte[] buffer = new byte[64];
		InputStream reader = client.getInputStream();
		OutputStream writer = client.getOutputStream();
		writer.write(cmd);
		writer.flush();
		reader.read(buffer);
		buffer = ExtractEchoMessage(buffer);
		if (buffer == null) {
			return false;
		}
		return buffer[4] == 0x04;
	}

	public static boolean SendCmdOnly(Socket client, byte[] cmd)
			throws IOException {
		OutputStream writer = client.getOutputStream();
		writer.write(cmd);
		writer.flush();
		return true;
	}

	public static byte[] SendCmd(Socket client, byte[] cmd) throws Exception {
		return SendCmd(client, cmd, 64);
	}

	public static byte[] SendCmd(Socket client, byte[] cmd, int len)
			throws Exception {
		byte[] buffer = new byte[len];
		InputStream reader = client.getInputStream();
		OutputStream writer = client.getOutputStream();
		writer.write(cmd);
		writer.flush();
		int elen = reader.read(buffer);
		// System.out.println("read:" + elen);
		return ExtractEchoMessage(buffer);
	}

	public static byte[] SendCmdExtra(Socket client, byte[] cmd)
			throws Exception {
		int len = 64;
		byte[] buffer = new byte[64];
		InputStream reader = client.getInputStream();
		OutputStream writer = client.getOutputStream();
		writer.write(cmd);
		writer.flush();

		int r_len = 0;
		List<Byte> list = new ArrayList<Byte>();
		int count = 0;
		do {
			r_len = reader.read(buffer);
			if (r_len > 0)
				System.out.println(GTools.ConvHex(Arrays.copyOfRange(buffer, 0,
						r_len)));
			if (count == 0 && r_len == 64) {
				try {
					byte[] b_array = ExtractEchoMessage(buffer);
					if (b_array != null)
						return b_array;
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			count++;
			for (int i = 0; i < r_len; i++) {
				list.add(buffer[i]);
			}
		} while (r_len == len);

		// System.out.println("data:" + list.size());
		buffer = new byte[list.size()];
		for (int i = 0; i < buffer.length; i++) {
			buffer[i] = list.get(i);
		}
		// System.out.println(GTools.ConvHex(buffer));
		return ExtractEchoMessage(buffer);
	}

	public static final byte[] CreateAckFormat(byte ackCode) {
		byte[] result = new byte[5 + 2];
		int offset = 0;
		// leading code: 980921
		result[offset++] = 0x62;
		result[offset++] = 0x09;
		result[offset++] = 0x15;

		// length byte
		result[offset++] = (byte) (result.length - 4);

		result[offset++] = ackCode;

		result[offset++] = (byte) 0xFF;
		result[offset++] = (byte) 0x00;

		packFormat(result);

		return result;
	}

	public static final byte[] ExtractEchoMessage(byte[] packet)
			throws Exception {
		try {
			int len = GTools.ByteToInt(packet[3]) + 4;

			if (packet.length < len) {
				return null;
			}

			if (packet[0] == (byte) 0x62 && packet[1] == (byte) 0x09
					&& packet[2] == (byte) 0x15) {
				// echo = new byte[len];
				// ArrayCopy(packet, echo);
				byte[] extra = new byte[len];

				ArrayCopy(packet, extra);

				byte old_xor = extra[len - 2];
				byte old_sum = extra[len - 1];

				extra[len - 2] = (byte) 0xFF;
				extra[len - 1] = (byte) 0x00;

				byte xor = extra[len - 2] = byteXOR(extra);

				if (xor != old_xor) {
					return null;
				}

				byte sum = extra[len - 1] = byteSUM(extra);

				if (sum != old_sum) {
					return null;
				}

				return extra;
			}

		} catch (Exception e) {
			throw e;
		}
		return null;
	}

	private static final void packFormat(byte[] data) {
		data[data.length - 2] = byteXOR(data);
		data[data.length - 1] = byteSUM(data);
	}

	private static final byte byteXOR(byte[] src) {
		byte result = 0x00;
		for (int count = 4; count < src.length - 1; count++) {
			result = (byte) (result ^ src[count]);
		}
		return result;
	}

	private static final byte byteSUM(byte[] src) {
		int result = 0;

		for (int count = 4; count < src.length; count++) {
			result = result + src[count];
		}
		// return System.Convert.ToByte(result % (255 + 1));
		return (byte) (result % (255 + 1));
	}

	private static final void ArrayCopy(byte[] a, byte[] b) {
		for (int i = 0; i < b.length; i++) {
			b[i] = a[i];
		}
	}

	public static byte[] CreateSonasCmdFormat(byte cmdCode, byte[] params) {
		byte[] result = new byte[5 + 2 + params.length];
		int offset = 0;
		// leading code: 980921
		result[offset++] = 0x62;
		result[offset++] = 0x09;
		result[offset++] = 0x15;

		// length byte
		result[offset++] = (byte) (result.length - 4);
		result[offset++] = cmdCode;

		for (byte param : params) {
			result[offset++] = param;
		}

		result[offset++] = (byte) 0xFF;
		result[offset++] = (byte) 0x00;

		packFormat(result);

		return result;
	}

	public static byte[] CreateSonasCmdFormat(byte cmdCode) {
		byte[] result = new byte[5 + 2];
		int offset = 0;
		// leading code: 980921
		result[offset++] = 0x62;
		result[offset++] = 0x09;
		result[offset++] = 0x15;

		// length byte
		result[offset++] = (byte) (result.length - 4);

		result[offset++] = cmdCode;

		result[offset++] = (byte) 0xFF;
		result[offset++] = (byte) 0x00;

		packFormat(result);

		return result;
	}

}
