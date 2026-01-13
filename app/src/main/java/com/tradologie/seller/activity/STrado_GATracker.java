package com.tradologie.supplier.activity;

import android.app.Application;
import android.content.Context;

import androidx.multidex.BuildConfig;
import androidx.multidex.MultiDex;

import com.facebook.FacebookSdk;

import net.gotev.uploadservice.UploadServiceConfig;

public class STrado_GATracker extends Application {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this); // Ensure multidex works for large apps
    }

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize Facebook SDK
//        FacebookSdk.setClientToken("198256277637634");
//        FacebookSdk.sdkInitialize(getApplicationContext());

        // Initialize gotev UploadService
        UploadServiceConfig.initialize(
                this,
                BuildConfig.APPLICATION_ID, // Correctly references your app's package
                BuildConfig.DEBUG           // Uses debug mode automatically
        );
    }
}
