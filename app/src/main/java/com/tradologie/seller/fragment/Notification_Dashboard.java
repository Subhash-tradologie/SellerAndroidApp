package com.tradologie.supplier.fragment;


import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;




import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.recyclerview.widget.LinearLayoutManager;



import androidx.recyclerview.widget.RecyclerView;
import android.view.InflateException;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.adapter.STrado_LiveNotification_Recycler;
import com.tradologie.supplier.adapter.STrado_NotificationOrderStatus_Recycler;
import com.tradologie.supplier.adapter.STrado_Notification_Recycler;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.other.STrado_LiveNotificationDataSet;
import com.tradologie.supplier.other.STrado_NotificationDataSet;
import com.tradologie.supplier.other.STrado_NotificationOrderStatusDataSet;
import com.tradologie.supplier.other.SimpleDividerItemDecoration;
import com.tradologie.supplier.utils.SessionManager;

import cz.msebera.android.httpclient.Header;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.TimeZone;


/**
 * A simple {@link Fragment} subclass.
 */
public class Notification_Dashboard extends Fragment {
    private static View rootView;
    String Token;
    String VenderID;
    private STradoDB sTradoDB;
    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;
    JSONArray details;
    TextView txtParticipation;
    LinearLayout progress_wheel_layout;
    TextView txtNoNegotiation;
    TextView txtLiveNegotiation;
    TextView txtNegotiationOrder;

    private RecyclerView rv;
    private RecyclerView rvnegotiation;
    RecyclerView negotiationOrderStatusList;

    ArrayList<STrado_NotificationDataSet> notificationList;
    STrado_NotificationDataSet trado_notificationDataSet;
    STrado_Notification_Recycler sTrado_negotiationNotificationAdapter;

    ArrayList<STrado_LiveNotificationDataSet> liveNotificationList;
    STrado_LiveNotificationDataSet trado_liveNotificationDataSet;
    STrado_LiveNotification_Recycler STrado_LiveNegotiationNotificationAdapter;

    ArrayList<STrado_NotificationOrderStatusDataSet> notificationOrderStatusList;
    STrado_NotificationOrderStatusDataSet trado_notificationOrderStatusDataSet;
    STrado_NotificationOrderStatus_Recycler sTrado_notificationOrderStatusAdapter;

