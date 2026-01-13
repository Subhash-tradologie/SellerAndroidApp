package com.tradologie.supplier.activity;

import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;





import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;



import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import com.tradologie.supplier.R;
import com.tradologie.supplier.other.Utils;
import com.tradologie.supplier.utils.CommonUtils;

public class STrado_TermsOfUse extends AppCompatActivity {

    private Toolbar mActionBar;
    TextView toolBarTitle;
    WebView webTerms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        overridePendingTransition(R.anim.transition_push_left_enter, R.anim.transition_push_left_exit);
        setContentView(R.layout.strado_termsofuse);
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
        toolBarTitle.setText(getResources().getString(R.string.termsOfUse));
        Utils.setFonts(STrado_TermsOfUse.this, toolBarTitle);

        View im1 = mActionBar.findViewById(R.id.action_logo);
        im1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });

        webTerms = (WebView) findViewById(R.id.webTerms);
        webTerms.setWebViewClient(new WebViewClient());
        webTerms.getSettings().setJavaScriptEnabled(true);
        webTerms.loadUrl("file:///android_asset/termsofuse.html");
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.transition_push_right_enter, R.anim.transition_push_right_exit);
    }
}