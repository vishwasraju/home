package com.home.app.feature.documents.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import com.home.app.feature.documents.data.model.CategoryNames
import com.home.app.feature.documents.data.model.DocumentField
import com.home.app.feature.documents.data.model.DocumentItem
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDocumentScreen(
    personName: String,
    docId: String?,
    viewModel: DocumentViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    var selectedPerson by remember { mutableStateOf(personName) }
    var title by remember { mutableStateOf("") }
    var docNumber by remember { mutableStateOf("") }
    var frontUri by remember { mutableStateOf<Uri?>(null) }
    var backUri by remember { mutableStateOf<Uri?>(null) }
    val fields = remember { mutableStateListOf<Pair<String, String>>() }

    // Dropdown state for Person Selection
    var dropdownExpanded by remember { mutableStateOf(false) }

    // Photo Source Picker Dialog State ("front" or "back")
    var showSourceDialogFor by remember { mutableStateOf<String?>(null) }
    var activePhotoTarget by remember { mutableStateOf<String?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            if (activePhotoTarget == "front") frontUri = tempCameraUri
            else if (activePhotoTarget == "back") backUri = tempCameraUri
        }
    }

    val frontLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) frontUri = uri
    }

    val backLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) backUri = uri
    }

    fun launchCamera(target: String) {
        activePhotoTarget = target
        val tempFile = File(context.cacheDir, "doc_${target}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        tempCameraUri = uri
        cameraLauncher.launch(uri)
    }

    fun launchGallery(target: String) {
        if (target == "front") frontLauncher.launch("image/*")
        else backLauncher.launch("image/*")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (docId == null) "Add New Document" else "Edit Document") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (title.isBlank()) {
                                Toast.makeText(context, "Please enter a document title", Toast.LENGTH_SHORT).show()
                                return@IconButton
                            }

                            // Convert selected Uris to temporary files for saving
                            val frontFile = frontUri?.let { copyUriToFile(context, it, "temp_front.jpg") }
                            val backFile = backUri?.let { copyUriToFile(context, it, "temp_back.jpg") }

                            val docFields = fields.map { DocumentField(it.first, it.second) }

                            val documentToSave = DocumentItem(
                                id = docId ?: "",
                                personName = selectedPerson,
                                title = title,
                                docNumber = docNumber,
                                fields = docFields,
                                createdAt = System.currentTimeMillis()
                            )

                            viewModel.saveDocument(
                                document = documentToSave,
                                frontFile = frontFile,
                                backFile = backFile,
                                onSuccess = {
                                    Toast.makeText(context, "Document saved successfully!", Toast.LENGTH_SHORT).show()
                                    onNavigateBack()
                                },
                                onError = { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save Document"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Select Person Category
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = !dropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedPerson,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Person / Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    CategoryNames.ALL_CATEGORIES.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                selectedPerson = category
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Document Title (e.g., Aadhaar Card, PAN Card, Passport)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Document Title (e.g. Aadhaar Card, PAN Card)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Document Number
            OutlinedTextField(
                value = docNumber,
                onValueChange = { docNumber = it },
                label = { Text("Card / Document Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            HorizontalDivider()

            // Images selection
            Text(
                text = "Document Photos (Optional)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Front image picker box
                ImagePickerBox(
                    label = "Front Photo",
                    imageUri = frontUri,
                    onPick = { showSourceDialogFor = "front" },
                    modifier = Modifier.weight(1f)
                )

                // Back image picker box
                ImagePickerBox(
                    label = "Back Photo",
                    imageUri = backUri,
                    onPick = { showSourceDialogFor = "back" },
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider()

            // Dynamic Custom Detail Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Custom Field Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = { fields.add("Field ${fields.size + 1}" to "") }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Detail Field")
                }
            }

            if (fields.isEmpty()) {
                Text(
                    text = "No custom fields added yet. Click '+' to add fields like Name, DOB, Expiry Date, etc.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            fields.forEachIndexed { index, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pair.first,
                        onValueChange = { fields[index] = it to pair.second },
                        label = { Text("Label") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = pair.second,
                        onValueChange = { fields[index] = pair.first to it },
                        label = { Text("Value") },
                        modifier = Modifier.weight(1.5f)
                    )

                    IconButton(
                        onClick = { fields.removeAt(index) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove field",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    // Photo Source Picker Modal Dialog
    if (showSourceDialogFor != null) {
        val target = showSourceDialogFor!!
        val isFront = target == "front"
        val hasImage = if (isFront) frontUri != null else backUri != null

        AlertDialog(
            onDismissRequest = { showSourceDialogFor = null },
            title = { Text(if (isFront) "Front Document Photo" else "Back Document Photo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showSourceDialogFor = null
                            launchCamera(target)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Take Photo with Camera")
                    }

                    TextButton(
                        onClick = {
                            showSourceDialogFor = null
                            launchGallery(target)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Choose from Gallery")
                    }

                    if (hasImage) {
                        TextButton(
                            onClick = {
                                if (isFront) frontUri = null else backUri = null
                                showSourceDialogFor = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Remove Photo")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSourceDialogFor = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ImagePickerBox(
    label: String,
    imageUri: Uri?,
    onPick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(130.dp)
            .clickable { onPick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun copyUriToFile(context: android.content.Context, uri: Uri, fileName: String): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.cacheDir, fileName)
        val outputStream = FileOutputStream(file)
        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
