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



import android.text.Spannable;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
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
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;



import cz.msebera.android.httpclient.Header;
import org.json.JSONException;
import org.json.JSONObject;


public class Information extends Fragment implements View.OnClickListener {

    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;

    CustomSwipeRefresh mSwipeRefreshLayout;
    private static final String TAG = "FileChooser";
    private static final int REQUEST_CODE_VENDOR = 8888;
    private static final int REQUEST_CODE_BROUCHER = 8889;
    String filepath = "";
    String mimeTypes = "";
    String fileExt = "";
    String fileName = "";

    private EditText editVendorName;
    private EditText editAnnualturnOver;
    private EditText editEstablishment;
    private EditText editCertifications;
    private EditText editAreaOfOperation;
    private EditText editDescription;
    private ImageView vendorLogo;
    private TextView txtSelectVendorLogo;
    private TextView noVenderSelected;
    private TextView txtSelectBrochure;
    private TextView noBrochureSelected;
    private TextView txtVendorCode;
    private TextView BrochureFileName;

    private TextView mYes;
    private TextView mNO;
    private boolean mSeclelcted = false;
    private TextView tYes;
    private TextView tNO;
    private boolean tSelected = false;
    private Button btnSubmit;

    STradoDB sTradoDB;
    String Token;
    String VenderID;
    boolean downloadActive = true;
    String VendorDocumentUrl = "";
    Activity activity;


    public static Information newInstance() {
        Bundle args = new Bundle();
        Information fragment = new Information();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        Log.d("INFO", "ocCreate");
        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        activity = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d("INFO", "onCreateView");
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_information, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        editVendorName = view.findViewById(R.id.editVendorName);
        editAnnualturnOver = view.findViewById(R.id.editAnnualturnOver);
        editEstablishment = view.findViewById(R.id.editEstablishment);
        editCertifications = view.findViewById(R.id.editCertifications);
        editAreaOfOperation = view.findViewById(R.id.editAreaOfOperation);
        editDescription = view.findViewById(R.id.editDescription);
        vendorLogo = view.findViewById(R.id.vendorLogo);
        txtSelectVendorLogo = view.findViewById(R.id.txtSelectVendorLogo);
        txtSelectVendorLogo.setOnClickListener(this);
        noVenderSelected = view.findViewById(R.id.noVenderSelected);
        txtSelectBrochure = view.findViewById(R.id.txtSelectBrochure);
        txtSelectBrochure.setOnClickListener(this);
        BrochureFileName = view.findViewById(R.id.BrochureFileName);
        BrochureFileName.setOnClickListener(this);
        noBrochureSelected = view.findViewById(R.id.noBrochureSelected);
        txtVendorCode = view.findViewById(R.id.txtVendorCode);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);

        mNO = view.findViewById(R.id.mNO);
        mNO.setOnClickListener(this);
        mYes = view.findViewById(R.id.mYes);
        mYes.setOnClickListener(this);
        tYes = view.findViewById(R.id.tYes);
        tYes.setOnClickListener(this);
        tNO = view.findViewById(R.id.tNO);
        tNO.setOnClickListener(this);

