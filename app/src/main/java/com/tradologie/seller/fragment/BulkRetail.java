package com.tradologie.supplier.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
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
import com.tradologie.supplier.adapter.BulkRetailAdapter;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.BulkRetail_Model;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;


public class BulkRetail extends Fragment implements View.OnClickListener, BulkRetailAdapter.UpdateBulkDetail {

    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    JSONArray details;

    STradoDB sTradoDB;
    String Token;
    String VenderID;

    CustomSwipeRefresh mSwipeRefreshLayout;
    private AppCompatSpinner spinnerGroup;
    ArrayList<GroupModel> groupList = new ArrayList<>();
    ArrayList<GroupModel> tempGroupList = new ArrayList<>();

    RecyclerView rvBulkRetail;
    ArrayList<BulkRetail_Model> bulkRetailList;
    BulkRetailAdapter adapter;
    String GroupID;

    private EditText edit_RetailMinQuantity;
    private EditText edit_RetailMaxQuantity;
    private EditText edit_BulkMinQuantity;
    private EditText edit_BulkMaxQuantity;
    private EditText edit_Priority;
    private Button btnSubmit;

    private TextView BYes;
    private TextView BNo;
    private int BSeclelcted = 1;
    private TextView EYes;
    private TextView ENO;
    private int ESelected = 1;

    private LinearLayout addBulkDetails;
    private LinearLayout layoutBulkVisiblity;

    String vendorRetailBulkID = "0";
    Activity activity;


