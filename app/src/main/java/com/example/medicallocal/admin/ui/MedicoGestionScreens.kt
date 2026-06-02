package com.example.medicallocal.admin.ui

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.shared.constants.AppConstants
import com.example.medicallocal.shared.model.Medico
import com.example.medicallocal.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoListScreen(
    viewModel: AdminViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToForm: (Long?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val medicos by viewModel.medicosFiltrados.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Gestionar Médicos", fontWeight = FontWeight.Bold) },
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
                Icon(Icons.Default.Add, contentDescription = "Agregar Médico")
            }
        },
        containerColor = BackgroundWhite
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Buscador con estilo Apple
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                placeholder = { Text("Nombre o especialidad...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryBlue) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = SurfaceGray,
                    unfocusedContainerColor = SurfaceGray
                ),
                singleLine = true
            )

            if (medicos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay médicos registrados", color = TextSecondary, fontWeight = FontWeight.Medium)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(medicos) { medico ->
                        MedicoCard(medico = medico, onClick = { onNavigateToDetail(medico.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun MedicoCard(medico: Medico, onClick: () -> Unit) {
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
            Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(SurfaceGray)) {
                if (medico.fotoPath.isNotEmpty()) {
                    AsyncImage(
                        model = medico.fotoPath,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.align(Alignment.Center).size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = medico.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextPrimary)
                Text(text = medico.especialidad, color = TextSecondary, fontSize = 14.sp)
            }
            
            BadgeEstado(estado = medico.estado)
        }
    }
}

@Composable
fun BadgeEstado(estado: String) {
    val color = if (estado == "Activo") SuccessGreen else Color.Gray
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = estado,
            color = color,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoDetailScreen(
    id: Long,
    viewModel: AdminViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val medicoState = viewModel.getMedicoById(id).collectAsState(initial = null)
    val medico = medicoState.value
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.message.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle Médico", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundWhite)
            )
        },
        containerColor = BackgroundWhite
    ) { padding ->
        medico?.let { m ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(140.dp).clip(CircleShape).background(SurfaceGray).shadow(4.dp, CircleShape)) {
                    if (m.fotoPath.isNotEmpty()) {
                        AsyncImage(model = m.fotoPath, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.align(Alignment.Center).size(70.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(text = m.nombre, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                BadgeEstado(estado = m.estado)
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        DetailItem(label = "Especialidad", value = m.especialidad, icon = Icons.Default.MedicalServices)
                        DetailItem(label = "Cédula Profesional", value = m.cedula, icon = Icons.Default.Badge)
                        DetailItem(label = "Teléfono de Contacto", value = m.telefono, icon = Icons.Default.Phone)
                        DetailItem(label = "Correo Electrónico", value = m.correo, icon = Icons.Default.Email)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onNavigateToForm,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Editar Información", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedButton(
                    onClick = { viewModel.cambiarEstadoMedico(m) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryBlue)
                ) {
                    Text("Cambiar Estado", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminar Médico", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("¿Eliminar Médico?") },
            text = { Text("Esta acción eliminará permanentemente al médico y su cuenta de usuario asociada.") },
            confirmButton = {
                Button(
                    onClick = {
                        medico?.let { viewModel.eliminarMedico(it) }
                        showDeleteDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun DetailItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoFormScreen(
    medicoId: Long?,
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val isLoading by viewModel.isLoading.collectAsState()
    
    var nombre by remember { mutableStateOf("") }
    var especialidad by remember { mutableStateOf("") }
    var cedula by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var fotoPath by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(medicoId) {
        if (medicoId != null) {
            viewModel.getMedicoById(medicoId).collect { medico ->
                medico?.let {
                    nombre = it.nombre
                    especialidad = it.especialidad
                    cedula = it.cedula
                    telefono = it.telefono
                    correo = it.correo
                    fotoPath = it.fotoPath
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.message.collectLatest {
            snackbarHostState.showSnackbar(it)
            if (it.contains("éxito", ignoreCase = true)) {
                onNavigateBack()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (medicoId == null) "Nuevo Médico" else "Editar Médico", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        containerColor = BackgroundWhite
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                PhotoPickerAdmin(
                    initialPath = fotoPath,
                    onImageSelected = { uri ->
                        val savedPath = saveImageLocally(context, uri)
                        if (savedPath != null) fotoPath = savedPath
                    }
                )
                Text("Toca para cambiar foto", fontSize = 14.sp, color = PrimaryBlue, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
            }

            item {
                FormTextField(value = nombre, onValueChange = { nombre = it }, label = "Nombre completo *", icon = Icons.Default.Person)
            }

            item {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = especialidad,
                        onValueChange = {},
                        label = { Text("Especialidad *") },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        readOnly = true,
                        leadingIcon = { Icon(Icons.Default.MedicalServices, null, tint = PrimaryBlue) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        AppConstants.ESPECIALIDADES.forEach { esp ->
                            DropdownMenuItem(
                                text = { Text(esp) },
                                onClick = { especialidad = esp; expanded = false }
                            )
                        }
                    }
                }
            }

            item { FormTextField(value = cedula, onValueChange = { cedula = it }, label = "Cédula profesional *", icon = Icons.Default.Badge) }
            item { FormTextField(value = telefono, onValueChange = { telefono = it }, label = "Teléfono *", icon = Icons.Default.Phone) }
            item { 
                FormTextField(
                    value = correo, 
                    onValueChange = { correo = it }, 
                    label = "Correo electrónico *", 
                    icon = Icons.Default.Email,
                    readOnly = medicoId != null
                ) 
            }

            if (medicoId == null) {
                item { FormTextField(value = pass, onValueChange = { pass = it }, label = "Contraseña *", icon = Icons.Default.Lock, isPassword = true) }
                item { FormTextField(value = confirmPass, onValueChange = { confirmPass = it }, label = "Confirmar contraseña *", icon = Icons.Default.Lock, isPassword = true) }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                val isFormValid = nombre.isNotBlank() && especialidad.isNotBlank() && cedula.isNotBlank() && 
                                telefono.isNotBlank() && correo.isNotBlank() &&
                                (medicoId != null || (pass.length >= 6 && pass == confirmPass))
                
                Button(
                    onClick = {
                        viewModel.guardarMedico(medicoId, nombre, especialidad, cedula, telefono, correo, fotoPath, pass)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = isFormValid && !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text("Guardar Médico", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = { Icon(icon, null, tint = PrimaryBlue) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        readOnly = readOnly,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            focusedContainerColor = if (readOnly) SurfaceGray else Color.Transparent,
            unfocusedContainerColor = if (readOnly) SurfaceGray else Color.Transparent
        ),
        singleLine = true
    )
}

@Composable
fun PhotoPickerAdmin(initialPath: String, onImageSelected: (Uri) -> Unit) {
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<Uri?>(if (initialPath.isNotEmpty()) Uri.fromFile(File(initialPath)) else null) }
    var showDialog by remember { mutableStateOf(false) }
    var tempUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { imageUri = it; onImageSelected(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) tempUri?.let { imageUri = it; onImageSelected(it) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            tempUri = createTempUriAdmin(context)
            tempUri?.let { cameraLauncher.launch(it) }
        }
    }

    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(SurfaceGray)
            .clickable { showDialog = true }
            .border(3.dp, PrimaryBlue, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (imageUri != null) {
            AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Foto de Perfil") },
            text = { Text("Selecciona la fuente de la imagen") },
            confirmButton = {
                TextButton(onClick = { showDialog = false; permissionLauncher.launch(Manifest.permission.CAMERA) }) { 
                    Text("Cámara", fontWeight = FontWeight.Bold, color = PrimaryBlue) 
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false; galleryLauncher.launch("image/*") }) { 
                    Text("Galería", fontWeight = FontWeight.Bold, color = PrimaryBlue) 
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

private fun createTempUriAdmin(context: Context): Uri? {
    val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Medical/Fotos")
    if (!directory.exists()) directory.mkdirs()
    val tempFile = File.createTempFile("medico_", ".jpg", directory)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
}

private fun saveImageLocally(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        
        val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Medical/Fotos")
        if (!directory.exists()) directory.mkdirs()
        
        val fileName = "medico_${System.currentTimeMillis()}.jpg"
        val file = File(directory, fileName)
        val out = FileOutputStream(file)
        // Comprimir al 80% para mantener calidad bajo 500KB
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        out.flush()
        out.close()
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}
