package com.tradologie.supplier.other;

import java.io.Serializable;

/**
 * Created by android on 01/05/18.
 */

public class TimeZones implements Serializable {
    String Id;
    String DisplayName;

    public TimeZones(String id, String displayName) {
        Id = id;
        DisplayName = displayName;
    }

    public String getId() {
        return Id;
    }

    public String getDisplayName() {
        return DisplayName;
    }

    @Override
    public String toString() {
        return DisplayName;
    }
}