    public static BulkRetail newInstance() {
        Bundle args = new Bundle();
        BulkRetail fragment = new BulkRetail();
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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bulk_retail, container, false);


    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        spinnerGroup = view.findViewById(R.id.spinnerGroup);
        edit_RetailMinQuantity = view.findViewById(R.id.edit_RetailMinQuantity);
        edit_RetailMaxQuantity = view.findViewById(R.id.edit_RetailMaxQuantity);
        edit_BulkMinQuantity = view.findViewById(R.id.edit_BulkMinQuantity);
        edit_BulkMaxQuantity = view.findViewById(R.id.edit_BulkMaxQuantity);
        edit_Priority = view.findViewById(R.id.edit_Priority);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);

        rvBulkRetail = view.findViewById(R.id.rvBulkRetail);
        rvBulkRetail.setLayoutManager(new LinearLayoutManager(getActivity()));


        BNo = view.findViewById(R.id.BNo);
        BNo.setOnClickListener(this);
        BYes = view.findViewById(R.id.BYes);
        BYes.setOnClickListener(this);
        EYes = view.findViewById(R.id.EYes);
        EYes.setOnClickListener(this);
        ENO = view.findViewById(R.id.ENO);
        ENO.setOnClickListener(this);

        addBulkDetails = view.findViewById(R.id.addBulkDetails);
        addBulkDetails.setOnClickListener(this);
        layoutBulkVisiblity = view.findViewById(R.id.layoutBulkVisiblity);


        mSwipeRefreshLayout = (CustomSwipeRefresh) view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getGroup();
                getBulkRetailList();
                clearFillData();
            }
        });

        getGroup();
        getBulkRetailList();

    }

    private void getGroup() {
        if (activity != null && isAdded()) {
            if (mSwipeRefreshLayout != null) {
                mSwipeRefreshLayout.setRefreshing(true);
            }
            String uploadUrl = SessionManager.TradoAPI + "GetGroupDropDown";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                groupList.clear();
                                tempGroupList.clear();
                                details = response.getJSONArray(TAG_DETAIL);
                                GroupModel defaultIndex = new GroupModel("0", "--- Select Group ---");
                                for (int j = 0; j < details.length(); j++) {
                                    JSONObject c1 = details.getJSONObject(j);
                                    String GroupID = c1.getString("GroupID");
                                    String GroupName = c1.getString("GroupName");
                                    if (!GroupName.isEmpty()) {
                                        GroupModel groupModel = new GroupModel(GroupID, GroupName);
                                        groupList.add(groupModel);
                                    }
                                }
                                groupList.add(0, defaultIndex);
                                tempGroupList.addAll(groupList);
                                setAdapterGroup();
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

    private void setAdapterGroup() {

        ArrayAdapter<GroupModel> adapter = new ArrayAdapter<GroupModel>(getActivity(), R.layout.spinner_item, groupList) {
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

        spinnerGroup.setAdapter(adapter);
        spinnerGroup.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                GroupModel groupDetails = (GroupModel) parent.getItemAtPosition(position);
                if (position > 0) {
                    GroupID = groupDetails.getGroupID();
                } else {
                    GroupID = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void getBulkRetailList() {
        if (activity != null && isAdded()) {
            String uploadUrl = SessionManager.TradoAPI + "GetRetailDetails";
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
                            success = response.getInt(TAG_SUCCESS);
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
            bulkRetailList = new ArrayList<>();
            details = response.getJSONArray(TAG_DETAIL);
            for (int i = 0; i < details.length(); i++) {
                JSONObject c = details.getJSONObject(i);
                String VendorRetailBulkID = c.getString("VendorRetailBulkID");
                String VendorID = c.getString("VendorID");
                String GroupID = c.getString("GroupID");
                String VendorName = c.getString("VendorName");
                String GroupName = c.getString("GroupName");
                String RetailMinQty = c.getString("RetailMinQty");
                String RetailMaxQty = c.getString("RetailMaxQty");
                String BulkMinQty = c.getString("BulkMinQty");
                String BulkMaxQty = c.getString("BulkMaxQty");
                String Priority = c.getString("Priority");
                String Bidding = c.getString("Bidding");
                String IsActive = c.getString("IsActive");

                BulkRetail_Model bulkRetail_model = new BulkRetail_Model(VendorRetailBulkID, VendorID, GroupID, VendorName,
                        GroupName, RetailMinQty, RetailMaxQty, BulkMinQty, BulkMaxQty, Priority, Bidding, IsActive);
                bulkRetailList.add(bulkRetail_model);
            }

            adapter = new BulkRetailAdapter(getActivity(), bulkRetailList);
            rvBulkRetail.setAdapter(adapter);
            adapter.setOnEditListener(this);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.BYes) {
            BSeclelcted = 1;
            BYes.setBackgroundResource(R.drawable.rectangle_green);
            BNo.setBackgroundResource(R.drawable.rectangle_shadow);
        } else if (v.getId() == R.id.BNo) {
            BSeclelcted = 0;
            BYes.setBackgroundResource(R.drawable.rectangle_shadow);
            BNo.setBackgroundResource(R.drawable.rectangle_red);
        } else if (v.getId() == R.id.EYes) {
            ESelected = 1;
            EYes.setBackgroundResource(R.drawable.rectangle_green);
            ENO.setBackgroundResource(R.drawable.rectangle_shadow);
        } else if (v.getId() == R.id.ENO) {
            ESelected = 0;
            EYes.setBackgroundResource(R.drawable.rectangle_shadow);
            ENO.setBackgroundResource(R.drawable.rectangle_red);
        } else if (v.getId() == R.id.btnSubmit) {
            submitData();
        } else if (v.getId() == R.id.addBulkDetails) {
            visibleLayout();
        }

    }


    private void submitData() {

        if (activity != null && isAdded()) {
            if (!validate()) {
                return;
            }

            String RetailMinQuantity = edit_RetailMinQuantity.getText().toString().trim();
            String RetailMaxQuantity = edit_RetailMaxQuantity.getText().toString().trim();
            String BulkMinQuantity = edit_BulkMinQuantity.getText().toString().trim();
            String BulkMaxQuantity = edit_BulkMaxQuantity.getText().toString().trim();
            String Priority = edit_Priority.getText().toString().trim();

            if (Priority.isEmpty()) {
                Priority = "1";
            }

            final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
            progressDialog.show();

            String uploadUrl = SessionManager.TradoAPI + "SaveUpdateBulkRetailDetail";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);

            params.put("GroupID", GroupID);
            params.put("RetailMinQty", RetailMinQuantity);
            params.put("RetailMaxQty", RetailMaxQuantity);
            params.put("BulkMinQty", BulkMinQuantity);
            params.put("BulkMaxQty", BulkMaxQuantity);
            params.put("Priority", Priority);

            params.put("IsActive", ESelected);
            params.put("Bidding", BSeclelcted);
            params.put("VendorRetailBulkID", vendorRetailBulkID);

            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt(TAG_SUCCESS);
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                String RegistrationStatus = response.getString("RegistrationStatus");
                                sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);
                                clearFillData();
                                parseJSON(response);
                                messageToast("Saved Successfully");
                                getGroup();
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

    public boolean validate() {
        boolean valid = true;

        String RetailMinQuantity = edit_RetailMinQuantity.getText().toString().trim();
        String RetailMaxQuantity = edit_RetailMaxQuantity.getText().toString().trim();
        String BulkMinQuantity = edit_BulkMinQuantity.getText().toString().trim();
        String BulkMaxQuantity = edit_BulkMaxQuantity.getText().toString().trim();


        if (RetailMinQuantity.isEmpty()) {
            edit_RetailMinQuantity.setError("Enter Retail Min Quantity");
            valid = false;
        } else {
            edit_RetailMinQuantity.setError(null);
        }
        if (RetailMaxQuantity.isEmpty()) {
            edit_RetailMaxQuantity.setError("Enter Retail Max Quantity");
            valid = false;
        } else {
            edit_RetailMaxQuantity.setError(null);
        }
        if (BulkMinQuantity.isEmpty()) {
            edit_BulkMinQuantity.setError("Enter Bulk Min Quantity");
            valid = false;
        } else {
            edit_BulkMinQuantity.setError(null);
        }
        if (BulkMaxQuantity.isEmpty()) {
            edit_BulkMaxQuantity.setError("Enter Bulk Max Quantity");
            valid = false;
        } else {
            edit_BulkMaxQuantity.setError(null);
        }

        return valid;
    }

    @Override
    public void updateBulk(int index) {

        visibleLayout();
        groupList.clear();
        groupList.addAll(tempGroupList);
        groupList.add(1, new GroupModel(bulkRetailList.get(index).getGroupID(), bulkRetailList.get(index).getGroupName()));

        setAdapterGroup();

        if (groupList.size() > 0) {
            int positon = getGroupSelection(bulkRetailList.get(index).getGroupID());
            if (positon >= 0) {
                spinnerGroup.setSelection(positon);
            }
        }

        BulkRetail_Model item = bulkRetailList.get(index);
        vendorRetailBulkID = item.getVendorRetailBulkID();
        edit_RetailMinQuantity.setText(item.getRetailMinQty());
        edit_RetailMaxQuantity.setText(item.getRetailMaxQty());
        edit_BulkMinQuantity.setText(item.getBulkMinQty());
        edit_BulkMaxQuantity.setText(item.getBulkMaxQty());
        edit_Priority.setText(item.getPriority());

        if (item.getBidding().equalsIgnoreCase("1")) {
            BSeclelcted = 1;
            BYes.setBackgroundResource(R.drawable.rectangle_green);
            BNo.setBackgroundResource(R.drawable.rectangle_shadow);
        } else {
            BSeclelcted = 0;
            BYes.setBackgroundResource(R.drawable.rectangle_shadow);
            BNo.setBackgroundResource(R.drawable.rectangle_red);
        }

        if (item.getIsActive().equalsIgnoreCase("1")) {
            ESelected = 1;
            EYes.setBackgroundResource(R.drawable.rectangle_green);
            ENO.setBackgroundResource(R.drawable.rectangle_shadow);
        } else {
            ESelected = 0;
            EYes.setBackgroundResource(R.drawable.rectangle_shadow);
            ENO.setBackgroundResource(R.drawable.rectangle_red);
        }
    }

    public class GroupModel implements Serializable {
        String GroupName;
        String GroupID;

        public GroupModel(String groupID, String groupName) {
            GroupName = groupName;
            GroupID = groupID;
        }

        public String getGroupName() {
            return GroupName;
        }

        public String getGroupID() {
            return GroupID;
        }

        @Override
        public String toString() {
            return GroupName;
        }
    }


    private int getGroupSelection(String groupId) {
        for (GroupModel gm : groupList) {
            if (gm.getGroupID().equalsIgnoreCase(groupId)) {
                return groupList.indexOf(gm);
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

    private void clearFillData() {
        edit_RetailMinQuantity.setText("");
        edit_RetailMaxQuantity.setText("");
        edit_BulkMinQuantity.setText("");
        edit_BulkMaxQuantity.setText("");
        edit_Priority.setText("");
        spinnerGroup.setSelection(0);
    }

    public void visibleLayout() {
        try {
            final Animation animationFadeIn = AnimationUtils.loadAnimation(getActivity(), R.anim.transition_fade_in);
            layoutBulkVisiblity.setVisibility(View.VISIBLE);
            layoutBulkVisiblity.startAnimation(animationFadeIn);
        } catch (Exception e) {
            layoutBulkVisiblity.setVisibility(View.VISIBLE);
        }

    }
}
