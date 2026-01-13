package com.tradologie.supplier.adapter;

import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.pojo.MembershipDetail;

import java.util.ArrayList;

/**
 * Created by android on 23/04/18.
 */

public class MembershipType_Adapter extends RecyclerView.Adapter<MembershipType_Adapter.ViewHolder> {

    Context mContext;
    ArrayList<MembershipDetail> memberList;

    public MembershipType_Adapter(Context context, ArrayList<MembershipDetail> memberList) {
        this.mContext = context;
        this.memberList = memberList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_membership_type, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        MembershipDetail item = memberList.get(position);
        holder.plan.setText(item.getMembershipPlan());
        holder.membershipFee.setText(String.format("%.2f",item.getMembershipAmount()));
        holder.participationFee.setText(item.getParticipationFeeINR());
        holder.freeParticipation.setText(item.getFreeAuctions());
        holder.emailMarketing.setText(item.getBuyersEmailMarketing());
        holder.commission.setText(item.getGrossTransactionValueCommission());
        holder.eBrochure.setText(item.getEBrochure());
        holder.microsite.setText(item.getMicrosite());
        holder.advertisment.setText(item.getAdvertisement());

        if(position%2==0){
            holder.layoutRoot.setBackgroundColor(ContextCompat.getColor(mContext,R.color.mdtp_circle_color));
        }else{
            holder.layoutRoot.setBackgroundColor(ContextCompat.getColor(mContext,R.color.white));
        }

    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private LinearLayout layoutRoot;
        private TextView plan;
        private TextView membershipFee;
        private TextView participationFee;
        private TextView freeParticipation;
        private TextView emailMarketing;
        private TextView commission;
        private TextView eBrochure;
        private TextView microsite;
        private TextView advertisment;


        public ViewHolder(View itemView) {
            super(itemView);

            layoutRoot = itemView.findViewById(R.id.layoutRoot);
            plan = itemView.findViewById(R.id.plan);
            membershipFee = itemView.findViewById(R.id.membershipFee);
            participationFee = itemView.findViewById(R.id.participationFee);
            freeParticipation = itemView.findViewById(R.id.freeParticipation);
            emailMarketing = itemView.findViewById(R.id.emailMarketing);
            commission = itemView.findViewById(R.id.commission);
            eBrochure = itemView.findViewById(R.id.eBrochure);
            microsite = itemView.findViewById(R.id.microsite);
            advertisment = itemView.findViewById(R.id.advertisment);
        }
    }
}
