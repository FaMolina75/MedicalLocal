package com.example.medicallocal.shared.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medicallocal.shared.constants.AppConstants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultaEspecialidadesScreen(
    onNavigateToMedicos: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Especialidades", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF2F2F7) // Color de fondo estilo iOS
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(AppConstants.ESPECIALIDADES) { especialidad ->
                EspecialidadCard(
                    especialidad = especialidad,
                    onClick = { onNavigateToMedicos(especialidad) }
                )
            }
        }
    }
}

@Composable
fun EspecialidadCard(
    especialidad: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = getIconForEspecialidad(especialidad),
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color(0xFF007AFF) // Azul Apple
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = especialidad,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = Color.Black
            )
        }
    }
}

fun getIconForEspecialidad(especialidad: String): ImageVector {
    return when (especialidad) {
        "Medicina General" -> Icons.Default.LocalHospital
        "Pediatría" -> Icons.Default.ChildCare
        "Cardiología" -> Icons.Default.FavoriteBorder
        "Dermatología" -> Icons.Default.Face
        "Ginecología" -> Icons.Default.Woman
        "Oftalmología" -> Icons.Default.Visibility
        "Traumatología" -> Icons.Default.PersonalInjury
        "Psiquiatría" -> Icons.Default.Psychology
        "Neurología" -> Icons.Default.Memory
        "Odontología" -> Icons.Default.MedicalServices
        else -> Icons.Default.MedicalInformation
    }
}
