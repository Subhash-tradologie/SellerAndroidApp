package com.tradologie.supplier.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.facebook.Profile;
import com.facebook.login.LoginResult;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.tasks.Task;
import com.tradologie.supplier.R;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.utils.CommonUtils;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public class STrado_LoginSplash extends STrado_SocialLoginActivity {

    SharedPreferences sharedPreferences;
    boolean loginStatus;
    LinearLayout layoutLogin;
    LinearLayout layoutRegister;
    STradoDB sTradoDB;
    private ConnectivityManager connManager;
    private NetworkInfo mWifi;
    private NetworkInfo mobile;
    private boolean internetavailable;
    LinearLayout progress_wheel_layout;

//    private GoogleSignInClient mGoogleSignInClient;
//    private static final int RC_SIGN_IN = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
       
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_login_splash);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));


        progress_wheel_layout = findViewById(R.id.progress_wheel_layout);
        sTradoDB = new STradoDB(this);

        layoutLogin = findViewById(R.id.layoutLogin);
        layoutLogin.setOnClickListener(v -> {
            progress_wheel_layout.setVisibility(View.VISIBLE);
            new checkInternet().execute();
        });

        layoutRegister = findViewById(R.id.layoutRegister);
        layoutRegister.setOnClickListener(v -> {
            Intent registerIntent = new Intent(STrado_LoginSplash.this, STrado_Register.class);
            startActivity(registerIntent);
            finish();
        });

        // Configure modern Google Sign-In
//        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//                .requestEmail()
//                .build();
//        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_fade_in, R.anim.transition_fade_out);
    }

    @Override
    protected void onResume() {
        super.onResume();
        connManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        mobile = connManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
    }

    class checkInternet extends AsyncTask<String, String, String> {
        @Override
        protected String doInBackground(String... params) {
            internetavailable = isInternetConnected();
            return null;
        }

        protected void onPostExecute(String file_url) {
//            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//                if (STrado_LoginSplash.this.isFinishing() || STrado_LoginSplash.this.isDestroyed()) {
//                    return;
//                }
//            }

//            if ((mWifi.isConnected() || mobile.isConnected()) && internetavailable) {
                progress_wheel_layout.setVisibility(View.GONE);
                sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                loginStatus = sharedPreferences.getBoolean("loginStatus", false);

                if (loginStatus && sTradoDB.countSupplier() > 0) {
                    if (sTradoDB.getRegistrationStatus().equalsIgnoreCase("Complete")) {
                        if (sTradoDB.getMobile().isEmpty()) {
                            startActivity(new Intent(STrado_LoginSplash.this, STrado_SendMobile.class));
                        } else {
                            startActivity(new Intent(STrado_LoginSplash.this, STrado_Dashboard.class));
                        }
                        finish();
                    } else {
                        startActivity(new Intent(STrado_LoginSplash.this, My_Accounts.class));
                        finish();
                    }
                } else {
                    startActivity(new Intent(STrado_LoginSplash.this, STrado_Login.class));
                    finish();
                }
//            } else {
//                progress_wheel_layout.setVisibility(View.GONE);
//                startActivity(new Intent(STrado_LoginSplash.this, STrado_NetworkError.class));
//            }
        }
    }

    public boolean isInternetConnected() {
        final int CONNECTION_TIMEOUT = 5000;
        try {
            HttpURLConnection mURLConnection = (HttpURLConnection) (new URL("http://www.google.co.in").openConnection());
            mURLConnection.setRequestProperty("User-Agent", "ConnectionTest");
            mURLConnection.setRequestProperty("Connection", "close");
            mURLConnection.setConnectTimeout(CONNECTION_TIMEOUT);
            mURLConnection.setReadTimeout(CONNECTION_TIMEOUT);
            mURLConnection.connect();
            return (mURLConnection.getResponseCode() == 200);
        } catch (IOException ioe) {
            return false;
        }
    }

//    /*** FACEBOOK LOGIN ***/
//    public void doFacebookLogin(View view) {
//        Log.i("SignInActivity", "doFacebookLogin()");
//        loginWithFacebook(new FacebookLoginCallback() {
//            @Override
//            public void onFacebookLoginSuccess(LoginResult loginResult, Profile profile) {}
//
//            @Override
//            public void onFacebookLoginSuccess(Bundle fbLoginData) {}
//
//            @Override
//            public void onFacebookLoginCancel() {}
//
//            @Override
//            public void onFacebookLoginError(Exception e) {}
//        });
//    }

//    /*** MODERN GOOGLE LOGIN ***/
//    public void doGoogleLogin(View view) {
//        Log.i("SignInActivity", "doGoogleLogin()");
//        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
//        startActivityForResult(signInIntent, RC_SIGN_IN);
//    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        // Google Sign-In result
//        if (requestCode == RC_SIGN_IN) {
//            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
//            try {
//                GoogleSignInAccount account = task.getResult();
//                if (account != null) {
//                    Log.d("GoogleLogin", "Name: " + account.getDisplayName() +
//                            ", Email: " + account.getEmail() +
//                            ", Photo: " + (account.getPhotoUrl() != null ? account.getPhotoUrl().toString() : "No photo"));
//
//                    // Here you can call your app's login handling method
//                    // e.g., save user info, move to dashboard, etc.
//                }
//            } catch (Exception e) {
//                Log.e("GoogleLogin", "Login failed: " + e.getMessage());
//            }
//        }
//    }


}
