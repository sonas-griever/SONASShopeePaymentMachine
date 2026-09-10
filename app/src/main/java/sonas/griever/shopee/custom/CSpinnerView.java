package sonas.griever.shopee.custom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.dialog.DefaultDialog01;
import sonas.griever.shopee.sys.GSet;

@SuppressLint("AppCompatCustomView")
public class CSpinnerView extends TextView {

    public static final int TYPE_STRING_ARRAY = 0;
    public static final int TYPE_OBJECT_ARRAY = 1;

    private int position;
    private int Type;
    private String[] dataArray;
    private Object[] objDataArray;
    private OnItemChangeListener listener;
    private float TextSize = 12;
    private int TextGravity = Gravity.LEFT;
    private int TextColor;
    private int defPosition;
    private ObjectArrayListener objListener;

    public void setObjectArrayListener(ObjectArrayListener l) {
        objListener = l;
    }


    public static interface ObjectArrayListener {
        String onGetName(Object o);

        String onListName(Object o);
    }

    public String getObjName(Object o) {
        if (objListener != null) {
            return objListener.onGetName(o);
        }
        return null;
    }

    public String getObjListName(Object o) {
        if (objListener != null) {
            return objListener.onListName(o);
        }
        return null;
    }


    public CSpinnerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CSpinnerView(Context context) {
        super(context);
        init();

        // setGravity(Gravity.CENTER_VERTICAL);
        // mImageView = new TextView(context);
        // LinearLayout.LayoutParams lparams = GView.getLLParam();
        // mImageView.setLayoutParams(lparams);
        // addView(mImageView);
        // mTextView = new TextView(context);
        // addView(mTextView);
        // resetDrawable();
    }

    private void init() {
        setFixTextSize(5);
        // getContext().getResources().getColor(R.color.dark_blue)
        setCTextColor(Color.BLACK);
        setOnClickListener(onClickListener);
    }

    public void setDefPosition(int p) {
        defPosition = p;
    }

    public void setCTextColor(int color) {
        TextColor = color;
        setTextColor(TextColor);
    }

    public void setFixTextSize(int fix) {
        TextSize = GSet.TextSize + GSet.getMargin(fix);
        setTextSize(TextSize);
    }

    public void setCTGravity(int gravity) {
        TextGravity = gravity;
        setGravity(TextGravity);
    }

    @Override
    public void setTextSize(float textSize) {
        super.setTextSize(textSize);
        TextSize = textSize;
    }

    public void setOnItemChangeListener(OnItemChangeListener listener) {
        this.listener = listener;
    }

    public void setData(String[] data_array) {
        Type = TYPE_STRING_ARRAY;
        dataArray = data_array;
        setText(dataArray[0]);
        position = 0;
    }

    public void setObjData(Object[] data_array) {
        Type = TYPE_OBJECT_ARRAY;
        objDataArray = data_array;
        setText(getObjName(objDataArray[0]));
        position = 0;
    }

    public int getSize() {
        switch (Type) {
            case TYPE_OBJECT_ARRAY:
                if (objDataArray == null) {
                    return 0;
                }
                return objDataArray.length;
            default:
                break;
        }
        if (dataArray == null) {
            return 0;
        }
        return dataArray.length;
    }

    public int getSelectedItemPosition() {
        return position;
    }

