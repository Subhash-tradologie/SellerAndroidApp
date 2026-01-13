package com.tradologie.supplier.activity;

import android.Manifest;
import android.accounts.Account;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;

import androidx.core.app.Person;
import androidx.fragment.app.DialogFragment;

import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;




import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.GraphRequest;
import com.facebook.GraphResponse;
import com.facebook.HttpMethod;
import com.facebook.Profile;
import com.facebook.ProfileTracker;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;

import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URL;
import java.util.Arrays;

public class STrado_SocialLoginActivity extends AppCompatActivity { public int flag;

    private static final int MY_PERMISSIONS_REQUEST_GET_ACCOUNTS = 2;
    private String userCount;
    STradoDB sTradoDB;

    /* *************** Callback Interfaces **************** */
//    public interface FacebookLoginCallback {
//        void onFacebookLoginSuccess(LoginResult loginResult, Profile profile);
//
//        void onFacebookLoginSuccess(Bundle fbLoginData);
//
//        void onFacebookLoginCancel();
//
//        void onFacebookLoginError(Exception e);
//    }
//

//    public interface GoogleLoginCallback {
//        void onGoogleLoginSuccess(GoogleSignInAccount  currentPerson);
//
//        void onGoogleLoginCancel();
//
//        void onGoogleLoginError(Exception e);
//    }

//    /* *************** Facebook **************** */
//    private CallbackManager callbackManager;
//    private ProfileTracker profileTracker;
//    private FacebookLoginCallback facebookLoginCallback;


    /* *************** Google ****************** */
    /* Request code used to invoke sign in user interactions. */
    private static final int RC_SIGN_IN = 9001;
    // Unique tag for the error dialog fragment
    private static final String DIALOG_ERROR = "dialog_error";
    // Request code to use when launching the resolution activity
    private static final int REQUEST_RESOLVE_ERROR = 1001;

    /* Client used to interact with Google APIs. */
//    private GoogleApiClient mGoogleApiClient;

    /* Is there a ConnectionResult resolution in progress? */
    private boolean mIsResolving = false;

    /* Should we automatically resolve ConnectionResults when possible? */
    private boolean mShouldResolve = false;

//    private GoogleLoginCallback googleLoginCallback;

    @Override
    public void onCreate(Bundle savedInstanceState, PersistableBundle persistentState) {
        super.onCreate(savedInstanceState, persistentState);if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

    }

    /* ****************************** Facebook Login ******************************************* */
//    void loginWithFacebook(FacebookLoginCallback facebookLoginCallback) {
//        this.facebookLoginCallback = facebookLoginCallback;
//
//        try {
//
//            initFacebook();
//            LoginManager.getInstance().logInWithReadPermissions(this, Arrays.asList("public_profile", "email"));
//
//            //LoginManager.getInstance().logInWithPublishPermissions(this, Arrays.asList(/*"public_profile", "email",*/ "publish_actions"));
//        } catch (Exception e) {
//            notifyFacebookLoginError(e);
//        }
//    }

