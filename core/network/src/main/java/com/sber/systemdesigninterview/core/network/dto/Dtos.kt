package com.sber.systemdesigninterview.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---- Auth DTOs (custom JWT auth via RPC) ----

@Serializable
data class RegisterRequest(
    @SerialName("p_email") val email: String,
    @SerialName("p_password") val password: String,
)

@Serializable
data class RegisterResponse(
    @SerialName("user_id") val userId: String,
    val email: String,
)

@Serializable
data class LoginRequest(
    @SerialName("p_email") val email: String,
    @SerialName("p_password") val password: String,
)

@Serializable
data class LoginResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("user_id") val userId: String,
    @SerialName("expires_in") val expiresIn: Long,
)

@Serializable
data class RefreshRequest(
    @SerialName("p_user_id") val userId: String,
    @SerialName("p_refresh_token") val refreshToken: String,
)

@Serializable
data class RefreshResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("user_id") val userId: String,
    @SerialName("expires_in") val expiresIn: Long,
)

@Serializable
data class LogoutRequest(
    @SerialName("p_user_id") val userId: String,
)

// ---- Transfer RPC DTO ----

@Serializable
data class MakeTransferRequest(
    @SerialName("p_from_account_id") val fromAccountId: String,
    @SerialName("p_to_account_id") val toAccountId: String,
    @SerialName("p_amount_cents") val amountCents: Long,
    @SerialName("p_idempotency_key") val idempotencyKey: String,
)

// ---- PostgREST response DTOs ----

@Serializable
data class AccountDto(
    val id: String,
    val name: String,
    val type: String,
    @SerialName("balance_cents") val balanceCents: Long,
    val currency: String,
)

@Serializable
data class TransactionDto(
    val id: String,
    val type: String,
    @SerialName("amount_cents") val amountCents: Long,
    val currency: String,
    val timestamp: Long,
    val description: String,
    @SerialName("from_account_id") val fromAccountId: String? = null,
    @SerialName("to_account_id") val toAccountId: String? = null,
    val merchant: String? = null,
    val status: String,
)

@Serializable
data class TransferResponse(
    val id: String,
    val status: String,
)
