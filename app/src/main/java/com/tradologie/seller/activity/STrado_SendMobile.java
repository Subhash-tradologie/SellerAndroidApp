package com.tradologie.supplier.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;





import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;



import android.util.Patterns;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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

public class STrado_SendMobile extends AppCompatActivity {


    Toolbar toolbar;
    TextView toolBarTitle;
    LinearLayout progress_wheel_layout;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    STradoDB stradodb;
    EditText input_Mobile;
    private Button btnContinue;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        setContentView(R.layout.strado_sendmobile);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setElevation(5);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolBarTitle = (TextView) toolbar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText("Tradologie.Com");
        Utils.setFonts(STrado_SendMobile.this, toolBarTitle);
        progress_wheel_layout = findViewById(R.id.progress_wheel_layout);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        stradodb = new STradoDB(this);

        input_Mobile = findViewById(R.id.edit_fmobile);
        btnContinue = findViewById(R.id.btnContinue);
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMobileAndCategory();
            }
        });

    }


    public void sendMobileAndCategory() {

        if (!validate()) {
            return;
        }
        sendData();
    }

    public boolean validate() {
        boolean valid = true;
        String mobile = input_Mobile.getText().toString().trim();

        if (mobile.isEmpty() || mobile.length() < 10 || !Patterns.PHONE.matcher(mobile).matches()) {
            input_Mobile.setError("enter a valid mobile number");
            valid = false;
        } else {
            input_Mobile.setError(null);
        }
        return valid;
    }

    public void sendData() {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        final String VendorID = stradodb.getVenderID();
        final String mobileNo = input_Mobile.getText().toString().trim();

        String uploadUrl = SessionManager.TradoAPI + "RegisterOtherDetail";
        RequestParams requestParams = new RequestParams();
        requestParams.put("Token", getResources().getString(R.string.tokenvalue));
        requestParams.put("MobileNo", mobileNo);
        requestParams.put("VendorID", VendorID);

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadUrl, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_SendMobile.this.isFinishing() || STrado_SendMobile.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.success))) {

                        stradodb.updateMobileNumber(VendorID, mobileNo);

                        String RegistrationStatus = stradodb.getRegistrationStatus();


                        progress_wheel_layout.setVisibility(View.GONE);

                        if (RegistrationStatus.equalsIgnoreCase("Complete")) {
                            Intent intent = new Intent(STrado_SendMobile.this, STrado_Dashboard.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            finish();

                        } else {
                            Intent intent = new Intent(STrado_SendMobile.this, My_Accounts.class);
                            startActivity(intent);
                            finish();
                        }

                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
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
                    if (STrado_SendMobile.this.isFinishing() || STrado_SendMobile.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_SendMobile.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public void onBackPressed() {
        Intent intent = new Intent(STrado_SendMobile.this, STrado_LoginSplash.class);
        startActivity(intent);
        finish();
    }
}
