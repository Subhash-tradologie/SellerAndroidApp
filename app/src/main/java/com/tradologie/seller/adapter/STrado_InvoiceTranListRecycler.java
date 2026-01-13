package com.tradologie.supplier.adapter;

import android.content.Context;
import android.graphics.Typeface;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.TradoDispatchQty;
import com.tradologie.supplier.other.Trado_InvoiceTranData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


public class STrado_InvoiceTranListRecycler extends RecyclerView.Adapter<STrado_InvoiceTranListRecycler.ViewHolder> {
    List<Trado_InvoiceTranData> invoiceItemList;
    private Context mContext;
    private String fontPath;
    int SNo = 0;
    String SupplierStatus;
    TradoDispatchQty dispatchQty;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtSnNo;
        private TextView txtItem;
        private TextView txtRate;
        private TextView txtOrderQty;
        private TextView txtBalanceQty;
        private EditText editDispatchQty;
        private TextView txtValueCount;

        ViewHolder(View itemView) {
            super(itemView);
            txtSnNo = (TextView) itemView.findViewById(R.id.txtSnNo);
            txtItem = (TextView) itemView.findViewById(R.id.txtItem);
            txtRate = (TextView) itemView.findViewById(R.id.txtRate);
            txtOrderQty = (TextView) itemView.findViewById(R.id.txtOrderQty);
            txtBalanceQty = (TextView) itemView.findViewById(R.id.txtBalanceQty);
            editDispatchQty = (EditText) itemView.findViewById(R.id.editDispatchQty);
            txtValueCount = (TextView) itemView.findViewById(R.id.txtValueCount);
        }
    }

    public STrado_InvoiceTranListRecycler(Context context, List<Trado_InvoiceTranData> listDetails, String SupplierStatus, TradoDispatchQty dispatchQty) {
        this.invoiceItemList = listDetails;
        this.mContext = context;
        this.SupplierStatus = SupplierStatus;
        this.dispatchQty = dispatchQty;
    }


    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_invoicetranlist_row, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {
        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtSnNo.setTypeface(tf);
        personViewHolder.txtItem.setTypeface(tf);
        personViewHolder.txtRate.setTypeface(tf);
        personViewHolder.txtOrderQty.setTypeface(tf);
        personViewHolder.txtBalanceQty.setTypeface(tf);
        personViewHolder.txtValueCount.setTypeface(tf);
        final Trado_InvoiceTranData curreentItem = invoiceItemList.get(i);
        SNo = i + 1;
        personViewHolder.txtSnNo.setText("" + SNo);

        personViewHolder.txtItem.setText(curreentItem.getCategoryName());
        personViewHolder.txtRate.setText(curreentItem.getRate());
        personViewHolder.txtOrderQty.setText(curreentItem.getOrderQuantity());

        personViewHolder.txtBalanceQty.setText(curreentItem.getBalanceQuantity());
        personViewHolder.txtValueCount.setText(curreentItem.getValueCount());
        personViewHolder.editDispatchQty.setText(curreentItem.getDispatchQuantity());

        if (SupplierStatus.equalsIgnoreCase("Submit")) {
            personViewHolder.editDispatchQty.setEnabled(false);
        }
        personViewHolder.editDispatchQty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0) {
                    curreentItem.setDispatchQuantity(s.toString());
                    dispatchQty.dispatchQty(i, s.toString());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return invoiceItemList.size();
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