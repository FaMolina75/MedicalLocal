package com.example.medicallocal.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.model.Paciente
import com.example.medicallocal.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitasScreen(
    viewModel: AdminViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToForm: (Long?) -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Hoy", "Próximas", "Historial")
    val allCitas by viewModel.allCitas.collectAsState()

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val todayStr = sdf.format(Date())
    val todayDate = try { sdf.parse(todayStr) ?: Date() } catch (e: Exception) { Date() }

    val filteredCitas = remember(allCitas, selectedTab) {
        allCitas.filter { cita ->
            val citaDate = try { sdf.parse(cita.fecha) ?: Date() } catch (e: Exception) { Date() }
            when (selectedTab) {
                0 -> cita.fecha == todayStr && cita.estado == AppConstants.ESTADO_CITA_PROGRAMADA
                1 -> citaDate.after(todayDate) && cita.estado == AppConstants.ESTADO_CITA_PROGRAMADA
                2 -> citaDate.before(todayDate) || cita.estado == AppConstants.ESTADO_CITA_CANCELADA || cita.estado == AppConstants.ESTADO_CITA_COMPLETADA
                else -> true
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Gestión de Citas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToForm(null) },
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 16.dp, end = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Cita")
            }
        },
        containerColor = BackgroundWhite
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = PrimaryBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PrimaryBlue
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            if (filteredCitas.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay citas", color = TextSecondary, fontWeight = FontWeight.Medium)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCitas) { cita ->
                        CitaCard(cita = cita, onClick = { onNavigateToDetail(cita.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun CitaCard(cita: Cita, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Event, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "${cita.fecha} • ${cita.hora}", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Médico: ${cita.medicoNombre}", fontSize = 14.sp, color = TextSecondary)
                Text(text = "Paciente: ${cita.pacienteNombre}", fontSize = 14.sp, color = TextSecondary)
            }
            BadgeEstadoCita(estado = cita.estado)
        }
    }
}

@Composable
fun BadgeEstadoCita(estado: String) {
    val color = when (estado) {
        AppConstants.ESTADO_CITA_PROGRAMADA -> PrimaryBlue
        AppConstants.ESTADO_CITA_COMPLETADA -> SuccessGreen
        AppConstants.ESTADO_CITA_CANCELADA -> ErrorRed
        AppConstants.ESTADO_CITA_POSPUESTA -> WarningOrange
        else -> Color.Gray
    }
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = estado,
            color = color,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitaFormScreen(
    citaId: Long?,
    adminId: String,
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val isLoading by viewModel.isLoading.collectAsState()

    val medicos by viewModel.getMedicosActivos().collectAsState(initial = emptyList())
    val pacientes by viewModel.pacientesFiltrados.collectAsState()

    var selectedMedico by remember { mutableStateOf<Medico?>(null) }
    var selectedPaciente by remember { mutableStateOf<Paciente?>(null) }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }

    var expandedMedico by remember { mutableStateOf(false) }
    var expandedPaciente by remember { mutableStateOf(false) }

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val dateState = rememberDatePickerState(selectableDates = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            return utcTimeMillis >= System.currentTimeMillis() - 86400000
        }
    })
    var showDatePicker by remember { mutableStateOf(false) }
    
    val timeState = rememberTimePickerState()
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(citaId, medicos, pacientes) {
        if (citaId != null) {
            viewModel.getCitaById(citaId).collect { cita ->
                cita?.let {
                    fecha = it.fecha
                    hora = it.hora
                    observaciones = it.observaciones
                    selectedMedico = medicos.find { m -> m.id == it.medicoId }
                    selectedPaciente = pacientes.find { p -> p.id == it.pacienteId }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.message.collectLatest {
            snackbarHostState.showSnackbar(it)
            if (it.contains("éxito", ignoreCase = true)) onNavigateBack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (citaId == null) "Nueva Cita" else "Editar Cita", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        containerColor = BackgroundWhite
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Medico
            ExposedDropdownMenuBox(
                expanded = expandedMedico,
                onExpandedChange = { expandedMedico = !expandedMedico }
            ) {
                OutlinedTextField(
                    value = selectedMedico?.nombre ?: "Seleccionar Médico",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Médico *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMedico) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = expandedMedico, onDismissRequest = { expandedMedico = false }) {
                    medicos.forEach { medico ->
                        DropdownMenuItem(
                            text = { Text("${medico.nombre} - ${medico.especialidad}") },
                            onClick = {
                                selectedMedico = medico
                                expandedMedico = false
                            }
                        )
                    }
                }
            }

            if (selectedMedico != null) {
                OutlinedTextField(
                    value = selectedMedico!!.especialidad,
                    onValueChange = {},
                    label = { Text("Especialidad") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.MedicalServices, null, tint = PrimaryBlue) },
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent)
                )
            }

            // Paciente
            ExposedDropdownMenuBox(
                expanded = expandedPaciente,
                onExpandedChange = { expandedPaciente = !expandedPaciente }
            ) {
                OutlinedTextField(
                    value = selectedPaciente?.nombre ?: "Seleccionar Paciente",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Paciente *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPaciente) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = expandedPaciente, onDismissRequest = { expandedPaciente = false }) {
                    pacientes.forEach { paciente ->
                        DropdownMenuItem(
                            text = { Text(paciente.nombre) },
                            onClick = {
                                selectedPaciente = paciente
                                expandedPaciente = false
                            }
                        )
                    }
                }
            }

            // Fecha
            OutlinedTextField(
                value = fecha,
                onValueChange = {},
                label = { Text("Fecha *") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = TextPrimary,
                    disabledBorderColor = Color.Gray,
                    disabledLabelColor = TextSecondary,
                    disabledLeadingIconColor = PrimaryBlue,
                    disabledContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.DateRange, null, tint = PrimaryBlue) }
            )

            // Hora
            OutlinedTextField(
                value = hora,
                onValueChange = {},
                label = { Text("Hora *") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { showTimePicker = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = TextPrimary,
                    disabledBorderColor = Color.Gray,
                    disabledLabelColor = TextSecondary,
                    disabledLeadingIconColor = PrimaryBlue,
                    disabledContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.AccessTime, null, tint = PrimaryBlue) }
            )

            OutlinedTextField(
                value = observaciones,
                onValueChange = { observaciones = it },
                label = { Text("Observaciones (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3
            )

            Spacer(modifier = Modifier.weight(1f))

            val canSave = selectedMedico != null && selectedPaciente != null && fecha.isNotBlank() && hora.isNotBlank()

            Button(
                onClick = {
                    viewModel.guardarCita(
                        citaId,
                        selectedMedico!!.id,
                        selectedMedico!!.nombre,
                        selectedMedico!!.especialidad,
                        selectedPaciente!!.id,
                        selectedPaciente!!.nombre,
                        fecha,
                        hora,
                        observaciones,
                        adminId
                    )
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = canSave && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Guardar Cita", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let {
                        val date = Date(it + 86400000) // Ajuste por UTC para que no se atrase un día
                        fecha = sdf.format(date)
                    }
                    showDatePicker = false
                }) { Text("Aceptar", fontWeight = FontWeight.Bold, color = PrimaryBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val h = if (timeState.hour < 10) "0${timeState.hour}" else "${timeState.hour}"
                    val m = if (timeState.minute < 10) "0${timeState.minute}" else "${timeState.minute}"
                    hora = "$h:$m"
                    showTimePicker = false
                }) { Text("Aceptar", fontWeight = FontWeight.Bold, color = PrimaryBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
            },
            text = { 
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Seleccionar Hora", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
                    TimePicker(state = timeState) 
                }
            }
        )
    }
}
