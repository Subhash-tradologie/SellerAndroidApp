package com.tradologie.supplier.activity;

import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;





import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;



import androidx.recyclerview.widget.RecyclerView;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;



import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.NotificationAdapter;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.Notification_Model;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class STrado_Notification extends AppCompatActivity {


    String TAG_SUCCESS;
    String TAG_DETAIL;

    Toolbar mActionBar;
    TextView toolBarTitle;
    STradoDB sTradoDB;
    int success;
    String Token;
    String VenderID;
    JSONArray details;

    LinearLayout progress_wheel_layout;
    RelativeLayout nodatatextlayout;

    ArrayList<Notification_Model> notificationList;
    private RecyclerView rvNotification;
    NotificationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.activity_notification);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        sTradoDB = new STradoDB(this);
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();

        mActionBar = (Toolbar) findViewById(R.id.toolbars);
        if (mActionBar != null) {
            setSupportActionBar(mActionBar);
        }
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setElevation(5);
        getSupportActionBar().setHomeButtonEnabled(true);


        mActionBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.notification));
        Utils.setFonts(STrado_Notification.this, toolBarTitle);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        notificationList = new ArrayList<>();

        progress_wheel_layout = findViewById(R.id.progress_wheel_layout);
        nodatatextlayout = findViewById(R.id.nodatatextlayout);
        rvNotification = findViewById(R.id.rvNotificationList);
        rvNotification.setLayoutManager(new LinearLayoutManager(this));
       // rvNotification.setHasFixedSize(true);

        retrieveOnlineNotificationData();
    }

    private void retrieveOnlineNotificationData() {
        final RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("VendorID", VenderID);

        final String uploadWebsite = SessionManager.TradoAPI + "FCMLogNotification";
        AsyncHttpClient client = new AsyncHttpClient();
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Notification.this.isFinishing() || STrado_Notification.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);

                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        details = response.getJSONArray(TAG_DETAIL);
                        new getNotificationAlert().execute(details);
                    } else {
                        rvNotification.setVisibility(View.GONE);
                        nodatatextlayout.setVisibility(View.VISIBLE);
                    }
                    progress_wheel_layout.setVisibility(View.GONE);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Notification.this.isFinishing() || STrado_Notification.this.isDestroyed()) {
                        return;
                    }
                }
                Toast.makeText(STrado_Notification.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
            }
        });
    }


    private class getNotificationAlert extends AsyncTask<JSONArray, Void, String> {
        @Override
        protected String doInBackground(JSONArray... params) {
            notificationList.clear();
            for (int i = 0; i < params[0].length(); i++) {
                try {
                    JSONObject c = params[0].getJSONObject(i);
                    String ContentText = c.getString("ContentText");
                    String ContentTitle = c.getString("ContentTitle");
                    Long EndDateTime = c.getLong("EndDateTime");
                    String ExtType = c.getString("ExtType");
                    String FCMLogID = c.getString("FCMLogID");
                    String ImageUrl = c.getString("ImageUrl");
                    String NotificationID = c.getString("NotificationID");
                    String NotificationType = c.getString("NotificationType");
                    String Priority = c.getString("Priority");
                    String Source = c.getString("Source");
                    Long StartDateTime = c.getLong("StartDateTime");
                    String UpdatedDate = c.getString("UpdatedDate");
                    String UserType = c.getString("UserType");

                    Notification_Model notification_model = new Notification_Model(ContentText, ContentTitle, String.valueOf(EndDateTime), ExtType, FCMLogID, ImageUrl,
                            NotificationID, NotificationType, Priority, Source, String.valueOf(StartDateTime), UpdatedDate, UserType);
                    notificationList.add(notification_model);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            return null;
        }

        protected void onPostExecute(String object) {
            rvNotification.setVisibility(View.VISIBLE);
            nodatatextlayout.setVisibility(View.GONE);
            adapter = new NotificationAdapter(STrado_Notification.this, notificationList);
            rvNotification.setAdapter(adapter);
        }
    }
    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }
}
