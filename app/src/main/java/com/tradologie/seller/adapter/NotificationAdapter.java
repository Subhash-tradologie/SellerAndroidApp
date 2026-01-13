package com.tradologie.supplier.adapter;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.tradologie.supplier.R;
import com.tradologie.supplier.other.Notification_Model;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

/**
 * Created by android on 12/05/18.
 */

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    ArrayList<Notification_Model> notificationList;
    Context mContext;


    public NotificationAdapter(Context context, ArrayList<Notification_Model> notificationList) {
        this.mContext = context;
        this.notificationList = notificationList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.custom_row_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Notification_Model item = notificationList.get(position);

        String contextText = item.getContentText().toString();
        String titleText = item.getContentTitle().toString();
        String startdate = item.getStartDateTime().toString();
        String enddate = item.getEndDateTime().toString();
        String imageUrl = item.getImageUrl();

        if (imageUrl.equalsIgnoreCase("")) {
            holder.notificationImage.setVisibility(View.GONE);
        } else {
            holder.notificationImage.setVisibility(View.VISIBLE);

            Glide.with(mContext.getApplicationContext()).load(imageUrl).apply(new RequestOptions()
                    .placeholder(R.mipmap.ic_launcher)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC))
                    .into(holder.notificationImage);
        }

        mContext = holder.labelheading.getContext();
        holder.labelheading.setText(titleText);
        holder.labelDescription.setText(contextText);

        Calendar csl = Calendar.getInstance();
        csl.setTimeInMillis(Long.valueOf(startdate));

        String sdatevalue = "" + csl.get(Calendar.DAY_OF_MONTH);
        int startdatemonth = csl.get(Calendar.MONTH) + 1;
        String smonthvalue = "" + startdatemonth;
        String syearValue = "" + csl.get(Calendar.YEAR);

        Calendar cel = Calendar.getInstance();
        cel.setTimeInMillis(Long.valueOf(enddate));

        String edatevalue = "" + cel.get(Calendar.DAY_OF_MONTH);
        int enddatemonth = cel.get(Calendar.MONTH) + 1;
        String emonthvalue = "" + enddatemonth;
        String eyearValue = "" + cel.get(Calendar.YEAR);

        holder.startDate.setText(getFormatedDate(sdatevalue + "/" + smonthvalue + "/" + syearValue));
        holder.endDate.setText(getFormatedDate(edatevalue + "/" + emonthvalue + "/" + eyearValue));
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView notificationImage;
        public TextView labelheading;
        public TextView labelDescription;
        public TextView startDate;
        public TextView endDate;

        public ViewHolder(View itemView) {
            super(itemView);
            notificationImage = (ImageView) itemView.findViewById(R.id.notificationImage);
            labelheading = (TextView) itemView.findViewById(R.id.labelheading);
            labelDescription = (TextView) itemView.findViewById(R.id.labelDescription);
            startDate = (TextView) itemView.findViewById(R.id.startDate);
            endDate = (TextView) itemView.findViewById(R.id.endDate);

        }
    }

    public String getFormatedDate(String getDateValue) {
        String outputDate = null;
        DateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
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
