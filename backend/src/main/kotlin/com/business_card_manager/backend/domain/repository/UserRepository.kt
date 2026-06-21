package com.business_card_manager.backend.domain.repository

import com.business_card_manager.backend.domain.model.User

interface UserRepository {
    fun save(user: User): User
    fun findById(id: Long): User?
    fun findByEmail(email: String): User?
}
