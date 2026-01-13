package com.tradologie.supplier.pojo;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * Created by android on 25/04/18.
 */

public interface Membership_Submit {
    @FormUrlEncoded
    @POST("UpdateMembershipDetail")
    Call<Result_Success> getResult(@Field("Token") String token,
                                   @Field("VendorID") String VendorID,
                                   @Field("MembershipTypeID") String MembershipTypeID);
}
