
package com.tradologie.supplier.pojo;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Result_Success {


    @SerializedName("success")
    @Expose
    private Integer success;

    @SerializedName("RegistrationStatus")
    @Expose
    private String RegistrationStatus;

    @SerializedName("message")
    @Expose
    private String message;


    public Integer getSuccess() {
        return success;
    }

    public void setSuccess(Integer success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRegistrationStatus() {
        return RegistrationStatus;
    }

    public void setRegistrationStatus(String registrationStatus) {
        RegistrationStatus = registrationStatus;
    }
}
