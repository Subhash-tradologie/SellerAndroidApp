package com.tradologie.supplier.adapter;

import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.AuthorizationModel;

import java.util.ArrayList;

/**
 * Created by android on 11/05/18.
 */

public class AuthorizationAdapter extends RecyclerView.Adapter<AuthorizationAdapter.ViewHolder> {

    ArrayList<AuthorizationModel> authorizationList;
    Context mContext;
    UpdateAuthorizationDetail updateAuthorizationDetail;


    public AuthorizationAdapter(Context context, ArrayList<AuthorizationModel> authorizationList) {
        this.authorizationList = authorizationList;
        this.mContext = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.custom_row_authorization, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        AuthorizationModel item = authorizationList.get(position);

        holder.txtSno.setText(String.valueOf(position+1));
        holder.txtAuthorizationName.setText(item.getAuthorizePersonName());
        holder.txtDesignation.setText(item.getDesignation());
        holder.txtMobileNo.setText(item.getMobileNo());
        holder.txtEmailId.setText(item.getEmailID());

        String isActive = item.getIsActive();

        if (isActive.equalsIgnoreCase("1")) {
            holder.imgIsActive.setImageResource(R.drawable.icon_active);
        } else {
            holder.imgIsActive.setImageResource(R.drawable.icon_deactive);
        }

        if (position % 2 == 0) {
            holder.root.setBackgroundColor(ContextCompat.getColor(mContext, R.color.mdtp_circle_color));
        } else {
            holder.root.setBackgroundColor(ContextCompat.getColor(mContext, R.color.white));
        }
    }

    @Override
    public int getItemCount() {
        return authorizationList.size();
    }

    public void setOnEditListener(UpdateAuthorizationDetail authorizationDetail) {
        this.updateAuthorizationDetail = authorizationDetail;
    }


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private LinearLayout root;
        private TextView txtSno;
        private TextView txtAuthorizationName;
        private TextView txtDesignation;
        private TextView txtMobileNo;
        private TextView txtEmailId;

        private ImageView imgIsActive;
        private ImageView imgEdit;

        public ViewHolder(View itemView) {
            super(itemView);

            root = itemView.findViewById(R.id.root);

            txtSno = itemView.findViewById(R.id.txtSno);
            txtAuthorizationName = itemView.findViewById(R.id.txtAuthorizationName);
            txtDesignation = itemView.findViewById(R.id.txtDesignation);
            txtMobileNo = itemView.findViewById(R.id.txtMobileNo);
            txtEmailId = itemView.findViewById(R.id.txtEmailId);
            imgIsActive = itemView.findViewById(R.id.imgIsActive);
            imgEdit = itemView.findViewById(R.id.imgEdit);
            imgEdit.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (updateAuthorizationDetail != null) {
                updateAuthorizationDetail.updateAuthorization(getAdapterPosition());
            }
        }
    }

    public interface UpdateAuthorizationDetail {
        void updateAuthorization(int index);
    }
}
