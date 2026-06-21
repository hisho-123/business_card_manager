package com.business_card_manager.backend.infrastructure.security

import com.business_card_manager.backend.usecase.AuthUsecase
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val authUsecase: AuthUsecase
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            val token = authHeader.substring(7)
            try {
                val user = authUsecase.validateSession(token)
                val authenticatedUser = AuthenticatedUser(
                    id = user.id ?: throw IllegalStateException("User ID must not be null"),
                    email = user.email
                )
                val authentication = UsernamePasswordAuthenticationToken(
                    authenticatedUser,
                    null,
                    emptyList()
                )
                authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
                SecurityContextHolder.getContext().authentication = authentication
            } catch (e: Exception) {
                // 認証エラー時はSecurityContextに設定しないことで、Spring Securityの認可機能に処理を委ねる
            }
        }
        filterChain.doFilter(request, response)
    }
}
