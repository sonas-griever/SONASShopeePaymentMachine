package sonas.griever.ac.handler;

import griever.app.tools.GPref;
import griever.app.tools.GView;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.ac.obj.ACAction;
import sonas.griever.ac.obj.ACShowList;
import sonas.griever.ds.handler.GHandler;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sql.ACDB;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;

public class ACManager {

	private static final int SCREEN_STATUS_NORMAL = 0;
	private static final int SCREEN_STATUS_HIDE = 1;
	private static final int USE_STATUS_IDLE = 0;
	private static final int USE_STATUS_USING = 1;

	private static final int STATUS_PLAYING = 0;
	private static final int STATUS_PAUSE = 1;

	private RelativeLayout MainLayout;
	private RelativeLayout ACLayout;
	private FrameLayout CtrlLayout;

	// private ImageView SONASFrameIV;
	private ACDB DB;
	private int ACGroupID;
	private Context mContext;
	private MyReceiver receiver;

	private boolean isUseVideo = false;

	private int ImageStatus = -1;
	private int ScreenStatus = SCREEN_STATUS_NORMAL;
	private int UseStatus = USE_STATUS_IDLE;
	private int NowStatus = STATUS_PLAYING;

	private List<GHandler> HandlerList = new ArrayList<GHandler>();

	// private Handler handler = new Handler();
	// private boolean isGo = false;
	// private int RestartMin;
	// private Timer restartTimer;

	public ACManager(Context ctxt, RelativeLayout layout,
			FrameLayout ctrl_layout) {
		MainLayout = layout;
		CtrlLayout = ctrl_layout;
		mContext = ctxt;
		DB = new ACDB(ctxt);
		init();
		initAC();
		registerReceiver();
	}

	private void init() {

		RelativeLayout.LayoutParams rparams = null;

		ACLayout = new RelativeLayout(mContext);
		rparams = GView.getRLParamFill();
		// rparams.setMargins(GSet.Margin30, GSet.Margin10, GSet.Margin30,
		// GSet.Margin30);
		ACLayout.setLayoutParams(rparams);
		MainLayout.addView(ACLayout);

		CtrlLayout.setVisibility(View.GONE);
		MainLayout.addView(CtrlLayout);

		// MainLayout.addView(InstructionsIV);

	}

	public void reloadNew() {
		ACLayout.removeAllViews();
		for (GHandler handler : HandlerList) {
			handler.destroy();
		}
		HandlerList.clear();
		initAC();
	}

