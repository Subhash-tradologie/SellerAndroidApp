package com.tradologie.supplier.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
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



import androidx.appcompat.app.AlertDialog;


import androidx.appcompat.widget.AppCompatSpinner;



import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;



import androidx.recyclerview.widget.RecyclerView;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.SellingLocationAdapter;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.SellingLocationModel;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;


public class SellingLocation extends Fragment implements SellingLocationAdapter.SellingUpdate, View.OnClickListener {

    ProgressDialog progressDialogs;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    JSONArray details;

    STradoDB sTradoDB;
    String Token;
    String VenderID;

    CustomSwipeRefresh mSwipeRefreshLayout;
    private AppCompatSpinner spinnerState;
    private AppCompatSpinner spinnerCity;

    private ArrayList<StateModel> stateList = new ArrayList<>();
    private ArrayList<CityModel> cityList = new ArrayList<>();

    String StateID = "";
    String CityID = "";

    private RecyclerView rvSelling;
    ArrayList<SellingLocationModel> sellingList;
    SellingLocationAdapter adapter;

    private Button btnSubmit;
    String VendorLocationID = "0";
    Activity activity;

    public static SellingLocation newInstance() {
        Bundle args = new Bundle();
        SellingLocation fragment = new SellingLocation();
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_selling_location, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        spinnerState = view.findViewById(R.id.spinnerState);
        spinnerCity = view.findViewById(R.id.spinnerCity);
        rvSelling = view.findViewById(R.id.rvSelling);
        rvSelling.setLayoutManager(new LinearLayoutManager(getActivity()));
       // rvSelling.setHasFixedSize(true);


        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);

