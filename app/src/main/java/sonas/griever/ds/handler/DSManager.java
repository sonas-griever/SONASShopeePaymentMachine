package sonas.griever.ds.handler;

import griever.app.tools.GColor;
import griever.app.tools.GPref;
import griever.app.tools.GView;

import java.util.ArrayList;
import java.util.List;

import sonas.griever.ds.obj.BlockParam;
import sonas.griever.ds.obj.DClockParam;
import sonas.griever.ds.obj.DSTVAction;
import sonas.griever.ds.obj.FrameParam;
import sonas.griever.ds.obj.GroupParam;
import sonas.griever.ds.obj.ImageSlideList;
import sonas.griever.ds.obj.PPTSlideList;
import sonas.griever.ds.obj.TextSlideList;
import sonas.griever.ds.obj.VideoSlideList;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sql.DSDB;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;
import android.util.Log;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class DSManager {

	private static final int SCREEN_STATUS_NORMAL = 0;
	private static final int SCREEN_STATUS_HIDE = 1;
	private static final int USE_STATUS_IDLE = 0;
	private static final int USE_STATUS_USING = 1;

	private static final int STATUS_PLAYING = 0;
	private static final int STATUS_PAUSE = 1;

	private RelativeLayout MainLayout;
	private RelativeLayout DSLayout;
	private FrameLayout CtrlLayout;

	// private ImageView SONASFrameIV;
	private DSDB DB;
	private int FrameID;
	private Context mContext;
	private MyReceiver receiver;

	private SparseArray<LinearLayout> BlockHM = new SparseArray<LinearLayout>();
	private List<GHandler> HandlerList = new ArrayList<GHandler>();

	private boolean isUseVideo = false;

	private int ImageStatus = -1;
	private int ScreenStatus = SCREEN_STATUS_NORMAL;
	private int UseStatus = USE_STATUS_IDLE;
	private int NowStatus = STATUS_PLAYING;

	// private Handler handler = new Handler();
	// private boolean isGo = false;
	// private int RestartMin;
	// private Timer restartTimer;

	public DSManager(Context ctxt, RelativeLayout layout,
			FrameLayout ctrl_layout) {
		MainLayout = layout;
		CtrlLayout = ctrl_layout;
		mContext = ctxt;
		DB = new DSDB(ctxt);
		init();
		initDS();
		registerReceiver();
	}

	private void init() {

		RelativeLayout.LayoutParams rparams = null;

		DSLayout = new RelativeLayout(mContext);
		rparams = GView.getRLParamFill();
		// rparams.setMargins(GSet.Margin30, GSet.Margin10, GSet.Margin30,
		// GSet.Margin30);
		DSLayout.setLayoutParams(rparams);
		MainLayout.addView(DSLayout);

		CtrlLayout.setVisibility(View.GONE);
		MainLayout.addView(CtrlLayout);
		// MainLayout.addView(InstructionsIV);

	}

	public void reloadNew() {
		DSLayout.removeAllViews();
		for (GHandler handler : HandlerList) {
			handler.destroy();
		}
		HandlerList.clear();
		initDS();
	}

	private void initDS() {
		FrameID = GPref.getPrefInt(mContext, R.string.pref_frame_id, 0);
		FrameParam fp = DB.getFrameParamByID(FrameID);
		System.out.println("FrameID:" + FrameID);
		if (fp == null) {
			System.out.println("FrameParam is null ID:" + FrameID);
			return;
		}
		setDSComponent();
	}

	private void setDSComponent() {
		BlockParam rootBP = DB.getRootBlock(FrameID);
		if (rootBP == null) {
			System.out.println("BlockParam root is null ID:" + FrameID);
			return;
		}
		addRootBlock(rootBP);
	}

	private void addRootBlock(BlockParam bp) {
		LinearLayout layout;
		RelativeLayout.LayoutParams rparam = null;
		LinearLayout.LayoutParams lparam = null;
		rparam = GView.getRLParam();
		rparam.width = RelativeLayout.LayoutParams.MATCH_PARENT;
		rparam.height = RelativeLayout.LayoutParams.MATCH_PARENT;
		rparam.addRule(RelativeLayout.CENTER_IN_PARENT);
		switch (bp.Type) {
		case BlockParam.TYPE_BACKGROUND:
			layout = new LinearLayout(mContext);
			layout.setOrientation(bp.Orientation == BlockParam.PORTRAIT ? LinearLayout.VERTICAL
					: LinearLayout.HORIZONTAL);
			layout.setGravity(Gravity.CENTER);
			layout.setLayoutParams(rparam);
			layout.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			DSLayout.addView(layout);
			BlockHM.put(bp.ID, layout);
			addLeafBlock(bp);
			break;
		case BlockParam.TYPE_IMAGE:
			ImageView iview = new ImageView(mContext);
			iview.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			iview.setScaleType(ScaleType.FIT_CENTER);
			iview.setLayoutParams(rparam);
			DSLayout.addView(iview);
			setImageBlock(bp, iview);
			break;
		case BlockParam.TYPE_VIDEO:
			layout = new LinearLayout(mContext);
			layout.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			layout.setGravity(Gravity.CENTER);
			layout.setLayoutParams(rparam);
			// layout.setBackgroundColor(Color.BLACK);
			DSLayout.addView(layout);
			SurfaceView vview = new SurfaceView(mContext);
			// vview.setText(BlockParam.getTypeStr(bp.Type) + " " + bp.Weight);
			lparam = GView.getLLParam();
			lparam.width = LinearLayout.LayoutParams.MATCH_PARENT;
			lparam.height = LinearLayout.LayoutParams.WRAP_CONTENT;
			vview.setLayoutParams(lparam);
			// vview.setBackgroundColor(Color.GRAY);
			layout.addView(vview);
			setVideoBlock(bp, vview);
			break;
		case BlockParam.TYPE_TEXT:
			MarqueeView tview = new MarqueeView(mContext);
			tview.setLayoutParams(rparam);
			DSLayout.addView(tview);
			setTextBlock(bp, tview);
			break;
		case BlockParam.TYPE_DATE_CLOCK:
			TextView dcview = new TextView(mContext);
			dcview.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			dcview.setLayoutParams(rparam);
			DSLayout.addView(dcview);
			setDateClockBlock(bp, dcview);
			break;
		case BlockParam.TYPE_PPT:
			ImageView pptview = new ImageView(mContext);
			pptview.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			pptview.setScaleType(ScaleType.FIT_CENTER);
			pptview.setLayoutParams(rparam);
			DSLayout.addView(pptview);
			setPPTBlock(bp, pptview);
			break;
		}
	}

	private void addLeafBlock(BlockParam obj) {
		List<BlockParam> leaflist = DB.getLeafBlock(FrameID, obj.ID);
		int size = leaflist.size();
		for (int i = 0; i < size; i++) {
			BlockParam bp = leaflist.get(i);
			addBlockLayout(bp);
		}
	}

	private void addBlockLayout(BlockParam bp) {

		LinearLayout layout;
		LinearLayout parent = BlockHM.get(bp.Link);
		LinearLayout.LayoutParams lparam = null;
		lparam = GView.getLLParam();
		lparam.weight = bp.Weight;
		lparam.width = parent.getOrientation() == LinearLayout.VERTICAL ? LinearLayout.LayoutParams.MATCH_PARENT
				: 0;
		lparam.height = parent.getOrientation() == LinearLayout.HORIZONTAL ? LinearLayout.LayoutParams.MATCH_PARENT
				: 0;

		switch (bp.Type) {
		case BlockParam.TYPE_BACKGROUND:
			layout = new LinearLayout(mContext);
			layout.setOrientation(bp.Orientation == BlockParam.PORTRAIT ? LinearLayout.VERTICAL
					: LinearLayout.HORIZONTAL);
			layout.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			layout.setGravity(Gravity.CENTER);
			layout.setLayoutParams(lparam);
			BlockHM.get(bp.Link).addView(layout);
			BlockHM.put(bp.ID, layout);
			addLeafBlock(bp);
			break;
		case BlockParam.TYPE_IMAGE:
			ImageView iview = new ImageView(mContext);
			iview.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			iview.setScaleType(ScaleType.FIT_CENTER);
			// iview.setText(BlockParam.getTypeStr(bp.Type) + " " + bp.Weight);
			iview.setLayoutParams(lparam);
			// iview.setBackgroundColor(Color.GREEN);
			BlockHM.get(bp.Link).addView(iview);
			setImageBlock(bp, iview);
			break;
		case BlockParam.TYPE_VIDEO:
			layout = new LinearLayout(mContext);
			layout.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			layout.setOrientation(bp.Orientation == BlockParam.PORTRAIT ? LinearLayout.VERTICAL
					: LinearLayout.HORIZONTAL);
			layout.setGravity(Gravity.CENTER);
			layout.setLayoutParams(lparam);
			// layout.setBackgroundColor(Color.BLACK);
			BlockHM.get(bp.Link).addView(layout);
			SurfaceView vview = new SurfaceView(mContext);
			// vview.setText(BlockParam.getTypeStr(bp.Type) + " " + bp.Weight);
			lparam = GView.getLLParam();
			lparam.width = LinearLayout.LayoutParams.MATCH_PARENT;
			lparam.height = LinearLayout.LayoutParams.WRAP_CONTENT;
			vview.setLayoutParams(lparam);
			// vview.setBackgroundColor(Color.GRAY);
			layout.addView(vview);
			setVideoBlock(bp, vview);
			break;
		case BlockParam.TYPE_TEXT:
			MarqueeView tview = new MarqueeView(mContext);
			// tview.setText(BlockParam.getTypeStr(bp.Type) + " " +
			// bp.Weight);
			tview.setLayoutParams(lparam);
			BlockHM.get(bp.Link).addView(tview);
			setTextBlock(bp, tview);

			// TextView tview = new TextView(this);
			// // tview.setText(BlockParam.getTypeStr(bp.Type) + " " +
			// bp.Weight);
			// tview.setLayoutParams(lparam);
			// BlockHM.get(bp.Link).addView(tview);
			// setDateClockBlock(bp, tview);
			break;
		case BlockParam.TYPE_DATE_CLOCK:
			TextView dcview = new TextView(mContext);
			dcview.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			dcview.setLayoutParams(lparam);
			BlockHM.get(bp.Link).addView(dcview);
			setDateClockBlock(bp, dcview);
			break;
		case BlockParam.TYPE_PPT:
			ImageView pptview = new ImageView(mContext);
			pptview.setBackgroundColor(GColor.argb(bp.BGColor, bp.BGAlpha));
			pptview.setScaleType(ScaleType.FIT_XY);
			// iview.setText(BlockParam.getTypeStr(bp.Type) + " " + bp.Weight);
			pptview.setLayoutParams(lparam);
			// iview.setBackgroundColor(Color.GREEN);
			BlockHM.get(bp.Link).addView(pptview);
			setPPTBlock(bp, pptview);
			break;
		}
	}

	private void setVideoBlock(BlockParam bp, SurfaceView sv) {

		isUseVideo = true;

		GroupParam gp = DB.getVideoGroupByID(bp.GroupID);
		if (gp == null) {
			return;
		}

		List<VideoSlideList> vslList = DB.getAllVideoSlideList(gp.ID);

		if (vslList.size() == 0) {
			return;
		}

		if (!gp.isSlide) {
			VideoSlideList priority = vslList.get(0);
			vslList.clear();
			vslList.add(priority);
		}

		GHandler vhandler;
		vhandler = new VideoHolder(sv, vslList);
		HandlerList.add(vhandler);
	}

	private void setImageBlock(BlockParam bp, ImageView iv) {
		GroupParam gp = DB.getImageGroupByID(bp.GroupID);
		if (gp == null) {
			return;
		}
		List<ImageSlideList> islList = DB.getAllImageSlideList(gp.ID);
		if (islList.size() == 0) {
			return;
		}
		if (!gp.isSlide) {
			ImageSlideList priority = islList.get(0);
			islList.clear();
			islList.add(priority);
		}
		ImageHolder iholder = new ImageHolder(iv, islList);
		HandlerList.add(iholder);
	}

	private void setTextBlock(BlockParam bp, MarqueeView tv) {

		GroupParam gp = DB.getTextGroupByID(bp.GroupID);
		if (gp == null) {
			return;
		}

		List<TextSlideList> tslList = DB.getAllTextSlideList(gp.ID);

		if (tslList.size() == 0) {
			return;
		}

		if (!gp.isSlide) {
			TextSlideList priority = tslList.get(0);
			tslList.clear();
			tslList.add(priority);
		}

		TextHolder tholder = new TextHolder(tv, tslList);
		HandlerList.add(tholder);
	}

	private void setTextBlockTest(BlockParam bp, MarqueeView tv) {

		GroupParam gp = DB.getTextGroupByID(bp.GroupID);
		if (gp == null) {
			return;
		}

		List<TextSlideList> tslList = DB.getAllTextSlideList(gp.ID);

		if (tslList.size() == 0) {
			return;
		}

		// if (!gp.isSlide) {
		TextSlideList priority = tslList.get(0);
		// tslList.clear();
		// tslList.add(priority);
		// }
		tv.setText(priority.ShowText);
		tv.setTypeface(Typeface.MONOSPACE, priority.FontStyle);
		tv.setBackgroundColor(GColor.argb(priority.BGColor, priority.BGAlpha));
		tv.setTextColor(priority.FontColor);
		// tv.setText(priority.ShowText);
		tv.setTextSize(priority.FontSize);

		tv.setMarquee(true);

		// TextHolder tholder = new TextHolder(tv, tslList);
		// HandlerList.add(tholder);
	}

	private void setDateClockBlock(BlockParam bp, TextView tv) {

		DClockParam obj = DB.getDClockParamByID(bp.GroupID);

		if (obj == null) {
			return;
		}

		DateClockHolder dtholder = new DateClockHolder(tv, obj);
		HandlerList.add(dtholder);

	}

	private void setPPTBlock(BlockParam bp, ImageView iv) {
		GroupParam gp = DB.getPPTGroupByID(bp.GroupID);
		if (gp == null) {
			return;
		}

		List<PPTSlideList> pptslList = DB.getAllPPTSlideList(gp.ID);

		if (pptslList.size() == 0) {
			return;
		}
		Log.d("", "Start Size:" + pptslList.size());
		if (!gp.isSlide) {
			PPTSlideList priority = pptslList.get(0);
			pptslList.clear();
			pptslList.add(priority);
		}
		Log.d("", "End Size:" + pptslList.size());

		// PPTHolder pptholder = new PPTHolder(iv, pptslList);
		// HandlerList.add(pptholder);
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
			// GView.removeFormParent(DSLayout);
			// GView.removeFormParent(InstructionsIV);
			switch (NowStatus) {
			case STATUS_PAUSE:
				DSLayout.setVisibility(View.GONE);
				CtrlLayout.setVisibility(View.VISIBLE);
				for (GHandler holder : HandlerList) {
					if (holder instanceof GHandler) {
						holder.onPause();
					}
				}
				break;
			case STATUS_PLAYING:
				DSLayout.setVisibility(View.VISIBLE);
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
		filter.addAction(DSTVAction.ACTION_MAIN);
		filter.addAction(DSTVAction.ACTION_MAINTAIN);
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
				if (intent.getAction().equals(DSTVAction.ACTION_MAIN)) {

				} else if (intent.getAction()
						.equals(DSTVAction.ACTION_MAINTAIN)) {
					reloadNew();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

}
