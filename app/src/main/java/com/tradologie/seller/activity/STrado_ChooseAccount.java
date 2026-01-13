package com.tradologie.supplier.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;





import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;



import androidx.recyclerview.widget.RecyclerView;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;



import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.STrado_AccountRecycler;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.interfaces.ItemClickListener;
import com.tradologie.supplier.other.AccountData;
import com.tradologie.supplier.other.SimpleDividerItemDecoration;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;

import java.util.ArrayList;

public class STrado_ChooseAccount extends AppCompatActivity implements ItemClickListener {

    private Toolbar mActionBar;
    TextView toolBarTitle;
    RecyclerView rvAccountList;
    STrado_AccountRecycler adapter;
    ImageView imgSelectAccount;
    ArrayList<AccountData> accountList;
    STradoDB sTradoDB;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_account);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));
        mActionBar = (Toolbar) findViewById(R.id.toolbars);
        if (mActionBar != null) {
            setSupportActionBar(mActionBar);
        }
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setElevation(5);
        getSupportActionBar().setHomeButtonEnabled(true);


        mActionBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        toolBarTitle = (TextView) mActionBar.findViewById(R.id.toolbar_title);
        toolBarTitle.setText("Select Account");
        Utils.setFonts(STrado_ChooseAccount.this, toolBarTitle);
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        View im1 = mActionBar.findViewById(R.id.action_logo);
        im1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                back();
            }
        });

        View addAccount = mActionBar.findViewById(R.id.img_AddAuction);
        addAccount.setVisibility(View.VISIBLE);
        addAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent addAccount = new Intent(STrado_ChooseAccount.this, STrado_Login.class);
                startActivity(addAccount);
            }
        });
        sTradoDB = new STradoDB(this);
        rvAccountList = (RecyclerView) findViewById(R.id.rvAccountList);
        rvAccountList.addItemDecoration(new SimpleDividerItemDecoration(this));
        LinearLayoutManager llm = new LinearLayoutManager(this);
        rvAccountList.setLayoutManager(llm);
       // rvAccountList.setHasFixedSize(true);

        int countSupplier = sTradoDB.countSupplier();
        if (countSupplier > 0) {
            accountList = sTradoDB.getAccountDetails();
            adapter = new STrado_AccountRecycler(STrado_ChooseAccount.this, accountList);
            rvAccountList.setAdapter(adapter);
            adapter.setClickListener(this);
        } else {
            return;
        }

    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }

    @Override
    public void onClick(View view, int position) {
        if (sTradoDB.countSupplier() > 0) {
            sTradoDB.updateCheckedStatus("false", "true");
            sTradoDB.updateCheckedStatusByID(accountList.get(position).getVendorID());
        }
        if (sharedPreferences.getString("ComingFrom", "").equalsIgnoreCase("Dashboard")) {
            SharedPreferences sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt("caseNumber", 101);
            editor.commit();
            Intent dasboard = new Intent(STrado_ChooseAccount.this, STrado_Dashboard.class);
            dasboard.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(dasboard);
        } else {

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("UserID", accountList.get(position).getUserID());
            editor.commit();
            Intent inti = new Intent();
            setResult(1, inti);
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        back();
    }

    public void back() {
        Intent inti = new Intent();
        setResult(0, inti);
        finish();
    }
}