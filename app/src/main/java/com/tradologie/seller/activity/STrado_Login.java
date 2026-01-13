package com.tradologie.supplier.activity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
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
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.SessionManager;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;


public class STrado_Login extends AppCompatActivity {
    private static final int REQUEST_CODE = 1;
    Toolbar toolbar;
    Button _loginButton;
    EditText _emailText;
    EditText _passwordText;
    SharedPreferences sharedPreferences;
    String email;
    String password;
    LinearLayout progress_wheel_layout;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    STradoDB stradodb;
    JSONArray details;
    TextView toolBarTitle;
    ImageView imgSelectAccount;
    private TextView txtForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_fade_in, R.anim.transition_fade_out);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        setContentView(R.layout.strado_login);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));
        /*Setting Ids*/

        toolbar = findViewById(R.id.toolbar);
        _loginButton = findViewById(R.id.btn_login);

        _emailText = findViewById(R.id.input_id);
        _passwordText = findViewById(R.id.input_password);
        progress_wheel_layout = findViewById(R.id.progress_wheel_layout);

        setSupportActionBar(toolbar);
        getSupportActionBar().setElevation(5);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolBarTitle = (TextView) toolbar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText("Tradologie.Com");
        stradodb = new STradoDB(this);
        Utils.setFonts(STrado_Login.this, toolBarTitle);

        imgSelectAccount = (ImageView) findViewById(R.id.imgSelectAccount);

        //-------------Firebase subscribe for get token--------------------------//
        FirebaseMessaging.getInstance().subscribeToTopic("news");

        /*Tracker t = ((STrado_GATracker) getApplication()).getTracker(STrado_GATracker.TrackerName.APP_TRACKER);
        t.setScreenName("Home");
        t.send(new HitBuilders.AppViewBuilder().build());*/

        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        _loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitForm();
                //onLoginSuccess();
            }
        });

        txtForgotPassword = findViewById(R.id.txtForgotPassword);
        txtForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent forgotPassintent = new Intent(STrado_Login.this, STrado_SendEmail.class);
                startActivity(forgotPassintent);
            }
        });

        _emailText.addTextChangedListener(new MyTextWatcher(_emailText));
        _passwordText.addTextChangedListener(new MyTextWatcher(_passwordText));
        _passwordText.setOnEditorActionListener(new EditorActionListener());

        if (stradodb.countSupplier() > 0) {
            imgSelectAccount.setVisibility(View.VISIBLE);
        }
        imgSelectAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("ComingFrom", "Login");
                editor.commit();
                Intent chooseAccount = new Intent(STrado_Login.this, STrado_ChooseAccount.class);
                startActivityForResult(chooseAccount, REQUEST_CODE);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE) {
            if (REQUEST_CODE == resultCode) {
                String restoreUserId = sharedPreferences.getString("UserID", "");
                if (!restoreUserId.equalsIgnoreCase("")) {
                    _emailText.setText(restoreUserId);
                }
            }
        }
    }

    private void submitForm() {
        if (!validateEmail()) {
            return;
        }

        if (!validatePassword()) {
            return;
        }

        email = _emailText.getText().toString();
        password = _passwordText.getText().toString().trim();
        loginAccess();
    }

    private boolean validateEmail() {
        String email = _emailText.getText().toString().trim();

        if (email.isEmpty()) {
            _emailText.setError(getString(R.string.err_msg_id));
            requestFocus(_emailText);
            return false;
        }
        return true;
    }

    private boolean validatePassword() {
        if (_passwordText.getText().toString().trim().isEmpty()) {
            _passwordText.setError(getString(R.string.err_msg_password));
            requestFocus(_passwordText);
            return false;
        }
        return true;
    }


    private static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }


    private class MyTextWatcher implements TextWatcher {

        private View view;

        private MyTextWatcher(View view) {
            this.view = view;
        }

        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void afterTextChanged(Editable editable) {
            if (view.getId() == R.id.input_id) {
                validateEmail();
            } else if (view.getId() == R.id.input_password) {
                validatePassword();
            }
        }
    }

    public void onLoginSuccess() {
        if (stradodb.getRegistrationStatus().equalsIgnoreCase("Complete")) {
            if (stradodb.getMobile().isEmpty()) {
                Intent intent = new Intent(STrado_Login.this, STrado_SendMobile.class);
                startActivity(intent);
                finish();
            } else {
                Intent i = new Intent(STrado_Login.this, STrado_Dashboard.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
                finish();
            }
        } else {
            Intent intent = new Intent(STrado_Login.this, My_Accounts.class);
            startActivity(intent);
            finish();
        }
    }


    private void loginAccess() {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        String appVersion = null;
        try {
            appVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String FcmToken = String.valueOf(FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {

                        return;
                    }

                    // Get new FCM registration token
                    String token = task.getResult();


                }));
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        String osVersionRelease = Build.VERSION.RELEASE;
        String android_id = Settings.Secure.getString(STrado_Login.this.getContentResolver(),
                Settings.Secure.ANDROID_ID);

        final RequestParams requestParams = new RequestParams();
        requestParams.put("UserID", email);
        requestParams.put("Password", password);
        requestParams.put("Manufacturer", manufacturer);
        requestParams.put("Model", model);
        requestParams.put("OsVersionRelease", osVersionRelease);
        requestParams.put("AppVersion", appVersion);
        requestParams.put("FcmToken", FcmToken);
        requestParams.put("OsType", "Android");
        requestParams.put("DeviceId", android_id);
        // stradodb.deleteUserDetails();

        String uploadWebsite = SessionManager.TradoAPI + "Login";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);

        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);

        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {

                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Login.this.isFinishing() || STrado_Login.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.hideSoftInputFromWindow(_passwordText.getWindowToken(), 0);

                        try {
                            JSONObject c = response.getJSONObject(TAG_DETAIL);
                            String VendorID = c.getString("VendorID");
                            String VendorName = c.getString("VendorName");
                            String UserID = c.getString("UserID");
                            String APIVerificationCode = c.getString("APIVerificationCode");
                            String SellerTimeZone = c.getString("SellerTimeZone");
                            String RegistrationStatus = c.getString("RegistrationStatus");
                            String mobile = c.getString("MobileNo");

                            mobile = mobile.equalsIgnoreCase("null") ? "" : mobile;

                            if (stradodb.countSupplier() > 0) {
                                stradodb.updateCheckedStatus("false", "true");
                            }

                            if (stradodb.countVender(VendorID) == 0) {
                                stradodb.insertUserInfo(VendorID, VendorName, UserID, APIVerificationCode, SellerTimeZone, RegistrationStatus, "true", mobile);
                            } else {
                                stradodb.updateCheckedStatusByID(VendorID);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        progress_wheel_layout.setVisibility(View.GONE);
                        alertDialogSavePassword();

                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                        Toast.makeText(STrado_Login.this, message, Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Login.this.isFinishing() || STrado_Login.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Login.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();

            }
        });
    }

    private void alertDialogSavePassword() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(STrado_Login.this);
        alertDialog.setTitle(getResources().getString(R.string.main_savepassword));
        alertDialog.setMessage(getResources().getString(R.string.main_saveconfirmation));
        alertDialog.setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                onLoginSuccess();
            }
        });
        alertDialog.setPositiveButton(getResources().getString(R.string.main_yes), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface arg0, int arg1) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean("loginStatus", true);
                //editor.putString("UserID", _emailText.getText().toString());
                editor.commit();
                onLoginSuccess();
            }
        });
        AlertDialog dialog = alertDialog.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.show();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }

    class EditorActionListener implements TextView.OnEditorActionListener {

        @Override
        public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitForm();
                InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                return true;
            }
            return false;
        }
    }
}
