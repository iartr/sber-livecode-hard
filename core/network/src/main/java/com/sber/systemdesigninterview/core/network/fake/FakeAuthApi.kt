package com.sber.systemdesigninterview.core.network.fake

import com.sber.systemdesigninterview.core.network.api.AuthApi
import com.sber.systemdesigninterview.core.network.dto.LoginRequest
import com.sber.systemdesigninterview.core.network.dto.LoginResponse
import com.sber.systemdesigninterview.core.network.dto.LogoutRequest
import com.sber.systemdesigninterview.core.network.dto.RefreshRequest
import com.sber.systemdesigninterview.core.network.dto.RefreshResponse
import com.sber.systemdesigninterview.core.network.dto.RegisterRequest
import com.sber.systemdesigninterview.core.network.dto.RegisterResponse
import kotlinx.coroutines.delay
import java.util.UUID

class FakeAuthApi : AuthApi {

    override suspend fun register(request: RegisterRequest): RegisterResponse {
        delay(800)
        if (request.email == "exists@test.com") {
            throw retrofit2.HttpException(
                retrofit2.Response.error<Any>(409, okhttp3.ResponseBody.create(null, "Email already exists"))
            )
        }
        if (request.email == "ratelimit@test.com") {
            throw retrofit2.HttpException(
                retrofit2.Response.error<Any>(429, okhttp3.ResponseBody.create(null, "Too many requests"))
            )
        }
        return RegisterResponse(userId = UUID.randomUUID().toString(), email = request.email)
    }

    override suspend fun login(request: LoginRequest): LoginResponse {
        delay(800)
        if (request.email.isBlank() || request.password.isBlank()) {
            throw retrofit2.HttpException(
                retrofit2.Response.error<Any>(401, okhttp3.ResponseBody.create(null, "Invalid credentials"))
            )
        }
        if (request.email == "fail@test.com") {
            throw retrofit2.HttpException(
                retrofit2.Response.error<Any>(401, okhttp3.ResponseBody.create(null, "Invalid credentials"))
            )
        }
        return LoginResponse(
            accessToken = "fake_jwt_${UUID.randomUUID()}",
            refreshToken = UUID.randomUUID().toString(),
            userId = "fake_user_${UUID.randomUUID()}",
            expiresIn = 3600,
        )
    }

    override suspend fun refresh(request: RefreshRequest): RefreshResponse {
        delay(300)
        return RefreshResponse(
            accessToken = "fake_jwt_refreshed_${UUID.randomUUID()}",
            refreshToken = UUID.randomUUID().toString(),
            userId = request.userId,
            expiresIn = 3600,
        )
    }

    override suspend fun logout(request: LogoutRequest) {
        delay(200)
    }
}
