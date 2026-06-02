package com.example.medicallocal.paciente.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medicallocal.paciente.repository.PacienteRepository
import com.example.medicallocal.shared.model.Paciente
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.HistorialMedico
import com.example.medicallocal.shared.model.SolicitudPostposicion
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.database.MedicoDao
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class PacienteViewModel(
    private val repository: PacienteRepository,
    private val medicoDao: MedicoDao
) : ViewModel() {

    private val _paciente = MutableStateFlow<Paciente?>(null)
    val paciente: StateFlow<Paciente?> = _paciente.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    fun cargarPaciente(usuarioId: Long) {
        viewModelScope.launch {
            _paciente.value = repository.getPacienteByUsuarioId(usuarioId)
        }
    }

    fun getMedicosPorEspecialidad(especialidad: String) = medicoDao.getByEspecialidad(especialidad)

    fun getCitasPaciente(pacienteId: Long) = repository.getCitasPaciente(pacienteId)

    fun getHistorialPaciente(pacienteId: Long) = repository.getHistorialPaciente(pacienteId)

    fun getHistorialById(id: Long): Flow<HistorialMedico?> = flow {
        emit(repository.getHistorialById(id))
    }

    fun agendarCita(
        medicoId: Long,
        medicoNombre: String,
        especialidad: String,
        pacienteId: Long,
        pacienteNombre: String,
        fecha: String,
        hora: String,
        observaciones: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val cita = Cita(
                    medicoId = medicoId,
                    pacienteId = pacienteId,
                    medicoNombre = medicoNombre,
                    pacienteNombre = pacienteNombre,
                    especialidad = especialidad,
                    fecha = fecha,
                    hora = hora,
                    observaciones = observaciones,
                    estado = AppConstants.ESTADO_CITA_PROGRAMADA,
                    creadaPor = pacienteNombre,
                    fechaCreacion = sdf.format(Date())
                )
                repository.agendarCita(cita)
                _message.emit("Cita agendada con éxito")
            } catch (e: Exception) {
                _message.emit("Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun solicitarPostposicion(cita: Cita, nuevaFecha: String, motivo: String) {
        viewModelScope.launch {
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val solicitud = SolicitudPostposicion(
                    citaId = cita.id,
                    pacienteId = cita.pacienteId,
                    medicoId = cita.medicoId,
                    fechaPropuesta = nuevaFecha,
                    motivo = motivo,
                    estado = AppConstants.ESTADO_SOLICITUD_PENDIENTE,
                    fechaSolicitud = sdf.format(Date())
                )
                repository.solicitarPostposicion(solicitud)
                _message.emit("Solicitud enviada correctamente")
            } catch (e: Exception) {
                _message.emit("Error al enviar solicitud")
            }
        }
    }

    // Métodos para el Home
    fun getProximaCita(pacienteId: Long): Flow<Cita?> = repository.getCitasPaciente(pacienteId).map { citas ->
        citas.filter { it.estado == AppConstants.ESTADO_CITA_PROGRAMADA }
            .sortedBy { "${it.fecha} ${it.hora}" }
            .firstOrNull()
    }

    fun getUltimaConsulta(pacienteId: Long): Flow<Cita?> = repository.getCitasPaciente(pacienteId).map { citas ->
        citas.filter { it.estado == AppConstants.ESTADO_CITA_COMPLETADA }
            .sortedByDescending { "${it.fecha} ${it.hora}" }
            .firstOrNull()
    }
}
