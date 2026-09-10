package sonas.griever.shopee.fm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import sonas.griever.shopee.sys.SysParam;

public class FlowFragment extends UIFragment {

    public boolean IsGONext;// 用來判斷切頁是否執行checkNoGONext()

    public FlowFragment() {
        super();
    }

    @SuppressLint("ValidFragment")
    public FlowFragment(Context context) {
        super(context);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    public boolean isRemoving;

    @Override
    public void ExecuteOnPauseAction(boolean is_removing) {
        super.ExecuteOnPauseAction(is_removing);
        isRemoving = is_removing;
        if (is_removing || isRemoving()) {
            checkNoGONext();
        }
    }

    @Override
    public void ExecutePreOnPauseAction(boolean is_removing) {
        super.ExecutePreOnPauseAction(is_removing);
        if (checkIsGoNext) {
            if (isKeepData) {
                setGoNext();
            }
        }
    }

    /* */
    public void setGoNext() {
        IsGONext = true;
    }

    // 不往下流程時檢查
    public void checkNoGONext() {
        if (!IsGONext) {
        }
    }
    public void removePreEvent() {
        if (ExtraParamHM.containsKey(SysParam.PreEventAction)) {
            int event = getExParam(SysParam.PreEventAction, Integer.class);
            switch (EventAction) {
                case SysParam.EVENT_ACTION_CI_SCAN_COUPON:
                case SysParam.EVENT_ACTION_CI_SCAN_ONE_COUPON:
                case SysParam.EVENT_ACTION_PROTEL_NOT_ASSIGN_ROOM_QUERY_AVAILABLE:
                case SysParam.EVENT_ACTION_ROOM_CARD_DEPOSIT_PAYMENT:
                    ExtraParamHM.remove(SysParam.PreEventAction);
                    EventAction = event;
                    break;
            }
        }
    }

}
