package com.sap.codelab.utils

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resumeWithException

/**
 * Extension function to convert Google Play Services Task to coroutine suspend function.
 */
suspend fun <T> Task<T>.await(): T {
    return suspendCancellableCoroutine { cont ->
        addOnCompleteListener { task ->
            if (task.exception == null) {
                if (task.isCanceled) {
                    cont.cancel()
                } else {
                    cont.resumeWith(Result.success(task.result))
                }
            } else {
                cont.resumeWithException(task.exception!!)
            }
        }
    }
}
