package com.tradologie.supplier.other;

/**
 * Created by android on 24/04/18.
 */

public class MembershipPlan {

    private String membershipTypeID;
    private String membershipPlan;
    private Double membershipAmount;

    public MembershipPlan(String membershipTypeID, String membershipPlan, Double membershipAmount) {
        this.membershipTypeID = membershipTypeID;
        this.membershipPlan = membershipPlan;
        this.membershipAmount = membershipAmount;
    }

    public String getMembershipTypeID() {
        return membershipTypeID;
    }

    public String getMembershipPlan() {
        return membershipPlan;
    }

    @Override
    public String toString() {
        return membershipPlan;
    }

    public Double getMembershipAmount() {
        return membershipAmount;
    }
}
