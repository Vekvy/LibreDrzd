package com.libred.data.model.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val at: String? = null,
    val timeOut: Long? = null,
    val errorMessage: String? = null,
    val message: String? = null,
)
