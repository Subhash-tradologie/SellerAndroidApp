package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/2/2017.
 */

public class STrado_NotificationDataSet {
    String AuctionCode;
    String OrderStatus;
    String StartDate;
    long startTimeStamp;
    String IsGoingStart;
    long SellerReplyDateTimeStamp;
    String AuctionID;
    String SupplierStatus;
    long serverTimeStamps;
    String CustomerID;
    String CounterStatus;
    String PONo;

    public STrado_NotificationDataSet(String AuctionCode, String OrderStatus, String StartDate, long startTimeStamp, String IsGoingStart,
                                      long SellerReplyDateTimeStamp, String AuctionID, long serverTimeStamps,String SupplierStatus,
     String CustomerID, String CounterStatus, String PONo) {
        super();
        this.AuctionCode = AuctionCode;
        this.OrderStatus = OrderStatus;
        this.StartDate = StartDate;
        this.startTimeStamp = startTimeStamp;
        this.IsGoingStart = IsGoingStart;
        this.SellerReplyDateTimeStamp = SellerReplyDateTimeStamp;
        this.AuctionID = AuctionID;
        this.SupplierStatus = SupplierStatus;
        this.serverTimeStamps = serverTimeStamps;
        this.CustomerID  = CustomerID;
        this.CounterStatus = CounterStatus;
        this.PONo = PONo;
    }

    public String getAuctionCode() {
        return AuctionCode;
    }

    public String getOrderStatus() {
        return OrderStatus;
    }

    public String getStartDate() {
        return StartDate;
    }

    public long getStartTimeStamp() {
        return startTimeStamp;
    }

    public String getIsGoingStart() {
        return IsGoingStart;
    }

    public long getSellerReplyDateTimeStamp() {
        return SellerReplyDateTimeStamp;
    }

    public String getAuctionID() {
        return AuctionID;
    }

    public long getServerTimeStamps() {
        return serverTimeStamps;
    }

    public String getSupplierStatus() {
        return SupplierStatus;
    }

    public String getCounterStatus() {
        return CounterStatus;
    }

    public String getCustomerID() {
        return CustomerID;
    }

    public String getPONo() {
        return PONo;
    }
}
