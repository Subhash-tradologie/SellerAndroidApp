package com.tradologie.supplier.adapter;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.interfaces.ItemClickListener;
import com.tradologie.supplier.other.AccountData;

import java.util.ArrayList;

/**
 * Created by designer3 on 7/31/2017.
 */

public class STrado_AccountRecycler extends RecyclerView.Adapter<STrado_AccountRecycler.ViewHolder> {

    Context mContext;
    ArrayList<AccountData> accountList;
    private ItemClickListener clickListener;

    public STrado_AccountRecycler(Context context, ArrayList<AccountData> accountList) {
        this.mContext = context;
        this.accountList = accountList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.strado_customrowaccount, parent, false);
        ViewHolder pvh = new ViewHolder(view);
        return pvh;
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, final int position) {
        AccountData currentInfo = accountList.get(position);
        holder.txtVenderName.setText(currentInfo.getUserID());
        holder.rdoCheck.setChecked(accountList.get(position).isSelected());
        holder.rdoCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clickListener != null) clickListener.onClick(v, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return accountList.size();
    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.clickListener = itemClickListener;
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView txtVenderName;
        public RadioButton rdoCheck;

        public ViewHolder(View itemView) {
            super(itemView);
            txtVenderName = (TextView) itemView.findViewById(R.id.txtVenderName);
            rdoCheck = (RadioButton) itemView.findViewById(R.id.rdoCheck);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (clickListener != null) clickListener.onClick(v, getAdapterPosition());
        }
    }
}
