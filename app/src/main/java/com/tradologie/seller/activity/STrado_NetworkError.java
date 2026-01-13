package com.tradologie.supplier.activity;


import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;





import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;



import android.telephony.TelephonyManager;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public class STrado_NetworkError extends AppCompatActivity {
    Toolbar mActionBar;
    private ConnectivityManager connManager;
    private NetworkInfo mWifi;
    private NetworkInfo mobile;
    private boolean internetavailable;
    private Button btnRetry;
    SharedPreferences sharedPreferences;
    TextView toolBarTitle;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        setContentView(R.layout.strado_network_error);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        mActionBar = (Toolbar) findViewById(R.id.toolbar);
        if (mActionBar != null) {
            setSupportActionBar(mActionBar);
            getSupportActionBar().setElevation(10);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText("Tradologie.Com");
        Utils.setFonts(STrado_NetworkError.this,toolBarTitle);

    }

    @Override
    protected void onResume() {
        super.onResume();
        connManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        mobile = connManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);

        btnRetry = (Button) findViewById(R.id.btnRetry);
        btnRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TelephonyManager simStatus = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                int simState = simStatus.getSimState();
                connManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
                mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                mobile = connManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
                if (simState == 0) {
                    if (mWifi.isConnected()) {
                        new checkInternet().execute();
                    } else {
                        Toast.makeText(getApplicationContext(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();

                    }
                } else {
                    if (mWifi.isConnected() || mobile.isConnected()) {
                        new checkInternet().execute();
                    } else {
                        Toast.makeText(getApplicationContext(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();

                    }
                }
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }

    class checkInternet extends AsyncTask<String, String, String> {
        @Override
        protected String doInBackground(String... params) {
            internetavailable = isInternetConnected();
            return null;
        }

        protected void onPostExecute(String file_url) {
            if ((mWifi.isConnected() || mobile.isConnected()) && internetavailable == true) {
                finish();
            } else {
                Toast.makeText(getApplicationContext(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
            }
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

        }
        return false;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