        mSwipeRefreshLayout = (CustomSwipeRefresh) view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getSupplierInfo();
            }
        });

        getSupplierInfo();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.mYes) {
            mSeclelcted = true;
            mYes.setBackgroundResource(R.drawable.rectangle_green);
            mNO.setBackgroundResource(R.drawable.rectangle_shadow);
        } else if (v.getId() == R.id.mNO) {
            mSeclelcted = false;
            mYes.setBackgroundResource(R.drawable.rectangle_shadow);
            mNO.setBackgroundResource(R.drawable.rectangle_red);
        } else if (v.getId() == R.id.tYes) {
            tSelected = true;
            tYes.setBackgroundResource(R.drawable.rectangle_green);
            tNO.setBackgroundResource(R.drawable.rectangle_shadow);
        } else if (v.getId() == R.id.tNO) {
            tSelected = false;
            tYes.setBackgroundResource(R.drawable.rectangle_shadow);
            tNO.setBackgroundResource(R.drawable.rectangle_red);
        } else if (v.getId() == R.id.txtSelectVendorLogo) {
            selectFileVendorLogo();
        } else if (v.getId() == R.id.txtSelectBrochure) {
            selectFileBrochure();
        } else if (v.getId() == R.id.btnSubmit) {
            submitData();
        }
    }


    private void getSupplierInfo() {
        if (isAdded()) {
            if (mSwipeRefreshLayout != null) {
                mSwipeRefreshLayout.setRefreshing(true);
            }

            String uploadUrl = SessionManager.TradoAPI + "GetInformation";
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
                            success = response.getInt("success");
                            String RegistrationStatus = response.getString("RegistrationStatus");
                            sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                JSONObject obj = response.getJSONObject(TAG_DETAIL);
                                String VendorName = obj.getString("VendorName");
                                String VendorCode = obj.getString("VendorCode");
                                String AnnualTurnover = obj.getString("AnnualTurnOver");
                                String YearOE = obj.getString("YearOfEstablishment");
                                String Certification = obj.getString("Certifications");
                                String AreaOfOperation = obj.getString("AreaOfOperation");
                                String Description = obj.getString("VendorDescription");
                                String VendorDocumentExt = obj.getString("VendorDocumentExt");
                                // boolean Manufacturer= obj.getBoolean("");
                                //boolean Trader = obj.getBoolean("");
                                String VendorDocument = obj.getString("VendorDocument");
                                String VendorLogo = obj.getString("VendorLogoImageUrl");
                                VendorDocumentUrl = obj.getString("VendorDocumentUrl");
                                setDataToView(VendorName, VendorCode, AnnualTurnover, YearOE, Certification, AreaOfOperation, Description, VendorLogo, VendorDocument + VendorDocumentExt);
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

    private void setDataToView(String vendorName, String vendorCode, String annualTurnover, String yearOE, String certification, String areaOfOperation,
                               String description, String vendorLogos, final String VendorDocument) {
        if (activity != null && isAdded()) {
            editVendorName.setText(vendorName);
            editAnnualturnOver.setText(annualTurnover);
            editEstablishment.setText(yearOE);
            editCertifications.setText(certification);
            editAreaOfOperation.setText(areaOfOperation);
            editDescription.setText(description);
            txtVendorCode.setText(vendorCode);

            Glide.with(getContext().getApplicationContext()).load(vendorLogos).apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)).into(vendorLogo);

            if (!VendorDocument.isEmpty()) {
                noBrochureSelected.setVisibility(View.GONE);
                BrochureFileName.setVisibility(View.VISIBLE);

                BrochureFileName.setMovementMethod(LinkMovementMethod.getInstance());
                BrochureFileName.setText(VendorDocument, TextView.BufferType.SPANNABLE);
                Spannable spannable = (Spannable) BrochureFileName.getText();
                ClickableSpan span = new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        downloadingFile(VendorDocument);
                    }
                };
                spannable.setSpan(span, 0, VendorDocument.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                noBrochureSelected.setVisibility(View.VISIBLE);
                BrochureFileName.setVisibility(View.GONE);
            }
        }
    }

    private void downloadingFile(String VendorDocument) {
        try {
            boolean result = Utility.checkPermission(getActivity());
            if (result) {
                if (downloadActive) {
                    Toast.makeText(getActivity(), "Downloading...", Toast.LENGTH_LONG).show();
                    SessionManager.setDocumentUrl(getActivity(), VendorDocumentUrl);
                    SessionManager.setDocumentName(getActivity(), VendorDocument);
                    downloadActive = false;
                    IntentFilter intentFilter = new IntentFilter();
                    intentFilter.addAction("DOWNLOAD_COMPLETE");
                    ContextCompat.registerReceiver(getActivity(), downloadReciver, intentFilter, ContextCompat.RECEIVER_NOT_EXPORTED);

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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            if (downloadReciver != null) {
                getActivity().unregisterReceiver(downloadReciver);
            }
        } catch (Exception e) {

        }
    }

    private void submitData() {

        if (activity != null && isAdded()) {
            String vendorName = editVendorName.getText().toString();
            if (vendorName.isEmpty() || vendorName.length() < 3) {
                editVendorName.setError("at least 3 characters");
                return;
            } else {
                editVendorName.setError(null);
            }

            final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
            progressDialog.show();

            String annualTurnOver = editAnnualturnOver.getText().toString().trim();
            String establishment = editEstablishment.getText().toString().trim();
            String Certifications = editCertifications.getText().toString().trim();
            String areaOfOperation = editAreaOfOperation.getText().toString().trim();
            String description = editDescription.getText().toString().trim();

            String uploadUrl = SessionManager.TradoAPI + "SaveInformation";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);

            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("VendorName", vendorName);
            params.put("AnnualTurnover", annualTurnOver);
            params.put("YearOfEstablishment", establishment);
            params.put("Certifications", Certifications);
            params.put("AreaOfOperation", areaOfOperation);
            params.put("VendorDscription", description);

            //params.put("", mSeclelcted);
            //params.put("", tSelected);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            String message = response.getString("message");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                String RegistrationStatus = response.getString("RegistrationStatus");
                                sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);
                                messageToast("Saved Successfully");
                                My_Accounts.interchangedTab.replaceTab(2);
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


    public void selectFileVendorLogo() {
        boolean result = Utility.checkPermission(getActivity());
        if (result) {
            showChooserVendor();
        }
    }

    private void showChooserVendor() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE_VENDOR);
        } catch (ActivityNotFoundException e) {
            // The reason for the existence of aFileChooser
        }
    }

    public void selectFileBrochure() {
        boolean result = Utility.checkPermission(getActivity());
        if (result) {
            showChooserBrochure();
        }
    }

    private void showChooserBrochure() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE_BROUCHER);
        } catch (ActivityNotFoundException e) {
            // The reason for the existence of aFileChooser
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case Utility.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                } else {
                    Toast.makeText(getActivity(), "Permission Denied...", Toast.LENGTH_LONG).show();
                }
                break;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_CODE_VENDOR:
                if (resultCode == Activity.RESULT_OK) {
                    if (data != null) {
                        final Uri uri = data.getData();
                        Log.i(TAG, "Uri = " + uri.toString());
                        try {
                            filepath = FileUtils.getPath(getActivity(), uri);
                            mimeTypes = FileUtils.getMimeType(getActivity(), uri);
                            vendorLogo.setImageURI(uri);
                            fileExt = FileUtils.getExtension(filepath);
                            fileName = filepath.substring(filepath.lastIndexOf("/") + 1, filepath.lastIndexOf("."));
                            if (mimeTypes == null) {
                                mimeTypes = "";
                                Toast.makeText(getActivity(), "File is not Valid...", Toast.LENGTH_SHORT).show();
                            } else if (!filepath.isEmpty() && !mimeTypes.isEmpty() && !fileExt.isEmpty()) {
                                noVenderSelected.setText(fileName);
                                fileUpload(SessionManager.TradoAPI + "UpdateVendorLogo");

                            }
                        } catch (Exception e) {
                            Log.e("FileSelector", "File select error", e);
                        }
                    }
                }
                break;

            case REQUEST_CODE_BROUCHER:
                if (resultCode == Activity.RESULT_OK) {
                    if (data != null) {
                        final Uri uri = data.getData();
                        Log.i(TAG, "Uri = " + uri.toString());
                        try {
                            filepath = FileUtils.getPath(getActivity(), uri);
                            mimeTypes = FileUtils.getMimeType(getActivity(), uri);
                            fileExt = FileUtils.getExtension(filepath);
                            fileName = filepath.substring(filepath.lastIndexOf("/") + 1, filepath.lastIndexOf("."));
                            if (mimeTypes == null) {
                                mimeTypes = "";
                                Toast.makeText(getActivity(), "File is not Valid...", Toast.LENGTH_SHORT).show();
                            } else if (!filepath.isEmpty() && !mimeTypes.isEmpty() && !fileExt.isEmpty()) {
                                noBrochureSelected.setText(fileName);
                                fileUpload(SessionManager.TradoAPI + "UpdateVendorDoc");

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

    private void fileUpload(String url) {
        try {
            if (activity != null && isAdded()) {
                new MultipartUploadRequest(getActivity(), url)
                        .addFileToUpload(filepath, "File") //Adding file
                        .addParameter("VendorID", VenderID)
                        .addParameter("ContentType", mimeTypes)
                        .addParameter("Extension", fileExt)
                        .addParameter("VendorDocumentFileName", fileName)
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
            }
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
