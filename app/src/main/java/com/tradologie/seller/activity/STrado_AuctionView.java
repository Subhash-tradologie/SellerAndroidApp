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
import androidx.appcompat.widget.Toolbar;



import android.text.Html;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.STrado_AuctionItemListAdapter;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.STrado_AuctionItemListData;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.TimeZone;

public class STrado_AuctionView extends AppCompatActivity{

    STrado_AuctionItemListData auctionItemDataSet;
    ArrayList<STrado_AuctionItemListData> auctionItemList;
    STrado_AuctionItemListAdapter adapter;
    ListView itemListListView;


    SharedPreferences sharedPreferences;
    Toolbar mActionBar;
    TextView toolBarTitle;
    STradoDB stradoDB;
    String Token;
    String VenderID;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;

    LinearLayout progress_wheel_layout;
    LinearLayout layoutBanker;
    LinearLayout productHeader;

    TextView txtEnquiryCode;
    TextView txtPODischarge;
    TextView txtPaymentTerm;
    TextView txtPartialDelivery;
    TextView txtPreferedDate;
    TextView txtTotalQuantity;
    TextView txtDODispatch;
    TextView txtEnquiryName;
    TextView txtSODelivery;
    TextView txtCurrency;
    TextView txtStatus;
    TextView txtStartDate;
    TextView txtEnddate;
    TextView txtMinOrder;
    TextView txtLocationOfdelivery;
    TextView txtRemarks;
    TextView txtLcDocument;
    TextView txtBankerNameAddress;

