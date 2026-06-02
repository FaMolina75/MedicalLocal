package com.example.medicallocal.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medicallocal.admin.repository.AdminRepository
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.model.Paciente
import com.example.medicallocal.shared.model.Usuario
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.SolicitudPostposicion
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.utils.HashUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AdminViewModel(private val repository: AdminRepository) : ViewModel() {

    // Estadísticas
    val totalMedicos = repository.allMedicos.map { it.size }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val totalPacientes = repository.allPacientes.map { it.size }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    val citasHoy = repository.getCitasHoy().map { it.size }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    val proximasCitas = repository.allCitas.map { citas ->
        citas.filter { it.estado == AppConstants.ESTADO_CITA_PROGRAMADA }.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Gestión de Médicos
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val medicosFiltrados = combine(repository.allMedicos, _searchQuery) { medicos, query ->
        if (query.isBlank()) {
            medicos
        } else {
            medicos.filter { 
                it.nombre.contains(query, ignoreCase = true) || 
                it.especialidad.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Gestión de Pacientes
    private val _searchQueryPacientes = MutableStateFlow("")
    val searchQueryPacientes = _searchQueryPacientes.asStateFlow()

    val pacientesFiltrados = combine(repository.allPacientes, _searchQueryPacientes) { pacientes, query ->
        if (query.isBlank()) {
            pacientes
        } else {
            pacientes.filter { 
                it.nombre.contains(query, ignoreCase = true) || 
                it.nss.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchQueryPacientes(query: String) {
        _searchQueryPacientes.value = query
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    // --- Lógica de Médicos ---

    fun getMedicoById(id: Long) = flow {
        emit(repository.getMedicoById(id))
    }

    fun getMedicosActivos() = repository.allMedicos.map { list -> 
        list.filter { it.estado.equals("Activo", ignoreCase = true) || it.estado.equals("ACTIVO", ignoreCase = true) } 
    }

    // Nueva función para filtrar médicos por especialidad (activos)
    fun getMedicosActivosPorEspecialidad(especialidad: String): Flow<List<Medico>> {
        return repository.allMedicos.map { list ->
            list.filter { 
                (it.estado.equals("Activo", ignoreCase = true) || it.estado.equals("ACTIVO", ignoreCase = true)) && 
                it.especialidad == especialidad 
            }
        }
    }

    fun guardarMedico(
        id: Long?,
        nombre: String,
        especialidad: String,
        cedula: String,
        telefono: String,
        correo: String,
        fotoPath: String,
        password: String? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (id == null) {
                    val existe = repository.getUsuarioByCorreo(correo)
                    if (existe != null) {
                        _message.emit("El correo ya está registrado")
                        return@launch
                    }

                    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    val usuario = Usuario(
                        nombre = nombre,
                        correo = correo,
                        passwordHash = HashUtils.sha256(password ?: ""),
                        rol = AppConstants.ROL_MEDICO,
                        activo = true,
                        fechaRegistro = sdf.format(Date()),
                        fotoPath = fotoPath
                    )
                    val medico = Medico(
                        usuarioId = 0,
                        nombre = nombre,
                        especialidad = especialidad,
                        cedula = cedula,
                        telefono = telefono,
                        correo = correo,
                        fotoPath = fotoPath,
                        estado = "Activo"
                    )
                    repository.insertMedicoConUsuario(usuario, medico)
                    _message.emit("Médico guardado con éxito")
                } else {
                    val medicoActual = repository.getMedicoById(id)
                    if (medicoActual != null) {
                        val medicoEditado = medicoActual.copy(
                            nombre = nombre,
                            especialidad = especialidad,
                            cedula = cedula,
                            telefono = telefono,
                            fotoPath = fotoPath
                        )
                        repository.updateMedico(medicoEditado)
                        _message.emit("Médico actualizado con éxito")
                    }
                }
            } catch (e: Exception) {
                _message.emit("Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cambiarEstadoMedico(medico: Medico) {
        viewModelScope.launch {
            val nuevoEstado = if (medico.estado.equals("Activo", ignoreCase = true)) "Inactivo" else "Activo"
            repository.updateMedicoEstado(medico, nuevoEstado)
            _message.emit("Estado actualizado a $nuevoEstado")
        }
    }

    fun eliminarMedico(medico: Medico) {
        viewModelScope.launch {
            try {
                repository.deleteMedico(medico)
                _message.emit("Médico eliminado correctamente")
            } catch (e: Exception) {
                _message.emit("Error al eliminar: ${e.message}")
            }
        }
    }

    // --- Lógica de Pacientes ---

    fun getPacienteById(id: Long) = flow {
        emit(repository.getPacienteById(id))
    }

    fun guardarPaciente(
        id: Long?,
        nombre: String,
        nss: String,
        edad: Int,
        sexo: String,
        telefono: String,
        correo: String,
        direccion: String,
        fotoPath: String,
        password: String? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (id == null) {
                    val existe = repository.getUsuarioByCorreo(correo)
                    if (existe != null) {
                        _message.emit("El correo ya está registrado")
                        return@launch
                    }

                    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    val usuario = Usuario(
                        nombre = nombre,
                        correo = correo,
                        passwordHash = HashUtils.sha256(password ?: ""),
                        rol = AppConstants.ROL_PACIENTE,
                        activo = true,
                        fechaRegistro = sdf.format(Date()),
                        fotoPath = fotoPath
                    )
                    val paciente = Paciente(
                        usuarioId = 0,
                        nombre = nombre,
                        nss = nss,
                        edad = edad,
                        sexo = sexo,
                        telefono = telefono,
                        correo = correo,
                        direccion = direccion,
                        fotoPath = fotoPath
                    )
                    repository.insertPacienteConUsuario(usuario, paciente)
                    _message.emit("Paciente guardado con éxito")
                } else {
                    val pacienteActual = repository.getPacienteById(id)
                    if (pacienteActual != null) {
                        val pacienteEditado = pacienteActual.copy(
                            nombre = nombre,
                            nss = nss,
                            edad = edad,
                            sexo = sexo,
                            telefono = telefono,
                            direccion = direccion,
                            fotoPath = fotoPath
                        )
                        repository.updatePaciente(pacienteEditado)
                        _message.emit("Paciente actualizado con éxito")
                    }
                }
            } catch (e: Exception) {
                _message.emit("Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun eliminarPaciente(paciente: Paciente) {
        viewModelScope.launch {
            try {
                repository.deletePaciente(paciente)
                _message.emit("Paciente eliminado correctamente")
            } catch (e: Exception) {
                _message.emit("Error al eliminar: ${e.message}")
            }
        }
    }

    // --- Gestión de Citas ---
    
    val allCitas = repository.allCitas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getCitaById(id: Long): Flow<Cita?> = flow {
        emit(repository.getCitaById(id))
    }

    fun guardarCita(
        id: Long?,
        medicoId: Long,
        medicoNombre: String,
        especialidad: String,
        pacienteId: Long,
        pacienteNombre: String,
        fecha: String,
        hora: String,
        observaciones: String,
        adminId: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val cita = Cita(
                    id = id ?: 0,
                    medicoId = medicoId,
                    pacienteId = pacienteId,
                    medicoNombre = medicoNombre,
                    pacienteNombre = pacienteNombre,
                    especialidad = especialidad,
                    fecha = fecha,
                    hora = hora,
                    observaciones = observaciones,
                    estado = AppConstants.ESTADO_CITA_PROGRAMADA,
                    creadaPor = adminId,
                    fechaCreacion = sdf.format(Date())
                )
                if (id == null) repository.insertCita(cita)
                else repository.updateCita(cita)
                
                _message.emit("Cita guardada con éxito")
            } catch (e: Exception) {
                _message.emit("Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun actualizarEstadoCita(citaId: Long, nuevoEstado: String) {
        viewModelScope.launch {
            try {
                val cita = repository.getCitaById(citaId)
                if (cita != null) {
                    repository.updateCita(cita.copy(estado = nuevoEstado))
                    _message.emit("Cita actualizada a $nuevoEstado")
                }
            } catch (e: Exception) {
                _message.emit("Error al actualizar estado")
            }
        }
    }

    fun getSolicitudesPendientes(citaId: Long) = repository.getSolicitudesByCita(citaId).map { list ->
        list.filter { it.estado == AppConstants.ESTADO_SOLICITUD_PENDIENTE }
    }

    fun procesarSolicitud(solicitud: SolicitudPostposicion, aprobada: Boolean) {
        viewModelScope.launch {
            try {
                val nuevoEstadoSolicitud = if (aprobada) AppConstants.ESTADO_SOLICITUD_APROBADA else AppConstants.ESTADO_SOLICITUD_RECHAZADA
                repository.updateSolicitud(solicitud.copy(estado = nuevoEstadoSolicitud))
                
                if (aprobada) {
                    val cita = repository.getCitaById(solicitud.citaId)
                    if (cita != null) {
                        repository.updateCita(cita.copy(
                            fecha = solicitud.fechaPropuesta,
                            estado = AppConstants.ESTADO_CITA_POSPUESTA
                        ))
                    }
                }
                _message.emit(if (aprobada) "Solicitud aprobada y cita pospuesta" else "Solicitud rechazada")
            } catch (e: Exception) {
                _message.emit("Error al procesar solicitud")
            }
        }
    }
}