    // Configure sign-in
//    GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//            .requestEmail()
//            .build();
//    GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(this, gso);








//    private void initFacebook() {
//        try {
//            if (callbackManager == null) {
//                callbackManager = CallbackManager.Factory.create();
//                LoginManager.getInstance().registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
//                    @Override
//                    public void onSuccess(final LoginResult loginResult) {
////                        L.d("Facebook Login Success");
//
//                        // fetchFacebookProfile(loginResult);
//
//                        fetchFacebookMeData(loginResult);
//                    }
//
//                    @Override
//                    public void onCancel() {
////                        L.d("Facebook Login Cancelled");
//
//                        notifyFacebookLoginCancel();
//                    }
//
//                    @Override
//                    public void onError(FacebookException e) {
////                        L.d("Facebook Login Error " + e);
//
//                        notifyFacebookLoginError(e);
//                    }
//                });
//            }
//        } catch (Exception e) {
//            notifyFacebookLoginError(e);
//        }
//    }
//
//    private void fetchFacebookMeData(LoginResult loginResult) {
//        try {
//            final ProgressDialog progressDialog = DialogUtil.getProgressDialog(this);
//            progressDialog.show();
//
//            GraphRequest request = GraphRequest.newMeRequest(loginResult.getAccessToken(), new GraphRequest.GraphJSONObjectCallback() {
//                @Override
//                public void onCompleted(JSONObject object, GraphResponse response) {
//                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//                        if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
//                            return;
//                        }
//                    }
//
//                    DialogUtil.hideProgressDialog(progressDialog);
//
//                    Log.i("", response.toString());
//                    // Get facebook data from login
//                    Bundle bFacebookData = getFacebookData(object);
//                    if (bFacebookData != null) {
//                        if (!bFacebookData.containsKey("email")) {
//                            revokeAllFacebookPermissions();
//                            notifyFacebookLoginError(new Exception("Email permission is required."));
//                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//                                if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
//                                    return;
//                                }
//                            }
//
//                            DialogUtil.showAlert(STrado_SocialLoginActivity.this, "Email permission is required.", new Runnable() {
//                                @Override
//                                public void run() {
//
//                                }
//                            });
//                        } else {
//                            notifyFacebookLoginSuccess(bFacebookData);
//                        }
//                    } else {
//                        notifyFacebookLoginError(new Exception("Profile is null"));
//                    }
//                }
//            });
//
//            Bundle parameters = new Bundle();
//            parameters.putString("fields", "id, first_name, last_name, email, gender, birthday, location");
//            request.setParameters(parameters);
//            request.executeAsync();
//        } catch (Exception e) {
//            notifyFacebookLoginError(e);
//        }
//    }
//
//    private void revokeAllFacebookPermissions() {
//        new GraphRequest(AccessToken.getCurrentAccessToken(), "/me/permissions", null, HttpMethod.DELETE, new GraphRequest.Callback() {
//            @Override
//            public void onCompleted(GraphResponse response) {
//                boolean isSuccess = false;
//                try {
//                    isSuccess = response.getJSONObject().getBoolean("success");
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//                /*if (isSuccess && response.getError()==null){
//                    // Application deleted from Facebook account
//                }*/
//
//            }
//        }).executeAsync();
//    }
//
//    private Bundle getFacebookData(JSONObject object) {
//        try {
//            Bundle bundle = new Bundle();
//            String id = object.getString("id");
//
//            try {
//                URL profile_pic = new URL("https://graph.facebook.com/" + id + "/picture?width=200&height=150");
//                Log.i("profile_pic", profile_pic + "");
//                bundle.putString("profile_pic", profile_pic.toString());
//
//            } catch (Exception e) {
//                e.printStackTrace();
//                return null;
//            }
//
//            bundle.putString("idFacebook", id);
//            if (object.has("first_name"))
//                bundle.putString("first_name", object.getString("first_name"));
//            if (object.has("last_name"))
//                bundle.putString("last_name", object.getString("last_name"));
//            if (object.has("email"))
//                bundle.putString("email", object.getString("email"));
//            if (object.has("gender"))
//                bundle.putString("gender", object.getString("gender"));
//            if (object.has("birthday"))
//                bundle.putString("birthday", object.getString("birthday"));
//            if (object.has("location"))
//                bundle.putString("location", object.getJSONObject("location").getString("name"));
//
//            return bundle;
//        } catch (Exception e) {
//            notifyFacebookLoginError(e);
//        }
//        return null;
//    }
//
//    private void showFacebookProfile(Profile profile) {
//        try {
//            if (profile != null) {
//                StringBuilder profileStr = new StringBuilder();
//                profileStr.append(" ID= " + profile.getId())
//                        .append("FN= " + profile.getFirstName())
//                        .append(" MN= " + profile.getMiddleName())
//                        .append(" LN= " + profile.getLastName())
//                        .append(" Profile Pic URI= " + profile.getProfilePictureUri(100, 100))
//                        .append(" Link URI= " + profile.getLinkUri())
//                ;
////                L.d("profileStr= " + profileStr.toString());
////                L.d(".. FB login... " + profileStr);
//                Toast.makeText(this, profileStr.toString(), Toast.LENGTH_LONG).show();
//            }
//        } catch (Exception e) {
//            notifyFacebookLoginError(e);
//        }
//    }
//
//    private void notifyFacebookLoginSuccess(Bundle bundle) {
//        // Toast.makeText(PFS_SocialLoginActivity.this, "Facebook login success", Toast.LENGTH_LONG).show();
//
//        if (facebookLoginCallback != null) {
//            facebookLoginCallback.onFacebookLoginSuccess(bundle);
//        }
//
//        if (bundle != null) {
//            if (!bundle.containsKey("email")) {
//                notifyFacebookLoginError(new Exception("Email permission is required."));
//                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//                    if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
//                        return;
//                    }
//                }
//
//                DialogUtil.showAlert(STrado_SocialLoginActivity.this, "Email permission is required.", new Runnable() {
//                    @Override
//                    public void run() {
//
//
//                    }
//                });
//            } else {
//                socialSignInApiCall(bundle.getString("idFacebook", ""), bundle.getString("first_name", "") + " " + bundle.getString("last_name", ""),
//                        bundle.getString("email", ""), bundle.getString("gender", ""), "Facebook");
//
//            }
//        } else {
//            notifyFacebookLoginError(new Exception("Facebook profile is null"));
//        }
//    }
//
//    private void notifyFacebookLoginCancel() {
//        if (facebookLoginCallback != null) {
//            facebookLoginCallback.onFacebookLoginCancel();
//        }
//    }
//
//    private void notifyFacebookLoginError(Exception e) {
//        if (facebookLoginCallback != null) {
//            facebookLoginCallback.onFacebookLoginError(e);
//        }
//
//        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//            if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
//                return;
//            }
//        }
//
//        DialogUtil.showAlertWithAlertMessage(STrado_SocialLoginActivity.this, getString(R.string.no_account_configured), getString(R.string.facebook_not_set), new Runnable() {
//            @Override
//            public void run() {
//
//            }
//        });
////        Util.logoutFromFacebook();
////        L.e("Facebook login error ", e);
////        Toast.makeText(PFS_SocialLoginActivity.this, "Facebook login error "/* + e*/, Toast.LENGTH_LONG).show();
//    }

//    /**
//     * @param loginResult
//     * @deprecated
//     */
//    private void fetchFacebookProfile(final LoginResult loginResult) {
//        /* Profile */
//        Profile curProfile = Profile.getCurrentProfile();
//        if (curProfile == null) {
//            profileTracker = new ProfileTracker() {
//                @Override
//                protected void onCurrentProfileChanged(Profile profile, Profile profile2) {
//                    if (profile2 != null) {
//                        showFacebookProfile(profile2);
//                        notifyFacebookLoginSuccess(loginResult, profile2);
//                    } else {
//                        notifyFacebookLoginError(new Exception("Profile is null"));
//                    }
//
//                    profileTracker.stopTracking();
//                }
//            };
//            profileTracker.startTracking();
//        } else {
//            showFacebookProfile(curProfile);
//            notifyFacebookLoginSuccess(loginResult, curProfile);
//        }
//    }
//
//    /**
//     * @param loginResult
//     * @param profile
//     * @deprecated
//     */
//    private void notifyFacebookLoginSuccess(LoginResult loginResult, Profile profile) {
//        if (facebookLoginCallback != null) {
//            facebookLoginCallback.onFacebookLoginSuccess(loginResult, profile);
//        }
//
//        if (profile != null) {
//            socialSignInApiCall(profile.getId(), profile.getName(), profile.getId(), "", "Facebook");
//        }
//
////            doSocialLogin("", profile.getName(), profile.getName(), profile.getId(), Constants.SocialPlatformIds.FACEBOOK);
//    }
//

