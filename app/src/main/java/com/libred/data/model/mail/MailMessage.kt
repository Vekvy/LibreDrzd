package com.libred.data.model.mail

import kotlinx.serialization.Serializable

@Serializable
data class MailMessage(
    val id: String,
    val author: String? = null,
    val subject: String? = null,
    val sent: String? = null,
)

@Serializable
data class MailRegistryRequest(
    val filterContext: MailFilterContext,
    val fields: List<String>,
    val page: Int,
    val pageSize: Int,
    val search: String?,
    val order: MailRegistryOrder,
)

@Serializable
data class MailFilterContext(
    val selectedData: List<MailFilter>,
)

@Serializable
data class MailFilter(
    val filterId: String,
    val filterValue: String,
    val filterText: String,
)

@Serializable
data class MailRegistryOrder(
    val fieldId: String,
    val ascending: Boolean,
)

@Serializable
data class MailRegistryResponse(
    val rows: List<MailMessage> = emptyList(),
    val page: Int = 1,
    val totalItems: Int = 0,
)
