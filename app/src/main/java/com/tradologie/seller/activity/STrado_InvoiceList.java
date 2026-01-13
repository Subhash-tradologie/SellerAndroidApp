package com.tradologie.supplier.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;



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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.STrado_InvoiceRecycler;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.STrado_InvoiceData;
import com.tradologie.supplier.other.SimpleDividerItemDecoration;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.TimeZone;

public class STrado_InvoiceList extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    Toolbar mActionBar;
    TextView toolBarTitle;
    ImageView img_AddInvoice;
    STradoDB stradoDB;
    String vendorID;
    String Token;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    JSONArray details;
    private RecyclerView rvInvoice;
    private RelativeLayout nodatatextlayout;
    LinearLayout progress_wheel_layout;

    STrado_InvoiceData invoiceDataSet;
    STrado_InvoiceRecycler adapter;
    ArrayList<STrado_InvoiceData> invoiceList;
    CustomSwipeRefresh mSwipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_invoice);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        mActionBar = (Toolbar) findViewById(R.id.toolbars);
        if (mActionBar != null) {
            setSupportActionBar(mActionBar);
            // getSupportActionBar().setTitle(getResources().getString(R.string.addNote));
        }
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setElevation(10);
        getSupportActionBar().setHomeButtonEnabled(true);

        mActionBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.titleInvoice));
        Utils.setFonts(STrado_InvoiceList.this,toolBarTitle);

        img_AddInvoice = (ImageView) mActionBar.findViewById(R.id.img_AddAuction);
        img_AddInvoice.setVisibility(View.VISIBLE);
        stradoDB = new STradoDB(this);
        vendorID = stradoDB.getVenderID();
        Token = stradoDB.getToken();
        progress_wheel_layout = (LinearLayout) findViewById(R.id.progress_wheel_layout);
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        img_AddInvoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("mode","add");
                editor.commit();
                Intent invoiceDetail = new Intent(STrado_InvoiceList.this, STrado_InvoiceBillingDispatch.class);
                startActivity(invoiceDetail);
            }
        });

        View im1 = mActionBar.findViewById(R.id.action_logo);
        im1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("caseNumber", Integer.valueOf(getResources().getString(R.string.defaultcasevalue)));
                editor.commit();
                Intent intent1 = new Intent(STrado_InvoiceList.this, STrado_Dashboard.class);
                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent1);
                finish();
            }
        });

        invoiceList = new ArrayList<STrado_InvoiceData>();
        rvInvoice = (RecyclerView) findViewById(R.id.rvInvoice);
        nodatatextlayout = findViewById(R.id.nodatatextlayout);
        rvInvoice.addItemDecoration(new SimpleDividerItemDecoration(this));
        final LinearLayoutManager llm = new LinearLayoutManager(this);
        rvInvoice.setLayoutManager(llm);
      //  rvInvoice.setHasFixedSize(true);
        mSwipeRefreshLayout = (CustomSwipeRefresh) findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getInvoiceList();

            }
        });

        rvInvoice.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                mSwipeRefreshLayout.setEnabled(llm.findFirstCompletelyVisibleItemPosition() == 0);
            }

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            }
        });
        getInvoiceList();
    }

    private void getInvoiceList() {
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionInvoiceList";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        requestParams.put("Token", Token);
        requestParams.put("VendorID", vendorID);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_InvoiceList.this.isFinishing() || STrado_InvoiceList.this.isDestroyed()) {
                            return;
                        }
                    }
                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            invoiceList.clear();
                            details = response.getJSONArray(TAG_DETAIL);
                            for (int i = 0; i < details.length(); i++) {
                                JSONObject c = details.getJSONObject(i);
                                String AuctionInvoiceID = c.getString("AuctionInvoiceID");
                                String OrderID = c.getString("OrderID");
                                String InvoiceStatus = c.getString("InvoiceStatus");
                                String SupplierStatus = c.getString("SupplierStatus");
                                String AuctionInvoiceNo = c.getString("AuctionInvoiceNo");
                                String OrderNo = c.getString("OrderNo");
                                String Invoicedate = c.getString("Invoicedate");
                                Invoicedate = getDateTimeByHome(Invoicedate);
                                String TruckNo = c.getString("TruckNo");
                                String GrossWeight = c.getString("GrossWeight");
                                String TareWeight = c.getString("TareWeight");
                                String NetWeight = c.getString("NetWeight");
                                invoiceDataSet = new STrado_InvoiceData(AuctionInvoiceID, OrderID, InvoiceStatus, SupplierStatus, AuctionInvoiceNo, OrderNo,
                                Invoicedate, TruckNo, GrossWeight, TareWeight, NetWeight);
                                invoiceList.add(invoiceDataSet);

                            }
                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                if (STrado_InvoiceList.this.isFinishing() || STrado_InvoiceList.this.isDestroyed()) {
                                    return;
                                }
                            }

                            setAdapterToList();
                            progress_wheel_layout.setVisibility(View.GONE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        setAdapterToList();
                        progress_wheel_layout.setVisibility(View.GONE);
                    }
                    mSwipeRefreshLayout.setRefreshing(false);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_InvoiceList.this.isFinishing() || STrado_InvoiceList.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                nodatatextlayout.setVisibility(View.VISIBLE);
                Toast.makeText(STrado_InvoiceList.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void setAdapterToList() {
        if (invoiceList.size() > 0) {
            nodatatextlayout.setVisibility(View.GONE);
            rvInvoice.setVisibility(View.VISIBLE);
            adapter = new STrado_InvoiceRecycler(STrado_InvoiceList.this, invoiceList);
            rvInvoice.setAdapter(adapter);
        } else {
            nodatatextlayout.setVisibility(View.VISIBLE);
            rvInvoice.setVisibility(View.GONE);
        }
    }

    public String getDateTimeByHome(String fullDate) {
        fullDate = fullDate.replace("T", " ");
        SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        df.setTimeZone(TimeZone.getTimeZone("UTC"));
        String formattedDate = "";
        try {
            Date date = df.parse(fullDate);
            df.setTimeZone(TimeZone.getDefault());
            formattedDate = df.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return formattedDate;
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }
}
