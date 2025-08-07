package com.example.holacompose.network

import com.example.holacompose.model.CosmeticResponse
import com.example.holacompose.model.FioResponse
import retrofit2.http.GET
import retrofit2.http.Headers

interface FortniteApiService {
    @Headers("Authorization: Bearer c688e6ba-887777bf-905bd4ba-f848cae1")
    @GET("shop")
    suspend fun getTienda(): FioResponse

    @Headers("Authorization: Bearer c688e6ba-887777bf-905bd4ba-f848cae1")
    @GET("cosmetics/br")
    suspend fun getCosmeticos(): CosmeticResponse
}
