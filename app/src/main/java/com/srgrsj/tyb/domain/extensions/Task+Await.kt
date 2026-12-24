package com.srgrsj.tyb.domain.extensions

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resumeWithException

suspend fun <T> Task<T>.await(): T {
    if (!isComplete) return awaitCompletion()

    val failure = exception
    if (failure != null) throw failure
    if (isCanceled) {
        throw CancellationException("Task $this was cancelled normally.")
    }
    return result
}

private suspend fun <T> Task<T>.awaitCompletion(): T =
    suspendCancellableCoroutine { continuation ->
        addOnCompleteListener {
            val failure = exception
            if (failure == null) {
                continuation.cancel()
            } else {
                continuation.resumeWithException(failure)
            }
        }
    }
