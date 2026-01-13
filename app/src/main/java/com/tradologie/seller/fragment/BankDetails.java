package com.tradologie.supplier.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import androidx.appcompat.app.AlertDialog;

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
import com.tradologie.supplier.activity.STrado_Dashboard;
import com.tradologie.supplier.activity.UploadStatusDelegate;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.localstorage.FileUtils;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;
import com.tradologie.supplier.utils.Utility;

import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;

import cz.msebera.android.httpclient.Header;

import org.json.JSONException;
import org.json.JSONObject;

public class BankDetails extends Fragment implements View.OnClickListener {

    private static final String TAG = "BankDetails";
    private static final int REQUEST_CODE_FILE = 1001;

    private STradoDB sTradoDB;
    private String Token;
    private String VenderID;

    private CustomSwipeRefresh mSwipeRefreshLayout;

    private EditText editAccountName, editAccountNumber, editBankName, editBranch, editIFSCCode;
    private TextView txtUploadFile, noFileSelected;
    private ImageView imgCancelCheque;
    private Button btnSubmit;

    private String filepath = "";
    private String mimeType = "";
    private String fileExt = "";
    private String fileName = "";

    private Activity activity;

    public static BankDetails newInstance() {
        return new BankDetails();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);


        activity = getActivity();
        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bank_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editAccountName = view.findViewById(R.id.editAccountName);
        editAccountNumber = view.findViewById(R.id.editAccountNumber);
        editBankName = view.findViewById(R.id.editBankName);
        editBranch = view.findViewById(R.id.editBranch);
        editIFSCCode = view.findViewById(R.id.editIFSCCode);

        txtUploadFile = view.findViewById(R.id.txtUploadFile);
        txtUploadFile.setOnClickListener(this);

