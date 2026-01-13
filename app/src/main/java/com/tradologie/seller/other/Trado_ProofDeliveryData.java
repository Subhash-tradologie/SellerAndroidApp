package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/28/2017.
 */

public class Trado_ProofDeliveryData {

    String AuctionInvoiceDocID;
    String FileName;
    String DocUrl;

    public Trado_ProofDeliveryData(String AuctionInvoiceDocID, String FileName, String DocUrl){
       super();
        this.AuctionInvoiceDocID = AuctionInvoiceDocID;
        this.FileName = FileName;
        this.DocUrl = DocUrl;
    }

    public String getDocUrl() {
        return DocUrl;
    }

    public String getAuctionInvoiceDocID() {
        return AuctionInvoiceDocID;
    }

    public String getFileName() {
        return FileName;
    }
}
