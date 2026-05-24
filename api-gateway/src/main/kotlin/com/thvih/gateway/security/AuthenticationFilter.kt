package com.thvih.gateway.security

import com.fasterxml.jackson.databind.ObjectMapper
import com.thvih.gateway.exception.ErrorResponse
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.time.LocalDateTime

@Component
class AuthenticationFilter(
    private val jwtUtil: JwtUtil,
    private val objectMapper: ObjectMapper
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val path = request.requestURI

        // 1. Definir rutas públicas que no necesitan token
        val isPublicRoute = path.startsWith("/auth/login") || 
                            path.startsWith("/auth/register") ||
                            path.startsWith("/v3/api-docs") ||
                            path.startsWith("/swagger-ui")

        if (isPublicRoute) {
            filterChain.doFilter(request, response)
            return
        }

        // 2. Extraer el token
        val authHeader = request.getHeader("Authorization")
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            rejectRequest(response, "Authorization header is missing or invalid", path)
            return
        }

        val token = authHeader.substring(7)

        // 3. Validar el token usando JwtUtil
        if (!jwtUtil.validateToken(token)) {
            rejectRequest(response, "Token is invalid or expired", path)
            return
        }

        // 4. Si es válido, dejar pasar la petición al enrutador de Spring Cloud Gateway
        filterChain.doFilter(request, response)
    }

    private fun rejectRequest(response: HttpServletResponse, message: String, path: String) {
        response.status = HttpServletResponse.SC_UNAUTHORIZED
        response.contentType = "application/json"
        
        val errorResponse = ErrorResponse(
            timestamp = LocalDateTime.now(),
            status = HttpServletResponse.SC_UNAUTHORIZED,
            error = "Unauthorized",
            message = message,
            path = path
        )
        
        response.writer.write(objectMapper.writeValueAsString(errorResponse))
    }
}
