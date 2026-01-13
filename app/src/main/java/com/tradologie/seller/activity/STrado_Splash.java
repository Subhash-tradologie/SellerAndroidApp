package com.tradologie.supplier.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;





import com.appsflyer.AppsFlyerLib;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.tradologie.supplier.R;
import com.appsflyer.AppsFlyerConversionListener;
import com.tradologie.supplier.utils.CommonUtils;

import java.util.Map;


public class STrado_Splash extends AppCompatActivity {
    String myString;
//    private final String AF_DEV_KEY = getResources().getString(R.string.Dev_Key); // or from strings.xml
    private static final String AF_APP_ID = "524724703012";

    private int pro_delay = 3000;

    AppsFlyerConversionListener conversionListener = new AppsFlyerConversionListener() {

        @Override
        public void onConversionDataSuccess(Map<String, Object> map) {

        }

        @Override
        public void onConversionDataFail(String errorMessage) {
            Log.e("AppsFlyer", "Conversion data error: " + errorMessage);
        }

        @Override
        public void onAppOpenAttribution(Map<String, String> attributionData) {
            // Handle deep linking attribution
        }

        @Override
        public void onAttributionFailure(String errorMessage) {
            Log.e("AppsFlyer", "Attribution error: " + errorMessage);
        }
    };
    private FirebaseAnalytics mFirebaseAnalytics;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_fade_in, R.anim.transition_fade_out);
        setContentView(R.layout.strado_splash);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

          myString = getResources().getString(R.string.Dev_Key); // or from strings.xml


        AppsFlyerLib.getInstance().init(myString, conversionListener, this);
        AppsFlyerLib.getInstance().updateServerUninstallToken(this,AF_APP_ID); // optional
        AppsFlyerLib.getInstance().start(this);
        //-------------Firebase subscribe for get token--------------------------//
        FirebaseMessaging.getInstance().subscribeToTopic("news");

        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnalytics.setAnalyticsCollectionEnabled(true);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(STrado_Splash.this, STrado_LoginSplash.class);
                startActivity(intent);
                finish();
            }
        }, pro_delay);
    }
}
