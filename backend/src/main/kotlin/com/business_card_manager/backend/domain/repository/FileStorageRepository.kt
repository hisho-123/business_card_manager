package com.business_card_manager.backend.domain.repository

interface FileStorageRepository {
    fun upload(fileName: String, content: ByteArray, contentType: String): String
    fun generateUrl(filePath: String): String
    fun delete(filePath: String)
}
