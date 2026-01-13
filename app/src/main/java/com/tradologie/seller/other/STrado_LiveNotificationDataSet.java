package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/2/2017.
 */

public class STrado_LiveNotificationDataSet {
    String AuctionCode;
    String EndDate;
    long endTimeStamp;
    String IsStarted;
    String IsClosed;
    String SupplierStatus;
    String AuctionID;
    String AcceptanceStatus;
    long serverTimeStamps;

    public STrado_LiveNotificationDataSet(String AuctionCode, String EndDate,long endTimeStamp, String IsStarted
                                          , String SupplierStatus, String AuctionID,long serverTimeStamps ){
        super();
        this.AuctionCode = AuctionCode;
        this.EndDate = EndDate;
        this.endTimeStamp = endTimeStamp;
        this.IsStarted =IsStarted;
        //this.IsClosed = IsClosed;
        this.SupplierStatus = SupplierStatus;
        this.AuctionID = AuctionID;
       // this.AcceptanceStatus = AcceptanceStatus;
        this.serverTimeStamps =serverTimeStamps;
    }

    public String getAuctionCode() {
        return AuctionCode;
    }

    public String getEndDate() {
        return EndDate;
    }

    public long getEndTimeStamp() {
        return endTimeStamp;
    }

    public String getIsStarted() {
        return IsStarted;
    }


    public String getSupplierStatus() {
        return SupplierStatus;
    }

    public String getAuctionID() {
        return AuctionID;
    }

    public long getServerTimeStamps() {
        return serverTimeStamps;
    }
}
