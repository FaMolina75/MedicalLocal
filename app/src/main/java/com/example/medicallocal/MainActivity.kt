package com.example.medicallocal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.medicallocal.admin.ui.*
import com.example.medicallocal.auth.ui.LoginScreen
import com.example.medicallocal.auth.ui.RegisterScreen
import com.example.medicallocal.auth.ui.WelcomeScreen
import com.example.medicallocal.auth.viewmodel.AuthViewModel
import com.example.medicallocal.medico.ui.*
import com.example.medicallocal.medico.viewmodel.MedicoViewModel
import com.example.medicallocal.paciente.ui.*
import com.example.medicallocal.paciente.viewmodel.PacienteViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.database.MedicalDatabase
import com.example.medicallocal.shared.database.UsuarioDao
import com.example.medicallocal.shared.model.Usuario
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.shared.ui.*
import com.example.medicallocal.shared.utils.HashUtils
import com.example.medicallocal.shared.utils.ViewModelFactory
import com.example.medicallocal.ui.theme.MedicalLocalTheme
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    private lateinit var authViewModel: AuthViewModel
    private lateinit var adminViewModel: AdminViewModel
    private lateinit var medicoViewModel: MedicoViewModel
    private lateinit var pacienteViewModel: PacienteViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = MedicalDatabase.getDatabase(this)
        sessionManager = SessionManager(this)
        val factory = ViewModelFactory(database, sessionManager)
        
        authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        adminViewModel = ViewModelProvider(this, factory)[AdminViewModel::class.java]
        medicoViewModel = ViewModelProvider(this, factory)[MedicoViewModel::class.java]
        pacienteViewModel = ViewModelProvider(this, factory)[PacienteViewModel::class.java]

        verificarAdmin()

        enableEdgeToEdge()
        setContent {
            MedicalLocalTheme {
                val navController = rememberNavController()
                val startDestination = if (sessionManager.estaLogueado()) {
                    when (sessionManager.obtenerRol()) {
                        AppConstants.ROL_ADMIN -> "adminHome"
                        AppConstants.ROL_MEDICO -> "medicoHome"
                        AppConstants.ROL_PACIENTE -> "pacienteHome"
                        else -> "welcome"
                    }
                } else {
                    "welcome"
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        navController, 
                        startDestination, 
                        authViewModel, 
                        adminViewModel,
                        medicoViewModel,
                        pacienteViewModel,
                        sessionManager
                    )
                }
            }
        }
    }

    private fun verificarAdmin() {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = MedicalDatabase.getDatabase(applicationContext)
            val usuarioDao: UsuarioDao = db.usuarioDao()
            val adminExistente = usuarioDao.getByCorreo("codemaster@admin.com")
            
            if (adminExistente == null) {
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val fechaActual = sdf.format(Date())
                
                val nuevoAdmin = Usuario(
                    nombre = "Administrador",
                    correo = "codemaster@admin.com",
                    passwordHash = HashUtils.sha256("admin1234"),
                    rol = AppConstants.ROL_ADMIN,
                    activo = true,
                    fechaRegistro = fechaActual,
                    fotoPath = ""
                )
                usuarioDao.insert(nuevoAdmin)
            }
        }
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String,
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel,
    medicoViewModel: MedicoViewModel,
    pacienteViewModel: PacienteViewModel,
    sessionManager: SessionManager
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable("welcome") {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate("login") },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { rol ->
                    val route = when (rol) {
                        AppConstants.ROL_ADMIN -> "adminHome"
                        AppConstants.ROL_MEDICO -> "medicoHome"
                        AppConstants.ROL_PACIENTE -> "pacienteHome"
                        else -> "welcome"
                    }
                    navController.navigate(route) {
                        popUpTo("welcome") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { rol ->
                    val route = when (rol) {
                        AppConstants.ROL_MEDICO -> "medicoHome"
                        AppConstants.ROL_PACIENTE -> "pacienteHome"
                        else -> "welcome"
                    }
                    navController.navigate(route) {
                        popUpTo("welcome") { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // --- ADMIN ---
        composable("adminHome") {
            AdminHomeScreen(
                viewModel = adminViewModel,
                onNavigateToMedicos = { navController.navigate("adminMedicos") },
                onNavigateToPacientes = { navController.navigate("adminPacientes") },
                onNavigateToCitas = { navController.navigate("adminCitas") },
                onNavigateToEspecialidades = { navController.navigate("especialidades") },
                onNavigateToAcercaDe = { navController.navigate("acercaDe") },
                onLogout = {
                    sessionManager.cerrarSesion()
                    navController.navigate("welcome") { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable("adminMedicos") {
            MedicoListScreen(
                viewModel = adminViewModel,
                onNavigateToDetail = { id -> navController.navigate("adminMedicoDetail/$id") },
                onNavigateToForm = { id -> 
                    val route = if (id != null) "adminMedicoForm?id=$id" else "adminMedicoForm"
                    navController.navigate(route) 
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("adminMedicoDetail/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
            MedicoDetailScreen(
                id = backStackEntry.arguments?.getLong("id") ?: 0L,
                viewModel = adminViewModel,
                onNavigateToForm = { navController.navigate("adminMedicoForm?id=${backStackEntry.arguments?.getLong("id")}") },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("adminMedicoForm?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id").let { if (it == -1L) null else it }
            MedicoFormScreen(medicoId = id, viewModel = adminViewModel, onNavigateBack = { navController.popBackStack() })
        }

        composable("adminPacientes") {
            PacienteListScreen(
                viewModel = adminViewModel,
                onNavigateToDetail = { id -> navController.navigate("adminPacienteDetail/$id") },
                onNavigateToForm = { id -> 
                    val route = if (id != null) "adminPacienteForm?id=$id" else "adminPacienteForm"
                    navController.navigate(route) 
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("adminPacienteDetail/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
            PacienteDetailScreen(
                id = backStackEntry.arguments?.getLong("id") ?: 0L,
                viewModel = adminViewModel,
                onNavigateToForm = { navController.navigate("adminPacienteForm?id=${backStackEntry.arguments?.getLong("id")}") },
                onNavigateToHistorial = { navController.navigate("adminPacienteHistorial/${backStackEntry.arguments?.getLong("id")}") },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("adminPacienteForm?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id").let { if (it == -1L) null else it }
            PacienteFormScreen(pacienteId = id, viewModel = adminViewModel, onNavigateBack = { navController.popBackStack() })
        }
        composable("adminPacienteHistorial/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            HistorialPacienteScreen(
                pacienteId = id,
                sessionManager = sessionManager,
                pacienteViewModel = pacienteViewModel,
                adminViewModel = adminViewModel,
                onNavigateToDetail = { hId -> navController.navigate("historialDetalle/$hId") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Gestión de Citas Admin
        composable("adminCitas") {
            CitasScreen(
                viewModel = adminViewModel,
                onNavigateToDetail = { id -> navController.navigate("citaDetail/$id") },
                onNavigateToForm = { id -> 
                    val route = if (id != null) "adminCitaForm?id=$id" else "adminCitaForm"
                    navController.navigate(route) 
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("adminCitaForm?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id").let { if (it == -1L) null else it }
            CitaFormScreen(
                citaId = id,
                adminId = sessionManager.obtenerUsuarioId().toString(),
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Cita Detail (Compartida)
        composable("citaDetail/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
            CitaDetailScreen(
                citaId = backStackEntry.arguments?.getLong("id") ?: 0L,
                sessionManager = sessionManager,
                adminViewModel = adminViewModel,
                medicoViewModel = medicoViewModel,
                pacienteViewModel = pacienteViewModel,
                onNavigateToEdit = { id -> navController.navigate("adminCitaForm?id=$id") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- MÉDICO ---
        composable("medicoHome") {
            MedicoHomeScreen(
                viewModel = medicoViewModel,
                sessionManager = sessionManager,
                onNavigateToCitas = { navController.navigate("medicoCitas") },
                onNavigateToHistorial = { navController.navigate("medicoHistorial") },
                onNavigateToEspecialidades = { navController.navigate("especialidades") },
                onNavigateToAcercaDe = { navController.navigate("acercaDe") },
                onLogout = {
                    sessionManager.cerrarSesion()
                    navController.navigate("welcome") { popUpTo(0) { inclusive = true } }
                }
            )
        }
        composable("medicoCitas") {
            MedicoCitasScreen(
                viewModel = medicoViewModel,
                sessionManager = sessionManager,
                onNavigateToDetail = { id -> navController.navigate("citaDetail/$id") },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("medicoHistorial") { 
            MedicoHistorialScreen(
                viewModel = medicoViewModel,
                sessionManager = sessionManager,
                onNavigateToDetail = { id -> navController.navigate("historialDetalle/$id") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- PACIENTE ---
        composable("pacienteHome") {
            PacienteHomeScreen(
                viewModel = pacienteViewModel,
                sessionManager = sessionManager,
                onNavigateToAgendar = { navController.navigate("pacienteAgendar") },
                onNavigateToMisCitas = { navController.navigate("pacienteCitas") },
                onNavigateToHistorial = { navController.navigate("pacienteHistorial") },
                onNavigateToEspecialidades = { navController.navigate("especialidades") },
                onNavigateToAcercaDe = { navController.navigate("acercaDe") },
                onLogout = {
                    sessionManager.cerrarSesion()
                    navController.navigate("welcome") { popUpTo(0) { inclusive = true } }
                }
            )
        }
        composable("pacienteAgendar") {
            AgendarCitaScreen(
                viewModel = pacienteViewModel,
                sessionManager = sessionManager,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("pacienteCitas") {
            PacienteCitasScreen(
                viewModel = pacienteViewModel,
                sessionManager = sessionManager,
                onNavigateToDetail = { id -> navController.navigate("citaDetail/$id") },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("pacienteHistorial") {
            HistorialPacienteScreen(
                sessionManager = sessionManager,
                pacienteViewModel = pacienteViewModel,
                adminViewModel = adminViewModel,
                onNavigateToDetail = { id -> navController.navigate("historialDetalle/$id") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Historial Detalle (Compartida)
        composable("historialDetalle/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
            HistorialDetalleScreen(
                historialId = backStackEntry.arguments?.getLong("id") ?: 0L,
                sessionManager = sessionManager,
                medicoViewModel = medicoViewModel,
                pacienteViewModel = pacienteViewModel,
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- NUEVAS PANTALLAS ---
        composable("especialidades") {
            ConsultaEspecialidadesScreen(
                onNavigateToMedicos = { esp -> navController.navigate("medicosPorEspecialidad/$esp") },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            "medicosPorEspecialidad/{especialidad}",
            arguments = listOf(navArgument("especialidad") { type = NavType.StringType })
        ) { backStackEntry ->
            val especialidad = backStackEntry.arguments?.getString("especialidad") ?: ""
            MedicosPorEspecialidadScreen(
                especialidad = especialidad,
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("acercaDe") {
            AcercaDeScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
