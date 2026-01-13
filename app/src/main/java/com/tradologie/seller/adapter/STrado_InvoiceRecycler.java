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
import com.tradologie.supplier.activity.STrado_InvoiceBillingDispatch;
import com.tradologie.supplier.other.STrado_InvoiceData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


public class STrado_InvoiceRecycler extends RecyclerView.Adapter<STrado_InvoiceRecycler.ViewHolder> {
    List<STrado_InvoiceData> invoiceList;
    private Context mContext;
    private String fontPath;
    int SNo = 0;
    private final boolean[] selected;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtSNo;
        private TextView txtInvoiceNumber;
        private TextView txtOrderNumber;
        private TextView txtInvoiceDate;
        private TextView txtTruckNo;
        private TextView txtGrossWeight;
        private TextView txtTareWeight;
        private TextView txtNetWeight;
        private TextView txtInvoiceStatus;
        private LinearLayout layoutInvoiceRow;

        ViewHolder(View itemView) {
            super(itemView);
            txtSNo = (TextView) itemView.findViewById(R.id.txtSNo);
            txtInvoiceNumber = (TextView) itemView.findViewById(R.id.txtInvoiceNumber);
            txtOrderNumber = (TextView) itemView.findViewById(R.id.txtOrderNumber);
            txtInvoiceDate = (TextView) itemView.findViewById(R.id.txtInvoiceDate);
            txtTruckNo = (TextView) itemView.findViewById(R.id.txtTruckNo);
            txtGrossWeight = (TextView) itemView.findViewById(R.id.txtGrossWeight);
            txtTareWeight = (TextView) itemView.findViewById(R.id.txtTareWeight);
            txtNetWeight = (TextView) itemView.findViewById(R.id.txtNetWeight);
            txtInvoiceStatus = (TextView) itemView.findViewById(R.id.txtInvoiceStatus);
            layoutInvoiceRow = (LinearLayout) itemView.findViewById(R.id.layoutInvoiceRow);
        }
    }

    public STrado_InvoiceRecycler(Context context, List<STrado_InvoiceData> listDetails) {
        this.invoiceList = listDetails;
        this.mContext = context;
        selected = new boolean[invoiceList.size()];
        Arrays.fill(selected, false);
    }


    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_invoicerow, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {
        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtSNo.setTypeface(tf);
        personViewHolder.txtInvoiceNumber.setTypeface(tf);
        personViewHolder.txtOrderNumber.setTypeface(tf);
        personViewHolder.txtInvoiceDate.setTypeface(tf);
        personViewHolder.txtTruckNo.setTypeface(tf);
        personViewHolder.txtGrossWeight.setTypeface(tf);
        personViewHolder.txtTareWeight.setTypeface(tf);
        personViewHolder.txtNetWeight.setTypeface(tf);
        personViewHolder.txtInvoiceStatus.setTypeface(tf);

        final STrado_InvoiceData curreentItem = invoiceList.get(i);
        SNo = i + 1;
        personViewHolder.txtSNo.setText("" + SNo);

        personViewHolder.txtInvoiceNumber.setText(curreentItem.getAuctionInvoiceNo());
        personViewHolder.txtOrderNumber.setText(curreentItem.getOrderNo());
        personViewHolder.txtInvoiceDate.setText(getFormatedDate(curreentItem.getInvoicedate()));
        personViewHolder.txtTruckNo.setText(curreentItem.getTruckNo());
        personViewHolder.txtGrossWeight.setText(curreentItem.getGrossWeight());
        personViewHolder.txtTareWeight.setText(curreentItem.getTareWeight());
        personViewHolder.txtNetWeight.setText(curreentItem.getNetWeight());
        personViewHolder.txtInvoiceStatus.setText(curreentItem.getInvoiceStatus());
        personViewHolder.txtInvoiceNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("AuctionInvoiceID", curreentItem.getAuctionInvoiceID());
                editor.putString("OrderID", curreentItem.getOrderID());
                editor.putString("mode","edit");
                editor.commit();
                Intent invoiceDetail = new Intent(mContext, STrado_InvoiceBillingDispatch.class);
                mContext.startActivity(invoiceDetail);
                Arrays.fill(selected, false);
                selected[i] = true;
                notifyDataSetChanged();
            }
        });
        handleListener(personViewHolder,i);
    }

    private void handleListener(final ViewHolder holderNew, final int position) {

        if (selected[position]) {
            holderNew.layoutInvoiceRow.setBackgroundColor(ContextCompat.getColor(mContext,R.color.shadow));
        } else {
            holderNew.layoutInvoiceRow.setBackgroundColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return invoiceList.size();
    }


    public String getFormatedDate(String getDateValue) {
        String outputDate = null;
        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        DateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy");
        try {
            Date date = inputFormat.parse(getDateValue);
            outputDate = outputFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return outputDate;
    }
}