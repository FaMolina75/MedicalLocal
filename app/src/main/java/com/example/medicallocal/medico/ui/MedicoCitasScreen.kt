package com.example.medicallocal.medico.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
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
import com.example.medicallocal.medico.viewmodel.MedicoViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.model.Cita
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoCitasScreen(
    viewModel: MedicoViewModel,
    sessionManager: SessionManager,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val medicoId = sessionManager.obtenerUsuarioId()
    val citas by viewModel.getCitasMedico(medicoId).collectAsState(initial = emptyList())
    val solicitudesPendientes by viewModel.getSolicitudesPendientesCount(medicoId).collectAsState(initial = 0)
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Hoy", "Próximas", "Historial")

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val todayStr = sdf.format(Date())
    val todayDate = sdf.parse(todayStr) ?: Date()

    val filteredCitas = remember(citas, selectedTab) {
        citas.filter { cita ->
            val citaDate = try { sdf.parse(cita.fecha) ?: Date() } catch (e: Exception) { Date() }
            when (selectedTab) {
                0 -> cita.fecha == todayStr && cita.estado != AppConstants.ESTADO_CITA_CANCELADA
                1 -> citaDate.after(todayDate) && cita.estado == AppConstants.ESTADO_CITA_PROGRAMADA
                2 -> citaDate.before(todayDate) || cita.estado == AppConstants.ESTADO_CITA_COMPLETADA || cita.estado == AppConstants.ESTADO_CITA_CANCELADA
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
            if (solicitudesPendientes > 0) {
                Surface(
                    color = PrimaryBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, null, tint = Color.White)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Tienes $solicitudesPendientes solicitudes de postposición pendientes",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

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
                    Text("No tienes citas para esta sección", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCitas) { cita ->
                        MedicoCitaCard(cita = cita, onClick = { onNavigateToDetail(cita.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun MedicoCitaCard(cita: Cita, onClick: () -> Unit) {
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
                Text(text = "${cita.fecha} • ${cita.hora}", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cita.pacienteNombre, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = "Consulta programada", fontSize = 13.sp, color = TextSecondary)
            }
            BadgeEstadoMedicoCita(estado = cita.estado)
        }
    }
}

@Composable
fun BadgeEstadoMedicoCita(estado: String) {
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontWeight = FontWeight.Bold
        )
    }
}
