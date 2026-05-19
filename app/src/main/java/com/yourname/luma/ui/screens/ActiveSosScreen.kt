package com.yourname.luma.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.yourname.luma.R
import com.yourname.luma.ui.viewmodel.ActiveSosUiState
import com.yourname.luma.ui.viewmodel.ActiveSosViewModel
import kotlinx.coroutines.flow.first

@Composable
fun ActiveSosScreen(
    navController: NavHostController,
    viewModel: ActiveSosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val secondsRemaining by viewModel.secondsRemaining.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var showPermissionRationale by remember { mutableStateOf(false) }
    var showCancelConfirmation by remember { mutableStateOf(false) }

    // ── Permission launchers ────────────────────────────────────────────────

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted: Boolean ->
            if (isGranted) {
                viewModel.checkAndShowSmsConfirmation()
            }
        }
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions: Map<String, Boolean> ->
            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (fineGranted || coarseGranted) {
                // Location permission granted — will be used when SMS is sent
            }
        }
    )

    // ── Initialization ──────────────────────────────────────────────────────

    LaunchedEffect(Unit) {
        val hasSmsPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasSmsPermission) {
            viewModel.checkAndShowSmsConfirmation()
        } else {
            showPermissionRationale = true
        }

        // Also check location permission if enabled
        val isLocationEnabled = viewModel.isLocationSharingEnabled.first()
        val hasLocationPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (isLocationEnabled && !hasLocationPermission) {
            locationPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    // ── Navigate away on cancel ─────────────────────────────────────────────

    LaunchedEffect(uiState) {
        if (uiState is ActiveSosUiState.Cancelled) {
            navController.popBackStack()
        }
    }

    // ── SMS permission rationale dialog ──────────────────────────────────────

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text(stringResource(R.string.sms_permission_needed)) },
            text = { Text(stringResource(R.string.sms_permission_rationale)) },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionRationale = false
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                }) {
                    Text(stringResource(R.string.grant_permission))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text(stringResource(R.string.not_now))
                }
            }
        )
    }

    // ── Cancel confirmation dialog ──────────────────────────────────────────

    // Intercept back press
    BackHandler {
        showCancelConfirmation = true
    }

    if (showCancelConfirmation) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmation = false },
            title = { Text(stringResource(R.string.cancel_sos_q)) },
            text = { Text(stringResource(R.string.cancel_sos_message)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cancelSos()
                    navController.previousBackStackEntry?.savedStateHandle?.set("sos_cancelled", true)
                    navController.popBackStack()
                }) {
                    Text(stringResource(R.string.yes_cancel), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirmation = false }) {
                    Text(stringResource(R.string.keep_going))
                }
            }
        )
    }

    // ── Main content ────────────────────────────────────────────────────────

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .padding(24.dp)
    ) {
        when (val state = uiState) {
            is ActiveSosUiState.CountingDown -> {
                ActiveSosContent(
                    currentContactName = state.currentContact.name,
                    currentContactPhone = state.currentContact.phoneNumber,
                    nextContactName = state.nextContactName,
                    secondsRemaining = secondsRemaining,
                    onCancel = { showCancelConfirmation = true },
                    onCall112 = { viewModel.makeBackupCall("112") },
                    onCall100 = { viewModel.makeBackupCall("100") }
                )
            }
            is ActiveSosUiState.WaitingForResponse -> {
                AlertDialog(
                    onDismissRequest = { /* Prevent dismiss */ },
                    title = { Text(stringResource(R.string.did_contact_answer, state.contactName)) },
                    text = { Text(stringResource(R.string.contact_answer_rationale)) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.onContactAnswered() }) {
                            Text(stringResource(R.string.yes_answered))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.onContactNotAnswered() }) {
                            Text(stringResource(R.string.no_move_to_next))
                        }
                    }
                )
            }
            ActiveSosUiState.Finished -> {
                StatusScreen(
                    icon = Icons.Filled.CheckCircle,
                    iconColor = Color(0xFF4CAF50),
                    title = stringResource(R.string.sos_resolved),
                    message = stringResource(R.string.sos_resolved_message),
                    onHome = { navController.popBackStack() }
                )
            }
            ActiveSosUiState.NoMoreContacts -> {
                StatusScreen(
                    icon = Icons.Filled.ErrorOutline,
                    iconColor = Color(0xFFD32F2F),
                    title = stringResource(R.string.all_contacts_tried),
                    message = stringResource(R.string.no_one_answered),
                    showEmergencyButtons = true,
                    onCall112 = { viewModel.makeBackupCall("112") },
                    onCall100 = { viewModel.makeBackupCall("100") },
                    onHome = { navController.popBackStack() }
                )
            }
            is ActiveSosUiState.ConfirmSms -> {
                AlertDialog(
                    onDismissRequest = { viewModel.onSmsStatusDismissed() },
                    title = { Text(stringResource(R.string.send_sms_alert_q)) },
                    text = {
                        Column {
                            Text(stringResource(R.string.send_sms_alert_message, state.contactCount))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "\"${state.message}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.sendSmsAlerts() }) {
                            Text(stringResource(R.string.send_now))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.onSmsStatusDismissed() }) {
                            Text(stringResource(R.string.dont_send))
                        }
                    }
                )
            }
            is ActiveSosUiState.SmsSentStatus -> {
                AlertDialog(
                    onDismissRequest = { viewModel.onSmsStatusDismissed() },
                    title = { Text(stringResource(R.string.sms_status)) },
                    text = { Text(stringResource(R.string.sms_status_message, state.successCount, state.totalCount)) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.onSmsStatusDismissed() }) {
                            Text(stringResource(R.string.ok))
                        }
                    }
                )
            }
            else -> {
                // Loading or Idle — no UI
            }
        }
    }
}

