package com.tradologie.supplier.adapter;

import android.content.Context;
import android.util.SparseArray;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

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

/**
 * PagerAdapter for ViewPager using AndroidX
 */
public class PagerAdapter extends FragmentStatePagerAdapter {

    private SparseArray<Fragment> registeredFragments = new SparseArray<>();

    private int tabCount;
    private String[] mTitles;
    private Context mContext;

    // Constructor
    public PagerAdapter(@NonNull FragmentManager fm, int behavior, int tabCount, String[] titles, Context context) {
        super(fm, behavior); // Use behavior for AndroidX
        this.tabCount = tabCount;
        this.mTitles = titles;
        this.mContext = context;
    }

    @Override
    public Fragment getItem(int position) {
        // Return the correct fragment for each tab
        switch (position) {
            case 0:
                return LoginControl.newInstance();
            case 1:
                return Information.newInstance();
            case 2:
                return MembershipType.newInstance();
            case 3:
                return CompanyDetails.newInstance();
            case 4:
                return Documents.newInstance();
            case 5:
                return Authorized_Person.newInstance();
            case 6:
                return LegalDocuments.newInstance();
            case 7:
                return BankDetails.newInstance();
            case 8:
                return SellingLocation.newInstance();
            case 9:
                return BulkRetail.newInstance();
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return tabCount;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return mTitles[position];
    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        Fragment fragment = (Fragment) super.instantiateItem(container, position);
        registeredFragments.put(position, fragment);
        return fragment;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        registeredFragments.remove(position);
        super.destroyItem(container, position, object);
    }

    public Fragment getRegisteredFragment(int position) {
        return registeredFragments.get(position);
    }
}
