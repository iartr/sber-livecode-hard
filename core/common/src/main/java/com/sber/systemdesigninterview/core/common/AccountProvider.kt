package com.sber.systemdesigninterview.core.common

import kotlinx.coroutines.flow.Flow

/**
 * Provides reactive access to account list.
 * Feature modules depend on this abstraction instead of each other.
 */

interface AccountProvider {
    /** Accounts available as transfer source (positive balance only). */
    fun observeSourceAccounts(): Flow<List<Account>>

    /** All accounts (for transfer destination, display, etc.). */
    fun observeAllAccounts(): Flow<List<Account>>
}
