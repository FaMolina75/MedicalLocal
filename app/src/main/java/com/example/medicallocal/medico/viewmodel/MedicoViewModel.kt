package com.example.medicallocal.medico.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medicallocal.medico.repository.MedicoRepository
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.HistorialMedico
import com.example.medicallocal.shared.model.SolicitudPostposicion
import com.example.medicallocal.shared.constants.AppConstants
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MedicoViewModel(private val repository: MedicoRepository) : ViewModel() {

    private val _medico = MutableStateFlow<Medico?>(null)
    val medico: StateFlow<Medico?> = _medico.asStateFlow()

    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    fun cargarMedico(usuarioId: Long) {
        viewModelScope.launch {
            _medico.value = repository.getMedicoByUsuarioId(usuarioId)
        }
    }

    fun toggleDisponibilidad(medico: Medico) {
        viewModelScope.launch {
            try {
                val nuevoEstado = if (medico.estado == "ACTIVO") "INACTIVO" else "ACTIVO"
                val medicoActualizado = medico.copy(estado = nuevoEstado)
                repository.actualizarMedico(medicoActualizado)
                _medico.value = medicoActualizado
                _message.emit("Estado actualizado a $nuevoEstado")
            } catch (e: Exception) {
                _message.emit("Error al actualizar disponibilidad")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getHistorialFiltrado(medicoId: Long) = combine(
        repository.getHistorialMedico(medicoId),
        _searchQuery
    ) { historial, query ->
        if (query.isBlank()) {
            historial
        } else {
            historial.filter { it.pacienteNombre.contains(query, ignoreCase = true) }
        }
    }

    fun getHistorialById(id: Long) = flow {
        emit(repository.getHistorialById(id))
    }

    fun getHistorialByCitaId(citaId: Long) = flow {
        emit(repository.getHistorialByCitaId(citaId))
    }

    fun guardarHistorial(historial: HistorialMedico) {
        viewModelScope.launch {
            try {
                if (historial.id == 0L) {
                    repository.registrarHistorial(historial)
                } else {
                    repository.actualizarHistorial(historial)
                }
                _message.emit("Historial guardado con éxito")
            } catch (e: Exception) {
                _message.emit("Error al guardar historial")
            }
        }
    }

    fun completarConsulta(cita: Cita) {
        viewModelScope.launch {
            try {
                // 1. Cambiar estado de la cita
                repository.actualizarCita(cita.copy(estado = AppConstants.ESTADO_CITA_COMPLETADA))
                
                // 2. Crear registro en historial si no existe
                val existe = repository.getHistorialByCitaId(cita.id)
                if (existe == null) {
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val paciente = repository.getPacienteById(cita.pacienteId)
                    val medicoInfo = repository.getMedicoById(cita.medicoId)

                    val nuevoHistorial = HistorialMedico(
                        citaId = cita.id,
                        medicoId = cita.medicoId,
                        pacienteId = cita.pacienteId,
                        medicoNombre = cita.medicoNombre,
                        pacienteNombre = cita.pacienteNombre,
                        medicoEspecialidad = cita.especialidad,
                        medicoFotoPath = medicoInfo?.fotoPath ?: "",
                        pacienteFotoPath = paciente?.fotoPath ?: "",
                        fecha = cita.fecha,
                        diagnostico = "",
                        tratamiento = "",
                        medicamentos = "",
                        notas = "",
                        fechaRegistro = sdf.format(Date())
                    )
                    repository.registrarHistorial(nuevoHistorial)
                }
                _message.emit("Consulta finalizada correctamente")
            } catch (e: Exception) {
                _message.emit("Error al finalizar consulta")
            }
        }
    }

    fun getCitasMedico(medicoId: Long) = repository.getCitasMedico(medicoId)

    fun getSolicitudesPendientesCount(medicoId: Long) = repository.getSolicitudesPendientes(medicoId).map { it.size }

    fun getCitaById(id: Long) = flow {
        emit(repository.getCitaById(id))
    }

    fun getSolicitudesByCita(citaId: Long) = repository.getSolicitudesPorCita(citaId)

    fun actualizarEstadoCita(citaId: Long, nuevoEstado: String) {
        viewModelScope.launch {
            try {
                val cita = repository.getCitaById(citaId)
                if (cita != null) {
                    if (nuevoEstado == AppConstants.ESTADO_CITA_COMPLETADA) {
                        completarConsulta(cita)
                    } else {
                        repository.actualizarCita(cita.copy(estado = nuevoEstado))
                        _message.emit("Estado actualizado a $nuevoEstado")
                    }
                }
            } catch (e: Exception) {
                _message.emit("Error al actualizar estado")
            }
        }
    }

    fun procesarSolicitud(solicitud: SolicitudPostposicion, aprobada: Boolean) {
        viewModelScope.launch {
            try {
                val nuevoEstadoSolicitud = if (aprobada) AppConstants.ESTADO_SOLICITUD_APROBADA else AppConstants.ESTADO_SOLICITUD_RECHAZADA
                repository.updateSolicitud(solicitud.copy(estado = nuevoEstadoSolicitud))
                
                if (aprobada) {
                    val cita = repository.getCitaById(solicitud.citaId)
                    if (cita != null) {
                        repository.actualizarCita(cita.copy(
                            fecha = solicitud.fechaPropuesta,
                            estado = AppConstants.ESTADO_CITA_POSPUESTA
                        ))
                    }
                }
                _message.emit(if (aprobada) "Solicitud aprobada" else "Solicitud rechazada")
            } catch (e: Exception) {
                _message.emit("Error al procesar solicitud")
            }
        }
    }

    // Métodos para el Home
    fun getCitasHoy(medicoId: Long): Flow<Int> = repository.getCitasMedico(medicoId).map { citas ->
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        citas.filter { it.fecha == today && it.estado != AppConstants.ESTADO_CITA_CANCELADA }.size
    }

    fun getProximasCitas(medicoId: Long): Flow<Int> = repository.getCitasMedico(medicoId).map { citas ->
        citas.filter { it.estado == AppConstants.ESTADO_CITA_PROGRAMADA }.size
    }
}
