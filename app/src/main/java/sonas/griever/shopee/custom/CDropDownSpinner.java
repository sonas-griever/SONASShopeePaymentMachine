package sonas.griever.shopee.custom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.widget.PopupMenu;
import android.widget.PopupMenu.OnMenuItemClickListener;
import android.widget.TextView;

import java.util.HashMap;

@SuppressLint("AppCompatCustomView")
public class CDropDownSpinner extends TextView {

	private String NowItem;
	private PopupMenu itemPopMenu;
	private HashMap<MenuItem, String> ItemsHM;

	public CDropDownSpinner(Context context) {
		super(context);
		setGravity(Gravity.CENTER);
		ItemsHM = new HashMap<MenuItem, String>();
		itemPopMenu = new PopupMenu(context, this);
		itemPopMenu.setOnMenuItemClickListener(onMenuItemClickListener);
	}

	public String getSelectedItem() {
		return NowItem;
	}

	public void clearItems() {
		itemPopMenu.getMenu().clear();
		ItemsHM.clear();
		NowItem = null;
		resetText();
	}

	private void resetText() {
		setText(NowItem);
	}

	public void addMenuItem(String obj) {
		if (NowItem == null) {
			NowItem = obj;
			resetText();
		}
		ItemsHM.put(itemPopMenu.getMenu().add(obj), obj);
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			itemPopMenu.show();
		}
		return super.onTouchEvent(event);
	}

	private OnMenuItemClickListener onMenuItemClickListener = new OnMenuItemClickListener() {
		@Override
		public boolean onMenuItemClick(MenuItem item) {
			String b = (String) ItemsHM.get(item);
			if (b == NowItem) {
				return false;
			}
			NowItem = b;
			resetText();
			return false;
		}
	};

}
