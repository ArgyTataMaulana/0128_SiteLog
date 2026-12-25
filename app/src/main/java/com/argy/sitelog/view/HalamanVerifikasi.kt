package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.DocumentationItem
import com.argy.sitelog.repositori.DefaultContainerApp
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.PenyediaViewModel
import com.argy.sitelog.viewmodel.VerifikasiUiState
import com.argy.sitelog.viewmodel.VerifikasiViewModel

@Composable
fun HalamanVerifikasi(
    refreshSignal: Boolean,
    onConsumeRefresh: () -> Unit,
    onOpenDetail: (Int, Int, Int) -> Unit,
    onReviewChanged: () -> Unit,
    onShowMessage: (String) -> Unit,
    viewModel: VerifikasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var docIdPendingReset by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal) {
            viewModel.loadQueue()
            onConsumeRefresh()
        }
    }

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)

    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val infoBg = colorResource(R.color.sitelog_info_bg)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val white = colorResource(R.color.white)

    val targetResetId = docIdPendingReset
    if (targetResetId != null) {
        DialogKonfirmasiHapus(
            title = stringResource(R.string.judul_dialog_reset_review),
            message = stringResource(R.string.pesan_dialog_reset_review),
            confirmText = stringResource(R.string.konfirmasi_reset_review),
            onConfirm = {
                docIdPendingReset = null
                viewModel.resetReview(
                    docId = targetResetId,
                    onSuccess = { msg ->
                        onReviewChanged()
                        onShowMessage(msg)
                    },
                    onError = onShowMessage
                )
            },
            onDismiss = { docIdPendingReset = null }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = padLarge),
        verticalArrangement = Arrangement.spacedBy(padMedium),
        contentPadding = PaddingValues(top = padSmall, bottom = 28.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.title_verifikasi),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = stringResource(R.string.sub_verifikasi_antrean),
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                }

                IconButton(onClick = { viewModel.loadQueue() }) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.muat_ulang),
                        tint = navy
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_cari_verifikasi),
                            color = textSecondary,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = textSecondary
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotBlank()) {
                            IconButton(onClick = viewModel::clearSearch) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.bersihkan_pencarian),
                                    tint = textSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(radiusMedium),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor,
                        focusedBorderColor = navy,
                        unfocusedBorderColor = borderColor
                    )
                )

                val filterTabs: List<Pair<String, String?>> = listOf(
                    stringResource(R.string.chip_pending_count, uiState.pendingCount) to VerifikasiUiState.STATUS_PENDING,
                    stringResource(R.string.chip_approved_count, uiState.approvedCount) to VerifikasiUiState.STATUS_APPROVED,
                    stringResource(R.string.chip_rejected_count, uiState.rejectedCount) to VerifikasiUiState.STATUS_REJECTED,
                    stringResource(R.string.chip_semua_count, uiState.totalCount) to null
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(padSmall)
                ) {
                    filterTabs.forEach { (label, value) ->
                        val selected = uiState.selectedStatus == value
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.onStatusSelected(value) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (selected) navy else borderColor),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = surfaceColor,
                                labelColor = textPrimary,
                                selectedContainerColor = navy,
                                selectedLabelColor = white
                            )
                        )
                    }
                }
            }
        }

        when {
            uiState.isLoading && uiState.items.isEmpty() -> {
                item { TampilanMemuat() }
            }

            uiState.errorMessage != null && uiState.items.isEmpty() -> {
                item {
                    TampilanError(
                        pesan = uiState.errorMessage.orEmpty(),
                        onCobaLagi = { viewModel.loadQueue() }
                    )
                }
            }

            uiState.items.isEmpty() -> {
                val isSearching = uiState.searchQuery.isNotBlank()
                item {
                    TampilanKosong(
                        judul = stringResource(
                            if (isSearching) R.string.kosong_verif_filter_judul else R.string.kosong_verif_pending_judul
                        ),
                        deskripsi = stringResource(
                            if (isSearching) R.string.kosong_verif_filter_desc else R.string.kosong_verif_pending_desc
                        )
                    )
                }
            }

            else -> {
                items(uiState.items, key = { it.id }) { doc ->
                    val selectedDecision = uiState.draftDecisions[doc.id]
                        ?: when (doc.reviewStatus) {
                            VerifikasiUiState.STATUS_APPROVED,
                            VerifikasiUiState.STATUS_REJECTED -> doc.reviewStatus
                            else -> VerifikasiUiState.STATUS_APPROVED
                        }
                    val draftNote = uiState.draftNotes[doc.id] ?: doc.reviewNote.orEmpty()
                    val noteError = uiState.noteErrors[doc.id]
                    val isBusy = uiState.submittingDocId != null || uiState.resettingDocId != null

                    KartuVerifikasiDokumentasi(
                        doc = doc,
                        selectedDecision = selectedDecision,
                        draftNote = draftNote,
                        noteError = noteError,
                        isSubmitting = uiState.submittingDocId == doc.id,
                        isResetting = uiState.resettingDocId == doc.id,
                        isAnyActionBusy = isBusy,
                        onOpenDetail = {
                            onOpenDetail(doc.projectId ?: -1, doc.taskId, doc.id)
                        },
                        onSelectDecision = { decision ->
                            viewModel.onSelectDecision(doc.id, decision)
                        },
                        onNoteChange = { note ->
                            viewModel.onNoteChange(doc.id, note)
                        },
                        onSubmitDecision = {
                            viewModel.submitReview(
                                docId = doc.id,
                                onSuccess = { msg ->
                                    onReviewChanged()
                                    onShowMessage(msg)
                                },
                                onError = onShowMessage
                            )
                        },
                        onRequestReset = {
                            docIdPendingReset = doc.id
                        }
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radiusMedium),
                colors = CardDefaults.cardColors(containerColor = infoBg)
            ) {
                Text(
                    text = stringResource(R.string.info_br3_br4_verifikasi),
                    fontSize = 12.sp,
                    color = textSecondary,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(padMedium)
                )
            }
        }
    }
}

