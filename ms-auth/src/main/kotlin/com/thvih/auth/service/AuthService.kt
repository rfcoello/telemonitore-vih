package com.thvih.auth.service

import com.thvih.auth.config.JwtService
import com.thvih.auth.dto.AuthRequest
import com.thvih.auth.dto.AuthResponse
import com.thvih.auth.dto.RegisterRequest
import com.thvih.auth.model.Usuario
import com.thvih.auth.repository.RolRepository
import com.thvih.auth.repository.UsuarioRepository
import com.thvih.auth.repository.TokenBlacklistRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val usuarioRepository: UsuarioRepository,
    private val rolRepository: RolRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val tokenBlacklistRepository: TokenBlacklistRepository
) {

    fun login(request: AuthRequest): AuthResponse {
        val usuario = usuarioRepository.findByUsername(request.username)
            .orElseThrow { RuntimeException("Usuario no encontrado") }

        if (!passwordEncoder.matches(request.password, usuario.passwordHash)) {
            throw RuntimeException("Contraseña incorrecta")
        }

        val token = jwtService.generateToken(usuario.username, usuario.rol.nombre)

        return AuthResponse(
            token = token,
            username = usuario.username,
            rol = usuario.rol.nombre
        )
    }

    fun register(request: RegisterRequest): AuthResponse {
        if (usuarioRepository.existsByUsername(request.username)) {
            throw RuntimeException("El nombre de usuario ya está en uso")
        }

        val rol = rolRepository.findByNombre(request.rol)
            .orElseThrow { RuntimeException("Rol no encontrado") }

        val nuevoUsuario = Usuario(
            username = request.username,
            passwordHash = passwordEncoder.encode(request.password),
            rol = rol
        )

        usuarioRepository.save(nuevoUsuario)

        val token = jwtService.generateToken(nuevoUsuario.username, nuevoUsuario.rol.nombre)

        return AuthResponse(
            token = token,
            username = nuevoUsuario.username,
            rol = nuevoUsuario.rol.nombre
        )
    }
    
    fun logout(token: String) {
        val expirationTimeMs = jwtService.getExpirationFromToken(token)
        val timeRemaining = expirationTimeMs - System.currentTimeMillis()
        
        if (timeRemaining > 0) {
            tokenBlacklistRepository.saveToken(token, timeRemaining)
        }
    }

    fun validateToken(token: String): Boolean {
        if (tokenBlacklistRepository.isTokenBlacklisted(token)) {
            return false
        }
        return jwtService.validateToken(token)
    }
}
