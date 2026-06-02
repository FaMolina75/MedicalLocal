package com.example.medicallocal.medico.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Upcoming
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
import com.example.medicallocal.medico.viewmodel.MedicoViewModel
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.PrimaryBlue
import com.example.medicallocal.ui.theme.SurfaceGray
import com.example.medicallocal.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoHomeScreen(
    viewModel: MedicoViewModel,
    sessionManager: SessionManager,
    onNavigateToCitas: () -> Unit,
    onNavigateToHistorial: () -> Unit,
    onNavigateToEspecialidades: () -> Unit,
    onNavigateToAcercaDe: () -> Unit,
    onLogout: () -> Unit
) {
    val medico by viewModel.medico.collectAsState()
    val usuarioId = sessionManager.obtenerUsuarioId()
    val fotoPath = sessionManager.obtenerFotoPath()

    LaunchedEffect(usuarioId) {
        viewModel.cargarMedico(usuarioId)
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
                        text = "Hola, Dr. ${medico?.nombre ?: ""}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = medico?.especialidad ?: "",
                        fontSize = 16.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Switch Disponibilidad
            medico?.let { m ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Disponible para citas", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (m.estado == "ACTIVO") "Disponible" else "No disponible",
                                color = if (m.estado == "ACTIVO") Color(0xFF4CAF50) else Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        Switch(
                            checked = m.estado == "ACTIVO",
                            onCheckedChange = { viewModel.toggleDisponibilidad(m) },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Estadísticas
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                medico?.let { m ->
                    val hoy by viewModel.getCitasHoy(m.id).collectAsState(initial = 0)
                    val proximas by viewModel.getProximasCitas(m.id).collectAsState(initial = 0)
                    
                    MedicoStatCard("Citas hoy", hoy.toString(), Icons.Default.Today, Modifier.weight(1f))
                    MedicoStatCard("Próximas", proximas.toString(), Icons.Default.Upcoming, Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Botones de acción
            Button(
                onClick = onNavigateToCitas,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.Today, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver mis citas", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = onNavigateToHistorial,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.History, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver historial", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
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
fun MedicoStatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier
            .height(110.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            Text(label, fontSize = 12.sp, color = TextSecondary)
        }
    }
}
