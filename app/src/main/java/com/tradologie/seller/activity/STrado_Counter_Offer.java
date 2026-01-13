package com.tradologie.supplier.activity;

import android.app.Dialog;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;



import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.STrado_Inspection_Recycler;
import com.tradologie.supplier.adapter.STrado_RateItemList_Recycler;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.localstorage.FileUtils;
import com.tradologie.supplier.other.STrado_InspectionData;
import com.tradologie.supplier.other.SimpleDividerItemDecoration;
import com.tradologie.supplier.other.Trado_RateListData;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.timer.CountdownView;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.SessionManager;
import com.tradologie.supplier.utils.Utility;

import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.data.UploadNotificationConfig;
import net.gotev.uploadservice.data.UploadNotificationStatusConfig;
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;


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
import java.util.UUID;

public class STrado_Counter_Offer extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "FileChooser";
    private static final int REQUEST_CODE = 6388;
    String filepath = "";
    String mimeTypes = "";
    String fileName = "";
    String fileExt = "";

    SharedPreferences sharedPreferences;
    Toolbar mActionBar;
    TextView toolBarTitle;
    String vendorID;
    String CustomerID;
    String Token;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    JSONArray details;
    Button btnAccept, btnReject;
    ArrayList<Trado_RateListData> rateList;
    RecyclerView recyclerView;
    STrado_RateItemList_Recycler adapter;
    LinearLayout progress_wheel_layout;
    LinearLayout layoutStatusAcceptReject;
    LinearLayout layoutCounterAccepreject;
    LinearLayout layoutOrderProcess;
    Button btnAcceptOrderProcess;
    CheckBox chkConfirmOrder;
    CheckBox chkAcceptTerm;
    TextView txtcounterStatus;

    /*For PO Document*/
    LinearLayout layoutPO;
    TextView txtPoReferenceNo;
    Button btnViewPo;
    Button btnAcceptPo;

    /*For Payment Document*/
    LinearLayout layoutPaymentDocument;
    LinearLayout layoutInspectionDocumentHeader;
    Button btnViewPaymentDocument;
    Button btnNext;
    LinearLayout layoutCountDownLeftTimer;
    CountdownView cv_countdownTimer;
    TextView txtTimeOutStatus;
    TextView txtDeliveryDocFileName;
    TextView txtInspectionSelectedFileName;

    /*For Inspection Document*/
    LinearLayout layoutInspectionDocument;
    Button btnInspectionSelectFile;
    Button btnInspectionSubmitFile;
    Button btnCompleteSubmission;
    EditText editRemark;
    RecyclerView rvinspectionDocumentList;
    ArrayList<STrado_InspectionData> inspectionList = new ArrayList<>();
    STrado_InspectionData inspectionData;
    STrado_Inspection_Recycler inspectionAdapter;

    /*For Delivery Document*/
    LinearLayout layoutDeliveryDocument;
    Button btnDeliveryDocumentFile;
    Button btnDeliverySubmitFile;
    EditText editDeliveryRemark;
    Button btnDeliveryCompleteSubmission;

    TextView txtSupplierName;
    TextView txtNegotiationCode;
    TextView txtPODischarge;
    TextView txtPaymentTerm;
    TextView txtPartialDelivery;
    TextView txtPreferedDate;
    TextView txtTotalQuantity;
    TextView txtDODelivery;
    TextView txtNegotiationName;
    TextView txtSODelivery;
    TextView txtCurrency;
    TextView txtStatus;
    TextView txtStartDate;
    TextView txtEnddate;
    TextView txtMinOrder;
    TextView txtBankerNameAddress;
    TextView txtLocationOfdelivery;
    TextView txtInspectionAgency;
    TextView txtRemarks;
    TextView txtPONo;
    String AuctionCode = "";
    String PODischarge = "";
    String PaymentTerm = "";
    String PartialDelivery = "";
    String PreferedDate = "";
    String TotalQuantity = "";
    String DODelivery = "";
    String NegotiationName = "";
    String SODelivery = "";
    String Currency = "";
    String Status = "";
    String StartDate = "";
    String EndDate = "";
    String MinOrder = "";
    String LocationOfdelivery = "";
    String PartialDeliveryAddress = "";
    String AgencyName;
    String Remarks = "";
    String InspectionAgencyID;
    String AgencyPhone;
    String AgencyEmail;
    String AgencyAddress;
    String CompanyName;
    String CompanyPhone;
    String CompanyEmail;
    String CompanyAddress;
    String PONo;
    String AuctionIDs;
    STradoDB stradoDB;
    String PODocumentUrl = "";
    String PaymentDocumentUrl = "";
    String orderStatus = "";
    long SellerPOReplyDate_TimeStamp = 0L;
    long SellerPaymentReplyDate_TimeStamp = 0L;
    long InspectionReplyDate_TimeStamp = 0L;
    long SellerReplyDate_TimeStamp = 0L;
    long serverTimeStamps = 0L;
    CustomSwipeRefresh mSwipeRefreshLayout;
    private UploadNotificationStatusConfig notificationChannelId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_counter_offers);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        stradoDB = new STradoDB(this);
        vendorID = stradoDB.getVenderID();
        Token = stradoDB.getToken();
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
                Intent intent1 = new Intent(STrado_Counter_Offer.this, STrado_Dashboard.class);
                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent1);
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.counterOffer));
        Utils.setFonts(STrado_Counter_Offer.this, toolBarTitle);

        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        progress_wheel_layout = (LinearLayout) findViewById(R.id.progress_wheel_layout);

        //*TypeCasting textView*//*
        txtNegotiationCode = (TextView) findViewById(R.id.txtNegotiationCode);
        txtPODischarge = (TextView) findViewById(R.id.txtPODischarge);
        txtPaymentTerm = (TextView) findViewById(R.id.txtPaymentTerm);
        txtPartialDelivery = (TextView) findViewById(R.id.txtPartialDelivery);
        txtPreferedDate = (TextView) findViewById(R.id.txtPreferedDate);
        txtTotalQuantity = (TextView) findViewById(R.id.txtTotalQuantity);
        txtDODelivery = (TextView) findViewById(R.id.txtDODelivery);
        txtNegotiationName = (TextView) findViewById(R.id.txtNegotiationName);
        txtSODelivery = (TextView) findViewById(R.id.txtSODelivery);
        txtCurrency = (TextView) findViewById(R.id.txtCurrency);
        txtStatus = (TextView) findViewById(R.id.txtStatus);
        txtStartDate = (TextView) findViewById(R.id.txtStartDate);
        txtEnddate = (TextView) findViewById(R.id.txtEndDate);
        txtMinOrder = (TextView) findViewById(R.id.txtMinOrder);
        txtBankerNameAddress = (TextView) findViewById(R.id.txtBankerNameAddress);
        txtLocationOfdelivery = (TextView) findViewById(R.id.txtLocationOfdelivery);
        txtInspectionAgency = (TextView) findViewById(R.id.txtInspectionAgency);
        txtInspectionAgency.setOnClickListener(this);
        txtRemarks = (TextView) findViewById(R.id.txtRemarks);
        txtSupplierName = (TextView) findViewById(R.id.txtSupplierName);
        txtPONo = (TextView) findViewById(R.id.txtPONo);
        btnAccept = (Button) findViewById(R.id.btnAccept);
        btnAccept.setOnClickListener(this);
        btnReject = (Button) findViewById(R.id.btnReject);
        btnReject.setOnClickListener(this);
        btnAcceptOrderProcess = (Button) findViewById(R.id.btnAcceptOrderProcess);
        btnAcceptOrderProcess.setOnClickListener(this);
        chkConfirmOrder = (CheckBox) findViewById(R.id.chkConfirmOrder);
        chkAcceptTerm = (CheckBox) findViewById(R.id.chkAcceptTerm);

        layoutStatusAcceptReject = (LinearLayout) findViewById(R.id.layoutStatusAcceptReject);
        layoutCounterAccepreject = (LinearLayout) findViewById(R.id.layoutCounterAccepreject);
        layoutOrderProcess = (LinearLayout) findViewById(R.id.layoutOrderProcess);

        txtcounterStatus = (TextView) findViewById(R.id.txtcounterStatus);
        txtDeliveryDocFileName = (TextView) findViewById(R.id.txtDeliveryDocFileName);
        txtInspectionSelectedFileName = (TextView) findViewById(R.id.txtInspectionSelectedFileName);

        txtPoReferenceNo = (TextView) findViewById(R.id.txtPoReferenceNo);
        btnViewPo = (Button) findViewById(R.id.btnViewPo);
        btnViewPo.setOnClickListener(this);
        btnAcceptPo = (Button) findViewById(R.id.btnAcceptPo);
        btnAcceptPo.setOnClickListener(this);
        layoutPO = (LinearLayout) findViewById(R.id.layoutPO);
        layoutPaymentDocument = (LinearLayout) findViewById(R.id.layoutPaymentDocument);
        btnViewPaymentDocument = (Button) findViewById(R.id.btnViewPaymentDocument);
        btnViewPaymentDocument.setOnClickListener(this);
        btnNext = (Button) findViewById(R.id.btnNext);
        btnNext.setOnClickListener(this);

        layoutCountDownLeftTimer = (LinearLayout) findViewById(R.id.layoutCountDownLeftTimer);
        cv_countdownTimer = (CountdownView) findViewById(R.id.cv_countdownTimer);
        txtTimeOutStatus = (TextView) findViewById(R.id.txtTimeOutStatus);

        layoutInspectionDocument = (LinearLayout) findViewById(R.id.layoutInspectionDocument);
        layoutInspectionDocumentHeader = (LinearLayout) findViewById(R.id.layoutInspectionDocumentHeader);
        btnInspectionSelectFile = (Button) findViewById(R.id.btnInspectionSelectFile);
        btnInspectionSelectFile.setOnClickListener(this);
        btnInspectionSubmitFile = (Button) findViewById(R.id.btnInspectionSubmitFile);
        btnInspectionSubmitFile.setOnClickListener(this);
        btnCompleteSubmission = (Button) findViewById(R.id.btnCompleteSubmission);
        btnCompleteSubmission.setOnClickListener(this);
        editRemark = (EditText) findViewById(R.id.editRemark);

        /*For Delivery Document*/
        layoutDeliveryDocument = (LinearLayout) findViewById(R.id.layoutDeliveryDocument);
        btnDeliveryDocumentFile = (Button) findViewById(R.id.btnDeliveryDocumentFile);
        btnDeliveryDocumentFile.setOnClickListener(this);
        btnDeliverySubmitFile = (Button) findViewById(R.id.btnDeliverySubmitFile);
        btnDeliverySubmitFile.setOnClickListener(this);
        editDeliveryRemark = (EditText) findViewById(R.id.editDeliveryRemark);
        btnDeliveryCompleteSubmission = (Button) findViewById(R.id.btnDeliveryCompleteSubmission);
        btnDeliveryCompleteSubmission.setOnClickListener(this);
        rateList = new ArrayList<Trado_RateListData>();
        recyclerView = (RecyclerView) findViewById(R.id.rateList);
        LinearLayoutManager llm = new LinearLayoutManager(this);
        recyclerView.addItemDecoration(new SimpleDividerItemDecoration(this));
        recyclerView.setLayoutManager(llm);
       // recyclerView.setHasFixedSize(true);

        inspectionList = new ArrayList<STrado_InspectionData>();
        rvinspectionDocumentList = (RecyclerView) findViewById(R.id.inspectionDocumentList);
        LinearLayoutManager llm1 = new LinearLayoutManager(this);
        rvinspectionDocumentList.addItemDecoration(new SimpleDividerItemDecoration(this));
        rvinspectionDocumentList.setLayoutManager(llm1);
        //recyclerView.setHasFixedSize(true);

        AuctionCode = sharedPreferences.getString("AuctionCode", "");
        CustomerID = sharedPreferences.getString("CustomerID", "");
        PONo = sharedPreferences.getString("PONo", "");
        AuctionIDs = sharedPreferences.getString("AuctionID", "");
        txtPONo.setText("PO NO: " + PONo);
        String counterStatus = sharedPreferences.getString("counterStatus", "");
        String orderStatus = sharedPreferences.getString("orderStatus", "");

        if (counterStatus.equalsIgnoreCase("Draft") && orderStatus.equalsIgnoreCase("")) {
            layoutCounterAccepreject.setVisibility(View.VISIBLE);
        } else if (orderStatus.equalsIgnoreCase("") && counterStatus.equalsIgnoreCase("Accept")) {
            layoutStatusAcceptReject.setVisibility(View.VISIBLE);
            txtcounterStatus.setText("Counter Offer Accepted");
        } else if (orderStatus.equalsIgnoreCase("") && counterStatus.equalsIgnoreCase("Reject")) {
            layoutStatusAcceptReject.setVisibility(View.VISIBLE);
            txtcounterStatus.setText("Counter Offer Rejected");
        } else if (orderStatus.equalsIgnoreCase("Draft")) {
            layoutOrderProcess.setVisibility(View.VISIBLE);
        } else if (orderStatus.equalsIgnoreCase("Accept")) {
            layoutStatusAcceptReject.setVisibility(View.VISIBLE);
            txtcounterStatus.setText("Order Accepted");
        } else if (orderStatus.equalsIgnoreCase("PoSubmitted")) {
            getPODetails();
        } else if (orderStatus.equalsIgnoreCase("PoAccepted")) {
            layoutStatusAcceptReject.setVisibility(View.VISIBLE);
            txtcounterStatus.setText("Enquiry PO Accepted");
        } else if (orderStatus.equalsIgnoreCase("PaymentDocumentUpload")) {
            getPaymentUrl();
            layoutStatusAcceptReject.setVisibility(View.VISIBLE);
            txtcounterStatus.setText("Enquiry Payment Upload");
        } else if (orderStatus.equalsIgnoreCase("PaymentDocumentAccepted")) {

        } else if (orderStatus.equalsIgnoreCase("InspectionDocumentAccepted")) {
            layoutDeliveryDocument.setVisibility(View.VISIBLE);
        } else if (orderStatus.equalsIgnoreCase("Complete")) {
            layoutStatusAcceptReject.setVisibility(View.VISIBLE);
            txtcounterStatus.setText("Auction Order " + orderStatus);
        }
        mSwipeRefreshLayout = (CustomSwipeRefresh) findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getAuctionDetail(AuctionCode);
            }
        });
        getAuctionDetail(AuctionCode);
    }

    private void getPODetails() {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "PODetail";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("AuctionID", AuctionIDs);
        params.put("VendorID", vendorID);
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            JSONObject c = response.getJSONObject(TAG_DETAIL);
                            String AuctionSupplierid = c.getString("AuctionSupplierid");
                            String FileType = c.getString("FileType");
                            String ReferenceNo = c.getString("ReferenceNo");
                            PODocumentUrl = c.getString("PODocumentUrl");
                            txtPoReferenceNo.setText("Reference No : " + ReferenceNo);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        layoutPO.setVisibility(View.VISIBLE);
                        progress_wheel_layout.setVisibility(View.GONE);
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                        return;
                    }
                }
                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Counter_Offer.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getPaymentUrl() {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionPaymentDocument";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("AuctionID", AuctionIDs);
        params.put("VendorID", vendorID);
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    PaymentDocumentUrl = response.getString("PaymentDocumentUrl");
                    layoutPaymentDocument.setVisibility(View.VISIBLE);
                    progress_wheel_layout.setVisibility(View.GONE);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Counter_Offer.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }


    public void getAuctionDetail(String auctionCode) {
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionOrderProcessDetail";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("AuctionCode", auctionCode);
        params.put("VendorID", vendorID);
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            JSONObject c = response.getJSONObject(TAG_DETAIL);
                            AuctionIDs = c.getString("AuctionID");
                            AuctionCode = c.getString("AuctionCode");
                            NegotiationName = c.getString("AuctionName");
                            PODischarge = c.getString("PortOfDischarge");
                            PaymentTerm = c.getString("PaymentTerm");
                            PartialDelivery = c.getString("PartialDelivery");
                            PreferedDate = c.getString("PreferredDate");
                            PreferedDate = getDateTimeByHome(PreferedDate);
                            TotalQuantity = c.getString("TotalQuantity");
                            DODelivery = c.getString("deliveryLastDate");
                            DODelivery = getDateTimeByHome(DODelivery);
                            SODelivery = c.getString("DeliveryState");
                            Currency = c.getString("CurrencyName");
                            Status = c.getString("Status");
                            StartDate = c.getString("StartDate");
                            StartDate = getDateTimeByHome(StartDate);
                            EndDate = c.getString("EndDate");
                            EndDate = getDateTimeByHome(EndDate);
                            MinOrder = c.getString("MinQuantity");
                            LocationOfdelivery = c.getString("DeliveryAddress");
                            PartialDeliveryAddress = c.getString("PartialDeliveryAddress");
                            InspectionAgencyID = c.getString("InspectionAgencyID");
                            AgencyName = c.getString("AgencyName");
                            AgencyPhone = c.getString("AgencyPhone");
                            AgencyEmail = c.getString("AgencyEmail");
                            AgencyAddress = c.getString("AgencyAddress");
                            CompanyName = c.getString("CompanyName");
                            CompanyPhone = c.getString("CompanyPhone");
                            CompanyEmail = c.getString("CompanyEmail");
                            CompanyAddress = c.getString("CompanyAddress");
                            Remarks = c.getString("Remarks");

                            setDataToTextView(AuctionCode, PODischarge, PaymentTerm, PartialDelivery, PreferedDate, TotalQuantity, DODelivery, NegotiationName, SODelivery,
                                    Currency, Status, StartDate, EndDate, MinOrder, LocationOfdelivery, PartialDeliveryAddress, CompanyName, Remarks);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    getAuctionItemList();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(STrado_Counter_Offer.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void setDataToTextView(String AuctionCode, String PODischarge, String paymentTerm, String partialDelivery, String preferedDate,
                                  String totalQuantity, String DODelivery, String negotiationName, String SODelivery, String currency, String status,
                                  String StartDate, String EndDate, String minOrder, String locationOfdelivery, String PartialDeliveryAddress,
                                  String InspectionAgency, String remarks) {
        txtNegotiationCode.setText(":  " + AuctionCode);
        txtPODischarge.setText(":  " + PODischarge);
        txtPaymentTerm.setText(":  " + paymentTerm);
        txtPartialDelivery.setText(":  " + partialDelivery);
        txtPreferedDate.setText(":  " + getDateFormat(preferedDate));
        txtTotalQuantity.setText(":  " + totalQuantity);

        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        DateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy");
        try {
            Date date = inputFormat.parse(DODelivery);
            String tempDate = outputFormat.format(date);
            txtDODelivery.setText(":  " + tempDate);
        } catch (Exception e) {
            e.printStackTrace();
        }

        txtNegotiationName.setText(":  " + negotiationName);
        txtSODelivery.setText(":  " + SODelivery);
        txtCurrency.setText(":  " + currency);
        txtStatus.setText(":  " + status);
        txtStartDate.setText(":  " + getDateFormat(StartDate));
        txtEnddate.setText(":  " + getDateFormat(EndDate));
        txtMinOrder.setText(":  " + minOrder);
        txtInspectionAgency.setText(":  " + InspectionAgency);
        txtRemarks.setText(":  " + remarks);

        String orderStatus = sharedPreferences.getString("orderStatus", "");
        if (orderStatus.equalsIgnoreCase("Complete")
                || orderStatus.equalsIgnoreCase("InspectionDocumentAccepted")
                || orderStatus.equalsIgnoreCase("PaymentDocumentAccepted")
                || orderStatus.equalsIgnoreCase("PaymentDocumentUpload")
                || orderStatus.equalsIgnoreCase("PoAccepted")) {
            txtLocationOfdelivery.setText(":  " + locationOfdelivery);
        } else {
            txtLocationOfdelivery.setText(":  " + PartialDeliveryAddress);
        }
    }

    public String getDateFormat(String dateValue) {
        String tempDate = "";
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

    public void getAuctionItemList() {
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionOrderProcessItemList";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("AuctionCode", AuctionCode);
        params.put("CustomerID", CustomerID);
        params.put("PONo", "");
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            int i = 0;
                            rateList.clear();
                            details = response.getJSONArray(TAG_DETAIL);
                            for (i = 0; i < details.length(); i++) {
                                JSONObject c = details.getJSONObject(i);
                                String AuctionAttributeName1 = c.getString("AuctionAttributeName1");
                                String AuctionAttributeName2 = c.getString("AuctionAttributeName2");
                                String AuctionAttributeValue1 = c.getString("AuctionAttributeValue1");
                                String AuctionAttributeValue2 = c.getString("AuctionAttributeValue2");
                                String AuctionCategoryName = c.getString("AuctionCategoryName");
                                String AuctionCode = c.getString("AuctionCode");
                                String AuctionDescription = c.getString("AuctionDescription");
                                String AuctionGroupName = c.getString("AuctionGroupName");
                                String AuctionID = c.getString("AuctionID");
                                String AuctionItemCode = c.getString("AuctionItemCode");
                                String AuctionTranID = c.getString("AuctionTranID");
                                String BuyerCounterOfferDate = c.getString("BuyerCounterOfferDate");
                                long BuyerCounterOfferDate_TimeStamp = getTimeStamps(BuyerCounterOfferDate);

                                String BuyerProcessOrderDate = c.getString("BuyerProcessOrderDate");
                                long BuyerProcessOrderDate_TimeStamp = getTimeStamps(BuyerProcessOrderDate);

                                String ServerTime = c.getString("ServerTime");
                                serverTimeStamps = getTimeStamps(ServerTime);

                                String CurrencyCode = c.getString("CurrencyCode");
                                String CurrencyName = c.getString("CurrencyName");
                                String CurrentDate = c.getString("CurrentDate");
                                String CustomerName = c.getString("CustomerName");
                                String IsClosed = c.getString("IsClosed");
                                String IsStarted = c.getString("IsStarted");
                                String MinQuantity = c.getString("MinQuantity");
                                String PackingSize = c.getString("PackingSize");
                                String PackingType = c.getString("PackingType");
                                String PaymentTerm = c.getString("PaymentTerm");
                                String Quantity = c.getString("Quantity");
                                String TimeRemaining = c.getString("TimeRemaining");
                                String Unit = c.getString("Unit");

                                Trado_RateListData rateMain = new Trado_RateListData();
                                rateMain.AuctionAttributeName1 = AuctionAttributeName1;
                                rateMain.AuctionAttributeName2 = AuctionAttributeName2;
                                rateMain.AuctionAttributeValue1 = AuctionAttributeValue1;
                                rateMain.AuctionAttributeValue2 = AuctionAttributeValue2;
                                rateMain.AuctionCategoryName = AuctionCategoryName;
                                rateMain.AuctionCode = AuctionCode;
                                rateMain.AuctionDescription = AuctionDescription;
                                rateMain.AuctionGroupName = AuctionGroupName;
                                rateMain.AuctionID = AuctionID;
                                rateMain.AuctionItemCode = AuctionItemCode;
                                rateMain.AuctionTranID = AuctionTranID;
                                rateMain.BuyerCounterOfferDate = BuyerCounterOfferDate;
                                rateMain.BuyerProcessOrderDate = BuyerProcessOrderDate;
                                rateMain.CurrencyCode = CurrencyCode;
                                rateMain.CurrencyName = CurrencyName;
                                rateMain.CurrentDate = CurrentDate;
                                rateMain.CustomerName = CustomerName;
                                rateMain.IsClosed = IsClosed;
                                rateMain.IsStarted = IsStarted;
                                rateMain.MinQuantity = MinQuantity;
                                rateMain.PackingSize = PackingSize;
                                rateMain.PackingType = PackingType;
                                rateMain.PaymentTerm = PaymentTerm;
                                rateMain.Quantity = Quantity;
                                rateMain.TimeRemaining = TimeRemaining;
                                rateMain.Unit = Unit;
                                rateMain.BuyerCounterOfferDate_TimeStamp = BuyerCounterOfferDate_TimeStamp;
                                rateMain.BuyerProcessOrderDate_TimeStamp = BuyerProcessOrderDate_TimeStamp;

                                JSONArray RateArray = c.getJSONArray("Rate");
                                for (int j = 0; j < RateArray.length(); j++) {
                                    JSONObject c1 = RateArray.getJSONObject(j);
                                    String VendorID = c1.getString("VendorID");
                                    if (VendorID.equalsIgnoreCase(vendorID)) {
                                        String AcceptanceStatus = c1.getString("AcceptanceStatus");
                                        String AccountName = c1.getString("AccountName");
                                        String AccountNo = c1.getString("AccountNo");
                                        String AuctionRateID = c1.getString("AuctionRateID");
                                        String BankName = c1.getString("BankName");
                                        String Branch = c1.getString("Branch");
                                        String BuyerDocumentReplyDate = c1.getString("BuyerDocumentReplyDate");
                                        String BuyerInspectionReplyDate = c1.getString("BuyerInspectionReplyDate");
                                        String BuyerReplyDate = c1.getString("BuyerReplyDate");
                                        String CounterRate = c1.getString("CounterRate");
                                        String CounterRemarks = c1.getString("CounterRemarks");
                                        String CounterStatus = c1.getString("CounterStatus");
                                        String EscrowAmount = c1.getString("EscrowAmount");
                                        String IFSCCode = c1.getString("IFSCCode");

                                        String InspectionReplyDate = c1.getString("InspectionReplyDate");
                                        InspectionReplyDate_TimeStamp = getTimeStamps(InspectionReplyDate);

                                        String LowestRate = c1.getString("LowestRate");
                                        String OrderQuantity = c1.getString("OrderQuantity");
                                        String OrderStatus = c1.getString("OrderStatus");
                                        String PONo = c1.getString("PONo");

                                        String POReplyDate = c1.getString("POReplyDate");
                                        long POReplyDate_TimeStamp = getTimeStamps(POReplyDate);

                                        String ParticipateQuantity = c1.getString("ParticipateQuantity");
                                        String PaymentCorrectionRemarks = c1.getString("PaymentCorrectionRemarks");
                                        String PaymentReplyDate = c1.getString("PaymentReplyDate");
                                        String Priority = c1.getString("Priority");
                                        String Rate = c1.getString("Rate");
                                        String Remarks = c1.getString("Remarks");

                                        String SellerCounterOfferDate = c1.getString("SellerCounterOfferDate");
                                        long SellerCounterOfferDate_TimeStamp = getTimeStamps(SellerCounterOfferDate);

                                        String SellerPOReplyDate = c1.getString("SellerPOReplyDate");
                                        SellerPOReplyDate_TimeStamp = getTimeStamps(SellerPOReplyDate);

                                        String SellerPaymentReplyDate = c1.getString("SellerPaymentReplyDate");
                                        SellerPaymentReplyDate_TimeStamp = getTimeStamps(SellerPaymentReplyDate);

                                        String SellerReplyDate = c1.getString("SellerReplyDate");
                                        SellerReplyDate_TimeStamp = getTimeStamps(SellerReplyDate);

                                        String SupplierName = c1.getString("SupplierName");
                                        String VendorShortName = c1.getString("VendorShortName");

                                        JSONArray inspectionArray = c1.getJSONArray("OrderDocumentDetail");
                                        if (inspectionArray.length() > 0) {
                                            inspectionList.clear();
                                            for (int k = 0; k < inspectionArray.length(); k++) {
                                                JSONObject c2 = inspectionArray.getJSONObject(k);
                                                String AuctionDocumentID = c2.getString("AuctionDocumentID");
                                                String AuctionSupplierID = c2.getString("AuctionSupplierID");
                                                String DocumentStatus = c2.getString("DocumentStatus");
                                                String DocumentUrl = c2.getString("DocumentUrl");
                                                String DocumentType = c2.getString("DocumentType");
                                                String FileExt = c2.getString("FileExt");
                                                String FileName = c2.getString("FileName");
                                                String FileType = c2.getString("FileType");
                                                String Remark = c2.getString("Remark");
                                                String orderStatus = sharedPreferences.getString("orderStatus", "");
                                                if (orderStatus.equalsIgnoreCase("PaymentDocumentAccepted") || orderStatus.equalsIgnoreCase("InspectionDocumentUpload")) {
                                                    if (DocumentType.equalsIgnoreCase("Inspection Document")) {
                                                        inspectionData = new STrado_InspectionData(AuctionDocumentID, AuctionSupplierID, DocumentStatus, DocumentUrl, DocumentType, FileExt,
                                                                FileName, FileType, Remark);
                                                        inspectionList.add(inspectionData);
                                                    }
                                                } else if (orderStatus.equalsIgnoreCase("InspectionDocumentAccepted") || orderStatus.equalsIgnoreCase("OtherDocumentUpload")) {
                                                    if (DocumentType.equalsIgnoreCase("Other Document")) {
                                                        inspectionData = new STrado_InspectionData(AuctionDocumentID, AuctionSupplierID, DocumentStatus, DocumentUrl, DocumentType, FileExt,
                                                                FileName, FileType, Remark);
                                                        inspectionList.add(inspectionData);
                                                    }
                                                }
                                            }
                                            if (inspectionList.size() > 0) {
                                                layoutInspectionDocumentHeader.setVisibility(View.VISIBLE);
                                            }
                                            setAdapterToInspection();
                                        }

                                        rateMain.AccountName = AccountName;
                                        rateMain.AccountNo = AccountNo;
                                        rateMain.AuctionRateID = AuctionRateID;
                                        rateMain.BankName = BankName;
                                        rateMain.Branch = Branch;
                                        rateMain.BuyerDocumentReplyDate = BuyerDocumentReplyDate;
                                        rateMain.BuyerInspectionReplyDate = BuyerInspectionReplyDate;
                                        rateMain.BuyerReplyDate = BuyerReplyDate;
                                        rateMain.CounterRate = CounterRate;
                                        rateMain.CounterRemarks = CounterRemarks;
                                        rateMain.CounterStatus = CounterStatus;
                                        rateMain.EscrowAmount = EscrowAmount;
                                        rateMain.IFSCCode = IFSCCode;
                                        rateMain.InspectionReplyDate = InspectionReplyDate;
                                        rateMain.LowestRate = LowestRate;
                                        rateMain.OrderQuantity = OrderQuantity;
                                        rateMain.OrderStatus = OrderStatus;
                                        rateMain.PONo = PONo;
                                        rateMain.POReplyDate = POReplyDate;
                                        rateMain.POReplyDate_TimeStamp = POReplyDate_TimeStamp;
                                        rateMain.ParticipateQuantity = ParticipateQuantity;
                                        rateMain.PaymentCorrectionRemarks = PaymentCorrectionRemarks;
                                        rateMain.PaymentReplyDate = PaymentReplyDate;
                                        rateMain.Priority = Priority;
                                        rateMain.Rate = Rate;
                                        rateMain.Remarks = Remarks;
                                        rateMain.SellerCounterOfferDate = SellerCounterOfferDate;
                                        rateMain.SellerPOReplyDate = SellerPOReplyDate;
                                        rateMain.SellerPaymentReplyDate = SellerPaymentReplyDate;
                                        rateMain.SellerReplyDate = SellerReplyDate;
                                        rateMain.SupplierName = SupplierName;
                                        rateMain.VendorID = VendorID;
                                        rateMain.VendorShortName = VendorShortName;
                                        rateMain.AcceptanceStatus = AcceptanceStatus;
                                        rateMain.SellerCounterOfferDate_TimeStamp = SellerCounterOfferDate_TimeStamp;
                                        rateMain.SellerPOReplyDate_TimeStamp = SellerPOReplyDate_TimeStamp;
                                        rateMain.SellerPaymentReplyDate_TimeStamp = SellerPaymentReplyDate_TimeStamp;
                                        rateMain.SellerReplyDate_TimeStamp = SellerReplyDate_TimeStamp;
                                    }
                                }
                                rateList.add(rateMain);
                            }

                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                                    return;
                                }
                            }


                            setDataToRecyclerView();
                            String orderStatus = sharedPreferences.getString("orderStatus", "");
                            // Start Counter On the basis of Order Status
                            if (orderStatus.equalsIgnoreCase("Draft")) {
                                if (SellerReplyDate_TimeStamp > serverTimeStamps) {
                                    layoutCountDownLeftTimer.setVisibility(View.VISIBLE);
                                    refreshTimeCounter(SellerReplyDate_TimeStamp - serverTimeStamps, "");
                                }
                            } else if (orderStatus.equalsIgnoreCase("PoSubmitted")) {
                                if (SellerReplyDate_TimeStamp > serverTimeStamps) {
                                    layoutCountDownLeftTimer.setVisibility(View.VISIBLE);
                                    refreshTimeCounter(SellerPOReplyDate_TimeStamp - serverTimeStamps, "");
                                }
                            } else if (orderStatus.equalsIgnoreCase("PaymentDocumentUpload")) {
                                if (SellerPaymentReplyDate_TimeStamp > serverTimeStamps) {
                                    layoutCountDownLeftTimer.setVisibility(View.VISIBLE);
                                    refreshTimeCounter(SellerPaymentReplyDate_TimeStamp - serverTimeStamps, "");
                                }
                            } else if (orderStatus.equalsIgnoreCase("PaymentDocumentAccepted")) {
                                if (InspectionReplyDate_TimeStamp > serverTimeStamps) {
                                    layoutCountDownLeftTimer.setVisibility(View.VISIBLE);
                                    layoutInspectionDocument.setVisibility(View.VISIBLE);
                                    if (inspectionList.size() > 0 && inspectionList.get(0).getDocumentType().equalsIgnoreCase("Inspection Document")) {
                                        layoutInspectionDocumentHeader.setVisibility(View.VISIBLE);
                                        btnCompleteSubmission.setVisibility(View.VISIBLE);
                                    } else {
                                        btnCompleteSubmission.setVisibility(View.GONE);
                                    }
                                    refreshTimeCounter(InspectionReplyDate_TimeStamp - serverTimeStamps, "");
                                }
                            } else if (orderStatus.equalsIgnoreCase("InspectionDocumentAccepted")) {
                                if (inspectionList.size() > 0 && inspectionList.get(0).getDocumentType().equalsIgnoreCase("Other Document")) {
                                    layoutInspectionDocumentHeader.setVisibility(View.VISIBLE);
                                    btnDeliveryCompleteSubmission.setVisibility(View.VISIBLE);
                                } else {
                                    btnDeliveryCompleteSubmission.setVisibility(View.GONE);
                                }
                            }

                            progress_wheel_layout.setVisibility(View.GONE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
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
                    if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(STrado_Counter_Offer.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setAdapterToInspection() {
        inspectionAdapter = new STrado_Inspection_Recycler(STrado_Counter_Offer.this, inspectionList);
        rvinspectionDocumentList.setAdapter(inspectionAdapter);
    }

    private void setDataToRecyclerView() {
        adapter = new STrado_RateItemList_Recycler(STrado_Counter_Offer.this, rateList);
        recyclerView.setAdapter(adapter);
    }

    public void refreshTimeCounter(long leftTime, String displaymsg) {
        if (leftTime > 0) {
            cv_countdownTimer.start(leftTime);
            cv_countdownTimer.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                @Override
                public void onEnd(CountdownView cv) {
                    txtTimeOutStatus.setText(": Reply Time Expired");
                    cv_countdownTimer.setVisibility(View.GONE);
                   /* Intent i = getIntent();
                    finish();
                    i.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(i);*/
                    back();
                }
            });
        } else {
            cv_countdownTimer.stop();
            cv_countdownTimer.allShowZero();
        }
    }

    public long getTimeStamps(String fullDate) {
        fullDate = fullDate.replace("T", " ");
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        df.setTimeZone(TimeZone.getTimeZone("UTC"));
        long timeStamp = 0L;
        try {
            Date date = df.parse(fullDate);
            df.setTimeZone(TimeZone.getDefault());
            String formattedDate = df.format(date);
            Date mDate1 = df.parse(formattedDate);
            timeStamp = mDate1.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return timeStamp;
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == btnAccept.getId()) {
            UpdateCounterOfferStatus("Accept");
        }
        if (v.getId() == btnReject.getId()) {
            UpdateCounterOfferStatus("Reject");
        }

        if (v.getId() == btnAcceptOrderProcess.getId()) {
            if (chkAcceptTerm.isChecked() && chkConfirmOrder.isChecked()) {
                UpdateOrderProcess("Accept");
            } else {
                Toast.makeText(STrado_Counter_Offer.this, "Please Accept confirm order.", Toast.LENGTH_LONG).show();
            }

        }
        if (v.getId() == btnViewPo.getId()) {
            if (!PODocumentUrl.equalsIgnoreCase("")) {
                Intent viewPoIntent = new Intent(Intent.ACTION_VIEW);
                viewPoIntent.setData(Uri.parse(PODocumentUrl));
                startActivity(Intent.createChooser(viewPoIntent, "Select Browser"));
            }

        }
        if (v.getId() == btnAcceptPo.getId()) {
            UpdateOrderProcess("POAccepted");
        }
        if (v.getId() == btnViewPaymentDocument.getId()) {
            if (!PaymentDocumentUrl.equalsIgnoreCase("")) {
                Intent viewPoIntent = new Intent(Intent.ACTION_VIEW);
                viewPoIntent.setData(Uri.parse(PaymentDocumentUrl));
                startActivity(Intent.createChooser(viewPoIntent, "Select Browser"));
            }
        }
        if (v.getId() == btnNext.getId()) {
            UpdateOrderProcess("PaymentDocumentAccepted");
        }
        if (v.getId() == txtInspectionAgency.getId()) {
            alertInspectAgency();
        }
        if (v.getId() == btnInspectionSelectFile.getId()) {
            selectFile();
        }
        if (v.getId() == btnCompleteSubmission.getId()) {
            UpdateOrderProcess("InspectionDocumentUpload");
        }

        if (v.getId() == btnInspectionSubmitFile.getId()) {
            if (filepath.equalsIgnoreCase("") || mimeTypes.equalsIgnoreCase("")) {
                Toast.makeText(getApplicationContext(), "Please select file", Toast.LENGTH_LONG).show();
            } else {
                fileUpload(SessionManager.TradoAPI + "UploadInspectionDocument", editRemark.getText().toString());
            }
        }
        if (v.getId() == btnDeliveryCompleteSubmission.getId()) {
            UpdateOrderProcess("OtherDocumentUpload");
        }
        if (v.getId() == btnDeliveryDocumentFile.getId()) {
            selectFile();
        }
        if (v.getId() == btnDeliverySubmitFile.getId()) {
            if (filepath.equalsIgnoreCase("") || mimeTypes.equalsIgnoreCase("")) {
                Toast.makeText(getApplicationContext(), "Please select file", Toast.LENGTH_LONG).show();
            } else {
                fileUpload(SessionManager.TradoAPI + "UploadOtherDocument", editDeliveryRemark.getText().toString());
            }
        }
    }

    private void UpdateOrderProcess(String value) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "UpdateAuctionStatus";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("AuctionID", AuctionIDs);
        params.put("VendorID", vendorID);
        params.put("Status", value);
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        progress_wheel_layout.setVisibility(View.GONE);
                        back();
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Counter_Offer.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void UpdateCounterOfferStatus(String status) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "UpdateCounterOfferStatus";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("AuctionID", AuctionIDs);
        params.put("VendorID", vendorID);
        params.put("Status", status);
        client.post(uploadWebsite, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt(TAG_SUCCESS);
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        progress_wheel_layout.setVisibility(View.GONE);
                        back();
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Counter_Offer.this.isFinishing() || STrado_Counter_Offer.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Counter_Offer.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);

    }

    public void back() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("caseNumber", 1);
        editor.commit();
        Intent intent = new Intent(STrado_Counter_Offer.this, STrado_Dashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    public void alertInspectAgency() {
        final Dialog dialog = new Dialog(this, R.style.MyDialogTheme);
        dialog.setContentView(R.layout.strado_alertinspectionagency);
        TextView txtAgencyName = (TextView) dialog.findViewById(R.id.txtAgencyName);
        TextView txtAgencyPhone = (TextView) dialog.findViewById(R.id.txtAgencyPhone);
        TextView txtAgencyEmail = (TextView) dialog.findViewById(R.id.txtAgencyEmail);
        TextView txtAgencyAddress = (TextView) dialog.findViewById(R.id.txtAgencyAddress);
        TextView Cancel = (TextView) dialog.findViewById(R.id.txtCancel);


        if (AgencyName.equalsIgnoreCase("")) {
            txtAgencyName.setText("Agency Name : " + CompanyName);
            txtAgencyPhone.setText("Agency Phone : " + CompanyPhone);
            txtAgencyEmail.setText("Agency Email : " + CompanyEmail);
            txtAgencyAddress.setText("Agency Address : " + CompanyAddress);
        } else {
            txtAgencyName.setText("Agency Name : " + AgencyName);
            txtAgencyPhone.setText("Agency Phone : " + AgencyPhone);
            txtAgencyEmail.setText("Agency Email : " + AgencyEmail);
            txtAgencyAddress.setText("Agency Address : " + AgencyAddress);
        }

        Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }


    private void fileUpload(String uploadUrl, String Remarks) {
        try {
            progress_wheel_layout.setVisibility(View.VISIBLE);

            // Generate a unique upload ID
            String uploadId = UUID.randomUUID().toString();

            // PendingIntent for notification click (optional)
            PendingIntent clickIntent = PendingIntent.getActivity(
                    this, 0, new Intent(this, YourActivity.class),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // UploadNotificationStatusConfig for each state
            UploadNotificationStatusConfig progressConfig = new UploadNotificationStatusConfig(
                    "Uploading",
                    "Upload in progress",
                    R.drawable.upload,
                    0,
                    null,
                    clickIntent,
                    null
            );

            UploadNotificationStatusConfig successConfig = new UploadNotificationStatusConfig(
                    "Upload Complete",
                    "File uploaded successfully",
                    R.drawable.upload,
                    0,
                    null,
                    clickIntent,
                    null
            );

            UploadNotificationStatusConfig errorConfig = new UploadNotificationStatusConfig(
                    "Upload Failed",
                    "Error occurred during upload",
                    R.drawable.upload,
                    0,
                    null,
                    clickIntent,
                    null
            );

            UploadNotificationStatusConfig cancelledConfig = new UploadNotificationStatusConfig(
                    "Upload Cancelled",
                    "The upload was cancelled",
                    R.drawable.upload,
                    0,
                    null,
                    clickIntent,
                    null
            );

            // Full notification config
            UploadNotificationConfig notificationConfig = new UploadNotificationConfig(
                    "UPLOAD_CHANNEL_ID", // Channel ID (required)
                    true,                // ringtone enabled
                    progressConfig,
                    successConfig,
                    errorConfig,
                    cancelledConfig
            );

            // Start the upload
            new MultipartUploadRequest(this, uploadUrl)
                    .addFileToUpload(filepath, "File") // "File" is the parameter name
                    .addParameter("Token", Token)
                    .addParameter("AuctionID", AuctionIDs)
                    .addParameter("VendorID", vendorID)
                    .addParameter("ContentType", mimeTypes)
                    .addParameter("CustomerID", CustomerID)
                    .addParameter("FileExt", fileExt)
                    .addParameter("FileName", fileName)
                    .addParameter("Remarks", Remarks)
                   // pass config here
                    .setMaxRetries(5)
                    .setBearerAuth(new UploadStatusDelegate() {
                        @Override
                        public void onProgress(Context context, UploadInfo uploadInfo) {
                            Log.d("Upload", "Progress: " + uploadInfo.getProgressPercent() + "%");
                        }

                        @Override
                        public void onError(Context context, UploadInfo uploadInfo, ServerResponse serverResponse, Exception exception) {
                            progress_wheel_layout.setVisibility(View.GONE);
                            Log.e("Upload", "Error: " + exception.getMessage());
                            Toast.makeText(context, "Upload failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onCompleted(Context context, UploadInfo uploadInfo, ServerResponse serverResponse) {
                            progress_wheel_layout.setVisibility(View.GONE);
                            Log.d("Upload", "Completed: " + serverResponse.getBodyString());
                            Toast.makeText(context, "Upload completed!", Toast.LENGTH_SHORT).show();

                            // Restart activity
                            Intent intent = getIntent();
                            finish();
                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                            startActivity(intent);

                            try {
                                JSONObject object = new JSONObject(serverResponse.getBodyString());
                                // Handle response if needed
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }

                        @Override
                        public void onCancelled(Context context, UploadInfo uploadInfo) {
                            progress_wheel_layout.setVisibility(View.GONE);
                            Toast.makeText(context, "Upload cancelled", Toast.LENGTH_SHORT).show();
                        }
                    }.toString())
                    .startUpload();

        } catch (Exception exc) {
            progress_wheel_layout.setVisibility(View.GONE);
            exc.printStackTrace();
            Toast.makeText(this, "Upload initialization failed: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case Utility.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    selectFile();
                } else {
                    Toast.makeText(getApplicationContext(), "Permission Denied...", Toast.LENGTH_LONG).show();
                }
                break;
        }
    }

    public void selectFile() {
        boolean result = Utility.checkPermission(STrado_Counter_Offer.this);
        if (result) {
            showChooser();
        }
    }

    private void showChooser() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(
                target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE);
        } catch (ActivityNotFoundException e) {
            // The reason for the existence of aFileChooser
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    if (data != null) {
                        final Uri uri = data.getData();
                        Log.i(TAG, "Uri = " + uri.toString());
                        try {
                            filepath = FileUtils.getPath(this, uri);
                            mimeTypes = FileUtils.getMimeType(this, uri);
                            fileExt = FileUtils.getExtension(filepath);
                            fileName = filepath.substring(filepath.lastIndexOf("/") + 1, filepath.lastIndexOf("."));
                            txtDeliveryDocFileName.setText(fileName);
                            txtInspectionSelectedFileName.setText(fileName);
                            if (mimeTypes == null) {
                                Toast.makeText(getApplicationContext(), "File is not Valid...", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e("FileSelector", "File select error", e);
                        }
                    }
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}