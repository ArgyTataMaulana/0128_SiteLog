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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.argy.sitelog.viewmodel.GaleriDokumentasiUiState
import com.argy.sitelog.viewmodel.GaleriDokumentasiViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel

@Composable
fun HalamanGaleriDokumentasi(
    projectId: Int,
    taskId: Int,
    isSupervisor: Boolean,
    refreshSignal: Boolean,
    onConsumeRefresh: () -> Unit,
    onOpenDetail: (Int, Int, Int) -> Unit,
    onUploadNew: ((Int, Int) -> Unit)? = null,
    viewModel: GaleriDokumentasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(projectId, taskId) {
        viewModel.initGallery(projectId, taskId)
    }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal) {
            viewModel.loadDocs(projectId = projectId, taskId = taskId)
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
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val white = colorResource(R.color.white)

    val isSingleTask = taskId > 0
    val headerSubtitle = when {
        isSingleTask && uiState.taskTitle.isNotBlank() -> uiState.taskTitle
        isSingleTask -> stringResource(R.string.sub_dokumentasi)
        else -> stringResource(R.string.sub_dokumentasi)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = padLarge)
    ) {
        Spacer(modifier = Modifier.height(padSmall))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.title_dokumentasi),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    text = headerSubtitle,
                    fontSize = 13.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = surfaceSoft,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = { viewModel.loadDocs() }) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.muat_ulang),
                        tint = navy,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(padMedium))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = stringResource(R.string.hint_cari_dokumentasi),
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

        Spacer(modifier = Modifier.height(padSmall))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(padSmall)
        ) {
            val filters = listOf(
                stringResource(R.string.semua) to GaleriDokumentasiUiState.FILTER_ALL,
                "Pending" to GaleriDokumentasiUiState.FILTER_PENDING,
                "Approved" to GaleriDokumentasiUiState.FILTER_APPROVED,
                "Rejected" to GaleriDokumentasiUiState.FILTER_REJECTED,
                stringResource(R.string.filter_insidental) to GaleriDokumentasiUiState.FILTER_INCIDENT
            )
            filters.forEach { (label, key) ->
                val selected = uiState.selectedFilter == key
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.onFilterSelected(key) },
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

        Spacer(modifier = Modifier.height(padSmall))

        when {
            uiState.isLoading -> {
                TampilanMemuat()
            }

            uiState.errorMessage != null -> {
                TampilanError(
                    pesan = uiState.errorMessage.orEmpty(),
                    onCobaLagi = { viewModel.loadDocs() }
                )
            }

            uiState.docs.isEmpty() -> {
                val isFiltered = uiState.searchQuery.isNotBlank() ||
                    uiState.selectedFilter != GaleriDokumentasiUiState.FILTER_ALL
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TampilanKosong(
                        judul = stringResource(
                            if (isFiltered) R.string.kosong_cari_doc_judul else R.string.kosong_doc_judul
                        ),
                        deskripsi = stringResource(
                            when {
                                isFiltered -> R.string.kosong_cari_doc_desc
                                isSupervisor -> R.string.kosong_doc_desc_sup
                                else -> R.string.kosong_doc_desc_crew
                            }
                        )
                    )
                    if (!isSupervisor && isSingleTask && onUploadNew != null) {
                        Spacer(modifier = Modifier.height(padSmall))
                        Button(
                            onClick = { onUploadNew(projectId, taskId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(buttonHeight),
                            shape = RoundedCornerShape(radiusPill),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = orange,
                                contentColor = white
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(padSmall))
                            Text(
                                text = stringResource(R.string.tombol_ambil_foto_baru),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(padMedium),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
                ) {
                    items(uiState.docs, key = { it.id }) { doc ->
                        KartuDokumentasi(
                            doc = doc,
                            showTaskHeader = !isSingleTask,
                            radiusLarge = radiusLarge,
                            onClick = {
                                val targetProjId = doc.projectId ?: projectId
                                onOpenDetail(targetProjId, doc.taskId, doc.id)
                            }
                        )
                    }

                    if (!isSupervisor && isSingleTask && onUploadNew != null) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { onUploadNew(projectId, taskId) },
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
                                    text = stringResource(R.string.tombol_ambil_foto_baru),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuDokumentasi(
    doc: DocumentationItem,
    showTaskHeader: Boolean,
    radiusLarge: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val navy = colorResource(R.color.sitelog_navy)
    val dangerBg = colorResource(R.color.status_rejected_bg)
    val dangerText = colorResource(R.color.status_rejected_text)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)

    val photoUrl = doc.resolveFullPhotoUrl(DefaultContainerApp.BASE_URL)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radiusLarge))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(radiusLarge),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padMedium),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(surfaceSoft)
            ) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = doc.caption ?: stringResource(R.string.title_dokumentasi),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (showTaskHeader && !doc.taskTitle.isNullOrBlank()) {
                Text(
                    text = listOfNotNull(doc.projectName, doc.taskTitle).joinToString(" · "),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = doc.caption?.takeIf { it.isNotBlank() } ?: "-",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = DateFormatter.formatDateTimeDisplay(doc.capturedAt),
                        fontSize = 11.sp,
                        color = textSecondary
                    )
                }
            }
        }
    }
}
