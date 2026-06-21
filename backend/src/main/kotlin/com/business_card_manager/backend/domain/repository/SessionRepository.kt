package com.business_card_manager.backend.domain.repository

import com.business_card_manager.backend.domain.model.Session

interface SessionRepository {
    fun save(session: Session): Session
    fun findById(id: String): Session?
    fun deleteById(id: String)
    fun deleteByUserId(userId: Long)
}