    public void setSelection(int position) {
        try {
            if (this.position != position) {
                int old_p = this.position;
                this.position = position;
                if (listener != null) {
                    listener.onItemSelected(this, this.position, old_p);
                }
            }

            switch (Type) {
                case TYPE_OBJECT_ARRAY:
                    setText(getObjName(objDataArray[position]));
                    break;
                default:
                    setText(dataArray[position]);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (listDialog != null) {
            listDialog.dismiss();
        }
    }

    private DefaultDialog01 listDialog;

    private int DialogWidth;
    private int DialogTextGravity = Gravity.CENTER;

    public void setDialogWidth(int width) {
        DialogWidth = width;
    }

    public void setDialogTextGravity(int g) {
        DialogTextGravity = g;
    }

    private void showList() {

        if (listDialog != null) {
            return;
        }

        LinearLayout.LayoutParams lparams;
        int margin = GSet.getMargin(30);
        int margin2 = GSet.getMargin(20);
        listDialog = new DefaultDialog01(getContext());
        if (DialogWidth != 0)
            listDialog.setDialogWidth(DialogWidth);

        listDialog.setOnDismissListener(new OnDismissListener() {

            @Override
            public void onDismiss(DialogInterface dialog) {
                listDialog = null;
            }
        });

        OnItemClickListener itemClickListener = new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adp, View v, int p, long arg3) {
                if (p != position) {
                    int old_p = position;
                    position = p;
                    if (listener != null) {
                        listener.onItemSelected(CSpinnerView.this, p, old_p);
                    }
                    // (ListView)
                    ((DataAdapter) ((ListView) adp).getAdapter())
                            .notifyDataSetChanged();
                    switch (Type) {
                        case TYPE_OBJECT_ARRAY:
                            setText(getObjName(objDataArray[position]));
                            break;
                        default:
                            setText(dataArray[position]);
                            break;
                    }
                }
                listDialog.dismiss();
            }
        };

        ListView lv = new ListView(getContext());
        lparams = GView.getLLParam();
        lparams.width = -1;
        lparams.height = -1;
        lparams.setMargins(margin2, margin, margin2, margin);
        lv.setLayoutParams(lparams);
        lv.setCacheColorHint(Color.TRANSPARENT);
        lv.setSelector(R.drawable.spn_color_yellow);
        lv.setOnItemClickListener(itemClickListener);
        listDialog.MainLayout.addView(lv);

        String[] str_array = null;
        switch (Type) {
            case TYPE_OBJECT_ARRAY:
                str_array = new String[objDataArray.length];
                for (int i = 0; i < str_array.length; i++) {
                    str_array[i] = getObjListName(objDataArray[i]);
                }
                break;
            default:
                str_array = dataArray;
                break;
        }
        DataAdapter adapter = new DataAdapter(getContext(), str_array);
        lv.setAdapter(adapter);

        if (defPosition > 0 && position == 0) {
            lv.setSelection(defPosition);
        } else {
            lv.setSelection(position);
        }

        if (str_array.length > 7) {
            listDialog.setDialogHeight(500);
        }

        listDialog.show();
    }

    class DataAdapter extends BaseAdapter {

        private String[] CrmKeys;
        private LayoutInflater mInflater;

        public DataAdapter(Context ctxt, String[] crmKeys) {
            CrmKeys = crmKeys;
            mInflater = LayoutInflater.from(ctxt);
        }

        public void setList(String[] crmKeys) {
            CrmKeys = crmKeys;
        }

        @Override
        public int getCount() {
            return CrmKeys.length;
        }

        @Override
        public Object getItem(int position) {
            return CrmKeys[position];
        }

        public String getKey(int position) {
            return CrmKeys[position];
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        public String getSelectedItem() {
            String obj = null;
            try {
                obj = CrmKeys[position];
            } catch (Exception e) {
            }
            return obj;
        }

        private void resetTextView(View view, TextView tv) {
            int margin = GSet.getMargin(2);
            // TextView tv = (TextView) view.findViewById(resId);
            // tv.setTextSize(GSet.TextSize + GSet.getMargin(5));
            tv.setTextSize(TextSize);
            tv.setTextColor(TextColor);
            // tv.setGravity(TextGravity);

            tv.setGravity(DialogTextGravity);
            LinearLayout.LayoutParams lparams = (LinearLayout.LayoutParams) tv
                    .getLayoutParams();
            lparams.setMargins(margin, 0, margin, 0);
        }

        private LinearLayout getRowLayout() {
            View view = mInflater.inflate(R.layout.textview, null);
            LinearLayout row_layout = (LinearLayout) view;
            int margin = GSet.getMargin(8);
            row_layout.setPadding(0, margin, 0, margin);
            TextView tv = (TextView) row_layout.findViewById(R.id.tv);
            resetTextView(row_layout, tv);
            tv.setTextColor(Color.BLACK);
            // view.setBackgroundColor(Color.TRANSPARENT);
            return row_layout;
        }

        @Override
        public View getView(int p, View convertView, ViewGroup parent) {
            ViewHolder vHolder;
            if (convertView == null) {
                convertView = getRowLayout();
                vHolder = new ViewHolder();
                vHolder.Name_TV = getRawTextView(convertView, R.id.tv);
                convertView.setTag(vHolder);
            } else {
                vHolder = (ViewHolder) convertView.getTag();
            }

            String obj = CrmKeys[p];
            // vHolder.Name_TV.setSelected(p == position);
            vHolder.Name_TV.setBackgroundColor(p == position ? Color.YELLOW
                    : Color.TRANSPARENT);
            vHolder.Name_TV.setText(obj);
            return convertView;
        }

        private TextView getRawTextView(View v, int resId) {
            return (TextView) v.findViewById(resId);
        }

        class ViewHolder {
            TextView Name_TV;
        }
    }

    public OnClickListener onClickListener = new OnClickListener() {

        @Override
        public void onClick(View v) {
            if (isEnabled())
                showList();
        }
    };

    public interface OnItemChangeListener {
        void onItemSelected(CSpinnerView view, int p, int old_p);
    }
}
