package com.thvih.auth.repository

import com.thvih.auth.model.Usuario
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface UsuarioRepository : JpaRepository<Usuario, Int> {
    fun findByUsername(username: String): Optional<Usuario>
    fun existsByUsername(username: String): Boolean
}
