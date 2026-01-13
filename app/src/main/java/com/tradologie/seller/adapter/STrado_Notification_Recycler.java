package com.tradologie.supplier.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.STrado_AuctionAcceptance;
import com.tradologie.supplier.activity.STrado_AuctionLive;
import com.tradologie.supplier.activity.STrado_Counter_Offer;
import com.tradologie.supplier.activity.STrado_Dashboard;
import com.tradologie.supplier.activity.STrado_Payment;
import com.tradologie.supplier.other.STrado_NotificationDataSet;
import com.tradologie.supplier.timer.CountdownView;

import java.util.List;


public class STrado_Notification_Recycler extends RecyclerView.Adapter<STrado_Notification_Recycler.ViewHolder> {

    List<STrado_NotificationDataSet> notificationList;
    private Context mContext;
    private String fontPath;
    //long starttime = 1493813100000L;
    boolean oneTimeReload = true;

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        private TextView txtNegotiationCode;
        TextView txtNegotiationStatus;
        private CountdownView mCvCountdownView;

        ViewHolder(View itemView) {
            super(itemView);
            txtNegotiationCode = (TextView) itemView.findViewById(R.id.txtNegotiationCode);
            txtNegotiationStatus = (TextView) itemView.findViewById(R.id.txtNegotiationStatus);
            mCvCountdownView = (CountdownView) itemView.findViewById(R.id.cv_countdownView);
            mCvCountdownView.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                @Override
                public void onEnd(CountdownView cv) {
                    if (oneTimeReload) {
                        oneTimeReload = false;
                        SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putInt("caseNumber", 0);
                        editor.commit();
                        Intent intent = new Intent(mContext, STrado_Dashboard.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        mContext.startActivity(intent);
                    }
                }
            });
            itemView.setOnClickListener(this);
        }

        public void bindData(STrado_NotificationDataSet currentInfo) {
           if(currentInfo.getIsGoingStart().equalsIgnoreCase("true")){
               refreshTime(currentInfo.getStartTimeStamp() - currentInfo.getServerTimeStamps());
           }else if (currentInfo.getOrderStatus().equalsIgnoreCase("Draft") && currentInfo.getSellerReplyDateTimeStamp() > currentInfo.getServerTimeStamps()){
               refreshTime(currentInfo.getSellerReplyDateTimeStamp() - currentInfo.getServerTimeStamps());
           }
        }

        public void refreshTime(long leftTime) {
            if (leftTime > 0) {
                mCvCountdownView.setVisibility(View.VISIBLE);
                mCvCountdownView.start(leftTime);
            }else{
                mCvCountdownView.setVisibility(View.GONE);
                mCvCountdownView.stop();
                mCvCountdownView.allShowZero();
            }
        }

        public CountdownView getCvCountdownView() {
            return mCvCountdownView;
        }

        @Override
        public void onClick(View v) {
            int pos = getAdapterPosition();
            if (notificationList.get(pos).getOrderStatus().equalsIgnoreCase("Draft") && notificationList.get(pos).getSellerReplyDateTimeStamp() > notificationList.get(pos).getServerTimeStamps()){
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("CustomerID", notificationList.get(pos).getCustomerID().toString());
                editor.putString("AuctionID", notificationList.get(pos).getAuctionID().toString());
                editor.putString("AuctionCode", notificationList.get(pos).getAuctionCode().toString());
                editor.putString("PONo", notificationList.get(pos).getPONo().toString());
                editor.putString("counterStatus", notificationList.get(pos).getCounterStatus().toString());
                editor.putString("orderStatus", notificationList.get(pos).getOrderStatus().toString());
                editor.commit();
                Intent paymentIntent = new Intent(mContext, STrado_Counter_Offer.class);
                mContext.startActivity(paymentIntent);
            }else if(notificationList.get(pos).getSupplierStatus().equalsIgnoreCase("Accepted")){
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("AuctionID",  notificationList.get(pos).getAuctionID().toString());
                editor.putString("AuctionCode", notificationList.get(pos).getAuctionCode().toString());
                editor.commit();
                Intent auctionLive = new Intent(mContext, STrado_AuctionLive.class);
                mContext.startActivity(auctionLive);
            }else if(notificationList.get(pos).getSupplierStatus().equalsIgnoreCase("Pending")){
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("AuctionID",  notificationList.get(pos).getAuctionID().toString());
                editor.putString("AuctionCode", notificationList.get(pos).getAuctionCode().toString());
                editor.commit();
                Intent auctionIntent = new Intent(mContext, STrado_AuctionAcceptance.class);
                mContext.startActivity(auctionIntent);
            }else if(notificationList.get(pos).getSupplierStatus().equalsIgnoreCase("PaymentPending")){
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("AuctionID",  notificationList.get(pos).getAuctionID().toString());
                editor.putString("AuctionCode", notificationList.get(pos).getAuctionCode().toString());
                editor.commit();
                Intent paymentIntent = new Intent(mContext, STrado_Payment.class);
                mContext.startActivity(paymentIntent);
            }
        }
    }

    public STrado_Notification_Recycler(Context context, List<STrado_NotificationDataSet> listDetails) {
        this.notificationList = listDetails;
        this.mContext = context;
    }



    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_negotiationcustomnotification_row, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {

        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtNegotiationCode.setTypeface(tf);
        personViewHolder.txtNegotiationStatus.setTypeface(tf);
        STrado_NotificationDataSet currentInfo = notificationList.get(i);
        personViewHolder.txtNegotiationCode.setText(currentInfo.getAuctionCode());

        personViewHolder.bindData(currentInfo);
        if(currentInfo.getSupplierStatus().equalsIgnoreCase("Accepted")){
            personViewHolder.txtNegotiationStatus.setText("Activated");
            personViewHolder.txtNegotiationStatus.setTextColor(ContextCompat.getColor(mContext,R.color.darkgreen));
        }
        if (notificationList.get(i).getOrderStatus().equalsIgnoreCase("Draft") && notificationList.get(i).getSellerReplyDateTimeStamp() > notificationList.get(i).getServerTimeStamps()){
            personViewHolder.txtNegotiationStatus.setText("Order Process");
        }


    }

    @Override
    public void onViewAttachedToWindow(ViewHolder holder) {
        int pos = holder.getAdapterPosition();
        STrado_NotificationDataSet currentInfo = notificationList.get(pos);
        if(currentInfo.getIsGoingStart().equalsIgnoreCase("true")) {
            holder.refreshTime(currentInfo.getStartTimeStamp() - currentInfo.getServerTimeStamps());
        }else if (currentInfo.getOrderStatus().equalsIgnoreCase("Draft") && currentInfo.getSellerReplyDateTimeStamp() > currentInfo.getServerTimeStamps()){
            holder.refreshTime(currentInfo.getSellerReplyDateTimeStamp() - currentInfo.getServerTimeStamps());
        }
    }

    @Override
    public void onViewDetachedFromWindow(ViewHolder holder) {
        holder.getCvCountdownView().stop();
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }


}