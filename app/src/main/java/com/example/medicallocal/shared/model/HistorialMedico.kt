package com.example.medicallocal.shared.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "historial_medico")
data class HistorialMedico(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val citaId: Long,
    val medicoId: Long,
    val pacienteId: Long,
    val medicoNombre: String,
    val pacienteNombre: String,
    val medicoEspecialidad: String = "",
    val medicoFotoPath: String = "",
    val pacienteFotoPath: String = "",
    val fecha: String,
    val diagnostico: String,
    val tratamiento: String,
    val medicamentos: String,
    val notas: String,
    val fechaRegistro: String
)
