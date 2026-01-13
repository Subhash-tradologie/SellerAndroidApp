package com.tradologie.supplier.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;



import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.My_Accounts;
import com.tradologie.supplier.activity.UploadStatusDelegate;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.localstorage.FileUtils;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.Document_Download_Service;
import com.tradologie.supplier.utils.SessionManager;
import com.tradologie.supplier.utils.Utility;

import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.data.UploadNotificationConfig;
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;



import cz.msebera.android.httpclient.Header;
import org.json.JSONException;
import org.json.JSONObject;


public class LegalDocuments extends Fragment implements View.OnClickListener {

    private static final String TAG = "FileChooser";
    String filepath = "";
    String mimeTypes = "";
    String fileExt = "";
    String fileName = "";

    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    STradoDB sTradoDB;
    String Token;
    String VenderID;

    CustomSwipeRefresh mSwipeRefreshLayout;
    private static final int REQUEST_CODE = 11001;
    private LinearLayout layoutDownloadSellertAgreement;
    private LinearLayout layoutDownloadPrivacyAgreement;
    private Button btnSave;

    private CheckBox chkSellerAgreement;
    private CheckBox chkPrivacyAgreement;

    private TextView txtUploadFile;
    private TextView noFileSelected;
    private TextView DownloadUploadedSellerDoc;

    private boolean downloadActive = true;
    String SellerAgreement;
    String PrivacyAgreement;
    String SellerFileName;
    String SellerSubmitDocUrl;

    Activity activity;

