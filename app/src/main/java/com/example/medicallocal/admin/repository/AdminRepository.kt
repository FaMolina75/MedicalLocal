package com.example.medicallocal.admin.repository

import com.example.medicallocal.shared.database.UsuarioDao
import com.example.medicallocal.shared.database.MedicoDao
import com.example.medicallocal.shared.database.PacienteDao
import com.example.medicallocal.shared.database.CitaDao
import com.example.medicallocal.shared.database.SolicitudPostposicionDao
import com.example.medicallocal.shared.model.Usuario
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.model.Paciente
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.SolicitudPostposicion
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminRepository(
    private val usuarioDao: UsuarioDao,
    private val medicoDao: MedicoDao,
    private val pacienteDao: PacienteDao,
    private val citaDao: CitaDao,
    private val solicitudDao: SolicitudPostposicionDao
) {
    val allMedicos: Flow<List<Medico>> = medicoDao.getAll()
    val allPacientes: Flow<List<Paciente>> = pacienteDao.getAll()
    val allCitas: Flow<List<Cita>> = citaDao.getAll()

    fun getCitasHoy(): Flow<List<Cita>> {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        return citaDao.getByFecha(today)
    }

    suspend fun getMedicoById(id: Long): Medico? = medicoDao.getById(id)

    suspend fun insertMedicoConUsuario(usuario: Usuario, medico: Medico) {
        val usuarioId = usuarioDao.insert(usuario)
        val medicoConId = medico.copy(usuarioId = usuarioId)
        medicoDao.insert(medicoConId)
    }

    suspend fun updateMedico(medico: Medico) {
        medicoDao.update(medico)
        usuarioDao.getById(medico.usuarioId)?.let { usuario ->
            usuarioDao.update(usuario.copy(nombre = medico.nombre, fotoPath = medico.fotoPath))
        }
    }

    suspend fun updateMedicoEstado(medico: Medico, nuevoEstado: String) {
        medicoDao.update(medico.copy(estado = nuevoEstado))
        usuarioDao.getById(medico.usuarioId)?.let { usuario ->
            usuarioDao.update(usuario.copy(activo = nuevoEstado == "Activo"))
        }
    }

    suspend fun deleteMedico(medico: Medico) {
        medicoDao.delete(medico)
        usuarioDao.getById(medico.usuarioId)?.let {
            usuarioDao.delete(it)
        }
    }

    // --- Pacientes ---
    suspend fun getPacienteById(id: Long): Paciente? = pacienteDao.getById(id)
    suspend fun insertPacienteConUsuario(usuario: Usuario, paciente: Paciente) {
        val usuarioId = usuarioDao.insert(usuario)
        val pacienteConId = paciente.copy(usuarioId = usuarioId)
        pacienteDao.insert(pacienteConId)
    }
    suspend fun updatePaciente(paciente: Paciente) {
        pacienteDao.update(paciente)
        usuarioDao.getById(paciente.usuarioId)?.let { usuario ->
            usuarioDao.update(usuario.copy(nombre = paciente.nombre, fotoPath = paciente.fotoPath))
        }
    }
    suspend fun deletePaciente(paciente: Paciente) {
        pacienteDao.delete(paciente)
        usuarioDao.getById(paciente.usuarioId)?.let { usuarioDao.delete(it) }
    }

    // --- Citas ---
    suspend fun getCitaById(id: Long) = citaDao.getById(id)
    suspend fun insertCita(cita: Cita) = citaDao.insert(cita)
    suspend fun updateCita(cita: Cita) = citaDao.update(cita)
    suspend fun deleteCita(cita: Cita) = citaDao.delete(cita)
    
    fun getSolicitudesByCita(citaId: Long) = solicitudDao.getByCitaId(citaId)
    suspend fun updateSolicitud(solicitud: SolicitudPostposicion) = solicitudDao.update(solicitud)

    suspend fun getUsuarioByCorreo(correo: String) = usuarioDao.getByCorreo(correo)
}
