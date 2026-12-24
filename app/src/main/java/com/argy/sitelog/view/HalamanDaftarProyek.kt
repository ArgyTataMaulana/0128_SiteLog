package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.ProjectItem
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.DaftarProyekViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel

@Composable
fun HalamanDaftarProyek(
    isSupervisor: Boolean,
    userName: String,
    refreshSignal: Boolean,
    onConsumeRefresh: () -> Unit,
    onOpenProject: (Int) -> Unit,
    onAddProject: () -> Unit,
    viewModel: DaftarProyekViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(refreshSignal) {
        if (refreshSignal) {
            viewModel.loadProjects()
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
    val white = colorResource(R.color.white)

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
                    text = stringResource(
                        if (isSupervisor) R.string.title_daftar_proyek else R.string.title_proyek_ditugaskan
                    ),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    text = "Halo, $userName",
                    fontSize = 13.sp,
                    color = textSecondary
                )
            }

            Surface(
                shape = CircleShape,
                color = surfaceSoft,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = { viewModel.loadProjects() }) {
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
                    text = stringResource(R.string.hint_cari_proyek),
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

        Spacer(modifier = Modifier.height(padMedium))

        when {
            uiState.isLoading -> {
                TampilanMemuat()
            }

            uiState.errorMessage != null -> {
                TampilanError(
                    pesan = uiState.errorMessage.orEmpty(),
                    onCobaLagi = { viewModel.loadProjects() }
                )
            }

            uiState.projects.isEmpty() -> {
                val isSearching = uiState.searchQuery.isNotBlank()
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TampilanKosong(
                        judul = stringResource(
                            if (isSearching) R.string.kosong_cari_proyek_judul else R.string.kosong_proyek_judul
                        ),
                        deskripsi = stringResource(
                            when {
                                isSearching -> R.string.kosong_cari_proyek_desc
                                isSupervisor -> R.string.kosong_proyek_desc_sup
                                else -> R.string.kosong_proyek_desc_crew
                            }
                        )
                    )
                    if (isSupervisor && !isSearching) {
                        Spacer(modifier = Modifier.height(padSmall))
                        Button(
                            onClick = onAddProject,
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
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(padSmall))
                            Text(
                                text = stringResource(R.string.tombol_tambah_proyek),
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
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (!isSupervisor) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(radiusMedium),
                                color = infoBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.info_akses_proyek_crew),
                                    fontSize = 12.sp,
                                    color = navy,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(horizontal = padMedium, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    items(uiState.projects, key = { it.id }) { project ->
                        KartuProyek(
                            project = project,
                            radiusLarge = radiusLarge,
                            radiusPill = radiusPill,
                            onOpen = { onOpenProject(project.id) }
                        )
                    }

                    if (isSupervisor) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onAddProject,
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
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(padSmall))
                                Text(
                                    text = stringResource(R.string.tombol_tambah_proyek),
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
private fun KartuProyek(
    project: ProjectItem,
    radiusLarge: androidx.compose.ui.unit.Dp,
    radiusPill: androidx.compose.ui.unit.Dp,
    onOpen: () -> Unit
) {
    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)

    val subtitleParts = buildList {
        if (!project.client.isNullOrBlank()) add(project.client)
        if (!project.location.isNullOrBlank()) add(project.location)
    }
    val progressFraction = (project.progressPercent / 100.0).toFloat().coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radiusLarge))
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(radiusLarge),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padMedium + 2.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(padSmall)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitleParts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = subtitleParts.joinToString(" · "),
                                fontSize = 12.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                StatusBadge(status = project.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.label_progress_fisik_format,
                        project.completedTasksCount,
                        project.totalTasksCount
                    ),
                    fontSize = 12.sp,
                    color = textSecondary
                )
                Text(
                    text = DateFormatter.formatProgressPercent(project.progressPercent),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = navy
                )
            }

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = navy,
                trackColor = surfaceSoft,
                strokeCap = StrokeCap.Round
            )

            OutlinedButton(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(radiusPill),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = stringResource(R.string.tombol_buka_proyek),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = navy
                )
            }
        }
    }
}