    /* ****************************** Google Login ******************************************* */
//    private ProgressDialog progressDialog;
//
//    void loginWithGoogle(GoogleLoginCallback googleLoginCallback) {
//        progressDialog = DialogUtil.getProgressDialog(this);
//        progressDialog.show();
//
//        this.googleLoginCallback = googleLoginCallback;
//
//
//        try {
//            initGoogleLogin();
//
//            // User clicked the sign-in button, so begin the sign-in process and automatically
//            // attempt to resolve any errors that occur.
//            mShouldResolve = true;
//
//            //mGoogleApiClient.connect();
//
//            // Show a message to the user that we are signing in.
//            //mStatusTextView.setText(R.string.signing_in);
//            Intent signInIntent = Auth.GoogleSignInApi.getSignInIntent(mGoogleApiClient);
//            startActivityForResult(signInIntent, RC_SIGN_IN);
//        } catch (Exception e) {
//            notifyGoogleLoginError(e);
//        }
//
//    }
//
//    private void logoutFromGoogle() {
//        if (googleSignInClient != null) {
//            googleSignInClient.signOut()
//                    .addOnCompleteListener(this, task -> {
//                        if (task.isSuccessful()) {
//                            // Sign-out successful
//                            Toast.makeText(this, "Signed out from Google", Toast.LENGTH_SHORT).show();
//                            // Optionally, update UI to show signed-out state
//                        } else {
//                            // Handle errors
//                            Toast.makeText(this, "Failed to sign out", Toast.LENGTH_SHORT).show();
//                        }
//                    });
//        }
//    }
//
//    private GoogleSignInClient mGoogleSignInClient;
//
//
//    private void initGoogleLogin() {
//        // Configure Google Sign-In to request user's email
//        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//                .requestEmail()
//                .build();
//
//        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
//
//        // Optional: sign out any previous session
//        logoutFromGoogle();
//    }

//    public void doGoogleLogin(View view) {
//        // Launch the sign-in intent
//        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
//        startActivityForResult(signInIntent, RC_SIGN_IN);
//    }
//




//    public void onConnectionFailed(ConnectionResult connectionResult) {
//        // Could not connect to Google Play Services.  The user needs to select an account,
//        // grant permissions or resolve an error in order to sign in. Refer to the javadoc for
//        // ConnectionResult to see possible error codes.
//        try {
//
//            if (!mIsResolving && mShouldResolve) {
//                if (connectionResult.hasResolution()) {
//                    try {
//                        connectionResult.startResolutionForResult(this, RC_SIGN_IN);
//                        mIsResolving = true;
//                    } catch (IntentSender.SendIntentException e) {
//                        mIsResolving = false;
//                        mGoogleApiClient.connect();
//                    }
//                } else {
//                    // Could not resolve the connection result, show the user an
//                    // error dialog.
//                    Toast.makeText(this, "Google Login Failed " + (connectionResult != null ? connectionResult.toString() : ""), Toast.LENGTH_LONG).show();
//                    showErrorDialog(connectionResult.getErrorCode());
//                    mIsResolving = true;
//                    notifyGoogleLoginError(new Exception("Google play service connection failed"));
//                }
//            } else {
//                // Show the signed-out UI
//                notifyGoogleLoginCancel();
//            }
//        } catch (Exception e) {
//            notifyGoogleLoginError(e);
//        }
//    }

//    /* Creates a dialog for an error message */
//    private void showErrorDialog(int errorCode) {
//        // Create a fragment for the error dialog
//        ErrorDialogFragment dialogFragment = new ErrorDialogFragment();
//        // Pass the error that should be displayed
//        Bundle args = new Bundle();
//        args.putInt(DIALOG_ERROR, errorCode);
//        dialogFragment.setArguments(args);
//        dialogFragment.show(getSupportFragmentManager(), "errordialog");
//    }
//
//    /* Called from ErrorDialogFragment when the dialog is dismissed. */
//    public void onDialogDismissed() {
//        mIsResolving = false;
//    }
//
//    /* A fragment to display an error dialog */
//    public static class ErrorDialogFragment extends DialogFragment {
//        public ErrorDialogFragment() {
//        }
//
//        @Override
//        public android.app.Dialog onCreateDialog(Bundle savedInstanceState) {
//            // Get the error code and retrieve the appropriate dialog
//            int errorCode = this.getArguments().getInt(DIALOG_ERROR);
//            return GoogleApiAvailability.getInstance().getErrorDialog(
//                    this.getActivity(), errorCode, REQUEST_RESOLVE_ERROR);
//        }
//
//        @Override
//        public void onDismiss(DialogInterface dialog) {
//            super.onDismiss(dialog);
//            ((STrado_SocialLoginActivity) getActivity()).onDialogDismissed();
//        }
//    }
//
//    private void showGoogleProfile(GoogleSignInAccount  currentPerson) {
//        try {
//            if (currentPerson != null) {
//                GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
//                if (account != null) {
//                    String email = account.getEmail();      // Replaces Plus.AccountApi.getAccountName()
//                    String name = account.getDisplayName();
//                    Uri accountPhotoUrl = account.getPhotoUrl();
//
//                    Log.d("GoogleLogin", "Email: " + email + ", Name: " + name);
//
//
//                    StringBuilder profileStr = new StringBuilder();
//                    profileStr.append("id= ").append(account.getId())
//                            .append(" Name= ").append(currentPerson.getDisplayName())
//                            .append(" Display Name= ").append(currentPerson.getDisplayName())
//                            .append(" Url= ").append(currentPerson.getPhotoUrl())
//                            .append(" Email= ").append(email)
//                    ;
//                }
//
//                //Toast.makeText(this, profileStr.toString(), Toast.LENGTH_LONG).show();
//            }
//        } catch (Exception e) {
//            notifyGoogleLoginError(e);
//        }
//    }
//
//    private void notifyGoogleLoginSuccess(GoogleSignInAccount  currentPerson) {
//        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//            if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
//                return;
//            }
//        }
//
//        DialogUtil.hideProgressDialog(progressDialog);
//        Toast.makeText(STrado_SocialLoginActivity.this, "Google login success", Toast.LENGTH_LONG).show();
//
//        if (googleLoginCallback != null) {
//            googleLoginCallback.onGoogleLoginSuccess(currentPerson);
//        }
//        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
//        //            doSocialLogin(Plus.AccountApi.getAccountName(mGoogleApiClient), currentPerson.getDisplayName(), currentPerson.getDisplayName(), currentPerson.getId(), Constants.SocialPlatformIds.GOOGLE);
//        if (currentPerson != null)
//
//            socialSignInApiCall(account.getId(), account.getDisplayName(), account.getDisplayName(), "", "GooglePlus");
//    }
//
//    private void notifyGoogleLoginCancel() {
//        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//            if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
//                return;
//            }
//        }
//
//        DialogUtil.hideProgressDialog(progressDialog);
////        L.e("Google login cancelled ");
//        //Toast.makeText(PFS_SocialLoginActivity.this, "Google login cancelled", Toast.LENGTH_LONG).show();
//
//        if (googleLoginCallback != null) {
//            googleLoginCallback.onGoogleLoginCancel();
//        }
//    }
//
//    private void notifyGoogleLoginError(Exception e) {
//        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
//            if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
//                return;
//            }
//        }
//
//        DialogUtil.hideProgressDialog(progressDialog);
////        L.e("Google login error ", e);
//        Toast.makeText(STrado_SocialLoginActivity.this, "Google login error " /*+ e*/, Toast.LENGTH_LONG).show();
//
//        if (googleLoginCallback != null) {
//            googleLoginCallback.onGoogleLoginError(e);
//        }
//    }

