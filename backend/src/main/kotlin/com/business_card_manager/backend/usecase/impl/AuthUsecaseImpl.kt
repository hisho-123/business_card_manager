package com.business_card_manager.backend.usecase.impl

import com.business_card_manager.backend.domain.exception.AlreadyExistsException
import com.business_card_manager.backend.domain.exception.InvalidInputException
import com.business_card_manager.backend.domain.exception.UnauthorizedException
import com.business_card_manager.backend.domain.model.EmailVerificationToken
import com.business_card_manager.backend.domain.model.Session
import com.business_card_manager.backend.domain.model.User
import com.business_card_manager.backend.domain.repository.EmailVerificationTokenRepository
import com.business_card_manager.backend.domain.repository.SessionRepository
import com.business_card_manager.backend.domain.repository.UserRepository
import com.business_card_manager.backend.domain.service.EmailService
import com.business_card_manager.backend.domain.service.PasswordHasher
import com.business_card_manager.backend.domain.service.TokenService
import com.business_card_manager.backend.usecase.AuthUsecase
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class AuthUsecaseImpl(
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
    private val emailVerificationTokenRepository: EmailVerificationTokenRepository,
    private val passwordHasher: PasswordHasher,
    private val tokenService: TokenService,
    private val emailService: EmailService,
    @Value("\${app.frontend-url}") private val frontendUrl: String
) : AuthUsecase {

    @Transactional
    override fun sendRegistrationEmail(email: String) {
        // メールアドレス重複チェック
        if (userRepository.findByEmail(email) != null) {
            throw AlreadyExistsException("Email is already registered.")
        }

        // 同一メールの既存トークンを削除（再送信対応）
        emailVerificationTokenRepository.deleteByEmail(email)

        // トークン生成・保存
        val token = UUID.randomUUID().toString()
        val expiredAt = LocalDateTime.now().plusHours(24)
        emailVerificationTokenRepository.save(
            EmailVerificationToken(
                token = token,
                email = email,
                expiredAt = expiredAt
            )
        )

        // 認証リンク生成・メール送信
        val verificationLink = "$frontendUrl/register/password?token=$token"
        emailService.sendRegistrationEmail(email, verificationLink)
    }

    @Transactional
    override fun completeRegistration(token: String, password: String): User {
        // トークン取得
        val verificationToken = emailVerificationTokenRepository.findByToken(token)
            ?: throw InvalidInputException("Invalid or expired registration token.")

        // 有効期限チェック
        if (verificationToken.isExpired) {
            emailVerificationTokenRepository.deleteByEmail(verificationToken.email)
            throw InvalidInputException("Registration token has expired.")
        }

        // メールアドレスの最終重複チェック
        if (userRepository.findByEmail(verificationToken.email) != null) {
            throw AlreadyExistsException("Email is already registered.")
        }

        // ユーザー作成
        val hashedPassword = passwordHasher.hash(password)
        val user = User(
            email = verificationToken.email,
            passwordHash = hashedPassword
        )
        val savedUser = userRepository.save(user)

        // 使用済みトークン削除
        emailVerificationTokenRepository.deleteByEmail(verificationToken.email)

        return savedUser
    }

    @Transactional
    override fun login(email: String, password: String): String {
        val user = userRepository.findByEmail(email)
            ?: throw UnauthorizedException("Invalid email or password.")

        if (user.isDeleted) {
            throw UnauthorizedException("User account is deleted.")
        }

        if (!passwordHasher.matches(password, user.passwordHash)) {
            throw UnauthorizedException("Invalid email or password.")
        }

        // 既存のセッションがあればクリーンアップ（オプショナル）
        user.id?.let { sessionRepository.deleteByUserId(it) }

        val sessionId = UUID.randomUUID().toString()
        val expiration = LocalDateTime.now().plusDays(1)
        val session = Session(
            id = sessionId,
            userId = user.id ?: throw IllegalStateException("User ID must not be null"),
            expiredAt = expiration
        )
        sessionRepository.save(session)

        return tokenService.generateToken(user.id, sessionId)
    }

    @Transactional(readOnly = true)
    override fun validateSession(token: String): User {
        val claims = tokenService.parseToken(token)
            ?: throw UnauthorizedException("Invalid or expired token.")

        val session = sessionRepository.findById(claims.sessionId)
            ?: throw UnauthorizedException("Session not found.")

        if (session.isExpired) {
            // トランザクション内で期限切れセッションを削除した方がよいが、readOnly = true にしているので、ここでは例外を投げるのみ
            throw UnauthorizedException("Session has expired.")
        }

        val user = userRepository.findById(claims.userId)
            ?: throw UnauthorizedException("User not found.")

        if (user.isDeleted) {
            throw UnauthorizedException("User account is deleted.")
        }

        return user
    }

    @Transactional
    override fun logout(token: String) {
        val claims = tokenService.parseToken(token) ?: return
        sessionRepository.deleteById(claims.sessionId)
    }
}
