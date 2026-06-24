package com.example.pantry.core.common

/**
 * Wrapper for operations that can succeed or fail with a typed error.
 * Provides a more explicit alternative to throwing exceptions in use cases.
 */
sealed interface Outcome<out T> {
    data class Success<T>(val value: T) : Outcome<T>
    data class Failure(val error: Throwable) : Outcome<Nothing>
}

inline fun <T> outcome(block: () -> T): Outcome<T> = runCatching(block)
    .fold(
        onSuccess = { Outcome.Success(it) },
        onFailure = { Outcome.Failure(it) },
    )

fun <T> Outcome<T>.getOrNull(): T? = when (this) {
    is Outcome.Success -> value
    is Outcome.Failure -> null
}

fun <T> Outcome<T>.getOrThrow(): T = when (this) {
    is Outcome.Success -> value
    is Outcome.Failure -> throw error
}
