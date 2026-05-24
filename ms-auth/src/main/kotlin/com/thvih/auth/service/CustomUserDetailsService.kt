package com.thvih.auth.service

import com.thvih.auth.repository.UsuarioRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(
    private val usuarioRepository: UsuarioRepository
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val usuario = usuarioRepository.findByUsername(username)
            .orElseThrow { UsernameNotFoundException("Usuario no encontrado con nombre: $username") }

        return User(
            usuario.username,
            usuario.passwordHash,
            listOf(SimpleGrantedAuthority("ROLE_${usuario.rol.nombre}"))
        )
    }
}
