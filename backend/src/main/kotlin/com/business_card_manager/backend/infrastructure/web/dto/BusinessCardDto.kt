package com.business_card_manager.backend.infrastructure.web.dto

import com.business_card_manager.backend.domain.model.BusinessCard

data class BusinessCardSummaryResponse(
    val id: Long,
    val companyName: String,
    val personName: String,
    val phoneNumber: String?,
    val email: String?
)

data class BusinessCardDetailResponse(
    val id: Long,
    val companyName: String,
    val personName: String,
    val phoneNumber: String?,
    val email: String?,
    val fileUrl: String?
)

data class BusinessCardListResponse(
    val page: Int,
    val totalPages: Int,
    val size: Int,
    val total: Long,
    val items: List<BusinessCardSummaryResponse>
)

fun BusinessCard.toSummaryResponse(): BusinessCardSummaryResponse {
    return BusinessCardSummaryResponse(
        id = id ?: throw IllegalStateException("Card ID must not be null"),
        companyName = companyName,
        personName = personName,
        phoneNumber = phoneNumber,
        email = email
    )
}

fun BusinessCard.toDetailResponse(fileUrl: String?): BusinessCardDetailResponse {
    return BusinessCardDetailResponse(
        id = id ?: throw IllegalStateException("Card ID must not be null"),
        companyName = companyName,
        personName = personName,
        phoneNumber = phoneNumber,
        email = email,
        fileUrl = fileUrl
    )
}
