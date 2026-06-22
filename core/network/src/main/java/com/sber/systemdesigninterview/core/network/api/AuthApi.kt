package com.sber.systemdesigninterview.core.network.api

import com.sber.systemdesigninterview.core.network.dto.LoginRequest
import com.sber.systemdesigninterview.core.network.dto.LoginResponse
import com.sber.systemdesigninterview.core.network.dto.LogoutRequest
import com.sber.systemdesigninterview.core.network.dto.RefreshRequest
import com.sber.systemdesigninterview.core.network.dto.RefreshResponse
import com.sber.systemdesigninterview.core.network.dto.RegisterRequest
import com.sber.systemdesigninterview.core.network.dto.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("rpc/register_user")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("rpc/login_user")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("rpc/refresh_session")
    suspend fun refresh(@Body request: RefreshRequest): RefreshResponse

    @POST("rpc/logout_user")
    suspend fun logout(@Body request: LogoutRequest)
}
