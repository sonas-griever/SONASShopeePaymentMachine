package sonas.griever.shopee.core;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.EditText;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.CkeyBoardService.CkeyBoardBinder;
import sonas.griever.shopee.custom.CKeyBoard;
import sonas.griever.shopee.custom.CKeyBoard.KeyPad;
import sonas.griever.shopee.custom.CKeyBoard.OnKeyBoardTouchListener;
import sonas.griever.shopee.sys.GSet;

public class CkeyBoardManager {

    private static CkeyBoardManager instance;

    public static CkeyBoardManager instance() {
        return instance;
    }

    public static boolean isReady() {
        return instance != null;
    }

    public static CkeyBoardManager create(Context context) {
        if (instance == null) {
            instance = new CkeyBoardManager(context);
            instance.onCreate();
        }
        return instance;
    }

    public static CkeyBoardManager reCreate(Context context) {
        destroy();
        instance = new CkeyBoardManager(context);
        instance.onCreate();
        return instance;
    }

    public static void destroy() {
        if (instance != null) {
            instance.release();
            instance = null;
        }
    }

    private Intent srvIntent = null;
    private CkeyBoardService portSrv = null;
    private CkeyBoardConnection connection = null;

    private Context mContext;
    private CKeyBoard mCKeyBoard;
    private EditText mEditText;

    private WindowManager wm;
    private LayoutParams wmParams = new LayoutParams();

    public CkeyBoardManager(Context ctxt) {
        mContext = ctxt;
        init(mContext);
    }

    public void setContext(Context context) {
        mContext = context;
        init(mContext);
    }

