package com.thvih.auth.repository

import com.thvih.auth.model.Rol
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface RolRepository : JpaRepository<Rol, Int> {
    fun findByNombre(nombre: String): Optional<Rol>
}
