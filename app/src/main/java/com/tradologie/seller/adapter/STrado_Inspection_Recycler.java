package com.tradologie.supplier.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.STrado_InspectionData;

import java.util.List;

/**
 * Created by designer3 on 6/20/2017.
 */

public class STrado_Inspection_Recycler extends RecyclerView.Adapter<STrado_Inspection_Recycler.ViewHolder> {
    List<STrado_InspectionData> inspectionList;
    Context mContext;
    private String fontPath;

    public STrado_Inspection_Recycler(Context context, List<STrado_InspectionData> inspectionList) {
        this.inspectionList = inspectionList;
        this.mContext = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.strado_inspectioncustom_row, viewGroup, false);
        ViewHolder pvh = new ViewHolder(v);
        return pvh;
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        fontPath = "fonts/opensans_regular.ttf";
        Typeface tf = Typeface.createFromAsset(mContext.getAssets(), fontPath);
        holder.txtInspectionFileName.setTypeface(tf);
        holder.txtRemark.setTypeface(tf);
        final STrado_InspectionData current = inspectionList.get(position);
        holder.txtInspectionFileName.setText("click here to see "+current.getFileName()+current.getFileExt());
        holder.txtRemark.setText(current.getRemark());

        holder.txtInspectionFileName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse(current.getDocumentUrl()));
                mContext.startActivity(Intent.createChooser(i, "Choose Browser"));

            }
        });
    }

    @Override
    public int getItemCount() {
        return inspectionList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtInspectionFileName;
        private TextView txtRemark;


        public ViewHolder(View itemView) {
            super(itemView);
            txtInspectionFileName = (TextView) itemView.findViewById(R.id.txtInspectionFileName);
            txtRemark = (TextView) itemView.findViewById(R.id.txtRemark);
        }
    }
}
