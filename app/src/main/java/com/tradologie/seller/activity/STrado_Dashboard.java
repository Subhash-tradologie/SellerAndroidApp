package com.tradologie.supplier.activity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.drawerlayout.widget.DrawerLayout;



import androidx.appcompat.app.AppCompatActivity;





import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;



import android.telephony.TelephonyManager;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.tradologie.supplier.R;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;

import java.util.HashMap;

public class STrado_Dashboard extends AppCompatActivity {

    Toolbar toolbar;
    DrawerLayout drawerLayout;
    SharedPreferences sharedPreferences;

    private static final int REQUEST_EXTERNAL_STORAGE = 1;
    TextView toolBarTitle;
    private static final int TIME_DELAY = 2000;
    private static long back_pressed;
    FirebaseRemoteConfig mFirebaseRemoteConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_fade_in, R.anim.transition_fade_out);
        setContentView(R.layout.strado_dashboard);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        if (drawerLayout.isDrawerOpen(Gravity.LEFT)) {
                            drawerLayout.closeDrawer(Gravity.LEFT);
                        }
                        if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
                            finish();
                        } else {
                            Toast.makeText(getBaseContext(), "Press once again to exit!", Toast.LENGTH_SHORT).show();
                        }
                        back_pressed = System.currentTimeMillis();
                    }
                });




        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        /*getSupportActionBar().setIcon(R.drawable.actionbaricon);*/
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setElevation(5);
        // getSupportActionBar().setTitle("");
        toolBarTitle = (TextView) toolbar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText("Tradologie.Com");
        Utils.setFonts(STrado_Dashboard.this, toolBarTitle);

        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        NavigationDrawerFragment navigationDrawerFragment = (NavigationDrawerFragment) getSupportFragmentManager().findFragmentById(R.id.navigation_drawer);
        drawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        navigationDrawerFragment.setUp(R.id.navigation_drawer, drawerLayout, toolbar);

        View im1 = toolbar.findViewById(R.id.action_logo);
        im1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                alertgotoWeb();
            }
        });

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    /*@Override
    protected boolean onPrepareOptionsPanel(View view, Menu menu) {
        if (menu != null) {
            if (menu.getClass().getSimpleName().equals("MenuBuilder")) {
                try {
                    Method m = menu.getClass().getDeclaredMethod("setOptionalIconsVisible", Boolean.TYPE);
                    m.setAccessible(true);
                    m.invoke(menu, true);
                } catch (Exception e) {
                    //Log.e(getClass().getSimpleName(), "onMenuOpened...unable to set icons for overflow menu", e);
                }
            }
        }
        return super.onPrepareOptionsPanel(view, menu);
    }*/

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean drawerOpen = drawerLayout.isDrawerOpen(Gravity.LEFT);
        //menu.findItem(R.id.action_login).setVisible(!drawerOpen);

        TelephonyManager simStatus = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        int simState = simStatus.getSimState();

        if (simState == 0) {
            menu.findItem(R.id.action_call).setVisible(false);
        } else {
            menu.findItem(R.id.action_call).setVisible(!drawerOpen);
        }
        //menu.findItem(R.id.action_login).setVisible(!drawerOpen);

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_call) {
            callPhones();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

//    @Override
//    public boolean onKeyDown(int keyCode, KeyEvent event) {
//        if (event.getAction() == KeyEvent.ACTION_DOWN) {
//            if (keyCode == KeyEvent.KEYCODE_BACK) {
//                onBackPressed();
//                return true;
//            }
//        }
//        return false;
//    }

//    @Override
//    public void onBackPressed() {
//        if (drawerLayout.isDrawerOpen(Gravity.LEFT)) {
//            drawerLayout.closeDrawer(Gravity.LEFT);
//        }
//        if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
//            finish();
//        } else {
//            Toast.makeText(getBaseContext(), "Press once again to exit!", Toast.LENGTH_SHORT).show();
//        }
//        back_pressed = System.currentTimeMillis();
//    }


    private void alertDialog() {
        new AlertDialog.Builder(STrado_Dashboard.this)
                .setTitle(getResources().getString(R.string.main_exitText))
                .setMessage(getResources().getString(R.string.main_confimationText))
                .setNegativeButton(android.R.string.no, null)
                .setPositiveButton(getResources().getString(R.string.main_yes), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface arg0, int arg1) {
                        STrado_Dashboard.super.onBackPressed();
                    }
                }).create().show();
    }

    private void alertgotoWeb() {
        new AlertDialog.Builder(STrado_Dashboard.this)
                .setMessage(getResources().getString(R.string.main_confirmationmessage))
                .setNegativeButton(android.R.string.no, null)
                .setPositiveButton(getResources().getString(R.string.main_yes), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface arg0, int arg1) {
                        String url = getResources().getString(R.string.tradologieurl);
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(browserIntent);
                    }
                }).create().show();
    }

    public void callPhones() {
        try {
            PackageManager pm = this.getPackageManager();
            if (pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)) {
                String uri = "tel:" + (getResources().getString(R.string.contact_phone).trim());
                Intent intent = new Intent(Intent.ACTION_DIAL);
                //Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse(uri));
                startActivity(intent);
            } else {

            }
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(getApplicationContext(), "Activity is not found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mFirebaseRemoteConfig != null) {
            setUpConfiguration();
        }
    }

    private void setUpConfiguration() {
        FirebaseRemoteConfig mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        mFirebaseRemoteConfig.setConfigSettingsAsync(new FirebaseRemoteConfigSettings.Builder()

                .build());
        HashMap<String, Object> defaults = new HashMap<>();
        defaults.put("AppVersion", "2.08");
        mFirebaseRemoteConfig.setDefaultsAsync(defaults);

        final Task<Void> fetch = mFirebaseRemoteConfig.fetch(0);
        fetch.addOnSuccessListener(STrado_Dashboard.this, new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                mFirebaseRemoteConfig.activate();
                String remoteAppVer = mFirebaseRemoteConfig.getString("AppVersion");
                String appVer = null;
                try {
                    appVer = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }

                if (appVer != null) {
                    if (Float.parseFloat(appVer) < Float.parseFloat(remoteAppVer)) {
                        showUpdateDialog(remoteAppVer);
                    }

                }
            }
        });
    }

    protected void showUpdateDialog(String remoteAppVer) {
        AlertDialog.Builder builder = new AlertDialog.Builder(STrado_Dashboard.this);
        builder.setTitle(getResources().getString(R.string.title_update));
        builder.setMessage(getResources().getString(R.string.update_update) + " " + "- " + remoteAppVer + " " + getResources().getString(R.string.update_update1));


        builder.setPositiveButton(getResources().getString(R.string.update), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String appPackageName = getPackageName(); // getPackageName() from Context or Activity object
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
                } catch (android.content.ActivityNotFoundException anfe) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
                }
            }
        });
        builder.setNegativeButton(getResources().getString(R.string.cancels), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();

// Prevent dismissing by tapping outside or pressing back button
        dialog.setCanceledOnTouchOutside(false);  // Don't close the dialog if user taps outside
        dialog.setCancelable(false);
        dialog.show();
    }


}
