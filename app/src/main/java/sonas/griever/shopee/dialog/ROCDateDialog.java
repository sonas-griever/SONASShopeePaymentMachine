package sonas.griever.shopee.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;

import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.sys.GSet;

public class ROCDateDialog extends AlertDialog {

	public LinearLayout MainLayout;
	private DialogClickListener Listener;
	private int DWidth = 444;
	private int DHeight = -2;

	public ROCDateDialog(Context context) {
		super(context, R.style.CustomDialog);
		MainLayout = new LinearLayout(context);
		MainLayout.setOrientation(LinearLayout.VERTICAL);
		MainLayout.setBackgroundResource(R.drawable.default_dialog_bg);
	}

	protected ROCDateDialog(Context context, int theme) {
		super(context, theme);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().clearFlags(
				WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
						| WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
		setContentView(MainLayout);
		setComponent();
		WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
		lp.copyFrom(getWindow().getAttributes());
		lp.width = GSet.getMargin(DWidth);
		if (DHeight > 0) {
			lp.height = GSet.getMargin(DHeight);
		}
		getWindow().setAttributes(lp);
	}

	public void setDialogSize(int w, int h) {
		DWidth = w;
		DHeight = h;
	}

	public void setDialogWidth(int w) {
		DWidth = w;
	}

	public void setDialogHeight(int h) {
		DHeight = h;
	}

	protected void setComponent() {

	}

	public void setDialogClickListener(DialogClickListener listener) {
		Listener = listener;
	}

	public View.OnClickListener BtnClickListener = new View.OnClickListener() {

		@Override
		public void onClick(View v) {

			if (Listener != null) {
				Listener.onClick(ROCDateDialog.this, v);
			}

		}
	};

	public interface DialogClickListener {
		public void onClick(Dialog dialog, View v);
	}

}
