package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/5/2017.
 */

public class STrado_AuctionItemListData {

    String AuctionTranID;
    String CategoryID;
    String CustomCategory;
    String AttributeValue1;
    String AttributeValue2;
    String Quantity;
    String AuctionDocsUrl;
    String PackingType;
    String PackingSize;
    String PackingImageUrl;
    String Description;

    public STrado_AuctionItemListData(String auctionTranID, String categoryID, String customCategory, String attributeValue1, String attributeValue2,
                                      String quantity, String auctionDocsUrl, String packingType, String packingSize, String packingImageUrl, String Description) {
        super();
        this.AuctionTranID = auctionTranID;
        this.CategoryID = categoryID;
        this.CustomCategory = customCategory;
        this.AttributeValue1 = attributeValue1;
        this.AttributeValue2 = attributeValue2;
        this.Quantity = quantity;
        this.AuctionDocsUrl = auctionDocsUrl;
        this.PackingType = packingType;
        this.PackingSize = packingSize;
        this.PackingImageUrl = packingImageUrl;
        this.Description=Description;
    }

    public String getAuctionTranID() {
        return AuctionTranID;
    }

    public String getCategoryID() {
        return CategoryID;
    }

    public String getCustomCategory() {
        return CustomCategory;
    }

    public String getAttributeValue1() {
        return AttributeValue1;
    }

    public String getAttributeValue2() {
        return AttributeValue2;
    }

    public String getQuantity() {
        return Quantity;
    }

    public String getAuctionDocsUrl() {
        return AuctionDocsUrl;
    }

    public String getPackingType() {
        return PackingType;
    }

    public String getPackingSize() {
        return PackingSize;
    }

    public String getPackingImageUrl() {
        return PackingImageUrl;
    }

    public String getDescription() {
        return Description;
    }

    public void setDescription(String description) {
        Description = description;
    }
}
