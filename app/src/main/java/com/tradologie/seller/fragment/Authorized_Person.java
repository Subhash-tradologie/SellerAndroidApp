package com.tradologie.supplier.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.My_Accounts;
import com.tradologie.supplier.activity.UploadStatusDelegate;
import com.tradologie.supplier.adapter.AuthorizationAdapter;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.localstorage.FileUtils;
import com.tradologie.supplier.other.AuthorizationModel;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;
import com.tradologie.supplier.utils.Utility;

import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.data.UploadNotificationConfig;
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;



import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;

public class Authorized_Person extends Fragment implements View.OnClickListener, AuthorizationAdapter.UpdateAuthorizationDetail {

    private static final String TAG = "Authorized_Person";
    private static final int REQUEST_CODE_AUTHORIZATION = 2060;

    private String filepath = "";
    private String mimeTypes = "";
    private String fileExt = "";
    private String fileName = "";

    private CustomSwipeRefresh mSwipeRefreshLayout;
    private String TAG_SUCCESS;
    private String TAG_DETAIL;
    private int success;

    private STradoDB sTradoDB;
    private String Token;
    private String VenderID;
    private JSONArray details;

    private EditText p_nameText;
    private EditText emailText;
    private EditText edit_Mobile;
    private EditText edit_Designation;
    private Button btnSubmit;
    private TextView mYes;
    private TextView mNO;
    private int mSeclelcted = 1;

    private TextView txtSelectAuthorizationDocument;
    private TextView noFileChoose;

    private ArrayList<AuthorizationModel> authorizationList;
    private AuthorizationAdapter adapter;
    private RecyclerView rvAuthorization;

    private LinearLayout addNewAuthorization;
    private LinearLayout layoutAuthorizationVisiblity;
    private String authorizedPersonID = "0";

    private Activity activity;

    public Authorized_Person() {
        // Required empty public constructor
    }

    public static Authorized_Person newInstance() {
        Authorized_Person fragment = new Authorized_Person();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
        activity = getActivity();

        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_authorizedperson, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        // Initialize UI
        p_nameText = view.findViewById(R.id.edit_Pname);
        emailText = view.findViewById(R.id.edit_email);
        edit_Mobile = view.findViewById(R.id.edit_mobile);
        edit_Designation = view.findViewById(R.id.edit_Designation);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);
        mNO = view.findViewById(R.id.mNO);
        mNO.setOnClickListener(this);
        mYes = view.findViewById(R.id.mYes);
        mYes.setOnClickListener(this);
        txtSelectAuthorizationDocument = view.findViewById(R.id.txtSelectAuthorizationDocument);
        txtSelectAuthorizationDocument.setOnClickListener(this);
        noFileChoose = view.findViewById(R.id.noFileChoose);

        rvAuthorization = view.findViewById(R.id.rvAuthorization);
        rvAuthorization.setLayoutManager(new LinearLayoutManager(getActivity()));
//        rvAuthorization.setHasFixedSize(true);

        addNewAuthorization = view.findViewById(R.id.addNewAuthorization);
        addNewAuthorization.setOnClickListener(this);
        layoutAuthorizationVisiblity = view.findViewById(R.id.layoutAuthorizationVisiblity);

        mSwipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(() -> {
            getAuthorizePersonList();
            clearFillData();
        });

