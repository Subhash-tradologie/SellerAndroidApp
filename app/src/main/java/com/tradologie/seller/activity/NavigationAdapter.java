package com.tradologie.supplier.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.interfaces.Information;
import com.tradologie.supplier.interfaces.ItemClickListener;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;


public class NavigationAdapter extends RecyclerView.Adapter<NavigationAdapter.MyViewHolder> {
    private LayoutInflater inflater;
    List<Information> data = Collections.emptyList();
    private Context context;
    private ItemClickListener clickListener;
    SharedPreferences sharedPreferences;
    private final boolean[] selected;
    private boolean callFirstTime = false;

    public NavigationAdapter(Context context, List<Information> data) {
        inflater = LayoutInflater.from(context);
        this.data = data;
        this.context = context;
        selected = new boolean[data.size()];
        Arrays.fill(selected, false);
    }


    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = inflater.inflate(R.layout.drawer_item_row, viewGroup, false);
        MyViewHolder holder = new MyViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder viewHolder, int pos) {
        Information current = data.get(pos);
        viewHolder.title.setText(current.title);
        viewHolder.icon.setImageResource(current.iconId);
        if (callFirstTime == false) {
            Arrays.fill(selected, false);
            selected[0] = true;
            callFirstTime = true;
        } else {

        }
        handleListener(viewHolder, pos);
    }

    private void handleListener(final MyViewHolder holderNew, final int position) {

        if (selected[position]) {
            holderNew.layoutRow.setBackgroundColor(ContextCompat.getColor(context, R.color.shadow));
        } else {
            holderNew.layoutRow.setBackgroundColor(Color.WHITE);
        }
    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.clickListener = itemClickListener;
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView title;
        ImageView icon;
        LinearLayout layoutRow;

        public MyViewHolder(View itemView) {
            super(itemView);
            itemView.setOnClickListener(this);
            title = (TextView) itemView.findViewById(R.id.textViewName);
            icon = (ImageView) itemView.findViewById(R.id.listIcon);
            layoutRow = (LinearLayout) itemView.findViewById(R.id.layoutRow);
        }

        @Override
        public void onClick(View v) {
            if (clickListener != null) clickListener.onClick(v, getAdapterPosition());
            int pos = getAdapterPosition();
            Arrays.fill(selected, false);
            selected[pos] = true;
            notifyDataSetChanged();
        }
    }
}