    double AuctionRefAmt = 0;
    double AuctionSellerMarginPer = 0;
    String TotalQuantity = "";
    String MinQuantity = "";
    String AuctionCode;
    String AuctionID;
    Spanned viewLCDoc;
    SwipeRefreshLayout mSwipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_auctionview);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        stradoDB = new STradoDB(this);
        Token = stradoDB.getToken();
        VenderID = stradoDB.getVenderID();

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
                SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("caseNumber", Integer.valueOf(getResources().getString(R.string.defaultcasevalue)));
                editor.commit();
                Intent intent1 = new Intent(STrado_AuctionView.this, STrado_Dashboard.class);
                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent1);
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.enquirySellerAcceptance));
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

                    /*TypeCasting textView*/
        txtEnquiryCode = (TextView) findViewById(R.id.txtEnquiryCode);
        txtPODischarge = (TextView) findViewById(R.id.txtPODischarge);
        txtPaymentTerm = (TextView) findViewById(R.id.txtPaymentTerm);
        txtPartialDelivery = (TextView) findViewById(R.id.txtPartialDelivery);
        txtPreferedDate = (TextView) findViewById(R.id.txtPreferedDate);
        txtTotalQuantity = (TextView) findViewById(R.id.txtTotalQuantity);
        txtDODispatch = (TextView) findViewById(R.id.txtDODispatch);
        txtEnquiryName = (TextView) findViewById(R.id.txtEnquiryName);
        txtSODelivery = (TextView) findViewById(R.id.txtSODelivery);
        txtCurrency = (TextView) findViewById(R.id.txtCurrency);
        txtStatus = (TextView) findViewById(R.id.txtStatus);
        txtStartDate = (TextView) findViewById(R.id.txtStartDate);
        txtEnddate = (TextView) findViewById(R.id.txtEndDate);
        txtMinOrder = (TextView) findViewById(R.id.txtMinOrder);
        txtLocationOfdelivery = (TextView) findViewById(R.id.txtLocationOfdelivery);
        txtRemarks = (TextView) findViewById(R.id.txtRemarks);
        txtLcDocument = (TextView) findViewById(R.id.txtLcDocument);
        txtBankerNameAddress = (TextView) findViewById(R.id.txtBankerNameAddress);

        itemListListView = (ListView) findViewById(R.id.itemList);
        auctionItemList = new ArrayList<STrado_AuctionItemListData>();
        progress_wheel_layout = (LinearLayout) findViewById(R.id.progress_wheel_layout);
        layoutBanker = (LinearLayout) findViewById(R.id.layoutBanker);
        productHeader = (LinearLayout) findViewById(R.id.productHeader);

        AuctionCode = sharedPreferences.getString("AuctionCode", "");
        getAuctionDetail(AuctionCode);
        mSwipeRefreshLayout = (SwipeRefreshLayout) findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getAuctionDetail(AuctionCode);
            }
        });
    }

    public void getAuctionDetail(String AuctionCode) {
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionDetail";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("AuctionCode", AuctionCode);
        params.put("VendorID", VenderID);
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_AuctionView.this.isFinishing() || STrado_AuctionView.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            JSONObject c = response.getJSONObject(TAG_DETAIL);
                            AuctionID = c.getString("AuctionID");
                            String AuctionCode = c.getString("AuctionCode");
                            String AuctionName = c.getString("AuctionName");
                            AuctionRefAmt = Double.parseDouble(c.getString("AuctionRefAmt"));
                            AuctionSellerMarginPer = Double.parseDouble(c.getString("AuctionSellerMarginPer"));
                            String LocationOfDelivery = c.getString("LocationOfDelivery");
                            String PortOfDischarge = c.getString("PortOfDischarge");
                            String DeliveryState = c.getString("DeliveryState");
                            String PaymentTerm = c.getString("PaymentTerm");
                            String LCDocUrl = c.getString("LCDocUrl");
                            String CurrencyCode = c.getString("CurrencyCode");
                            String PartialDelivery = c.getString("PartialDelivery");
                            String Status = c.getString("Status");
                            String StartDate = c.getString("StartDate");
                            StartDate = getDateTimeByHome(StartDate);
                            String EndDate = c.getString("EndDate");
                            EndDate = getDateTimeByHome(EndDate);
                            TotalQuantity = c.getString("TotalQuantity");
                            MinQuantity = c.getString("MinQuantity");
                            String deliveryLastDate = c.getString("deliveryLastDate");
                            deliveryLastDate = getDateTimeByHome(deliveryLastDate);
                            String BankerName = c.getString("BankerName");
                            String Remarks = c.getString("Remarks");
                            String PreferredDate = c.getString("PreferredDate");
                            PreferredDate = getDateTimeByHome(PreferredDate);
                            setDataToTextView(AuctionCode, PortOfDischarge, PaymentTerm, PartialDelivery, TotalQuantity, deliveryLastDate, AuctionName,
                                    CurrencyCode, Status, StartDate, EndDate, MinQuantity, LocationOfDelivery, Remarks, LCDocUrl, DeliveryState, BankerName,
                                    PreferredDate);
                            SharedPreferences.Editor editors = sharedPreferences.edit();
                            editors.putString("AuctionID", AuctionID);
                            editors.commit();
                            JSONArray array = c.getJSONArray("AuctionTranList");
                            for (int i = 0; i < array.length(); i++) {
                                JSONObject c1 = array.getJSONObject(i);
                                String AuctionTranID = c1.getString("AuctionTranID");
                                String CategoryID = c1.getString("CategoryID");
                                String CustomCategory = c1.getString("CustomCategory");
                                String AttributeValue1 = c1.getString("AttributeValue1");
                                String AttributeValue2 = c1.getString("AttributeValue2");
                                String Quantity = c1.getString("Quantity");
                                String AuctionDocsUrl = c1.getString("AuctionDocsUrl");
                                String PackingType = c1.getString("PackingType");
                                String PackingSize = c1.getString("PackingSize");
                                String PackingImageUrl = c1.getString("PackingImageUrl");
                                String Description = c1.getString("Description");

                                auctionItemDataSet = new STrado_AuctionItemListData(AuctionTranID, CategoryID, CustomCategory, AttributeValue1, AttributeValue2,
                                        Quantity, AuctionDocsUrl, PackingType, PackingSize, PackingImageUrl,Description);
                                auctionItemList.add(auctionItemDataSet);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_AuctionView.this.isFinishing() || STrado_AuctionView.this.isDestroyed()) {
                            return;
                        }
                    }

                    setAdapterToListView();
                    progress_wheel_layout.setVisibility(View.GONE);
                    mSwipeRefreshLayout.setRefreshing(false);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_AuctionView.this.isFinishing() || STrado_AuctionView.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(STrado_AuctionView.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setDataToTextView(String auctionCode, String portOfDischarge, String paymentTerm, String partialDelivery, String totalQuantity,
                                   String deliveryLastDate, String auctionName, String currencyCode, String status, String startDate, String endDate,
                                   String minQuantity, String locationOfDelivery, String remarks, String lcDocUrl, String DeliveryState, String BankerName,
                                   String PreferredDate) {
        txtEnquiryCode.setText(":  " + auctionCode);
        txtPODischarge.setText(":  " + portOfDischarge);
        txtPartialDelivery.setText(":  " + partialDelivery);
        txtPreferedDate.setText(":  " + getDateFormat(PreferredDate));

        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        DateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy");
        try {
            Date date = inputFormat.parse(deliveryLastDate);
            String tempDate = outputFormat.format(date);
            txtDODispatch.setText(":  " + tempDate);
        } catch (Exception e) {
            e.printStackTrace();
        }

        txtTotalQuantity.setText(":  " + totalQuantity);
        txtEnquiryName.setText(":  " + auctionName);
        txtSODelivery.setText(":  " + DeliveryState);
        txtCurrency.setText(":  " + currencyCode);
        txtStatus.setText(":  " + status);
        txtStartDate.setText(":  " + getDateFormat(startDate));
        txtEnddate.setText(":  " + getDateFormat(endDate));
        txtLocationOfdelivery.setText(":  " + locationOfDelivery);
        txtMinOrder.setText(":  " + minQuantity);
        txtBankerNameAddress.setText(":  " + BankerName);
        txtRemarks.setText(":  " + remarks);
        if (paymentTerm.equalsIgnoreCase("LC")) {
            layoutBanker.setVisibility(View.VISIBLE);
        } else {
            layoutBanker.setVisibility(View.GONE);
        }
        txtPaymentTerm.setText(":  " + paymentTerm);
        if (!lcDocUrl.equalsIgnoreCase("")) {
            txtLcDocument.setVisibility(View.VISIBLE);
            txtLcDocument.setLinkTextColor(getResources().getColor(R.color.orangeText));
            String linkEbroucer = "<a href=" + lcDocUrl + "> View Details</a>";
            viewLCDoc = Html.fromHtml(linkEbroucer);
            txtLcDocument.setMovementMethod(LinkMovementMethod.getInstance());
            txtLcDocument.setText(viewLCDoc);
        }

    }
    public String getDateFormat(String dateValue){
        String tempDate ="";
        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        DateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm");
        try {
            Date date = inputFormat.parse(dateValue);
            tempDate = outputFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tempDate;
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

    private void setAdapterToListView() {
        if (auctionItemList.size() > 0) {
            itemListListView.setVisibility(View.VISIBLE);
            productHeader.setVisibility(View.VISIBLE);
            adapter = new STrado_AuctionItemListAdapter(STrado_AuctionView.this, R.layout.strado_auctionitemlistrow, auctionItemList);
            itemListListView.setAdapter(adapter);
            setDynamicHeight(itemListListView);
        } else {
            productHeader.setVisibility(View.GONE);
            itemListListView.setVisibility(View.GONE);
        }
    }

    public static void setDynamicHeight(ListView listView) {
        ListAdapter adapter = listView.getAdapter();
        //check adapter if null
        if (adapter == null) {
            return;
        }
        int height = 0;
        int desiredWidth = View.MeasureSpec.makeMeasureSpec(listView.getWidth(), View.MeasureSpec.UNSPECIFIED);
        for (int i = 0; i < adapter.getCount(); i++) {
            View listItem = adapter.getView(i, null, listView);
            listItem.measure(desiredWidth, View.MeasureSpec.UNSPECIFIED);
            height += listItem.getMeasuredHeight();
        }
        ViewGroup.LayoutParams layoutParams = listView.getLayoutParams();
        layoutParams.height = height + (listView.getDividerHeight() * (adapter.getCount() - 1));
        listView.setLayoutParams(layoutParams);
        listView.requestLayout();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }
}