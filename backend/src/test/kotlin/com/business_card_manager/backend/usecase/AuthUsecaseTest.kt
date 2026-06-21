package com.business_card_manager.backend.usecase

import com.business_card_manager.backend.domain.exception.AlreadyExistsException
import com.business_card_manager.backend.domain.model.User
import com.business_card_manager.backend.domain.repository.SessionRepository
import com.business_card_manager.backend.domain.repository.UserRepository
import com.business_card_manager.backend.domain.service.PasswordHasher
import com.business_card_manager.backend.domain.service.TokenService
import com.business_card_manager.backend.usecase.impl.AuthUsecaseImpl
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class AuthUsecaseTest {

    @Mock
    lateinit var userRepository: UserRepository

    @Mock
    lateinit var sessionRepository: SessionRepository

    @Mock
    lateinit var passwordHasher: PasswordHasher

    @Mock
    lateinit var tokenService: TokenService

    @InjectMocks
    lateinit var authUsecase: AuthUsecaseImpl

    @Test
    fun register_Success() {
        val email = "test@example.com"
        val password = "password123"
        val hashedPassword = "hashed_password123"
        val user = User(email = email, passwordHash = hashedPassword)

        whenever(userRepository.findByEmail(email)).thenReturn(null)
        whenever(passwordHasher.hash(password)).thenReturn(hashedPassword)
        whenever(userRepository.save(any())).thenReturn(user.copy(id = 1L))

        val result = authUsecase.register(email, password)

        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals(email, result.email)

        verify(userRepository).findByEmail(email)
        verify(passwordHasher).hash(password)
        verify(userRepository).save(any<User>())
    }

    @Test
    fun register_AlreadyExists() {
        val email = "test@example.com"
        val password = "password123"
        val existingUser = User(id = 1L, email = email, passwordHash = "hash")

        whenever(userRepository.findByEmail(email)).thenReturn(existingUser)

        assertThrows<AlreadyExistsException> {
            authUsecase.register(email, password)
        }

        verify(userRepository).findByEmail(email)
        verify(userRepository, never()).save(any())
    }
}
