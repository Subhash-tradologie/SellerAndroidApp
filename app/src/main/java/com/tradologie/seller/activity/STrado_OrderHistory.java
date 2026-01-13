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



import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.NegotiationItemClickListener;
import com.tradologie.supplier.adapter.STrado_OrderHistory_Recycler;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.STrado_NegotiationListData;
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
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

public class STrado_OrderHistory extends AppCompatActivity implements NegotiationItemClickListener {

    String Token;
    String VenderID;
    private STradoDB sTradoDB;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    JSONArray details;
    Toolbar mActionBar;
    TextView toolBarTitle;
    LinearLayout progress_wheel_layout;

    private RelativeLayout nodatatextlayout;
    private LinearLayout layoutFilter;
    private RecyclerView rv;
    private AutoCompleteTextView textSearch;
    ImageView textClear;
    String[] filterList;
    List<String> mfilterList;
    Spinner spr_filterType;
    String spr_SelectedValue = "";

    STrado_NegotiationListData orderHistoryData;
    ArrayList<STrado_NegotiationListData> orderHistoryList;
    STrado_OrderHistory_Recycler adapter;
    CustomSwipeRefresh mSwipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        setContentView(R.layout.strado_order_history);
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

        View im1 = mActionBar.findViewById(R.id.action_logo);
        im1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
               /* SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("caseNumber", Integer.valueOf(getResources().getString(R.string.defaultcasevalue)));
                editor.commit();
                Intent intent1 = new Intent(STrado_OrderHistory.this, STrado_Dashboard.class);
                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent1);*/
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.titleOrderHistory));
        Utils.setFonts(STrado_OrderHistory.this, toolBarTitle);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);


        progress_wheel_layout = (LinearLayout) findViewById(R.id.progress_wheel_layout);
        rv = (RecyclerView) findViewById(R.id.orderHistoryList);
        nodatatextlayout = findViewById(R.id.nodatatextlayout);
        layoutFilter = findViewById(R.id.layoutFilter);
        final LinearLayoutManager llm = new LinearLayoutManager(this);
        rv.addItemDecoration(new SimpleDividerItemDecoration(this));
        rv.setLayoutManager(llm);
       // rv.setHasFixedSize(true);

        orderHistoryList = new ArrayList<STrado_NegotiationListData>();
        spr_filterType = (Spinner) findViewById(R.id.spr_filterType);
        textClear = (ImageView) findViewById(R.id.textClear);
        textSearch = (AutoCompleteTextView) findViewById(R.id.searchSupplier);

        mSwipeRefreshLayout = (CustomSwipeRefresh) findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getOrderHistoryList();
            }
        });

        rv.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                mSwipeRefreshLayout.setEnabled(llm.findFirstCompletelyVisibleItemPosition() == 0);
            }

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            }
        });
        getOrderHistoryList();
    }

    public void getOrderHistoryList() {
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionOrderHistoryList";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("VendorID", VenderID);
        params.put("FilterAuction", "");
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_OrderHistory.this.isFinishing() || STrado_OrderHistory.this.isDestroyed()) {
                            return;
                        }
                    }
                    success = response.getInt(TAG_SUCCESS);
                    orderHistoryList.clear();
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            details = response.getJSONArray(TAG_DETAIL);
                            for (int i = 0; i < details.length(); i++) {
                                JSONObject c = details.getJSONObject(i);
                                String AuctionID = c.getString("AuctionID");
                                String AuctionCode = c.getString("AuctionCode");
                                String AuctionName = c.getString("AuctionName");
                                String CustomerID = c.getString("CustomerID");
                                String CustomerName = c.getString("CustomerName");
                                String TotalQuantity = c.getString("TotalQuantity");
                                String MinQuantity = c.getString("MinQuantity");
                                String ParticipateQuantity = c.getString("ParticipateQuantity");
                                String PONo = c.getString("PONo");
                                String AuctionCharge = c.getString("AuctionCharge");
                                String AcceptanceStatus = c.getString("AcceptanceStatus");
                                String CounterStatus = c.getString("CounterStatus");
                                String OrderStatus = c.getString("OrderStatus");
                                String Remarks = c.getString("Remarks");
                                String IsStarted = c.getString("IsStarted");
                                String Isclosed = c.getString("Isclosed");
                                String DeliveryLastDate = c.getString("DeliveryLastDate");
                                DeliveryLastDate = getDateTimeByHome(DeliveryLastDate);
                                String StartDate = c.getString("StartDate");
                                StartDate = getDateTimeByHome(StartDate);
                                String EndDate = c.getString("EndDate");
                                EndDate = getDateTimeByHome(EndDate);
                                String PreferredDate = c.getString("PreferredDate");
                                PreferredDate = getDateTimeByHome(PreferredDate);
                                String TotalOrderQuantity = c.getString("TotalOrderQuantity");

                                orderHistoryData = new STrado_NegotiationListData(AuctionID, AuctionCode, AuctionName, CustomerID, CustomerName,
                                        TotalQuantity, MinQuantity, ParticipateQuantity, PONo, AuctionCharge, AcceptanceStatus, CounterStatus, OrderStatus,
                                        Remarks, IsStarted, Isclosed, DeliveryLastDate, StartDate, EndDate, PreferredDate, TotalOrderQuantity);
                                orderHistoryList.add(orderHistoryData);
                            }

                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                if (STrado_OrderHistory.this.isFinishing() || STrado_OrderHistory.this.isDestroyed()) {
                                    return;
                                }
                            }

                            setAdapter();
                            progress_wheel_layout.setVisibility(View.GONE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        setAdapter();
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
                    if (STrado_OrderHistory.this.isFinishing() || STrado_OrderHistory.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(STrado_OrderHistory.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void setAdapter() {
        if (orderHistoryList.size() > 0) {
            nodatatextlayout.setVisibility(View.GONE);
            layoutFilter.setVisibility(View.VISIBLE);
            rv.setVisibility(View.VISIBLE);
            adapter = new STrado_OrderHistory_Recycler(this, orderHistoryList);
            rv.setAdapter(adapter);
            adapter.setClickListener(STrado_OrderHistory.this);
        } else {
            layoutFilter.setVisibility(View.GONE);
            nodatatextlayout.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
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
    protected void onResume() {
        super.onResume();
        textSearch.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
                if (adapter != null) {
                    if (!s.toString().equalsIgnoreCase("")) {
                        adapter.filter(s.toString(), spr_SelectedValue);
                    } else {
                        adapter.filter("", spr_SelectedValue);
                    }
                }

                if (s.length() > 0) {
                    textClear.setVisibility(View.VISIBLE);
                } else {
                    textClear.setVisibility(View.GONE);
                }
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
        });

        textClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                textSearch.setText("");
            }
        });
        setSpinnerFilterType();
    }

    private void setSpinnerFilterType() {
        filterList = getResources().getStringArray(R.array.sprfilterOrderHistory);
        mfilterList = new ArrayList<>(Arrays.asList(filterList));
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(STrado_OrderHistory.this, android.R.layout.simple_spinner_dropdown_item, mfilterList) {
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                tv.setTextColor(Color.WHITE);
                return view;
            }
        };

        spr_filterType.setAdapter(adapter);
        // mSprCategory.setSelection(1);

        spr_filterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (view != null) {
                    TextView tv = (TextView) view;
                    tv.setTextColor(Color.WHITE);
                    spr_SelectedValue = (String) parent.getItemAtPosition(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    @Override
    public void finish() {
        super.finish();
       /* SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("caseNumber", Integer.valueOf(getResources().getString(R.string.defaultcasevalue)));
        editor.commit();
        Intent dasboard = new Intent(STrado_OrderHistory.this,STrado_Dashboard.class);
        dasboard.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(dasboard);*/
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);

    }

    @Override
    public void onClick(View view, int position) {
        STrado_NegotiationListData currentData = orderHistoryList.get(position);
        String isClosed = currentData.getIsclosed();
        if (isClosed.equalsIgnoreCase("true")) {
            SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("CustomerID", currentData.getCustomerID().toString());
            editor.putString("AuctionID", currentData.getAuctionID().toString());
            editor.putString("AuctionCode", currentData.getAuctionCode().toString());
            editor.putString("PONo", currentData.getPONo().toString());
            editor.putString("counterStatus", currentData.getCounterStatus().toString());
            editor.putString("orderStatus", currentData.getOrderStatus().toString());
            editor.commit();
            Intent paymentIntent = new Intent(STrado_OrderHistory.this, STrado_Counter_Offer.class);
            startActivity(paymentIntent);
        }
    }
}
