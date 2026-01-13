package com.tradologie.supplier.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;




import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.messaging.FirebaseMessaging;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONException;
import org.json.JSONObject;

public class STrado_ResetPassword extends AppCompatActivity implements View.OnClickListener {

    ProgressDialog progressDialog;
    private EditText editNewPass;
    private EditText editConfPass;

    private LinearLayout layoutSaveChanges;

    STradoDB sTradoDB;

    int success;

    String ForgotPasswordCode = "";
    String Emails = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        setContentView(R.layout.activity_reset_password);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        Intent intent = new Intent(STrado_ResetPassword.this, STrado_LoginSplash.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    }
                });

        sTradoDB = new STradoDB(this);

        editConfPass = findViewById(R.id.editConfPass);
        editConfPass.setOnEditorActionListener(new EditorActionListener());

        editNewPass = findViewById(R.id.editNewPass);

        layoutSaveChanges = findViewById(R.id.layoutSaveChanges);
        layoutSaveChanges.setOnClickListener(this);

        handleIntent(getIntent());
    }

    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        try {
            String appLinkAction = intent.getAction();
            Uri appLinkData = intent.getData();
            if (Intent.ACTION_VIEW.equals(appLinkAction) && appLinkData != null) {
                String reciveURl = appLinkData.getPath();
                if (!(reciveURl.isEmpty() || reciveURl == null)) {
                    if (!(reciveURl.isEmpty() || reciveURl == null)) {
                        String arr[] = reciveURl.split("/");
                        if (arr.length > 3) {
                            Emails = arr[3].trim();
                            ForgotPasswordCode = arr[4].trim();
                        }
                    }
                }
            }
        } catch (Exception e) {

        }
    }

    @Override
    public void onClick(View v) {

        if (v.getId() == layoutSaveChanges.getId()) {
            resetPasswordWithValidation();
        }
    }

    private void resetPasswordWithValidation() {

        String password = editNewPass.getText().toString().trim();
        if (!validation()) {
            return;
        }
        resetPassword(password);
    }


    private void resetPassword(final String password) {
        progressDialog = DialogUtil.getProgressDialog(this);
        progressDialog.show();

        String uploadUrl = SessionManager.TradoAPI + "ResetPasswordByEmail";
        RequestParams params = new RequestParams();
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", getResources().getString(R.string.tokenvalue));
        params.put("Password", password);

        params.put("EmailID", Emails);
        params.put("ForgotPasswordCode", ForgotPasswordCode);

        client.post(uploadUrl, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_ResetPassword.this.isFinishing() || STrado_ResetPassword.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.success))) {
                        loginAccess(Emails, password);
                    } else {
                        messageToast(message);
                        DialogUtil.hideProgressDialog(progressDialog);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_ResetPassword.this.isFinishing() || STrado_ResetPassword.this.isDestroyed()) {
                        return;
                    }
                }

                DialogUtil.hideProgressDialog(progressDialog);
                Toast.makeText(STrado_ResetPassword.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });

    }


    private boolean validation() {
        boolean valid = true;
        String password = editNewPass.getText().toString().trim();
        String conf_password = editConfPass.getText().toString().trim();

        if (password.isEmpty() || password.length() < 4 || password.length() > 10) {
            editNewPass.setError("between 4 and 8 alphanumeric characters");
            valid = false;
        } else {
            editNewPass.setError(null);
        }

        if (conf_password.isEmpty() || conf_password.length() < 4 || conf_password.length() > 10 || (!conf_password.equals(password))) {
            editConfPass.setError("password not match");
            valid = false;
        } else {
            editConfPass.setError(null);
        }
        return valid;
    }

    public void messageToast(String message) {
        Context context = STrado_ResetPassword.this;
        LayoutInflater inflater = getLayoutInflater();
        View customToastroot = inflater.inflate(R.layout.customtoast, null);
        TextView toastMessage = customToastroot.findViewById(R.id.txtToastMessage);
        toastMessage.setText(message);

        Toast customtoast = new Toast(context);
        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_LONG);
        customtoast.show();
    }

//    @Override
//    public void onBackPressed() {
//        Intent intent = new Intent(STrado_ResetPassword.this, STrado_LoginSplash.class);
//        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//        startActivity(intent);
//        finish();
//    }

    private class EditorActionListener implements TextView.OnEditorActionListener {
        @Override
        public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                resetPasswordWithValidation();
                InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                return true;
            }
            return false;
        }
    }


    private void loginAccess(String emails, String password) {
        String appVersion = null;
        try {
            appVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String FcmToken = String.valueOf(FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                         task.getResult();

                    }
                }));
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        String osVersionRelease = Build.VERSION.RELEASE;
        String android_id = Settings.Secure.getString(STrado_ResetPassword.this.getContentResolver(), Settings.Secure.ANDROID_ID);

        final RequestParams requestParams = new RequestParams();

        requestParams.put("UserID", emails);
        requestParams.put("Password", password);
        requestParams.put("Manufacturer", manufacturer);
        requestParams.put("Model", model);
        requestParams.put("OsVersionRelease", osVersionRelease);
        requestParams.put("AppVersion", appVersion);
        requestParams.put("FcmToken", FcmToken);
        requestParams.put("OsType", "Android");
        requestParams.put("DeviceId", android_id);

        String uploadWebsite = SessionManager.TradoAPI + "Login";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);

        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {

                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_ResetPassword.this.isFinishing() || STrado_ResetPassword.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.success))) {
                        try {
                            JSONObject c = response.getJSONObject("detail");
                            String VendorID = c.getString("VendorID");
                            String VendorName = c.getString("VendorName");
                            String UserID = c.getString("UserID");
                            String APIVerificationCode = c.getString("APIVerificationCode");
                            String SellerTimeZone = c.getString("SellerTimeZone");
                            String RegistrationStatus = c.getString("RegistrationStatus");
                            String mobile = c.getString("MobileNo");

                            mobile = mobile.equalsIgnoreCase("null") ? "" : mobile;

                            if (sTradoDB.countSupplier() > 0) {
                                sTradoDB.updateCheckedStatus("false", "true");
                            }
                            if (sTradoDB.countVender(VendorID) == 0) {
                                sTradoDB.insertUserInfo(VendorID, VendorName, UserID, APIVerificationCode, SellerTimeZone, RegistrationStatus, "true",mobile);
                            } else {
                                sTradoDB.updateCheckedStatusByID(VendorID);
                            }

                            messageToast("Password Reset...");
                            onLoginSuccess();

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                    DialogUtil.hideProgressDialog(progressDialog);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);

                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_ResetPassword.this.isFinishing() || STrado_ResetPassword.this.isDestroyed()) {
                        return;
                    }
                }

                DialogUtil.hideProgressDialog(progressDialog);
                Toast.makeText(STrado_ResetPassword.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void onLoginSuccess() {
        if(sTradoDB.getRegistrationStatus().equalsIgnoreCase("Complete")){
            Intent i = new Intent(STrado_ResetPassword.this, STrado_Dashboard.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(i);
            finish();
        }else{
            Intent intent = new Intent(STrado_ResetPassword.this, My_Accounts.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            finish();
        }
    }
}
