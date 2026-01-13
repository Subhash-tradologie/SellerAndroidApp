package com.tradologie.supplier.other;

import java.io.Serializable;

/**
 * Created by android on 20/04/18.
 */

public class BulkRetail_Model implements Serializable {
    String VendorRetailBulkID;
    String VendorID;
    String GroupID;
    String VendorName;
    String GroupName;
    String RetailMinQty;
    String RetailMaxQty;
    String BulkMinQty;
    String BulkMaxQty;
    String Priority;
    String Bidding;
    String IsActive;

    public BulkRetail_Model(String vendorRetailBulkID, String vendorID, String groupID, String vendorName, String groupName, String retailMinQty,
                            String retailMaxQty, String bulkMinQty, String bulkMaxQty, String priority, String bidding, String isActive) {
        VendorRetailBulkID = vendorRetailBulkID;
        VendorID = vendorID;
        GroupID = groupID;
        VendorName = vendorName;
        GroupName = groupName;
        RetailMinQty = retailMinQty;
        RetailMaxQty = retailMaxQty;
        BulkMinQty = bulkMinQty;
        BulkMaxQty = bulkMaxQty;
        Priority = priority;
        Bidding = bidding;
        IsActive = isActive;
    }

    public String getVendorRetailBulkID() {
        return VendorRetailBulkID;
    }

    public String getVendorID() {
        return VendorID;
    }

    public String getGroupID() {
        return GroupID;
    }

    public String getVendorName() {
        return VendorName;
    }

    public String getGroupName() {
        return GroupName;
    }

    public String getRetailMinQty() {
        return RetailMinQty;
    }

    public String getRetailMaxQty() {
        return RetailMaxQty;
    }

    public String getBulkMinQty() {
        return BulkMinQty;
    }

    public String getBulkMaxQty() {
        return BulkMaxQty;
    }

    public String getPriority() {
        return Priority;
    }

    public String getBidding() {
        return Bidding;
    }

    public String getIsActive() {
        return IsActive;
    }
}
