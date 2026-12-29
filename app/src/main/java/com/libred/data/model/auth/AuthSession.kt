package com.libred.data.model.auth

import kotlinx.serialization.Serializable

@Serializable
data class AuthSession(
    val at: String,
    val schoolId: Int,
    val yearId: Int,
    val studentId: Int,
    val weekStart: String,
    val withLaAssigns: Boolean,
    val expiresAtMillis: Long,
    val studentName: String = "",
)
