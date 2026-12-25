package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.argy.sitelog.R
import com.argy.sitelog.repositori.DefaultContainerApp
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.DetailDokumentasiViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel
import java.util.Locale

@Composable
fun HalamanDetailDokumentasi(
    taskId: Int,
    docId: Int,
    currentUserId: Int,
    isSupervisor: Boolean,
    onCaptionUpdated: (String) -> Unit,
    onDocDeleted: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    viewModel: DetailDokumentasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(taskId, docId) {
        viewModel.loadDetail(taskId, docId)
    }

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)
    val radiusLarge = dimensionResource(R.dimen.radius_large)
    val radiusPill = dimensionResource(R.dimen.radius_pill)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val infoBg = colorResource(R.color.sitelog_info_bg)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val approvedBg = colorResource(R.color.status_approved_bg)
    val approvedText = colorResource(R.color.status_approved_text)
    val dangerBg = colorResource(R.color.status_rejected_bg)
    val dangerText = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    val doc = uiState.doc

    if (showDeleteDialog && doc != null) {
        DialogKonfirmasiHapus(
            title = stringResource(R.string.judul_dialog_hapus_doc),
            message = stringResource(R.string.pesan_dialog_hapus_doc),
            confirmText = stringResource(R.string.hapus),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteDoc(
                    context = context,
                    onDeleted = onDocDeleted,
                    onError = onShowMessage
                )
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showEditDialog && doc != null) {
        var editedCaption by remember(doc.id, doc.caption) { mutableStateOf(doc.caption.orEmpty()) }
        var editedIncident by remember(doc.id, doc.isIncident) { mutableStateOf(doc.isIncident) }
        var captionErr by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!uiState.isSubmittingAction) showEditDialog = false },
            shape = RoundedCornerShape(radiusLarge),
            containerColor = surfaceColor,
            properties = DialogProperties(decorFitsSystemWindows = false),
            title = {
                Text(
                    text = stringResource(R.string.judul_dialog_edit_caption),
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
                    OutlinedTextField(
                        value = editedCaption,
                        onValueChange = {
                            editedCaption = it
                            captionErr = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.hint_caption_doc), color = textSecondary) },
                        minLines = 3,
                        maxLines = 5,
                        isError = captionErr != null,
                        supportingText = captionErr?.let { err -> { Text(err) } },
                        shape = RoundedCornerShape(radiusMedium),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = surfaceColor,
                            unfocusedContainerColor = surfaceColor,
                            focusedBorderColor = navy,
                            unfocusedBorderColor = borderColor
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.badge_insidental),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary
                        )
                        Switch(
                            checked = editedIncident,
                            onCheckedChange = { editedIncident = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = white,
                                checkedTrackColor = dangerText
                            )
                        )
                    }

                    if (doc.reviewStatus.equals("Rejected", ignoreCase = true)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = infoBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.info_edit_rejected_reset),
                                fontSize = 11.sp,
                                color = navy,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedCaption.trim().isEmpty()) {
                            captionErr = "Caption / keterangan lapangan wajib diisi"
                            return@Button
                        }
                        viewModel.updateCaption(editedCaption, editedIncident) { msg, ok ->
                            if (ok) {
                                showEditDialog = false
                                onCaptionUpdated(msg)
                            } else {
                                captionErr = msg
                            }
                        }
                    },
                    enabled = !uiState.isSubmittingAction,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = navy,
                        contentColor = white
                    )
                ) {
                    Text(stringResource(R.string.tombol_simpan_caption))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditDialog = false },
                    enabled = !uiState.isSubmittingAction
                ) {
                    Text(stringResource(R.string.batal), color = textSecondary)
                }
            }
        )
    }

    when {
        uiState.isLoading && doc == null -> {
            TampilanMemuat()
        }

        uiState.errorMessage != null && doc == null -> {
            TampilanError(
                pesan = uiState.errorMessage.orEmpty(),
                onCobaLagi = { viewModel.loadDetail(taskId, docId) }
            )
        }

        doc != null -> {
            val isCrewOwner = !isSupervisor && doc.uploadedBy == currentUserId
            val isApproved = doc.reviewStatus.equals("Approved", ignoreCase = true)
            val isRejected = doc.reviewStatus.equals("Rejected", ignoreCase = true)
            val photoUrl = doc.resolveFullPhotoUrl(DefaultContainerApp.BASE_URL)
            val gpsDisplay = if (doc.latitude != null && doc.longitude != null) {
                String.format(Locale.US, "%.5f, %.5f", doc.latitude, doc.longitude)
            } else {
                stringResource(R.string.label_lokasi_tidak_tersedia)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = padLarge, vertical = padSmall),
                verticalArrangement = Arrangement.spacedBy(padMedium)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.title_detail_dokumentasi),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    if (!doc.taskTitle.isNullOrBlank()) {
                        Text(
                            text = doc.taskTitle,
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                    }
                }

                // Foto ber-watermark ukuran penuh
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(radiusLarge),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                            .background(surfaceSoft)
                    ) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = doc.caption ?: stringResource(R.string.title_detail_dokumentasi),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Kartu metadata & caption
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(radiusLarge),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(padLarge),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(status = doc.reviewStatus)
                            if (doc.isIncident) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = dangerBg
                                ) {
                                    Text(
                                        text = stringResource(R.string.badge_insidental),
                                        color = dangerText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = doc.caption?.takeIf { it.isNotBlank() } ?: "-",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            lineHeight = 22.sp
                        )

                        HorizontalDivider(color = borderColor)

                        if (!doc.projectName.isNullOrBlank()) {
                            Text(
                                text = "${stringResource(R.string.label_proyek_induk)}: ${doc.projectName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = navy
                            )
                        }

                        Text(
                            text = stringResource(
                                R.string.label_pengunggah_format,
                                doc.uploadedByName ?: "-"
                            ),
                            fontSize = 13.sp,
                            color = textSecondary
                        )

                        Text(
                            text = stringResource(
                                R.string.label_waktu_ambil_format,
                                DateFormatter.formatDateTimeDisplay(doc.capturedAt)
                            ),
                            fontSize = 13.sp,
                            color = textSecondary
                        )

                        Text(
                            text = stringResource(R.string.label_lokasi_format, gpsDisplay),
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                    }
                }

                // Catatan evaluasi Supervisor (read-only bagi Crew sesuai REQ-APR-04)
                if (!doc.reviewNote.isNullOrBlank()) {
                    val noteBg = if (isRejected) dangerBg else approvedBg
                    val noteTint = if (isRejected) dangerText else approvedText
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radiusMedium),
                        colors = CardDefaults.cardColors(containerColor = noteBg)
                    ) {
                        Column(
                            modifier = Modifier.padding(padMedium),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.label_catatan_supervisor),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = noteTint
                            )
                            Text(
                                text = doc.reviewNote,
                                fontSize = 13.sp,
                                color = noteTint,
                                lineHeight = 19.sp
                            )
                            if (!doc.reviewedByName.isNullOrBlank()) {
                                Text(
                                    text = stringResource(
                                        R.string.label_ditinjau_oleh_format,
                                        doc.reviewedByName,
                                        DateFormatter.formatDateTimeDisplay(doc.reviewedAt)
                                    ),
                                    fontSize = 11.sp,
                                    color = noteTint.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Aksi Crew pemilik jika status belum Approved (REQ-DOC-08, REQ-DOC-09, REQ-APR-09)
                if (isCrewOwner) {
                    if (!isApproved) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(padSmall)
                        ) {
                            OutlinedButton(
                                onClick = { showEditDialog = true },
                                enabled = !uiState.isSubmittingAction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(buttonHeight),
                                shape = RoundedCornerShape(radiusPill),
                                border = BorderStroke(1.dp, borderColor)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = navy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = stringResource(R.string.tombol_edit_caption),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = navy
                                )
                            }

                            Button(
                                onClick = { showDeleteDialog = true },
                                enabled = !uiState.isSubmittingAction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(buttonHeight),
                                shape = RoundedCornerShape(radiusPill),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = dangerBg,
                                    contentColor = dangerText
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = stringResource(R.string.tombol_hapus_foto),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(radiusMedium),
                        color = infoBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.info_foto_approved_terkunci),
                            fontSize = 12.sp,
                            color = navy,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(padMedium)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(padLarge))
            }
        }
    }
}