@Composable
private fun KartuVerifikasiDokumentasi(
    doc: DocumentationItem,
    selectedDecision: String,
    draftNote: String,
    noteError: String?,
    isSubmitting: Boolean,
    isResetting: Boolean,
    isAnyActionBusy: Boolean,
    onOpenDetail: () -> Unit,
    onSelectDecision: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmitDecision: () -> Unit,
    onRequestReset: () -> Unit
) {
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusLarge = dimensionResource(R.dimen.radius_large)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)
    val radiusPill = dimensionResource(R.dimen.radius_pill)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val rejectedBg = colorResource(R.color.status_rejected_bg)
    val rejectedText = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    val isRejectSelected = selectedDecision == VerifikasiUiState.STATUS_REJECTED
    val isAlreadyReviewed = !doc.reviewStatus.equals(VerifikasiUiState.STATUS_PENDING, ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(radiusLarge),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(padMedium),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(radiusMedium))
                    .background(surfaceSoft)
                    .clickable(onClick = onOpenDetail)
            ) {
                AsyncImage(
                    model = doc.resolveFullPhotoUrl(DefaultContainerApp.BASE_URL),
                    contentDescription = doc.caption ?: doc.taskTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(status = doc.reviewStatus)
                    if (doc.isIncident) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(rejectedBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.badge_insidental),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = rejectedText
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(50),
                    color = surfaceColor.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = navy,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.tombol_lihat_detail_foto),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = navy
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = doc.taskTitle.orEmpty().ifBlank { "Task #${doc.taskId}" },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val projectAndCat = listOfNotNull(
                    doc.projectName?.takeIf { it.isNotBlank() },
                    doc.taskCategory?.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                if (projectAndCat.isNotBlank()) {
                    Text(
                        text = projectAndCat,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = navy
                    )
                }

                val picAndTime = listOf(
                    stringResource(R.string.label_pic_format, doc.uploadedByName.orEmpty().ifBlank { "-" }),
                    DateFormatter.formatDateTimeDisplay(doc.capturedAt)
                ).joinToString(" · ")
                Text(
                    text = picAndTime,
                    fontSize = 12.sp,
                    color = textSecondary
                )

                if (!doc.caption.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.label_caption_prefix_format, doc.caption),
                        fontSize = 13.sp,
                        color = textPrimary,
                        lineHeight = 19.sp
                    )
                }
            }

            if (isAlreadyReviewed && (!doc.reviewedByName.isNullOrBlank() || !doc.reviewNote.isNullOrBlank())) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(radiusMedium),
                    color = surfaceSoft
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!doc.reviewedByName.isNullOrBlank()) {
                            Text(
                                text = stringResource(
                                    R.string.label_ditinjau_oleh_format,
                                    doc.reviewedByName,
                                    DateFormatter.formatDateTimeDisplay(doc.reviewedAt)
                                ),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = textSecondary
                            )
                        }
                        if (!doc.reviewNote.isNullOrBlank()) {
                            Text(
                                text = stringResource(R.string.label_catatan_terakhir_format, doc.reviewNote),
                                fontSize = 12.sp,
                                color = textPrimary
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = borderColor)

            Text(
                text = stringResource(R.string.label_keputusan_supervisor),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textSecondary,
                letterSpacing = 0.6.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(padSmall)
            ) {
                val approveSelected = selectedDecision == VerifikasiUiState.STATUS_APPROVED
                FilterChip(
                    selected = approveSelected,
                    onClick = { onSelectDecision(VerifikasiUiState.STATUS_APPROVED) },
                    enabled = !isAnyActionBusy,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tombol_approve),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (approveSelected) navy else borderColor),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = surfaceColor,
                        labelColor = textPrimary,
                        iconColor = textSecondary,
                        selectedContainerColor = navy,
                        selectedLabelColor = white,
                        selectedLeadingIconColor = white
                    )
                )

                FilterChip(
                    selected = isRejectSelected,
                    onClick = { onSelectDecision(VerifikasiUiState.STATUS_REJECTED) },
                    enabled = !isAnyActionBusy,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tombol_reject),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (isRejectSelected) rejectedText else borderColor),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = surfaceColor,
                        labelColor = textPrimary,
                        iconColor = textSecondary,
                        selectedContainerColor = rejectedText,
                        selectedLabelColor = white,
                        selectedLeadingIconColor = white
                    )
                )
            }

            OutlinedTextField(
                value = draftNote,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isAnyActionBusy,
                label = {
                    Text(
                        text = stringResource(
                            if (isRejectSelected) R.string.label_catatan_wajib else R.string.label_catatan_opsional
                        ),
                        fontSize = 12.sp
                    )
                },
                placeholder = {
                    Text(
                        text = stringResource(
                            if (isRejectSelected) R.string.hint_catatan_reject else R.string.hint_catatan_approve
                        ),
                        color = textSecondary,
                        fontSize = 13.sp
                    )
                },
                isError = noteError != null,
                supportingText = noteError?.let { err -> { Text(err) } },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(radiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor,
                    focusedBorderColor = if (isRejectSelected) rejectedText else navy,
                    unfocusedBorderColor = borderColor
                )
            )

            Button(
                onClick = onSubmitDecision,
                enabled = !isAnyActionBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight),
                shape = RoundedCornerShape(radiusPill),
                colors = ButtonDefaults.buttonColors(
                    containerColor = navy,
                    contentColor = white
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = white,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = stringResource(
                            if (isAlreadyReviewed) R.string.tombol_simpan_perubahan_review else R.string.tombol_kirim_keputusan
                        ),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (isAlreadyReviewed) {
                OutlinedButton(
                    onClick = onRequestReset,
                    enabled = !isAnyActionBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonHeight),
                    shape = RoundedCornerShape(radiusPill),
                    border = BorderStroke(1.dp, rejectedText.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = rejectedBg,
                        contentColor = rejectedText
                    )
                ) {
                    if (isResetting) {
                        CircularProgressIndicator(
                            color = rejectedText,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.tombol_reset_review),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
