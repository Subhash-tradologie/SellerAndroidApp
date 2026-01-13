package com.tradologie.supplier.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;



import androidx.appcompat.widget.AppCompatSpinner;


import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.My_Accounts;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.TimeZones;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;


public class CompanyDetails extends Fragment implements DatePickerDialog.OnDateSetListener, View.OnClickListener {

    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    STradoDB sTradoDB;
    String Token;
    String VenderID;
    JSONArray details;
    ProgressDialog dialog;
    CustomSwipeRefresh mSwipeRefreshLayout;

    String[] companyType;
    String CompanyTypeName = "";

    private ArrayList<TimeZones> timeZoneList;
    private ArrayList<CountryModel> countryList;
    private ArrayList<StateModel> stateList;
    private ArrayList<CityModel> cityList;
    private ArrayList<AreaModel> areaList;

    String VendorCode;
    String CountryID;
    String AreaIDs;
    String StateID;
    String CityID;
    String SellerTimeZone;

    private LinearLayout layoutDate;
    private TextView txtDate;

    private EditText editCompanyName;
    private EditText editBrandName;
    private EditText editPanNo;
    private EditText editGSTN;
    private EditText editZipCode;
    private EditText editAddress;
    private EditText editCountryOther;
    private EditText editISD;
    private EditText editStateOther;
    private EditText editCityOther;
    private EditText editSTD;
    private EditText editAreaOther;

    private AppCompatSpinner spinnerCompanyType;
    private AppCompatSpinner spinnerTimeZone;
    private AppCompatSpinner spinnerCountry;
    private AppCompatSpinner spinnerState;
    private AppCompatSpinner spinnerCity;
    private AppCompatSpinner spinnerArea;

    private Button btnSubmit;
    boolean editModeCase = true;

    String CompnayType = "";
    String TimeZonesID = "";
    String State = "";
    String Country = "";
    String City = "";
    String AreaID = "0";

    Activity activity;


    public static CompanyDetails newInstance() {
        Bundle args = new Bundle();
        CompanyDetails fragment = new CompanyDetails();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        activity = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_company_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);
        layoutDate = view.findViewById(R.id.layoutDate);
        layoutDate.setOnClickListener(this);
        txtDate = view.findViewById(R.id.txtDate);
        editCompanyName = view.findViewById(R.id.editCompanyName);
        editBrandName = view.findViewById(R.id.editBrandName);
        editPanNo = view.findViewById(R.id.editPanNo);
        editGSTN = view.findViewById(R.id.editGSTN);
        editAddress = view.findViewById(R.id.editAddress);
        editZipCode = view.findViewById(R.id.editZipCode);
        editCountryOther = view.findViewById(R.id.editCountryOther);
        editISD = view.findViewById(R.id.editISD);
        editStateOther = view.findViewById(R.id.editStateOther);
        editCityOther = view.findViewById(R.id.editCityOther);
        editSTD = view.findViewById(R.id.editSTD);
        editAreaOther = view.findViewById(R.id.editAreaOther);

