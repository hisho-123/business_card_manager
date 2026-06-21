package com.business_card_manager.backend.usecase

import com.business_card_manager.backend.domain.model.BusinessCard
import com.business_card_manager.backend.domain.model.PageResult

interface BusinessCardUsecase {
    fun registerCard(
        userId: Long,
        companyName: String,
        personName: String,
        phoneNumber: String?,
        email: String?,
        fileBytes: ByteArray?,
        fileName: String?,
        contentType: String?
    ): BusinessCard

    fun getCard(userId: Long, id: Long): BusinessCard

    fun updateCard(
        userId: Long,
        id: Long,
        companyName: String?,
        personName: String?,
        phoneNumber: String?,
        email: String?,
        fileBytes: ByteArray?,
        fileName: String?,
        contentType: String?
    ): BusinessCard

    fun deleteCard(userId: Long, id: Long)

    fun listCards(
        userId: Long,
        keyword: String?,
        sortBy: String?,
        sortOrder: String?,
        page: Int,
        size: Int
    ): PageResult<BusinessCard>
}
