package com.libred.data.model.school

import kotlinx.serialization.Serializable

@Serializable
data class SchoolOption(
    val id: Int,
    val name: String,
)
