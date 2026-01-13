package com.tradologie.supplier.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.DeleteProofDocument;
import com.tradologie.supplier.other.Trado_ProofDeliveryData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


public class STrado_InvoiceProofDeliveryRecycler extends RecyclerView.Adapter<STrado_InvoiceProofDeliveryRecycler.ViewHolder> {
    List<Trado_ProofDeliveryData> proofDeliveryList;
    private Context mContext;
    private String fontPath;
    private String SupplierStatus;
    DeleteProofDocument deleteProofDoc;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtDocFileName;
        private ImageView imgDelete;

        ViewHolder(View itemView) {
            super(itemView);
            txtDocFileName = (TextView) itemView.findViewById(R.id.txtDocFileName);
            imgDelete = (ImageView) itemView.findViewById(R.id.imgDelete);
        }
    }

    public STrado_InvoiceProofDeliveryRecycler(Context context, List<Trado_ProofDeliveryData> listDetails, String SupplierStatus, DeleteProofDocument deleteProofDoc) {
        this.proofDeliveryList = listDetails;
        this.mContext = context;
        this.SupplierStatus = SupplierStatus;
        this.deleteProofDoc = deleteProofDoc;
    }

    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {

        super.onAttachedToRecyclerView(recyclerView);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_customrow_proofdelivery, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {
        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtDocFileName.setTypeface(tf);


        final Trado_ProofDeliveryData curreentItem = proofDeliveryList.get(i);

        personViewHolder.txtDocFileName.setText(curreentItem.getFileName());
        if (SupplierStatus.equalsIgnoreCase("Submit")) {
            personViewHolder.imgDelete.setVisibility(View.GONE);
        }else{
            personViewHolder.imgDelete.setVisibility(View.VISIBLE);
        }

        personViewHolder.txtDocFileName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse(curreentItem.getDocUrl().toString()));
                mContext.startActivity(Intent.createChooser(i, "Choose Browser"));
            }
        });

        personViewHolder.imgDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteProofDoc.delete(i);
            }
        });
    }

    @Override
    public int getItemCount() {
        return proofDeliveryList.size();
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