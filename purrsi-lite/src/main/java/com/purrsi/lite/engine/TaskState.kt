package com.purrsi.lite.engine

/**
 * The one shape every heavy task reports through.
 *
 * `Idle` and `Processing` are states a screen can be recreated into (rotation mid-download must
 * come back to "still downloading", not to a blank screen), so `progress` is carried in the
 * state rather than in the view. `Error` carries a message that is already safe to show — the
 * engine decides what a user may see, the UI never formats an exception.
 */
sealed interface TaskState<out T> {
    data object Idle : TaskState<Nothing>
    data class Processing(val progress: Float? = null, val note: String? = null) : TaskState<Nothing>
    data class Success<T>(val data: T) : TaskState<T>
    data class Error(val message: String, val retryable: Boolean = true) : TaskState<Nothing>
}
