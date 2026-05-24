package com.thvih.auth.model

import jakarta.persistence.*

@Entity
@Table(name = "roles")
class Rol(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(nullable = false, unique = true, length = 50)
    val nombre: String
)
