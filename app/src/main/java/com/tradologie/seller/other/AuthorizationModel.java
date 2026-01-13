package com.tradologie.supplier.other;

/**
 * Created by android on 11/05/18.
 */

public class AuthorizationModel {
    String AuthorizedPersonID;
    String VendorID;
    String AuthorizePersonName;
    String Designation;
    String MobileNo;
    String EmailID;
    String Priority;
    String IsActive;

    public AuthorizationModel(String authorizedPersonID, String vendorID, String authorizePersonName, String designation, String mobileNo,
                              String emailID, String priority, String isActive) {
        AuthorizedPersonID = authorizedPersonID;
        VendorID = vendorID;
        AuthorizePersonName = authorizePersonName;
        Designation = designation;
        MobileNo = mobileNo;
        EmailID = emailID;
        Priority = priority;
        IsActive = isActive;
    }

    public String getAuthorizedPersonID() {
        return AuthorizedPersonID;
    }

    public String getVendorID() {
        return VendorID;
    }

    public String getAuthorizePersonName() {
        return AuthorizePersonName;
    }

    public String getDesignation() {
        return Designation;
    }

    public String getMobileNo() {
        return MobileNo;
    }

    public String getEmailID() {
        return EmailID;
    }

    public String getPriority() {
        return Priority;
    }

    public String getIsActive() {
        return IsActive;
    }
}
