
package com.tradologie.supplier.pojo;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Membership_VendorDetail {

    @SerializedName("VendorID")
    @Expose
    private Integer vendorID;
    @SerializedName("VendorName")
    @Expose
    private String vendorName;
    @SerializedName("MembershipTypeID")
    @Expose
    private Integer membershipTypeID;
    @SerializedName("MembershipPlan")
    @Expose
    private String membershipPlan;
    @SerializedName("MembershipAmount")
    @Expose
    private Double membershipAmount;

    public Integer getVendorID() {
        return vendorID;
    }

    public void setVendorID(Integer vendorID) {
        this.vendorID = vendorID;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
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

    public Double getMembershipAmount() {
        return membershipAmount;
    }

    public void setMembershipAmount(Double membershipAmount) {
        this.membershipAmount = membershipAmount;
    }

}