    @SuppressLint("WrongConstant")
    public void init(Context ctxt) {
        wm = (WindowManager) ctxt.getSystemService(Context.WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {// 8.0
            wmParams.type = LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else if (Build.VERSION.SDK_INT > 23) {// 7.1
            wmParams.type = LayoutParams.TYPE_PHONE;
        } else if (Build.VERSION.SDK_INT > 19) {
            wmParams.type = LayoutParams.TYPE_TOAST;
        } else {
            wmParams.type = 2003;
//            wmParams.type = LayoutParams.TYPE_SYSTEM_ALERT;
        }
        wmParams.format = PixelFormat.RGBA_8888;
        wmParams.flags = LayoutParams.FLAG_NOT_TOUCH_MODAL
                | LayoutParams.FLAG_NOT_FOCUSABLE;
        wmParams.gravity = Gravity.START | Gravity.TOP;
        wmParams.width = -1;
        wmParams.height = -2;
        wmParams.windowAnimations = android.R.style.Animation_Dialog;
    }

    public void sendSessionChangeMessage(String message, String action) {
        // System.out.println("sendSessionChangeMessage");
        // NotificationManager nm = (NotificationManager) mContext
        // .getSystemService(Context.NOTIFICATION_SERVICE);
        // Intent intent = new Intent(mContext, MainActivity.class);
        // PendingIntent pi = PendingIntent.getActivity(mContext, 0, intent, 0);
        // Notification notification = new Notification(R.drawable.ic_launcher,
        // "Sip Notify!", System.currentTimeMillis());
        // notification.flags = Notification.FLAG_AUTO_CANCEL;
        // notification.setLatestEventInfo(mContext, "Sip Notify", message, pi);
        // nm.notify(1, notification);
        //
        // Intent broadIntent = new Intent(action);
        // broadIntent.putExtra("description", message);
        // mContext.sendBroadcast(broadIntent);
    }

    public void onCreate() {
        if (mCKeyBoard == null) {
            mCKeyBoard = new CKeyBoard(mContext);
            mCKeyBoard.setOnKeyBoardTouchListener(mListener);
            mCKeyBoard.setLayoutParams(wmParams);
            srvIntent = new Intent(mContext, CkeyBoardService.class);
            connection = new CkeyBoardConnection();
            mContext.bindService(srvIntent, connection,
                    Context.BIND_AUTO_CREATE);
        }
    }

    public void release() {
        if (mCKeyBoard != null) {
            mContext.unbindService(connection);
            connection = null;
            mCKeyBoard = null;
        }
    }

    public CKeyBoard getCKeyBoard() {
        return mCKeyBoard;
    }

    class CkeyBoardConnection implements ServiceConnection {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            CkeyBoardBinder binder = (CkeyBoardBinder) service;
            portSrv = binder.getService();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            portSrv = null;
        }
    }

    public void setEditText(EditText et, int type) {
        mEditText = et;
        mCKeyBoard.setInputType(type);
        mCKeyBoard.reset();
        showKeyBoard();
    }

    public void removeEditText() {
        mEditText = null;
        hideKeyBoard();
    }

    public void showKeyBoard() {
        if (mCKeyBoard.getParent() == null) {
            wm.addView(mCKeyBoard, mCKeyBoard.getLayoutParams());
        }
        if (mEditText != null) {
            int x = GSet.ScreenHeight;
            int y = GSet.ScreenWidth;

            int fix_y = 0;
            try {
                Object obj = mEditText.getTag(R.string.pref_fix_location);
                if (obj != null) {
                    fix_y = (Integer) obj;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            boolean is_right_layout = false;
            try {
                Object obj = mEditText.getTag(R.string.pref_is_right_layout);
                if (obj != null) {
                    is_right_layout = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            mCKeyBoard.setRightLayout(is_right_layout);
            if (is_right_layout) {
                wmParams.width = -2;
            } else {
                wmParams.width = -1;
            }
            try {
                x = GView.getRelativeLeft(mEditText);
                y = GView.getRelativeTop(mEditText);
                x += mEditText.getWidth();
                y += mEditText.getHeight() + GSet.getMargin(80) + fix_y;
                System.out.println("showKeyBoard Y:"
                        + getRelativeTop(mEditText) + " , " + y + "," + fix_y);
            } catch (Exception e) {
            }

            if (is_right_layout) {

                int w = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenWidth : GSet.ScreenHeight;
                int h = GSet.ScreenWidth > GSet.ScreenHeight ? GSet.ScreenHeight : GSet.ScreenWidth;

                x = w / 2;
                y = 150 + (h - 150 - mCKeyBoard.getCustomHeight()) / 2;
                System.out.println("showKeyBoard right layout "
                        + x + "," + y + " h:" + mCKeyBoard.getHeight());
            }

            wmParams.x = x;
            wmParams.y = y;
            // wm.updateViewLayout(mCKeyBoard, wmParams);
        }
        wm.updateViewLayout(mCKeyBoard, wmParams);
    }

    public static int getRelativeTop(View myView) {
        int y = 0;
        View parent = (View) myView.getParent();
        while (parent != myView.getRootView()) {
            y += myView.getTop();
            parent = (View) parent.getParent();
            if (parent == null) {
                break;
            }
            System.out.println(parent.getClass().getName());
        }
        return y;
    }

    public void hideKeyBoard() {
        if (mCKeyBoard.getParent() != null) {
            wm.removeView(mCKeyBoard);
        }
    }

    public boolean isKeyBoardShow() {
        return mCKeyBoard.getParent() != null;
    }

    private OnKeyBoardTouchListener mListener = new OnKeyBoardTouchListener() {

        @Override
        public void OnKeyBoardTouch(KeyPad event) {
            try {
                switch (event.EventCode) {
                    case CKeyBoard.EVENT_BACK:
                        if (mEditText != null) {
                            String str = mEditText.getText().toString();
                            if (str.length() > 0) {
                                mEditText
                                        .setText(str.substring(0, str.length() - 1));
                            }

                            // System.out.println(mEditText.getSelectionStart() +
                            // ","
                            // + mEditText.getSelectionEnd());

                            // Spannable ss = (Spannable) mEditText.getText();
                            // mEditText.setText(text);

                            // CharSequence text = mEditText.getText();
                            // if (text instanceof Spannable) {
                            // Spannable spanText = (Spannable) text;
                            // Selection.setSelection(spanText, text.length());
                            // }

                        }
                        break;
                    case CKeyBoard.EVENT_ESC:
                        removeEditText();
                        break;
                    case CKeyBoard.EVENT_CAPS_LOCK:

                        break;
                    case CKeyBoard.EVENT_CHANGE:

                        break;
                    case CKeyBoard.EVENT_SPACE:
                        if (mEditText != null)
                            mEditText.append(" ");
                        break;
                    case CKeyBoard.EVENT_SHOW_KEYBOARD:
                        showKeyBoard();
                        break;
                    case CKeyBoard.EVENT_HIDE_KEYBOARD:
                        hideKeyBoard();
                        break;
                    default:
                        if (mEditText != null) {
                            mEditText.append(event.Text);
                            // System.out.println(mEditText.getSelectionStart() +
                            // ","
                            // + mEditText.getSelectionEnd());
                        }
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

}
