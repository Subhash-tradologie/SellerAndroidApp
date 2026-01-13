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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.My_Accounts;
import com.tradologie.supplier.adapter.MembershipType_Adapter;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.MembershipPlan;
import com.tradologie.supplier.pojo.ApiClient;
import com.tradologie.supplier.pojo.MembershipDetail;
import com.tradologie.supplier.pojo.MembershipResult;
import com.tradologie.supplier.pojo.Membership_GetList;
import com.tradologie.supplier.pojo.Membership_Submit;
import com.tradologie.supplier.pojo.Membership_VendorPlan;
import com.tradologie.supplier.pojo.ResultVendorPlan;
import com.tradologie.supplier.pojo.Result_Success;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;

import java.util.ArrayList;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MembershipType extends Fragment implements View.OnClickListener {

    STradoDB sTradoDB;
    String Token;
    String VenderID;
    CustomSwipeRefresh mSwipeRefreshLayout;
    RecyclerView rvMembership;
    ArrayList<MembershipDetail> memberList;
    MembershipType_Adapter adapter;
    Membership_GetList membership_getList;
    Membership_Submit membership_submit;
    Membership_VendorPlan membership_vendorPlan;

    ArrayList<MembershipPlan> memberPlanList;
    Spinner spinnerMembership;
    String planID = "";
    private TextView membershipAmount;
    WebView webOffer;
    private Button btnMakePayment;

    Activity activity;

    public static MembershipType newInstance() {
        MembershipType fragment = new MembershipType();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
        requireActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        activity = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_membership_type, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvMembership = view.findViewById(R.id.rvMembership);
        rvMembership.setLayoutManager(new LinearLayoutManager(getActivity()));
        rvMembership.setHasFixedSize(true);

        spinnerMembership = view.findViewById(R.id.spinnerMembership);
        membershipAmount = view.findViewById(R.id.membershipAmount);

        btnMakePayment = view.findViewById(R.id.btnMakePayment);
        btnMakePayment.setOnClickListener(this);
        Button btnRenew = view.findViewById(R.id.btnRenew);
        btnRenew.setOnClickListener(this);
        Button btnChangePlan = view.findViewById(R.id.btnChangePlan);
        btnChangePlan.setOnClickListener(this);

        mSwipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(this::getMembershipData);


        webOffer = view.findViewById(R.id.webOffer);
        webOffer.setWebViewClient(new WebViewClient());
        webOffer.getSettings().setJavaScriptEnabled(true);
        webOffer.loadUrl("file:///android_asset/offer_message.html");
        getMembershipData();
    }

    private void getMembershipData() {
        if (activity != null && isAdded()) {
            if (mSwipeRefreshLayout != null) {
                mSwipeRefreshLayout.setRefreshing(true);
            }
            membership_getList = ApiClient.getApiClient().create(Membership_GetList.class);
            Call<MembershipResult> call = membership_getList.postData(Token, VenderID);
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<MembershipResult> call, @NonNull Response<MembershipResult> response) {
                    if (activity != null && isAdded()) {
                        try {
                            if (response.isSuccessful()) {
                                memberList = new ArrayList<>();
                                MembershipResult result = response.body();
                                if (Objects.requireNonNull(result).getSuccess() == 1) {

                                    String RegistrationStatus = result.getRegistrationStatus();
                                    sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                                    memberList.addAll(result.getDetail());
                                    adapter = new MembershipType_Adapter(getActivity(), memberList);
                                    rvMembership.setAdapter(adapter);

                                    memberPlanList = new ArrayList<>();
                                    memberPlanList.add(new MembershipPlan("0", "--- Select Plan ---", 0.0));
                                    memberPlanList.add(new MembershipPlan(String.valueOf(memberList.get(0).getMembershipTypeID()), memberList.get(0).getMembershipPlan(), memberList.get(0).getMembershipAmount()));
                                    setAdapterMembershipPlan();
                                    getVendorMemberShipPlan();
                                }
                            }
                        } catch (Exception ignored) {

                        }

                        if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                            mSwipeRefreshLayout.setRefreshing(false);
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<MembershipResult> call, @NonNull Throwable t) {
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

    private void setAdapterMembershipPlan() {

        ArrayAdapter<MembershipPlan> adapter = new ArrayAdapter<>(requireActivity(), R.layout.spinner_item, memberPlanList) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }

            @Override
            public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color gray
                    tv.setTextColor(Color.GRAY);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                } else {
                    tv.setTextColor(ContextCompat.getColor(requireActivity(), R.color.black));
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                }
                return view;
            }
        };

        spinnerMembership.setAdapter(adapter);
        spinnerMembership.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                MembershipPlan plan = (MembershipPlan) parent.getItemAtPosition(position);
                if (position > 0) {
                    planID = plan.getMembershipTypeID();
                    membershipAmount.setText(String.format("%.2f", plan.getMembershipAmount()));
                } else {
                    planID = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnMakePayment) {
            if (!planID.isEmpty()) {
                submitPayment(planID);
            } else {
                showErrorDialog("To Continue Please Select Membership Plan");
            }
        }
    }

    private void submitPayment(String planID) {
        if (activity != null && isAdded()) {
            final ProgressDialog progressDialog = DialogUtil.getProgressDialog(getActivity());
            progressDialog.show();

            membership_submit = ApiClient.getApiClient().create(Membership_Submit.class);
            Call<Result_Success> call = membership_submit.getResult(Token, VenderID, planID);
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<Result_Success> call, @NonNull Response<Result_Success> response) {
                    try {
                        if (activity != null && isAdded()) {
                            if (response.isSuccessful()) {
                                Result_Success result = response.body();
                                if (Objects.requireNonNull(result).getSuccess() == 1) {
                                    String RegistrationStatus = result.getRegistrationStatus();
                                    sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);
                                    messageToast("Payment Successful");
                                    My_Accounts.interchangedTab.replaceTab(3);
                                } else {
                                    messageToast(result.getMessage());
                                }
                            }
                            DialogUtil.hideProgressDialog(progressDialog);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Result_Success> call, @NonNull Throwable t) {
                    if (activity != null && isAdded()) {
                        DialogUtil.hideProgressDialog(progressDialog);
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void getVendorMemberShipPlan() {
        if (activity != null && isAdded()) {
            membership_vendorPlan = ApiClient.getApiClient().create(Membership_VendorPlan.class);
            Call<ResultVendorPlan> call = membership_vendorPlan.getResult(Token, VenderID);
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<ResultVendorPlan> call, @NonNull Response<ResultVendorPlan> response) {
                    try {
                        if (activity != null && isAdded()) {
                            if (response.isSuccessful()) {
                                ResultVendorPlan plan = response.body();

                                String RegistrationStatus = Objects.requireNonNull(plan).getRegistrationStatus();
                                sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                                if (plan.getSuccess() == 1) {
                                    memberPlanList = new ArrayList<>();
                                    memberPlanList.add(new MembershipPlan("0", "--- Select Plan ---", 0.0));

                                    if (plan.getDetail().size() > 0) {
                                        int value = plan.getDetail().get(0).getMembershipTypeID();
                                        if (value > 0) {
                                            memberPlanList.add(new MembershipPlan(String.valueOf(plan.getDetail().get(0).getMembershipTypeID()),
                                                    String.valueOf(plan.getDetail().get(0).getMembershipPlan()), plan.getDetail().get(0).getMembershipAmount()));

                                            setAdapterMembershipPlan();
                                            spinnerMembership.setSelection(1);
                                            spinnerMembership.setEnabled(false);
                                            btnMakePayment.setVisibility(View.GONE);
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception ignored) {

                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResultVendorPlan> call, @NonNull Throwable t) {

                }
            });
        }

    }

    private void showErrorDialog(String message) {
        android.app.AlertDialog.Builder bld = new android.app.AlertDialog.Builder(getActivity());
        bld.setMessage(message);
        bld.setNegativeButton(getResources().getString(R.string.close), null);
        bld.create().show();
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
