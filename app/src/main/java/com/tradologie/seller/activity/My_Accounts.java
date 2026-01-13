package com.tradologie.supplier.activity;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import com.google.android.material.tabs.TabLayout;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.tradologie.supplier.R;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.fragment.Authorized_Person;
import com.tradologie.supplier.fragment.BankDetails;
import com.tradologie.supplier.fragment.BulkRetail;
import com.tradologie.supplier.fragment.CompanyDetails;
import com.tradologie.supplier.fragment.Documents;
import com.tradologie.supplier.fragment.Information;
import com.tradologie.supplier.fragment.LegalDocuments;
import com.tradologie.supplier.fragment.LoginControl;
import com.tradologie.supplier.fragment.MembershipType;
import com.tradologie.supplier.fragment.SellingLocation;
import com.tradologie.supplier.other.InterchangedTab;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by android on 04/05/18.
 */

public class My_Accounts extends AppCompatActivity {

    Toolbar mActionBar;
    TextView toolBarTitle;
    TabLayout tabLayout;
    STradoDB sTradoDB;
    List<String> containList;
    public static InterchangedTab interchangedTab;
    private static final int TIME_DELAY = 2000;
    private static long back_pressed;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
          super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.my_accounts);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Your custom logic here
                if (sTradoDB.getRegistrationStatus().equalsIgnoreCase("Complete") ||
                        sTradoDB.getRegistrationStatus().equalsIgnoreCase("BANKDETAILS")) {
                    Intent intent = new Intent(My_Accounts.this, STrado_Dashboard.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
                        finish();
                    } else {
                        Toast.makeText(getBaseContext(), "Press once again to exit!", Toast.LENGTH_SHORT).show();
                    }
                    back_pressed = System.currentTimeMillis();
                }
            }
        });

        mActionBar = (Toolbar) findViewById(R.id.toolbar);
        if (mActionBar != null) {
            setSupportActionBar(mActionBar);
        }
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        // getSupportActionBar().setElevation();
        getSupportActionBar().setHomeButtonEnabled(true);

        sTradoDB = new STradoDB(this);

        mActionBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sTradoDB.getRegistrationStatus().equalsIgnoreCase("Complete") || sTradoDB.getRegistrationStatus().equalsIgnoreCase("BANKDETAILS")) {
                    Intent intent = new Intent(My_Accounts.this, STrado_Dashboard.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
                        finish();
                    } else {
                        Toast.makeText(getBaseContext(), "Press once again to exit!", Toast.LENGTH_SHORT).show();
                    }
                    back_pressed = System.currentTimeMillis();
                }
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText(getResources().getString(R.string.myAccount));
        Utils.setFonts(My_Accounts.this, toolBarTitle);

        tabLayout = (TabLayout) findViewById(R.id.tabs);
        setupTabLayout();
        bindWidgetsWithAnEvent();

        setSelectedTab("0", false);

        interchangedTab = new InterchangedTab() {
            @Override
            public void replaceTab(int pos) {
                setCurrentTabFragment(pos);
            }
        };

    }

    private boolean setSelectedTab(String index, boolean rootFrom) {
        String registrationStatus = sTradoDB.getRegistrationStatus();
        switch (registrationStatus.toUpperCase()) {
            case "BASIC":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("8");
                    containList.add("9");
                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(1);
                }
                break;

            case "MEMBERSHIPTYPE":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("3");
                    containList.add("8");
                    containList.add("9");

                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(3);
                }
                break;

            case "COMPANY DETAIL":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("3");
                    containList.add("4");
                    containList.add("8");
                    containList.add("9");
                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(4);
                }
                break;

            case "SELLERDOCS":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("3");
                    containList.add("4");
                    containList.add("5");
                    containList.add("8");
                    containList.add("9");

                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(5);
                }
                break;

            case "AUTHORIZEDPERSON":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("3");
                    containList.add("4");
                    containList.add("5");
                    containList.add("6");
                    containList.add("7");
                    containList.add("8");
                    containList.add("9");
                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(6);
                }
                break;

            case "LEGALDOCS":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("3");
                    containList.add("4");
                    containList.add("5");
                    containList.add("6");
                    containList.add("7");
                    containList.add("8");
                    containList.add("9");
                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(7);
                }
                break;

            case "BANKDETAILS":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("3");
                    containList.add("4");
                    containList.add("5");
                    containList.add("6");
                    containList.add("7");
                    containList.add("8");
                    containList.add("9");
                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(8);
                }

                break;

            case "COMPLETE":
                if (rootFrom) {
                    containList = new ArrayList<>();
                    containList.add("0");
                    containList.add("1");
                    containList.add("2");
                    containList.add("3");
                    containList.add("4");
                    containList.add("5");
                    containList.add("6");
                    containList.add("7");
                    containList.add("8");
                    containList.add("9");
                    if (containList.contains(index)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    setCurrentTabFragment(1);
                }

                break;

            default:
                break;

        }
        return true;
    }

    private void setupTabLayout() {
        tabLayout.addTab(tabLayout.newTab().setText("Login Control"));
        tabLayout.addTab(tabLayout.newTab().setText("Information"));
        tabLayout.addTab(tabLayout.newTab().setText("Membership Type"));
        tabLayout.addTab(tabLayout.newTab().setText("Company Details"));
        tabLayout.addTab(tabLayout.newTab().setText("Documents"));
        tabLayout.addTab(tabLayout.newTab().setText("Authorized Person"));
        tabLayout.addTab(tabLayout.newTab().setText("Legal Documents"));
        tabLayout.addTab(tabLayout.newTab().setText("Bank Details"));
        tabLayout.addTab(tabLayout.newTab().setText("Selling Location"));
        tabLayout.addTab(tabLayout.newTab().setText("Bulk Retail"));
    }

    private void bindWidgetsWithAnEvent() {
        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                boolean status = setSelectedTab(String.valueOf(tab.getPosition()), true);
                if (status) {
                    setCurrentTabFragment(tab.getPosition());
                } else {
                    setSelectedTab("0", false);
                    disabledTabAlert();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }


    private void setCurrentTabFragment(int tabPosition) {
        switch (tabPosition) {
            case 0:
                replaceFragment(new LoginControl());
                handelTabs(0);
                break;
            case 1:
                replaceFragment(new Information());
                handelTabs(1);
                break;
            case 2:
                replaceFragment(new MembershipType());
                handelTabs(2);
                break;
            case 3:
                replaceFragment(new CompanyDetails());
                handelTabs(3);
                break;
            case 4:
                replaceFragment(new Documents());
                handelTabs(4);
                break;
            case 5:
                replaceFragment(new Authorized_Person());
                handelTabs(5);
                break;
            case 6:
                replaceFragment(new LegalDocuments());
                handelTabs(6);
                break;
            case 7:
                replaceFragment(new BankDetails());
                handelTabs(7);
                break;
            case 8:
                replaceFragment(new SellingLocation());
                handelTabs(8);
                break;
            case 9:
                replaceFragment(new BulkRetail());
                handelTabs(9);
                break;
            default:
                break;

        }
    }

    private void handelTabs(final int pos) {
        new Handler().postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        //tabLayout.setScrollX(tabLayout.getWidth());
                        tabLayout.getTabAt(pos).select();

                    }
                }, 100);

    }

    public void replaceFragment(Fragment fragment) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.frame_container, fragment);
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commit();
    }

    private void disabledTabAlert() {
        String tabMessage = getTabName(sTradoDB.getRegistrationStatus());
        new AlertDialog.Builder(My_Accounts.this)
                .setTitle("Alert?")
                .setMessage(tabMessage)
                .setNegativeButton("Close", null)
                .show();
    }

    private String getTabName(String tabName) {
        String tabMessage = "";

        switch (tabName.toUpperCase()) {
            case "BASIC":
                tabMessage = "To continue next step please complete the Membership Type details.";
                break;

            case "MEMBERSHIPTYPE":
                tabMessage = "To continue next step please complete the Company details.";
                break;

            case "COMPANY DETAIL":
                tabMessage = "To continue next step please complete the Seller Documents details.";
                break;

            case "SELLERDOCS":
                tabMessage = "To continue next step please complete the Authorized Person details.";
                break;

            case "AUTHORIZEDPERSON":
                tabMessage = "To continue next step please complete the Legal Documents details.";
                break;

            case "BANKDETAILS":
                tabMessage = "To continue next step please complete the Bank details.";
                break;

            default:
                break;

        }
        return tabMessage;
    }

