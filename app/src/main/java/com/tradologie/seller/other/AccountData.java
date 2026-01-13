package com.tradologie.supplier.other;

/**
 * Created by designer3 on 7/31/2017.
 */

public class AccountData {
    String vendorID;
    String vendorName;
    String userID;
    private boolean selected;

    public AccountData(String vendorID, String vendorName, String userID, boolean selected){
        super();
        this.vendorID = vendorID;
        this.vendorName = vendorName;
        this.userID = userID;
        this.selected = selected;
    }

    public String getVendorID() {
        return vendorID;
    }

    public String getVendorName() {
        return vendorName;
    }

    public String getUserID() {
        return userID;
    }
    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
