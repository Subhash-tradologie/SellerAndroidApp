package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/2/2017.
 */

public class STrado_NegotiationListData {
    String AuctionID;
    String AuctionCode;
    String AuctionName;
    String CustomerID;
    String CustomerName;
    String TotalQuantity;
    String MinQuantity;
    String ParticipateQuantity;
    String PONo;
    String AuctionCharge;
    String AcceptanceStatus;
    String CounterStatus;
    String OrderStatus;
    String Remarks;
    String IsStarted;
    String Isclosed;
    String DeliveryLastDate;
    String StartDate;
    String EndDate;
    String PreferredDate;
    String TotalOrderQuantity;

    public STrado_NegotiationListData(String auctionID, String auctionCode, String auctionName, String customerID, String customerName,
                                      String totalQuantity, String minQuantity, String participateQuantity, String PONo, String auctionCharge,
                                      String acceptanceStatus, String counterStatus, String orderStatus, String remarks, String isStarted,
                                      String isclosed, String deliveryLastDate, String startDate, String endDate, String preferredDate,String TotalOrderQuantity) {
        super();
        this.AuctionID = auctionID;
        this.AuctionCode = auctionCode;
        this.AuctionName = auctionName;
        this.CustomerID = customerID;
        this.CustomerName = customerName;
        this.TotalQuantity = totalQuantity;
        this.MinQuantity = minQuantity;
        this.ParticipateQuantity = participateQuantity;
        this.PONo = PONo;
        this.AuctionCharge = auctionCharge;
        this.AcceptanceStatus = acceptanceStatus;
        this.CounterStatus = counterStatus;
        this.OrderStatus = orderStatus;
        this.Remarks = remarks;
        this.IsStarted = isStarted;
        this.Isclosed = isclosed;
        this.DeliveryLastDate = deliveryLastDate;
        this.StartDate = startDate;
        this.EndDate = endDate;
        this.PreferredDate = preferredDate;
        this.TotalOrderQuantity = TotalOrderQuantity;

    }

    public String getAuctionID() {
        return AuctionID;
    }

    public String getAuctionCode() {
        return AuctionCode;
    }

    public String getAuctionName() {
        return AuctionName;
    }

    public String getCustomerID() {
        return CustomerID;
    }

    public String getCustomerName() {
        return CustomerName;
    }

    public String getTotalQuantity() {
        return TotalQuantity;
    }

    public String getMinQuantity() {
        return MinQuantity;
    }

    public String getParticipateQuantity() {
        return ParticipateQuantity;
    }

    public String getPONo() {
        return PONo;
    }

    public String getAuctionCharge() {
        return AuctionCharge;
    }

    public String getAcceptanceStatus() {
        return AcceptanceStatus;
    }

    public String getCounterStatus() {
        return CounterStatus;
    }

    public String getOrderStatus() {
        return OrderStatus;
    }

    public String getRemarks() {
        return Remarks;
    }

    public String getIsStarted() {
        return IsStarted;
    }

    public String getIsclosed() {
        return Isclosed;
    }

    public String getDeliveryLastDate() {
        return DeliveryLastDate;
    }

    public String getStartDate() {
        return StartDate;
    }

    public String getEndDate() {
        return EndDate;
    }

    public String getPreferredDate() {
        return PreferredDate;
    }

    public String getTotalOrderQuantity() {
        return TotalOrderQuantity;
    }
}

