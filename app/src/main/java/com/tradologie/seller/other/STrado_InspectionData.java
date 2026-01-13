package com.tradologie.supplier.other;

/**
 * Created by designer3 on 6/20/2017.
 */

public class STrado_InspectionData {
    String AuctionDocumentID;
    String AuctionSupplierID;
    String DocumentStatus;
    String DocumentType;
    String DocumentUrl;
    String FileExt;
    String FileName;
    String FileType;
    String Remark;

    public STrado_InspectionData(String AuctionDocumentID, String AuctionSupplierID, String DocumentStatus,String DocumentUrl, String DocumentType, String FileExt, String FileName, String FileType, String Remark) {
        super();
        this.AuctionDocumentID = AuctionDocumentID;
        this.AuctionSupplierID = AuctionSupplierID;
        this.DocumentStatus = DocumentStatus;
        this.DocumentUrl=DocumentUrl;
        this.DocumentType = DocumentType;
        this.FileExt = FileExt;
        this.FileName = FileName;
        this.FileType = FileType;
        this.Remark = Remark;
    }

    public String getAuctionDocumentID() {
        return AuctionDocumentID;
    }

    public String getAuctionSupplierID() {
        return AuctionSupplierID;
    }

    public String getDocumentStatus() {
        return DocumentStatus;
    }

    public String getDocumentUrl() {
        return DocumentUrl;
    }

    public String getDocumentType() {
        return DocumentType;
    }

    public String getFileExt() {
        return FileExt;
    }

    public String getFileName() {
        return FileName;
    }

    public String getFileType() {
        return FileType;
    }

    public String getRemark() {
        return Remark;
    }
}
