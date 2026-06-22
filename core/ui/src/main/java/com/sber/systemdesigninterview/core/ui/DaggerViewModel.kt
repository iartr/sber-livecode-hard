package com.sber.systemdesigninterview.core.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
inline fun <reified VM : ViewModel> daggerViewModel(
    key: String? = null,
    crossinline factory: () -> VM,
): VM = viewModel(
    key = key,
    factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = factory() as T
    },
)

// TODO: [Interview — Kotlin] 5. Здесь inline + reified + crossinline. Что будет, если убрать inline?

@Composable
inline fun <reified VM : ViewModel> daggerAssistedViewModel(
    key: String? = null,
    crossinline factory: (SavedStateHandle) -> VM,
): VM = viewModel(
    key = key,
    factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>,
            extras: CreationExtras,
        ): T = factory(extras.createSavedStateHandle()) as T
    },
)
