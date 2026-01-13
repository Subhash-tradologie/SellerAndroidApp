
package com.tradologie.supplier.pojo;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class MembershipDetail {

    @SerializedName("RowNum")
    @Expose
    private Integer rowNum;
    @SerializedName("MembershipTypeID")
    @Expose
    private Integer membershipTypeID;
    @SerializedName("MembershipPlan")
    @Expose
    private String membershipPlan;
    @SerializedName("GrossTransactionValueCommission")
    @Expose
    private String grossTransactionValueCommission;
    @SerializedName("InauguralOffer")
    @Expose
    private String inauguralOffer;
    @SerializedName("MembershipFeePerQuarterDollar")
    @Expose
    private String membershipFeePerQuarterDollar;
    @SerializedName("MembershipFeePerQuarterINR")
    @Expose
    private String membershipFeePerQuarterINR;
    @SerializedName("ParticipationFeeDollar")
    @Expose
    private String participationFeeDollar;
    @SerializedName("ParticipationFeeINR")
    @Expose
    private String participationFeeINR;
    @SerializedName("MembershipAmount")
    @Expose
    private Double membershipAmount;
    @SerializedName("MembershipPeriod")
    @Expose
    private String membershipPeriod;
    @SerializedName("AuctionCharges")
    @Expose
    private String auctionCharges;
    @SerializedName("FreeAuctions")
    @Expose
    private String freeAuctions;
    @SerializedName("BuyersEmailMarketing")
    @Expose
    private String buyersEmailMarketing;
    @SerializedName("EBrochure")
    @Expose
    private String eBrochure;
    @SerializedName("Microsite")
    @Expose
    private String microsite;
    @SerializedName("Advertisement")
    @Expose
    private String advertisement;
    @SerializedName("IsActive")
    @Expose
    private String isActive;

    public Integer getRowNum() {
        return rowNum;
    }

    public void setRowNum(Integer rowNum) {
        this.rowNum = rowNum;
    }

    public Integer getMembershipTypeID() {
        return membershipTypeID;
    }

    public void setMembershipTypeID(Integer membershipTypeID) {
        this.membershipTypeID = membershipTypeID;
    }

    public String getMembershipPlan() {
        return membershipPlan;
    }

    public void setMembershipPlan(String membershipPlan) {
        this.membershipPlan = membershipPlan;
    }

    public String getGrossTransactionValueCommission() {
        return grossTransactionValueCommission;
    }

    public void setGrossTransactionValueCommission(String grossTransactionValueCommission) {
        this.grossTransactionValueCommission = grossTransactionValueCommission;
    }

    public String getInauguralOffer() {
        return inauguralOffer;
    }

    public void setInauguralOffer(String inauguralOffer) {
        this.inauguralOffer = inauguralOffer;
    }

    public String getMembershipFeePerQuarterDollar() {
        return membershipFeePerQuarterDollar;
    }

    public void setMembershipFeePerQuarterDollar(String membershipFeePerQuarterDollar) {
        this.membershipFeePerQuarterDollar = membershipFeePerQuarterDollar;
    }

    public String getMembershipFeePerQuarterINR() {
        return membershipFeePerQuarterINR;
    }

    public void setMembershipFeePerQuarterINR(String membershipFeePerQuarterINR) {
        this.membershipFeePerQuarterINR = membershipFeePerQuarterINR;
    }

    public String getParticipationFeeDollar() {
        return participationFeeDollar;
    }

    public void setParticipationFeeDollar(String participationFeeDollar) {
        this.participationFeeDollar = participationFeeDollar;
    }

    public String getParticipationFeeINR() {
        return participationFeeINR;
    }

    public void setParticipationFeeINR(String participationFeeINR) {
        this.participationFeeINR = participationFeeINR;
    }

    public Double getMembershipAmount() {
        return membershipAmount;
    }

    public void setMembershipAmount(Double membershipAmount) {
        this.membershipAmount = membershipAmount;
    }

    public String getMembershipPeriod() {
        return membershipPeriod;
    }

    public void setMembershipPeriod(String membershipPeriod) {
        this.membershipPeriod = membershipPeriod;
    }

    public String getAuctionCharges() {
        return auctionCharges;
    }

    public void setAuctionCharges(String auctionCharges) {
        this.auctionCharges = auctionCharges;
    }

    public String getFreeAuctions() {
        return freeAuctions;
    }

    public void setFreeAuctions(String freeAuctions) {
        this.freeAuctions = freeAuctions;
    }

    public String getBuyersEmailMarketing() {
        return buyersEmailMarketing;
    }

    public void setBuyersEmailMarketing(String buyersEmailMarketing) {
        this.buyersEmailMarketing = buyersEmailMarketing;
    }

    public String getEBrochure() {
        return eBrochure;
    }

    public void setEBrochure(String eBrochure) {
        this.eBrochure = eBrochure;
    }

    public String getMicrosite() {
        return microsite;
    }

    public void setMicrosite(String microsite) {
        this.microsite = microsite;
    }

    public String getAdvertisement() {
        return advertisement;
    }

    public void setAdvertisement(String advertisement) {
        this.advertisement = advertisement;
    }

    public String getIsActive() {
        return isActive;
    }

    public void setIsActive(String isActive) {
        this.isActive = isActive;
    }

}
