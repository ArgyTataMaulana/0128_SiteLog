package com.argy.sitelog.view

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.argy.sitelog.R
import com.argy.sitelog.util.LocalFileManager
import com.argy.sitelog.util.LocationHelper
import com.argy.sitelog.viewmodel.PenyediaViewModel
import com.argy.sitelog.viewmodel.UnggahDokumentasiViewModel
import java.io.File

@Composable
fun HalamanUnggahDokumentasi(
    projectId: Int,
    taskId: Int,
    initialMode: String,
    onUploadSuccess: (Int, Int, String) -> Unit,
    onShowMessage: (String) -> Unit,
    viewModel: UnggahDokumentasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var showTaskDropdown by remember { mutableStateOf(false) }
    var locationPromptedOnce by remember { mutableStateOf(false) }
    var pendingMediaAction by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val msgCameraDenied = stringResource(R.string.msg_izin_kamera_ditolak)

    LaunchedEffect(projectId, taskId, initialMode) {
        viewModel.initUploadScreen(projectId, taskId, initialMode)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val rawFile = pendingCameraFile
        val rawUri = pendingCameraUri
        pendingCameraFile = null
        pendingCameraUri = null
        if (success && rawUri != null) {
            viewModel.processPickedImage(context, rawUri, rawCameraFile = rawFile)
        } else {
            LocalFileManager.deleteFileSafely(rawFile)
        }
    }

    val pickGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.processPickedImage(context, uri, rawCameraFile = null)
        }
    }

    val launchCameraNow: () -> Unit = {
        val (file, uri) = LocalFileManager.createCameraCaptureFile(context)
        pendingCameraFile = file
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraNow()
        } else {
            onShowMessage(msgCameraDenied)
        }
    }

    val proceedWithMediaAction: (String) -> Unit = { action ->
        if (action == "camera") {
            val hasCam = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            if (hasCam) {
                launchCameraNow()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        } else {
            pickGalleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        // Baik izin GPS diberikan maupun ditolak, tetap lanjutkan sesuai aturan fallback SRS (REQ-DOC-04)
        val action = pendingMediaAction
        pendingMediaAction = null
        if (action != null) {
            proceedWithMediaAction(action)
        }
    }

    val triggerMediaWithLocationCheck: (String) -> Unit = { action ->
        if (!LocationHelper.hasLocationPermission(context) && !locationPromptedOnce) {
            locationPromptedOnce = true
            pendingMediaAction = action
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            proceedWithMediaAction(action)
        }
    }

    // Pemicu otomatis dari menu radial navbar Crew (Kamera atau Galeri)
    LaunchedEffect(uiState.isLoadingTasks, uiState.pendingAutoLaunch, uiState.selectedTaskId) {
        val auto = uiState.pendingAutoLaunch
        if (!uiState.isLoadingTasks && auto != null) {
            viewModel.consumeAutoLaunch()
            if (uiState.selectedTaskId > 0) {
                triggerMediaWithLocationCheck(auto)
            }
        }
    }

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)
    val radiusLarge = dimensionResource(R.dimen.radius_large)
    val radiusPill = dimensionResource(R.dimen.radius_pill)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    val navy = colorResource(R.color.sitelog_navy)
    val orange = colorResource(R.color.sitelog_orange)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val approvedBg = colorResource(R.color.status_approved_bg)
    val approvedText = colorResource(R.color.status_approved_text)
    val dangerBg = colorResource(R.color.status_rejected_bg)
    val dangerText = colorResource(R.color.status_rejected_text)
    val infoBg = colorResource(R.color.sitelog_info_bg)
    val white = colorResource(R.color.white)

    if (uiState.isLoadingTasks) {
        TampilanMemuat()
        return
    }

    if (uiState.initialTaskId <= 0 && uiState.assignedTasks.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padLarge),
            contentAlignment = Alignment.Center
        ) {
            TampilanKosong(
                judul = stringResource(R.string.kosong_task_unggah_judul),
                deskripsi = stringResource(R.string.kosong_task_unggah_desc)
            )
        }
        return
    }

    val busy = uiState.isProcessingImage || uiState.isUploading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = padLarge, vertical = padSmall),
        verticalArrangement = Arrangement.spacedBy(padMedium)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.title_unggah_dokumentasi),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Text(
                text = uiState.selectedTaskTitle.ifBlank {
                    stringResource(R.string.sub_unggah_dokumentasi)
                },
                fontSize = 13.sp,
                color = textSecondary
            )
        }

        // Dropdown pilih task bila masuk melalui tombol tengah / radial navbar Crew
        if (uiState.initialTaskId <= 0) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FormFieldLabel(text = stringResource(R.string.label_pilih_task_unggah))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if (uiState.selectedTaskTitle.isNotBlank()) {
                            "${uiState.selectedProjectName} - ${uiState.selectedTaskTitle}"
                        } else {
                            ""
                        },
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        placeholder = {
                            Text(stringResource(R.string.hint_pilih_task_unggah), color = textSecondary)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !busy) { showTaskDropdown = true },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = navy
                            )
                        },
                        singleLine = true,
                        isError = uiState.taskError != null,
                        supportingText = uiState.taskError?.let { err -> { Text(err) } },
                        shape = RoundedCornerShape(radiusMedium),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = textPrimary,
                            disabledPlaceholderColor = textSecondary,
                            disabledContainerColor = surfaceColor,
                            disabledBorderColor = if (uiState.taskError != null) dangerText else borderColor,
                            disabledTrailingIconColor = navy
                        )
                    )

                    DropdownMenu(
                        expanded = showTaskDropdown,
                        onDismissRequest = { showTaskDropdown = false },
                        modifier = Modifier.background(surfaceColor)
                    ) {
                        uiState.assignedTasks.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = option.task.title,
                                            color = textPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${option.projectName} · ${option.task.status}",
                                            color = textSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.onSelectAssignedTask(option)
                                    showTaskDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Dua tombol sumber foto: Kamera Belakang & Pilih dari Galeri (REQ-DOC-01)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(padSmall + 2.dp)
        ) {
            OutlinedButton(
                onClick = { triggerMediaWithLocationCheck("camera") },
                enabled = !busy,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(radiusPill),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = null,
                    tint = navy,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.tombol_kamera_belakang),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = navy,
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = { triggerMediaWithLocationCheck("gallery") },
                enabled = !busy,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(radiusPill),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = null,
                    tint = navy,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.tombol_pilih_galeri),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = navy,
                    maxLines = 1
                )
            }
        }

        // Pratinjau foto ber-watermark permanen
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(radiusLarge),
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, if (uiState.photoError != null) dangerText else borderColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(225.dp)
                    .background(surfaceSoft),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.isProcessingImage -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(padSmall),
                            modifier = Modifier.padding(padLarge)
                        ) {
                            CircularProgressIndicator(
                                color = navy,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = stringResource(R.string.msg_memproses_watermark),
                                fontSize = 13.sp,
                                color = textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    uiState.processedPhoto != null -> {
                        AsyncImage(
                            model = uiState.processedPhoto!!.file,
                            contentDescription = stringResource(R.string.title_unggah_dokumentasi),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(padSmall),
                            modifier = Modifier.padding(padLarge)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_pratinjau_kosong),
                                fontSize = 13.sp,
                                color = textSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }

        if (!uiState.photoError.isNullOrBlank()) {
            Text(text = uiState.photoError.orEmpty(), color = dangerText, fontSize = 12.sp)
        }

        if (!uiState.processError.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radiusMedium),
                colors = CardDefaults.cardColors(containerColor = dangerBg)
            ) {
                Text(
                    text = uiState.processError.orEmpty(),
                    color = dangerText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(padMedium)
                )
            }
        }

        // Info watermark, ukuran kompresi <= 1 MB, cache lokal, & status GPS (REQ-DOC-03..05)
        uiState.processedPhoto?.let { processed ->
            Surface(
                shape = RoundedCornerShape(radiusMedium),
                color = approvedBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = padMedium, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = approvedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(
                            R.string.info_watermark_sukses_format,
                            LocalFileManager.formatFileSizeKb(processed.sizeBytes)
                        ),
                        fontSize = 12.sp,
                        color = approvedText,
                        lineHeight = 17.sp
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(radiusMedium),
                color = infoBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = padMedium, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = navy,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (processed.latitude != null && processed.longitude != null) {
                            stringResource(R.string.info_gps_format, processed.gpsDisplayText)
                        } else {
                            stringResource(R.string.info_gps_fallback)
                        },
                        fontSize = 12.sp,
                        color = navy
                    )
                }
            }
        }

        // Toggle laporan insidental (REQ-DOC-02, UC-27)
        Surface(
            shape = RoundedCornerShape(radiusMedium),
            color = surfaceColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = padMedium, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(padSmall)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_toggle_insidental),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    Text(
                        text = stringResource(R.string.desc_toggle_insidental),
                        fontSize = 11.sp,
                        color = textSecondary,
                        lineHeight = 15.sp
                    )
                }
                Switch(
                    checked = uiState.isIncident,
                    onCheckedChange = { if (!busy) viewModel.onIncidentToggle(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = white,
                        checkedTrackColor = dangerText
                    )
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FormFieldLabel(text = stringResource(R.string.label_caption_doc))
            OutlinedTextField(
                value = uiState.caption,
                onValueChange = viewModel::onCaptionChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.hint_caption_doc), color = textSecondary) },
                minLines = 3,
                maxLines = 5,
                enabled = !busy,
                isError = uiState.captionError != null,
                supportingText = uiState.captionError?.let { err -> { Text(err) } },
                shape = RoundedCornerShape(radiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor,
                    focusedBorderColor = navy,
                    unfocusedBorderColor = borderColor
                )
            )
        }

        if (uiState.isUploading) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = orange,
                    trackColor = surfaceSoft
                )
                Text(
                    text = stringResource(R.string.msg_mengunggah_foto),
                    fontSize = 12.sp,
                    color = textSecondary
                )
            }
        }

        // Penanganan gagal unggah + retensi cache lokal + tombol Coba Lagi (REQ-DOC-06, NFR-SAF-01, UC-28)
        if (!uiState.uploadError.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radiusMedium),
                colors = CardDefaults.cardColors(containerColor = dangerBg)
            ) {
                Column(
                    modifier = Modifier.padding(padMedium),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = uiState.uploadError.orEmpty(),
                        color = dangerText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (uiState.processedPhoto != null) {
                        Text(
                            text = stringResource(R.string.info_cache_aman_gagal),
                            color = dangerText,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        if (!uiState.uploadError.isNullOrBlank() && uiState.processedPhoto != null) {
            Button(
                onClick = { viewModel.upload(onUploadSuccess) },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight),
                shape = RoundedCornerShape(radiusPill),
                colors = ButtonDefaults.buttonColors(
                    containerColor = navy,
                    contentColor = white
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(padSmall))
                Text(
                    text = stringResource(R.string.tombol_coba_lagi_unggah),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Button(
                onClick = { viewModel.upload(onUploadSuccess) },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight),
                shape = RoundedCornerShape(radiusPill),
                colors = ButtonDefaults.buttonColors(
                    containerColor = orange,
                    contentColor = white
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                if (uiState.isUploading) {
                    CircularProgressIndicator(
                        color = white,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = stringResource(R.string.tombol_unggah_dokumentasi),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(padLarge))
    }
}
