package com.example.arogyasahayalocal.api;

import com.example.arogyasahayalocal.models.DefaultResponse;


import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface ApiService {

    @FormUrlEncoded
    @POST("login")
    Call<DefaultResponse> login(
        @Field("username") String username,
        @Field("password") String password
    );

}
