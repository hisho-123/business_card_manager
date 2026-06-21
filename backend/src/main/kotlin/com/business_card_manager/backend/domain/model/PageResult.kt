package com.business_card_manager.backend.domain.model

data class PageResult<T>(
    val page: Int,
    val totalPages: Int,
    val size: Int,
    val total: Long,
    val items: List<T>
)
