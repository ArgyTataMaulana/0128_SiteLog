package com.argy.sitelog.view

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.KonstantaTask
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.DetailTaskViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel

@Composable
fun HalamanDetailTask(
    projectId: Int,
    taskId: Int,
    currentUserId: Int,
    isSupervisor: Boolean,
    refreshSignal: Boolean,
    onConsumeRefresh: () -> Unit,
    onEditTask: (Int, Int) -> Unit,
    onTaskDeleted: (String) -> Unit,
    onStatusUpdated: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    viewModel: DetailTaskViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showStatusMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(projectId, taskId) {
        viewModel.loadTask(projectId, taskId)
    }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal) {
            viewModel.loadTask(projectId, taskId)
            onConsumeRefresh()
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
    val infoBg = colorResource(R.color.sitelog_info_bg)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val dangerBg = colorResource(R.color.status_rejected_bg)
    val dangerText = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    val msgGaleriGate8 = stringResource(R.string.msg_galeri_doc_gate8)
    val msgFotoGate8 = stringResource(R.string.msg_ambil_foto_gate8)

    if (showDeleteDialog) {
        DialogKonfirmasiHapus(
            title = stringResource(R.string.judul_dialog_hapus_task),
            message = stringResource(R.string.pesan_dialog_hapus_task),
            confirmText = stringResource(R.string.hapus),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteTask(
                    onDeleted = onTaskDeleted,
                    onError = onShowMessage
                )
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    when {
        uiState.isLoading && uiState.task == null -> {
            TampilanMemuat()
        }

        uiState.errorMessage != null && uiState.task == null -> {
            TampilanError(
                pesan = uiState.errorMessage.orEmpty(),
                onCobaLagi = { viewModel.loadTask(projectId, taskId) }
            )
        }

        uiState.task != null -> {
            val task = uiState.task!!
            val isAssignedCrew = !isSupervisor && task.assigneeId == currentUserId
            val picName = task.assigneeName?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.label_pic_belum)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = padLarge, vertical = padSmall),
                verticalArrangement = Arrangement.spacedBy(padMedium)
            ) {
                Text(
                    text = stringResource(R.string.title_detail_task),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )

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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(padSmall)
                        ) {
                            StatusBadge(status = task.status)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = surfaceSoft
                            ) {
                                Text(
                                    text = task.category,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = navy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = task.title,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )

                        Text(
                            text = "${stringResource(R.string.label_proyek_induk)}: ${uiState.projectName}",
                            fontSize = 13.sp,
                            color = textSecondary
                        )

                        HorizontalDivider(color = borderColor)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.label_instruksi_task),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textSecondary
                            )
                            Text(
                                text = task.description?.takeIf { it.isNotBlank() }
                                    ?: stringResource(R.string.label_tidak_ada_deskripsi),
                                fontSize = 14.sp,
                                color = textPrimary,
                                lineHeight = 20.sp
                            )
                        }

                        HorizontalDivider(color = borderColor)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.label_tenggat_format, DateFormatter.formatDateDisplay(task.dueDate)),
                                fontSize = 13.sp,
                                color = textSecondary
                            )
                            Text(
                                text = stringResource(R.string.label_jumlah_foto_format, task.documentationCount),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = navy
                            )
                        }

                        Text(
                            text = stringResource(R.string.label_pic_format, picName),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary
                        )
                    }
                }

                if (isAssignedCrew) {
                    Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
                        FormFieldLabel(text = stringResource(R.string.label_perbarui_status_task))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = uiState.selectedStatus,
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !uiState.isCompletedLocked && !uiState.isSavingStatus) {
                                        showStatusMenu = true
                                    },
                                trailingIcon = if (!uiState.isCompletedLocked) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = navy
                                        )
                                    }
                                } else {
                                    null
                                },
                                shape = RoundedCornerShape(radiusMedium),
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = if (uiState.isCompletedLocked) textSecondary else textPrimary,
                                    disabledContainerColor = if (uiState.isCompletedLocked) surfaceSoft else surfaceColor,
                                    disabledBorderColor = borderColor,
                                    disabledTrailingIconColor = navy
                                )
                            )

                            if (!uiState.isCompletedLocked) {
                                DropdownMenu(
                                    expanded = showStatusMenu,
                                    onDismissRequest = { showStatusMenu = false },
                                    modifier = Modifier.background(surfaceColor)
                                ) {
                                    KonstantaTask.PILIHAN_STATUS_MANUAL.forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = option,
                                                    color = textPrimary,
                                                    fontWeight = if (option == uiState.selectedStatus) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                viewModel.onStatusSelected(option)
                                                showStatusMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(radiusMedium),
                            color = infoBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(
                                    if (uiState.isCompletedLocked) R.string.info_br3_task_locked else R.string.info_status_crew
                                ),
                                fontSize = 12.sp,
                                color = navy,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(padMedium)
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.saveCrewStatus(
                                    onSuccess = onStatusUpdated,
                                    onError = onShowMessage
                                )
                            },
                            enabled = !uiState.isCompletedLocked &&
                                !uiState.isSavingStatus &&
                                uiState.selectedStatus != task.status,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(buttonHeight),
                            shape = RoundedCornerShape(radiusPill),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = navy,
                                contentColor = white
                            )
                        ) {
                            if (uiState.isSavingStatus) {
                                CircularProgressIndicator(
                                    color = white,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.tombol_simpan_status),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Galeri dokumentasi dapat dibuka oleh Supervisor dan Crew
                OutlinedButton(
                    onClick = { onShowMessage(msgGaleriGate8) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonHeight),
                    shape = RoundedCornerShape(radiusPill),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = navy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(padSmall))
                    Text(
                        text = stringResource(R.string.tombol_buka_galeri_doc),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = navy
                    )
                }

                // Ambil foto bukti khusus Crew PIC (Matriks fitur 3.5)
                if (isAssignedCrew) {
                    Button(
                        onClick = { onShowMessage(msgFotoGate8) },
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
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(padSmall))
                        Text(
                            text = stringResource(R.string.tombol_ambil_foto_bukti),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Edit & Hapus Task khusus Supervisor (REQ-WBS-04, REQ-WBS-06)
                if (isSupervisor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(padSmall)
                    ) {
                        Button(
                            onClick = { onEditTask(projectId, task.id) },
                            enabled = !uiState.isDeleting,
                            modifier = Modifier
                                .weight(1f)
                                .height(buttonHeight),
                            shape = RoundedCornerShape(radiusPill),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = navy,
                                contentColor = white
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.tombol_edit_task),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = { showDeleteDialog = true },
                            enabled = !uiState.isDeleting,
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
                                text = stringResource(R.string.tombol_hapus_task),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(padLarge))
            }
        }
    }
}
