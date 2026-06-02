package com.example.medicallocal.shared.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicos")
data class Medico(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val nombre: String,
    val especialidad: String,
    val cedula: String,
    val telefono: String,
    val correo: String,
    val fotoPath: String,
    val estado: String
)
