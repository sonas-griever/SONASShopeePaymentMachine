package sonas.griever.standby.dstv;

import android.view.View;

public interface DSTVHandler {

	public void destroy();

	public void onStart();

	public void onPause();

	public View getView();
}
