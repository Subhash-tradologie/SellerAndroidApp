package com.tradologie.supplier.other;

import java.io.Serializable;

/**
 * Created by android on 03/05/18.
 */

public class Vendor_Documents implements Serializable {

    String VendorDocumentID;
    String VendorID;
    String DocumentTypeID;
    String DocumentName;
    String DocumentType;
    String VendorDocument;
    String VendorDocumentURL;
    String Filename;
    String VendorDocumentType;
    String VendorContentType;
    String Description;

    public Vendor_Documents(String vendorDocumentID, String vendorID, String documentTypeID, String documentName,
                            String documentType, String vendorDocument, String vendorDocumentURL, String filename,
                            String vendorDocumentType, String vendorContentType, String description) {
        VendorDocumentID = vendorDocumentID;
        VendorID = vendorID;
        DocumentTypeID = documentTypeID;
        DocumentName = documentName;
        DocumentType = documentType;
        VendorDocument = vendorDocument;
        VendorDocumentURL = vendorDocumentURL;
        Filename = filename;
        VendorDocumentType = vendorDocumentType;
        VendorContentType = vendorContentType;
        Description = description;
    }

    public String getVendorDocumentID() {
        return VendorDocumentID;
    }

    public String getVendorID() {
        return VendorID;
    }

    public String getDocumentTypeID() {
        return DocumentTypeID;
    }

    public String getDocumentName() {
        return DocumentName;
    }

    public String getDocumentType() {
        return DocumentType;
    }

    public String getVendorDocument() {
        return VendorDocument;
    }

    public String getVendorDocumentURL() {
        return VendorDocumentURL;
    }

    public String getFilename() {
        return Filename;
    }

    public String getVendorDocumentType() {
        return VendorDocumentType;
    }

    public String getVendorContentType() {
        return VendorContentType;
    }

    public String getDescription() {
        return Description;
    }
}
