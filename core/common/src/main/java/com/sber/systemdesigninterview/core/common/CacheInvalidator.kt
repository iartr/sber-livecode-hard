package com.sber.systemdesigninterview.core.common

import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for invalidating cached data.
 * Feature modules can depend on this interface without knowing
 * which module provides the implementation.
 *
 * [invalidationEvents] emits after each successful invalidation so that
 * other features (e.g. transactions) can react and refresh their own caches.
 */
interface CacheInvalidator {
    val invalidationEvents: Flow<Unit>
    suspend fun invalidate()
}
