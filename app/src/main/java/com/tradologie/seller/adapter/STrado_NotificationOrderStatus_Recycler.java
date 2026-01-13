package com.tradologie.supplier.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.STrado_Counter_Offer;
import com.tradologie.supplier.other.STrado_NotificationOrderStatusDataSet;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


public class STrado_NotificationOrderStatus_Recycler extends RecyclerView.Adapter<STrado_NotificationOrderStatus_Recycler.ViewHolder> {

    List<STrado_NotificationOrderStatusDataSet> NotificationOrderStatusList;
    private Context mContext;
    private String fontPath;


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView txtNegotiationCode;
        TextView txtNegotiationStatus;
        TextView txtExpiryDate;

        ViewHolder(View itemView) {
            super(itemView);
            txtNegotiationCode = (TextView) itemView.findViewById(R.id.txtNegotiationCode);
            txtNegotiationStatus = (TextView) itemView.findViewById(R.id.txtNegotiationStatus);
            txtExpiryDate = (TextView) itemView.findViewById(R.id.txtExpiryDate);
            itemView.setOnClickListener(this);

        }

        @Override
        public void onClick(View v) {
            int pos = getAdapterPosition();
            gotoCounterOffer(pos);
        }
    }

    public STrado_NotificationOrderStatus_Recycler(Context context, List<STrado_NotificationOrderStatusDataSet> listDetails) {
        this.NotificationOrderStatusList = listDetails;
        this.mContext = context;
    }


    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_customnotificationorderstatus_row, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int position) {

        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtNegotiationCode.setTypeface(tf);
        personViewHolder.txtNegotiationStatus.setTypeface(tf);
        personViewHolder.txtExpiryDate.setTypeface(tf);

        String orderStatus = NotificationOrderStatusList.get(position).getOrderStatus();

        if (orderStatus.equalsIgnoreCase("Draft")) {
            personViewHolder.txtNegotiationStatus.setText("OrderProcess");
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getSellerReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        } else if (orderStatus.equalsIgnoreCase("NegotiateBuyer")) {
            personViewHolder.txtNegotiationStatus.setText(NotificationOrderStatusList.get(position).getOrderStatus());
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getSellerReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        } else if (orderStatus.equalsIgnoreCase("OrderAccepted")) {
            personViewHolder.txtNegotiationStatus.setText("Processing");
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getSellerPOReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        } else if (orderStatus.equalsIgnoreCase("POSubmitted")) {
            personViewHolder.txtNegotiationStatus.setText(NotificationOrderStatusList.get(position).getOrderStatus());
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getSellerPOReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        } else if (orderStatus.equalsIgnoreCase("POReSubmitted")) {
            personViewHolder.txtNegotiationStatus.setText(NotificationOrderStatusList.get(position).getOrderStatus());
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getSellerPOReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        } else if (orderStatus.equalsIgnoreCase("PaymentDocumentUpload")) {
            personViewHolder.txtNegotiationStatus.setText(NotificationOrderStatusList.get(position).getOrderStatus());
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getSellerPaymentReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        } else if (orderStatus.equalsIgnoreCase("PaymentDocumentAccepted")) {
            personViewHolder.txtNegotiationStatus.setText(NotificationOrderStatusList.get(position).getOrderStatus());
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getInspectionReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        } else if (orderStatus.equalsIgnoreCase("InspectionDocumentAccepted")) {
            personViewHolder.txtNegotiationStatus.setText(NotificationOrderStatusList.get(position).getOrderStatus());
            personViewHolder.txtNegotiationCode.setText(NotificationOrderStatusList.get(position).getAuctionCode());
            String dateValue = NotificationOrderStatusList.get(position).getDocumentReplyDate();
            personViewHolder.txtExpiryDate.setText(getFormatedDate(dateValue));
        }
    }

    @Override
    public int getItemCount() {
        return NotificationOrderStatusList.size();
    }

    public String getFormatedDate(String getDateValue) {
        getDateValue = getDateValue.replace("T", " ");
        String outputDate = null;
        DateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
        try {
            Date date = inputFormat.parse(getDateValue);
            outputDate = outputFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return outputDate;
    }

    public void gotoCounterOffer(int pos) {
        SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("CustomerID", NotificationOrderStatusList.get(pos).getCustomerID().toString());
        editor.putString("AuctionID", NotificationOrderStatusList.get(pos).getAuctionID().toString());
        editor.putString("AuctionCode", NotificationOrderStatusList.get(pos).getAuctionCode().toString());
        editor.putString("PONo", NotificationOrderStatusList.get(pos).getPONo().toString());
        editor.putString("counterStatus", NotificationOrderStatusList.get(pos).getCounterStatus().toString());
        editor.putString("orderStatus", NotificationOrderStatusList.get(pos).getOrderStatus().toString());
        editor.commit();
        Intent paymentIntent = new Intent(mContext, STrado_Counter_Offer.class);
        mContext.startActivity(paymentIntent);
    }

}