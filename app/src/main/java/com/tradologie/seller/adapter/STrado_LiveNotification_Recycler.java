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
import com.tradologie.supplier.activity.STrado_AuctionAcceptance;
import com.tradologie.supplier.activity.STrado_AuctionLive;
import com.tradologie.supplier.activity.STrado_Dashboard;
import com.tradologie.supplier.activity.STrado_Payment;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.STrado_LiveNotificationDataSet;
import com.tradologie.supplier.timer.CountdownView;

import java.util.Arrays;
import java.util.List;


public class STrado_LiveNotification_Recycler extends RecyclerView.Adapter<STrado_LiveNotification_Recycler.ViewHolder> {

    List<STrado_LiveNotificationDataSet> livenotificationList;
    private Context mContext;
    private String fontPath;
    //long starttime = 1493813100000L;
    boolean oneTimeReload = true;
    private final boolean[] selected;
    STradoDB sTradoDB;

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView txtNegotiationCode;
        private TextView txtNegotiationStatus;
        private CountdownView mCvCountdownView;
        private LinearLayout layoutRowColor;

        ViewHolder(View itemView) {
            super(itemView);
            txtNegotiationCode = (TextView) itemView.findViewById(R.id.txtNegotiationCode);
            txtNegotiationStatus = (TextView) itemView.findViewById(R.id.txtNegotiationStatus);
            mCvCountdownView = (CountdownView) itemView.findViewById(R.id.cv_countdownView);
            layoutRowColor = (LinearLayout) itemView.findViewById(R.id.layout_RowColor);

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

        public void bindData(STrado_LiveNotificationDataSet currentInfo) {
            if (currentInfo.getIsStarted().equalsIgnoreCase("true")) {
                refreshTime(currentInfo.getEndTimeStamp() - currentInfo.getServerTimeStamps());
            }
        }

        public void refreshTime(long leftTime) {
            if (leftTime > 0) {
                mCvCountdownView.setVisibility(View.VISIBLE);
                mCvCountdownView.start(leftTime);
            } else if (leftTime == 0) {
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("caseNumber", 0);
                editor.commit();
                Intent intent = new Intent(mContext, STrado_Dashboard.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                mContext.startActivity(intent);
            } else {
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
            sTradoDB.updateNotificationStaus(livenotificationList.get(pos).getAuctionCode().toString(), "");
            if (livenotificationList.get(pos).getSupplierStatus().equalsIgnoreCase("Accepted")) {
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("AuctionID", livenotificationList.get(pos).getAuctionID().toString());
                editor.putString("AuctionCode", livenotificationList.get(pos).getAuctionCode().toString());
                editor.commit();
                Intent auctionLive = new Intent(mContext, STrado_AuctionLive.class);
                mContext.startActivity(auctionLive);
            } else if (livenotificationList.get(pos).getSupplierStatus().equalsIgnoreCase("Pending")) {
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("AuctionID", livenotificationList.get(pos).getAuctionID().toString());
                editor.putString("AuctionCode", livenotificationList.get(pos).getAuctionCode().toString());
                editor.commit();
                Intent auctionIntent = new Intent(mContext, STrado_AuctionAcceptance.class);
                mContext.startActivity(auctionIntent);
            } else if (livenotificationList.get(pos).getSupplierStatus().equalsIgnoreCase("PaymentPending")) {
                SharedPreferences sharedPreferences = mContext.getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("AuctionID", livenotificationList.get(pos).getAuctionID().toString());
                editor.putString("AuctionCode", livenotificationList.get(pos).getAuctionCode().toString());
                editor.commit();
                Intent paymentIntent = new Intent(mContext, STrado_Payment.class);
                mContext.startActivity(paymentIntent);
            }
            Arrays.fill(selected, false);
            selected[pos] = true;
            notifyDataSetChanged();
        }
    }

    public STrado_LiveNotification_Recycler(Context context, List<STrado_LiveNotificationDataSet> listDetails) {
        this.livenotificationList = listDetails;
        this.mContext = context;
        sTradoDB = new STradoDB(mContext);
        selected = new boolean[livenotificationList.size()];
        Arrays.fill(selected, false);
    }


    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    private void handleListener(final ViewHolder holderNew, final int position) {

        if (selected[position]) {
            holderNew.layoutRowColor.setBackgroundColor(ContextCompat.getColor(mContext, R.color.shadow));
        } else {
            holderNew.layoutRowColor.setBackgroundColor(Color.WHITE);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_customlivenotification_row, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder personViewHolder, final int i) {

        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        personViewHolder.txtNegotiationCode.setTypeface(tf);
        personViewHolder.txtNegotiationStatus.setTypeface(tf);

        final STrado_LiveNotificationDataSet currentInfo = livenotificationList.get(i);
        personViewHolder.txtNegotiationCode.setText(currentInfo.getAuctionCode());
        String status = sTradoDB.getNegotiationStatus(currentInfo.getAuctionCode());
        personViewHolder.txtNegotiationStatus.setText(status);
        personViewHolder.bindData(currentInfo);
        handleListener(personViewHolder, i);
        if (livenotificationList.get(i).getSupplierStatus().equalsIgnoreCase("Accepted")) {
            personViewHolder.txtNegotiationStatus.setText("Activated");
            personViewHolder.txtNegotiationStatus.setTextColor(ContextCompat.getColor(mContext, R.color.darkgreen));
        }
    }

    @Override
    public void onViewAttachedToWindow(ViewHolder holder) {
        int pos = holder.getAdapterPosition();
        STrado_LiveNotificationDataSet currentInfo = livenotificationList.get(pos);
        if (currentInfo.getIsStarted().equalsIgnoreCase("true")) {
            holder.refreshTime(currentInfo.getEndTimeStamp() - currentInfo.getServerTimeStamps());
        }
    }

    @Override
    public void onViewDetachedFromWindow(ViewHolder holder) {
        holder.getCvCountdownView().stop();
    }

    @Override
    public int getItemCount() {
        return livenotificationList.size();
    }


}