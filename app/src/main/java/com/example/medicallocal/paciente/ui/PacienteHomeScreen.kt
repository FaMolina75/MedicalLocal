package com.example.medicallocal.paciente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.medicallocal.paciente.viewmodel.PacienteViewModel
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.PrimaryBlue
import com.example.medicallocal.ui.theme.SurfaceGray
import com.example.medicallocal.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PacienteHomeScreen(
    viewModel: PacienteViewModel,
    sessionManager: SessionManager,
    onNavigateToAgendar: () -> Unit,
    onNavigateToMisCitas: () -> Unit,
    onNavigateToHistorial: () -> Unit,
    onNavigateToEspecialidades: () -> Unit,
    onNavigateToAcercaDe: () -> Unit,
    onLogout: () -> Unit
) {
    val paciente by viewModel.paciente.collectAsState()
    val usuarioId = sessionManager.obtenerUsuarioId()
    val fotoPath = sessionManager.obtenerFotoPath()

    LaunchedEffect(usuarioId) {
        viewModel.cargarPaciente(usuarioId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medical", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            // Perfil y Saludo
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!fotoPath.isNullOrEmpty()) {
                    AsyncImage(
                        model = fotoPath,
                        contentDescription = "Perfil",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SurfaceGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Hola, ${paciente?.nombre ?: ""}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tarjetas de Citas
            paciente?.let { p ->
                val proximaCita by viewModel.getProximaCita(p.id).collectAsState(initial = null)
                val ultimaConsulta by viewModel.getUltimaConsulta(p.id).collectAsState(initial = null)

                CitaInfoCard(
                    title = "Próxima cita",
                    content = if (proximaCita != null) {
                        "${proximaCita?.fecha} - ${proximaCita?.hora}\nDr. ${proximaCita?.medicoNombre}"
                    } else {
                        "Sin citas programadas"
                    },
                    icon = Icons.Default.CalendarMonth
                )

                Spacer(modifier = Modifier.height(16.dp))

                CitaInfoCard(
                    title = "Última consulta",
                    content = ultimaConsulta?.fecha ?: "Sin consultas",
                    icon = Icons.Default.History
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Botones de acción
            Button(
                onClick = onNavigateToAgendar,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Agendar cita", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = onNavigateToMisCitas,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Ver mis citas", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onNavigateToHistorial,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue)
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = PrimaryBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mi Historial Médico", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = PrimaryBlue)
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            // Botones adicionales estilo Apple Outline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateToEspecialidades,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF007AFF))
                ) {
                    Text("Especialidades", color = Color(0xFF007AFF), fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onNavigateToAcercaDe,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF007AFF))
                ) {
                    Text("Acerca de", color = Color(0xFF007AFF), fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CitaInfoCard(title: String, content: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = PrimaryBlue)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontSize = 14.sp, color = TextSecondary)
                Text(text = content, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}
