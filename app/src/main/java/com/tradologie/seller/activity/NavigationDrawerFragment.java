package com.tradologie.supplier.activity;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;


import androidx.fragment.app.FragmentTransaction;



import androidx.drawerlayout.widget.DrawerLayout;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;



import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.tradologie.supplier.R;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.fragment.Notification_Dashboard;
import com.tradologie.supplier.interfaces.Information;
import com.tradologie.supplier.interfaces.ItemClickListener;
import com.tradologie.supplier.other.SimpleDividerItemDecoration;

import java.util.ArrayList;
import java.util.List;


/**
 * A simple {@link Fragment} subclass.
 */
public class NavigationDrawerFragment extends Fragment implements ItemClickListener {

    private RecyclerView recycler_View;
    private NavigationAdapter adapter;
    private ActionBarDrawerToggle mDrawerToggle;
    private DrawerLayout mDrawerLayout;
    private View container;
    TextView txtSupplierName;

    private int caseNumber;
    private SharedPreferences sharedPreferences;
    STradoDB stradoDB;
    String emailID;
    String supplierName;

    LinearLayout layoutAddAccount;
    LinearLayout layoutManageAccount;

    @Override
    public void onCreate(Bundle savedInstanceState) {
          super.onCreate(savedInstanceState);  
        stradoDB = new STradoDB(getActivity());
        supplierName = stradoDB.getSupplierName();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View layout = inflater.inflate(R.layout.navigation_drawer, container, false);

        recycler_View = (RecyclerView) layout.findViewById(R.id.drawer_list);
        recycler_View.addItemDecoration(new SimpleDividerItemDecoration(getActivity()));
        adapter = new NavigationAdapter(getActivity(), getData());
        recycler_View.setAdapter(adapter);
        adapter.setClickListener(this);
        recycler_View.setLayoutManager(new LinearLayoutManager(getActivity()));
        return layout;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        layoutAddAccount = (LinearLayout) view.findViewById(R.id.layoutAddAccount);
        layoutManageAccount = (LinearLayout) view.findViewById(R.id.layoutManageAccount);
    }

    public List<Information> getData() {
        ArrayList<Information> data = new ArrayList<>();
        int[] icons = {R.drawable.dashboard, R.drawable.negotiation_list, R.drawable.order_history, R.drawable.nav_myaccount, R.drawable.my_account, R.drawable.nav_notification, R.drawable.share, R.drawable.settings
                , R.drawable.about_us, R.drawable.privacy_policy, R.drawable.trade_policy, R.drawable.escrow, R.drawable.terms_use, R.drawable.account_details
                , R.drawable.contact_us, R.drawable.logout};
        String[] titles = {getResources().getString(R.string.dashboard), getResources().getString(R.string.negotiation), getResources().getString(R.string.negotiation_order_history), "My Accounts", getResources().getString(R.string.accounts), "Notifications",getResources().getString(R.string.share), getResources().getString(R.string.setting),
                getResources().getString(R.string.aboutUs), getResources().getString(R.string.privacyPolicy), getResources().getString(R.string.TradePolicy),
                getResources().getString(R.string.Escrow), getResources().getString(R.string.termsOfUse), getResources().getString(R.string.AccountDetails),
                getResources().getString(R.string.ContactTradologie), getResources().getString(R.string.logout)};
        for (int i = 0; i < titles.length && i < icons.length; i++) {
            Information current = new Information();
            current.title = titles[i];
            current.iconId = icons[i];
            data.add(current);
        }
        return data;
    }

