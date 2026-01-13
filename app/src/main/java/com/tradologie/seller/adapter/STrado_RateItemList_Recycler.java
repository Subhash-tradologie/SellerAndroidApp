package com.tradologie.supplier.adapter;

import android.content.Context;
import android.graphics.Typeface;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.Trado_RateListData;

import java.util.List;

public class STrado_RateItemList_Recycler extends RecyclerView.Adapter<STrado_RateItemList_Recycler.ViewHolder> {

    List<Trado_RateListData> listDetails;
    private Context mContext;
    private String fontPath;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtSNo;
        private TextView txtDescription;
        private TextView txtQty;
        private TextView txtCounterOffer;
        private TextView txtEnquiryRate;
        private TextView txtOrderQty;
        private TextView txtPackingType;
        private TextView txtPackingSize;

        ViewHolder(View itemView) {
            super(itemView);
            txtSNo = (TextView) itemView.findViewById(R.id.txtSNo);
            txtDescription = (TextView) itemView.findViewById(R.id.txtDescription);
            txtQty = (TextView) itemView.findViewById(R.id.txtQty);
            txtCounterOffer = (TextView) itemView.findViewById(R.id.txtCounterOffer);
            txtEnquiryRate = (TextView) itemView.findViewById(R.id.txtEnquiryRate);
            txtOrderQty = (TextView) itemView.findViewById(R.id.txtOrderQty);
            txtPackingType = (TextView) itemView.findViewById(R.id.txtPackingType);
            txtPackingSize = (TextView) itemView.findViewById(R.id.txtPackingSize);
        }
    }

    public STrado_RateItemList_Recycler(Context context, List<Trado_RateListData> listDetails) {
        this.listDetails = listDetails;
        this.mContext = context;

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
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_customrate_row, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {

        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtSNo.setTypeface(tf);
        personViewHolder.txtDescription.setTypeface(tf);
        personViewHolder.txtQty.setTypeface(tf);
        personViewHolder.txtCounterOffer.setTypeface(tf);
        personViewHolder.txtEnquiryRate.setTypeface(tf);
        personViewHolder.txtOrderQty.setTypeface(tf);
        personViewHolder.txtPackingType.setTypeface(tf);
        personViewHolder.txtPackingSize.setTypeface(tf);

        Trado_RateListData currentData = listDetails.get(i);
        int snoCount = 0;
        snoCount = i+1;
        personViewHolder.txtSNo.setText(""+ snoCount);

        String CategoryName = currentData.AuctionCategoryName;
        String AttributeValue1 = currentData.AuctionAttributeValue1;
        String AttributeValue2 = currentData.AuctionAttributeValue2;

        personViewHolder.txtDescription.setText(CategoryName + "\n" + AttributeValue1 + "\n" + AttributeValue2);
        personViewHolder.txtQty.setText(currentData.Quantity);
        personViewHolder.txtCounterOffer.setText(currentData.CounterRate);
        personViewHolder.txtEnquiryRate.setText(currentData.Rate);
        personViewHolder.txtOrderQty.setText(currentData.OrderQuantity);
        personViewHolder.txtPackingType.setText(currentData.PackingType);
        personViewHolder.txtPackingSize.setText(currentData.PackingSize);
    }

    @Override
    public int getItemCount() {
        return listDetails.size();
    }


}