package com.tradologie.supplier.activity;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.PagerAdapter;
import com.tradologie.supplier.utils.CommonUtils;

public class My_Account extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView toolBarTitle;
    private TabLayout tabLayout;
    private ViewPager mViewPager;
    private PagerAdapter adapter;
    private int mPagerPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
          super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.myaccounts);
        CommonUtils.applySafeArea(findViewById(android.R.id.content));

        // Toolbar setup
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setHomeButtonEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Account");
        }

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // ViewPager and TabLayout setup
        mViewPager = findViewById(R.id.viewpager);
        tabLayout = findViewById(R.id.tabs);

        setupViewPager();
    }

    private void setupViewPager() {
        String[] titles = {
                "Login Control", "Information", "Membership Type", "Company Details",
                "Documents", "Authorized Person", "Legal Documents", "Bank Details",
                "Selling Location", "Bulk Retail"
        };

        adapter = new PagerAdapter(
                getSupportFragmentManager(),
                androidx.fragment.app.FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                titles.length,
                titles,
                this
        );

        mViewPager.setAdapter(adapter);
        tabLayout.setupWithViewPager(mViewPager);
        mViewPager.setOffscreenPageLimit(1);
        mPagerPosition = tabLayout.getSelectedTabPosition();

        // Optional: ViewPager page change listener
        mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) { }

            @Override
            public void onPageSelected(int position) { }

            @Override
            public void onPageScrollStateChanged(int state) { }
        });

        // Optional: Tab selection listener
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) { }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }
}