        noFileSelected = view.findViewById(R.id.noFileSelected);
        imgCancelCheque = view.findViewById(R.id.imgCancelCheque);

        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);

        mSwipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(this::getBankDetails);

        getBankDetails();
    }

    /** Fetch bank details from server */
    private void getBankDetails() {
        if (!isAdded() || activity == null) return;

        mSwipeRefreshLayout.setRefreshing(true);

        String url = SessionManager.TradoAPI + "GetBankDetail";
        RequestParams params = new RequestParams();
        params.put("Token", Token);
        params.put("VendorID", VenderID);

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);

        client.post(url, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    int success = response.getInt(getString(R.string.tagsuccess));
                    String regStatus = response.getString("RegistrationStatus");
                    sTradoDB.updateRegistrationStatus(VenderID, regStatus);

                    if (success == Integer.parseInt(getString(R.string.successvalue))) {
                        JSONObject obj = response.getJSONObject(getString(R.string.tagdetails));
                        setDataView(
                                obj.getString("AccountName"),
                                obj.getString("AccountNo"),
                                obj.getString("BankName"),
                                obj.getString("Branch"),
                                obj.getString("IFSCCode"),
                                obj.getString("DocUrl")
                        );
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                } finally {
                    mSwipeRefreshLayout.setRefreshing(false);
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(activity, getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setDataView(String accountName, String accountNo, String bankName, String branch, String ifscCode, String docUrl) {
        editAccountName.setText(accountName);
        editAccountNumber.setText(accountNo);
        editBankName.setText(bankName);
        editBranch.setText(branch);
        editIFSCCode.setText(ifscCode);

        Glide.with(requireContext())
                .load(docUrl)
                .apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.NONE))
                .into(imgCancelCheque);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.txtUploadFile) {
            selectFile();
        } else if (id == R.id.btnSubmit) {
            submitData();
        }
    }

    /** Validate user inputs */
    private boolean validate() {
        boolean valid = true;

        if (editAccountName.getText().toString().trim().length() < 3) {
            editAccountName.setError("at least 3 characters");
            valid = false;
        }

        if (editAccountNumber.getText().toString().trim().length() < 10) {
            editAccountNumber.setError("at least 10 characters");
            valid = false;
        }

        if (editBankName.getText().toString().trim().length() < 3) {
            editBankName.setError("at least 3 characters");
            valid = false;
        }

        if (editBranch.getText().toString().trim().length() < 5) {
            editBranch.setError("at least 5 characters");
            valid = false;
        }

        if (editIFSCCode.getText().toString().trim().length() < 11) {
            editIFSCCode.setError("at least 11 characters");
            valid = false;
        }

        return valid;
    }

    /** Submit bank details to server */
    private void submitData() {
        if (!isAdded()) return;

        if (!validate()) return;

        if (filepath.isEmpty() || mimeType.isEmpty()) {
            showToast("Please upload cancel cheque");
            return;
        }

        final ProgressDialog progressDialog = DialogUtil.getProgressDialog(activity);
        progressDialog.show();

        String url = SessionManager.TradoAPI + "UpdateBankDetail";
        RequestParams params = new RequestParams();
        params.put("Token", Token);
        params.put("VendorID", VenderID);
        params.put("AccountName", editAccountName.getText().toString().trim());
        params.put("AccountNumber", editAccountNumber.getText().toString().trim());
        params.put("BankName", editBankName.getText().toString().trim());
        params.put("Branch", editBranch.getText().toString().trim());
        params.put("IFSCCode", editIFSCCode.getText().toString().trim());

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);

        client.post(url, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                DialogUtil.hideProgressDialog(progressDialog);
                try {
                    int success = response.getInt(getString(R.string.tagsuccess));
                    if (success == Integer.parseInt(getString(R.string.successvalue))) {
                        String regStatus = response.getString("RegistrationStatus");
                        sTradoDB.updateRegistrationStatus(VenderID, regStatus);
                        showToast("Saved Successfully");
                        alertContinue();
                    } else {
                        showToast(response.getString("message"));
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                DialogUtil.hideProgressDialog(progressDialog);
                showToast(getString(R.string.noConnectionmessage));
            }
        });
    }

    /** Show toast with custom layout */
    private void showToast(String message) {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.customtoast, null);
        TextView toastMessage = layout.findViewById(R.id.txtToastMessage);
        toastMessage.setText(message);

        Toast toast = new Toast(activity);
        toast.setView(layout);
        toast.setGravity(Gravity.CENTER, 0, 0);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.show();
    }

    /** File chooser & permissions */
    private void selectFile() {
        if (Utility.checkPermission(activity)) {
            showFileChooser();
        }
    }

    private void showFileChooser() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE_FILE);
        } catch (ActivityNotFoundException e) {
            showToast("No file manager found");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == Utility.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                selectFile();
            } else {
                showToast("Permission Denied...");
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_FILE && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            try {
                filepath = FileUtils.getPath(activity, uri);
                mimeType = FileUtils.getMimeType(activity, uri);
                imgCancelCheque.setImageURI(uri);
                fileExt = FileUtils.getExtension(filepath);
                fileName = filepath.substring(filepath.lastIndexOf("/") + 1, filepath.lastIndexOf("."));
                noFileSelected.setText(fileName);

                if (mimeType == null) {
                    mimeType = "";
                    showToast("File is not valid");
                    return;
                }

                uploadFile();
            } catch (Exception e) {
                Log.e(TAG, "File selection error", e);
            }
        }
    }

    /** Upload file to server */
    private void uploadFile() {
        try {
            new MultipartUploadRequest(activity, SessionManager.TradoAPI + "UpdateBankDocument")
                    .addFileToUpload(filepath, "File")
                    .addParameter("VendorID", VenderID)
                    .addParameter("ContentType", mimeType)
                    .addParameter("Extension", fileExt)
                    .addParameter("FileName", fileName)
                    .setMaxRetries(20)
                    .setBearerAuth(String.valueOf(new UploadStatusDelegate() {
                        @Override
                        public void onProgress(Context context, UploadInfo uploadInfo) { }

                        @Override
                        public void onError(Context context, UploadInfo uploadInfo, ServerResponse serverResponse, Exception exception) { }

                        @Override
                        public void onCompleted(Context context, UploadInfo uploadInfo, ServerResponse serverResponse) { }

                        @Override
                        public void onCancelled(Context context, UploadInfo uploadInfo) { }
                    }))
                    .startUpload();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Show alert after successful submission */
    private void alertContinue() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(getString(R.string.alert));
        builder.setMessage("Your message here");

        View alertLayout = getLayoutInflater().inflate(R.layout.layout_custom_dialog, null);
        builder.setView(alertLayout);

        builder.setPositiveButton(getString(R.string.Continue), (dialog, which) -> {
            dialog.dismiss();
            My_Accounts.interchangedTab.replaceTab(8);
        });

        builder.setNegativeButton(getString(R.string.cancel), (dialog, which) -> {
            dialog.dismiss();
            Intent intent = new Intent(activity, STrado_Dashboard.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            activity.finish();
        });

        AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.show();
    }
}
