package com.example.medicallocal.paciente.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.paciente.viewmodel.PacienteViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.model.HistorialMedico
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialPacienteScreen(
    pacienteId: Long? = null,
    sessionManager: SessionManager,
    pacienteViewModel: PacienteViewModel,
    adminViewModel: AdminViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val rol = sessionManager.obtenerRol()
    val uid = pacienteId ?: sessionManager.obtenerUsuarioId()
    
    var pacienteNombre by remember { mutableStateOf("") }
    if (rol == AppConstants.ROL_ADMIN && pacienteId != null) {
        val pState = adminViewModel.getPacienteById(pacienteId).collectAsState(initial = null)
        pState.value?.let { pacienteNombre = it.nombre }
    }

    val historialCompleto by pacienteViewModel.getHistorialPaciente(uid).collectAsState(initial = emptyList())
    
    var filtroSeleccionado by remember { mutableStateOf("Todos") }

    val historialFiltrado = remember(historialCompleto, filtroSeleccionado) {
        if (rol == AppConstants.ROL_ADMIN) {
            historialCompleto
        } else {
            when (filtroSeleccionado) {
                "Mensual" -> filtrarPorTiempo(historialCompleto, 30)
                "Semestral" -> filtrarPorTiempo(historialCompleto, 180)
                "Anual" -> filtrarPorTiempo(historialCompleto, 365)
                else -> historialCompleto
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        if (rol == AppConstants.ROL_ADMIN) "Historial de $pacienteNombre" else "Mi Historial Médico",
                        fontWeight = FontWeight.Bold
                    ) 
                },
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
            
            if (rol == AppConstants.ROL_PACIENTE) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterButton("Mensual", filtroSeleccionado == "Mensual", Modifier.weight(1f)) { filtroSeleccionado = it }
                    FilterButton("Semestral", filtroSeleccionado == "Semestral", Modifier.weight(1f)) { filtroSeleccionado = it }
                    FilterButton("Anual", filtroSeleccionado == "Anual", Modifier.weight(1f)) { filtroSeleccionado = it }
                }
            }

            if (historialFiltrado.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sin registros médicos", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historialFiltrado) { historial ->
                        HistorialPacienteCard(historial) { onNavigateToDetail(historial.id) }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterButton(texto: String, activo: Boolean, modifier: Modifier = Modifier, onClick: (String) -> Unit) {
    val color = if (activo) PrimaryBlue else Color.White
    val contentColor = if (activo) Color.White else PrimaryBlue
    
    Button(
        onClick = { onClick(texto) },
        colors = ButtonDefaults.buttonColors(containerColor = color),
        border = if (!activo) BorderStroke(1.dp, PrimaryBlue) else null,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(40.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(texto, color = contentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HistorialPacienteCard(historial: HistorialMedico, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(historial.fecha, fontSize = 12.sp, color = TextSecondary)
            Text(historial.medicoNombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            if (historial.medicoEspecialidad.isNotBlank()) {
                Text(historial.medicoEspecialidad, fontSize = 13.sp, color = PrimaryBlue)
            }
            Spacer(modifier = Modifier.height(4.dp))
            val diag = if (historial.diagnostico.length > 50) historial.diagnostico.take(50) + "..." else historial.diagnostico
            Text(diag.ifBlank { "Sin diagnóstico registrado" }, fontSize = 14.sp, color = TextPrimary)
        }
    }
}

fun filtrarPorTiempo(lista: List<HistorialMedico>, dias: Int): List<HistorialMedico> {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val limite = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -dias) }
    
    return lista.filter {
        try {
            val fechaCita = sdf.parse(it.fecha)
            fechaCita != null && fechaCita.after(limite.time)
        } catch (e: Exception) {
            false
        }
    }
}
