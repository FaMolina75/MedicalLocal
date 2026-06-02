package com.example.medicallocal.medico.repository

import com.example.medicallocal.shared.database.MedicoDao
import com.example.medicallocal.shared.database.PacienteDao
import com.example.medicallocal.shared.database.CitaDao
import com.example.medicallocal.shared.database.HistorialMedicoDao
import com.example.medicallocal.shared.database.SolicitudPostposicionDao
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.model.HistorialMedico
import com.example.medicallocal.shared.model.SolicitudPostposicion
import kotlinx.coroutines.flow.Flow

class MedicoRepository(
    private val medicoDao: MedicoDao,
    private val pacienteDao: PacienteDao,
    private val citaDao: CitaDao,
    private val historialDao: HistorialMedicoDao,
    private val solicitudDao: SolicitudPostposicionDao
) {
    suspend fun getMedicoByUsuarioId(usuarioId: Long) = medicoDao.getByUsuarioId(usuarioId)

    suspend fun getMedicoById(id: Long) = medicoDao.getById(id)

    suspend fun getPacienteById(id: Long) = pacienteDao.getById(id)

    fun getCitasMedico(medicoId: Long): Flow<List<Cita>> = citaDao.getByMedicoId(medicoId)

    fun getHistorialMedico(medicoId: Long): Flow<List<HistorialMedico>> = historialDao.getByMedicoId(medicoId)

    fun getHistorialPaciente(pacienteId: Long): Flow<List<HistorialMedico>> = historialDao.getByPacienteId(pacienteId)

    suspend fun actualizarCita(cita: Cita) = citaDao.update(cita)

    suspend fun actualizarMedico(medico: Medico) = medicoDao.update(medico)

    suspend fun registrarHistorial(historial: HistorialMedico) = historialDao.insert(historial)
    
    suspend fun actualizarHistorial(historial: HistorialMedico) = historialDao.update(historial)

    suspend fun getHistorialById(id: Long) = historialDao.getById(id)

    suspend fun getHistorialByCitaId(citaId: Long) = historialDao.getByCitaId(citaId)
    
    fun getSolicitudesPendientes(medicoId: Long) = solicitudDao.getPendientesByMedico(medicoId)
    
    fun getSolicitudesPorCita(citaId: Long) = solicitudDao.getByCitaId(citaId)
    
    suspend fun updateSolicitud(solicitud: SolicitudPostposicion) = solicitudDao.update(solicitud)
    
    suspend fun getCitaById(id: Long) = citaDao.getById(id)
}
