package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/26/2017.
 */

public class STrado_InvoiceData {

    String AuctionInvoiceID;
    String OrderID;
    String InvoiceStatus;
    String SupplierStatus;
    String AuctionInvoiceNo;
    String OrderNo;
    String Invoicedate;
    String TruckNo;
    String GrossWeight;
    String TareWeight;
    String NetWeight;

    public STrado_InvoiceData(String AuctionInvoiceID, String OrderID, String InvoiceStatus, String SupplierStatus, String AuctionInvoiceNo, String OrderNo,
                              String Invoicedate, String TruckNo, String GrossWeight, String TareWeight, String NetWeight) {
        super();
        this.AuctionInvoiceID = AuctionInvoiceID;
        this.OrderID = OrderID;
        this.InvoiceStatus = InvoiceStatus;
        this.SupplierStatus = SupplierStatus;
        this.AuctionInvoiceNo = AuctionInvoiceNo;
        this.OrderNo = OrderNo;
        this.Invoicedate = Invoicedate;
        this.TruckNo = TruckNo;
        this.GrossWeight = GrossWeight;
        this.TareWeight = TareWeight;
        this.NetWeight = NetWeight;
    }


    public String getAuctionInvoiceID() {
        return AuctionInvoiceID;
    }

    public String getOrderID() {
        return OrderID;
    }


    public String getInvoiceStatus() {
        return InvoiceStatus;
    }

    public String getSupplierStatus() {
        return SupplierStatus;
    }

    public String getOrderNo() {
        return OrderNo;
    }

    public String getAuctionInvoiceNo() {
        return AuctionInvoiceNo;
    }

    public String getInvoicedate() {
        return Invoicedate;
    }

    public String getTruckNo() {
        return TruckNo;
    }

    public String getGrossWeight() {
        return GrossWeight;
    }

    public String getNetWeight() {
        return NetWeight;
    }

    public String getTareWeight() {
        return TareWeight;
    }
}
