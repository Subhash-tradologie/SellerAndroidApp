package com.tradologie.supplier.adapter;

import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.SellingLocationModel;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * Created by android on 18/04/18.
 */

public class SellingLocationAdapter extends RecyclerView.Adapter<SellingLocationAdapter.ViewHolder> {
    Context mContext;
    ArrayList<SellingLocationModel> sellingList;

    SellingUpdate sellingUpdate;

    public SellingLocationAdapter(Context context, ArrayList<SellingLocationModel> sellingList) {
        this.mContext = context;
        this.sellingList = sellingList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_selling_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        SellingLocationModel item = sellingList.get(position);
        holder.SNO.setText(String.valueOf(position + 1));
        holder.cityName.setText(item.getCityName());
        holder.stateName.setText(item.getStateName());
        String active = item.getIsActive();
        if (active.equalsIgnoreCase("1")) {
            holder.imgstatus.setImageResource(R.drawable.icon_active);
        } else {
            holder.imgstatus.setImageResource(R.drawable.icon_deactive);
        }

        if(position%2==0){
            holder.layoutRoot.setBackgroundColor(ContextCompat.getColor(mContext,R.color.mdtp_circle_color));
        }else{
            holder.layoutRoot.setBackgroundColor(ContextCompat.getColor(mContext,R.color.white));
        }
    }

    @Override
    public int getItemCount() {
        return sellingList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private LinearLayout layoutRoot;
        private TextView SNO;
        private TextView stateName;
        private TextView cityName;
        private ImageView imgstatus;
        private ImageView imgPopup;

        public ViewHolder(View itemView) {
            super(itemView);
            layoutRoot = itemView.findViewById(R.id.layoutRoot);
            SNO = itemView.findViewById(R.id.SNO);
            stateName = itemView.findViewById(R.id.stateName);
            cityName = itemView.findViewById(R.id.cityName);
            imgstatus = itemView.findViewById(R.id.imgStatus);
            imgPopup = itemView.findViewById(R.id.imgPopup);
            imgPopup.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == imgPopup.getId()) {
                showPopupWindow(v, getAdapterPosition());
            }
        }
    }

    void showPopupWindow(View view, final int adapterPosition) {
        PopupMenu popup = new PopupMenu(mContext, view);
        try {
            Field[] fields = popup.getClass().getDeclaredFields();
            for (Field field : fields) {
                if ("mPopup".equals(field.getName())) {
                    field.setAccessible(true);
                    Object menuPopupHelper = field.get(popup);
                    Class<?> classPopupHelper = Class.forName(menuPopupHelper.getClass().getName());
                    Method setForceIcons = classPopupHelper.getMethod("setForceShowIcon", boolean.class);
                    setForceIcons.invoke(menuPopupHelper, true);
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        popup.getMenuInflater().inflate(R.menu.popup, popup.getMenu());
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {

            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.menuEdit) {
                    sellingUpdate.onMenuItemEdit(adapterPosition);
                } else if (item.getItemId() == R.id.menuDelete) {
                    sellingUpdate.onMenuItemdelete(adapterPosition);
                }

                return true;
            }
        });
        popup.show();
    }


    public void setonMenuClick(SellingUpdate update) {
        this.sellingUpdate = update;
    }

    public interface SellingUpdate {
        void onMenuItemdelete(int pos);

        void onMenuItemEdit(int pos);
    }

}
