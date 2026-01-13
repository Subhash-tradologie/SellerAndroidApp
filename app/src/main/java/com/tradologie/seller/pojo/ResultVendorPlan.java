
package com.tradologie.supplier.pojo;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ResultVendorPlan {

    @SerializedName("detail")
    @Expose
    private List<Membership_VendorDetail> detail = null;
    @SerializedName("success")
    @Expose
    private Integer success;
    @SerializedName("RegistrationStatus")
    @Expose
    private String registrationStatus;
    @SerializedName("message")
    @Expose
    private String message;

    public List<Membership_VendorDetail> getDetail() {
        return detail;
    }

    public void setDetail(List<Membership_VendorDetail> detail) {
        this.detail = detail;
    }

    public Integer getSuccess() {
        return success;
    }

    public void setSuccess(Integer success) {
        this.success = success;
    }

    public String getRegistrationStatus() {
        return registrationStatus;
    }

    public void setRegistrationStatus(String registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
