package com.sber.systemdesigninterview.feature.accounts.data

import com.sber.systemdesigninterview.core.common.CacheInvalidator
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountCacheInvalidator @Inject constructor(
    private val repository: AccountRepository,
) : CacheInvalidator {

    internal var clock: () -> Long = System::currentTimeMillis

    private val mutex = Mutex()
    private var lastInvalidation = 0L

    private val _invalidationEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val invalidationEvents: Flow<Unit> = _invalidationEvents.asSharedFlow()

    override suspend fun invalidate() {
        val shouldRefresh = mutex.withLock {
            val now = clock()
            if (now - lastInvalidation < DEBOUNCE_MS) {
                false
            } else {
                lastInvalidation = now
                true
            }
        }
        if (shouldRefresh) {
            repository.refresh()
            _invalidationEvents.tryEmit(Unit)
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 5_000L
    }
}
