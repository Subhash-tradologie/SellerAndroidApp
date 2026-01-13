package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/27/2017.
 */

public class Trado_InvoiceTranData {

    String AuctionInvoiceTranID;
    String CategoryID;
    String CategoryName;
    String Rate;
    String OrderQuantity;
    String BalanceQuantity;
    String DispatchQuantity;
    String BuyerRecievedQuantity;
    String ValueCount;
    String TranBuyerStatus;

    public Trado_InvoiceTranData(String AuctionInvoiceTranID, String CategoryID, String CategoryName, String Rate, String OrderQuantity,
                                 String BalanceQuantity,String DispatchQuantity, String BuyerRecievedQuantity, String ValueCount,String TranBuyerStatus) {
        super();
        this.AuctionInvoiceTranID = AuctionInvoiceTranID;
        this.CategoryID = CategoryID;
        this.CategoryName = CategoryName;
        this.Rate = Rate;
        this.OrderQuantity = OrderQuantity;
        this.BalanceQuantity = BalanceQuantity;
        this.DispatchQuantity = DispatchQuantity;
        this.BuyerRecievedQuantity = BuyerRecievedQuantity;
        this.ValueCount =ValueCount;
        this.TranBuyerStatus = TranBuyerStatus;
    }

    public String getAuctionInvoiceTranID() {
        return AuctionInvoiceTranID;
    }

    public String getCategoryID() {
        return CategoryID;
    }

    public String getCategoryName() {
        return CategoryName;
    }

    public String getRate() {
        return Rate;
    }

    public String getOrderQuantity() {
        return OrderQuantity;
    }

    public String getBalanceQuantity() {
        return BalanceQuantity;
    }

    public String getDispatchQuantity() {
        return DispatchQuantity;
    }

    public String getBuyerRecievedQuantity() {
        return BuyerRecievedQuantity;
    }


    public void setDispatchQuantity(String dispatchQuantity) {
        DispatchQuantity = dispatchQuantity;
    }

    public String getValueCount() {
        return ValueCount;
    }

    public String getTranBuyerStatus() {
        return TranBuyerStatus;
    }
}
