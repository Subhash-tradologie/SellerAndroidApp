package com.tradologie.supplier.other;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by designer3 on 5/4/2017.
 */

public class Trado_RateListData implements Parcelable {

    public String AuctionAttributeName1;
    public String AuctionAttributeName2;
    public String AuctionAttributeValue1;
    public String AuctionAttributeValue2;
    public String AuctionCategoryName;
    public String AuctionCode;
    public String AuctionDescription;
    public String AuctionGroupName;
    public String AuctionID;
    public String AuctionItemCode;
    public String AuctionTranID;
    public String BuyerCounterOfferDate;
    public String BuyerProcessOrderDate;
    public String CurrencyCode;
    public String CurrencyName;
    public String CurrentDate;
    public String CustomerName;
    public String IsClosed;
    public String IsStarted;
    public String MinQuantity;
    public String PackingSize;
    public String PackingType;
    public String PaymentTerm;
    public String Quantity;
    public String TimeRemaining;
    public String Unit;
    public long BuyerCounterOfferDate_TimeStamp;
    public long BuyerProcessOrderDate_TimeStamp;

    public String AccountName;
    public String AccountNo;
    public String AuctionRateID;
    public String BankName;
    public String Branch;
    public String BuyerDocumentReplyDate;
    public String BuyerInspectionReplyDate;
    public String BuyerReplyDate;
    public String CounterRate;
    public String CounterRemarks;
    public String CounterStatus;
    public String EscrowAmount;
    public String IFSCCode;
    public String InspectionReplyDate;
    public String LowestRate;
    public String OrderQuantity;
    public String OrderStatus;
    public String PONo;
    public String POReplyDate;
    public String ParticipateQuantity;
    public String PaymentCorrectionRemarks;
    public String PaymentReplyDate;
    public String Priority;
    public String Rate;
    public String Remarks;
    public String SellerCounterOfferDate;
    public String SellerPOReplyDate;
    public String SellerPaymentReplyDate;
    public String SellerReplyDate;
    public String SupplierName;
    public String VendorID;
    public String VendorShortName;
    public String AcceptanceStatus;
    public long SellerCounterOfferDate_TimeStamp;
    public long SellerPOReplyDate_TimeStamp;
    public long SellerPaymentReplyDate_TimeStamp;
    public long SellerReplyDate_TimeStamp;
    public long POReplyDate_TimeStamp;

    public Trado_RateListData() {

    }


    protected Trado_RateListData(Parcel in) {
        AuctionAttributeName1=in.readString();
        AuctionAttributeName2=in.readString();
        AuctionAttributeValue1=in.readString();
        AuctionAttributeValue2=in.readString();
        AuctionCategoryName=in.readString();
        AuctionCode=in.readString();
        AuctionDescription=in.readString();
        AuctionGroupName=in.readString();
        AuctionID=in.readString();
        AuctionItemCode=in.readString();
        AuctionTranID=in.readString();
        BuyerCounterOfferDate=in.readString();
        BuyerProcessOrderDate=in.readString();
        CurrencyCode=in.readString();
        CurrencyName=in.readString();
        CurrentDate=in.readString();
        CustomerName=in.readString();
        IsClosed=in.readString();
        IsStarted=in.readString();
        MinQuantity=in.readString();
        PackingSize=in.readString();
        PackingType=in.readString();
        PaymentTerm=in.readString();
        Quantity=in.readString();
        TimeRemaining=in.readString();
        Unit=in.readString();
        BuyerCounterOfferDate_TimeStamp=in.readLong();
        BuyerProcessOrderDate_TimeStamp= in.readLong();
       // this.items = in.createTypedArrayList(Trado_SubRateData_Test.CREATOR);
        AcceptanceStatus = in.readString();
        AccountName = in.readString();
        AccountNo = in.readString();
        AuctionRateID = in.readString();
        BankName = in.readString();
        Branch = in.readString();
        BuyerDocumentReplyDate = in.readString();
        BuyerInspectionReplyDate = in.readString();
        BuyerReplyDate = in.readString();
        CounterRate = in.readString();
        CounterRemarks = in.readString();
        CounterStatus = in.readString();
        EscrowAmount = in.readString();
        IFSCCode = in.readString();
        InspectionReplyDate = in.readString();
        LowestRate = in.readString();
        OrderQuantity = in.readString();
        OrderStatus = in.readString();
        PONo = in.readString();
        POReplyDate = in.readString();
        ParticipateQuantity = in.readString();
        PaymentCorrectionRemarks = in.readString();
        PaymentReplyDate = in.readString();
        Priority = in.readString();
        Rate = in.readString();
        Remarks = in.readString();
        SellerCounterOfferDate = in.readString();
        SellerPOReplyDate = in.readString();
        SellerPaymentReplyDate = in.readString();
        SellerReplyDate = in.readString();
        SupplierName = in.readString();
        VendorID = in.readString();
        VendorShortName = in.readString();
        SellerCounterOfferDate_TimeStamp = in.readLong();
        SellerPOReplyDate_TimeStamp = in.readLong();
        SellerPaymentReplyDate_TimeStamp = in.readLong();
        SellerReplyDate_TimeStamp = in.readLong();
        POReplyDate_TimeStamp = in.readLong();
    }

