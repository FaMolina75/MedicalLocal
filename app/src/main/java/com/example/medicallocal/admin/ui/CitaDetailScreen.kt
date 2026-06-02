package com.example.medicallocal.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.medico.viewmodel.MedicoViewModel
import com.example.medicallocal.paciente.viewmodel.PacienteViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.SolicitudPostposicion
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitaDetailScreen(
    citaId: Long,
    sessionManager: SessionManager,
    adminViewModel: AdminViewModel,
    medicoViewModel: MedicoViewModel,
    pacienteViewModel: PacienteViewModel,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val rol = sessionManager.obtenerRol()
    val snackbarHostState = remember { SnackbarHostState() }
    
    val citaState = if (rol == AppConstants.ROL_ADMIN) {
        adminViewModel.getCitaById(citaId).collectAsState(initial = null)
    } else if (rol == AppConstants.ROL_MEDICO) {
        medicoViewModel.getCitaById(citaId).collectAsState(initial = null)
    } else {
        adminViewModel.getCitaById(citaId).collectAsState(initial = null) 
    }
    
    val cita = citaState.value
    var showCancelDialog by remember { mutableStateOf(false) }
    var showPostponeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        adminViewModel.message.collectLatest { snackbarHostState.showSnackbar(it) }
        medicoViewModel.message.collectLatest { snackbarHostState.showSnackbar(it) }
        pacienteViewModel.message.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle de la Cita", fontWeight = FontWeight.Bold) },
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
        cita?.let { c ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BadgeEstadoCitaLarge(estado = c.estado)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        DetailRow(label = "Fecha", value = c.fecha, icon = Icons.Default.Event)
                        DetailRow(label = "Hora", value = c.hora, icon = Icons.Default.AccessTime)
                        DetailRow(label = "Médico", value = c.medicoNombre, icon = Icons.Default.Person)
                        DetailRow(label = "Especialidad", value = c.especialidad, icon = Icons.Default.MedicalServices)
                        DetailRow(label = "Paciente", value = c.pacienteNombre, icon = Icons.Default.AssignmentInd)
                        
                        if (c.observaciones.isNotBlank()) {
                            HorizontalDivider(color = SurfaceGray)
                            Text(text = "Observaciones", fontSize = 12.sp, color = TextSecondary)
                            Text(text = c.observaciones, fontSize = 15.sp, color = TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                when (rol) {
                    AppConstants.ROL_ADMIN -> AdminActions(c, onNavigateToEdit, { showCancelDialog = true }, {
                        adminViewModel.actualizarEstadoCita(c.id, AppConstants.ESTADO_CITA_COMPLETADA)
                    })
                    AppConstants.ROL_MEDICO -> MedicoActions(c, medicoViewModel, { showCancelDialog = true }, {
                        medicoViewModel.actualizarEstadoCita(c.id, AppConstants.ESTADO_CITA_COMPLETADA)
                    })
                    AppConstants.ROL_PACIENTE -> PacienteActions(c) { showPostponeDialog = true }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryBlue)
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("¿Cancelar Cita?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        if (rol == AppConstants.ROL_ADMIN) adminViewModel.actualizarEstadoCita(citaId, AppConstants.ESTADO_CITA_CANCELADA)
                        else medicoViewModel.actualizarEstadoCita(citaId, AppConstants.ESTADO_CITA_CANCELADA)
                        showCancelDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text("Confirmar Cancelación") }
            },
            dismissButton = { TextButton(onClick = { showCancelDialog = false }) { Text("Volver") } }
        )
    }

    if (showPostponeDialog && cita != null) {
        PostponeDialog(
            onDismiss = { showPostponeDialog = false },
            onConfirm = { nuevaFecha, motivo ->
                pacienteViewModel.solicitarPostposicion(cita, nuevaFecha, motivo)
                showPostponeDialog = false
            }
        )
    }
}

@Composable
fun AdminActions(cita: Cita, onEdit: (Long) -> Unit, onCancel: () -> Unit, onComplete: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = { onEdit(cita.id) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) { Text("Editar Cita", fontWeight = FontWeight.Bold) }
        
        if (cita.estado == AppConstants.ESTADO_CITA_PROGRAMADA || cita.estado == AppConstants.ESTADO_CITA_POSPUESTA) {
            OutlinedButton(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SuccessGreen)
            ) { Text("Marcar como Completada", color = SuccessGreen, fontWeight = FontWeight.Bold) }

            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar Cita", color = ErrorRed, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun MedicoActions(cita: Cita, viewModel: MedicoViewModel, onCancel: () -> Unit, onComplete: () -> Unit) {
    val solicitudes by viewModel.getSolicitudesByCita(cita.id).collectAsState(initial = emptyList())
    val pendientes = solicitudes.filter { it.estado == AppConstants.ESTADO_SOLICITUD_PENDIENTE }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (cita.estado == AppConstants.ESTADO_CITA_PROGRAMADA || cita.estado == AppConstants.ESTADO_CITA_POSPUESTA) {
            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) { Text("Finalizar Consulta", fontWeight = FontWeight.Bold) }

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, ErrorRed)
            ) { Text("Cancelar Cita", color = ErrorRed, fontWeight = FontWeight.Bold) }
        }

        if (pendientes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Solicitudes de Postposición", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            pendientes.forEach { sol ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Fecha propuesta: ${sol.fechaPropuesta}", fontWeight = FontWeight.Bold)
                        Text("Motivo: ${sol.motivo}", fontSize = 14.sp)
                        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.procesarSolicitud(sol, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.weight(1f)
                            ) { Text("Aprobar") }
                            OutlinedButton(
                                onClick = { viewModel.procesarSolicitud(sol, false) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Rechazar") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PacienteActions(cita: Cita, onPostpone: () -> Unit) {
    if (cita.estado == AppConstants.ESTADO_CITA_PROGRAMADA) {
        Button(
            onClick = onPostpone,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) { Text("Solicitar Postposición", fontWeight = FontWeight.Bold) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostponeDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var motivo by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    val dateState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Solicitar cambio de fecha") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = fecha,
                    onValueChange = {},
                    label = { Text("Nueva fecha") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Color.Black, disabledBorderColor = Color.Gray),
                    trailingIcon = { Icon(Icons.Default.CalendarToday, null) }
                )
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("Motivo") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(fecha, motivo) },
                enabled = fecha.isNotBlank() && motivo.isNotBlank()
            ) { Text("Enviar Solicitud") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { fecha = sdf.format(Date(it + 86400000)) }
                    showDatePicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = dateState) }
    }
}

@Composable
fun BadgeEstadoCitaLarge(estado: String) {
    val color = when (estado) {
        AppConstants.ESTADO_CITA_PROGRAMADA -> PrimaryBlue
        AppConstants.ESTADO_CITA_COMPLETADA -> SuccessGreen
        AppConstants.ESTADO_CITA_CANCELADA -> ErrorRed
        AppConstants.ESTADO_CITA_POSPUESTA -> WarningOrange
        else -> Color.Gray
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = estado,
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun DetailRow(label: String, value: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontSize = 11.sp, color = TextSecondary)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}
