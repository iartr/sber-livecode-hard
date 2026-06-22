package com.sber.systemdesigninterview.di

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import javax.inject.Inject
import javax.inject.Provider

class DaggerWorkerFactory @Inject constructor(
    private val factories: Map<Class<*>,
        @JvmSuppressWildcards Provider<WorkerCreator>>,
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? {
        val clazz = try {
            Class.forName(workerClassName)
        } catch (_: ClassNotFoundException) {
            return null
        }
        return factories[clazz]?.get()?.create(appContext, workerParameters)
    }
}

fun interface WorkerCreator {
    fun create(context: Context, params: WorkerParameters): ListenableWorker
}
