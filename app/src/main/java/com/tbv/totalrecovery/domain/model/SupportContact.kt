package com.tbv.totalrecovery.domain.model

data class SupportContact(
    val id: String,
    val firstName: String,
    val lastName: String?,
    val phone: String,
    val isEditable: Boolean
)