    private void checkPermission() {
        // Here, thisActivity is the current activity
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.GET_ACCOUNTS) != PackageManager.PERMISSION_GRANTED) {

            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.GET_ACCOUNTS)) {
                // Show an expanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.GET_ACCOUNTS}, MY_PERMISSIONS_REQUEST_GET_ACCOUNTS);
            } else {
                // No explanation needed, we can request the permission.
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.GET_ACCOUNTS}, MY_PERMISSIONS_REQUEST_GET_ACCOUNTS);

                // MY_PERMISSIONS_REQUEST_GET_ACCOUNTS is an
                // app-defined int constant. The callback method gets the
                // result of the request.
            }
        } else {
//            GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
//            showGoogleProfile(account);
//            notifyGoogleLoginSuccess(account);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_GET_ACCOUNTS: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // permission was granted, yay!
//                    GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
//                    showGoogleProfile(account);
//                    notifyGoogleLoginSuccess(account);

                } else {

                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
                            return;
                        }
                    }

                    DialogUtil.showAlert(this, "Google account permission denied", new Runnable() {
                        @Override
                        public void run() {

                        }
                    });
//                    notifyGoogleLoginError(new Exception("Google account permission denied"));
                }
                return;
            }

            // other 'case' lines to check for other
            // permissions this app might request
        }
    }

    /* ****************************** Common ******************************************* */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        try {
            /*LinkedIn*/

            /* Facebook Callback */
//            if (callbackManager != null)
//                callbackManager.onActivityResult(requestCode, resultCode, data);

            /* Google Callback */
            if (requestCode == REQUEST_RESOLVE_ERROR) {
                mIsResolving = false;
                if (resultCode == RESULT_OK) {
                    // Make sure the app is not already connected or attempting to connect
//                    if (!mGoogleApiClient.isConnecting() &&
//                            !mGoogleApiClient.isConnected()) {
//                        mGoogleApiClient.connect();
//                    }
                }
            } else if (requestCode == RC_SIGN_IN) {
                // If the error resolution was not successful we should not resolve further.
                if (resultCode != RESULT_OK) {
                    mShouldResolve = false;
                }

                mIsResolving = false;
//                mGoogleApiClient.connect();
                // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
                GoogleSignInResult result = Auth.GoogleSignInApi.getSignInResultFromIntent(data);
                Log.i("SignInActivity", "Google Login Successful()\n");
                handleSignInResult(result);
                //checkPermission();

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // [START handleSignInResult]
    private void handleSignInResult(GoogleSignInResult result) {
        Log.d("PFS_SocialLoginActivity", "handleSignInResult:" + result.isSuccess());
        if (result.isSuccess()) {
            // Signed in successfully, show authenticated UI.
//            GoogleSignInAccount acct = result.getSignInAccount();
            //mStatusTextView.setText(getString(R.string.signed_in_fmt, acct.getDisplayName()));
//            socialSignInApiCall(acct.getId(), acct.getDisplayName(), acct.getEmail(), "", "GooglePlus");
            //updateUI(true);
        } else {
            // Signed out, show unauthenticated UI.
            //updateUI(false);
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
                    return;
                }
            }

//            DialogUtil.hideProgressDialog(progressDialog);

        }
    }






    // [END handleSignInResult]
    public void socialSignInApiCall(String id, String name, String email, String gender, String ServiceType) {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
            if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
                return;
            }
        }

        if (email.isEmpty()) {
//            DialogUtil.hideProgressDialog(progressDialog);
            Toast.makeText(getApplicationContext(), "You Can't Register with this account, please try to another account.", Toast.LENGTH_LONG).show();
            return;
        }
        sTradoDB = new STradoDB(this);
        final ProgressDialog progressDialog = DialogUtil.getProgressDialog(this);
        progressDialog.show();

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

                    // Get new FCM registration token
                    String token = task.getResult();
                    Log.d("FCM", "Token: " + token);

                    // TODO: send token to your server if needed
                }));
        final String manufacturer = Build.MANUFACTURER;
        final String model = Build.MODEL;
        String osVersionRelease = Build.VERSION.RELEASE;
        String deviceID = "";
        try {
            deviceID = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Exception e) {
            e.printStackTrace();
        }

        String uploadUrl = SessionManager.TradoAPI + "RegisterWithOtherServices";
        RequestParams requestParams = new RequestParams();
        requestParams.put("Token", getResources().getString(R.string.tokenvalue));
        requestParams.put("Name", name);
        requestParams.put("EmailID", email);
        requestParams.put("ServiceType", ServiceType);
        requestParams.put("UserAppID", id);
        requestParams.put("Manufacturer", manufacturer);
        requestParams.put("Model", model);
        requestParams.put("OsVersionRelease", osVersionRelease);
        requestParams.put("AppVersion", appVersion);
        requestParams.put("FcmToken", FcmToken);
        requestParams.put("OsType", "Android");
        requestParams.put("DeviceId", deviceID);

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadUrl, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
                            return;
                        }
                    }

                    int success = response.getInt("success");
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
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
                                sTradoDB.insertUserInfo(VendorID, VendorName, UserID, APIVerificationCode, SellerTimeZone, RegistrationStatus, "true", mobile);
                            } else {
                                sTradoDB.updateCheckedStatusByID(VendorID);
                            }

                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
                                    return;
                                }
                            }

                            DialogUtil.hideProgressDialog(progressDialog);
                            Toast.makeText(getApplicationContext(), "Login Successful", Toast.LENGTH_LONG).show();
                            alertDialogSavePassword();

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        DialogUtil.hideProgressDialog(progressDialog);
                        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
                    }

                } catch (JSONException e1) {
                    e1.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_SocialLoginActivity.this.isFinishing() || STrado_SocialLoginActivity.this.isDestroyed()) {
                        return;
                    }
                }

                DialogUtil.hideProgressDialog(progressDialog);
                Toast.makeText(STrado_SocialLoginActivity.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void alertDialogSavePassword() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(STrado_SocialLoginActivity.this);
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
                SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean("loginStatus", true);
                // editor.putString("UserID", emailID);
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
        String RegistrationStatus = sTradoDB.getRegistrationStatus();
        if (RegistrationStatus.equalsIgnoreCase("Complete")) {
            if (sTradoDB.getMobile().isEmpty()) {
                Intent intent = new Intent(STrado_SocialLoginActivity.this, STrado_SendMobile.class);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(STrado_SocialLoginActivity.this, STrado_Dashboard.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }

        } else {
            if (sTradoDB.getMobile().isEmpty()) {
                Intent intent = new Intent(STrado_SocialLoginActivity.this, STrado_SendMobile.class);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(STrado_SocialLoginActivity.this, My_Accounts.class);
                startActivity(intent);
                finish();
            }
        }
    }
}