    SwipeRefreshLayout mSwipeRefreshLayout;
    Activity activity;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 

        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);
        activity = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (rootView != null) {
            ViewGroup parent = (ViewGroup) rootView.getParent();
            if (parent != null)
                parent.removeView(rootView);
        }
        try {
            rootView = inflater.inflate(R.layout.fragment_notification_dashboard, container, false);
        } catch (InflateException e) {

        }
        rootView.setFocusableInTouchMode(true);
        rootView.requestFocus();
        return rootView;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        progress_wheel_layout = (LinearLayout) getActivity().findViewById(R.id.progress_wheel_layout);
        txtNoNegotiation = (TextView) view.findViewById(R.id.txtNoNegotiation);
        txtLiveNegotiation = (TextView) view.findViewById(R.id.txtLiveNegotiation);
        txtNegotiationOrder = (TextView) view.findViewById(R.id.txtNegotiationOrder);

        //negotiationList = (ListView) view.findViewById(R.id.negotiationList);
        rv = (RecyclerView) getActivity().findViewById(R.id.liveNotificationList);
        final LinearLayoutManager llm = new LinearLayoutManager(getActivity());
        rv.addItemDecoration(new SimpleDividerItemDecoration(getActivity()));
        rv.setLayoutManager(llm);
       // rv.setHasFixedSize(true);

        rvnegotiation = (RecyclerView) getActivity().findViewById(R.id.negotiationList);
        LinearLayoutManager llm1 = new LinearLayoutManager(getActivity());
        rvnegotiation.addItemDecoration(new SimpleDividerItemDecoration(getActivity()));
        rvnegotiation.setLayoutManager(llm1);
        //rvnegotiation.setHasFixedSize(true);

        //liveNegotiationList = (ListView) view.findViewById(R.id.liveNegotiationList);
        negotiationOrderStatusList = (RecyclerView) view.findViewById(R.id.negotiationOrderStatusList);
        LinearLayoutManager llm2 = new LinearLayoutManager(getActivity());
        negotiationOrderStatusList.addItemDecoration(new SimpleDividerItemDecoration(getActivity()));
        negotiationOrderStatusList.setLayoutManager(llm2);
        //negotiationOrderStatusList.setHasFixedSize(true);

        txtParticipation = (TextView) view.findViewById(R.id.txtParticipation);

        notificationList = new ArrayList<STrado_NotificationDataSet>();
        liveNotificationList = new ArrayList<STrado_LiveNotificationDataSet>();
        notificationOrderStatusList = new ArrayList<STrado_NotificationOrderStatusDataSet>();

        mSwipeRefreshLayout = (SwipeRefreshLayout) view.findViewById(R.id.swipeRefreshLayout);
        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getNotificationDataWithSwipe();
            }
        });

       /* rvnegotiation.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                mSwipeRefreshLayout.setEnabled(llm.findFirstCompletelyVisibleItemPosition() == 0);
            }

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            }
        });*/
    }


    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public void onResume() {
        super.onResume();
        getNotificationData();
    }

    private void getNotificationData() {
        progress_wheel_layout.setVisibility(View.VISIBLE);
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "DashboardNotification";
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
                        if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                            try {
                                notificationList.clear();
                                liveNotificationList.clear();
                                notificationOrderStatusList.clear();
                                details = response.getJSONArray(TAG_DETAIL);
                                JSONObject c1 = details.getJSONObject(0);
                                String NotParticipationCount = c1.getString("NotParticipationCount");
                                txtParticipation.setText("You have " + NotParticipationCount + " Enquiry Participation request Pending.");

                                JSONArray array = c1.getJSONArray("SellerAuctionDetail");
                                for (int i = 0; i < array.length(); i++) {
                                    JSONObject c = array.getJSONObject(i);
                                    String AuctionCode = c.getString("AuctionCode");
                                    String AuctionID = c.getString("AuctionID");
                                    String AuctionName = c.getString("AuctionName");
                                    String BuyerName = c.getString("BuyerName");
                                    String BuyerProcessOrderDate = c.getString("BuyerProcessOrderDate");
                                    String BuyerReplyDate = c.getString("BuyerReplyDate");
                                    String CounterStatus = c.getString("CounterStatus");
                                    String CustomerID = c.getString("CustomerID");
                                    String CustomerName = c.getString("CustomerName");

                                    String DocumentReplyDate = c.getString("DocumentReplyDate");
                                    DocumentReplyDate = getDateTimeByHome(DocumentReplyDate);//change UTC timeZone

                                    String ServerTime = c.getString("ServerTime");
                                    long serverTimeStamps = getTimeStamps(ServerTime);

                                    String EndDate = c.getString("EndDate");
                                    long endTimeStamp = getTimeStamps(EndDate);

                                    String InspectionReplyDate = c.getString("InspectionReplyDate");
                                    long InspectionReplyDateTimeStamp = getTimeStamps(InspectionReplyDate);

                                    String IsComplete = c.getString("IsComplete");
                                    String IsGoingStart = c.getString("IsGoingStart");
                                    String IsStarted = c.getString("IsStarted");
                                    String OrderStatus = c.getString("OrderStatus");
                                    String POReplyDate = c.getString("POReplyDate");
                                    String PaymentReplyDate = c.getString("PaymentReplyDate");
                                    String SellerCounterOfferDate = c.getString("SellerCounterOfferDate");
                                    String PONo = c.getString("PONo");

                                    String SellerPOReplyDate = c.getString("SellerPOReplyDate");
                                    long SellerPOReplyDateTimeStamp = getTimeStamps(SellerPOReplyDate);
                                    SellerPOReplyDate = getDateTimeByHome(SellerPOReplyDate);//change UTC timeZone

                                    String SellerPaymentReplyDate = c.getString("SellerPaymentReplyDate");
                                    long SellerPaymentReplyDateTimeStamp = getTimeStamps(SellerPaymentReplyDate);
                                    SellerPaymentReplyDate = getDateTimeByHome(SellerPaymentReplyDate);


                                    String SellerReplyDate = c.getString("SellerReplyDate");
                                    long SellerReplyDateTimeStamp = getTimeStamps(SellerReplyDate);
                                    SellerReplyDate = getDateTimeByHome(SellerReplyDate);

                                    String StartDate = c.getString("StartDate");
                                    long startStamps = getTimeStamps(StartDate);
                                    String SupplierStatus = c.getString("SupplierStatus");
                                    String TimeLeft = c.getString("TimeLeft");
                                    String TimeRemaining = c.getString("TimeRemaining");
                                    String VendorName = c.getString("VendorName");
                                    if (IsGoingStart.equalsIgnoreCase("true")) {
                                        trado_notificationDataSet = new STrado_NotificationDataSet(AuctionCode, OrderStatus, StartDate, startStamps, IsGoingStart,
                                                SellerReplyDateTimeStamp, AuctionID, serverTimeStamps, SupplierStatus, CustomerID, CounterStatus, PONo);
                                        notificationList.add(trado_notificationDataSet);

                                    } else if (IsStarted.equalsIgnoreCase("true")) {
                                        trado_liveNotificationDataSet = new STrado_LiveNotificationDataSet(AuctionCode, EndDate, endTimeStamp, IsStarted, SupplierStatus, AuctionID, serverTimeStamps);
                                        liveNotificationList.add(trado_liveNotificationDataSet);
                                        if (sTradoDB.countNegotiation(AuctionCode) == 0) {
                                            sTradoDB.insertNotificationStaus(AuctionCode, "New");
                                        }
                                    } else if (OrderStatus.equalsIgnoreCase("Draft") && SellerReplyDateTimeStamp > serverTimeStamps) {
                                        trado_notificationDataSet = new STrado_NotificationDataSet(AuctionCode, OrderStatus, StartDate, startStamps, IsGoingStart,
                                                SellerReplyDateTimeStamp, AuctionID, serverTimeStamps, SupplierStatus, CustomerID, CounterStatus, PONo);
                                        notificationList.add(trado_notificationDataSet);
                                    } else if (IsComplete.equalsIgnoreCase("true") && SupplierStatus.equalsIgnoreCase("Accepted")) {
                                        if (OrderStatus.equalsIgnoreCase("NegotiateBuyer") && SellerReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("POSubmitted") && SellerPOReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("POReSubmitted") && SellerPOReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("PaymentDocumentUpload") && SellerPaymentReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("PaymentDocumentAccepted") && InspectionReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("InspectionDocumentAccepted")) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        }
                                    }
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                        setAdapterToNegotiationList();
                        setAdapterToList();
                        setAdapterToOrderStatusNotification();
                        progress_wheel_layout.setVisibility(View.GONE);
                        mSwipeRefreshLayout.setRefreshing(false);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void getNotificationDataWithSwipe() {
        final RequestParams requestParams = new RequestParams();
        String uploadWebsite = SessionManager.TradoAPI + "DashboardNotification";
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
                        if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                            try {
                                notificationList.clear();
                                liveNotificationList.clear();
                                notificationOrderStatusList.clear();
                                details = response.getJSONArray(TAG_DETAIL);
                                JSONObject c1 = details.getJSONObject(0);
                                String NotParticipationCount = c1.getString("NotParticipationCount");
                                txtParticipation.setText("You have " + NotParticipationCount + " Enquiry Participation request Pending.");

                                JSONArray array = c1.getJSONArray("SellerAuctionDetail");
                                for (int i = 0; i < array.length(); i++) {
                                    JSONObject c = array.getJSONObject(i);
                                    String AuctionCode = c.getString("AuctionCode");
                                    String AuctionID = c.getString("AuctionID");
                                    String AuctionName = c.getString("AuctionName");
                                    String BuyerName = c.getString("BuyerName");
                                    String BuyerProcessOrderDate = c.getString("BuyerProcessOrderDate");
                                    String BuyerReplyDate = c.getString("BuyerReplyDate");
                                    String CounterStatus = c.getString("CounterStatus");
                                    String CustomerID = c.getString("CustomerID");
                                    String CustomerName = c.getString("CustomerName");

                                    String DocumentReplyDate = c.getString("DocumentReplyDate");
                                    DocumentReplyDate = getDateTimeByHome(DocumentReplyDate);//change UTC timeZone

                                    String ServerTime = c.getString("ServerTime");
                                    long serverTimeStamps = getTimeStamps(ServerTime);

                                    String EndDate = c.getString("EndDate");
                                    long endTimeStamp = getTimeStamps(EndDate);

                                    String InspectionReplyDate = c.getString("InspectionReplyDate");
                                    long InspectionReplyDateTimeStamp = getTimeStamps(InspectionReplyDate);

                                    String IsComplete = c.getString("IsComplete");
                                    String IsGoingStart = c.getString("IsGoingStart");
                                    String IsStarted = c.getString("IsStarted");
                                    String OrderStatus = c.getString("OrderStatus");
                                    String POReplyDate = c.getString("POReplyDate");
                                    String PaymentReplyDate = c.getString("PaymentReplyDate");
                                    String SellerCounterOfferDate = c.getString("SellerCounterOfferDate");
                                    String PONo = c.getString("PONo");

                                    String SellerPOReplyDate = c.getString("SellerPOReplyDate");
                                    long SellerPOReplyDateTimeStamp = getTimeStamps(SellerPOReplyDate);
                                    SellerPOReplyDate = getDateTimeByHome(SellerPOReplyDate);//change UTC timeZone

                                    String SellerPaymentReplyDate = c.getString("SellerPaymentReplyDate");
                                    long SellerPaymentReplyDateTimeStamp = getTimeStamps(SellerPaymentReplyDate);
                                    SellerPaymentReplyDate = getDateTimeByHome(SellerPaymentReplyDate);


                                    String SellerReplyDate = c.getString("SellerReplyDate");
                                    long SellerReplyDateTimeStamp = getTimeStamps(SellerReplyDate);
                                    SellerReplyDate = getDateTimeByHome(SellerReplyDate);

                                    String StartDate = c.getString("StartDate");
                                    long startStamps = getTimeStamps(StartDate);
                                    String SupplierStatus = c.getString("SupplierStatus");
                                    String TimeLeft = c.getString("TimeLeft");
                                    String TimeRemaining = c.getString("TimeRemaining");
                                    String VendorName = c.getString("VendorName");
                                    if (IsGoingStart.equalsIgnoreCase("true")) {
                                        trado_notificationDataSet = new STrado_NotificationDataSet(AuctionCode, OrderStatus, StartDate, startStamps, IsGoingStart,
                                                SellerReplyDateTimeStamp, AuctionID, serverTimeStamps, SupplierStatus, CustomerID, CounterStatus, PONo);
                                        notificationList.add(trado_notificationDataSet);

                                    } else if (IsStarted.equalsIgnoreCase("true")) {
                                        trado_liveNotificationDataSet = new STrado_LiveNotificationDataSet(AuctionCode, EndDate, endTimeStamp, IsStarted, SupplierStatus, AuctionID, serverTimeStamps);
                                        liveNotificationList.add(trado_liveNotificationDataSet);
                                        if (sTradoDB.countNegotiation(AuctionCode) == 0) {
                                            sTradoDB.insertNotificationStaus(AuctionCode, "New");
                                        }
                                    } else if (OrderStatus.equalsIgnoreCase("Draft") && SellerReplyDateTimeStamp > serverTimeStamps) {
                                        trado_notificationDataSet = new STrado_NotificationDataSet(AuctionCode, OrderStatus, StartDate, startStamps, IsGoingStart,
                                                SellerReplyDateTimeStamp, AuctionID, serverTimeStamps, SupplierStatus, CustomerID, CounterStatus, PONo);
                                        notificationList.add(trado_notificationDataSet);
                                    } else if (IsComplete.equalsIgnoreCase("true") && SupplierStatus.equalsIgnoreCase("Accepted")) {
                                        if (OrderStatus.equalsIgnoreCase("NegotiateBuyer") && SellerReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("POSubmitted") && SellerPOReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("POReSubmitted") && SellerPOReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("PaymentDocumentUpload") && SellerPaymentReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("PaymentDocumentAccepted") && InspectionReplyDateTimeStamp > serverTimeStamps) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        } else if (OrderStatus.equalsIgnoreCase("InspectionDocumentAccepted")) {
                                            trado_notificationOrderStatusDataSet = new STrado_NotificationOrderStatusDataSet(AuctionCode, OrderStatus, CustomerName, SellerReplyDate, SellerPOReplyDate,
                                                    SellerPaymentReplyDate, InspectionReplyDate, DocumentReplyDate, AuctionID, CustomerID, CounterStatus, PONo);
                                            notificationOrderStatusList.add(trado_notificationOrderStatusDataSet);
                                        }
                                    }
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                        setAdapterToNegotiationList();
                        setAdapterToList();
                        setAdapterToOrderStatusNotification();
                        progress_wheel_layout.setVisibility(View.GONE);
                        mSwipeRefreshLayout.setRefreshing(false);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                progress_wheel_layout.setVisibility(View.GONE);
                mSwipeRefreshLayout.setRefreshing(false);
                Toast.makeText(getActivity(), getResources().getString(R.string.loadingerror), Toast.LENGTH_LONG).show();
            }
        });
    }

    public long getTimeStamps(String fullDate) {
        fullDate = fullDate.replace("T", " ");
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        df.setTimeZone(TimeZone.getTimeZone("UTC"));
        long timeStamp = 0L;
        try {
            Date date = df.parse(fullDate);
            df.setTimeZone(TimeZone.getDefault());
            String formattedDate = df.format(date);
            Date mDate1 = df.parse(formattedDate);
            timeStamp = mDate1.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return timeStamp;
    }

    public String getDateTimeByHome(String fullDate) {
        fullDate = fullDate.replace("T", " ");
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        df.setTimeZone(TimeZone.getTimeZone("UTC"));
        String formattedDate = "";
        try {
            Date date = df.parse(fullDate);
            df.setTimeZone(TimeZone.getDefault());
            formattedDate = df.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return formattedDate;
    }

    private void setAdapterToList() {
        if (liveNotificationList.size() > 0) {
            rv.setVisibility(View.VISIBLE);
            txtLiveNegotiation.setVisibility(View.GONE);
            STrado_LiveNegotiationNotificationAdapter = new STrado_LiveNotification_Recycler(getActivity(), liveNotificationList);
            rv.setAdapter(STrado_LiveNegotiationNotificationAdapter);
        } else {
            rv.setVisibility(View.GONE);
            txtLiveNegotiation.setVisibility(View.VISIBLE);
            sTradoDB.deleteNegotiationDetails();
        }
    }

    private void setAdapterToNegotiationList() {
        if (notificationList.size() > 0) {
            rvnegotiation.setVisibility(View.VISIBLE);
            txtNoNegotiation.setVisibility(View.GONE);
            sTrado_negotiationNotificationAdapter = new STrado_Notification_Recycler(getActivity(), notificationList);
            rvnegotiation.setAdapter(sTrado_negotiationNotificationAdapter);
        } else {
            rvnegotiation.setVisibility(View.GONE);
            txtNoNegotiation.setVisibility(View.VISIBLE);
        }
    }

    private void setAdapterToOrderStatusNotification() {
        if (notificationOrderStatusList.size() > 0) {
            negotiationOrderStatusList.setVisibility(View.VISIBLE);
            txtNegotiationOrder.setVisibility(View.GONE);
            sTrado_notificationOrderStatusAdapter = new STrado_NotificationOrderStatus_Recycler(getActivity(), notificationOrderStatusList);
            negotiationOrderStatusList.setAdapter(sTrado_notificationOrderStatusAdapter);
        } else {
            negotiationOrderStatusList.setVisibility(View.GONE);
            txtNegotiationOrder.setVisibility(View.VISIBLE);
        }
    }

    public static void setDynamicHeightListView(ListView listView) {
        ListAdapter adapter = listView.getAdapter();
        //check adapter if null
        if (adapter == null) {
            return;
        }
        int height = 0;
        int desiredWidth = View.MeasureSpec.makeMeasureSpec(listView.getWidth(), View.MeasureSpec.UNSPECIFIED);
        for (int i = 0; i < adapter.getCount(); i++) {
            View listItem = adapter.getView(i, null, listView);
            listItem.measure(desiredWidth, View.MeasureSpec.UNSPECIFIED);
            height += listItem.getMeasuredHeight();
        }
        ViewGroup.LayoutParams layoutParams = listView.getLayoutParams();
        layoutParams.height = height + (listView.getDividerHeight() * (adapter.getCount() - 1));
        listView.setLayoutParams(layoutParams);
        listView.requestLayout();
    }
}
