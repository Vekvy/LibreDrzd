package com.libred.data.storage

import com.libred.data.model.auth.AuthSession
import com.libred.data.model.school.SchoolSelection
import kotlinx.serialization.Serializable

@Serializable
data class StoredAuth(
    val username: String,
    val passwordHash: String,
    val passwordLength: Int,
    val school: SchoolSelection,
    val session: AuthSession,
    val cookies: List<String> = emptyList(),
)
