package com.tradologie.supplier.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.STrado_NegotiationListData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class STrado_OrderHistory_Recycler extends RecyclerView.Adapter<STrado_OrderHistory_Recycler.ViewHolder> {

    List<STrado_NegotiationListData> orderHistoryList;
    private ArrayList<STrado_NegotiationListData> arraylist;
    private Context mContext;
    private String fontPath;
    NegotiationItemClickListener clickListener;
    int SNo = 0;
    private final boolean[] selected;

    public void setClickListener(NegotiationItemClickListener itemClickListener) {
        this.clickListener = itemClickListener;
    }


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView txtSNo;
        private TextView txtAuctionCode;
        private TextView txtPONo;
        private TextView txtOrderStatus;
        private TextView txtOrderQty;
        private TextView txtDeliveryDate;
        private TextView txtStartDate;
        private TextView txtEndDate;
        private LinearLayout layoutOrderRow;

        ViewHolder(View itemView) {
            super(itemView);
            txtSNo = (TextView) itemView.findViewById(R.id.txtSNo);
            txtAuctionCode = (TextView) itemView.findViewById(R.id.txtAuctionCode);
            txtPONo = (TextView) itemView.findViewById(R.id.txtPONo);
            txtOrderStatus = (TextView) itemView.findViewById(R.id.txtOrderStatus);
            txtOrderQty = (TextView) itemView.findViewById(R.id.txtOrderQty);
            txtDeliveryDate = (TextView) itemView.findViewById(R.id.txtDeliveryDate);
            txtStartDate = (TextView) itemView.findViewById(R.id.txtStartDate);
            txtEndDate = (TextView) itemView.findViewById(R.id.txtEndDate);
            layoutOrderRow = (LinearLayout) itemView.findViewById(R.id.layoutOrderRow);
            itemView.setOnClickListener(this);

        }

        @Override
        public void onClick(View v) {
            int pos = getAdapterPosition();
            if (clickListener != null) clickListener.onClick(v, getAdapterPosition());
            Arrays.fill(selected, false);
            selected[pos] = true;
            notifyDataSetChanged();
        }
    }

    public STrado_OrderHistory_Recycler(Context context, List<STrado_NegotiationListData> listDetails) {
        this.orderHistoryList = listDetails;
        this.mContext = context;
        this.arraylist = new ArrayList<STrado_NegotiationListData>();
        this.arraylist.addAll(listDetails);
        selected = new boolean[orderHistoryList.size()];
        Arrays.fill(selected, false);
    }

  /*  public void setItems(ArrayList<FavouriteDetailsOnline> wishList) {
        for (int i = 0; i != wishList.size(); i++) {
            wishList.set(i, wishList.get(i));
        }
        this.wishlistDetails = wishList;
    }*/


    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_customrow_orderhistory, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {
        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);

        personViewHolder.txtAuctionCode.setTypeface(tf);
        personViewHolder.txtOrderStatus.setTypeface(tf);
        personViewHolder.txtSNo.setTypeface(tf);
        personViewHolder.txtPONo.setTypeface(tf);
        personViewHolder.txtOrderQty.setTypeface(tf);
        personViewHolder.txtDeliveryDate.setTypeface(tf);
        personViewHolder.txtStartDate.setTypeface(tf);
        personViewHolder.txtEndDate.setTypeface(tf);

        STrado_NegotiationListData currentitems = orderHistoryList.get(i);
        SNo = i + 1;

        personViewHolder.txtSNo.setText("" + SNo);
        personViewHolder.txtAuctionCode.setText(currentitems.getAuctionCode().toString());
        personViewHolder.txtPONo.setText(currentitems.getPONo());
        personViewHolder.txtOrderQty.setText(currentitems.getTotalOrderQuantity());
        personViewHolder.txtDeliveryDate.setText(getFormatedDate(currentitems.getDeliveryLastDate()));
        personViewHolder.txtStartDate.setText(getFormatedDate(currentitems.getStartDate()));
        personViewHolder.txtEndDate.setText(getFormatedDate(currentitems.getEndDate()));

        String isClosed = currentitems.getIsclosed();

        if ((currentitems.getOrderStatus().equalsIgnoreCase("Draft") || currentitems.getOrderStatus().equalsIgnoreCase("Accept")) && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("View Order");
        } else if (currentitems.getCounterStatus().equalsIgnoreCase("Draft") && currentitems.getOrderStatus().equalsIgnoreCase("") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Counter Offer Received");
        } else if (currentitems.getCounterStatus().equalsIgnoreCase("Accept") && currentitems.getOrderStatus().equalsIgnoreCase("") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Counter Offer Accepted");
        } else if (currentitems.getCounterStatus().equalsIgnoreCase("Reject") && currentitems.getOrderStatus().equalsIgnoreCase("") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Counter Offer Rejected");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("POSubmitted") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("PO Recived");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("POAccepted") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("PO Accepted");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("EscrowPaymentProcess") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Escrow Payment Process");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("PaymentDocumentUpload") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Payment Document");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("PaymentDocumentAccepted") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Payment Document Accepted");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("PaymentDocumentRejected") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Payment Document Rejected");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("InspectionDocumentUpload") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Inspection Document");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("InspectionDocumentAccepted") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Inspection Document Accepted");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("OtherDocumentUpload") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Delivery Document Upload");
        } else if (currentitems.getOrderStatus().equalsIgnoreCase("Complete") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderStatus.setText("Order Complete");
        } else {
            personViewHolder.txtOrderStatus.setText(currentitems.getOrderStatus().toString());
        }
        handleListener(personViewHolder, i);
    }

    private void handleListener(final ViewHolder holderNew, final int position) {

        if (selected[position]) {
            holderNew.layoutOrderRow.setBackgroundColor(ContextCompat.getColor(mContext,R.color.shadow));
        } else {
            holderNew.layoutOrderRow.setBackgroundColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return orderHistoryList.size();
    }

    // Filter Class
    public void filter(String charText, String spr_SelectedValue) {
        charText = charText.toLowerCase(Locale.getDefault());
        orderHistoryList.clear();
        if (charText.length() == 0) {
            orderHistoryList.addAll(arraylist);
        } else {
            if (spr_SelectedValue.equalsIgnoreCase("Order No")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getPONo().toLowerCase(Locale.getDefault()).contains(charText)) {
                        orderHistoryList.add(wp);
                    }
                }
            } else if (spr_SelectedValue.equalsIgnoreCase("GPS Code")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getAuctionCode().toLowerCase(Locale.getDefault()).contains(charText)) {
                        orderHistoryList.add(wp);
                    }
                }
            } else if (spr_SelectedValue.equalsIgnoreCase("Min Quantity")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getMinQuantity().toLowerCase(Locale.getDefault()).contains(charText)) {
                        orderHistoryList.add(wp);
                    }
                }
            } else if (spr_SelectedValue.equalsIgnoreCase("Total Quantity")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getTotalQuantity().toLowerCase(Locale.getDefault()).contains(charText)) {
                        orderHistoryList.add(wp);
                    }
                }
            } else if (spr_SelectedValue.equalsIgnoreCase("Order Status")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getOrderStatus().toLowerCase(Locale.getDefault()).contains(charText)) {
                        orderHistoryList.add(wp);
                    }
                }
            }
        }
        notifyDataSetChanged();
    }

    public String getFormatedDate(String getDateValue) {
        String outputDate = null;
        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        DateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm");
        try {
            Date date = inputFormat.parse(getDateValue);
            outputDate = outputFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return outputDate;
    }
}