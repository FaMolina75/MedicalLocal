package com.example.medicallocal.shared.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solicitudes_postposicion")
data class SolicitudPostposicion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val citaId: Long,
    val pacienteId: Long,
    val medicoId: Long,
    val fechaPropuesta: String,
    val motivo: String,
    val estado: String,
    val fechaSolicitud: String
)
