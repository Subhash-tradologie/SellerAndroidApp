package com.tradologie.supplier.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;




import android.text.Spannable;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONObject;

public class STrado_ResendEmail extends AppCompatActivity {

    int success;
    TextView toolBarTitle;
    private TextView txtWithEmail;
    private Button btn_Verify;
    STradoDB tradoDB;
    private TextView txtRelogin;
    private TextView txtheaderhint;
    String Emails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        setContentView(R.layout.activity_resendemail);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        tradoDB = new STradoDB(this);


        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        Emails = sharedPreferences.getString("UserID","");


        txtheaderhint = findViewById(R.id.txtheaderhint);
        setSpanHeaderText(txtheaderhint);

        txtWithEmail = findViewById(R.id.txtWithEmail);
        setSpan(txtWithEmail);

        txtRelogin = findViewById(R.id.txtRelogin);
        setSpanOnTextLogin(txtRelogin);

        btn_Verify = findViewById(R.id.btn_Verify);
        btn_Verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyEmail();
            }
        });


    }

    private void setSpanHeaderText(TextView txtWithEmail) {
        String tcString = "An e-mail has been sent to your registered e-mail, with a URL to reset your password. ["
                + Emails + "] ";
        int start = tcString.indexOf("[");
        int end = tcString.indexOf("]");

        String replaced = tcString.replace("[", "");
        tcString = replaced.replace("]", "");

        txtWithEmail.setMovementMethod(LinkMovementMethod.getInstance());
        txtWithEmail.setText(tcString, TextView.BufferType.SPANNABLE);
        Spannable spannable = (Spannable) txtWithEmail.getText();
        ClickableSpan span = new ClickableSpan() {
            @Override
            public void onClick(View widget) {

            }
        };
        spannable.setSpan(span, start, end - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void setSpan(TextView txtWithEmail) {
        String tcString = "* You can reset your password by clicking on the URL : ["
                + Emails + "] " + "If you did not receive the e-mail, please click resend e-mail";
        int start = tcString.indexOf("[");
        int end = tcString.indexOf("]");

        String replaced = tcString.replace("[", "");
        tcString = replaced.replace("]", "");

        txtWithEmail.setMovementMethod(LinkMovementMethod.getInstance());
        txtWithEmail.setText(tcString, TextView.BufferType.SPANNABLE);
        Spannable spannable = (Spannable) txtWithEmail.getText();
        ClickableSpan span = new ClickableSpan() {
            @Override
            public void onClick(View widget) {

            }
        };
        spannable.setSpan(span, start, end - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void setSpanOnTextLogin(TextView view) {
        String tcString = getResources().getString(R.string.hintLogin);
        int start = tcString.indexOf("[");
        int end = tcString.indexOf("]");

        String replaced = tcString.replace("[", "");
        tcString = replaced.replace("]", "");

        view.setMovementMethod(LinkMovementMethod.getInstance());
        view.setText(tcString, TextView.BufferType.SPANNABLE);
        Spannable spannable = (Spannable) view.getText();
        ClickableSpan span = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                Intent intent = new Intent(STrado_ResendEmail.this, STrado_LoginSplash.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                finish();
            }

            @Override
            public void updateDrawState(final TextPaint textPaint) {
                textPaint.setColor(ContextCompat.getColor(STrado_ResendEmail.this, R.color.orangeText));
                textPaint.setUnderlineText(true);
            }
        };
        spannable.setSpan(span, start, end - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void verifyEmail() {

        final ProgressDialog progressDialog = DialogUtil.getProgressDialog(STrado_ResendEmail.this);
        progressDialog.show();

        String uploadUrl = SessionManager.TradoAPI + "ForgotPasswordByEmail";
        RequestParams params = new RequestParams();
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", getResources().getString(R.string.tokenvalue));
        params.put("EmailID", Emails);

        client.post(uploadUrl, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_ResendEmail.this.isFinishing() || STrado_ResendEmail.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.success))) {
                        messageToast("E-mail Sent Successfully");
                    } else {
                        messageToast(message);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
                DialogUtil.hideProgressDialog(progressDialog);
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    if (STrado_ResendEmail.this.isFinishing() || STrado_ResendEmail.this.isDestroyed()) {
                        return;
                    }
                }

                DialogUtil.hideProgressDialog(progressDialog);
                Toast.makeText(STrado_ResendEmail.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void messageToast(String message) {
        Context context = STrado_ResendEmail.this;
        LayoutInflater inflater = getLayoutInflater();
        View customToastroot = inflater.inflate(R.layout.customtoast, null);
        TextView toastMessage = customToastroot.findViewById(R.id.txtToastMessage);
        toastMessage.setText(message);

        Toast customtoast = new Toast(context);
        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_SHORT);
        customtoast.show();
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(STrado_ResendEmail.this, STrado_LoginSplash.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}
