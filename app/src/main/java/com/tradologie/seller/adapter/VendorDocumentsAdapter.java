package com.tradologie.supplier.adapter;

import android.app.Activity;
import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Spannable;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.My_Accounts;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.VendorDocument_Upload;
import com.tradologie.supplier.other.Vendor_Documents;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * Created by android on 03/05/18.
 */

public class VendorDocumentsAdapter extends RecyclerView.Adapter<VendorDocumentsAdapter.ViewHolder> {

    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    STradoDB sTradoDB;
    String Token;
    String VenderID;

    Context mContext;
    List<Vendor_Documents> documentList;
    VendorDocument_Upload uploadDownloadDoc;

    public VendorDocumentsAdapter(Context context, List<Vendor_Documents> documentList) {
        this.mContext = context;
        this.documentList = documentList;
        sTradoDB = new STradoDB(context);
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_vendor_documents, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        Vendor_Documents item = documentList.get(position);

        holder.documentType.setText(item.getDocumentName());
        holder.description.setText(item.getDescription());

        String fileName = item.getFilename();
        if (!fileName.isEmpty()) {
            holder.documentName.setVisibility(View.VISIBLE);
            holder.documentName.setMovementMethod(LinkMovementMethod.getInstance());
            holder.documentName.setText(fileName, TextView.BufferType.SPANNABLE);
            Spannable spannable = (Spannable) holder.documentName.getText();
            ClickableSpan span = new ClickableSpan() {
                @Override
                public void onClick(View widget) {

                }
            };
            spannable.setSpan(span, 0, fileName.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else {
            holder.documentName.setVisibility(View.GONE);
        }

        holder.txtSelectDocument.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (uploadDownloadDoc != null) {
                    uploadDownloadDoc.uploadDocument(holder.getAdapterPosition(), holder.noFileChoose);
                }
            }
        });

        holder.imgDesSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveVendorDescription(holder.description.getText().toString(), documentList.get(holder.getAdapterPosition()).getVendorDocumentID(),
                        documentList.get(holder.getAdapterPosition()).getDocumentTypeID());
            }
        });

    }

    @Override
    public int getItemCount() {
        return documentList.size();
    }

    public void setOnItemClickListener(VendorDocument_Upload uploadDownloadDoc) {
        this.uploadDownloadDoc = uploadDownloadDoc;
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private ImageView imgDesSave;
        private TextView documentType;
        private EditText description;
        private TextView documentName;
        private TextView txtSelectDocument;
        private TextView noFileChoose;

        public ViewHolder(View itemView) {
            super(itemView);
            imgDesSave = itemView.findViewById(R.id.imgDesSave);
            documentType = itemView.findViewById(R.id.documentType);
            description = itemView.findViewById(R.id.description);
            documentName = itemView.findViewById(R.id.documentName);
            documentName.setOnClickListener(this);
            txtSelectDocument = itemView.findViewById(R.id.txtSelectDocument);
            noFileChoose = itemView.findViewById(R.id.noFileChoose);
            //txtSelectDocument.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {

            if (v.getId() == documentName.getId()) {
                if (uploadDownloadDoc != null) {
                    uploadDownloadDoc.downloadDocuments(getAdapterPosition(), documentList.get(getAdapterPosition()).getDocumentName(),
                            documentList.get(getAdapterPosition()).getVendorDocumentType(), documentList.get(getAdapterPosition()).getVendorDocumentURL());
                }
            }
        }
    }

    private void saveVendorDescription(String description, String vendorDocumentID, String documentID) {
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "SaveVendorDocumentDetail";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        requestParams.put("Token", Token);
        requestParams.put("VendorID", VenderID);
        requestParams.put("VendorDocumentID", vendorDocumentID);
        requestParams.put("DocumentTypeID", documentID);
        requestParams.put("Description", description);

        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    success = response.getInt("success");
                    if (success == Integer.parseInt(mContext.getResources().getString(R.string.successvalue))) {
                        String RegistrationStatus = response.getString("RegistrationStatus");
                        sTradoDB.updateRegistrationStatus(VenderID,RegistrationStatus);
                        My_Accounts.interchangedTab.replaceTab(5);
                        messageToast("Saved");
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);

            }

        });
    }

    public void messageToast(String message) {
        Context context = mContext;
        LayoutInflater inflater = ((Activity) mContext).getLayoutInflater();
        View customToastroot = inflater.inflate(R.layout.customtoast, null);
        TextView toastMessage = customToastroot.findViewById(R.id.txtToastMessage);
        toastMessage.setText(message);

        Toast customtoast = new Toast(context);
        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_SHORT);
        customtoast.show();
    }
}