    public void setUp(int ID, final DrawerLayout drawerLayout, final Toolbar toolbar) {
        container = getActivity().findViewById(R.id.navigation_drawer);
        mDrawerLayout = drawerLayout;
        mDrawerToggle = new ActionBarDrawerToggle(getActivity(), drawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close) {

            @Override
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
                getActivity().invalidateOptionsMenu();

            }

            @Override
            public void onDrawerClosed(View drawerView) {
                super.onDrawerClosed(drawerView);
                getActivity().invalidateOptionsMenu();
            }

            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {
                super.onDrawerSlide(drawerView, slideOffset);
                getActivity().invalidateOptionsMenu();
            }
        };
        mDrawerLayout.setDrawerListener(mDrawerToggle);
        mDrawerLayout.post(new Runnable() {
            @Override
            public void run() {
                mDrawerToggle.syncState();
            }
        });
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        boolean drawerOpen = false;
    }


    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        sharedPreferences = getActivity().getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        caseNumber = sharedPreferences.getInt("caseNumber", Integer.valueOf(getResources().getString(R.string.defaultcasevalue)));


        txtSupplierName = (TextView) getActivity().findViewById(R.id.txtSupplierName);
        txtSupplierName.setText(supplierName);


        if (savedInstanceState == null) {
            if (caseNumber == 0) {
                displayView(0);
            } else {
                displayView(caseNumber);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("caseNumber", Integer.valueOf(getResources().getString(R.string.defaultcasevalue)));
                editor.commit();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        recycler_View.setRecyclerListener(new RecyclerView.RecyclerListener() {
            @Override
            public void onViewRecycled(RecyclerView.ViewHolder holder) {

            }
        });

        int countSupplier = stradoDB.countSupplier();
        if (countSupplier == 1) {
            layoutAddAccount.setVisibility(View.VISIBLE);
        } else if (countSupplier > 1) {
            layoutManageAccount.setVisibility(View.VISIBLE);
        }
        layoutAddAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent loginIntent = new Intent(getActivity(), STrado_Login.class);
                startActivity(loginIntent);
            }
        });

        layoutManageAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("ComingFrom", "Dashboard");
                editor.commit();
                Intent loginIntent = new Intent(getActivity(), STrado_ChooseAccount.class);
                startActivity(loginIntent);
            }
        });
    }

    @Override
    public void onClick(View view, int position) {
        displayView(position);
    }

    private void displayView(int position) {
        Fragment fragment = null;
        switch (position) {
            case 0:
                fragment = new Notification_Dashboard();
                FragmentManager fragmentManager = getFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.replace(R.id.frame_container, fragment);
                fragmentTransaction.commit();

                /*if(sharedPreferences.getString("ComingFrom","").equalsIgnoreCase("Dashboard")){
                    mDrawerLayout.openDrawer(Gravity.LEFT);
                }else {
                    mDrawerLayout.closeDrawers();
                }*/
                mDrawerLayout.closeDrawers();
                break;
            case 1:
                Intent auctionList = new Intent(getActivity(), STradoNegotiationList.class);
                startActivity(auctionList);
                break;
            case 2:
                Intent auctionOrderHistory = new Intent(getActivity(), STrado_OrderHistory.class);
                startActivity(auctionOrderHistory);
                break;

            case 3:
                Intent myaccount = new Intent(getActivity(), My_Accounts.class);
                startActivity(myaccount);
                break;
            case 4:
                Intent invoiceAccount = new Intent(getActivity(), STrado_InvoiceList.class);
                startActivity(invoiceAccount);
                break;

            case 5:
                Intent notificationIntent =new Intent(getActivity(), STrado_Notification.class);
                startActivity(notificationIntent);
                break;
            case 6:
                shareApp();
                mDrawerLayout.closeDrawers();
                break;
            case 7:
                Intent settingsintent = new Intent(getActivity(), Strado_Settings.class);
                startActivity(settingsintent);
                break;
            case 8:
                Intent aboutIntent = new Intent(getActivity(), STrado_AboutTradologie.class);
                startActivity(aboutIntent);
                break;
            case 9:
                Intent privacyPolicy = new Intent(getActivity(), STrado_PrivacyPolicy.class);
                startActivity(privacyPolicy);
                break;

            case 10:
                Uri uriTradePolicy = Uri.parse("https://tradologie.com/lp/trade-policy.html");
                Intent intentTradePolicy = new Intent(Intent.ACTION_VIEW, uriTradePolicy);
                startActivity(intentTradePolicy);
                break;

            case 11:
                Uri uriEscrow = Uri.parse("https://tradologie.com/lp/escrow.html");
                Intent intentEscrow = new Intent(Intent.ACTION_VIEW, uriEscrow);
                startActivity(intentEscrow);
                break;
            case 12:
                Intent termsofUse = new Intent(getActivity(), STrado_TermsOfUse.class);
                startActivity(termsofUse);
                break;
            case 13:
                Intent accountIntent = new Intent(getActivity(), STrado_AccountDetails.class);
                startActivity(accountIntent);
                break;

            case 14:
                Intent contactIntent = new Intent(getActivity(), STrado_ContactTradologie.class);
                startActivity(contactIntent);
                break;

            case 15:
                alertDialogLogout();
                mDrawerLayout.closeDrawers();
                break;

            case 101:
                fragment = new Notification_Dashboard();
                gotoActivity(fragment);
                break;

            default:
                break;
        }

    }

    private void aboutUs() {
        Toast.makeText(getActivity(), " Coming Soon...", Toast.LENGTH_LONG).show();
    }

    private void alertDialogLogout() {
        new AlertDialog.Builder(getActivity())
                .setTitle(getResources().getString(R.string.main_logout))
                .setMessage(getResources().getString(R.string.main_logoutconfimation))
                .setNegativeButton(android.R.string.no, null)
                .setPositiveButton(getResources().getString(R.string.main_yes), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface arg0, int arg1) {
                        gotoLoginActivity();
                    }
                }).create().show();
    }

    private void shareApp() {
        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        sharingIntent.setType("text/plain");
        sharingIntent.putExtra(Intent.EXTRA_SUBJECT, getResources().getString(R.string.share_subject_text));
        String shareBody = getResources().getString(R.string.share_url_playstore);
        sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(sharingIntent, getResources().getString(R.string.share_header)));
    }

    public void gotoLoginActivity() {
        // stradoDB.deleteUserDetails();
        stradoDB.deleteActiveAccount("true");

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("loginStatus", false);
        editor.commit();

        Intent intent = new Intent(getActivity(), STrado_Login.class);
        startActivity(intent);
        getActivity().finish();
    }

    private void gotoActivity(Fragment frag) {
        FragmentManager fragmentManager = getFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_container, frag);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
        toggle();
    }

    public void toggle() {
        if (mDrawerLayout.isDrawerOpen(Gravity.LEFT)) {
            mDrawerLayout.closeDrawer(Gravity.LEFT);
        } else {
            mDrawerLayout.openDrawer(Gravity.LEFT);
        }
    }
}
