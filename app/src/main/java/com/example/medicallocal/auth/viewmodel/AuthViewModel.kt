package com.example.medicallocal.auth.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.database.MedicoDao
import com.example.medicallocal.shared.database.PacienteDao
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.model.Paciente
import com.example.medicallocal.shared.model.Usuario
import com.example.medicallocal.shared.repository.UsuarioRepository
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.shared.utils.HashUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AuthViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val medicoDao: MedicoDao,
    private val pacienteDao: PacienteDao,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorEvent = MutableSharedFlow<String>()
    val errorEvent = _errorEvent.asSharedFlow()

    private val _loginSuccess = MutableSharedFlow<String>()
    val loginSuccess = _loginSuccess.asSharedFlow()

    private val _registerSuccess = MutableSharedFlow<String>()
    val registerSuccess = _registerSuccess.asSharedFlow()

    fun login(correo: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val usuario = usuarioRepository.getByCorreo(correo)
            if (usuario != null && usuario.passwordHash == HashUtils.sha256(pass)) {
                if (usuario.activo) {
                    sessionManager.guardarSesion(usuario.id, usuario.nombre, usuario.rol, usuario.fotoPath)
                    _loginSuccess.emit(usuario.rol)
                } else {
                    _errorEvent.emit("Tu cuenta está desactivada")
                }
            } else {
                _errorEvent.emit("Correo o contraseña incorrectos")
            }
            _isLoading.value = false
        }
    }

    fun resetPassword(correo: String) {
        viewModelScope.launch {
            val usuario = usuarioRepository.getByCorreo(correo)
            if (usuario != null) {
                _errorEvent.emit("Instrucciones enviadas al correo")
            } else {
                _errorEvent.emit("Correo no encontrado")
            }
        }
    }

    fun registrarMedico(
        context: Context,
        nombre: String,
        especialidad: String,
        cedula: String,
        telefono: String,
        correo: String,
        pass: String,
        imageUri: Uri?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val existing = usuarioRepository.getByCorreo(correo)
                if (existing != null) {
                    _errorEvent.emit("El correo ya está registrado")
                    _isLoading.value = false
                    return@launch
                }

                val fotoPath = imageUri?.let { saveImageToInternalStorage(context, it) } ?: ""
                val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                val usuario = Usuario(
                    nombre = nombre,
                    correo = correo,
                    passwordHash = HashUtils.sha256(pass),
                    rol = AppConstants.ROL_MEDICO,
                    activo = true,
                    fechaRegistro = fechaActual,
                    fotoPath = fotoPath
                )
                val userId = usuarioRepository.insert(usuario)

                val medico = Medico(
                    usuarioId = userId,
                    nombre = nombre,
                    especialidad = especialidad,
                    cedula = cedula,
                    telefono = telefono,
                    correo = correo,
                    fotoPath = fotoPath,
                    estado = "ACTIVO"
                )
                medicoDao.insert(medico)

                sessionManager.guardarSesion(userId, nombre, AppConstants.ROL_MEDICO, fotoPath)
                _registerSuccess.emit(AppConstants.ROL_MEDICO)

            } catch (e: Exception) {
                _errorEvent.emit("Error al registrar: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun registrarPaciente(
        context: Context,
        nombre: String,
        nss: String,
        edad: Int,
        sexo: String,
        telefono: String,
        correo: String,
        direccion: String,
        pass: String,
        imageUri: Uri?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val existing = usuarioRepository.getByCorreo(correo)
                if (existing != null) {
                    _errorEvent.emit("El correo ya está registrado")
                    _isLoading.value = false
                    return@launch
                }

                val fotoPath = imageUri?.let { saveImageToInternalStorage(context, it) } ?: ""
                val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                val usuario = Usuario(
                    nombre = nombre,
                    correo = correo,
                    passwordHash = HashUtils.sha256(pass),
                    rol = AppConstants.ROL_PACIENTE,
                    activo = true,
                    fechaRegistro = fechaActual,
                    fotoPath = fotoPath
                )
                val userId = usuarioRepository.insert(usuario)

                val paciente = Paciente(
                    usuarioId = userId,
                    nombre = nombre,
                    nss = nss,
                    edad = edad,
                    sexo = sexo,
                    telefono = telefono,
                    correo = correo,
                    direccion = direccion,
                    fotoPath = fotoPath
                )
                pacienteDao.insert(paciente)

                sessionManager.guardarSesion(userId, nombre, AppConstants.ROL_PACIENTE, fotoPath)
                _registerSuccess.emit(AppConstants.ROL_PACIENTE)

            } catch (e: Exception) {
                _errorEvent.emit("Error al registrar: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun saveImageToInternalStorage(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            AppConstants.CARPETA_FOTOS
        )
        if (!directory.exists()) directory.mkdirs()

        val fileName = "IMG_${System.currentTimeMillis()}.jpg"
        val file = File(directory, fileName)
        
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        }
        file.absolutePath
    }
}
