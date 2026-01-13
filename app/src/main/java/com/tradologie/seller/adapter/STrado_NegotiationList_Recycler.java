package com.tradologie.supplier.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import com.tradologie.supplier.activity.STrado_AuctionView;
import com.tradologie.supplier.other.STrado_NegotiationListData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class STrado_NegotiationList_Recycler extends RecyclerView.Adapter<STrado_NegotiationList_Recycler.ViewHolder> {

    List<STrado_NegotiationListData> listDetails;
    private ArrayList<STrado_NegotiationListData> arraylist;
    private Context mContext;
    private String fontPath;
    NegotiationItemClickListener clickListener;
    private final boolean [] selected;

    public void setClickListener(NegotiationItemClickListener itemClickListener) {
        this.clickListener = itemClickListener;
    }


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView txtAuctionCode;
        private TextView txtNegotiationName;
        private TextView txtOrderCode;
        private TextView txtOrderStatus;
        private TextView txtPreferedDate;
        private TextView txtEnquiryStatus;
        private TextView txtTotalQty;
        private TextView txtMinQty;
        private TextView txtLastDateofDelivery;
        private TextView txtStartDate;
        private TextView txtEndDate;
        private TextView txtParticipateQty;
        private LinearLayout layoutRowColor;

        ViewHolder(View itemView) {
            super(itemView);
            txtAuctionCode = (TextView) itemView.findViewById(R.id.txtAuctionCode);
            txtNegotiationName = (TextView) itemView.findViewById(R.id.txtNegotiationName);
            txtOrderCode = (TextView) itemView.findViewById(R.id.txtOrderCode);
            txtOrderStatus = (TextView) itemView.findViewById(R.id.txtOrderStatus);
            txtPreferedDate = (TextView) itemView.findViewById(R.id.txtPreferedDate);
            txtEnquiryStatus = (TextView) itemView.findViewById(R.id.txtEnquiryStatus);
            txtTotalQty = (TextView) itemView.findViewById(R.id.txtTotalQty);
            txtMinQty = (TextView) itemView.findViewById(R.id.txtMinQty);
            txtLastDateofDelivery = (TextView) itemView.findViewById(R.id.txtLastDateofDelivery);
            txtStartDate = (TextView) itemView.findViewById(R.id.txtStartDate);
            txtEndDate = (TextView) itemView.findViewById(R.id.txtEndDate);
            txtParticipateQty = (TextView) itemView.findViewById(R.id.txtParticipateQty);
            layoutRowColor = (LinearLayout) itemView.findViewById(R.id.layoutRowColor);
            itemView.setOnClickListener(this);

        }

        @Override
        public void onClick(View v) {
            int pos = getAdapterPosition();
            SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("AuctionCode", listDetails.get(pos).getAuctionCode().toString());
            editor.putString("AuctionID", listDetails.get(pos).getAuctionID().toString());
            editor.putString("orderStatus", listDetails.get(pos).getOrderStatus().toString());
            editor.commit();
            Intent auctionIntent = new Intent(mContext, STrado_AuctionView.class);
            mContext.startActivity(auctionIntent);
            Arrays.fill(selected, false);
            selected[pos] = true;
            notifyDataSetChanged();
        }
    }

    public STrado_NegotiationList_Recycler(Context context, List<STrado_NegotiationListData> listDetails) {
        this.listDetails = listDetails;
        this.mContext = context;
        this.arraylist = new ArrayList<STrado_NegotiationListData>();
        this.arraylist.addAll(listDetails);
        selected = new boolean[listDetails.size()];
        Arrays.fill(selected,false);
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
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_negotiationlist_item, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {

        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtAuctionCode.setTypeface(tf);
        personViewHolder.txtNegotiationName.setTypeface(tf);
        personViewHolder.txtOrderCode.setTypeface(tf);
        personViewHolder.txtOrderStatus.setTypeface(tf);
        personViewHolder.txtPreferedDate.setTypeface(tf);
        personViewHolder.txtEnquiryStatus.setTypeface(tf);
        personViewHolder.txtTotalQty.setTypeface(tf);
        personViewHolder.txtMinQty.setTypeface(tf);
        personViewHolder.txtLastDateofDelivery.setTypeface(tf);

        personViewHolder.txtAuctionCode.setText(listDetails.get(i).getAuctionCode().toString());
        personViewHolder.txtNegotiationName.setText(listDetails.get(i).getAuctionName().toString());
        personViewHolder.txtPreferedDate.setText(getFormatedDate(listDetails.get(i).getPreferredDate().toString()));

        personViewHolder.txtStartDate.setText(getFormatedDate(listDetails.get(i).getStartDate()));
        personViewHolder.txtEndDate.setText(getFormatedDate(listDetails.get(i).getEndDate()));
        personViewHolder.txtParticipateQty.setText(listDetails.get(i).getParticipateQuantity());

        String isStarted = listDetails.get(i).getIsStarted().toString();
        String isClosed = listDetails.get(i).getIsclosed().toString();
        if (isStarted.equalsIgnoreCase("false") && isClosed.equalsIgnoreCase("false")) {
            personViewHolder.txtEnquiryStatus.setText("Not Started");
        } else if (isStarted.equalsIgnoreCase("true")) {
            personViewHolder.txtEnquiryStatus.setText("Started");
        } else if (isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtEnquiryStatus.setText("Closed");
        }

        if (isStarted.equalsIgnoreCase("true") && listDetails.get(i).getAcceptanceStatus().equalsIgnoreCase("Accepted")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Update Rate");
            // personViewHolder.txtOrderStatus.setTextColor(mContext.getResources().getColor(R.color.colorPrimary));
        } else if (isStarted.equalsIgnoreCase("false") && isClosed.equalsIgnoreCase("false") && listDetails.get(i).getAcceptanceStatus().equalsIgnoreCase("Accepted")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Update Rate");
            // personViewHolder.txtOrderStatus.setTextColor(mContext.getResources().getColor(R.color.colorPrimary));
        } else if (listDetails.get(i).getAcceptanceStatus().equalsIgnoreCase("NotAccepted")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Not Participate");
        } else if (isClosed.equalsIgnoreCase("false") && listDetails.get(i).getAcceptanceStatus().equalsIgnoreCase("Pending")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Charges of Enquiry:" + listDetails.get(i).getAuctionCharge() + "Participate");
        } else if (isClosed.equalsIgnoreCase("false") && listDetails.get(i).getAcceptanceStatus().equalsIgnoreCase("PaymentPending")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Payment Pending");
        } else if (isClosed.equalsIgnoreCase("false") && listDetails.get(i).getAcceptanceStatus().equalsIgnoreCase("PaymentProcess")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Payment Process");
        } else if ((listDetails.get(i).getOrderStatus().equalsIgnoreCase("Draft") || listDetails.get(i).getOrderStatus().equalsIgnoreCase("Accept")) && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("View Order");
        } else if (listDetails.get(i).getCounterStatus().equalsIgnoreCase("Draft") && listDetails.get(i).getOrderStatus().equalsIgnoreCase("") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Counter Offer Received");
        } else if (listDetails.get(i).getCounterStatus().equalsIgnoreCase("Accept") && listDetails.get(i).getOrderStatus().equalsIgnoreCase("") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Counter Offer Accepted");
        } else if (listDetails.get(i).getCounterStatus().equalsIgnoreCase("Reject") && listDetails.get(i).getOrderStatus().equalsIgnoreCase("") && isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText("");
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Counter Offer Rejected");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("POSubmitted")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("PO Recived");
        } else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("POAccepted")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("PO Accepted");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("EscrowPaymentProcess")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Escrow Payment Process");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("PaymentDocumentUpload")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Payment Document");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("PaymentDocumentAccepted")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Payment Document Accepted");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("PaymentDocumentRejected")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Payment Document Rejected");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("InspectionDocumentUpload")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Inspection Document");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("InspectionDocumentAccepted")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Inspection Document Accepted");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("OtherDocumentUpload")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Delivery Document Upload");
        }else if(listDetails.get(i).getOrderStatus().equalsIgnoreCase("Complete")&&isClosed.equalsIgnoreCase("true")) {
            personViewHolder.txtOrderCode.setText(listDetails.get(i).getPONo());
            personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
            personViewHolder.txtOrderStatus.setText("Order Complete");
        }else{
            if(!listDetails.get(i).getOrderStatus().toString().equalsIgnoreCase("")) {
                personViewHolder.txtOrderCode.setText("");
                personViewHolder.txtOrderStatus.setVisibility(View.VISIBLE);
                personViewHolder.txtOrderStatus.setText(listDetails.get(i).getOrderStatus().toString());
            }else{
                personViewHolder.txtOrderCode.setText("");
                personViewHolder.txtOrderStatus.setVisibility(View.GONE);
            }
        }
        personViewHolder.txtTotalQty.setText(listDetails.get(i).getTotalQuantity().toString());
        personViewHolder.txtMinQty.setText(listDetails.get(i).getMinQuantity().toString());
        personViewHolder.txtLastDateofDelivery.setText(getFormatedDate(listDetails.get(i).getDeliveryLastDate().toString()));
        personViewHolder.txtOrderStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clickListener != null) clickListener.onClick(v, i);
                Arrays.fill(selected, false);
                selected[i] = true;
                notifyDataSetChanged();
            }
        });
        handleListener(personViewHolder,i);

    }

    private void handleListener(final ViewHolder holderNew, final int position) {

        if (selected[position]) {
            holderNew.layoutRowColor.setBackgroundColor(ContextCompat.getColor(mContext,R.color.shadow));
        } else {
            holderNew.layoutRowColor.setBackgroundColor(Color.WHITE);
        }
    }
    @Override
    public int getItemCount() {
        return listDetails.size();
    }

    // Filter Class
    public void filter(String charText, String spr_SelectedValue) {
        charText = charText.toLowerCase(Locale.getDefault());
        listDetails.clear();
        if (charText.length() == 0) {
            listDetails.addAll(arraylist);
        } else {
            if (spr_SelectedValue.equalsIgnoreCase("Negotiation No")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getAuctionCode().toLowerCase(Locale.getDefault()).contains(charText)) {
                        listDetails.add(wp);
                    }
                }
            }/* else if (spr_SelectedValue.equalsIgnoreCase("GPS Name")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getAuctionName().toLowerCase(Locale.getDefault()).contains(charText)) {
                        listDetails.add(wp);
                    }
                }
            } */else if (spr_SelectedValue.equalsIgnoreCase("Min Quantity")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getMinQuantity().toLowerCase(Locale.getDefault()).contains(charText)) {
                        listDetails.add(wp);
                    }
                }
            } else if (spr_SelectedValue.equalsIgnoreCase("Total Quantity")) {
                for (STrado_NegotiationListData wp : arraylist) {
                    if (wp.getTotalQuantity().toLowerCase(Locale.getDefault()).contains(charText)) {
                        listDetails.add(wp);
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