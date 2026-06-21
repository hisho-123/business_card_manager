package com.business_card_manager.backend.usecase.impl

import com.business_card_manager.backend.domain.exception.EntityNotFoundException
import com.business_card_manager.backend.domain.exception.UnauthorizedException
import com.business_card_manager.backend.domain.model.BusinessCard
import com.business_card_manager.backend.domain.model.PageResult
import com.business_card_manager.backend.domain.repository.BusinessCardRepository
import com.business_card_manager.backend.domain.repository.FileStorageRepository
import com.business_card_manager.backend.usecase.BusinessCardUsecase
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class BusinessCardUsecaseImpl(
    private val businessCardRepository: BusinessCardRepository,
    private val fileStorageRepository: FileStorageRepository
) : BusinessCardUsecase {

    @Transactional
    override fun registerCard(
        userId: Long,
        companyName: String,
        personName: String,
        phoneNumber: String?,
        email: String?,
        fileBytes: ByteArray?,
        fileName: String?,
        contentType: String?
    ): BusinessCard {
        var savedFilePath: String? = null

        if (fileBytes != null && fileName != null && contentType != null) {
            val uniqueFileName = "${UUID.randomUUID()}_${fileName}"
            savedFilePath = fileStorageRepository.upload(uniqueFileName, fileBytes, contentType)
        }

        val card = BusinessCard(
            userId = userId,
            companyName = companyName,
            personName = personName,
            phoneNumber = phoneNumber,
            email = email,
            filePath = savedFilePath
        )

        return businessCardRepository.save(card)
    }

    @Transactional(readOnly = true)
    override fun getCard(userId: Long, id: Long): BusinessCard {
        val card = businessCardRepository.findById(id)
            ?: throw EntityNotFoundException("Business card not found.")

        if (card.isDeleted) {
            throw EntityNotFoundException("Business card not found.")
        }

        if (card.userId != userId) {
            throw UnauthorizedException("You do not have permission to access this business card.")
        }

        return card
    }

    @Transactional
    override fun updateCard(
        userId: Long,
        id: Long,
        companyName: String?,
        personName: String?,
        phoneNumber: String?,
        email: String?,
        fileBytes: ByteArray?,
        fileName: String?,
        contentType: String?
    ): BusinessCard {
        val existingCard = businessCardRepository.findById(id)
            ?: throw EntityNotFoundException("Business card not found.")

        if (existingCard.isDeleted) {
            throw EntityNotFoundException("Business card not found.")
        }

        if (existingCard.userId != userId) {
            throw UnauthorizedException("You do not have permission to modify this business card.")
        }

        var newFilePath = existingCard.filePath

        if (fileBytes != null && fileName != null && contentType != null) {
            // 古いファイルがあればS3から削除
            existingCard.filePath?.let {
                try {
                    fileStorageRepository.delete(it)
                } catch (e: Exception) {
                    // ログ出力など。ここでは握り潰さず進めるか、もしくはエラー処理
                }
            }

            // 新しいファイルのアップロード
            val uniqueFileName = "${UUID.randomUUID()}_${fileName}"
            newFilePath = fileStorageRepository.upload(uniqueFileName, fileBytes, contentType)
        }

        val updatedCard = existingCard.copy(
            companyName = companyName ?: existingCard.companyName,
            personName = personName ?: existingCard.personName,
            phoneNumber = phoneNumber ?: existingCard.phoneNumber,
            email = email ?: existingCard.email,
            filePath = newFilePath,
            updatedAt = LocalDateTime.now()
        )

        return businessCardRepository.save(updatedCard)
    }

    @Transactional
    override fun deleteCard(userId: Long, id: Long) {
        val existingCard = businessCardRepository.findById(id)
            ?: throw EntityNotFoundException("Business card not found.")

        if (existingCard.isDeleted) {
            return // すでに論理削除されている場合は何もしない
        }

        if (existingCard.userId != userId) {
            throw UnauthorizedException("You do not have permission to delete this business card.")
        }

        val deletedCard = existingCard.copy(
            deletedAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        businessCardRepository.save(deletedCard)
    }

    @Transactional(readOnly = true)
    override fun listCards(
        userId: Long,
        keyword: String?,
        sortBy: String?,
        sortOrder: String?,
        page: Int,
        size: Int
    ): PageResult<BusinessCard> {
        return businessCardRepository.findAll(userId, keyword, sortBy, sortOrder, page, size)
    }
}
