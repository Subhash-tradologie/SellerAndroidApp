package com.tradologie.supplier.pojo;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * Created by android on 25/04/18.
 */

public interface Membership_VendorPlan {
    @FormUrlEncoded
    @POST("VendorMemberShipPlan")
    Call<ResultVendorPlan> getResult(@Field("Token") String token,
                                   @Field("VendorID") String VendorID);
}
