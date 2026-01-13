package com.tradologie.supplier.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.atom.mobilepaymentsdk.PayActivity;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MPSActivity extends Activity implements OnClickListener {
    Button payMerchantNB;
    Button payMerchantDC;
    Spinner Bank;
    Spinner cardType;
    Spinner PaymentType;
    Spinner PaymentOption;
    TextView txtTtotalAmount;
    String amt = null;
    String strPayment = "";
    LinearLayout progress_wheel_layout;
    String Token;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    JSONArray details;
    int success;
    STradoDB stradoDB;
    String AuctionSupplierID;
    String AuctionCharge;
    String AuctionCode;
    SharedPreferences sharedPreferences;
    String tranID;
    String fullTranID;
    String VendorID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
          super.onCreate(savedInstanceState); 
        setContentView(R.layout.mainpage);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));
        progress_wheel_layout = (LinearLayout) findViewById(R.id.progress_wheel_layout);
        txtTtotalAmount = (TextView) findViewById(R.id.txtAmount);
        cardType = (Spinner) findViewById(R.id.sp_cardType);
        PaymentType = (Spinner) findViewById(R.id.sp_paymentType);
        Bank = (Spinner) findViewById(R.id.sp_bank);
        PaymentOption = (Spinner) findViewById(R.id.sp_payment_option);
        payMerchantNB = (Button) findViewById(R.id.btn_payMerchantNB);
        stradoDB = new STradoDB(this);
        Token = stradoDB.getToken();
        VendorID = stradoDB.getVenderID();
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        AuctionSupplierID = sharedPreferences.getString("AuctionSupplierID", "");
        AuctionCharge = sharedPreferences.getString("AuctionCharge", "");
        AuctionCode = sharedPreferences.getString("AuctionCode", "");
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);
        txtTtotalAmount.setText(AuctionCharge);
        AuctionChargesDetail();
    }

    private void AuctionChargesDetail() {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        final RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("AuctionSupplierID", AuctionSupplierID);
        requestParams.put("AuctionCode", AuctionCode);
        requestParams.put("PaymentGateway", "Atom");
        requestParams.put("AuctionCharge", AuctionCharge);
        String uploadWebsite = SessionManager.TradoAPI + "AuctionChargeOnlineRequest";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (MPSActivity.this.isFinishing() || MPSActivity.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        try {
                            tranID = response.getString("TransactionID");
                            fullTranID = AuctionSupplierID.concat(tranID);
                            progress_wheel_layout.setVisibility(View.GONE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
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
                    if (MPSActivity.this.isFinishing() || MPSActivity.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(MPSActivity.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        PaymentOption.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                // TODO Auto-generated method stub

                switch (position) {

                    case 1:

                        Bank.setVisibility(View.VISIBLE);
                        break;
                    case 2:

                        Bank.setVisibility(View.GONE);
                        break;

                    case 3:

                        Bank.setVisibility(View.GONE);
                        break;

                    default:
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // TODO Auto-generated method stub

            }
        });


        payMerchantNB.setOnClickListener(new OnClickListener() {


            public void onClick(View v) {
                amt = txtTtotalAmount.getText().toString();

                int payOption = PaymentOption.getSelectedItemPosition();


                switch (payOption) {
                    case 1:
                        strPayment = "NB";
                        break;
                    case 2:
                        strPayment = "IMPS";
                        break;
//				case 3:
//					strPayment = "WALLET";
//					break;
                }

                if (amt.equalsIgnoreCase("")) {
                    Toast.makeText(MPSActivity.this, "Please enter valid amount", Toast.LENGTH_LONG).show();
                }
//				else if(Bank.getSelectedItemPosition()==0)
//				{
//					Toast.makeText(MPSActivity.this, "Please select valid bank", Toast.LENGTH_LONG).show();
//				}
                else if (PaymentOption.getSelectedItemPosition() == 0) {
                    Toast.makeText(MPSActivity.this, "Please select Payment option", Toast.LENGTH_LONG).show();
                } else {

                    Double doubleAmt = Double.valueOf(amt);
                    amt = doubleAmt.toString();
                    String bankId = "2001";

                    Date currentDateTime1 = new Date();
                    SimpleDateFormat sdf1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                    String fullDate1 = sdf1.format(currentDateTime1);

                    Intent newPayIntent = new Intent(MPSActivity.this, PayActivity.class);

                    // newPayIntent.putExtra("merchantId", "1191");
                    newPayIntent.putExtra("txnscamt", "0"); //Fixed. Must be �0�
                    newPayIntent.putExtra("loginid", "20187");
                    newPayIntent.putExtra("password", "SUPER@123");
                    newPayIntent.putExtra("prodid", "SUPER_PREAUTH");
                    newPayIntent.putExtra("txncurr", "INR"); //Fixed. Must be �INR�
                    newPayIntent.putExtra("clientcode", "001");
                    newPayIntent.putExtra("custacc", "100000036600");
                    newPayIntent.putExtra("amt", amt);//Should be 3 decimal number i.e 1.000
                    newPayIntent.putExtra("txnid", fullTranID);
                    newPayIntent.putExtra("date", fullDate1);//Should be in same format
                    newPayIntent.putExtra("bankid", "1013"); //Should be valid bank id
                    newPayIntent.putExtra("ru", "https://payment.atomtech.in/paynetz/epi/fts"); //ru FOR Production

                    startActivityForResult(newPayIntent, 1);

                }
            }
        });

        payMerchantDC = (Button) findViewById(R.id.btn_payMerchantDC);
        payMerchantDC.setOnClickListener(new OnClickListener() {

            public void onClick(View v) {

                String amt = txtTtotalAmount.getText().toString();
                String strPaymentMode = null, strCardType = "";
                int PaymentTypePos = PaymentType.getSelectedItemPosition();
                int cardTypePos = cardType.getSelectedItemPosition();

                if (amt.equalsIgnoreCase("")) {
                    Toast.makeText(MPSActivity.this, "Please enter valid amount", Toast.LENGTH_LONG).show();
                } else if (PaymentTypePos == 0) {
                    Toast.makeText(MPSActivity.this, "Please select valid Payment Mode", Toast.LENGTH_LONG).show();
                }
//				else if(cardTypePos==0)
//				{
//					Toast.makeText(MPSActivity.this, "Please select valid Card Type", Toast.LENGTH_LONG).show();
//				}				
                else {
                    Double doubleAmt = Double.valueOf(amt);
                    amt = doubleAmt.toString();

                    switch (PaymentTypePos) {
                        case 1:
                            strPaymentMode = "CC";
                            break;
                        case 2:
                            strPaymentMode = "DC";
                            break;
                    }

                    switch (cardTypePos) {
                        case 1:
                            strCardType = "VISA";
                            break;
                        case 2:
                            strCardType = "MAESTRO";
                            break;
                        case 3:
                            strCardType = "MASTER";
                            break;
                    }
                    Date currentDateTime = new Date();
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                    String fullDate = sdf.format(currentDateTime);
                    Intent newPayIntent = new Intent(MPSActivity.this, PayActivity.class);
                    newPayIntent.putExtra("merchantId", "20187");
                    newPayIntent.putExtra("txnscamt", "0"); //Fixed. Must be �0�
                    newPayIntent.putExtra("loginid", "20187");
                    newPayIntent.putExtra("password", "SUPER@123");
                    newPayIntent.putExtra("prodid", "SUPER_PREAUTH");
                    newPayIntent.putExtra("txncurr", "INR"); //Fixed. Must be �INR�
                    newPayIntent.putExtra("clientcode", VendorID);
                    newPayIntent.putExtra("custacc", "100000036600");
                    newPayIntent.putExtra("channelid", "INT");
                    newPayIntent.putExtra("amt", amt);//Should be 3 decimal number i.e 1.000
                    newPayIntent.putExtra("txnid", fullTranID);
                    newPayIntent.putExtra("date", fullDate);//Should be in same format
                    newPayIntent.putExtra("cardtype", strPaymentMode);// CC or DC ONLY (value should be same as commented)
                    newPayIntent.putExtra("cardAssociate", strCardType);// VISA or MASTER or MAESTRO ONLY (value should be same as commented)
                    newPayIntent.putExtra("surcharge", "NO");
                    newPayIntent.putExtra("ru", "https://payment.atomtech.in/mobilesdk/param"); //ru FOR Production
                    String requestData = "clientcode: " + VendorID + " amt:" + amt + " txnid: " + fullTranID +
                            " date: " + fullDate + " cardtype: " + strPaymentMode + " cardAssociate: " + strCardType;
                    postRequestToServer(requestData);
                    startActivityForResult(newPayIntent, 1);
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (data != null) {
                StringBuilder builder = new StringBuilder();
                String message = data.getStringExtra("status");
                String[] resKey = data.getStringArrayExtra("responseKeyArray");
                String[] resValue = data.getStringArrayExtra("responseValueArray");
                if (resKey != null && resValue != null) {
                    for (int k = 0; k < resKey.length; k++) {
                        builder.append(resKey[k] + " : " + resValue[k]);
                    }
                    String responceData = builder.toString();
                    for (int i = 0; i < resKey.length; i++)
                        if (resKey[i].equalsIgnoreCase("f_code") && resValue[i].equalsIgnoreCase("success_00")) {
                            postResponceToServer(responceData, "Success");
                        } else if (resKey[i].equalsIgnoreCase("f_code") && resValue[i].equalsIgnoreCase("F_05")) {
                            postResponceToServer(responceData, "Failure");
                        }
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void postRequestToServer(String tokenRequest) {
        final RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("TransactionID", tranID);
        requestParams.put("TokenRequest", tokenRequest);
        String uploadWebsite = SessionManager.TradoAPI + "AddAuctionChargeOnlineRequestData";
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {

            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (MPSActivity.this.isFinishing() || MPSActivity.this.isDestroyed()) {
                        return;
                    }
                }

                Toast.makeText(MPSActivity.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void postResponceToServer(String resopnce, String status) {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        final RequestParams requestParams = new RequestParams();
        requestParams.put("Token", Token);
        requestParams.put("TransactionID", tranID);
        requestParams.put("TokenResponse", resopnce);
        requestParams.put("Status", status);
        String uploadWebsite = SessionManager.TradoAPI + "AddAuctionChargeOnlineResponseData";

        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (MPSActivity.this.isFinishing() || MPSActivity.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                        progress_wheel_layout.setVisibility(View.GONE);
                        back();

                    } else {
                        progress_wheel_layout.setVisibility(View.GONE);
                        Toast.makeText(MPSActivity.this, getResources().getString(R.string.errorissue), Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (MPSActivity.this.isFinishing() || MPSActivity.this.isDestroyed()) {
                        return;
                    }
                }

                progress_wheel_layout.setVisibility(View.GONE);
                Toast.makeText(MPSActivity.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

    }

    public void back() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("caseNumber", 1);
        editor.commit();
        Intent intent = new Intent(MPSActivity.this, STrado_Dashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

}
