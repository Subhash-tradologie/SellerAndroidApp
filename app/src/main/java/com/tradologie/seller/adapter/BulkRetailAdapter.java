package com.tradologie.supplier.adapter;

import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.interfaces.ItemClickListener;
import com.tradologie.supplier.other.BulkRetail_Model;

import java.util.ArrayList;

/**
 * Created by android on 20/04/18.
 */

public class BulkRetailAdapter extends RecyclerView.Adapter<BulkRetailAdapter.ViewHolder> {
    ArrayList<BulkRetail_Model> bulkRetailList;
    Context mContext;
    UpdateBulkDetail updateBulkDetail;

    public BulkRetailAdapter(Context context, ArrayList<BulkRetail_Model> bulkRetailList) {
        this.mContext = context;
        this.bulkRetailList = bulkRetailList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.custom_row_bulk_retail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        /*holder.groupName.setText(groupList.get(position).getGroupName());
        holder.checkbox.setChecked(groupList.get(position).isChecked());

        holder.checkbox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton view, boolean isChecked) {
                groupList.get(holder.getAdapterPosition()).setChecked(view.isChecked());
            }
        });*/

        BulkRetail_Model item = bulkRetailList.get(position);
        holder.txtSno.setText(String.valueOf(position + 1));
        holder.txtGroup.setText(item.getGroupName());
        holder.txtRetailMin.setText(item.getRetailMinQty());
        holder.txtRetailMax.setText(item.getRetailMaxQty());
        holder.txtBulkMin.setText(item.getBulkMinQty());
        holder.txtBulkMax.setText(item.getBulkMaxQty());
        holder.editPriority.setText(item.getPriority());

        String isActive = item.getIsActive();
        if (isActive.equalsIgnoreCase("1")) {
            holder.imgIsActive.setImageResource(R.drawable.icon_active);
        } else {
            holder.imgIsActive.setImageResource(R.drawable.icon_deactive);
        }

        String bidding = item.getBidding();
        if (bidding.equalsIgnoreCase("1")) {
            holder.imgBidding.setImageResource(R.drawable.icon_active);
        } else {
            holder.imgBidding.setImageResource(R.drawable.icon_deactive);
        }


        if (position % 2 == 0) {
            holder.root.setBackgroundColor(ContextCompat.getColor(mContext, R.color.mdtp_circle_color));
        } else {
            holder.root.setBackgroundColor(ContextCompat.getColor(mContext, R.color.white));
        }
    }

    @Override
    public int getItemCount() {
        return bulkRetailList.size();
    }

    public void setOnEditListener(UpdateBulkDetail updateBulkRetail) {
        this.updateBulkDetail = updateBulkRetail;
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private LinearLayout root;
        private TextView txtSno;
        private TextView txtGroup;
        private TextView txtRetailMin;
        private TextView txtRetailMax;
        private TextView txtBulkMin;
        private TextView txtBulkMax;
        private EditText editPriority;
        private ImageView imgBidding;
        private ImageView imgIsActive;
        private ImageView imgEdit;

        public ViewHolder(View itemView) {
            super(itemView);

            root = itemView.findViewById(R.id.root);

            txtSno = itemView.findViewById(R.id.txtSno);
            txtGroup = itemView.findViewById(R.id.txtGroup);
            txtRetailMin = itemView.findViewById(R.id.txtRetailMin);
            txtRetailMax = itemView.findViewById(R.id.txtRetailMax);
            txtBulkMin = itemView.findViewById(R.id.txtBulkMin);
            txtBulkMax = itemView.findViewById(R.id.txtBulkMax);
            editPriority = itemView.findViewById(R.id.editPriority);
            imgBidding = itemView.findViewById(R.id.imgBidding);
            imgIsActive = itemView.findViewById(R.id.imgIsActive);
            imgEdit = itemView.findViewById(R.id.imgEdit);
            imgEdit.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (updateBulkDetail != null) {
                updateBulkDetail.updateBulk(getAdapterPosition());
            }
        }
    }

    public void setClickListener(ItemClickListener itemClickListener) {
        // this.clickListener = itemClickListener;
    }

    public interface UpdateBulkDetail {
        void updateBulk(int index);
    }
}
