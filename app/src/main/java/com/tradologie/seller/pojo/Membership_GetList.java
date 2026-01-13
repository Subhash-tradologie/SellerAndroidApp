package com.tradologie.supplier.pojo;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * Created by android on 23/04/18.
 */

public interface Membership_GetList {

    @FormUrlEncoded
    @POST("MemberShipPlanList")
    Call<MembershipResult> postData(@Field("Token") String token, @Field("VendorID") String VendorID);
}