    public static final Creator<Trado_RateListData> CREATOR = new Creator<Trado_RateListData>() {
        @Override
        public Trado_RateListData createFromParcel(Parcel in) {
            return new Trado_RateListData(in);
        }

        @Override
        public Trado_RateListData[] newArray(int size) {
            return new Trado_RateListData[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.AuctionAttributeName1);
        dest.writeString(this.AuctionAttributeName2);
        dest.writeString(this.AuctionAttributeValue1);
        dest.writeString(this. AuctionAttributeValue2);
        dest.writeString(this.AuctionCategoryName);
        dest.writeString(this.AuctionCode);
        dest.writeString(this.AuctionDescription);
        dest.writeString(this.AuctionGroupName);
        dest.writeString(this.AuctionID);
        dest.writeString(this.AuctionItemCode);
        dest.writeString(this.AuctionTranID);
        dest.writeString(this.BuyerCounterOfferDate);
        dest.writeString(this.BuyerProcessOrderDate);
        dest.writeString(this.CurrencyCode);
        dest.writeString(this.CurrencyName);
        dest.writeString(this.CurrentDate);
        dest.writeString(this.CustomerName);
        dest.writeString(this.IsClosed);
        dest.writeString(this.IsStarted);
        dest.writeString(this.MinQuantity);
        dest.writeString(this.PackingSize);
        dest.writeString(this.PackingType);
        dest.writeString(this.PaymentTerm);
        dest.writeString(this.Quantity);
        dest.writeString(this.TimeRemaining);
        dest.writeString(this.Unit);
        dest.writeLong(this.BuyerCounterOfferDate_TimeStamp);
        dest.writeLong(this.BuyerProcessOrderDate_TimeStamp);

        dest.writeString(AcceptanceStatus);
        dest.writeString(AccountName);
        dest.writeString(AccountNo);
        dest.writeString(AuctionRateID);
        dest.writeString(BankName);
        dest.writeString(Branch);
        dest.writeString(BuyerDocumentReplyDate);
        dest.writeString(BuyerInspectionReplyDate);
        dest.writeString(BuyerReplyDate);
        dest.writeString(CounterRate);
        dest.writeString(CounterRemarks);
        dest.writeString(CounterStatus);
        dest.writeString(EscrowAmount);
        dest.writeString(IFSCCode);
        dest.writeString(InspectionReplyDate);
        dest.writeString(LowestRate);
        dest.writeString(OrderQuantity);
        dest.writeString(OrderStatus);
        dest.writeString(PONo);
        dest.writeString(POReplyDate);
        dest.writeString(ParticipateQuantity);
        dest.writeString(PaymentCorrectionRemarks);
        dest.writeString(PaymentReplyDate);
        dest.writeString(Priority);
        dest.writeString(Rate);
        dest.writeString(Remarks);
        dest.writeString(SellerCounterOfferDate);
        dest.writeString(SellerPOReplyDate);
        dest.writeString(SellerPaymentReplyDate);
        dest.writeString(SellerReplyDate);
        dest.writeString(SupplierName);
        dest.writeString(VendorID);
        dest.writeString(VendorShortName);
        dest.writeLong(SellerCounterOfferDate_TimeStamp);
        dest.writeLong(SellerPOReplyDate_TimeStamp);
        dest.writeLong(SellerPaymentReplyDate_TimeStamp);
        dest.writeLong(SellerReplyDate_TimeStamp);
        dest.writeLong(POReplyDate_TimeStamp);

    }
}
