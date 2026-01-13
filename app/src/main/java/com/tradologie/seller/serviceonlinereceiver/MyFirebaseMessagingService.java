package com.tradologie.supplier.serviceonlinereceiver;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.StrictMode;
import androidx.core.app.NotificationCompat;


import androidx.core.content.ContextCompat;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.STrado_Splash;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;

/**
 * Created by
 * Giga Soft Systems Pvt. Ltd.
 * support@gigasoft.in
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = MyFirebaseMessagingService.class.getSimpleName();

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        try {
            if (remoteMessage.getData().size() > 0) {
                Log.d(TAG, "Message data payload: " + remoteMessage.getData());
                /*if (remoteMessage.getData().get("message") != null && remoteMessage.getData().get("title") != null) {
                    showNotification(remoteMessage.getData().get("message"), remoteMessage.getData().get("title"));
                }*/
                String title = remoteMessage.getData().get("title");
                String message = remoteMessage.getData().get("message");
                String imageUrl = remoteMessage.getData().get("image");
                String type = remoteMessage.getData().get("type");


                if (TextUtils.isEmpty(imageUrl) && !(title.isEmpty() || message.isEmpty())) {
                    showNotification(message, title);
                } else {
                    // image is present, show notification with image
                    if (imageUrl != null && imageUrl.length() > 4 && Patterns.WEB_URL.matcher(imageUrl).matches() && !(title.isEmpty() || message.isEmpty())) {
                        Bitmap bitmap = getBitmapFromURL(imageUrl);
                        if (bitmap != null) {
                            showNotificationMessageWithBigImage(message, title, bitmap);
                        }
                    }
                }
            }

        } catch (Exception e) {

        }
    }

    private void showNotification(String messageBody, String title) {
        Random rand = new Random();
        int IDs = rand.nextInt(5000) + 100;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {

            String CHANNEL_ID = "Tradologie_Seller_01";// The id of the channel.
            CharSequence name = getString(R.string.channel_name);// The user-visible name of the channel.
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel mChannel = null;

            Intent intent = new Intent(this, STrado_Splash.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pIntent = PendingIntent.getActivity(this, IDs, intent, PendingIntent.FLAG_IMMUTABLE);
            Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            int color = ContextCompat.getColor(this, R.color.colorPrimary);

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this);
            mBuilder.setSmallIcon(R.mipmap.ic_launcher);
            mBuilder.setColor(color);
            mBuilder.setTicker(title);
            mBuilder.setWhen(System.currentTimeMillis());
            mBuilder.setAutoCancel(true);
            mBuilder.setContentTitle(title);
            mBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(messageBody));
            mBuilder.setContentIntent(pIntent);
            mBuilder.setSound(defaultSoundUri);
            mBuilder.setLargeIcon(BitmapFactory.decodeResource(this.getResources(), R.mipmap.ic_launcher));
            mBuilder.setContentText(messageBody);
            mBuilder.setChannelId(CHANNEL_ID);

            Notification notification = mBuilder.build();
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mChannel = new NotificationChannel(CHANNEL_ID, name, importance);
                notificationManager.createNotificationChannel(mChannel);
                notificationManager.notify(IDs /* ID of notification */, notification);

            } else {
                notificationManager.notify(IDs /* ID of notification */, notification);
            }
        }
    }

    private void showNotificationMessageWithBigImage(String messageBody, String title, Bitmap bitmap) {
        try {
            Random rand = new Random();
            int IDs = rand.nextInt(6000) + 100;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {

            /*Intent intent;
            if (Helper.isAppIsInBackground(this)) {
                intent = new Intent(this, PFS_Dashboard.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            } else {
                intent = new Intent(this, PFS_Splash.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }*/

                String CHANNEL_ID = "Tradologie_Seller_02";// The id of the channel.
                CharSequence name = getString(R.string.channel_name);// The user-visible name of the channel.
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel = null;

                Intent intent = new Intent(this, STrado_Splash.class);

                PendingIntent pIntent = PendingIntent.getActivity(this, IDs, intent, PendingIntent.FLAG_UPDATE_CURRENT);
                Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                int color = ContextCompat.getColor(this, R.color.colorPrimaryDark);

                NotificationCompat.BigPictureStyle bigPictureStyle = new NotificationCompat.BigPictureStyle();
                bigPictureStyle.setBigContentTitle(title);
                bigPictureStyle.setSummaryText(messageBody);
                bigPictureStyle.bigPicture(bitmap);

                NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this);
                mBuilder.setColor(color);
                mBuilder.setTicker(title);
                mBuilder.setWhen(System.currentTimeMillis());
                mBuilder.setAutoCancel(true);
                mBuilder.setContentTitle(title);
                mBuilder.setContentIntent(pIntent);
                mBuilder.setStyle(bigPictureStyle);
                mBuilder.setSound(defaultSoundUri);
                mBuilder.setSmallIcon(R.mipmap.ic_launcher);
                mBuilder.setLargeIcon(BitmapFactory.decodeResource(this.getResources(), R.mipmap.ic_launcher));
                mBuilder.setContentText(messageBody);
                mBuilder.setLights(Color.MAGENTA, 1000, 3000);
                mBuilder.setChannelId(CHANNEL_ID);

                Notification notification = mBuilder.build();
                NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    mChannel = new NotificationChannel(CHANNEL_ID, name, importance);
                    notificationManager.createNotificationChannel(mChannel);
                    notificationManager.notify(IDs /* ID of notification */, notification);

                } else {
                    notificationManager.notify(IDs /* ID of notification */, notification);
                }
            }
        } catch (Exception e) {

        }
    }

    public Bitmap getBitmapFromURL(String strURL) {
        try {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);

            URL url = new URL(strURL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            Bitmap myBitmap = BitmapFactory.decodeStream(input);
            return myBitmap;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

}
