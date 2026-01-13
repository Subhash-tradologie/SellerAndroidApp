package com.tradologie.supplier.other;

/**
 * Created by android on 18/04/18.
 */

public class SellingLocationModel {
    String VendorLocationID;
    String VendorID;
    String VendorName;
    String StateID;
    String CityID;
    String StateName;
    String CityName;
    String Priority;
    String IsActive;

    public SellingLocationModel(String vendorLocationID, String vendorID, String vendorName, String stateID, String cityID,
                                String stateName, String cityName, String priority, String isActive) {
        VendorLocationID = vendorLocationID;
        VendorID = vendorID;
        VendorName = vendorName;
        StateID = stateID;
        CityID = cityID;
        StateName = stateName;
        CityName = cityName;
        Priority = priority;
        IsActive = isActive;
    }

    public String getVendorLocationID() {
        return VendorLocationID;
    }

    public String getVendorID() {
        return VendorID;
    }

    public String getVendorName() {
        return VendorName;
    }

    public String getStateID() {
        return StateID;
    }

    public String getCityID() {
        return CityID;
    }

    public String getStateName() {
        return StateName;
    }

    public String getCityName() {
        return CityName;
    }

    public String getPriority() {
        return Priority;
    }

    public String getIsActive() {
        return IsActive;
    }
}
