package sonas.griever.zxing;

import android.content.Context;
import android.graphics.Bitmap;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.net.Socket;

import griever.app.tools.GTools;
import sonas.griever.shopee.core.PatchManager;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.soyal.tool.ReaderTools;
import sonas.griever.zxing.EPSONPrinter.PrintPack;

public class WinPosResult {

	public static final int ACK_OK = 4;
	public static final int ACK_NOK = 5;

	public static final int STATUS_CONN_TIMEOUT = -10;//
	public static final int STATUS_CONV_IMG_FAIL = -3;//
	public static final int STATUS_PRINT_PACK_NULL = -2;//
	public static final int STATUS_NO_RECEIVE_STATUS = -1;//

	public static final int STATUS_SUCCESS = 0;// ([列印])
	public static final int STATUS_PRINTER_NOT_FOUND = 1;// ([列印]失敗)
	public static final int STATUS_PRINT_TIMEOUT = 2;// ([列印]失敗)
	public static final int STATUS_NOT_PRINT = 3;// ([查詢]需列印)
	public static final int STATUS_PRINT_NO_DUP = 4;// ([列印])
	public static final int STATUS_CMD_FORMAT_ERR = 5;// ([列印][查詢]失敗)
	public static final int STATUS_QUERY_STATUS_ERR = 6;// ([查詢]需Skip自己等待Timeout)
	public static final int STATUS_WAIT_PRINTING = 7;// ([查詢]等待列印中)

	public static final int STATUS_ERROR_OTHER = 10;// 其他錯誤(沒印)
	public static final int STATUS_PRINT_WORK_STOP = 11;// 列印工作暫停
	public static final int STATUS_PRINT_WORK_ERROR = 12;// 列印工作處於錯誤狀態
	public static final int STATUS_PRINT_WORK_DELETING = 13;// 列印工作刪除中(需等待)
	public static final int STATUS_PRINT_WORK_BUFFER = 14;// 列印工作緩衝處理中
	public static final int STATUS_PRINT_WORK_PRINTING = 15;// 正在列印中(列印中)
	public static final int STATUS_PRINT_DISCONNECT = 16;// 印表機失去連線
	public static final int STATUS_PRINT_NO_PAPER = 17;// 印表機缺紙
	public static final int STATUS_PRINT_WORK_FINISH_WAIT = 18;// 列印工作已列印
	public static final int STATUS_PRINT_WORK_DELETED = 19;// 列印工作已刪除(需等待)
	public static final int STATUS_PRINT_ERROR_LOCKED = 20;// 可能是佇列中先前列印工作的錯誤狀況封鎖了這個列印工作
	public static final int STATUS_PRINT_ERROR_MANUAL = 21;// 印表機需要使用者動作才能修正錯誤狀況
	public static final int STATUS_PRINT_ERROR_LOCKED_AND_RESTART = 22;// 列印工作遭封鎖，但已重新啟動
	public static final int STATUS_PRINT_WORK_FINISH = 23;// 列印工作已完成，包含列印後的處理(列印完成往下)
	public static final int STATUS_PRINT_WORK_KEEP = 24;// 列印工作在列印後仍保留在列印佇列中

	public int Ack = ACK_NOK;
	public int Status;

	public static boolean isPrintSuccss(int res) {
		return res == STATUS_SUCCESS || res == STATUS_PRINT_WORK_FINISH;
	}

