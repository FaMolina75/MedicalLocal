package com.example.medicallocal.shared.constants

object AppConstants {
    // Roles de usuario
    const val ROL_ADMIN = "ADMIN"
    const val ROL_MEDICO = "MEDICO"
    const val ROL_PACIENTE = "PACIENTE"

    // Estados de Cita
    const val ESTADO_CITA_PROGRAMADA = "PROGRAMADA"
    const val ESTADO_CITA_COMPLETADA = "COMPLETADA"
    const val ESTADO_CITA_CANCELADA = "CANCELADA"
    const val ESTADO_CITA_POSPUESTA = "POSPUESTA"

    // Estados de Solicitud de Postposición
    const val ESTADO_SOLICITUD_PENDIENTE = "PENDIENTE"
    const val ESTADO_SOLICITUD_APROBADA = "APROBADA"
    const val ESTADO_SOLICITUD_RECHAZADA = "RECHAZADA"

    // Lista de especialidades
    val ESPECIALIDADES = listOf(
        "Medicina General",
        "Pediatría",
        "Cardiología",
        "Dermatología",
        "Ginecología",
        "Oftalmología",
        "Traumatología",
        "Psiquiatría",
        "Neurología",
        "Odontología"
    )

    // Almacenamiento
    const val CARPETA_FOTOS = "Medical/Fotos"
}