//    @Override
//    public boolean onKeyDown(int keyCode, KeyEvent event) {
//        if (event.getAction() == KeyEvent.ACTION_DOWN) {
//            if (keyCode == KeyEvent.KEYCODE_BACK) {
//                if (sTradoDB.getRegistrationStatus().equalsIgnoreCase("Complete") || sTradoDB.getRegistrationStatus().equalsIgnoreCase("BANKDETAILS")) {
//                    Intent intent = new Intent(My_Accounts.this, STrado_Dashboard.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
//                    finish();
//                } else {
//                    if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
//                        finish();
//                    } else {
//                        Toast.makeText(getBaseContext(), "Press once again to exit!", Toast.LENGTH_SHORT).show();
//                    }
//                    back_pressed = System.currentTimeMillis();
//                }
//                return true;
//            }
//        }
//        return false;
//    }



    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.logout, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            alertDialogLogout();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }

    }
    private void alertDialogLogout() {
        new android.app.AlertDialog.Builder(My_Accounts.this)
                .setTitle(getResources().getString(R.string.main_logout))
                .setMessage(getResources().getString(R.string.main_logoutconfimation))
                .setNegativeButton(android.R.string.no, null)
                .setPositiveButton(getResources().getString(R.string.main_yes), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface arg0, int arg1) {
                        gotoLoginActivity();
                    }
                }).create().show();
    }

    public void gotoLoginActivity() {
        // stradoDB.deleteUserDetails();
        sTradoDB.deleteActiveAccount("true");

        SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("loginStatus", false);
        editor.commit();
        Intent intent = new Intent(My_Accounts.this, STrado_Login.class);
        startActivity(intent);
        finish();
    }
}