        getAuthorizePersonList();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.mYes) {
            mSeclelcted = 1;
            mYes.setBackgroundResource(R.drawable.rectangle_green);
            mNO.setBackgroundResource(R.drawable.rectangle_shadow);
        } else if (v.getId() == R.id.mNO) {
            mSeclelcted = 0;
            mYes.setBackgroundResource(R.drawable.rectangle_shadow);
            mNO.setBackgroundResource(R.drawable.rectangle_red);
        } else if (v.getId() == R.id.btnSubmit) {
            addnewAuthorization();
        } else if (v.getId() == R.id.txtSelectAuthorizationDocument) {
            selectFile();
        } else if (v.getId() == R.id.addNewAuthorization) {
            visibleLayout();
        }

    }

    private void addnewAuthorization() {
        if (!validate()) return;

        String p_name = p_nameText.getText().toString().trim();
        String email = emailText.getText().toString().trim();
        String mobile = edit_Mobile.getText().toString().trim();
        String designation = edit_Designation.getText().toString().trim();
        submitData(p_name, email, mobile, designation);
    }

    private void submitData(String pName, String eMail, String mobileNo, String designation) {
        final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
        progressDialog.show();

        if (activity != null && isAdded()) {
            String uploadUrl = SessionManager.TradoAPI + "SaveAuthorizePersonDetail";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);

            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("PersonName", pName);
            params.put("Email", eMail);
            params.put("Mobile", mobileNo);
            params.put("Designation", designation);
            params.put("Priority", "1");
            params.put("IsActive", mSeclelcted);
            params.put("AuthorizedPersonID", authorizedPersonID);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            String registrationStatus = response.getString("RegistrationStatus");
                            sTradoDB.updateRegistrationStatus(VenderID, registrationStatus);
                            String message = response.getString("message");
                            String authorizedPersonIDResponse = response.getString("AuthorizedPersonID");

                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                clearFillData();
                                parseJSON(response);
                                messageToast("Saved Successfully");

                                if (!mimeTypes.isEmpty() && !filepath.isEmpty()) {
                                    fileUpload(authorizedPersonIDResponse, SessionManager.TradoAPI + "UpdateAuthorizeDocument");
                                }
                                My_Accounts.interchangedTab.replaceTab(6);
                            } else {
                                messageToast(message);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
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

    private void getAuthorizePersonList() {
        if (activity != null && isAdded()) {
            if (mSwipeRefreshLayout != null) mSwipeRefreshLayout.setRefreshing(true);

            String uploadUrl = SessionManager.TradoAPI + "GetAuthorizePersonList";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);

            params.put("Token", Token);
            params.put("VendorID", VenderID);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt(TAG_SUCCESS);
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                parseJSON(response);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        if (mSwipeRefreshLayout != null) mSwipeRefreshLayout.setRefreshing(false);
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    if (activity != null && isAdded()) {
                        if (mSwipeRefreshLayout != null) mSwipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void parseJSON(JSONObject response) {
        try {
            authorizationList = new ArrayList<>();
            details = response.getJSONArray(TAG_DETAIL);
            for (int i = 0; i < details.length(); i++) {
                JSONObject c = details.getJSONObject(i);
                AuthorizationModel model = new AuthorizationModel(
                        c.getString("AuthorizedPersonID"),
                        c.getString("VendorID"),
                        c.getString("AuthorizePersonName"),
                        c.getString("Designation"),
                        c.getString("MobileNo"),
                        c.getString("EmailID"),
                        c.getString("Priority"),
                        c.getString("IsActive")
                );
                authorizationList.add(model);
            }

            adapter = new AuthorizationAdapter(getActivity(), authorizationList);
            rvAuthorization.setAdapter(adapter);
            adapter.setOnEditListener(this);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public boolean validate() {
        boolean valid = true;

        if (p_nameText.getText().toString().trim().length() < 3) {
            p_nameText.setError("at least 3 characters");
            valid = false;
        } else p_nameText.setError(null);

        if (!Patterns.EMAIL_ADDRESS.matcher(emailText.getText().toString().trim()).matches()) {
            emailText.setError("enter a valid email address");
            valid = false;
        } else emailText.setError(null);

        if (!Patterns.PHONE.matcher(edit_Mobile.getText().toString().trim()).matches() ||
                edit_Mobile.getText().toString().trim().length() < 10) {
            edit_Mobile.setError("enter a valid mobile number");
            valid = false;
        } else edit_Mobile.setError(null);

        if (edit_Designation.getText().toString().trim().length() < 3) {
            edit_Designation.setError("at least 3 characters");
            valid = false;
        } else edit_Designation.setError(null);

        return valid;
    }

    public void selectFile() {
        if (Utility.checkPermission(getActivity())) showChooserFile();
    }

    private void showChooserFile() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE_AUTHORIZATION);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getActivity(), "No file chooser found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_CODE_AUTHORIZATION && resultCode == Activity.RESULT_OK && data != null) {
            try {
                Uri uri = data.getData();
                filepath = FileUtils.getPath(getActivity(), uri);
                mimeTypes = FileUtils.getMimeType(getActivity(), uri);
                fileExt = FileUtils.getExtension(filepath);
                fileName = filepath.substring(filepath.lastIndexOf("/") + 1, filepath.lastIndexOf("."));

                if (mimeTypes == null || filepath.isEmpty()) {
                    Toast.makeText(getActivity(), "File is not valid", Toast.LENGTH_SHORT).show();
                } else {
                    noFileChoose.setText(fileName);
                }
            } catch (Exception e) {
                Log.e(TAG, "File select error", e);
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void fileUpload(String authorizedPersonID, String url) {
        try {
            new MultipartUploadRequest(getActivity(), url)
                    .addFileToUpload(filepath, "File")
                    .addParameter("AuthorizedPersonID", authorizedPersonID)
                    .addParameter("ContentType", mimeTypes)
                    .addParameter("Extension", fileExt)
                    .setMaxRetries(20)
                    .setBearerAuth(new UploadStatusDelegate() {
                        @Override
                        public void onProgress(Context context, UploadInfo uploadInfo) { }

                        @Override
                        public void onError(Context context, UploadInfo uploadInfo, ServerResponse serverResponse, Exception exception) {
                            Toast.makeText(context, "Upload error", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onCompleted(Context context, UploadInfo uploadInfo, ServerResponse serverResponse) {
                            filepath = mimeTypes = fileExt = fileName = "";
                        }

                        @Override
                        public void onCancelled(Context context, UploadInfo uploadInfo) {
                            Toast.makeText(context, "Upload cancelled", Toast.LENGTH_SHORT).show();
                        }
                    }.toString())
                    .startUpload();
        } catch (Exception e) {
            Log.e(TAG, "File upload error", e);
        }
    }

    @Override
    public void updateAuthorization(int index) {
        visibleLayout();
        AuthorizationModel item = authorizationList.get(index);

        authorizedPersonID = item.getAuthorizedPersonID();
        p_nameText.setText(item.getAuthorizePersonName());
        emailText.setText(item.getEmailID());
        edit_Mobile.setText(item.getMobileNo());
        edit_Designation.setText(item.getDesignation());

        if ("1".equals(item.getIsActive())) {
            mSeclelcted = 1;
            mYes.setBackgroundResource(R.drawable.rectangle_green);
            mNO.setBackgroundResource(R.drawable.rectangle_shadow);
        } else {
            mSeclelcted = 0;
            mYes.setBackgroundResource(R.drawable.rectangle_shadow);
            mNO.setBackgroundResource(R.drawable.rectangle_red);
        }
    }

    private void clearFillData() {
        p_nameText.setText("");
        emailText.setText("");
        edit_Mobile.setText("");
        edit_Designation.setText("");
    }

    public void visibleLayout() {
        try {
            Animation animationFadeIn = AnimationUtils.loadAnimation(getActivity(), R.anim.transition_fade_in);
            layoutAuthorizationVisiblity.setVisibility(View.VISIBLE);
            layoutAuthorizationVisiblity.startAnimation(animationFadeIn);
        } catch (Exception e) {
            layoutAuthorizationVisiblity.setVisibility(View.VISIBLE);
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
        customtoast.setGravity(Gravity.CENTER, 0, 0);
        customtoast.setDuration(Toast.LENGTH_SHORT);
        customtoast.show();
    }
}