        spinnerCompanyType = view.findViewById(R.id.spinnerCompanyType);
        spinnerTimeZone = view.findViewById(R.id.spinnerTimeZone);
        spinnerCountry = view.findViewById(R.id.spinnerCountry);
        spinnerState = view.findViewById(R.id.spinnerState);
        spinnerCity = view.findViewById(R.id.spinnerCity);
        spinnerArea = view.findViewById(R.id.spinnerArea);

        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);

        mSwipeRefreshLayout = (CustomSwipeRefresh) view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getCompanyDetails();
            }
        });

        getCompanyDetails();
    }


    private void getCompanyDetails() {
        if (activity != null && isAdded()) {
            mSwipeRefreshLayout.setRefreshing(true);
            final RequestParams requestParams = new RequestParams();
            String uploadWebsite = SessionManager.TradoAPI + "CompanyDetails";
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            requestParams.put("Token", Token);
            requestParams.put("VendorID", VenderID);

            client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {

                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");

                            String RegistrationStatus = response.getString("RegistrationStatus");
                            sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                try {
                                    JSONObject c = response.getJSONObject(TAG_DETAIL);

                                    VendorCode = c.getString("VendorCode");
                                    String VendorName = c.getString("VendorName");
                                    String VendorShortName = c.getString("VendorShortName");
                                    String CompanyName = c.getString("CompanyName");
                                    String CompanyPANNo = c.getString("CompanyPANNo");
                                    String GSTIN = c.getString("CompanyIEC");
                                    String Address = c.getString("Address");
                                    String DateOfIncorporation = c.getString("DateOfIncorporation");
                                    String ZipCode = c.getString("ZipCode");

                                    CompanyTypeName = c.getString("CompanyType");
                                    SellerTimeZone = c.getString("SellerTimeZone");
                                    CountryID = c.getString("CountryID");
                                    StateID = c.getString("StateID");
                                    CityID = c.getString("CityID");
                                    AreaIDs = c.getString("AreaID");
                                    setData(VendorShortName, CompanyName, CompanyPANNo, GSTIN, Address, DateOfIncorporation, ZipCode);

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }

                            if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                                mSwipeRefreshLayout.setRefreshing(false);
                            }

                            getCompanyType();

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                            mSwipeRefreshLayout.setRefreshing(false);
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();

                    }
                }

            });
        }
    }

    private void setData(String vendorShortName, String companyName, String companyPANNo, String gstin, String address, String dateOfIncorporation, String zipCode) {

        editCompanyName.setText(companyName);
        editBrandName.setText(vendorShortName);
        editPanNo.setText(companyPANNo);
        editGSTN.setText(gstin);
        editZipCode.setText(zipCode);
        editAddress.setText(address);

        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH);
        DateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");

        try {
            Date dates = inputFormat.parse(dateOfIncorporation);
            txtDate.setText(String.valueOf(outputFormat.format(dates)));

        } catch (Exception e) {
            e.printStackTrace();
        }


    }


    @Override
    public void onClick(View v) {

        if (v.getId() == R.id.layoutDate) {
            showStartDate();
        } else if (v.getId() == R.id.btnSubmit) {
            submitData();
        }

    }

    private void submitData() {

        if (!validate()) {
            return;
        }

        String convertDate = txtDate.getText().toString();
        if (convertDate.isEmpty()) {
            messageToast("Select Incorporation Date");
            return;
        }


        if (CompnayType.isEmpty()) {
            messageToast("Select Company type");
            return;
        }

        if (TimeZonesID.isEmpty()) {
            messageToast("Select Country Time Zone");
            return;
        }

        if (AreaID.equalsIgnoreCase("0")) {
            if (!validateOtherField()) {
                return;
            }
        }

        String companyName = editCompanyName.getText().toString().trim();
        String brandName = editBrandName.getText().toString().trim();
        String panNo = editPanNo.getText().toString().trim();
        String GSTIN = editGSTN.getText().toString().trim();
        String Address = editAddress.getText().toString().trim();

        String incorporationDate = "";

        DateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH);
        DateFormat outputFormat = new SimpleDateFormat("MM/dd/yyyy");

        try {
            Date dates = inputFormat.parse(convertDate);
            incorporationDate = outputFormat.format(dates);

        } catch (Exception e) {
            e.printStackTrace();
        }

        /*Other fieled */
        String countryName = editCountryOther.getText().toString().trim();
        String countryCode = editISD.getText().toString().trim();
        String stateName = editStateOther.getText().toString().trim();
        String cityName = editCityOther.getText().toString().trim();
        String cityCode = editSTD.getText().toString().trim();
        String areaName = editAreaOther.getText().toString().trim();
        String zipCode = editZipCode.getText().toString().trim();

        final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
        progressDialog.show();

        String uploadUrl = SessionManager.TradoAPI + "UpdateCompanyDetails";
        RequestParams params = new RequestParams();
        AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
        client.setMaxRetriesAndTimeout(15, 1500);
        client.setTimeout(30000);
        params.put("Token", Token);
        params.put("VendorID", VenderID);
        params.put("VendorCode", VendorCode);
        params.put("VendorShortName", brandName);
        params.put("Address", Address);
        params.put("AreaID", AreaID);
        params.put("TimeZone", TimeZonesID);
        params.put("CompanyName", companyName);
        params.put("CompanyType", CompnayType);
        params.put("CompanyPANNo", panNo);
        params.put("CompanyGST", GSTIN);
        params.put("IncorporationDate", incorporationDate);
        /*for other*/

        params.put("Country", countryName);
        params.put("CountryCode", countryCode);
        params.put("State", stateName);
        params.put("City", cityName);
        params.put("CityCode", cityCode);
        params.put("Area", areaName);
        params.put("ZipCode", zipCode);

        client.post(uploadUrl, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                if (activity != null && isAdded()) {
                    try {
                        success = response.getInt("success");
                        String message = response.getString("message");
                        if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                            String RegistrationStatus = response.getString("RegistrationStatus");
                            sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                            messageToast("Saved Successfully");
                            My_Accounts.interchangedTab.replaceTab(4);
                        } else {
                            messageToast(message);
                        }
                        DialogUtil.hideProgressDialog(progressDialog);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                if (activity != null && isAdded()) {
                    DialogUtil.hideProgressDialog(progressDialog);
                    Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    public boolean validate() {
        boolean valid = true;

        String companyName = editCompanyName.getText().toString().trim();
        String brandName = editBrandName.getText().toString().trim();
        String panNo = editPanNo.getText().toString().trim();
        String GSTIN = editGSTN.getText().toString().trim();
        String zipCode = editZipCode.getText().toString().trim();
        String Address = editAddress.getText().toString().trim();

        if (companyName.isEmpty() || companyName.length() < 10) {
            editCompanyName.setError("at least 10 characters");
            requestFocus(editCompanyName);
            valid = false;
        } else {
            editCompanyName.setError(null);
        }
        if (brandName.isEmpty() || brandName.length() < 3) {
            editBrandName.setError("at least 3 characters");
            requestFocus(editBrandName);
            valid = false;
        } else {
            editBrandName.setError(null);
        }
        if (panNo.isEmpty() || panNo.length() < 10) {
            editPanNo.setError("enter 10 digits PAN number");
            requestFocus(editPanNo);
            valid = false;
        } else {
            editPanNo.setError(null);
        }
        if (GSTIN.isEmpty() || GSTIN.length() < 15) {
            editGSTN.setError("enter 15 digits GSTIN number");
            requestFocus(editGSTN);
            valid = false;
        } else {
            editGSTN.setError(null);
        }
        if (zipCode.isEmpty() || zipCode.length() < 2) {
            editZipCode.setError("enter valid ZipCode");
            requestFocus(editZipCode);
            valid = false;
        } else {
            editZipCode.setError(null);
        }

        if (Address.isEmpty() || Address.length() < 10) {
            editAddress.setError("enter complete address");
            requestFocus(editAddress);
            valid = false;
        } else {
            editAddress.setError(null);
        }

        return valid;
    }

    private boolean validateOtherField() {
        boolean valid = true;
        String countryName = editCountryOther.getText().toString().trim();
        String countryCode = editISD.getText().toString().trim();
        String stateName = editStateOther.getText().toString().trim();
        String cityName = editCityOther.getText().toString().trim();
        String cityCode = editSTD.getText().toString().trim();
        String areaName = editAreaOther.getText().toString().trim();

        if (countryName.isEmpty()) {
            editCountryOther.setError("please enter country name");
            requestFocus(editCountryOther);
            valid = false;
        } else {
            editCountryOther.setError(null);
        }

        if (countryCode.isEmpty()) {
            editISD.setError("please enter country code");
            requestFocus(editISD);
            valid = false;
        } else {
            editISD.setError(null);
        }

        if (stateName.isEmpty()) {
            editStateOther.setError("please enter state name");
            requestFocus(editStateOther);
            valid = false;
        } else {
            editStateOther.setError(null);
        }

        if (cityName.isEmpty()) {
            editCityOther.setError("please enter city name");
            requestFocus(editCityOther);
            valid = false;
        } else {
            editCityOther.setError(null);
        }

        if (cityCode.isEmpty()) {
            editSTD.setError("please enter city code");
            requestFocus(editSTD);
            valid = false;
        } else {
            editSTD.setError(null);
        }

        if (areaName.isEmpty()) {
            editAreaOther.setError("please enter area name");
            requestFocus(editAreaOther);
            valid = false;
        } else {
            editAreaOther.setError(null);
        }

        return valid;
    }

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    private void getCompanyType() {

        if (activity != null && isAdded()) {
            String uploadUrl = SessionManager.TradoAPI + "Commonddl";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    try {
                        if (activity != null && isAdded()) {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                JSONObject object = response.getJSONObject(TAG_DETAIL);
                                JSONArray ar = object.getJSONArray("CompanyType");
                                companyType = new String[ar.length() + 1];
                                companyType[0] = "--- Select Company Type ---";
                                for (int i = 0; i < ar.length(); i++) {
                                    JSONObject obj = ar.getJSONObject(i);
                                    companyType[i + 1] = obj.getString("CompanyType");
                                }
                                setAdapterCompanyType();
                                if (editModeCase) {
                                    if (companyType.length > 0) {
                                        int pos = getCompanySelectionPos(CompanyTypeName);
                                        if (pos >= 0) {
                                            spinnerCompanyType.setSelection(pos);
                                        }
                                    }
                                }
                                timeZoneList = new ArrayList<>();
                                JSONArray timeZone = object.getJSONArray("TimeZone");
                                for (int i = 0; i < timeZone.length(); i++) {
                                    JSONObject obj = timeZone.getJSONObject(i);
                                    timeZoneList.add(new TimeZones(obj.getString("Id"), obj.getString("DisplayName")));
                                }
                                timeZoneList.add(0, new TimeZones("0", "--- Select Time Zone ---"));
                                setAdapterTimeZone();

                                if (editModeCase) {
                                    if (timeZoneList.size() > 0) {
                                        int pos = getTimeZoneSelectionPos(SellerTimeZone);
                                        if (pos >= 0) {
                                            spinnerTimeZone.setSelection(pos);
                                        }
                                    }
                                }
                                countryList = new ArrayList<>();
                                JSONArray countryDetails = object.getJSONArray("Country");
                                CountryModel defaulIndex = new CountryModel("0", "--- Select Country ---");
                                for (int j = 0; j < countryDetails.length(); j++) {
                                    JSONObject c1 = countryDetails.getJSONObject(j);
                                    String CountryID = c1.getString("CountryID");
                                    String CountryName = c1.getString("CountryName");
                                    if (!CountryName.isEmpty()) {
                                        CountryModel countryModel = new CountryModel(CountryID, CountryName);
                                        countryList.add(countryModel);
                                    }
                                }
                                countryList.add(0, defaulIndex);
                                setAdapterCountry();
                                if (editModeCase) {
                                    if (countryList.size() > 0) {
                                        int pos = getCountrySelectionPos(CountryID);
                                        if (pos >= 0) {
                                            spinnerCountry.setSelection(pos);
                                        }
                                    }
                                }
                            }
                        }
                    } catch (JSONException e) {

                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                }
            });
        }
    }

    private void setAdapterCompanyType() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(), R.layout.spinner_item, companyType) {
            @Override
            public boolean isEnabled(int position) {
                if (position == 0) {
                    return true;
                } else {
                    return true;
                }
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                } else {
                    tv.setTextColor(ContextCompat.getColor(getActivity(), R.color.black));
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                }
                return view;
            }
        };

        spinnerCompanyType.setAdapter(adapter);
        spinnerCompanyType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    CompnayType = companyType[position];
                } else {
                    CompnayType = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void setAdapterTimeZone() {
        ArrayAdapter<TimeZones> adapter = new ArrayAdapter<TimeZones>(getActivity(), R.layout.spinner_item, timeZoneList) {
            @Override
            public boolean isEnabled(int position) {
                if (position == 0) {
                    return false;
                } else {
                    return true;
                }
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                } else {
                    tv.setTextColor(ContextCompat.getColor(getActivity(), R.color.black));
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                }
                return view;
            }
        };

        spinnerTimeZone.setAdapter(adapter);
        spinnerTimeZone.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TimeZones timezones = (TimeZones) parent.getItemAtPosition(position);
                if (position > 0) {
                    TimeZonesID = timezones.getId();
                } else {
                    TimeZonesID = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void setAdapterCountry() {
        ArrayAdapter<CountryModel> adapter = new ArrayAdapter<CountryModel>(getActivity(), R.layout.spinner_item, countryList) {
            @Override
            public boolean isEnabled(int position) {
                if (position == 0) {
                    return true;
                } else {
                    return true;
                }
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);
                } else {
                    tv.setTextColor(Color.BLACK);
                }
                return view;
            }
        };

        spinnerCountry.setAdapter(adapter);
        spinnerCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                CountryModel countryDetails = (CountryModel) parent.getItemAtPosition(position);
                if (position > 0) {
                    Country = countryDetails.getCountryName();
                    spinnerState.setSelection(0);
                    spinnerCity.setSelection(0);
                    spinnerArea.setSelection(0);
                    editCountryOther.setEnabled(false);
                    editISD.setEnabled(false);
                    editISD.setText("");
                    editCountryOther.setText("");
                    showProgress(true);
                    getState(Country);
                } else {
                    Country = "";
                    editCountryOther.setEnabled(true);
                    editISD.setEnabled(true);
                    editISD.setText("");
                    editCountryOther.setText("");

                    spinnerState.setSelection(0);
                    spinnerCity.setSelection(0);
                    spinnerArea.setSelection(0);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getState(String countryName) {
        if (activity != null && isAdded()) {
            final RequestParams requestParams = new RequestParams();
            String uploadWebsite = SessionManager.TradoAPI + "StateList";
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            requestParams.put("Token", Token);
            requestParams.put("CountryName", countryName);

            client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {

                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                try {
                                    stateList = new ArrayList<>();
                                    details = response.getJSONArray(TAG_DETAIL);
                                    StateModel defaultIndex = new StateModel("0", "--- Select State ---");
                                    for (int j = 0; j < details.length(); j++) {
                                        JSONObject c1 = details.getJSONObject(j);
                                        String StateID = c1.getString("StateID");
                                        String StateName = c1.getString("StateName");
                                        if (!StateName.isEmpty()) {
                                            StateModel stateModel = new StateModel(StateID, StateName);
                                            stateList.add(stateModel);
                                        }
                                    }
                                    stateList.add(0, defaultIndex);
                                    setAdapterState();
                                    if (editModeCase) {
                                        if (stateList.size() > 0) {
                                            int pos = getStateSelectionPos(StateID);
                                            if (pos >= 0) {
                                                spinnerState.setSelection(pos);
                                            }
                                        }
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                            if (dialog != null) {
                                dialog.dismiss();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
                    }
                }

            });
        }
    }

    private void setAdapterState() {
        ArrayAdapter<StateModel> adapter = new ArrayAdapter<StateModel>(getActivity(), R.layout.spinner_item, stateList) {
            @Override
            public boolean isEnabled(int position) {
                if (position == 0) {
                    return true;
                } else {
                    return true;
                }
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);
                } else {
                    tv.setTextColor(Color.BLACK);
                }
                return view;
            }
        };

        spinnerState.setAdapter(adapter);
        spinnerState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                StateModel stateDetail = (StateModel) parent.getItemAtPosition(position);
                if (position > 0) {
                    State = stateDetail.getStateName();
                    spinnerCity.setSelection(0);
                    spinnerArea.setSelection(0);
                    editStateOther.setEnabled(false);
                    editStateOther.setText("");
                    showProgress(true);
                    getCity(State);

                } else {
                    State = "";
                    spinnerCity.setSelection(0);
                    spinnerArea.setSelection(0);
                    editStateOther.setEnabled(true);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getCity(String stateName) {
        if (activity != null && isAdded()) {
            final RequestParams requestParams = new RequestParams();
            String uploadWebsite = SessionManager.TradoAPI + "CityList";
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            requestParams.put("Token", Token);
            requestParams.put("StateName", stateName);

            client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                try {
                                    cityList = new ArrayList<>();
                                    details = response.getJSONArray(TAG_DETAIL);
                                    CityModel defaultIndex = new CityModel("0", "--- Select City ---");
                                    for (int j = 0; j < details.length(); j++) {
                                        JSONObject c1 = details.getJSONObject(j);
                                        String CityName = c1.getString("CityName");
                                        String CityId = c1.getString("CityID");
                                        if (!CityName.isEmpty()) {
                                            cityList.add(new CityModel(CityId, CityName));
                                        }
                                    }
                                    cityList.add(0, defaultIndex);
                                    setAdapterCity();
                                    if (editModeCase) {
                                        if (cityList.size() > 0) {
                                            int pos = getCitySelectionPos(CityID);
                                            if (pos >= 0) {
                                                spinnerCity.setSelection(pos);
                                            }
                                        }
                                    }

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                            if (dialog != null) {
                                dialog.dismiss();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
                    }
                }

            });
        }
    }

    private void setAdapterCity() {
        ArrayAdapter<CityModel> adapter = new ArrayAdapter<CityModel>(getActivity(), R.layout.spinner_item, cityList) {
            @Override
            public boolean isEnabled(int position) {
                if (position == 0) {
                    return true;
                } else {
                    return true;
                }
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);
                } else {
                    tv.setTextColor(Color.BLACK);
                }
                return view;
            }
        };

        spinnerCity.setAdapter(adapter);
        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                CityModel cityDetail = (CityModel) parent.getItemAtPosition(position);
                if (position > 0) {
                    City = cityDetail.getCityName();
                    spinnerArea.setSelection(0);
                    editCityOther.setText("");
                    editSTD.setText("");
                    editCityOther.setEnabled(false);
                    editSTD.setEnabled(false);
                    showProgress(true);
                    getArea(City);

                } else {
                    City = "";
                    spinnerArea.setSelection(0);
                    editCityOther.setEnabled(true);
                    editSTD.setEnabled(true);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getArea(String cityName) {
        if (activity != null && isAdded()) {
            final RequestParams requestParams = new RequestParams();
            String uploadWebsite = SessionManager.TradoAPI + "AreaList";
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            requestParams.put("Token", Token);
            requestParams.put("CityName", cityName);

            client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                try {
                                    areaList = new ArrayList<>();
                                    details = response.getJSONArray(TAG_DETAIL);
                                    AreaModel defaultIndex = new AreaModel("0", "---Select Area ---");
                                    for (int j = 0; j < details.length(); j++) {
                                        JSONObject c1 = details.getJSONObject(j);
                                        String AreaId = c1.getString("AreaID");
                                        String AreaName = c1.getString("AreaName");
                                        if (!AreaName.isEmpty()) {
                                            areaList.add(new AreaModel(AreaId, AreaName));
                                        }
                                    }
                                    areaList.add(0, defaultIndex);
                                    setAdapterArea();
                                    if (editModeCase) {
                                        if (areaList.size() > 0) {
                                            int pos = getAreaSelectionPos(AreaIDs);
                                            if (pos >= 0) {
                                                spinnerArea.setSelection(pos);
                                            }
                                        }
                                    }

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                            if (dialog != null) {
                                dialog.dismiss();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
                    }
                }

            });
        }
    }

    private void setAdapterArea() {
        ArrayAdapter<AreaModel> adapter = new ArrayAdapter<AreaModel>(getActivity(), R.layout.spinner_item, areaList) {
            @Override
            public boolean isEnabled(int position) {
                if (position == 0) {
                    return true;
                } else {
                    return true;
                }
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);
                } else {
                    tv.setTextColor(Color.BLACK);
                }
                return view;
            }
        };

        spinnerArea.setAdapter(adapter);
        spinnerArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                AreaModel areaDetail = (AreaModel) parent.getItemAtPosition(position);
                if (position > 0) {
                    AreaID = areaDetail.getAreaID();
                    editAreaOther.setText("");
                    editAreaOther.setEnabled(false);
                    showProgress(true);
                    getZipCode(areaDetail.getAreaNAme());

                } else {
                    AreaID = "0";
                    editAreaOther.setEnabled(true);
                    editZipCode.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getZipCode(String areaName) {
        if (activity != null && isAdded()) {
            final RequestParams requestParams = new RequestParams();
            String uploadWebsite = SessionManager.TradoAPI + "ZipCode";
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            requestParams.put("Token", Token);
            requestParams.put("AreaName", areaName);

            client.post(uploadWebsite, requestParams, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {

                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                try {
                                    cityList.clear();
                                    details = response.getJSONArray(TAG_DETAIL);
                                    for (int j = 0; j < details.length(); j++) {
                                        JSONObject c1 = details.getJSONObject(j);
                                        String PinCode = c1.getString("PinCode");
                                        if (!PinCode.equalsIgnoreCase("0")) {
                                            editZipCode.setText(PinCode);
                                        }
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                            if (dialog != null) {
                                dialog.dismiss();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
                    }
                }

            });
        }
    }

    private void showStartDate() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance(CompanyDetails.this, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        dpd.setAccentColor(Color.parseColor("#FF9800"));
        dpd.vibrate(true);
        dpd.setScrollOrientation(DatePickerDialog.ScrollOrientation.HORIZONTAL);
        dpd.setVersion(DatePickerDialog.Version.VERSION_1);
        dpd.show(getActivity().getSupportFragmentManager(), "Datepickerdialog");
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        Calendar now = Calendar.getInstance();
        now.set(Calendar.YEAR, year);
        now.set(Calendar.MONTH, monthOfYear);//0- january ..4-May
        now.set(Calendar.DATE, Integer.valueOf(dayOfMonth));

        String date = dayOfMonth + "/" + (++monthOfYear) + "/" + year;
        txtDate.setText(date);

    }

    private class CountryModel {
        String CountryID;
        String CountryName;

        public CountryModel(String countryID, String countryName) {
            CountryID = countryID;
            CountryName = countryName;
        }

        public String getCountryID() {
            return CountryID;
        }

        public String getCountryName() {
            return CountryName;
        }

        @Override
        public String toString() {
            return CountryName;
        }
    }

    private class StateModel {
        String StateID;
        String StateName;

        public StateModel(String stateID, String stateName) {
            StateID = stateID;
            StateName = stateName;
        }

        public String getStateID() {
            return StateID;
        }

        public String getStateName() {
            return StateName;
        }

        @Override
        public String toString() {
            return StateName;
        }
    }

    private class CityModel {
        String CityID;
        String CityName;

        public CityModel(String cityID, String cityName) {
            CityID = cityID;
            CityName = cityName;
        }

        public String getCityID() {
            return CityID;
        }

        public String getCityName() {
            return CityName;
        }

        @Override
        public String toString() {
            return CityName;
        }
    }

    private class AreaModel {
        String AreaID;
        String AreaName;

        public AreaModel(String areaID, String areaNAme) {
            AreaID = areaID;
            AreaName = areaNAme;
        }

        public String getAreaID() {
            return AreaID;
        }

        public String getAreaNAme() {
            return AreaName;
        }

        @Override
        public String toString() {
            return AreaName;
        }
    }

    public void showProgress(boolean showDialog) {
        if (showDialog) {
            dialog = new ProgressDialog(getActivity());
            dialog.setMessage("Loading, please wait");
            dialog.setTitle("Please Wait....");
            dialog.show();
            dialog.setCancelable(true);
        }
    }

    private int getCompanySelectionPos(String ComanyTye) {
        for (int i = 0; i < companyType.length; i++) {
            if (ComanyTye.equalsIgnoreCase(companyType[i])) {
                return i;
            }
        }
        return -1;
    }

    private int getTimeZoneSelectionPos(String timeZones) {
        for (TimeZones tz : timeZoneList) {
            if (tz.getId().equalsIgnoreCase(timeZones)) {
                return timeZoneList.indexOf(tz);
            }
        }
        return -1;
    }

    private int getCountrySelectionPos(String countryID) {
        for (CountryModel cm : countryList) {
            if (cm.getCountryID().equalsIgnoreCase(countryID)) {
                return countryList.indexOf(cm);
            }
        }
        return -1;
    }

    private int getStateSelectionPos(String stateID) {
        for (StateModel sm : stateList) {
            if (sm.getStateID().equalsIgnoreCase(stateID)) {
                return stateList.indexOf(sm);
            }
        }
        return -1;
    }

    private int getCitySelectionPos(String cityID) {
        for (CityModel cm : cityList) {
            if (cm.getCityID().equalsIgnoreCase(cityID)) {
                return cityList.indexOf(cm);
            }
        }
        return -1;
    }

    private int getAreaSelectionPos(String areaID) {
        for (AreaModel am : areaList) {
            if (am.getAreaID().equalsIgnoreCase(areaID)) {
                return areaList.indexOf(am);
            }
        }
        return -1;
    }

    public void messageToast(String message) {
        Context context = getActivity();
        LayoutInflater inflater = getLayoutInflater();
        View customToastroot = inflater.inflate(R.layout.customtoast, null);
        TextView toastMessage = customToastroot.findViewById(R.id.txtToastMessage);
        toastMessage.setText(message);

        Toast customtoast = new Toast(context);
        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_SHORT);
        customtoast.show();
    }

}
