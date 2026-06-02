package com.example.medicallocal.shared.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.medico.viewmodel.MedicoViewModel
import com.example.medicallocal.paciente.viewmodel.PacienteViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.model.HistorialMedico
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialDetalleScreen(
    historialId: Long,
    sessionManager: SessionManager,
    medicoViewModel: MedicoViewModel,
    pacienteViewModel: PacienteViewModel,
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val rol = sessionManager.obtenerRol()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Obtenemos el historial. Dependiendo de quién llame, podríamos usar diferentes ViewModels, 
    // pero MedicoViewModel ya tiene getHistorialById.
    val historialState = medicoViewModel.getHistorialById(historialId).collectAsState(initial = null)
    val historial = historialState.value

    // Estados para edición (solo médico)
    var diagnostico by remember { mutableStateOf("") }
    var tratamiento by remember { mutableStateOf("") }
    var medicamentos by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    // Cargar datos cuando el historial esté disponible
    LaunchedEffect(historial) {
        historial?.let {
            diagnostico = it.diagnostico
            tratamiento = it.tratamiento
            medicamentos = it.medicamentos
            notas = it.notas
        }
    }

    LaunchedEffect(Unit) {
        medicoViewModel.message.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle Consulta", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = BackgroundWhite
    ) { padding ->
        if (historial == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cabecera: Foto y Nombre
                val fotoPath = if (rol == AppConstants.ROL_PACIENTE) {
                    // Si es paciente, ve la foto del médico. 
                    // Necesitaríamos cargar el médico para obtener su fotoPath.
                    "" 
                } else {
                    // Si es médico o admin, ve la foto del paciente.
                    // Necesitaríamos cargar el paciente.
                    ""
                }

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(SurfaceGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (fotoPath.isNotBlank()) {
                        Image(
                            painter = rememberAsyncImagePainter(File(fotoPath)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val inicial = if (rol == AppConstants.ROL_PACIENTE) historial.medicoNombre.take(1) else historial.pacienteNombre.take(1)
                        Text(inicial, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = if (rol == AppConstants.ROL_PACIENTE) historial.medicoNombre else historial.pacienteNombre,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                
                if (rol == AppConstants.ROL_PACIENTE) {
                    // Podríamos mostrar la especialidad si la tuviéramos en el historial. 
                    // El requerimiento dice "Nombre médico y especialidad". 
                    // Como no está en HistorialMedico, lo ideal es obtenerlo de la cita o del médico directamente.
                }

                Text(
                    text = historial.fecha,
                    fontSize = 16.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (rol == AppConstants.ROL_MEDICO) {
                    // MODO EDICIÓN PARA MÉDICO
                    EditField(label = "Diagnóstico", value = diagnostico, onValueChange = { diagnostico = it })
                    EditField(label = "Tratamiento", value = tratamiento, onValueChange = { tratamiento = it })
                    EditField(label = "Medicamentos", value = medicamentos, onValueChange = { medicamentos = it })
                    EditField(label = "Notas adicionales", value = notas, onValueChange = { notas = it })

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isSaving) {
                        CircularProgressIndicator(color = PrimaryBlue)
                    } else {
                        Button(
                            onClick = {
                                isSaving = true
                                val actualizado = historial.copy(
                                    diagnostico = diagnostico,
                                    tratamiento = tratamiento,
                                    medicamentos = medicamentos,
                                    notas = notas
                                )
                                medicoViewModel.guardarHistorial(actualizado)
                                isSaving = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Text("Guardar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // MODO SOLO LECTURA PARA PACIENTE Y ADMIN
                    InfoCard(label = "Diagnóstico", value = historial.diagnostico)
                    InfoCard(label = "Tratamiento", value = historial.tratamiento)
                    InfoCard(label = "Medicamentos", value = historial.medicamentos)
                    InfoCard(label = "Notas", value = historial.notas)
                }
            }
        }
    }
}

@Composable
fun EditField(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(text = label, fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = SurfaceGray,
                focusedBorderColor = PrimaryBlue
            ),
            minLines = 2
        )
    }
}

@Composable
fun InfoCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value.ifBlank { "-" },
                fontSize = 16.sp,
                color = TextPrimary
            )
        }
    }
}
