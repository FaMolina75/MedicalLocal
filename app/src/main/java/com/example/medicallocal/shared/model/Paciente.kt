package com.example.medicallocal.shared.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pacientes")
data class Paciente(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val nombre: String,
    val nss: String,
    val edad: Int,
    val sexo: String,
    val telefono: String,
    val correo: String,
    val direccion: String,
    val fotoPath: String
)
