package com.tradologie.supplier.serviceonlinereceiver;

import com.appsflyer.AppsFlyerLib;
import com.google.firebase.messaging.FirebaseMessagingService;


/**
 * Created by
 * Giga Soft Systems Pvt. Ltd.
 * support@gigasoft.in
 */


public class MyFirebaseInstanceIDService extends FirebaseMessagingService {

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public void onNewToken(String token) {
        // Called whenever a new FCM token is generated.
        super.onNewToken(token);

        // Update AppsFlyer with the new token
        AppsFlyerLib.getInstance().updateServerUninstallToken(getApplicationContext(), token);
    }
}