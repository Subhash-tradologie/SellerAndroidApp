package com.tradologie.supplier.pojo;

import com.tradologie.supplier.pojo.Result;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface GetLoginInterface {

    @FormUrlEncoded
    @POST("GetLoginControl")
    Call<Result> savePost(@Field("Token") String token, @Field("VendorID") String VendorID);
}
