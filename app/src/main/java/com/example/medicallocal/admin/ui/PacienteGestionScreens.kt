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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.medicallocal.admin.viewmodel.AdminViewModel
import com.example.medicallocal.shared.model.Paciente
import com.example.medicallocal.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PacienteListScreen(
    viewModel: AdminViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToForm: (Long?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val pacientes by viewModel.pacientesFiltrados.collectAsState()
    val searchQuery by viewModel.searchQueryPacientes.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Gestionar Pacientes", fontWeight = FontWeight.Bold) },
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
                Icon(Icons.Default.Add, contentDescription = "Agregar Paciente")
            }
        },
        containerColor = BackgroundWhite
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQueryPacientes(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                placeholder = { Text("Nombre o NSS...") },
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

            if (pacientes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay pacientes registrados", color = TextSecondary, fontWeight = FontWeight.Medium)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pacientes) { paciente ->
                        PacienteCard(paciente = paciente, onClick = { onNavigateToDetail(paciente.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun PacienteCard(paciente: Paciente, onClick: () -> Unit) {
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
                if (paciente.fotoPath.isNotEmpty()) {
                    AsyncImage(
                        model = paciente.fotoPath,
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
                Text(text = paciente.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextPrimary)
                Text(text = "NSS: ${paciente.nss}", color = TextSecondary, fontSize = 14.sp)
                Text(text = "${paciente.edad} años • ${paciente.sexo}", color = TextSecondary, fontSize = 13.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PacienteDetailScreen(
    id: Long,
    viewModel: AdminViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateToHistorial: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val pacienteState = viewModel.getPacienteById(id).collectAsState(initial = null)
    val paciente = pacienteState.value
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.message.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle Paciente", fontWeight = FontWeight.Bold) },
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
        paciente?.let { p ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(140.dp).clip(CircleShape).background(SurfaceGray).shadow(4.dp, CircleShape)) {
                    if (p.fotoPath.isNotEmpty()) {
                        AsyncImage(model = p.fotoPath, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.align(Alignment.Center).size(70.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(text = p.nombre, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        DetailItemPaciente(label = "NSS", value = p.nss, icon = Icons.Default.Badge)
                        DetailItemPaciente(label = "Edad", value = "${p.edad} años", icon = Icons.Default.Cake)
                        DetailItemPaciente(label = "Sexo", value = p.sexo, icon = Icons.Default.Wc)
                        DetailItemPaciente(label = "Teléfono", value = p.telefono, icon = Icons.Default.Phone)
                        DetailItemPaciente(label = "Correo", value = p.correo, icon = Icons.Default.Email)
                        DetailItemPaciente(label = "Dirección", value = p.direccion, icon = Icons.Default.Home)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onNavigateToForm,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Editar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedButton(
                    onClick = onNavigateToHistorial,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryBlue)
                ) {
                    Text("Ver historial", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminar", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("¿Eliminar Paciente?") },
            text = { Text("Esta acción eliminará permanentemente al paciente y su cuenta de usuario.") },
            confirmButton = {
                Button(
                    onClick = {
                        paciente?.let { viewModel.eliminarPaciente(it) }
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
fun DetailItemPaciente(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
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
fun PacienteFormScreen(
    pacienteId: Long?,
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val isLoading by viewModel.isLoading.collectAsState()
    
    var nombre by remember { mutableStateOf("") }
    var nss by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var fotoPath by remember { mutableStateOf("") }
    var expandedSexo by remember { mutableStateOf(false) }

    LaunchedEffect(pacienteId) {
        if (pacienteId != null) {
            viewModel.getPacienteById(pacienteId).collect { paciente ->
                paciente?.let {
                    nombre = it.nombre
                    nss = it.nss
                    edad = it.edad.toString()
                    sexo = it.sexo
                    telefono = it.telefono
                    correo = it.correo
                    direccion = it.direccion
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
                title = { Text(if (pacienteId == null) "Nuevo Paciente" else "Editar Paciente", fontWeight = FontWeight.Bold) },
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
                PhotoPickerPaciente(
                    initialPath = fotoPath,
                    onImageSelected = { uri ->
                        val savedPath = saveImageLocallyPaciente(context, uri)
                        if (savedPath != null) fotoPath = savedPath
                    }
                )
            }

            item { FormTextFieldPaciente(value = nombre, onValueChange = { nombre = it }, label = "Nombre completo *", icon = Icons.Default.Person) }
            item { FormTextFieldPaciente(value = nss, onValueChange = { nss = it }, label = "NSS *", icon = Icons.Default.Badge) }
            item { 
                FormTextFieldPaciente(
                    value = edad, 
                    onValueChange = { if (it.all { char -> char.isDigit() }) edad = it }, 
                    label = "Edad *", 
                    icon = Icons.Default.Cake,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                ) 
            }

            item {
                val sexosList = listOf("Masculino", "Femenino", "Prefiero no decir")
                ExposedDropdownMenuBox(
                    expanded = expandedSexo,
                    onExpandedChange = { expandedSexo = !expandedSexo },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = sexo,
                        onValueChange = {},
                        label = { Text("Sexo *") },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        readOnly = true,
                        leadingIcon = { Icon(Icons.Default.Wc, null, tint = PrimaryBlue) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSexo) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color.LightGray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSexo,
                        onDismissRequest = { expandedSexo = false }
                    ) {
                        sexosList.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = { 
                                    sexo = opcion
                                    expandedSexo = false 
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
            }

            item { FormTextFieldPaciente(value = telefono, onValueChange = { telefono = it }, label = "Teléfono *", icon = Icons.Default.Phone) }
            item { 
                FormTextFieldPaciente(
                    value = correo, 
                    onValueChange = { correo = it }, 
                    label = "Correo electrónico *", 
                    icon = Icons.Default.Email,
                    readOnly = pacienteId != null
                ) 
            }
            item { FormTextFieldPaciente(value = direccion, onValueChange = { direccion = it }, label = "Dirección *", icon = Icons.Default.Home) }

            if (pacienteId == null) {
                item { FormTextFieldPaciente(value = pass, onValueChange = { pass = it }, label = "Contraseña *", icon = Icons.Default.Lock, isPassword = true) }
                item { FormTextFieldPaciente(value = confirmPass, onValueChange = { confirmPass = it }, label = "Confirmar contraseña *", icon = Icons.Default.Lock, isPassword = true) }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                val isFormValid = nombre.isNotBlank() && nss.isNotBlank() && edad.isNotBlank() && 
                                sexo.isNotBlank() && telefono.isNotBlank() && correo.isNotBlank() && 
                                direccion.isNotBlank() &&
                                (pacienteId != null || (pass.length >= 6 && pass == confirmPass))
                
                Button(
                    onClick = {
                        viewModel.guardarPaciente(pacienteId, nombre, nss, edad.toIntOrNull() ?: 0, sexo, telefono, correo, direccion, fotoPath, pass)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = isFormValid && !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text("Guardar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun FormTextFieldPaciente(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = { Icon(icon, null, tint = PrimaryBlue) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        readOnly = readOnly,
        keyboardOptions = keyboardOptions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            focusedContainerColor = if (readOnly) SurfaceGray else Color.Transparent,
            unfocusedContainerColor = if (readOnly) SurfaceGray else Color.Transparent
        ),
        singleLine = true
    )
}

@Composable
fun PhotoPickerPaciente(initialPath: String, onImageSelected: (Uri) -> Unit) {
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
            tempUri = createTempUriPaciente(context)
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

private fun createTempUriPaciente(context: Context): Uri? {
    val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Medical/Fotos")
    if (!directory.exists()) directory.mkdirs()
    val tempFile = File.createTempFile("paciente_", ".jpg", directory)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
}

private fun saveImageLocallyPaciente(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Medical/Fotos")
        if (!directory.exists()) directory.mkdirs()
        val fileName = "paciente_${System.currentTimeMillis()}.jpg"
        val file = File(directory, fileName)
        val out = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        out.flush(); out.close()
        file.absolutePath
    } catch (e: Exception) { null }
}
