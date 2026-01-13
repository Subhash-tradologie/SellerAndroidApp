package com.tradologie.supplier.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.Preference.OnPreferenceClickListener;
import android.preference.PreferenceFragment;
import android.preference.SwitchPreference;
import android.provider.Settings;
import android.widget.Toast;

import com.tradologie.supplier.R;


public class UserPrefsFragment extends PreferenceFragment implements OnSharedPreferenceChangeListener {

    private Preference applicationmenuoption;
    private Preference ratemenuoption;
    private Preference feedbackmenuoption;
    private Preference deviceID;
    private String versionName;
    private String deviceId;
    SwitchPreference accountList;
    SwitchPreference activityList;
    SharedPreferences sharedPreferences;
    @Override
    public void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
        addPreferencesFromResource(R.xml.preferences);
        sharedPreferences = getActivity().getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        try {
            versionName = getActivity().getPackageManager().getPackageInfo(getActivity().getPackageName(), 0).versionName;
            deviceId = Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }



        applicationmenuoption = (Preference) findPreference("applicationmenu");
        applicationmenuoption.setSummary(versionName);

        deviceID = findPreference("deviceId");
        deviceID.setSummary(deviceId);

        ratemenuoption = (Preference) findPreference("ratemenu");
        ratemenuoption.setOnPreferenceClickListener(new OnPreferenceClickListener() {
            @SuppressWarnings("deprecation")
            public boolean onPreferenceClick(Preference preference) {
                String appPackageName = getActivity().getPackageName();
                Intent marketIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName));
                marketIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                startActivity(marketIntent);
                return true;
            }
        });

        feedbackmenuoption = (Preference) findPreference("feedbackmenu");
        feedbackmenuoption.setOnPreferenceClickListener(new OnPreferenceClickListener() {
            public boolean onPreferenceClick(Preference preference) {

                Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", getResources().getString(R.string.email), null));
                intent.putExtra(Intent.EXTRA_SUBJECT, "Tradologie Feedback");
                try {
                    startActivity(Intent.createChooser(intent, "Complete Action Using"));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(getActivity(), "Sorry! There are no email clients installed.", Toast.LENGTH_SHORT).show();
                }

                return true;
            }
        });

    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {

    }

    @Override
    public void onResume() {
        super.onResume();
    }


}
