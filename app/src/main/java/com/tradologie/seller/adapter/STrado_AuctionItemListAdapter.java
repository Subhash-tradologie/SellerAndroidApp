package com.tradologie.supplier.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.tradologie.supplier.R;
import com.tradologie.supplier.other.STrado_AuctionItemListData;

import java.util.ArrayList;

/**
 * Created by designer3 on 5/4/2017.
 */

public class STrado_AuctionItemListAdapter extends ArrayAdapter<STrado_AuctionItemListData> {

    private LayoutInflater vi;
    private Context mContext;
    ArrayList<STrado_AuctionItemListData> itemList;
    String urlImage;
    int pos;

    public STrado_AuctionItemListAdapter(Context context, int resource, ArrayList<STrado_AuctionItemListData> productList) {
        super(context, resource, productList);
        mContext = context;
        this.itemList = new ArrayList<STrado_AuctionItemListData>();
        this.itemList.addAll(productList);
        vi = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public class ViewHolder {
        TextView txtSNo;
        TextView txtGrade;
        TextView txtQty;
        TextView txtPackingType;
        TextView txtPackingSize;
        TextView txtRemarks;
        ImageView imgProductImage;
    }

    @Override
    public View getView(final int position, View convertView, final ViewGroup parent) {
        ViewHolder holder = null;
        if (convertView == null) {
            convertView = vi.inflate(R.layout.strado_auctionitemlistrow, null);
            holder = new ViewHolder();
            holder.txtSNo = (TextView) convertView.findViewById(R.id.txtSNo);
            holder.txtGrade = (TextView) convertView.findViewById(R.id.txtGrade);
            holder.txtQty = (TextView) convertView.findViewById(R.id.txtQty);
            holder.txtPackingType = (TextView) convertView.findViewById(R.id.txtPackingType);
            holder.txtPackingSize = (TextView) convertView.findViewById(R.id.txtPackingSize);
            holder.txtRemarks = (TextView) convertView.findViewById(R.id.txtRemarks);
            holder.imgProductImage = (ImageView) convertView.findViewById(R.id.imgProductImage);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        pos = 0;
        pos = position;
        pos = pos + 1;
        STrado_AuctionItemListData iTList = itemList.get(position);
        holder.txtSNo.setText("" + pos);
        String CategoryName = iTList.getCustomCategory();
        String AttributeValue1 = iTList.getAttributeValue1();
        String AttributeValue2 = iTList.getAttributeValue2();
        holder.txtGrade.setText(CategoryName + "\n" + AttributeValue1 + "\n" + AttributeValue2);
        holder.txtQty.setText(iTList.getQuantity());
        holder.txtPackingType.setText(iTList.getPackingType());
        holder.txtPackingSize.setText(iTList.getPackingSize());
        holder.txtRemarks.setText("Remarks : " + iTList.getDescription());
        urlImage = iTList.getPackingImageUrl();
        if (!urlImage.equalsIgnoreCase("")) {
            Glide.with(mContext.getApplicationContext()).load(urlImage).apply(new RequestOptions().placeholder(R.drawable.no_preview).diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)).into(holder.imgProductImage);
        }
        return convertView;
    }


    @Override
    public int getCount() {
        return itemList.size();
    }
}
