package com.sber.systemdesigninterview

import com.sber.systemdesigninterview.core.common.ApiResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiResultTest {

    @Test
    fun `Success map transforms data`() {
        val result: ApiResult<Int> = ApiResult.Success(42)
        val mapped = result.map { it.toString() }
        assertTrue(mapped is ApiResult.Success)
        assertEquals("42", (mapped as ApiResult.Success).data)
    }

    @Test
    fun `Error map returns same error`() {
        val result: ApiResult<Int> = ApiResult.Error(404, "Not found")
        val mapped = result.map { it.toString() }
        assertTrue(mapped is ApiResult.Error)
    }

    @Test
    fun `fromResponse catches exceptions`() {
        val result = ApiResult.fromResponse<Int> { throw RuntimeException("fail") }
        assertTrue(result is ApiResult.Error)
        assertEquals("fail", (result as ApiResult.Error).message)
    }

    @Test
    fun `fromResponse returns success`() {
        val result = ApiResult.fromResponse { 42 }
        assertTrue(result is ApiResult.Success)
        assertEquals(42, (result as ApiResult.Success).data)
    }

    @Test
    fun `out variance works`() {
        val stringResult: ApiResult<String> = ApiResult.Success("hello")
        val anyResult: ApiResult<Any> = stringResult
        assertTrue(anyResult is ApiResult.Success)
    }
}
