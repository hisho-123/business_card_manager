package com.business_card_manager.backend.infrastructure.database.repository

import com.business_card_manager.backend.infrastructure.database.entity.BusinessCardJpaEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface BusinessCardJpaRepository : JpaRepository<BusinessCardJpaEntity, Long> {

    @Query(
        """
        SELECT b FROM BusinessCardJpaEntity b 
        WHERE b.userId = :userId 
          AND b.deletedAt IS NULL 
          AND (:keyword IS NULL OR :keyword = '' OR LOWER(b.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(b.personName) LIKE LOWER(CONCAT('%', :keyword, '%')))
        """
    )
    fun findAllActive(
        @Param("userId") userId: Long,
        @Param("keyword") keyword: String?,
        pageable: Pageable
    ): Page<BusinessCardJpaEntity>
}
