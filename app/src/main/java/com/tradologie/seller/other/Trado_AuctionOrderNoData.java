package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/27/2017.
 */

public class Trado_AuctionOrderNoData {

    String OrderID;
    String OrderNo;
    String AuctionInvoiceID;

    public Trado_AuctionOrderNoData(String OrderID,
                                    String OrderNo) {
        super();

        this.OrderID = OrderID;
        this.OrderNo = OrderNo;
        this.AuctionInvoiceID = AuctionInvoiceID;
    }

    public String getOrderID() {
        return OrderID;
    }

    public String getOrderNo() {
        return OrderNo;
    }

    public String toString() {
        return OrderNo;
    }

    public String getAuctionInvoiceID() {
        return AuctionInvoiceID;
    }
}
