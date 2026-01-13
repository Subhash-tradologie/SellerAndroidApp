package com.tradologie.supplier.fragment;


import android.content.Context;
import android.preference.PreferenceCategory;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.tradologie.supplier.R;


public class UserPreferenceCategory extends PreferenceCategory {

    public UserPreferenceCategory(Context context) {
        super(context);
    }

    public UserPreferenceCategory(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public UserPreferenceCategory(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        // And it's just a TextView!
        TextView categoryTitle = (TextView) super.onCreateView(parent);
        categoryTitle.setTextColor(parent.getResources().getColor(R.color.mdtp_accent_color));

        return categoryTitle;
    }
}
