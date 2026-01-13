package com.tradologie.supplier.activity;

import android.accounts.Account;
import android.accounts.AccountManager;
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





import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;


import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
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

import cz.msebera.android.httpclient.Header;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Pattern;

public class STrado_Register extends AppCompatActivity {

    Toolbar toolbar;
    TextView toolBarTitle;
    LinearLayout progress_wheel_layout;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    SharedPreferences sharedPreferences;
    STradoDB stradodb;
    /*Register Section*/
    EditText f_nameText;
    EditText emailText;
    EditText input_Mobile;
    EditText passwordText;
    EditText conf_passwordText;
    Button _signupNext;
    CheckBox acceptTerms;
    TextView txt_acceptterm;
    String email;
    /*private RadioButton rdoFemale;
    private RadioButton rdoMale;
    private RadioGroup rdoGroup;*/

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_register);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setElevation(5);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolBarTitle = (TextView) toolbar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText("Tradologie.Com");
        Utils.setFonts(STrado_Register.this, toolBarTitle);
        progress_wheel_layout = findViewById(R.id.progress_wheel_layout);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        stradodb = new STradoDB(this);
        /*Register Section*/
        f_nameText = findViewById(R.id.edit_fname);
        emailText = findViewById(R.id.edit_email);
        input_Mobile = findViewById(R.id.edit_fmobile);
        passwordText = findViewById(R.id.edit_createpassword);
        conf_passwordText = findViewById(R.id.edit_confpassword);
        _signupNext = findViewById(R.id.btnRegister);
        acceptTerms = findViewById(R.id.check_term);
        txt_acceptterm = findViewById(R.id.txt_acceptterm);
       /* rdoGroup = findViewById(R.id.rdoGroup);
        rdoGroup.setOnCheckedChangeListener(this);
        rdoMale = findViewById(R.id.rdoMale);
        rdoFemale = findViewById(R.id.rdoFemale);*/

        /*Register Section*/
        Pattern emailPattern = Patterns.EMAIL_ADDRESS; // API level 8+
        final AccountManager manager = AccountManager.get(this);
        final Account[] accounts = manager.getAccountsByType("com.google");
        for (Account account : accounts) {
            if (emailPattern.matcher(account.name).matches()) {
                email = account.name;
                break;
            }
        }
        emailText.setText(email);
        _signupNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signup();
            }
        });
        txt_acceptterm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(STrado_Register.this, STrado_TermsOfUse.class);
                startActivity(i);
            }
        });

    }


    public void signup() {
        if (!validate()) {
            return;
        }
        String f_Name = f_nameText.getText().toString().trim();
        String eMail = emailText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();
        String mobileNo = input_Mobile.getText().toString().trim();
        String genderID = "2";
        /*if (rdoMale.isChecked()) {
            genderID = "2";
        } else {
            genderID = "1";
        }*/
        userRegister(f_Name, eMail, mobileNo, password);
    }

    public boolean validate() {
        boolean valid = true;
        String f_name = f_nameText.getText().toString();
        String email = emailText.getText().toString();
        String password = passwordText.getText().toString();
        String conf_password = conf_passwordText.getText().toString();
        String mobile = input_Mobile.getText().toString();


        if (f_name.isEmpty() || f_name.length() < 3) {
            f_nameText.setError("at least 3 characters");
            valid = false;
        } else {
            f_nameText.setError(null);
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailText.setError("enter a valid email address");
            valid = false;
        } else {
            emailText.setError(null);
        }
        if (mobile.isEmpty() || mobile.length() < 10 || !Patterns.PHONE.matcher(mobile).matches()) {
            input_Mobile.setError("enter a valid mobile number");
            valid = false;
        } else {
            input_Mobile.setError(null);
        }
        if (password.isEmpty() || password.length() < 4 || password.length() > 10) {
            passwordText.setError("between 4 and 10 alphanumeric characters");
            valid = false;
        } else {
            passwordText.setError(null);
        }
        if (conf_password.isEmpty() || conf_password.length() < 4 || conf_password.length() > 10 || (!conf_password.equals(password))) {
            conf_passwordText.setError("password not match");
            valid = false;
        } else {
            conf_passwordText.setError(null);
        }
        if (!(acceptTerms.isChecked())) {
            txt_acceptterm.setError("You must accept the terms and conditions!");
            valid = false;
        } else {
            txt_acceptterm.setError(null);
        }

        return valid;
    }

    public void userRegister(String Name, final String Email, String Mobile, final String Password) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        String uploadUrl = SessionManager.TradoAPI + "Register";
        RequestParams requestParams = new RequestParams();
        requestParams.put("Token", getResources().getString(R.string.tokenvalue));
        requestParams.put("UserName", Name);
        requestParams.put("EmailID", Email);
        requestParams.put("MobileNo", Mobile);
        requestParams.put("Password", Password);
        requestParams.put("TypeOfAccountID", "1");

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadUrl, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Register.this.isFinishing() || STrado_Register.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        //Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
                        loginAccess(Email, Password);
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
                        //finish();
                    }

                } catch (JSONException e1) {
                    e1.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Register.this.isFinishing() || STrado_Register.this.isDestroyed()) {
                        return;
                    }
                }
                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Register.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loginAccess(String email, String password) {

        String appVersion = null;
        try {
            appVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String FcmToken = String.valueOf(FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("FCM", "Fetching FCM registration token failed", task.getException());
                        return;
                    }

                    // Get new FCM token
                    String token = task.getResult();

                    // You can send this token to your server here
                }));
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        String osVersionRelease = Build.VERSION.RELEASE;
        String android_id = Settings.Secure.getString(STrado_Register.this.getContentResolver(),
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


        String uploadWebsite = SessionManager.TradoAPI + "Login";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);

        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);

        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Register.this.isFinishing() || STrado_Register.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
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
                        Toast.makeText(STrado_Register.this, getResources().getString(R.string.loginerror), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Register.this.isFinishing() || STrado_Register.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Register.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();


            }
        });
    }

    private void alertDialogSavePassword() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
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
                //editor.putString("UserID", emailText.getText().toString().trim());
                editor.commit();
                onLoginSuccess();
            }
        });
        AlertDialog dialog = alertDialog.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    public void onLoginSuccess() {
        if (stradodb.getRegistrationStatus().equalsIgnoreCase("Complete")) {
            Intent intent = new Intent(STrado_Register.this, STrado_Dashboard.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            Intent intent = new Intent(STrado_Register.this, My_Accounts.class);
            startActivity(intent);
            finish();
        }

    }


}
