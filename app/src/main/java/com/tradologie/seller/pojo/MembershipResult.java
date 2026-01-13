
package com.tradologie.supplier.pojo;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MembershipResult {

    @SerializedName("detail")
    @Expose
    private List<MembershipDetail> detail = null;
    @SerializedName("success")
    @Expose
    private Integer success;

    @SerializedName("RegistrationStatus")
    @Expose
    private String RegistrationStatus;

    @SerializedName("message")
    @Expose
    private String message;

    public List<MembershipDetail> getDetail() {
        return detail;
    }

    public void setDetail(List<MembershipDetail> detail) {
        this.detail = detail;
    }

    public Integer getSuccess() {
        return success;
    }

    public void setSuccess(Integer success) {
        this.success = success;
    }

    public String getRegistrationStatus() {
        return RegistrationStatus;
    }

    public void setRegistrationStatus(String registrationStatus) {
        RegistrationStatus = registrationStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