    public static LegalDocuments newInstance() {
        Bundle args = new Bundle();
        LegalDocuments fragment = new LegalDocuments();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        activity = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_legal_documents, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        /*final SpannableString spannedDesc = new SpannableString("This is the sample app for TapTargetView");
        spannedDesc.setSpan(new UnderlineSpan(),0,0,0);*/

        layoutDownloadSellertAgreement = view.findViewById(R.id.layoutDownloadSellertAgreement);
        layoutDownloadSellertAgreement.setOnClickListener(this);
        layoutDownloadPrivacyAgreement = view.findViewById(R.id.layoutDownloadPrivacyAgreement);
        layoutDownloadPrivacyAgreement.setOnClickListener(this);
        btnSave = view.findViewById(R.id.btnSave);
        btnSave.setOnClickListener(this);

        DownloadUploadedSellerDoc = view.findViewById(R.id.DownloadUploadedSellerDoc);
        DownloadUploadedSellerDoc.setOnClickListener(this);


        chkSellerAgreement = view.findViewById(R.id.chkSellerAgreement);
        chkPrivacyAgreement = view.findViewById(R.id.chkPrivacyAgreement);

        txtUploadFile = view.findViewById(R.id.txtUploadFile);
        txtUploadFile.setOnClickListener(this);
        noFileSelected = view.findViewById(R.id.noFileSelected);

        mSwipeRefreshLayout = (CustomSwipeRefresh) view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getAgreement();
            }
        });

        getAgreement();

    }

    private void getAgreement() {
        if (activity != null && isAdded()) {
            if (mSwipeRefreshLayout != null) {
                mSwipeRefreshLayout.setRefreshing(true);
            }

            String uploadUrl = SessionManager.TradoAPI + "GetAgreementFileDetail";
            RequestParams params = new RequestParams();
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            client.post(uploadUrl, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    try {
                        if (activity != null && isAdded()) {
                            success = response.getInt(TAG_SUCCESS);
                            String RegistrationStatus = response.getString("RegistrationStatus");
                            sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                JSONObject c = response.getJSONObject(TAG_DETAIL);
                                String VendorID = c.getString("VendorID");
                                String SellerContentType = c.getString("SellerContentType");
                                String SellerExtType = c.getString("SellerExtType");

                                SellerFileName = c.getString("SellerFileName");
                                SellerSubmitDocUrl = c.getString("SellerSubmitDocUrl");

                                if (!SellerSubmitDocUrl.isEmpty()) {
                                    DownloadUploadedSellerDoc.setVisibility(View.VISIBLE);
                                }
                                String IsSellerAgreement = c.getString("IsSellerAgreement");
                                String IsPrivacyAgreement = c.getString("IsPrivacyAgreement");

                                SellerAgreement = c.getString("SellerAgreement");
                                PrivacyAgreement = c.getString("PrivacyAgreement");

                                if (IsSellerAgreement.equalsIgnoreCase("1")) {
                                    chkSellerAgreement.setChecked(true);
                                }
                                if (IsPrivacyAgreement.equalsIgnoreCase("1")) {
                                    chkPrivacyAgreement.setChecked(true);
                                }
                            }

                            if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                                mSwipeRefreshLayout.setRefreshing(false);
                            }
                        }

                    } catch (JSONException e) {

                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                            mSwipeRefreshLayout.setRefreshing(false);
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }


    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.layoutDownloadSellertAgreement) {
    if (!SellerAgreement.isEmpty()) {
        String DocNamewithExt = SellerAgreement.substring(SellerAgreement.lastIndexOf("/"), SellerAgreement.length()).trim();
        downloadingFile(DocNamewithExt, SellerAgreement);
    }
} else if (v.getId() == R.id.layoutDownloadPrivacyAgreement) {
    if (!PrivacyAgreement.isEmpty()) {
        String DocNamewithExt = PrivacyAgreement.substring(PrivacyAgreement.lastIndexOf("/"), PrivacyAgreement.length()).trim();
        downloadingFile(DocNamewithExt, PrivacyAgreement);
    }
} else if (v.getId() == R.id.txtUploadFile) {
    selectFile();
} else if (v.getId() == R.id.DownloadUploadedSellerDoc) {
    downloadingFile(SellerFileName, SellerSubmitDocUrl);
} else if (v.getId() == R.id.btnSave) {
    validateData();
}



    }

    private void validateData() {
        if (!chkSellerAgreement.isChecked()) {
            messageToast("Please Accept the Seller Agreement");
            return;
        }

        if (!chkPrivacyAgreement.isChecked()) {
            messageToast("Please Accept the privacy Agreement");
            return;
        }

        submitData();

        if (!(mimeTypes.isEmpty() && filepath.isEmpty())) {
            fileUpload();
        }

    }

    private void submitData() {

        if (activity != null && isAdded()) {
            final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
            progressDialog.show();

            String uploadUrl = SessionManager.TradoAPI + "UpdateAgreementDetail";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);

            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("IsSellerAgreement", "1");
            params.put("IsPrivacyAgreement", "1");

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt(TAG_SUCCESS);
                            String RegistrationStatus = response.getString("RegistrationStatus");
                            sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                            String message = response.getString("message");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                messageToast("Saved Successfully");
                                My_Accounts.interchangedTab.replaceTab(7);
                            } else {
                                messageToast(message);
                            }
                        } catch (JSONException e) {

                        }

                        DialogUtil.hideProgressDialog(progressDialog);
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        DialogUtil.hideProgressDialog(progressDialog);
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void downloadingFile(String DocNamewithExt, String url) {
        try {
            boolean result = Utility.checkPermission(getActivity());
            if (result) {
                if (downloadActive) {
                    Toast.makeText(getActivity(), "Downloading...", Toast.LENGTH_LONG).show();
                    SessionManager.setDocumentUrl(getActivity(), url);
                    SessionManager.setDocumentName(getActivity(), DocNamewithExt);
                    downloadActive = false;
                    IntentFilter intentFilter = new IntentFilter();
                    intentFilter.addAction("DOWNLOAD_COMPLETE");
                    ContextCompat.registerReceiver(getActivity(), downloadReciver, intentFilter, ContextCompat.RECEIVER_EXPORTED);

                    Intent intent = new Intent(getActivity(), Document_Download_Service.class);
                    getActivity().startService(intent);
                } else {
                    Toast.makeText(getActivity(), "Download in Progress...", Toast.LENGTH_LONG).show();
                }
            }

        } catch (TypeNotPresentException e) {
            e.printStackTrace();
        }
    }

    private BroadcastReceiver downloadReciver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String status = intent.getAction();
            if (status.equals("DOWNLOAD_COMPLETE")) {
                //txtDownloadPriceList.setText("View Price List");
                downloadActive = true;
            }
        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            if (downloadReciver != null) {
                getActivity().unregisterReceiver(downloadReciver);
            }
        } catch (Exception e) {

        }
    }

    public void selectFile() {
        boolean result = Utility.checkPermission(getActivity());
        if (result) {
            showChooser();
        }
    }

    private void showChooser() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE);
        } catch (ActivityNotFoundException e) {
            // The reason for the existence of aFileChooser
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case Utility.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    selectFile();
                } else {
                    Toast.makeText(getActivity(), "Permission Denied...", Toast.LENGTH_LONG).show();
                }
                break;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_CODE:
                if (resultCode == Activity.RESULT_OK) {
                    if (data != null) {
                        final Uri uri = data.getData();
                        Log.i(TAG, "Uri = " + uri.toString());
                        try {
                            filepath = FileUtils.getPath(getActivity(), uri);
                            mimeTypes = FileUtils.getMimeType(getActivity(), uri);
                            fileExt = FileUtils.getExtension(filepath);
                            fileName = filepath.substring(filepath.lastIndexOf("/") + 1, filepath.lastIndexOf("."));
                            noFileSelected.setText(fileName);
                            if (mimeTypes == null) {
                                mimeTypes = "";
                                Toast.makeText(getActivity(), "File is not Valid...", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e("FileSelector", "File select error", e);
                        }
                    }
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void fileUpload() {
        try {
            new MultipartUploadRequest(getActivity(), SessionManager.TradoAPI + "UpdateAgreementDocument")
                    .addFileToUpload(filepath, "File") //Adding file
                    .addParameter("VendorID", VenderID)
                    .addParameter("ContentType", mimeTypes)
                    .addParameter("Extension", fileExt)
                    .addParameter("FileName", fileName)

                    .setMaxRetries(20)
                    .setBearerAuth(new UploadStatusDelegate() {
                        @Override
                        public void onProgress(Context context, UploadInfo uploadInfo) {

                        }

                        @Override
                        public void onError(Context context, UploadInfo uploadInfo, ServerResponse serverResponse, Exception exception) {

                        }

                        @Override
                        public void onCompleted(Context context, UploadInfo uploadInfo, ServerResponse serverResponse) {
                            filepath = "";
                            mimeTypes = "";
                            fileExt = "";
                            fileName = "";
                        }

                        @Override
                        public void onCancelled(Context context, UploadInfo uploadInfo) {

                        }
                    }.toString()).startUpload();

        } catch (Exception exc) {
        }
    }

    public void messageToast(String message) {
        Context context = getActivity();
        LayoutInflater inflater = getLayoutInflater();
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
