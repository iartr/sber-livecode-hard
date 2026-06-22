package com.sber.systemdesigninterview.core.common

// TODO: [Interview — Kotlin] 3. ApiResult — sealed class, а AuthError — sealed interface. Когда что выбирать?

// TODO: [Interview — Kotlin] 4. ApiResult.Error наследует ApiResult<Nothing>. Почему Nothing?
//  Почему компилируется присвоение Error к ApiResult<String>? Что такое ковариантность (out T)?

// TODO: [Interview — SOLID] 5. ApiResult — sealed class, обработка через when без else.
//  Помогает это OCP («открыто для расширения, закрыто для модификации») или нарушает?
//  Что произойдёт при добавлении нового подтипа? Где это поведение лучше — а где хуже,
//  чем у открытой иерархии (interface + любые реализации)?

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val code: Int, val message: String) : ApiResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    fun <R> map(transform: (T) -> R): ApiResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
    }

    suspend fun <R> flatMap(transform: suspend (T) -> ApiResult<R>): ApiResult<R> = when (this) {
        is Success -> transform(data)
        is Error -> this
    }

    companion object {
        inline fun <reified T> fromResponse(block: () -> T): ApiResult<T> {
            return try {
                Success(block())
            } catch (e: Exception) {
                Error(code = -1, message = e.message ?: "Unknown error")
            }
        }
    }
}