// ── Components ──────────────────────────────────────────────────────────────────

@Composable
private fun StatusScreen(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    message: String,
    showEmergencyButtons: Boolean = false,
    onCall112: () -> Unit = {},
    onCall100: () -> Unit = {},
    onHome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        if (showEmergencyButtons) {
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmergencyBackupButton(
                    label = stringResource(R.string.call_112),
                    onClick = onCall112,
                    modifier = Modifier.weight(1f)
                )
                EmergencyBackupButton(
                    label = stringResource(R.string.call_100),
                    onClick = onCall100,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(stringResource(R.string.return_home), color = Color.White)
        }
    }
}

@Composable
private fun ActiveSosContent(
    currentContactName: String,
    currentContactPhone: String,
    nextContactName: String?,
    secondsRemaining: Int,
    onCancel: () -> Unit,
    onCall112: () -> Unit,
    onCall100: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ── Top: Current Contact Info ───────────────────────────────────
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Text(
                text = stringResource(R.string.calling),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                text = currentContactName,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White
            )
            Text(
                text = currentContactPhone,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.6f)
            )
        }

        // ── Middle: Countdown Timer ─────────────────────────────────────
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(240.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.1f),
                    style = Stroke(width = 12.dp.toPx())
                )
            }

            val progress = secondsRemaining / 20f
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color(0xFFD32F2F),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = secondsRemaining.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 80.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.seconds),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 2.sp
                    ),
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }

        // ── Bottom: Next Contact & Buttons ──────────────────────────────
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            if (nextContactName != null) {
                Text(
                    text = stringResource(R.string.next_up, nextContactName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            }

            Button(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.cancel_sos_btn),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmergencyBackupButton(
                    label = stringResource(R.string.call_112),
                    onClick = onCall112,
                    modifier = Modifier.weight(1f)
                )
                EmergencyBackupButton(
                    label = stringResource(R.string.call_100),
                    onClick = onCall100,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EmergencyBackupButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(12.dp),
        border = null,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White.copy(alpha = 0.08f),
            contentColor = Color.White
        )
    ) {
        Icon(
            imageVector = Icons.Default.Call,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
        )
    }
}
