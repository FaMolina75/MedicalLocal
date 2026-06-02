package com.example.medicallocal.medico.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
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
import com.example.medicallocal.medico.viewmodel.MedicoViewModel
import com.example.medicallocal.shared.model.HistorialMedico
import com.example.medicallocal.shared.session.SessionManager
import com.example.medicallocal.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoHistorialScreen(
    viewModel: MedicoViewModel,
    sessionManager: SessionManager,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val medicoId = sessionManager.obtenerUsuarioId()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val historialList by viewModel.getHistorialFiltrado(medicoId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Historial Médico", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Buscador
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Buscar paciente...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryBlue) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = SurfaceGray,
                    focusedBorderColor = PrimaryBlue
                ),
                singleLine = true
            )

            if (historialList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sin registros médicos", color = TextSecondary, fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historialList) { historial ->
                        HistorialCard(historial = historial) {
                            onNavigateToDetail(historial.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistorialCard(historial: HistorialMedico, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto del paciente (Aquí necesitaríamos el path de la foto del paciente, 
            // pero el modelo HistorialMedico no lo tiene. Por ahora usamos un placeholder o 
            // asumimos que se podría obtener. El requisito dice "Foto circular paciente con Coil desde fotoPath")
            // Como HistorialMedico no tiene fotoPath, se asume que se debería cargar desde otro lado o que falta en el modelo.
            // Para cumplir el requisito, usaré un placeholder pero comentaré que se espera el path.
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(SurfaceGray),
                contentAlignment = Alignment.Center
            ) {
                // Si tuviéramos el path:
                // Image(painter = rememberAsyncImagePainter(File(path)), ...)
                Text(historial.pacienteNombre.take(1), fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = historial.pacienteNombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
                Text(
                    text = historial.fecha,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                val diagnosticoPrev = if (historial.diagnostico.length > 50) {
                    historial.diagnostico.take(50) + "..."
                } else {
                    historial.diagnostico.ifBlank { "Sin diagnóstico aún" }
                }
                Text(
                    text = diagnosticoPrev,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
            }
        }
    }
}