        mSwipeRefreshLayout = (CustomSwipeRefresh) view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getState();
                getSellingList();
                resetSpinner();

            }
        });
        getState();
        getSellingList();
    }


    private void getState() {
        if (activity != null && isAdded()) {
            if (mSwipeRefreshLayout != null) {
                mSwipeRefreshLayout.setRefreshing(true);
            }
            String uploadUrl = SessionManager.TradoAPI + "GetSellingLocationState";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("StateID", "0");

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                stateList.clear();
                                details = response.getJSONArray(TAG_DETAIL);
                                StateModel defaultIndex = new StateModel("0", "--- Select State ---");
                                for (int j = 0; j < details.length(); j++) {
                                    JSONObject c1 = details.getJSONObject(j);
                                    String StateIDs = c1.getString("StateID");
                                    String StateName = c1.getString("StateName");
                                    if (!StateName.isEmpty()) {
                                        StateModel stateModel = new StateModel(StateIDs, StateName);
                                        stateList.add(stateModel);
                                    }
                                }
                                stateList.add(0, defaultIndex);
                                setAdapterState(true);
                            }
                            if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                                mSwipeRefreshLayout.setRefreshing(false);
                            }
                        } catch (JSONException e) {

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
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void setAdapterState(final boolean enableCity) {

        ArrayAdapter<StateModel> adapter = new ArrayAdapter<StateModel>(getActivity(), R.layout.spinner_item, stateList) {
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

        spinnerState.setAdapter(adapter);
        spinnerState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                StateModel statedetails = (StateModel) parent.getItemAtPosition(position);
                if (position > 0) {
                    StateID = statedetails.getStateID();
                    if (enableCity) {
                        getCityAll(StateID);
                    }
                } else {
                    StateID = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getCityAll(String State) {
        if (activity != null && isAdded()) {
            String uploadUrl = SessionManager.TradoAPI + "GetSellingLocationCity";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("StateID", State);
            params.put("CityID", "-1");
            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                cityList.clear();
                                details = response.getJSONArray(TAG_DETAIL);
                                CityModel defaultIndex = new CityModel("0", "--- Select City ---");
                                for (int j = 0; j < details.length(); j++) {
                                    JSONObject c1 = details.getJSONObject(j);
                                    String CityName = c1.getString("CityName");
                                    String CityIds = c1.getString("CityID");
                                    if (!CityName.isEmpty()) {
                                        cityList.add(new CityModel(CityIds, CityName));
                                    }
                                }
                                cityList.add(0, defaultIndex);
                                setAdapterCity();
                            }
                        } catch (JSONException e) {

                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }


    private void getStateBYID(final String StateId, final String cityID) {
        if (activity != null && isAdded()) {
            progressDialogs = DialogUtil.getProgressDialog(getActivity());
            progressDialogs.show();

            String uploadUrl = SessionManager.TradoAPI + "GetSellingLocationState";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("StateID", StateId);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                stateList.clear();
                                details = response.getJSONArray(TAG_DETAIL);
                                StateModel defaultIndex = new StateModel("0", "--- Select State ---");
                                for (int j = 0; j < details.length(); j++) {
                                    JSONObject c1 = details.getJSONObject(j);
                                    String StateIDs = c1.getString("StateID");
                                    String StateName = c1.getString("StateName");
                                    if (!StateName.isEmpty()) {
                                        StateModel stateModel = new StateModel(StateIDs, StateName);
                                        stateList.add(stateModel);
                                    }
                                }
                                stateList.add(0, defaultIndex);
                                setAdapterState(false);
                                if (stateList.size() > 0) {
                                    int positon = getStateSelectionPos(StateId);
                                    if (positon >= 0) {
                                        spinnerState.setSelection(positon);
                                    }
                                }

                                getCityBYID(StateId, cityID);

                            }

                        } catch (JSONException e) {

                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (progressDialogs != null) {
                            DialogUtil.hideProgressDialog(progressDialogs);
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }


    private void getCityBYID(String State, final String cityID) {
        if (activity != null && isAdded()) {
            String uploadUrl = SessionManager.TradoAPI + "GetSellingLocationCity";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("StateID", State);
            params.put("CityID", cityID);
            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            cityList.clear();

                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                details = response.getJSONArray(TAG_DETAIL);
                                CityModel defaultIndex = new CityModel("0", "--- Select City ---");
                                for (int j = 0; j < details.length(); j++) {
                                    JSONObject c1 = details.getJSONObject(j);
                                    String CityName = c1.getString("CityName");
                                    String CityIds = c1.getString("CityID");
                                    if (!CityName.isEmpty()) {
                                        cityList.add(new CityModel(CityIds, CityName));
                                    }
                                }
                                cityList.add(0, defaultIndex);
                                setAdapterCity();

                                if (cityList.size() > 0) {
                                    int positons = getCitySelectionPos(cityID);
                                    if (positons >= 0) {
                                        spinnerCity.setSelection(positons);
                                    }
                                }
                            }
                            if (progressDialogs != null) {
                                DialogUtil.hideProgressDialog(progressDialogs);
                            }
                        } catch (JSONException e) {

                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        if (progressDialogs != null) {
                            DialogUtil.hideProgressDialog(progressDialogs);
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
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

        spinnerCity.setAdapter(adapter);
        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                CityModel citydetails = (CityModel) parent.getItemAtPosition(position);
                if (position > 0) {
                    CityID = citydetails.getCityID();
                } else {
                    CityID = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getSellingList() {
        if (activity != null && isAdded()) {
            String uploadUrl = SessionManager.TradoAPI + "GetVendorSellingLocationDetail";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                parseJSON(response);
                            }
                        } catch (JSONException e) {

                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void parseJSON(JSONObject response) {
        try {
            sellingList = new ArrayList<>();
            details = response.getJSONArray(TAG_DETAIL);
            for (int i = 0; i < details.length(); i++) {
                JSONObject c = details.getJSONObject(i);
                String VendorLocationID = c.getString("VendorLocationID");
                String VendorID = c.getString("VendorID");
                String VendorName = c.getString("VendorName");
                String StateID = c.getString("StateID");
                String CityID = c.getString("CityID");
                String StateName = c.getString("StateName");
                String CityName = c.getString("CityName");
                String Priority = c.getString("Priority");
                String IsActive = c.getString("IsActive");
                SellingLocationModel sellingLocationModel = new SellingLocationModel(VendorLocationID, VendorID, VendorName,
                        StateID, CityID, StateName, CityName, Priority, IsActive);
                sellingList.add(sellingLocationModel);
            }

            adapter = new SellingLocationAdapter(getActivity(), sellingList);
            rvSelling.setAdapter(adapter);
            adapter.setonMenuClick(this);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onMenuItemdelete(final int index) {
        AlertDialog alertDialog = new AlertDialog.Builder(getActivity())
                .setTitle(getString(R.string.delete))
                .setMessage(getString(R.string.deletemessage))
                .setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.dismiss())
                .setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                    dialog.dismiss();
                    DeleteSellingLocation(sellingList.get(index).getVendorLocationID(), index);
                })
                .setCancelable(false) // Prevent closing when touching outside
                .create();

        // Show the alert dialog
        alertDialog.show();
    }

    @Override
    public void onMenuItemEdit(int index) {
        VendorLocationID = sellingList.get(index).getVendorLocationID();
        getStateBYID(sellingList.get(index).getStateID(), sellingList.get(index).getCityID());
    }

    @Override
    public void onClick(View v) {
        SaveSellingLocation();
    }

    private void SaveSellingLocation() {
        if (activity != null && isAdded()) {
            if (StateID.isEmpty()) {
                messageToast("Please Select State");
                return;
            } else if (CityID.isEmpty()) {
                messageToast("Please Select City");
                return;
            }

            final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
            progressDialog.show();

            String uploadUrl = SessionManager.TradoAPI + "SaveUpdateVendorSellingLocation";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("StateID", StateID);
            params.put("CityID", CityID);
            params.put("VendorLocationID", VendorLocationID);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt(TAG_SUCCESS);
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                String RegistrationStatus = response.getString("RegistrationStatus");
                                sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);
                                parseJSON(response);
                                resetSpinner();
                                messageToast("Saved Successfully");

                            } else {
                                messageToast(response.getString("message"));
                            }
                        } catch (JSONException e) {

                        }
                        DialogUtil.hideProgressDialog(progressDialog);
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
    }

    private void DeleteSellingLocation(String vendorLocationID, final int pos) {
        if (activity != null && isAdded()) {

            final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
            progressDialog.show();

            String uploadUrl = SessionManager.TradoAPI + "DeleteVendorSellingLocation";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("VendorLocationID", vendorLocationID);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt(TAG_SUCCESS);
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                if (adapter != null) {
                                    sellingList.remove(pos);
                                    adapter.notifyItemRemoved(pos);
                                    adapter.notifyItemRangeChanged(pos, sellingList.size());
                                }
                                messageToast("Deleted Successfully");
                            } else {
                                messageToast(response.getString("message"));
                            }
                        } catch (JSONException e) {

                        }
                        DialogUtil.hideProgressDialog(progressDialog);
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
    }

    private class StateModel {
        String StateID;
        String StateName;

        public StateModel(String stateID, String stateName) {
            this.StateID = stateID;
            this.StateName = stateName;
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
            this.CityID = cityID;
            this.CityName = cityName;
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

    private void resetSpinner() {
        spinnerCity.setSelection(0);
        spinnerState.setSelection(0);
    }
}
