package com.thvih.auth.config

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class JwtServiceTest {

    private lateinit var jwtService: JwtService
    private val testSecret = "4f78326e6c4a56586359556a35777a4a6e4d4679464e52516a73566b6c4e6231"
    private val testExpiration: Long = 86400000 // 1 día

    @BeforeEach
    fun setUp() {
        // En ms-auth inyectamos los valores por constructor
        jwtService = JwtService(testSecret, testExpiration)
    }

    @Test
    fun `generateToken should create a valid JWT string`() {
        // Arrange
        val username = "admin_test"
        val rol = "ADMIN"

        // Act
        val token = jwtService.generateToken(username, rol)

        // Assert
        assertNotNull(token)
        assertTrue(token.split(".").size == 3, "Un JWT válido debe tener 3 partes (Header, Payload, Signature)")
    }

    @Test
    fun `getUsernameFromToken should return the correct username`() {
        // Arrange
        val token = jwtService.generateToken("dr_gregory", "MEDICO")

        // Act
        val usernameExtracted = jwtService.getUsernameFromToken(token)

        // Assert
        assertEquals("dr_gregory", usernameExtracted)
    }

    @Test
    fun `validateToken should return true for a correctly generated token`() {
        // Arrange
        val token = jwtService.generateToken("paciente1", "PACIENTE")

        // Act
        val isValid = jwtService.validateToken(token)

        // Assert
        assertTrue(isValid)
    }
}
