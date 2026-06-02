package com.example.medicallocal.paciente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.medicallocal.paciente.viewmodel.PacienteViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendarCitaScreen(
    viewModel: PacienteViewModel,
    sessionManager: SessionManager,
    onNavigateBack: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedEspecialidad by remember { mutableStateOf("") }
    var selectedMedico by remember { mutableStateOf<Medico?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.message.collectLatest {
            snackbarHostState.showSnackbar(it)
            if (it.contains("éxito")) onNavigateBack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        text = when(step) {
                            1 -> "Seleccionar Especialidad"
                            2 -> selectedEspecialidad
                            else -> "Confirmar Cita"
                        },
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onNavigateBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = BackgroundWhite
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (step) {
                1 -> EspecialidadStep(onSelect = { selectedEspecialidad = it; step = 2 })
                2 -> MedicoStep(selectedEspecialidad, viewModel, onSelect = { selectedMedico = it; step = 3 })
                3 -> ConfirmarCitaStep(selectedMedico!!, viewModel, sessionManager, isLoading)
            }
        }
    }
}

@Composable
fun EspecialidadStep(onSelect: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(AppConstants.ESPECIALIDADES) { esp ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clickable { onSelect(esp) }
                    .shadow(2.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.MedicalServices, null, tint = PrimaryBlue, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = esp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun MedicoStep(especialidad: String, viewModel: PacienteViewModel, onSelect: (Medico) -> Unit) {
    val medicos by viewModel.getMedicosPorEspecialidad(especialidad).collectAsState(initial = emptyList<Medico>())

    if (medicos.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay médicos disponibles en esta especialidad", color = TextSecondary, textAlign = TextAlign.Center)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(medicos) { medico ->
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(SurfaceGray)) {
                            if (medico.fotoPath.isNotEmpty()) {
                                AsyncImage(model = medico.fotoPath, contentDescription = null, contentScale = ContentScale.Crop)
                            } else {
                                Icon(Icons.Default.Person, null, tint = Color.Gray, modifier = Modifier.align(Alignment.Center))
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = medico.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(text = "Especialista en $especialidad", color = TextSecondary, fontSize = 13.sp)
                        }
                        Button(onClick = { onSelect(medico) }, shape = RoundedCornerShape(10.dp)) {
                            Text("Agendar")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmarCitaStep(medico: Medico, viewModel: PacienteViewModel, sessionManager: SessionManager, isLoading: Boolean) {
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }
    
    val dateState = rememberDatePickerState(selectableDates = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= System.currentTimeMillis() - 86400000
    })
    var showDatePicker by remember { mutableStateOf(false) }
    
    val timeState = rememberTimePickerState()
    var showTimePicker by remember { mutableStateOf(false) }
    
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = medico.nombre, onValueChange = {}, label = { Text("Médico") }, readOnly = true,
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Person, null, tint = PrimaryBlue) }
        )
        OutlinedTextField(
            value = medico.especialidad, onValueChange = {}, label = { Text("Especialidad") }, readOnly = true,
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.MedicalServices, null, tint = PrimaryBlue) }
        )
        
        OutlinedTextField(
            value = fecha, onValueChange = {}, label = { Text("Fecha *") }, readOnly = true,
            modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }, enabled = false,
            colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Color.Black, disabledBorderColor = Color.Gray, disabledContainerColor = Color.Transparent),
            shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.DateRange, null, tint = PrimaryBlue) }
        )
        
        OutlinedTextField(
            value = hora, onValueChange = {}, label = { Text("Hora *") }, readOnly = true,
            modifier = Modifier.fillMaxWidth().clickable { showTimePicker = true }, enabled = false,
            colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Color.Black, disabledBorderColor = Color.Gray, disabledContainerColor = Color.Transparent),
            shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.AccessTime, null, tint = PrimaryBlue) }
        )

        OutlinedTextField(
            value = observaciones, onValueChange = { observaciones = it }, label = { Text("Observaciones (Opcional)") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 3
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                viewModel.agendarCita(
                    medico.id, medico.nombre, medico.especialidad,
                    sessionManager.obtenerUsuarioId(), sessionManager.obtenerNombre() ?: "Paciente",
                    fecha, hora, observaciones
                )
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            enabled = fecha.isNotBlank() && hora.isNotBlank() && !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("Confirmar cita", fontWeight = FontWeight.Bold)
        }
    }

    if (showDatePicker) {
        DatePickerDialog(onDismissRequest = { showDatePicker = false }, confirmButton = {
            TextButton(onClick = {
                dateState.selectedDateMillis?.let { fecha = sdf.format(Date(it + 86400000)) }
                showDatePicker = false
            }) { Text("OK") }
        }) { DatePicker(state = dateState) }
    }

    if (showTimePicker) {
        AlertDialog(onDismissRequest = { showTimePicker = false }, confirmButton = {
            TextButton(onClick = {
                val h = if (timeState.hour < 10) "0${timeState.hour}" else "${timeState.hour}"
                val m = if (timeState.minute < 10) "0${timeState.minute}" else "${timeState.minute}"
                hora = "$h:$m"; showTimePicker = false
            }) { Text("OK") }
        }, text = { TimePicker(state = timeState) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PacienteCitasScreen(
    viewModel: PacienteViewModel,
    sessionManager: SessionManager,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val pacienteId = sessionManager.obtenerUsuarioId()
    val citas by viewModel.getCitasPaciente(pacienteId).collectAsState(initial = emptyList())
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Próximas", "Historial")

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val todayStr = sdf.format(Date())
    val todayDate = sdf.parse(todayStr) ?: Date()

    val filteredCitas = remember(citas, selectedTab) {
        citas.filter { cita ->
            val citaDate = try { sdf.parse(cita.fecha) ?: Date() } catch (e: Exception) { Date() }
            when (selectedTab) {
                0 -> (citaDate.after(todayDate) || cita.fecha == todayStr) && cita.estado == AppConstants.ESTADO_CITA_PROGRAMADA
                1 -> citaDate.before(todayDate) || cita.estado == AppConstants.ESTADO_CITA_COMPLETADA || cita.estado == AppConstants.ESTADO_CITA_CANCELADA
                else -> true
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Citas", fontWeight = FontWeight.Bold) },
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
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = PrimaryBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(tabPositions[selectedTab]), color = PrimaryBlue)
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
                    Text("No tienes citas registradas", color = TextSecondary)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredCitas) { cita ->
                        PacienteCitaCard(cita = cita, onClick = { onNavigateToDetail(cita.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun PacienteCitaCard(cita: Cita, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp)).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${cita.fecha} • ${cita.hora}", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cita.medicoNombre, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = cita.especialidad, fontSize = 14.sp, color = TextSecondary)
            }
            BadgeEstadoPacienteCita(estado = cita.estado)
        }
    }
}

@Composable
fun BadgeEstadoPacienteCita(estado: String) {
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
        Text(text = estado, color = color, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontWeight = FontWeight.Bold)
    }
}
