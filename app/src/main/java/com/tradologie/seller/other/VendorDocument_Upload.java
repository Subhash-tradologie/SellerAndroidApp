package com.tradologie.supplier.other;

import android.widget.TextView;

/**
 * Created by android on 03/05/18.
 */

public interface VendorDocument_Upload {
    void downloadDocuments(int position, String DocumentName, String documentExt, String documentUrl);
    void uploadDocument(int pos, TextView noFileChoose);
}
