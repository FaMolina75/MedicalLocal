package com.example.medicallocal.shared.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.medicallocal.admin.repository.AdminRepository
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.auth.viewmodel.AuthViewModel
import com.example.medicallocal.medico.repository.MedicoRepository
import com.example.medicallocal.medico.viewmodel.MedicoViewModel
import com.example.medicallocal.paciente.repository.PacienteRepository
import com.example.medicallocal.paciente.viewmodel.PacienteViewModel
import com.example.medicallocal.shared.database.MedicalDatabase
import com.example.medicallocal.shared.repository.UsuarioRepository
import com.example.medicallocal.shared.session.SessionManager

class ViewModelFactory(
    private val database: MedicalDatabase,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                AuthViewModel(
                    UsuarioRepository(database.usuarioDao()),
                    database.medicoDao(),
                    database.pacienteDao(),
                    sessionManager
                ) as T
            }
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                AdminViewModel(
                    AdminRepository(
                        database.usuarioDao(),
                        database.medicoDao(),
                        database.pacienteDao(),
                        database.citaDao(),
                        database.solicitudPostposicionDao()
                    )
                ) as T
            }
            modelClass.isAssignableFrom(MedicoViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                MedicoViewModel(
                    MedicoRepository(
                        database.medicoDao(),
                        database.pacienteDao(),
                        database.citaDao(),
                        database.historialMedicoDao(),
                        database.solicitudPostposicionDao()
                    )
                ) as T
            }
            modelClass.isAssignableFrom(PacienteViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                PacienteViewModel(
                    PacienteRepository(
                        database.pacienteDao(),
                        database.citaDao(),
                        database.historialMedicoDao(),
                        database.solicitudPostposicionDao()
                    ),
                    database.medicoDao()
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