	public static int printInvoiceWinPosK888(Context ctxt, PrintPack pack) {
		int result = STATUS_CONN_TIMEOUT;
		int error = 0;
		Bitmap bmp = null;
		try {
			if (pack == null) {
				return STATUS_PRINT_PACK_NULL;
			}
			bmp = pack.Bmp;
			byte[] byteArray = convByteArray(bmp);
			if (byteArray == null) {
				return STATUS_CONV_IMG_FAIL;
			}
			String img64 = KioskSys.e64(byteArray);
			boolean stop = false;
			long st = System.currentTimeMillis();
			int count = 0;
			// String ip = ICheckApplication.Param_InvoicePrinterIP;
			// ICheckApplication.Param_InvoicePrinterIP = "192.168.1.99";
			while (error < 3 && !stop) {
				try {
					// if (error == 2) {
					// ICheckApplication.Param_InvoicePrinterIP = ip;
					// }
					WinPosResult res_obj = queryWinPosResult(pack.WinPosMerNo);
					if (res_obj != null) {
						count++;
						if (res_obj.Status != -1) {
							error = 0;
						}
						if (count > 3
								&& System.currentTimeMillis() - st <= 60 * 1000) {
							break;
						}
						switch (res_obj.Status) {
						case WinPosResult.STATUS_NOT_PRINT:// 需列印
							st = System.currentTimeMillis();
							res_obj = printWinPosResult(pack.WinPosMerNo, img64);
							if (res_obj != null) {
								switch (res_obj.Status) {
								case WinPosResult.STATUS_SUCCESS:// 列印成功
									stop = true;
									result = WinPosResult.STATUS_SUCCESS;
									continue;
								case WinPosResult.STATUS_PRINTER_NOT_FOUND://
								case WinPosResult.STATUS_PRINT_TIMEOUT://
								case WinPosResult.STATUS_PRINT_NO_DUP://
								case WinPosResult.STATUS_CMD_FORMAT_ERR://
								default:
									stop = true;
									result = res_obj.Status;
									continue;
								}
							}
							break;
						case WinPosResult.STATUS_PRINT_WORK_FINISH:// 列印成功
							stop = true;
							result = WinPosResult.STATUS_SUCCESS;
							continue;
						default:
							if (result == STATUS_CONN_TIMEOUT) {
								result = res_obj.Status;
							}
							continue;
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				GTools.Sleep(1000);
				error++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (bmp != null && !bmp.isRecycled()) {
					bmp.recycle();
					bmp = null;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		if (result == STATUS_SUCCESS || result == STATUS_PRINT_WORK_FINISH) {
			try {
				PatchManager.addPatch(ctxt, PatchManager.DEVICE_PRINT_PAPER,
						pack.TotalLen);
				PatchManager.addDeviceReserve(ctxt,
						PatchManager.DEVICE_PRINT_PAPER, pack.TotalLen,
						PatchManager.ACTION_ADD);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		try {
			System.out.println(pack.WinPosMerNo + " 列印:" + result + ">"
					+ isPrintSuccss(result) + " err:" + error);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	public static WinPosResult printWinPosResult(String mer_no, String img) {
		WinPosResult obj = null;
		Socket client = null;
		try {
			client = createWinPosSocket();
			if (client != null) {
				JSONObject json_obj = new JSONObject();
				json_obj.put("cmd_code", "1");
				json_obj.put("serial_no", mer_no);
				json_obj.put("img64", img);
				obj = sendWinPosCmd(client, json_obj);
			}
			GTools.Sleep(100);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (client != null) {
				try {
					client.close();
				} catch (Exception e) {
				}
				client = null;
			}
		}
		return obj;
	}

	public static WinPosResult queryWinPosResult(String mer_no) {
		WinPosResult obj = null;
		Socket client = null;
		try {
			client = createWinPosSocket();
			if (client != null) {
				JSONObject json_obj = new JSONObject();
				json_obj.put("cmd_code", "2");
				json_obj.put("serial_no", mer_no);
				obj = sendWinPosCmd(client, json_obj);
			}
			GTools.Sleep(100);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (client != null) {
				try {
					client.close();
				} catch (Exception e) {
				}
				client = null;
			}
		}
		return obj;
	}

	private static Socket createWinPosSocket() {
		return null;
	}

	private static WinPosResult sendWinPosCmd(Socket client, JSONObject json_obj)
			throws Exception {
		WinPosResult obj = null;
		String cmd = json_obj.toString();
		byte[] cmds = cmd.getBytes();
		byte[] len_bytes = ReaderTools.TenToArrayByte(cmds.length, 4);
		client.getOutputStream().write(len_bytes);
		client.getOutputStream().write(cmd.getBytes());
		client.getOutputStream().flush();
		byte[] buffer = new byte[64];
		buffer[1] = -1;
		while (true) {
			int r_len = client.getInputStream().read(buffer);
			if (r_len > 0) {
				obj = new WinPosResult();
				obj.Ack = ReaderTools.ByteToInt(buffer[0]);
				obj.Status = ReaderTools.ByteToInt(buffer[1]);
				break;
			} else {
				throw new Exception();
			}
		}
		return obj;
	}

	public static byte[] convByteArray(Bitmap bmp) {
		ByteArrayOutputStream stream = null;
		try {
			stream = new ByteArrayOutputStream();
			bmp.compress(Bitmap.CompressFormat.JPEG, 100, stream);
			return stream.toByteArray();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (stream != null)
					stream.close();
			} catch (Exception e) {
			}
			stream = null;
		}
		return null;
	}

}
