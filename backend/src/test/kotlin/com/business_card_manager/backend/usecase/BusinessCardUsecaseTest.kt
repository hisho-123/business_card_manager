package com.business_card_manager.backend.usecase

import com.business_card_manager.backend.domain.exception.EntityNotFoundException
import com.business_card_manager.backend.domain.exception.UnauthorizedException
import com.business_card_manager.backend.domain.model.BusinessCard
import com.business_card_manager.backend.domain.repository.BusinessCardRepository
import com.business_card_manager.backend.domain.repository.FileStorageRepository
import com.business_card_manager.backend.usecase.impl.BusinessCardUsecaseImpl
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDateTime

@ExtendWith(MockitoExtension::class)
class BusinessCardUsecaseTest {

    @Mock
    lateinit var businessCardRepository: BusinessCardRepository

    @Mock
    lateinit var fileStorageRepository: FileStorageRepository

    @InjectMocks
    lateinit var businessCardUsecase: BusinessCardUsecaseImpl

    @Test
    fun registerCard_Success_WithFile() {
        val userId = 1L
        val company = "Test Co."
        val name = "John Doe"
        val phone = "090-0000-0000"
        val email = "john@example.com"
        val fileBytes = "dummy image content".toByteArray()
        val fileName = "card.png"
        val contentType = "image/png"

        val generatedFilePath = "unique-uuid_card.png"
        val expectedCard = BusinessCard(
            id = 10L,
            userId = userId,
            companyName = company,
            personName = name,
            phoneNumber = phone,
            email = email,
            filePath = generatedFilePath
        )

        whenever(fileStorageRepository.upload(any(), eq(fileBytes), eq(contentType)))
            .thenReturn(generatedFilePath)
        whenever(businessCardRepository.save(any()))
            .thenReturn(expectedCard)

        val result = businessCardUsecase.registerCard(
            userId, company, name, phone, email, fileBytes, fileName, contentType
        )

        assertNotNull(result)
        assertEquals(10L, result.id)
        assertEquals(generatedFilePath, result.filePath)

        verify(fileStorageRepository).upload(any(), eq(fileBytes), eq(contentType))
        verify(businessCardRepository).save(any())
    }

    @Test
    fun getCard_Success() {
        val userId = 1L
        val cardId = 10L
        val card = BusinessCard(id = cardId, userId = userId, companyName = "Test", personName = "John")

        whenever(businessCardRepository.findById(cardId)).thenReturn(card)

        val result = businessCardUsecase.getCard(userId, cardId)

        assertNotNull(result)
        assertEquals(cardId, result.id)
    }

    @Test
    fun getCard_NotFound() {
        val userId = 1L
        val cardId = 10L

        whenever(businessCardRepository.findById(cardId)).thenReturn(null)

        assertThrows<EntityNotFoundException> {
            businessCardUsecase.getCard(userId, cardId)
        }
    }

    @Test
    fun getCard_Deleted() {
        val userId = 1L
        val cardId = 10L
        val card = BusinessCard(
            id = cardId,
            userId = userId,
            companyName = "Test",
            personName = "John",
            deletedAt = LocalDateTime.now()
        )

        whenever(businessCardRepository.findById(cardId)).thenReturn(card)

        assertThrows<EntityNotFoundException> {
            businessCardUsecase.getCard(userId, cardId)
        }
    }

    @Test
    fun getCard_Unauthorized() {
        val userId = 1L
        val anotherUserId = 2L
        val cardId = 10L
        val card = BusinessCard(id = cardId, userId = anotherUserId, companyName = "Test", personName = "John")

        whenever(businessCardRepository.findById(cardId)).thenReturn(card)

        assertThrows<UnauthorizedException> {
            businessCardUsecase.getCard(userId, cardId)
        }
    }
}
