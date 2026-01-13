package com.tradologie.supplier.activity;

import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.STrado_InvoiceProofDeliveryRecycler;
import com.tradologie.supplier.adapter.STrado_InvoiceTranListRecycler;
import com.tradologie.supplier.database.STradoDB;

import com.tradologie.supplier.localstorage.FileUtils;
import com.tradologie.supplier.other.DeleteProofDocument;
import com.tradologie.supplier.other.SimpleDividerItemDecoration;
import com.tradologie.supplier.other.TradoDispatchQty;
import com.tradologie.supplier.other.Trado_AuctionOrderNoData;
import com.tradologie.supplier.other.Trado_InvoiceTranData;
import com.tradologie.supplier.other.Trado_ProofDeliveryData;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.SessionManager;
import com.tradologie.supplier.utils.Utility;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.data.UploadNotificationConfig;
import net.gotev.uploadservice.data.UploadNotificationStatusConfig;
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class STrado_InvoiceBillingDispatch extends AppCompatActivity implements View.OnClickListener, DatePickerDialog.OnDateSetListener {

    private static final String TAG = "FileChooser";
    private static final int REQUEST_CODE = 8888;
    String filepath = "";
    String mimeTypes = "";
    String fileExt = "";
    String fileName = "";

    SharedPreferences sharedPreferences;
    Toolbar mActionBar;
    TextView toolBarTitle;
    STradoDB stradoDB;
    String vendorID;
    String Token;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    JSONArray details;
    private RecyclerView rvInvoiceTran;
    private RecyclerView rvViewUploadFile;
    private TextView noDataText;
    LinearLayout progress_wheel_layout;

    Trado_AuctionOrderNoData trado_auctionOrderNoData;
    Trado_AuctionOrderNoData headerTrado_auctionOrderNoData;
    ArrayList<Trado_AuctionOrderNoData> spr_OrderNoList;
    Spinner spr_OrderNo;

    Trado_InvoiceTranData invoiceTranData;
    ArrayList<Trado_InvoiceTranData> invoiceTranList;
    STrado_InvoiceTranListRecycler adapter;
    String editAuctionInvoiceIDs = "";
    String addAuctionInvoiceIDs = "";

    Trado_ProofDeliveryData proofDeliveryData;
    ArrayList<Trado_ProofDeliveryData> proofDeliveryList;
    STrado_InvoiceProofDeliveryRecycler proofDeliveryAdapter;
    String SupplierStatus = "";

    EditText editInvoiceNumber;
    EditText editTareWeight;
    EditText editGrossWeight;
    EditText editNetWeight;
    EditText editTruckNo;
    EditText editTax1;
    EditText editTax2;
    EditText editTax3;
    EditText editTaxAmt1;
    EditText editTaxAmt2;
    EditText editTaxAmt3;
    TextView txtInvoiceDate;
    Button btn_SelectDoc;
    Button btn_UploadDocument;
    Button btn_Save;
    Button btn_AddNew;
    Button btn_CompleteSubmission;
    LinearLayout layoutheaderTran;
    View viewhrLine;

    String orderIDs = "";
    SwipeRefreshLayout mSwipeRefreshLayout;
    private String AuctionIDs;

//    public STrado_InvoiceBillingDispatch(String auctionIDs) {
//        AuctionIDs = auctionIDs;
//    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        setContentView(R.layout.strado_invoice_billing_dispatch);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));
        if (getIntent() != null && getIntent().hasExtra("AuctionIDs")) {
            AuctionIDs = getIntent().getStringExtra("AuctionIDs");
        }

        /*Setting Ids*/
        editInvoiceNumber = findViewById(R.id.editInvoiceNumber);
        editTareWeight = findViewById(R.id.editTareWeight);
        editGrossWeight = findViewById(R.id.editGrossWeight);
        editNetWeight = findViewById(R.id.editNetWeight);
        editTruckNo = findViewById(R.id.editTruckNo);
        editTax1 = findViewById(R.id.editTax1);
        editTax2 = findViewById(R.id.editTax2);
        editTax3 = findViewById(R.id.editTax3);
        editTaxAmt1 = findViewById(R.id.editTaxAmt1);
        editTaxAmt2 = findViewById(R.id.editTaxAmt2);
        editTaxAmt3 = findViewById(R.id.editTaxAmt3);

        txtInvoiceDate = findViewById(R.id.txtInvoiceDate);
        btn_SelectDoc = findViewById(R.id.btn_SelectDoc);
        btn_UploadDocument = findViewById(R.id.btn_UploadDocument);
        btn_Save = findViewById(R.id.btn_Save);
        btn_AddNew = findViewById(R.id.btn_AddNew);
        btn_CompleteSubmission = findViewById(R.id.btn_CompleteSubmission);
        layoutheaderTran = findViewById(R.id.layoutheaderTran);
        viewhrLine = findViewById(R.id.viewHrLine);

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
        View im1 = mActionBar.findViewById(R.id.action_logo);
        im1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("caseNumber", Integer.valueOf(getResources().getString(R.string.defaultcasevalue)));
                editor.commit();
                Intent intent1 = new Intent(STrado_InvoiceBillingDispatch.this, STrado_Dashboard.class);
                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent1);
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.titleBillingDispatch));
        Utils.setFonts(STrado_InvoiceBillingDispatch.this, toolBarTitle);

        stradoDB = new STradoDB(this);
        vendorID = stradoDB.getVenderID();
        Token = stradoDB.getToken();
        progress_wheel_layout = (LinearLayout) findViewById(R.id.progress_wheel_layout);
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);
        spr_OrderNo = (Spinner) findViewById(R.id.spr_OrderNo);

        rvInvoiceTran = (RecyclerView) findViewById(R.id.rvInvoiceTran);
        rvInvoiceTran.addItemDecoration(new SimpleDividerItemDecoration(this));
        LinearLayoutManager llm = new LinearLayoutManager(this);
        rvInvoiceTran.setLayoutManager(llm);
       // rvInvoiceTran.setHasFixedSize(true);

        rvViewUploadFile = (RecyclerView) findViewById(R.id.rvUploadFile);
        rvViewUploadFile.addItemDecoration(new SimpleDividerItemDecoration(this));
        LinearLayoutManager llm2 = new LinearLayoutManager(this);
        rvViewUploadFile.setLayoutManager(llm2);
       // rvViewUploadFile.setHasFixedSize(true);

        btn_AddNew.setOnClickListener(this);
        btn_CompleteSubmission.setOnClickListener(this);
        btn_Save.setOnClickListener(this);
        btn_SelectDoc.setOnClickListener(this);
        btn_UploadDocument.setOnClickListener(this);
        txtInvoiceDate.setOnClickListener(this);

        spr_OrderNoList = new ArrayList<>();
        invoiceTranList = new ArrayList<>();
        proofDeliveryList = new ArrayList<>();

        editAuctionInvoiceIDs = sharedPreferences.getString("AuctionInvoiceID", "");
        final String comingMode = sharedPreferences.getString("mode", "");
        if (comingMode.equalsIgnoreCase("edit")) {
            getInvoiceDetails(editAuctionInvoiceIDs);
        } else {
            getAuctionOrderNumber();
        }

        mSwipeRefreshLayout = (SwipeRefreshLayout) findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                if (comingMode.equalsIgnoreCase("edit")) {
                    getInvoiceDetails(editAuctionInvoiceIDs);
                } else {
                    getAuctionOrderNumber();
                }
            }
        });
    }


    private void getAuctionOrderNumber() {
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionOrderNoList";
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
                        if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                            return;
                        }
                    }
                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            spr_OrderNoList.clear();
                            headerTrado_auctionOrderNoData = new Trado_AuctionOrderNoData("0", "---Select---");
                            details = response.getJSONArray(TAG_DETAIL);
                            for (int i = 0; i < details.length(); i++) {
                                JSONObject obj1 = details.getJSONObject(i);
                                String OrderIDs = obj1.getString("OrderID");
                                String OrderNos = obj1.getString("OrderNo");

                                trado_auctionOrderNoData = new Trado_AuctionOrderNoData(OrderIDs, OrderNos);
                                spr_OrderNoList.add(trado_auctionOrderNoData);
                            }
                            spr_OrderNoList.add(0, headerTrado_auctionOrderNoData);
                            setSpinnerOrderNo();
                            progress_wheel_layout.setVisibility(View.GONE);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                        Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.errorissue), Toast.LENGTH_LONG).show();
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
                    if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void setSpinnerOrderNo() {
        ArrayAdapter<Trado_AuctionOrderNoData> adapter = new ArrayAdapter<Trado_AuctionOrderNoData>(STrado_InvoiceBillingDispatch.this, R.layout.strado_spinnerrow, spr_OrderNoList) {
            @Override
            public boolean isEnabled(int position) {
                if (position == 0) {
                    return false;
                } else {
                    return true;
                }
            }

            @Override
            public View getDropDownView(int position, View convertView,
                                        ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);

                } else {
                    tv.setTextColor(Color.BLACK);

                }
                return view;
            }
        };

        spr_OrderNo.setAdapter(adapter);
        spr_OrderNo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Trado_AuctionOrderNoData orderDetails = (Trado_AuctionOrderNoData) parent.getItemAtPosition(position);
                if (position > 0) {
                    String comingMode = sharedPreferences.getString("mode", "");
                    if (!comingMode.equalsIgnoreCase("edit")) {
                        getAuctionInvoiceTranList(orderDetails.getOrderID());
                    }
                    orderIDs = orderDetails.getOrderID();
                } else {
                    orderIDs = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getAuctionInvoiceTranList(String orderID) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionInvoiceTranList";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        requestParams.put("Token", Token);
        requestParams.put("VendorID", vendorID);
        requestParams.put("OrderID", orderID);

        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            invoiceTranList.clear();
                            details = response.getJSONArray(TAG_DETAIL);
                            for (int i = 0; i < details.length(); i++) {
                                JSONObject c = details.getJSONObject(i);
                                addAuctionInvoiceIDs = c.getString("AuctionInvoiceID");
                                String AuctionInvoiceTranID = c.getString("AuctionInvoiceTranID");
                                String CategoryID = c.getString("CategoryID");
                                String CategoryName = c.getString("CategoryName");
                                String Rate = c.getString("Rate");
                                String OrderQuantity = c.getString("OrderQuantity");
                                String BalanceQuantity = c.getString("BalanceQuantity");
                                String DispatchQuantity = c.getString("DispatchQuantity");
                                if (DispatchQuantity.equalsIgnoreCase("0.0")) {
                                    DispatchQuantity = "";
                                }
                                String BuyerRecievedQuantity = c.getString("BuyerRecievedQuantity");
                                Double ValueCounts = c.getDouble("ValueCount");
                                String ValueCount = BigDecimal.valueOf(ValueCounts).toPlainString();
                                String TranBuyerStatus = c.getString("TranBuyerStatus");

                                invoiceTranData = new Trado_InvoiceTranData(AuctionInvoiceTranID, CategoryID, CategoryName, Rate,
                                        OrderQuantity, BalanceQuantity, DispatchQuantity, BuyerRecievedQuantity, ValueCount, TranBuyerStatus);
                                invoiceTranList.add(invoiceTranData);
                            }
                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                                    return;
                                }
                            }

                            setAdapterToList();
                            progress_wheel_layout.setVisibility(View.GONE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                        Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.errorissue), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setAdapterToList() {
        if (invoiceTranList.size() > 0) {
            rvInvoiceTran.setVisibility(View.VISIBLE);
            layoutheaderTran.setVisibility(View.VISIBLE);
            adapter = new STrado_InvoiceTranListRecycler(STrado_InvoiceBillingDispatch.this, invoiceTranList, SupplierStatus, new TradoDispatchQty() {
                @Override
                public void dispatchQty(int pos, String qty) {
                    Trado_InvoiceTranData details = invoiceTranList.get(pos);
                    sendDispatchQty(details.getAuctionInvoiceTranID(), qty);
                }
            });
            rvInvoiceTran.setAdapter(adapter);
        } else {
            rvInvoiceTran.setVisibility(View.GONE);
            layoutheaderTran.setVisibility(View.GONE);
        }
    }

    private void sendDispatchQty(String auctionInvoiceTranID, String qty) {
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "UpdateAuctionDispatchQty";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);

        requestParams.put("Token", Token);
        requestParams.put("VendorID", vendorID);
        requestParams.put("AuctionInvoiceTranID", auctionInvoiceTranID);
        requestParams.put("DispatchQty", qty);

        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {

                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                        return;
                    }
                }

                Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void getProofDeliveryDocument() {
        String uploadWebsite = SessionManager.TradoAPI + "InvoiceDocList";
        RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("AuctionInvoiceID", addAuctionInvoiceIDs);
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    proofDeliveryList.clear();
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            details = response.getJSONArray(TAG_DETAIL);
                            for (int i = 0; i < details.length(); i++) {
                                JSONObject c = details.getJSONObject(i);
                                String AuctionInvoiceDocID = c.getString("AuctionInvoiceDocID");
                                String FileName = c.getString("FileName");
                                String DocUrl = c.getString("DocUrl");
                                proofDeliveryData = new Trado_ProofDeliveryData(AuctionInvoiceDocID, FileName, DocUrl);
                                proofDeliveryList.add(proofDeliveryData);
                            }
                            progress_wheel_layout.setVisibility(View.GONE);
                            setAdapterToProofDeliveryDocument();

                        } catch (Exception e) {

                        }
                    } else {
                        setAdapterToProofDeliveryDocument();
                        progress_wheel_layout.setVisibility(View.GONE);
                    }
                } catch (Exception e) {

                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setAdapterToProofDeliveryDocument() {
        if (proofDeliveryList.size() > 0) {
            rvViewUploadFile.setVisibility(View.VISIBLE);
            proofDeliveryAdapter = new STrado_InvoiceProofDeliveryRecycler(STrado_InvoiceBillingDispatch.this, proofDeliveryList, SupplierStatus, new DeleteProofDocument() {
                @Override
                public void delete(int pos) {
                    Trado_ProofDeliveryData data = proofDeliveryList.get(pos);
                    alertDialogDelete(data.getAuctionInvoiceDocID());
                }
            });
            rvViewUploadFile.setAdapter(proofDeliveryAdapter);
        } else {
            rvViewUploadFile.setVisibility(View.GONE);
        }
    }

    private void deleteProofImage(String auctionInvoiceDocID) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        String uploadWebsite = SessionManager.TradoAPI + "AuctionInvoiceDocDeletet";
        RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("AuctionInvoiceDocID", auctionInvoiceDocID);
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        getProofDeliveryDocument();
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                    }
                } catch (Exception e) {

                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void alertDialogDelete(final String auctionInvoiceDocID) {
        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(STrado_InvoiceBillingDispatch.this);
        alertDialog.setTitle(getResources().getString(R.string.main_deleteText));
        alertDialog.setMessage(getResources().getString(R.string.main_deleteconfirmation));
        alertDialog.setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        alertDialog.setPositiveButton(getResources().getString(R.string.main_yes), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface arg0, int arg1) {
                deleteProofImage(auctionInvoiceDocID);

            }
        });
        AlertDialog dialog = alertDialog.create();
        dialog.show();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == btn_SelectDoc.getId()) {
            selectFile();
        }
        if (v.getId() == btn_UploadDocument.getId()) {
            if (filepath.equalsIgnoreCase("") || mimeTypes.equalsIgnoreCase("")) {
                Toast.makeText(getApplicationContext(), "Please select file", Toast.LENGTH_LONG).show();
            } else if (addAuctionInvoiceIDs.equalsIgnoreCase("")) {
                Toast.makeText(STrado_InvoiceBillingDispatch.this, "Choose Order Number First", Toast.LENGTH_LONG).show();
            } else {
                btn_UploadDocument.setEnabled(false);
                fileUpload();
            }
        }
        if (v.getId() == btn_Save.getId()) {
            submitData("");
        }
        if (v.getId() == btn_AddNew.getId()) {
            Intent intent = getIntent();
            finish();
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(intent);
        }

        if (v.getId() == btn_CompleteSubmission.getId()) {
            submitData(orderIDs);
        }

        if (v.getId() == txtInvoiceDate.getId()) {
            showStartDate();
        }
    }

    private void fileUpload() {

    }

    private void submitData(String orderID) {
        if (orderIDs.equalsIgnoreCase("")) {
            Toast.makeText(STrado_InvoiceBillingDispatch.this, "Choose Order Number First", Toast.LENGTH_LONG).show();
        } else if (!validate()) {
            return;
        } else {
            for (Trado_InvoiceTranData items : invoiceTranList) {
                String dispatchQty = items.getDispatchQuantity();
                if (dispatchQty.equalsIgnoreCase("") || dispatchQty.equalsIgnoreCase("0.0") || dispatchQty.equalsIgnoreCase("0")) {
                    Toast.makeText(STrado_InvoiceBillingDispatch.this, "Dispatch Quantity can not be left Blank or Zero", Toast.LENGTH_LONG).show();
                    return;
                }
            }
            alertCompleteSubmission(orderID);
        }
    }

    public void CompleteSubmit(String orderID) {
        String invoiceNumber = editInvoiceNumber.getText().toString();
        String truckNumber = editTruckNo.getText().toString();
        String grossWeight = editGrossWeight.getText().toString();
        String tareWeight = editTareWeight.getText().toString();
        String netWeight = editNetWeight.getText().toString();
        String invoiceDate = txtInvoiceDate.getText().toString();

        String Tax1 = editTax1.getText().toString();
        String Tax2 = editTax2.getText().toString();
        String Tax3 = editTax3.getText().toString();
        String TaxAmt1 = editTaxAmt1.getText().toString();
        String TaxAmt2 = editTaxAmt2.getText().toString();
        String TaxAmt3 = editTaxAmt3.getText().toString();

        if (TaxAmt1.isEmpty()) {
            TaxAmt1 = "0";
        }
        if (TaxAmt2.isEmpty()) {
            TaxAmt2 = "0";
        }
        if (TaxAmt3.isEmpty()) {
            TaxAmt3 = "0";
        }
        submitDocument(invoiceNumber, invoiceDate, truckNumber, grossWeight, tareWeight, netWeight, Tax1, TaxAmt1, Tax2, TaxAmt2, Tax3, TaxAmt3, orderID);
    }

    private boolean validate() {
        boolean result = true;
        String invoiceNumber = editInvoiceNumber.getText().toString();
        String truckNumber = editTruckNo.getText().toString();
        String grossWeight = editGrossWeight.getText().toString();
        String tareWeight = editTareWeight.getText().toString();
        String netWeight = editNetWeight.getText().toString();
        String invoiceDate = txtInvoiceDate.getText().toString();

        if (invoiceNumber.isEmpty()) {
            editInvoiceNumber.setError("Field is Required");
            editInvoiceNumber.requestFocus();
            result = false;
        } else if (truckNumber.isEmpty()) {
            editTruckNo.setError("Field is Required");
            editTruckNo.requestFocus();
            result = false;
        } else if (grossWeight.isEmpty()) {
            editGrossWeight.setError("Field is Required");
            editGrossWeight.requestFocus();
            result = false;
        } else if (tareWeight.isEmpty()) {
            editTareWeight.setError("Field is Required");
            result = false;
        } else if (netWeight.isEmpty()) {
            editNetWeight.setError("Field is Required");
            editNetWeight.requestFocus();
            result = false;
        } else if (invoiceDate.isEmpty()) {
            Toast.makeText(STrado_InvoiceBillingDispatch.this, "Date can not be left Blank", Toast.LENGTH_LONG).show();
            result = false;
        }


        return result;
    }

    private void submitDocument(String invoiceNumber, String invoiceDate, String truckNumber, String grossWeight, String tareWeight, String netWeight,
                                String tax1, String taxAmt1, String tax2, String taxAmt2, String tax3, String taxAmt3, String orderID) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        String uploadWebsite = SessionManager.TradoAPI + "FinalSubmitStatus";
        RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("OrderID", orderID);
        requestParams.put("VendorID", vendorID);
        requestParams.put("AuctionInvoiceID", addAuctionInvoiceIDs);
        requestParams.put("InvoiceNo", invoiceNumber);
        requestParams.put("InvoiceDate", invoiceDate);
        requestParams.put("Description", "");
        requestParams.put("TruckNo", truckNumber);
        requestParams.put("GrossWeight", grossWeight);
        requestParams.put("TareWeight", tareWeight);
        requestParams.put("NetWeight", netWeight);
        requestParams.put("TaxName1", tax1);
        requestParams.put("TaxValue1", taxAmt1);
        requestParams.put("TaxName2", tax2);
        requestParams.put("TaxValue2", taxAmt2);
        requestParams.put("TaxName3", tax3);
        requestParams.put("TaxValue3", taxAmt3);

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        progress_wheel_layout.setVisibility(View.GONE);
                        back();
                    }
                } catch (Exception e) {

                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getInvoiceDetails(String AuctionInvoiceIDs) {
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "AuctionInvoiceDetail";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        requestParams.put("Token", Token);
        requestParams.put("AuctionInvoiceID", AuctionInvoiceIDs);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                            return;
                        }
                    }

                    invoiceTranList.clear();
                    proofDeliveryList.clear();
                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            JSONObject c = response.getJSONObject(TAG_DETAIL);
                            String AuctionInvoiceID = c.getString("AuctionInvoiceID");
                            String OrderID = c.getString("OrderID");
                            String BuyerStatus = c.getString("BuyerStatus");
                            SupplierStatus = c.getString("SupplierStatus");
                            String AuctionInvoiceNo = c.getString("AuctionInvoiceNo");
                            String OrderNo = c.getString("OrderNo");
                            String Invoicedate = c.getString("Invoicedate");
                            String InvoiceStatus = c.getString("InvoiceStatus");
                            String TruckNo = c.getString("TruckNo");
                            String GrossWeight = c.getString("GrossWeight");
                            String ReceivedWeight = c.getString("ReceivedWeight");
                            String TareWeight = c.getString("TareWeight");
                            String NetWeight = c.getString("NetWeight");
                            String Tax1 = c.getString("Tax1");
                            String TaxValue1 = c.getString("TaxValue1");
                            String Tax2 = c.getString("Tax2");
                            String TaxValue2 = c.getString("TaxValue2");
                            String Tax3 = c.getString("Tax3");
                            String TaxValue3 = c.getString("TaxValue3");

                            spr_OrderNoList.clear();
                            headerTrado_auctionOrderNoData = new Trado_AuctionOrderNoData("0", "---Select---");
                            trado_auctionOrderNoData = new Trado_AuctionOrderNoData(OrderID, OrderNo);
                            spr_OrderNoList.add(trado_auctionOrderNoData);
                            spr_OrderNoList.add(0, headerTrado_auctionOrderNoData);
                            setSpinnerOrderNo();

                            setDataToEditText(AuctionInvoiceNo, TruckNo, GrossWeight, TareWeight, NetWeight, Invoicedate, Tax1, Tax2, Tax3, TaxValue1, TaxValue2, TaxValue3);

                            JSONArray invoiceTran = c.getJSONArray("AuctionInvoiceTran");
                            for (int i = 0; i < invoiceTran.length(); i++) {
                                JSONObject c1 = invoiceTran.getJSONObject(i);
                                String AuctionInvoiceTranID = c1.getString("AuctionInvoiceTranID");
                                String CategoryID = c1.getString("CategoryID");
                                String CategoryName = c1.getString("CategoryName");
                                String Rate = c1.getString("Rate");
                                String OrderQuantity = c1.getString("OrderQuantity");
                                String BalanceQuantity = c1.getString("BalanceQuantity");
                                String DispatchQuantity = c1.getString("DispatchQuantity");
                                String BuyerRecievedQuantity = c1.getString("BuyerRecievedQuantity");
                                Double ValueCounts = c1.getDouble("ValueCount");
                                String ValueCount = BigDecimal.valueOf(ValueCounts).toPlainString();

                                String TranBuyerStatus = c1.getString("TranBuyerStatus");
                                invoiceTranData = new Trado_InvoiceTranData(AuctionInvoiceTranID, CategoryID, CategoryName, Rate,
                                        OrderQuantity, BalanceQuantity, DispatchQuantity, BuyerRecievedQuantity, ValueCount, TranBuyerStatus);
                                invoiceTranList.add(invoiceTranData);
                            }

                            JSONArray InvoiceDocList = c.getJSONArray("AuctionInvoiceDocList");
                            for (int i = 0; i < InvoiceDocList.length(); i++) {
                                JSONObject obj1 = InvoiceDocList.getJSONObject(i);
                                String AuctionInvoiceDocID = obj1.getString("AuctionInvoiceDocID");
                                String FileName = obj1.getString("FileName");
                                String DocUrl = obj1.getString("DocUrl");
                                proofDeliveryData = new Trado_ProofDeliveryData(AuctionInvoiceDocID, FileName, DocUrl);
                                proofDeliveryList.add(proofDeliveryData);
                            }

                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                                    return;
                                }
                            }

                            setAdapterToList();
                            setAdapterToProofDeliveryDocument();
                            setSelectionOrderNo(OrderID, SupplierStatus);
                            progress_wheel_layout.setVisibility(View.GONE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                        Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.errorissue), Toast.LENGTH_LONG).show();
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
                    if (STrado_InvoiceBillingDispatch.this.isFinishing() || STrado_InvoiceBillingDispatch.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(STrado_InvoiceBillingDispatch.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setDataToEditText(String auctionInvoiceNo, String truckNo, String grossWeight, String tareWeight, String netWeight, String invoicedate,
                                   String tax1, String tax2, String tax3, String taxValue1, String taxValue2, String taxValue3) {

        editInvoiceNumber.setText(auctionInvoiceNo);
        editTruckNo.setText(truckNo);
        editGrossWeight.setText(grossWeight);
        editTareWeight.setText(tareWeight);
        editNetWeight.setText(netWeight);
        txtInvoiceDate.setText(getFormatedDate(invoicedate));
        editTax1.setText(tax1);
        editTax2.setText(tax2);
        editTax3.setText(tax3);
        editTaxAmt1.setText(taxValue1);
        editTaxAmt2.setText(taxValue2);
        editTaxAmt3.setText(taxValue3);
        if (SupplierStatus.equalsIgnoreCase("Submit")) {
            editInvoiceNumber.setEnabled(false);
            editTruckNo.setEnabled(false);
            editGrossWeight.setEnabled(false);
            editTareWeight.setEnabled(false);
            editNetWeight.setEnabled(false);
            txtInvoiceDate.setEnabled(false);
            editTax1.setEnabled(false);
            editTax2.setEnabled(false);
            editTax3.setEnabled(false);
            editTaxAmt1.setEnabled(false);
            editTaxAmt2.setEnabled(false);
            editTaxAmt3.setEnabled(false);

            btn_AddNew.setVisibility(View.GONE);
            btn_UploadDocument.setVisibility(View.GONE);
            btn_SelectDoc.setVisibility(View.GONE);
            btn_Save.setVisibility(View.GONE);
            btn_CompleteSubmission.setVisibility(View.GONE);
            viewhrLine.setVisibility(View.GONE);
        }
    }

    public String getFormatedDate(String getDateValue) {
        String outputDate = null;
        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        DateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy");
        try {
            Date date = inputFormat.parse(getDateValue);
            outputDate = outputFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return outputDate;
    }

    private void showStartDate() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance(
                STrado_InvoiceBillingDispatch.this,
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH));

        dpd.setAccentColor(Color.parseColor("#FF9800"));
        dpd.vibrate(true);
        dpd.setScrollOrientation(DatePickerDialog.ScrollOrientation.HORIZONTAL);
        dpd.setVersion(DatePickerDialog.Version.VERSION_1);
        dpd.showNow(getSupportFragmentManager(), "Datepickerdialog");
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        Calendar now = Calendar.getInstance();
        now.set(Calendar.YEAR, year);
        now.set(Calendar.MONTH, monthOfYear);//0- january ..4-May
        now.set(Calendar.DATE, Integer.valueOf(dayOfMonth));

        String date = year + "/" + (++monthOfYear) + "/" + dayOfMonth;
        DateFormat inputFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.ENGLISH);
        DateFormat outputFormat = new SimpleDateFormat("MM/dd/yyyy");

        try {
            Date dates = inputFormat.parse(date);
            String FullDates = outputFormat.format(dates);
            txtInvoiceDate.setText(FullDates);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setSelectionOrderNo(String orderID, String SupplierStatus) {
        int index2 = getOrderNOIndex(orderID);
        if (index2 > 0) {
            spr_OrderNo.setSelection(index2);
        }
        if (SupplierStatus.equalsIgnoreCase("Submit")) {
            spr_OrderNo.setEnabled(false);
        }
    }

    public int getOrderNOIndex(String id) {
        for (Trado_AuctionOrderNoData _item : spr_OrderNoList) {
            if (_item.getOrderID().equals(id))
                return spr_OrderNoList.indexOf(_item);
        }
        return -1;
    }

    private void alertCompleteSubmission(final String orderID) {
        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(STrado_InvoiceBillingDispatch.this);
        alertDialog.setTitle(getResources().getString(R.string.main_submit));
        alertDialog.setMessage(getResources().getString(R.string.main_completesubmittion));
        alertDialog.setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {

            }
        });
        alertDialog.setPositiveButton(getResources().getString(R.string.main_yes), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface arg0, int arg1) {
                CompleteSubmit(orderID);
            }
        });
        AlertDialog dialog = alertDialog.create();
        dialog.show();
    }

    public void selectFile() {
        boolean result = Utility.checkPermission(STrado_InvoiceBillingDispatch.this);
        if (result) {
            showChooser();
        }
    }

    private void showChooser() {
        Intent target = FileUtils.createGetContentIntent();
        Intent intent = Intent.createChooser(target, getString(R.string.chooser_title));
        try {
            startActivityForResult(intent, REQUEST_CODE);
        } catch (ActivityNotFoundException e) {
            // The reason for the existence of aFileChooser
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
                            if (mimeTypes == null) {
                                mimeTypes = "";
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
            var notificationConfig = getUploadNotificationConfig(clickIntent);

            // Start the upload
            String CustomerID = "";
            new MultipartUploadRequest(this, uploadUrl)
                    .addFileToUpload(filepath, "File") // "File" is the parameter name
                    .addParameter("Token", Token)
                    .addParameter("AuctionID", AuctionIDs)
                    .addParameter("VendorID", vendorID)
                    .addParameter("ContentType", mimeTypes)
                    .addParameter("CustomerID", String.valueOf(CustomerID))
                    .addParameter("FileExt", fileExt)
                    .addParameter("FileName", fileName)
                    .addParameter("Remarks", Remarks)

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

    @NonNull
    private static UploadNotificationConfig getUploadNotificationConfig(PendingIntent clickIntent) {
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
        return notificationConfig;
    }

    public void back() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("caseNumber", 3);
        editor.commit();
        Intent intent = new Intent(STrado_InvoiceBillingDispatch.this, STrado_Dashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}
