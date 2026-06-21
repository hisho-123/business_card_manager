package com.business_card_manager.backend.infrastructure.web

import com.business_card_manager.backend.domain.repository.FileStorageRepository
import com.business_card_manager.backend.infrastructure.security.AuthenticatedUser
import com.business_card_manager.backend.infrastructure.web.dto.*
import com.business_card_manager.backend.usecase.BusinessCardUsecase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/business-cards")
class BusinessCardController(
    private val businessCardUsecase: BusinessCardUsecase,
    private val fileStorageRepository: FileStorageRepository
) {

    @GetMapping
    fun listCards(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @RequestParam(value = "keyword", required = false) keyword: String?,
        @RequestParam(value = "sortBy", required = false) sortBy: String?,
        @RequestParam(value = "sortOrder", defaultValue = "asc") sortOrder: String,
        @RequestParam(value = "page", defaultValue = "1") page: Int,
        @RequestParam(value = "size", defaultValue = "20") size: Int
    ): ResponseEntity<BusinessCardListResponse> {
        val result = businessCardUsecase.listCards(
            userId = user.id,
            keyword = keyword,
            sortBy = sortBy,
            sortOrder = sortOrder,
            page = page,
            size = size
        )

        val response = BusinessCardListResponse(
            page = result.page,
            totalPages = result.totalPages,
            size = result.size,
            total = result.total,
            items = result.items.map { it.toSummaryResponse() }
        )

        return ResponseEntity.ok(response)
    }

    @PostMapping(consumes = ["multipart/form-data"])
    fun registerCard(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @RequestParam("companyName") companyName: String,
        @RequestParam("personName") personName: String,
        @RequestParam(value = "phoneNumber", required = false) phoneNumber: String?,
        @RequestParam(value = "email", required = false) email: String?,
        @RequestParam(value = "file", required = false) file: MultipartFile?
    ): ResponseEntity<BusinessCardDetailResponse> {
        val card = businessCardUsecase.registerCard(
            userId = user.id,
            companyName = companyName,
            personName = personName,
            phoneNumber = phoneNumber,
            email = email,
            fileBytes = file?.bytes,
            fileName = file?.originalFilename,
            contentType = file?.contentType
        )

        val fileUrl = card.filePath?.let { fileStorageRepository.generateUrl(it) }
        return ResponseEntity.status(HttpStatus.CREATED).body(card.toDetailResponse(fileUrl))
    }

    @GetMapping("/{id}")
    fun getCard(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @PathVariable("id") id: Long
    ): ResponseEntity<BusinessCardDetailResponse> {
        val card = businessCardUsecase.getCard(user.id, id)
        val fileUrl = card.filePath?.let { fileStorageRepository.generateUrl(it) }
        return ResponseEntity.ok(card.toDetailResponse(fileUrl))
    }

    @PutMapping("/{id}", consumes = ["multipart/form-data"])
    fun updateCard(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @PathVariable("id") id: Long,
        @RequestParam(value = "companyName", required = false) companyName: String?,
        @RequestParam(value = "personName", required = false) personName: String?,
        @RequestParam(value = "phoneNumber", required = false) phoneNumber: String?,
        @RequestParam(value = "email", required = false) email: String?,
        @RequestParam(value = "file", required = false) file: MultipartFile?
    ): ResponseEntity<BusinessCardDetailResponse> {
        val card = businessCardUsecase.updateCard(
            userId = user.id,
            id = id,
            companyName = companyName,
            personName = personName,
            phoneNumber = phoneNumber,
            email = email,
            fileBytes = file?.bytes,
            fileName = file?.originalFilename,
            contentType = file?.contentType
        )

        val fileUrl = card.filePath?.let { fileStorageRepository.generateUrl(it) }
        return ResponseEntity.ok(card.toDetailResponse(fileUrl))
    }

    @DeleteMapping("/{id}")
    fun deleteCard(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @PathVariable("id") id: Long
    ): ResponseEntity<Unit> {
        businessCardUsecase.deleteCard(user.id, id)
        return ResponseEntity.noContent().build()
    }
}
