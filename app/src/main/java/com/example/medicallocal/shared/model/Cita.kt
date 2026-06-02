package com.example.medicallocal.shared.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "citas")
data class Cita(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicoId: Long,
    val pacienteId: Long,
    val medicoNombre: String,
    val pacienteNombre: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val observaciones: String,
    val estado: String,
    val creadaPor: String,
    val fechaCreacion: String
)
