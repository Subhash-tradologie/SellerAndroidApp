package com.tradologie.supplier.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;




import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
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

public class STrado_SendEmail extends AppCompatActivity implements View.OnClickListener {

    STradoDB sTradoDB;
    private LinearLayout layoutContinue;
    private EditText edit_email;
    int success;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_fade_in, R.anim.transition_fade_out);
        setContentView(R.layout.activity_send_email);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        sTradoDB = new STradoDB(this);

        layoutContinue = findViewById(R.id.layoutContinue);
        layoutContinue.setOnClickListener(this);

        edit_email = findViewById(R.id.edit_email);
        edit_email.setOnEditorActionListener(new EditorActionListener());

    }

    @Override
    public void onClick(View v) {
        if (v.getId() == layoutContinue.getId()) {
            SendEmailWithValidate();
        }
    }

    private void SendEmailWithValidate() {
        String email = edit_email.getText().toString().trim();

        if (!isValidEmail(email)) {
            edit_email.setError("Please enter a valid Email address");
            return;
        }

        sendEmail(email);
    }

    private  boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean validateEmail() {
        String email = edit_email.getText().toString().trim();
        if (email.isEmpty()) {
            edit_email.setError("Please enter a valid Email address");
            return false;
        }
        return true;
    }


    private class EditorActionListener implements TextView.OnEditorActionListener {
        @Override
        public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                SendEmailWithValidate();
                InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                return true;
            }
            return false;
        }
    }

    private void sendEmail(final String email) {

        final ProgressDialog progressDialog = DialogUtil.getProgressDialog(this);
        progressDialog.show();

        String uploadUrl = SessionManager.TradoAPI + "ForgotPasswordByEmail";
        RequestParams params = new RequestParams();
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", getResources().getString(R.string.tokenvalue));
        params.put("EmailID", email);
        client.post(uploadUrl, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {

                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (STrado_SendEmail.this.isFinishing() || STrado_SendEmail.this.isDestroyed()) {
                            return;
                        }
                    }

                    success = response.getInt("success");
                    String message = response.getString("message");
                    if (success == Integer.parseInt(getResources().getString(R.string.success))) {
                        messageToast("E-mail Sent Successfully");
                        saveEmail(email);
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
                    if (STrado_SendEmail.this.isFinishing() || STrado_SendEmail.this.isDestroyed()) {
                        return;
                    }
                }

                DialogUtil.hideProgressDialog(progressDialog);
                Toast.makeText(STrado_SendEmail.this, getResources().getString(R.string.loadingerror), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveEmail(String email) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("UserID", email);
        editor.commit();

        Intent resentIntent = new Intent(STrado_SendEmail.this, STrado_ResendEmail.class);
        startActivity(resentIntent);
        finish();
    }

    public void messageToast(String message) {
        Context context = STrado_SendEmail.this;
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
}
