package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.core.GCMBoxManager;
import sonas.griever.shopee.core.SerialCoreManager;
import sonas.griever.shopee.listener.OnStatusChangeListener;
import sonas.griever.shopee.obj.param.KioskDeviceStatus;
import sonas.griever.soyal.standard.obj.KioskDevice;
import sonas.griever.soyal.standard.obj.KioskSys;
import sonas.griever.standby.dstv.DSTVBlock;
import sonas.griever.standby.dstv.DSTVHandler;
import sonas.griever.standby.dstv.DSTVLayout;
import sonas.griever.xml.core.XMLNode;
import sonas.griever.xml.core.XMLObject;

public class StandbyDSTVFragment extends DefFragment {

	private List<DSTVHandler> HandlerList = new ArrayList<DSTVHandler>();
	private LinearLayout RootLayout;

	public StandbyDSTVFragment() {
		super(MainActivity.instance);
	}

	@SuppressLint("ValidFragment")
	public StandbyDSTVFragment(Context context) {
		super(context);
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		MainLayout = new RelativeLayout(getActivity());
		ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-1, -1);
		MainLayout.setLayoutParams(params);
		RootLayout = new LinearLayout(getActivity());
		RootLayout.setLayoutParams(GView.getRLParamFill());
		MainLayout.addView(RootLayout);
		setComponent();
	}

	private void setComponent() {
		RelativeLayout.LayoutParams rparams = null;
		XMLObject xml_obj = GCMBoxManager
				.parseDSTVXML(ICheckApplication.Param_DSTVContent);
		if (xml_obj != null) {
			try {
				SparseArray<ViewGroup> sa = new SparseArray<ViewGroup>();
				for (XMLNode node : xml_obj.NodeList) {
					if (node.Name.equals("Layout")) {
						DSTVLayout layout = DSTVLayout.parseDSTVLayout(xml_obj,
								node);
						System.out.println("Layout:" + layout.Orientation);
						ViewGroup vg = layout.getLayout(getActivity());
						sa.put(node.StartPosition, vg);
						if (node.ParentNode == null
								|| node.ParentNode.Name.equals("Root")) {
							RootLayout.addView(vg);
						} else {
							System.out.println("Layout:" + layout.Orientation
									+ " " + node.ParentNode.StartPosition);
							ViewGroup p_vg = sa
									.get(node.ParentNode.StartPosition);
							p_vg.addView(vg);
						}
					} else if (node.Name.equals("View")) {
						DSTVBlock b_obj = DSTVBlock.parseDSTVBlock(xml_obj,
								node);
						System.out.println("View:" + b_obj.FileList.size());
						if (node.ParentNode != null) {
							System.out.println("View:" + b_obj.FileList.size()
									+ " " + node.ParentNode.StartPosition);
							DSTVHandler h = b_obj.getDSTVHandler(mContext);
							if (h != null) {
								ViewGroup p_vg = sa
										.get(node.ParentNode.StartPosition);
								p_vg.addView((View) h.getView().getParent());
								HandlerList.add(h);
							}
						}
					} else {
						System.out.println("pass");
					}
				}

			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		ImageView filter_view = new ImageView(getActivity());
		rparams = GView.getRLParamFill();
		filter_view.setLayoutParams(rparams);
		filter_view.setOnTouchListener(mOnTouchListener);
		MainLayout.addView(filter_view);
	}

	private OnTouchListener mOnTouchListener = new OnTouchListener() {

		@Override
		public boolean onTouch(View v, MotionEvent event) {
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				switch (ICheckApplication.Param_StandByModule) {
				case KioskSys.STAND_BY_MODULE_MAINTAIN:
					break;
				case KioskSys.STAND_BY_MODULE_DSTV:
				case KioskSys.STAND_BY_MODULE_DEFAULT:
				default:
					MainActivity.clearBackStack();
					break;
				}
			}
			return true;
		}
	};

	@Override
	public void onResume() {
		super.onResume();

		for (DSTVHandler holder : HandlerList) {
			// if (holder instanceof DateClockHolder
			// || holder instanceof AudioHolder) {
			// try {
			// holder.onStart();
			// } catch (Exception e) {
			// e.printStackTrace();
			// }
			// }
		}
		SerialCoreManager.setOnStatusChangeListener(mOnStatusChangeListener);
		try {
			MainActivity.instance.setShowBottomLayout(false);
		} catch (Exception e) {
		}
		try {
			MainActivity.instance.setShowTimeTV(false);
			// switch (ICheckApplication.getMachineType()) {
			// case KioskSys.MT_PORTRAIT:
			// break;
			// case KioskSys.MT_LANDSCAPE:
			// MainActivity.instance.setShowStandbyTime(true, true);
			// break;
			// }
			MainActivity.instance.setHomeIcon(false);
			MainActivity.instance.setLanguageIcon(false);
		} catch (Exception e) {
		}
		initCheckReceiveTimer();
	}

	@Override
	public void ExecuteOnPauseAction(boolean is_removing) {
		super.ExecuteOnPauseAction(is_removing);
		for (DSTVHandler holder : HandlerList) {
			// if (holder instanceof DateClockHolder
			// || holder instanceof AudioHolder) {
			// try {
			// holder.onPause();
			// } catch (Exception e) {
			// e.printStackTrace();
			// }
			// }
		}
		releaseCheckReceiveTimer();
		SerialCoreManager.removeOnStatusChangeListener(mOnStatusChangeListener);
		try {
			MainActivity.instance.setShowBottomLayout(true);
		} catch (Exception e) {
		}
		try {
			MainActivity.instance.setShowStandbyTime(true, false);
			MainActivity.instance.setLanguageIcon(true);
		} catch (Exception e) {
		}
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		for (DSTVHandler handler : HandlerList) {
			try {
				handler.destroy();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	private OnStatusChangeListener mOnStatusChangeListener = new OnStatusChangeListener() {
		@Override
		public void onStatusChange(int device, KioskDeviceStatus obj) {
			switch (device) {
			case KioskDevice.DeviceDetectDevice:
//				if (obj.MainKeypadLockStatus) {
//					mHandler.post(new Runnable() {
//						@Override
//						public void run() {
//							try {
//								MainActivity.clearBackStack();
//							} catch (Exception e) {
//							}
//						}
//					});
//				}
				break;
			}
		}
	};

	// 檢查目前收卡狀態
	private Timer checkReceiveTimer;
	private long AutoReadCardST;

	private boolean initCheckReceiveTimer() {
		if (checkReceiveTimer != null) {
			return false;
		}
		AutoReadCardST = System.currentTimeMillis();
		checkReceiveTimer = new Timer();
		checkReceiveTimer.schedule(new TimerTask() {
			@Override
			public void run() {
				try {

				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}, 500, 1000);
		return true;
	}

	private boolean releaseCheckReceiveTimer() {
		try {
			if (checkReceiveTimer == null) {
				return false;
			}
			checkReceiveTimer.cancel();
			checkReceiveTimer = null;
		} catch (Exception e) {
		}
		return true;
	}

}
