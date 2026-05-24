package com.thvih.gateway.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class JwtUtilTest {

    private lateinit var jwtUtil: JwtUtil
    private val testSecret = "4f78326e6c4a56586359556a35777a4a6e4d4679464e52516a73566b6c4e6231"

    @BeforeEach
    fun setUp() {
        // En el gateway, inyectamos el secreto directamente por constructor
        jwtUtil = JwtUtil(testSecret)
    }

    @Test
    fun `validateToken should return true for a valid token signed with same secret`() {
        // Arrange: Generar un token real firmado matemáticamente con el mismo secreto
        val key = Keys.hmacShaKeyFor(testSecret.toByteArray())
        val validToken = Jwts.builder()
            .subject("admin_test")
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + 86400000)) // Expira mañana
            .signWith(key)
            .compact()

        // Act
        val isValid = jwtUtil.validateToken(validToken)

        // Assert
        assertTrue(isValid, "El token válido debería ser aceptado por la aduana")
    }

    @Test
    fun `validateToken should return false for a token signed with a different secret (Hacker attack)`() {
        // Arrange: Hacker firma su propio token con un secreto inventado
        val hackerSecret = "1234567890123456789012345678901234567890123456789012345678901234"
        val hackerKey = Keys.hmacShaKeyFor(hackerSecret.toByteArray())
        
        val hackerToken = Jwts.builder()
            .subject("admin_test")
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + 86400000))
            .signWith(hackerKey)
            .compact()

        // Act
        val isValid = jwtUtil.validateToken(hackerToken)

        // Assert
        assertFalse(isValid, "El token del hacker debería ser rechazado por firma inválida")
    }

    @Test
    fun `validateToken should return false for an expired token`() {
        // Arrange: Generar un token con el secreto correcto, pero con fecha del pasado
        val key = Keys.hmacShaKeyFor(testSecret.toByteArray())
        val expiredToken = Jwts.builder()
            .subject("admin_test")
            .issuedAt(Date(System.currentTimeMillis() - 86400000)) // Hace un día
            .expiration(Date(System.currentTimeMillis() - 1000))   // Expiró hace 1 segundo
            .signWith(key)
            .compact()

        // Act
        val isValid = jwtUtil.validateToken(expiredToken)

        // Assert
        assertFalse(isValid, "El token expirado debería ser rechazado automáticamente")
    }

    @Test
    fun `validateToken should return false for complete garbage text`() {
        // Arrange
        val garbageToken = "Bearer soy-un-texto-inventado-que-obviamente-no-sirve"

        // Act
        val isValid = jwtUtil.validateToken(garbageToken)

        // Assert
        assertFalse(isValid, "La basura de texto debería ser rechazada")
    }
}
