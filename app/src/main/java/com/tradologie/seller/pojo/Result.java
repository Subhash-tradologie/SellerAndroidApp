
package com.tradologie.supplier.pojo;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Result {

    @SerializedName("detail")
    @Expose
    private LoginControl_Detail detail;
    @SerializedName("success")
    @Expose
    private Integer success;

    @SerializedName("RegistrationStatus")
    @Expose
    private String RegistrationStatus;

    @SerializedName("message")
    @Expose
    private String message;

    public LoginControl_Detail getDetail() {
        return detail;
    }

    public void setDetail(LoginControl_Detail detail) {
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
