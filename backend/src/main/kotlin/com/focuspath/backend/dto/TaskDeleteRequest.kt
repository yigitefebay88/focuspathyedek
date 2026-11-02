package com.focuspath.backend.dto

data class TaskDeleteRequest(
    val email: String,
    val ids: List<Long> // local (Android) task ids
)
