package com.home.app.core.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.home.app.R
import com.home.app.core.navigation.Screen
import com.home.app.core.ui.components.SubAppTile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    backupViewModel: HomeBackupViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentDate = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    val backupState by backupViewModel.backupState.collectAsState()

    var showBackupDialog by remember { mutableStateOf(false) }

    // Restore ZIP file launcher
    val restoreZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            backupViewModel.restoreFromZipFile(uri)
        }
    }

    LaunchedEffect(backupState) {
        when (val state = backupState) {
            is BackupUiState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                backupViewModel.resetState()
            }
            is BackupUiState.Error -> {
                Toast.makeText(context, state.error, Toast.LENGTH_LONG).show()
                backupViewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = currentDate,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showBackupDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.FolderZip,
                            contentDescription = "Full ZIP Backup & Restore",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    SubAppTile(
                        icon = Icons.Default.Bolt,
                        title = stringResource(id = R.string.subapp_electricity),
                        subtitle = stringResource(id = R.string.active),
                        isActive = true,
                        onClick = { navController.navigate(Screen.BillList.route) }
                    )
                }
                item {
                    SubAppTile(
                        icon = Icons.Default.ShoppingCart,
                        title = stringResource(id = R.string.subapp_grocery),
                        subtitle = stringResource(id = R.string.active),
                        isActive = true,
                        onClick = { navController.navigate(Screen.GroceryList.route) }
                    )
                }
                item {
                    SubAppTile(
                        icon = Icons.Default.Description,
                        title = stringResource(id = R.string.subapp_documents),
                        subtitle = stringResource(id = R.string.active),
                        isActive = true,
                        onClick = { navController.navigate(Screen.DocumentCategories.route) }
                    )
                }
                item {
                    SubAppTile(
                        icon = Icons.Default.Notifications,
                        title = stringResource(id = R.string.subapp_reminders),
                        subtitle = stringResource(id = R.string.active),
                        isActive = true,
                        onClick = { navController.navigate(Screen.ReminderList.route) }
                    )
                }
            }

            // ZIP Backup & Restore Dialog
            if (showBackupDialog) {
                AlertDialog(
                    onDismissRequest = { showBackupDialog = false },
                    title = { Text("Full App ZIP Backup & Restore") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Create a single ZIP file containing all app data and card/bill images, or upload a ZIP file to restore:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // 1. Create & Share ZIP Backup
                            Button(
                                onClick = {
                                    showBackupDialog = false
                                    backupViewModel.createAndShareZipBackup { chooserIntent ->
                                        context.startActivity(chooserIntent)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Text("Create & Share ZIP Backup")
                                }
                            }

                            HorizontalDivider()

                            // 2. Upload ZIP to Restore
                            OutlinedButton(
                                onClick = {
                                    showBackupDialog = false
                                    restoreZipLauncher.launch("application/zip")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null)
                                    Text("Upload ZIP to Restore App")
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showBackupDialog = false }) {
                            Text("Close")
                        }
                    }
                )
            }

            if (backupState is BackupUiState.Processing) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Processing ZIP Backup / Restore") },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("Compressing or restoring all data and images...")
                        }
                    },
                    confirmButton = {}
                )
            }
        }
    }
}
