package com.purrsi.lite.chat

/**
 * One line in the conversation.
 *
 * `id` is assigned by the store so `DiffUtil` (and any future list diffing) has a stable key without comparing
 * text. `pending` exists because the send path is asynchronous: a user message appears the instant the button is
 * pressed, and is only marked settled when the reply arrives. Without that flag the UI cannot tell "we sent this"
 * from "we are still trying to send this", which is the difference between a chat that feels instant and one that
 * feels broken on a slow connection.
 */
data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
    val pending: Boolean = false,
    val failed: Boolean = false
)