	private void initAC() {
		ACGroupID = GPref.getPrefInt(mContext, R.string.pref_ac_group_id, 0);
		List<ACShowList> list = DB.getAllACShowListByGroup(ACGroupID);

		// List<ACShowList> list = new ArrayList<ACShowList>();
		// ACShowList obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_IMAGE;
		// obj.Sec = 10;
		// obj.FileName = "06.png";
		// obj.Priority = 0;
		// list.add(obj);
		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_IMAGE;
		// obj.Sec = 5;
		// obj.FileName = "01.png";
		// obj.Priority = 0;
		// list.add(obj);
		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_IMAGE;
		// obj.Sec = 5;
		// obj.FileName = "02.png";
		// obj.Priority = 0;
		// list.add(obj);
		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_IMAGE;
		// obj.Sec = 5;
		// obj.FileName = "03.png";
		// obj.Priority = 0;
		// list.add(obj);
		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_IMAGE;
		// obj.Sec = 5;
		// obj.FileName = "04.png";
		// obj.Priority = 0;
		// list.add(obj);
		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_IMAGE;
		// obj.Sec = 5;
		// obj.FileName = "05.png";
		// obj.Priority = 0;
		// list.add(obj);

		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_VIDEO;
		// obj.Sec = 10;
		// obj.FileName = "2.mp4";
		// obj.Priority = 0;
		// list.add(obj);
		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_IMAGE;
		// obj.Sec = 10;
		// obj.FileName = "2.jpg";
		// obj.Priority = 0;
		// list.add(obj);
		// obj = new ACShowList();
		// obj.Type = ACShowList.TYPE_VIDEO;
		// obj.Sec = 10;
		// obj.FileName = "1.mp4";
		// obj.Priority = 0;
		// list.add(obj);

		System.out.println("ACGroupID:" + ACGroupID);
		int total_size = list.size();
		if (total_size == 0) {
			System.out.println("ACShowList size 0 ID:" + ACGroupID);
			return;
		}
		RelativeLayout.LayoutParams rparams = GView.getRLParamFill();
		ImageView iv = new ImageView(mContext);
		iv.setLayoutParams(rparams);
		SurfaceView sv = new SurfaceView(mContext);
		sv.setLayoutParams(rparams);
		// ImageView qrcode_iv = new ImageView(mContext);
		// rparams = GView.getRLParam();
		// rparams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
		// rparams.width = 150;
		// rparams.height = 150;
		// rparams.setMargins(10, 0, 0, 10);
		// qrcode_iv.setLayoutParams(rparams);
		// qrcode_iv.setScaleType(ScaleType.FIT_XY);
		// qrcode_iv.setImageBitmap(GBitmap.getResSoftBitmap(mContext,
		// R.drawable.qrcode_itw));

		if (total_size == 1) {
			HandlerList
					.add(new ACSingleHolder(mContext, ACLayout, iv, sv, list));
		} else {
			HandlerList.add(new ACListHolder(mContext, ACLayout, iv, sv, list));
		}

	}

	public void onResume() {
		ScreenStatus = SCREEN_STATUS_NORMAL;
		changeStatus();
	}

	public void onPause() {
		ScreenStatus = SCREEN_STATUS_HIDE;
		changeStatus();
	}

	public void onUseing() {
		UseStatus = USE_STATUS_USING;
		changeStatus();
	}

	public void onIdle() {
		UseStatus = USE_STATUS_IDLE;
		changeStatus();
	}

	public boolean isPlaying() {
		return NowStatus == STATUS_PLAYING;
	}

	private void changeStatus() {
		int status;
		if (ScreenStatus == SCREEN_STATUS_HIDE || UseStatus == USE_STATUS_USING) {
			status = STATUS_PAUSE;
		} else {
			status = STATUS_PLAYING;
		}
		System.out.println("STATUS:" + status + " NOW:" + NowStatus);
		if (NowStatus != status) {
			NowStatus = status;
			switch (NowStatus) {
			case STATUS_PAUSE:
				ACLayout.setVisibility(View.GONE);
				CtrlLayout.setVisibility(View.VISIBLE);
				for (GHandler holder : HandlerList) {
					if (holder instanceof GHandler) {
						holder.onPause();
					}
				}
				break;
			case STATUS_PLAYING:
				ACLayout.setVisibility(View.VISIBLE);
				CtrlLayout.setVisibility(View.GONE);
				for (GHandler holder : HandlerList) {
					if (holder instanceof GHandler) {
						holder.onStart();
					}
				}
				break;
			}
		}
	}

	public void release() {
		unregisterReceiver();
		for (GHandler handler : HandlerList) {
			handler.destroy();
		}
	}

	private void registerReceiver() {
		receiver = new MyReceiver();
		IntentFilter filter = new IntentFilter();
		filter.addAction(ACAction.ACTION_UPDATE);
		filter.addAction(ACAction.ACTION_MAINTAIN);
		mContext.registerReceiver(receiver, filter);
	}

	private void unregisterReceiver() {
		try {
			mContext.unregisterReceiver(receiver);
		} catch (Exception e) {
		}
	}

	private class MyReceiver extends BroadcastReceiver {
		@Override
		public void onReceive(Context context, Intent intent) {
			try {
				if (intent.getAction().equals(ACAction.ACTION_UPDATE)) {
					reloadNew();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

}
