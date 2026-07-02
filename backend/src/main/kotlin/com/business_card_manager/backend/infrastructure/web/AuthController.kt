package com.business_card_manager.backend.infrastructure.web

import com.business_card_manager.backend.infrastructure.web.dto.LoginRequest
import com.business_card_manager.backend.infrastructure.web.dto.LoginResponse
import com.business_card_manager.backend.infrastructure.web.dto.RegisterPasswordRequest
import com.business_card_manager.backend.infrastructure.web.dto.RegisterRequest
import com.business_card_manager.backend.usecase.AuthUsecase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authUsecase: AuthUsecase
) {

    /**
     * Step 1: メールアドレスを受け取り、重複チェックの上、認証メールを送信する。
     */
    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<Unit> {
        authUsecase.sendRegistrationEmail(request.email)
        return ResponseEntity.ok().build()
    }

    /**
     * Step 2: メール内リンクのトークンとパスワードを受け取り、ユーザー登録を完了する。
     */
    @PostMapping("/register/password")
    fun registerPassword(@Valid @RequestBody request: RegisterPasswordRequest): ResponseEntity<Unit> {
        authUsecase.completeRegistration(request.token, request.password)
        return ResponseEntity.status(HttpStatus.CREATED).build()
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val token = authUsecase.login(request.email, request.password)
        return ResponseEntity.ok(LoginResponse(token))
    }

    @PostMapping("/logout")
    fun logout(@RequestHeader("Authorization") authHeader: String?): ResponseEntity<Unit> {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            val token = authHeader.substring(7)
            authUsecase.logout(token)
        }
        return ResponseEntity.noContent().build()
    }
}
