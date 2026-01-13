package com.tradologie.supplier.activity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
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



import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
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
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;




public class STrado_Payment extends AppCompatActivity implements View.OnClickListener, DatePickerDialog.OnDateSetListener {

    LinearLayout progress_wheel_layout;
    LinearLayout layoutOnline;
    LinearLayout suLayoutOnline;
    LinearLayout laoutRootOffline;
    LinearLayout sublayoutRootOffline;
    TextView negotiationCode;
    TextView negotiationName;
    TextView rootTotalAmt;
    TextView rootCurrencyOnline;
    TextView rootTotalAmtOffline;
    TextView rootCurrencyOffline;
    TextView txtRefundableOnline;
    TextView txtConvenienceOnline;
    TextView txtTotalChargeOnline;
    Spinner spr_PaymentType;
    EditText editChequeDDNo;
    EditText editBankName;
    EditText editIFSCCode;
    EditText editRemarks;
    TextView txtChequeDDDate;
    TextView txtRefundableDeposit;
    Button btnOfflinePayment;
    Button btnOnlinePayment;
    CheckBox chkTermAcceptOnline;
    CheckBox chkOfflineTermAccept;


    LinearLayout layoutDate;
    SharedPreferences sharedPreferences;
    Toolbar mActionBar;
    TextView toolBarTitle;
    STradoDB stradoDB;
    String VendorID;
    String Token;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    String OfflinePaymentID;
    JSONArray details;
    private TextView noDataText;
    String AuctionID;
    String[] paymentMode;
    List<String> mpaymentModeList;
    String AuctionCode;
    String AuctionName;
    String CurrencyCode;
    String TotalQuantity;
    String MinQuantity;
    String SellerAuctionCharge;
    String ConvenienceCharge;
    String AuctionSupplierID;
    String ParticipateQuantity;
    String TotalCharge;
    String spr_ValuePaymentMode = "";
    SwipeRefreshLayout mSwipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_payment);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        /*Setting IDs*/

        progress_wheel_layout = findViewById(R.id.progress_wheel_layout);
        layoutOnline= findViewById(R.id.layoutOnline);
        suLayoutOnline= findViewById(R.id.suLayoutOnline);
        laoutRootOffline= findViewById(R.id.laoutRootOffline);
        sublayoutRootOffline= findViewById(R.id.sublayoutRootOffline);
        negotiationCode= findViewById(R.id.negotiationCode);
        negotiationName= findViewById(R.id.negotiationName);
        rootTotalAmt= findViewById(R.id.rootTotalAmt);
        rootCurrencyOnline= findViewById(R.id.rootCurrencyOnline);
        rootTotalAmtOffline= findViewById(R.id.rootTotalAmtOffline);
        rootCurrencyOffline= findViewById(R.id.rootCurrencyOffline);
        txtRefundableOnline= findViewById(R.id.txtRefundableOnline);
        txtConvenienceOnline= findViewById(R.id.txtConvenienceOnline);
        txtTotalChargeOnline= findViewById(R.id.txtTotalChargeOnline);
        spr_PaymentType= findViewById(R.id.spr_PaymentType);
        editChequeDDNo= findViewById(R.id.editChequeDDNo);
        editBankName= findViewById(R.id.editBankName);
        editIFSCCode= findViewById(R.id.editIFSCCode);
        editRemarks= findViewById(R.id.editRemarks);
        txtChequeDDDate= findViewById(R.id.txtChequeDDDate);
        txtRefundableDeposit= findViewById(R.id.txtRefundableDeposit);
        btnOfflinePayment= findViewById(R.id.btnOfflinePayment);
        btnOnlinePayment= findViewById(R.id.btnOnlinePayment);
        chkTermAcceptOnline= findViewById(R.id.chkTermAccept);
        chkOfflineTermAccept= findViewById(R.id.chkOfflineTermAccept);


        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);
        stradoDB = new STradoDB(this);
        VendorID = stradoDB.getVenderID();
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
                Intent intent1 = new Intent(STrado_Payment.this, STrado_Dashboard.class);
                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent1);
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.titlePayment));
        Utils.setFonts(STrado_Payment.this,toolBarTitle);

        layoutDate = (LinearLayout) findViewById(R.id.layoutDate);
        layoutDate.setOnClickListener(this);
        layoutOnline.setOnClickListener(this);
        laoutRootOffline.setOnClickListener(this);
        btnOfflinePayment.setOnClickListener(this);
        btnOnlinePayment.setOnClickListener(this);
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        AuctionID = sharedPreferences.getString("AuctionID", "");
        setSpinnerPaymentType();

        mSwipeRefreshLayout = (SwipeRefreshLayout) findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                AuctionChargesDetail(AuctionID);
            }
        });
        AuctionChargesDetail(AuctionID);
    }


    private void setSpinnerPaymentType() {
        paymentMode = getResources().getStringArray(R.array.paymet_mode);
        mpaymentModeList = new ArrayList<>(Arrays.asList(paymentMode));
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(STrado_Payment.this, android.R.layout.simple_spinner_dropdown_item, mpaymentModeList) {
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

        spr_PaymentType.setAdapter(adapter);
        // mSprCategory.setSelection(1);

        spr_PaymentType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    spr_ValuePaymentMode = (String) parent.getItemAtPosition(position);

                } else {
                    spr_ValuePaymentMode = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void AuctionChargesDetail(String AuctionID) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        final RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("AuctionID", AuctionID);
        requestParams.put("VendorID",VendorID);
        String uploadWebsite = SessionManager.TradoAPI + "AuctionChargesDetail";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Payment.this.isFinishing() || STrado_Payment.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            details = response.getJSONArray(TAG_DETAIL);
                            for (int i = 0; i < details.length(); i++) {
                                JSONObject c = details.getJSONObject(i);
                                AuctionCode = c.getString("AuctionCode");
                                AuctionName = c.getString("AuctionName");
                                AuctionSupplierID = c.getString("AuctionSupplierID");
                                ParticipateQuantity = c.getString("ParticipateQuantity");
                                CurrencyCode = c.getString("CurrencyCode");
                                TotalQuantity = c.getString("TotalQuantity");
                                MinQuantity = c.getString("MinQuantity");
                                SellerAuctionCharge = c.getString("SellerAuctionCharge");
                                ConvenienceCharge = c.getString("ConvenienceCharge");
                                TotalCharge = c.getString("TotalCharge");
                            }
                            setDataToTextView(AuctionCode, AuctionName, CurrencyCode, SellerAuctionCharge, ConvenienceCharge, TotalCharge);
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
                    if (STrado_Payment.this.isFinishing() || STrado_Payment.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(STrado_Payment.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setDataToTextView(String auctionCode, String auctionName, String currencyCode, String SellerAuctionCharge,
                                   String convenienceCharge, String totalCharge) {
        negotiationCode.setText(auctionCode);
        negotiationName.setText(auctionName);
        rootTotalAmt.setText(totalCharge);
        rootCurrencyOnline.setText(currencyCode);
        rootTotalAmtOffline.setText(SellerAuctionCharge);
        rootCurrencyOffline.setText(currencyCode);
        txtConvenienceOnline.setText(":  " + convenienceCharge + " " + currencyCode);
        txtRefundableDeposit.setText(":  " + SellerAuctionCharge + " " + currencyCode);
        txtRefundableOnline.setText(":  " + SellerAuctionCharge + " " + currencyCode);
        txtTotalChargeOnline.setText(":  " + totalCharge + " " + currencyCode);
    }


    private void submitOffLinePayment() {
        String chequeDDNo = editChequeDDNo.getText().toString();
        String bankName = editBankName.getText().toString();
        String ifscCode = editIFSCCode.getText().toString();
        String Notes = editRemarks.getText().toString();
        String chequeDDDates = txtChequeDDDate.getText().toString();
        if (!chkOfflineTermAccept.isChecked()) {
            Toast.makeText(STrado_Payment.this, getResources().getString(R.string.termsConditions), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!validate()) {
            return;
        }
        if (spr_ValuePaymentMode.equalsIgnoreCase("")) {
            Toast.makeText(STrado_Payment.this, getResources().getString(R.string.errorPaymentMode), Toast.LENGTH_LONG).show();
        } else if (chequeDDDates.equalsIgnoreCase("")) {
            Toast.makeText(STrado_Payment.this, getResources().getString(R.string.errorPaymenDate), Toast.LENGTH_LONG).show();
        } else {
            saveDataOffLineMode(spr_ValuePaymentMode, chequeDDNo, bankName, ifscCode, Notes, chequeDDDates);
        }
    }

    private void saveDataOffLineMode(String spr_ValuePaymentMode, String chequeDDNo, String bankName, String ifscCode, String notes,
                                     String chequeDDDates) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        final RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("AuctionSupplierID", AuctionSupplierID);
        requestParams.put("VendorID", VendorID);
        requestParams.put("AuctionCharge", SellerAuctionCharge);
        requestParams.put("PaymentType", spr_ValuePaymentMode);
        requestParams.put("ChequeNo", chequeDDNo);
        requestParams.put("ChequeDate", chequeDDDates);
        requestParams.put("BankName", bankName);
        requestParams.put("IFSCode", ifscCode);
        requestParams.put("Remarks", notes);

        String uploadWebsite = SessionManager.TradoAPI + "AuctionOffLinePayment";

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_Payment.this.isFinishing() || STrado_Payment.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        OfflinePaymentID = response.getString("OfflinePaymentID");
                        progress_wheel_layout.setVisibility(View.GONE);
                        //Toast.makeText(STrado_Payment.this, "Payment submitted Successfully...", Toast.LENGTH_SHORT).show();
                        alertDialogParticipating();

                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                        Toast.makeText(STrado_Payment.this, getResources().getString(R.string.errorissue), Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }


            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_Payment.this.isFinishing() || STrado_Payment.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(STrado_Payment.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void alertDialogParticipating() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(STrado_Payment.this);
        alertDialog.setTitle(getResources().getString(R.string.main_offlinetitle));
        alertDialog.setMessage(getResources().getString(R.string.msgTransaction)+" Transaction ID " + OfflinePaymentID);
        alertDialog.setPositiveButton(getResources().getString(R.string.main_cancel), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface arg0, int arg1) {
                finish();
            }
        });
        AlertDialog dialog = alertDialog.create();
        dialog.show();
    }
    private boolean validate() {
        boolean rect = true;
        String chequeDDNo = editChequeDDNo.getText().toString();
        String bankName = editBankName.getText().toString();
        String ifscCode = editIFSCCode.getText().toString();

        if (chequeDDNo.isEmpty()) {
            editChequeDDNo.setError(getResources().getString(R.string.errorsaving));
            rect = false;
        }

        if (bankName.isEmpty()) {
            editBankName.setError(getResources().getString(R.string.errorsaving));
            rect = false;
        }
        if (ifscCode.isEmpty()) {
            editIFSCCode.setError(getResources().getString(R.string.errorsaving));
            rect = false;
        }
        return rect;
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("caseNumber", 1);
        editor.commit();
        Intent intent = new Intent(STrado_Payment.this, STrado_Dashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == layoutOnline.getId()) {
            suLayoutOnline.setVisibility(View.VISIBLE);
            sublayoutRootOffline.setVisibility(View.GONE);
        }
        if (v.getId() == laoutRootOffline.getId()) {
            suLayoutOnline.setVisibility(View.GONE);
            sublayoutRootOffline.setVisibility(View.VISIBLE);
        }
        if (v.getId() == btnOfflinePayment.getId()) {
            submitOffLinePayment();
        }

        if (v.getId() == layoutDate.getId()) {
            showStartDate();
        }
        if (v.getId() == btnOnlinePayment.getId()) {
            if (chkTermAcceptOnline.isChecked()) {
                if (!TotalCharge.equalsIgnoreCase("")) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("AuctionCharge", TotalCharge);
                    editor.putString("AuctionSupplierID",AuctionSupplierID);
                    editor.commit();
                    Intent mps = new Intent(STrado_Payment.this, MPSActivity.class);
                    startActivity(mps);
                } else {
                    Toast.makeText(STrado_Payment.this, getResources().getString(R.string.errAmount), Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(STrado_Payment.this, getResources().getString(R.string.termsConditions), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showStartDate() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance(
                STrado_Payment.this,
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH));

        dpd.setAccentColor(Color.parseColor("#FF9800"));
        dpd.vibrate(true);
        dpd.setMaxDate(Calendar.getInstance());
        dpd.setScrollOrientation(DatePickerDialog.ScrollOrientation.HORIZONTAL);
        dpd.setVersion(DatePickerDialog.Version.VERSION_1);
        dpd.show(getSupportFragmentManager(), "Datepickerdialog");
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        Calendar now = Calendar.getInstance();
        now.set(Calendar.YEAR, year);
        now.set(Calendar.MONTH, monthOfYear);//0- january ..4-May
        now.set(Calendar.DATE, Integer.valueOf(dayOfMonth));

        String date = year + "/" + (++monthOfYear) + "/" + dayOfMonth;
        DateFormat inputFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.ENGLISH);
        DateFormat outputFormat = new SimpleDateFormat("yyyy/MM/dd");

        try {
            Date dates = inputFormat.parse(date);
            String FullDates = outputFormat.format(dates);
            txtChequeDDDate.setText(FullDates);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
