package com.tradologie.supplier.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;




import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.tradologie.supplier.database.STradoDB;

public class STrado_AuctionLive extends AppCompatActivity {
    private String loadUrl;
    String AuctionCode;
    STradoDB stradoDB;
    String Token;
    ProgressDialog pd = null;
    WebView webView;
    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        stradoDB = new STradoDB(this);
        Token = stradoDB.getToken();
        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        AuctionCode = sharedPreferences.getString("AuctionCode", "");
        loadUrl = "https://supplier.tradologie.com/supplier/" + "LiveAuctionSupplierForAPI.aspx?";
        loadUrl = loadUrl + "AuctionCode=" + AuctionCode + "&Token=" + Token;

        webView = new WebView(this);
        webView.setClickable(true);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setFocusableInTouchMode(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(false);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDatabaseEnabled(false);
        webView.loadUrl(loadUrl);
        WebClientClass webViewClient = new WebClientClass();
        webView.setWebViewClient(webViewClient);
        WebChromeClient webChromeClient = new WebChromeClient();
        webView.setWebChromeClient(webChromeClient);
        setContentView(webView);
    }


    public class WebClientClass extends WebViewClient {

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            pd = new ProgressDialog(STrado_AuctionLive.this);
            pd.setTitle("Please wait");
            pd.setCancelable(true);
            pd.setMessage("Loading live Negotiation...");
            if ((pd == null) && !pd.isShowing()) {
                pd.show();
            }
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (pd != null) {
                pd.dismiss();
            }
        }

    }
    @Override
    public void onPause() {
        super.onPause();
        if ((pd != null) && pd.isShowing())
            pd.dismiss();
        pd = null;
    }
    public class WebChromeClass extends WebChromeClient {
    }
}

