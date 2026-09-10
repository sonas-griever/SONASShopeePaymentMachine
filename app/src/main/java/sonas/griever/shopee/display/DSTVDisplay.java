package sonas.griever.shopee.display;

import android.app.Presentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.util.ArrayList;
import java.util.List;

import griever.app.tools.GView;
import sonas.griever.shopee.amain.ICheckApplication;
import sonas.griever.shopee.amain.MainActivity;
import sonas.griever.shopee.amain.R;
import sonas.griever.shopee.core.GCMBoxManager;
import sonas.griever.shopee.obj.param.TicketParam;
import sonas.griever.shopee.sys.DrawablePack;
import sonas.griever.standby.dstv.DSTVBlock;
import sonas.griever.standby.dstv.DSTVHandler;
import sonas.griever.standby.dstv.DSTVLayout;
import sonas.griever.standby.dstv.DSTVTicketViewHolder;
import sonas.griever.xml.core.XMLNode;
import sonas.griever.xml.core.XMLObject;

public class DSTVDisplay extends Presentation {

    private List<DSTVHandler> HandlerList = new ArrayList<DSTVHandler>();
    private LinearLayout RootLayout;
    protected ViewGroup MainLayout;// 主Layout
    private ImageView logo_view;

    public DSTVDisplay(Context outerContext, Display display) {
        super(outerContext, display);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.subdisplay);
        MainLayout = findViewById(R.id.MainLayout);
        MainLayout.setBackgroundColor(Color.WHITE);
        RootLayout = new LinearLayout(getContext());
        RootLayout.setLayoutParams(GView.getRLParamFill());
//        MainLayout.addView(RootLayout);
        setComponent();
    }

    public void refresh() {
        destroy();
        init();
    }

    public void init() {
        RootLayout.removeAllViews();
        MainLayout.removeAllViews();
        MainLayout.addView(RootLayout);
        RelativeLayout.LayoutParams rparams = null;
        XMLObject xml_obj = GCMBoxManager.parseDSTVXML(ICheckApplication.Param_DSTVContent);
        if (xml_obj != null) {
            try {
                SparseArray<ViewGroup> sa = new SparseArray<ViewGroup>();
                for (XMLNode node : xml_obj.NodeList) {
                    if (node.Name.equals("Layout")) {
                        DSTVLayout layout = DSTVLayout.parseDSTVLayout(xml_obj, node);
                        System.out.println("Layout:" + layout.Orientation);
                        ViewGroup vg = layout.getLayout(getContext());
                        sa.put(node.StartPosition, vg);
                        if (node.ParentNode == null || node.ParentNode.Name.equals("Root")) {
                            RootLayout.addView(vg);
                        } else {
                            System.out.println("Layout:" + layout.Orientation + " " + node.ParentNode.StartPosition);
                            ViewGroup p_vg = sa.get(node.ParentNode.StartPosition);
                            p_vg.addView(vg);
                        }
                    } else if (node.Name.equals("View")) {
                        DSTVBlock b_obj = DSTVBlock.parseDSTVBlock(xml_obj, node);
                        System.out.println("View:" + b_obj.FileList.size());
                        if (node.ParentNode != null) {
                            System.out.println("View:" + b_obj.FileList.size()
                                    + " " + node.ParentNode.StartPosition);
                            DSTVHandler h = b_obj.getDSTVHandler(getContext());
                            if (h != null) {
                                ViewGroup p_vg = sa.get(node.ParentNode.StartPosition);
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
        } else {
            try {
                logo_view = new ImageView(getContext());
                rparams = GView.getRLParamFill();
                logo_view.setLayoutParams(rparams);
                Bitmap bmp = DrawablePack.getBitmapO(getContext(), "dstv_logo");
                if (bmp != null) {
                    logo_view.setImageBitmap(bmp);
                } else {
                    logo_view.setImageBitmap((MainActivity.instance).getLDrawable(R.drawable.def_hotel_logo));
                }
                logo_view.setScaleType(ScaleType.FIT_CENTER);
                MainLayout.addView(logo_view);
            } catch (Exception e) {
                e.printStackTrace();
            }
            System.out.println("init subdisplay logo");
        }
        ImageView filter_view = new ImageView(getContext());
        rparams = GView.getRLParamFill();
        filter_view.setLayoutParams(rparams);
        filter_view.setOnTouchListener(mOnTouchListener);
        MainLayout.addView(filter_view);
    }

    private void setComponent() {
        init();
    }

    private OnTouchListener mOnTouchListener = new OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            return true;
        }
    };

    public void destroy() {
        try {
            if (logo_view != null) {
                logo_view.setImageBitmap(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            for (DSTVHandler handler : HandlerList) {
                try {
                    handler.destroy();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            HandlerList.clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setTicket(TicketParam obj, boolean update) {
        setTicket(obj, update, false);
    }

    public void setTicket(TicketParam obj, boolean update, boolean replace) {
        try {
            for (DSTVHandler handler : HandlerList) {
                try {
                    if (handler instanceof DSTVTicketViewHolder) {
                        DSTVTicketViewHolder o = (DSTVTicketViewHolder) handler;
                        if (replace) {
                            o.updateTicket(obj, true);
                        } else {
                            if (update) {
                                o.updateTicket(obj, false);
                            } else {
                                o.callTicket(obj);
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
