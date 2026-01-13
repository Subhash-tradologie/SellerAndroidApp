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
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.UploadStatusDelegate;
import com.tradologie.supplier.adapter.VendorDocumentsAdapter;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.localstorage.FileUtils;
import com.tradologie.supplier.other.VendorDocument_Upload;
import com.tradologie.supplier.other.Vendor_Documents;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.Document_Download_Service;
import com.tradologie.supplier.utils.SessionManager;
import com.tradologie.supplier.utils.Utility;


import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import cz.msebera.android.httpclient.Header;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * A simple {@link Fragment} subclass.
 */
public class Documents extends Fragment implements VendorDocument_Upload {

    private static final String TAG = "FileChooser";
    private static final int REQUEST_CODE_DOCUMENT = 2050;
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
    JSONArray details;
    ProgressDialog dialog;
    CustomSwipeRefresh mSwipeRefreshLayout;
    List<Vendor_Documents> documentLists;
    VendorDocumentsAdapter adapter;
    private RecyclerView rvVendorDocuments;
    boolean downloadActive = true;
    TextView txtFileName;
    int holderPos;

    Activity activity;

    public Documents() {
        // Required empty public constructor
    }

    public static Documents newInstance() {
        Documents fragment = new Documents();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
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
        return inflater.inflate(R.layout.fragment_documents, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);
        documentLists = new ArrayList<>();
        rvVendorDocuments = view.findViewById(R.id.rvVendorDocuments);
        rvVendorDocuments.setLayoutManager(new LinearLayoutManager(getActivity()));
        rvVendorDocuments.setHasFixedSize(true);

        adapter = new VendorDocumentsAdapter(getActivity(), documentLists);
        rvVendorDocuments.setAdapter(adapter);
        adapter.setOnItemClickListener(this);

        mSwipeRefreshLayout = (CustomSwipeRefresh) view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getVendorDocuments();
            }
        });

        getVendorDocuments();

    }

    private void getVendorDocuments() {
        if (activity != null && isAdded()) {
            mSwipeRefreshLayout.setRefreshing(true);
            final RequestParams requestParams = new RequestParams();
            String uploadWebsite = SessionManager.TradoAPI + "VendorDocumentDetail";
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            requestParams.put("Token", Token);
            requestParams.put("VendorID", VenderID);

            client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            String RegistrationStatus = response.getString("RegistrationStatus");
                            sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                            documentLists.clear();
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                documentLists.addAll(parseJson(response));
                                if (adapter != null) {
                                    adapter.notifyDataSetChanged();
                                }
                            }

                            if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                                mSwipeRefreshLayout.setRefreshing(false);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                            mSwipeRefreshLayout.setRefreshing(false);
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }

    private List<Vendor_Documents> parseJson(JSONObject response) {
        List<Vendor_Documents> docList = new ArrayList<>();
        try {
            details = response.getJSONArray(TAG_DETAIL);
            for (int i = 0; i < details.length(); i++) {
                JSONObject c = details.getJSONObject(i);
                String VendorDocumentID = c.getString("VendorDocumentID");
                String VendorID = c.getString("VendorID");
                String DocumentTypeID = c.getString("DocumentTypeID");
                String DocumentName = c.getString("DocumentName");
                String DocumentType = c.getString("DocumentType");
                String VendorDocument = c.getString("VendorDocument");
                String VendorDocumentURL = c.getString("VendorDocumentURL");
                String Filename = c.getString("Filename");
                String VendorDocumentType = c.getString("VendorDocumentType");
                String VendorContentType = c.getString("VendorContentType");
                String Description = c.getString("Description");
                Vendor_Documents vendorDocument = new Vendor_Documents(VendorDocumentID, VendorID, DocumentTypeID, DocumentName, DocumentType, VendorDocument, VendorDocumentURL, Filename,
                        VendorDocumentType, VendorContentType, Description);
                docList.add(vendorDocument);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return docList;
    }


    @Override
    public void downloadDocuments(int position, String DocumentName, String documentExt, String documentUrl) {
        downloadingFile(DocumentName + documentExt, documentUrl);
    }

    @Override
    public void uploadDocument(int pos, TextView noFileChoose) {
        holderPos = pos;
        txtFileName = noFileChoose;
        selectFile();
    }

    public void selectFile() {
        boolean result = Utility.checkPermission(getActivity());
        if (result) {
            showChooserFile();
        }
    }

    private void showChooserFile() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE_DOCUMENT);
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
            case REQUEST_CODE_DOCUMENT:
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
                                txtFileName.setText(fileName);
                                fileUpload(SessionManager.TradoAPI + "UpdateVendorDocument");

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
                        .addParameter("VendorDocumentID", documentLists.get(holderPos).getVendorDocumentID())
                        .addParameter("ContentType", mimeTypes)
                        .addParameter("Extension", fileExt)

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
                                getVendorDocuments();
                            }

                            @Override
                            public void onCancelled(Context context, UploadInfo uploadInfo) {

                            }
                        }.toString()).startUpload();
            }
        } catch (Exception exc) {
        }
    }


    private void downloadingFile(String docName, String documentUrl) {
        try {
            boolean result = Utility.checkPermission(getActivity());
            if (result) {
                if (downloadActive) {
                    Toast.makeText(getActivity(), "Downloading...", Toast.LENGTH_LONG).show();
                    SessionManager.setDocumentUrl(getActivity(), documentUrl);
                    SessionManager.setDocumentName(getActivity(), docName);
                    downloadActive = false;
                    IntentFilter intentFilter = new IntentFilter();
                    intentFilter.addAction("DOWNLOAD_COMPLETE");
                    getActivity().registerReceiver(downloadReciver, intentFilter);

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
}
