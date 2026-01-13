package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/2/2017.
 */

public class STrado_NotificationOrderStatusDataSet {
    String AuctionCode;
    String OrderStatus;
    String CustomerName;
    String SellerReplyDate;
    String SellerPOReplyDate;
    String SellerPaymentReplyDate;
    String InspectionReplyDate;
    String DocumentReplyDate;

    String AuctionID;
    String CustomerID;
    String CounterStatus;
    String PONo;



    public STrado_NotificationOrderStatusDataSet(String AuctionCode, String OrderStatus, String CustomerName, String SellerReplyDate,
                                                 String SellerPOReplyDate, String SellerPaymentReplyDate, String InspectionReplyDate,
                                                 String DocumentReplyDate, String AuctionID,
                                                 String CustomerID,
                                                 String CounterStatus,
                                                 String PONo) {
        super();
        this.AuctionCode = AuctionCode;
        this.OrderStatus = OrderStatus;
        this.CustomerName = CustomerName;
        this.SellerReplyDate = SellerReplyDate;
        this.SellerPOReplyDate = SellerPOReplyDate;
        this.SellerPaymentReplyDate = SellerPaymentReplyDate;
        this.InspectionReplyDate = InspectionReplyDate;
        this.DocumentReplyDate = DocumentReplyDate;
        this.AuctionID = AuctionID;
        this.CustomerID = CustomerID;
        this.CounterStatus = CounterStatus;
        this.PONo = PONo;


    }

    public String getAuctionCode() {
        return AuctionCode;
    }

    public String getOrderStatus() {
        return OrderStatus;
    }

    public String getCustomerName() {
        return CustomerName;
    }

    public String getSellerReplyDate() {
        return SellerReplyDate;
    }

    public String getSellerPOReplyDate() {
        return SellerPOReplyDate;
    }

    public String getSellerPaymentReplyDate() {
        return SellerPaymentReplyDate;
    }

    public String getInspectionReplyDate() {
        return InspectionReplyDate;
    }

    public String getDocumentReplyDate() {
        return DocumentReplyDate;
    }

    public String getAuctionID() {
        return AuctionID;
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
