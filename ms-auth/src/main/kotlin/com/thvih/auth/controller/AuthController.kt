package com.thvih.auth.controller

import com.thvih.auth.dto.AuthRequest
import com.thvih.auth.dto.AuthResponse
import com.thvih.auth.dto.RegisterRequest
import com.thvih.auth.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/login")
    fun login(@RequestBody request: AuthRequest): ResponseEntity<AuthResponse> {
        return try {
            val response = authService.login(request)
            ResponseEntity.ok(response)
        } catch (e: Exception) {
            e.printStackTrace()
            ResponseEntity.status(401).body(AuthResponse("", e.message ?: "Error", ""))
        }
    }

    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> {
        return try {
            val response = authService.register(request)
            ResponseEntity.ok(response)
        } catch (e: Exception) {
            ResponseEntity.badRequest().build()
        }
    }

    @GetMapping("/validate")
    fun validateToken(@RequestHeader("Authorization") authHeader: String): ResponseEntity<String> {
        val token = authHeader.replace("Bearer ", "")
        val isValid = authService.validateToken(token)

        return if (isValid) {
            ResponseEntity.ok("Token is valid")
        } else {
            ResponseEntity.status(401).body("Token is invalid or expired")
        }
    }

    @PostMapping("/logout")
    fun logout(@RequestHeader("Authorization") authHeader: String): ResponseEntity<String> {
        val token = authHeader.replace("Bearer ", "")
        authService.logout(token)
        return ResponseEntity.ok("Successfully logged out")
    }
}
