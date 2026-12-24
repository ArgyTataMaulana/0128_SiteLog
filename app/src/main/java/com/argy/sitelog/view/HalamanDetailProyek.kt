package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.argy.sitelog.modeldata.KonstantaTask
import com.argy.sitelog.modeldata.ProjectDetail
import com.argy.sitelog.modeldata.TaskItem
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.DetailProyekViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel

@Composable
fun HalamanDetailProyek(
    projectId: Int,
    isSupervisor: Boolean,
    refreshSignal: Boolean,
    onConsumeRefresh: () -> Unit,
    onEditProject: (Int) -> Unit,
    onProjectDeleted: (String) -> Unit,
    onAddTask: (Int) -> Unit,
    onOpenTask: (Int, Int) -> Unit,
    onShowMessage: (String) -> Unit,
    viewModel: DetailProyekViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteProjectDialog by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal) {
            viewModel.loadProject(projectId)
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
    val dangerText = colorResource(R.color.status_rejected_text)
    val dangerBg = colorResource(R.color.status_rejected_bg)
    val white = colorResource(R.color.white)
    val msgRekapCsv = stringResource(R.string.msg_rekap_csv_gate9)

    if (showDeleteProjectDialog) {
        DialogKonfirmasiHapus(
            title = stringResource(R.string.judul_dialog_hapus_proyek),
            message = stringResource(R.string.pesan_dialog_hapus_proyek),
            confirmText = stringResource(R.string.hapus),
            onConfirm = {
                showDeleteProjectDialog = false
                viewModel.deleteProject(
                    onSuccess = onProjectDeleted,
                    onError = onShowMessage
                )
            },
            onDismiss = { showDeleteProjectDialog = false }
        )
    }

    when {
        uiState.isLoading && uiState.project == null -> {
            TampilanMemuat()
        }

        uiState.errorMessage != null && uiState.project == null -> {
            TampilanError(
                pesan = uiState.errorMessage.orEmpty(),
                onCobaLagi = { viewModel.loadProject(projectId) }
            )
        }

        uiState.project != null -> {
            val project = uiState.project!!
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = padLarge),
                verticalArrangement = Arrangement.spacedBy(padMedium),
                contentPadding = PaddingValues(top = padSmall, bottom = 28.dp)
            ) {
                item {
                    KartuRingkasanProyek(
                        project = project,
                        isSupervisor = isSupervisor,
                        isDeletingProject = uiState.isDeletingProject,
                        radiusLarge = radiusLarge,
                        radiusPill = radiusPill,
                        onRekapCsv = { onShowMessage(msgRekapCsv) },
                        onEdit = { onEditProject(project.id) },
                        onDelete = { showDeleteProjectDialog = true }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
                        Text(
                            text = stringResource(R.string.label_daftar_wbs),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )

                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.hint_cari_task),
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

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(padSmall)
                        ) {
                            val allLabel = stringResource(R.string.semua)
                            val options: List<Pair<String, String?>> = listOf(allLabel to null) +
                                KonstantaTask.PILIHAN_KATEGORI_TASK.map { it to it }

                            options.forEach { (label, value) ->
                                val selected = uiState.selectedCategory == value
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.onCategorySelected(value) },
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
                    uiState.isTasksLoading -> {
                        item { TampilanMemuat() }
                    }

                    uiState.taskErrorMessage != null -> {
                        item {
                            TampilanError(
                                pesan = uiState.taskErrorMessage.orEmpty(),
                                onCobaLagi = { viewModel.loadFilteredTasks() }
                            )
                        }
                    }

                    uiState.tasks.isEmpty() -> {
                        val isFiltered = uiState.searchQuery.isNotBlank() || uiState.selectedCategory != null
                        item {
                            TampilanKosong(
                                judul = stringResource(
                                    if (isFiltered) R.string.kosong_cari_task_judul else R.string.kosong_task_judul
                                ),
                                deskripsi = stringResource(
                                    when {
                                        isFiltered -> R.string.kosong_cari_task_desc
                                        isSupervisor -> R.string.kosong_task_desc_sup
                                        else -> R.string.kosong_task_desc_crew
                                    }
                                )
                            )
                        }
                    }

                    else -> {
                        items(uiState.tasks, key = { it.id }) { task ->
                            KartuTaskWbs(
                                task = task,
                                projectLabel = null,
                                onClick = { onOpenTask(project.id, task.id) }
                            )
                        }
                    }
                }

                if (isSupervisor) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onAddTask(project.id) },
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
                                text = stringResource(R.string.tombol_tambah_task),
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

@Composable
private fun KartuRingkasanProyek(
    project: ProjectDetail,
    isSupervisor: Boolean,
    isDeletingProject: Boolean,
    radiusLarge: androidx.compose.ui.unit.Dp,
    radiusPill: androidx.compose.ui.unit.Dp,
    onRekapCsv: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val dangerText = colorResource(R.color.status_rejected_text)
    val dangerBg = colorResource(R.color.status_rejected_bg)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)

    val subtitleParts = buildList {
        if (!project.client.isNullOrBlank()) add(project.client)
        if (!project.location.isNullOrBlank()) add(project.location)
    }
    val progressFraction = (project.progressPercent / 100.0).toFloat().coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(padSmall)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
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
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                    }
                }
            }
            StatusBadge(status = project.status)
        }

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
                    .padding(padMedium + 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_ringkasan_proyek),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    if (isSupervisor) {
                        OutlinedButton(
                            onClick = onRekapCsv,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, borderColor),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Description,
                                contentDescription = null,
                                tint = navy,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = stringResource(R.string.tombol_rekap_csv),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = navy
                            )
                        }
                    }
                }

                Text(
                    text = DateFormatter.formatProgressPercent(project.progressPercent),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = navy
                )

                Text(
                    text = stringResource(
                        R.string.label_task_completed_format,
                        project.completedTasksCount,
                        project.totalTasksCount
                    ),
                    fontSize = 13.sp,
                    color = textSecondary
                )

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = navy,
                    trackColor = surfaceSoft,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${stringResource(R.string.label_jadwal_proyek)}: ${DateFormatter.formatDateDisplay(project.startDate)} s.d. ${DateFormatter.formatDateDisplay(project.targetEndDate)}",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }

                if (isSupervisor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(padSmall)
                    ) {
                        OutlinedButton(
                            onClick = onEdit,
                            enabled = !isDeletingProject,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(radiusPill),
                            border = BorderStroke(1.dp, borderColor)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = navy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.edit),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = navy
                            )
                        }

                        Button(
                            onClick = onDelete,
                            enabled = !isDeletingProject,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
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
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.hapus),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun KartuTaskWbs(
    task: TaskItem,
    projectLabel: String?,
    onClick: () -> Unit
) {
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val navy = colorResource(R.color.sitelog_navy)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)

    val picName = task.assigneeName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.label_pic_belum)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padMedium),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!projectLabel.isNullOrBlank()) {
                Text(
                    text = projectLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(padSmall)
            ) {
                Text(
                    text = task.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = task.status)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = surfaceSoft
                ) {
                    Text(
                        text = task.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = navy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = textSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.label_pic_format, picName),
                    fontSize = 12.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(
                            R.string.label_tenggat_format,
                            DateFormatter.formatDateDisplay(task.dueDate)
                        ),
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = null,
                        tint = textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_jumlah_foto_format, task.documentationCount),
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }
            }
        }
    }
}
