package com.business_card_manager.backend.infrastructure.database

import com.business_card_manager.backend.domain.model.User
import com.business_card_manager.backend.domain.repository.UserRepository
import com.business_card_manager.backend.infrastructure.database.entity.UserJpaEntity
import com.business_card_manager.backend.infrastructure.database.repository.UserJpaRepository
import org.springframework.stereotype.Component

@Component
class UserRepositoryImpl(
    private val userJpaRepository: UserJpaRepository
) : UserRepository {

    override fun save(user: User): User {
        val entity = UserJpaEntity.fromDomain(user)
        return userJpaRepository.save(entity).toDomain()
    }

    override fun findById(id: Long): User? {
        return userJpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override fun findByEmail(email: String): User? {
        return userJpaRepository.findByEmail(email)?.toDomain()
    }
}
