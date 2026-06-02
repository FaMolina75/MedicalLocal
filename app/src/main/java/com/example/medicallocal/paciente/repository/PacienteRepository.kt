package com.example.medicallocal.paciente.repository

import com.example.medicallocal.shared.database.PacienteDao
import com.example.medicallocal.shared.database.CitaDao
import com.example.medicallocal.shared.database.HistorialMedicoDao
import com.example.medicallocal.shared.database.SolicitudPostposicionDao
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.HistorialMedico
import com.example.medicallocal.shared.model.SolicitudPostposicion
import kotlinx.coroutines.flow.Flow

class PacienteRepository(
    private val pacienteDao: PacienteDao,
    private val citaDao: CitaDao,
    private val historialDao: HistorialMedicoDao,
    private val solicitudDao: SolicitudPostposicionDao
) {
    suspend fun getPacienteByUsuarioId(usuarioId: Long) = pacienteDao.getByUsuarioId(usuarioId)

    fun getCitasPaciente(pacienteId: Long): Flow<List<Cita>> = citaDao.getByPacienteId(pacienteId)

    fun getHistorialPaciente(pacienteId: Long): Flow<List<HistorialMedico>> = historialDao.getByPacienteId(pacienteId)

    suspend fun getHistorialById(id: Long) = historialDao.getById(id)

    suspend fun agendarCita(cita: Cita) = citaDao.insert(cita)

    suspend fun solicitarPostposicion(solicitud: SolicitudPostposicion) = solicitudDao.insert(solicitud)
}
