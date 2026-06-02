package com.example.medicallocal.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.ui.theme.PrimaryBlue
import com.example.medicallocal.ui.theme.SurfaceGray
import com.example.medicallocal.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    viewModel: AdminViewModel,
    onNavigateToMedicos: () -> Unit,
    onNavigateToPacientes: () -> Unit,
    onNavigateToCitas: () -> Unit,
    onNavigateToEspecialidades: () -> Unit,
    onNavigateToAcercaDe: () -> Unit,
    onLogout: () -> Unit
) {
    val totalMedicos by viewModel.totalMedicos.collectAsState()
    val totalPacientes by viewModel.totalPacientes.collectAsState()
    val citasHoy by viewModel.citasHoy.collectAsState()
    val proximasCitas by viewModel.proximasCitas.collectAsState()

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
            Text(
                text = "Hola, Administrador",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Grid de estadísticas
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item { StatCard("Médicos", totalMedicos.toString(), Icons.Default.MedicalServices) }
                item { StatCard("Pacientes", totalPacientes.toString(), Icons.Default.Groups) }
                item { StatCard("Citas hoy", citasHoy.toString(), Icons.Default.Today) }
                item { StatCard("Próximas", proximasCitas.toString(), Icons.Default.CalendarMonth) }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Botones de gestión
            AdminActionButton("Gestionar médicos", onNavigateToMedicos)
            Spacer(modifier = Modifier.height(12.dp))
            AdminActionButton("Gestionar pacientes", onNavigateToPacientes)
            Spacer(modifier = Modifier.height(12.dp))
            AdminActionButton("Ver citas", onNavigateToCitas)
            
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
fun StatCard(label: String, value: String, icon: ImageVector) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun AdminActionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
    ) {
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
