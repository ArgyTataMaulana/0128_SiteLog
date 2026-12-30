package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.CrewMemberItem
import com.argy.sitelog.modeldata.KonstantaTask
import com.argy.sitelog.modeldata.ProjectTaskOption
import com.argy.sitelog.viewmodel.PenyediaViewModel
import com.argy.sitelog.viewmodel.TimCrewViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanTimCrew(
    onShowMessage: (String) -> Unit,
    onAssignmentChanged: () -> Unit,
    viewModel: TimCrewViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedCrewId by remember { mutableStateOf<Int?>(null) }
    var taskToUnassign by remember { mutableStateOf<ProjectTaskOption?>(null) }

    val selectedCrew = uiState.crews.firstOrNull { it.id == selectedCrewId }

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
    val dangerBg = colorResource(R.color.status_rejected_bg)
    val dangerText = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    if (taskToUnassign != null) {
        val target = taskToUnassign!!
        DialogKonfirmasiHapus(
            title = stringResource(R.string.judul_dialog_copot_pic),
            message = "${stringResource(R.string.pesan_dialog_copot_pic)}\n\nTask: ${target.task.title}",
            confirmText = stringResource(R.string.tombol_copot_pic),
            onConfirm = {
                taskToUnassign = null
                viewModel.unassignPic(target.task.id) { msg, ok ->
                    onShowMessage(msg)
                    if (ok) onAssignmentChanged()
                }
            },
            onDismiss = { taskToUnassign = null }
        )
    }

    if (selectedCrew != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var chosenSpec by remember(selectedCrew.id, selectedCrew.specialization) {
            mutableStateOf(selectedCrew.specialization)
        }
        var selectedTaskId by remember(selectedCrew.id) { mutableStateOf<Int?>(null) }
        var showTaskDropdown by remember { mutableStateOf(false) }

        val assignedTasks = uiState.allTasks.filter { it.task.assigneeId == selectedCrew.id }
        val assignableTasks = uiState.allTasks
            .filter { it.task.assigneeId != selectedCrew.id }
            .sortedBy { it.task.assigneeId != null }
        val selectedTaskOption = assignableTasks.firstOrNull { it.task.id == selectedTaskId }

        LaunchedEffect(selectedCrew.id) {
            viewModel.loadTasks()
        }

        ModalBottomSheet(
            onDismissRequest = { selectedCrewId = null },
            sheetState = sheetState,
            containerColor = surfaceColor,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = padLarge, vertical = padSmall),
                verticalArrangement = Arrangement.spacedBy(padMedium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = surfaceSoft,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = navy,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedCrew.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = selectedCrew.email,
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                    StatusBadge(status = stringResource(R.string.label_badge_crew))
                }

                HorizontalDivider(color = borderColor)

                // Bagian 1: Ubah Spesialisasi Crew (REQ-ASG-05)
                Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
                    FormFieldLabel(text = stringResource(R.string.label_ubah_spesialisasi_section))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(padSmall),
                        verticalArrangement = Arrangement.spacedBy(padSmall)
                    ) {
                        KonstantaTask.PILIHAN_KATEGORI_TASK.forEach { spec ->
                            val selected = chosenSpec == spec
                            FilterChip(
                                selected = selected,
                                onClick = { if (!uiState.isSubmittingAction) chosenSpec = spec },
                                label = {
                                    Text(
                                        text = spec,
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

                    Button(
                        onClick = {
                            viewModel.updateSpecialization(selectedCrew.id, chosenSpec) { msg, ok ->
                                onShowMessage(msg)
                                if (ok) onAssignmentChanged()
                            }
                        },
                        enabled = !uiState.isSubmittingAction && chosenSpec != selectedCrew.specialization,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(radiusPill),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = navy,
                            contentColor = white
                        )
                    ) {
                        if (uiState.isSubmittingAction) {
                            CircularProgressIndicator(
                                color = white,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.tombol_simpan_spesialisasi),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                HorizontalDivider(color = borderColor)

                // Bagian 2: Daftar Task Dipegang Crew Ini + Copot PIC (REQ-ASG-06)
                Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
                    FormFieldLabel(text = stringResource(R.string.label_task_dipegang_section))

                    if (uiState.isLoadingTasks && assignedTasks.isEmpty()) {
                        TampilanMemuat()
                    } else if (assignedTasks.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(radiusMedium),
                            color = surfaceSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.kosong_task_dipegang),
                                fontSize = 12.sp,
                                color = textSecondary,
                                modifier = Modifier.padding(padMedium)
                            )
                        }
                    } else {
                        assignedTasks.forEach { option ->
                            Surface(
                                shape = RoundedCornerShape(radiusMedium),
                                color = surfaceColor,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(padSmall)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.projectName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = navy,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = option.task.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusBadge(status = option.task.status)
                                    }

                                    Button(
                                        onClick = { taskToUnassign = option },
                                        enabled = !uiState.isSubmittingAction,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = dangerBg,
                                            contentColor = dangerText
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PersonRemove,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text(
                                            text = stringResource(R.string.tombol_copot_pic),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = borderColor)

                // Bagian 3: Tetapkan / Ganti PIC pada Task Lain (REQ-ASG-01, REQ-ASG-04)
                Column(verticalArrangement = Arrangement.spacedBy(padSmall)) {
                    FormFieldLabel(text = stringResource(R.string.label_tetapkan_pic_section))

                    if (assignableTasks.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(radiusMedium),
                            color = surfaceSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.kosong_task_tersedia_pic),
                                fontSize = 12.sp,
                                color = textSecondary,
                                modifier = Modifier.padding(padMedium)
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedTaskOption?.let {
                                    "${it.projectName} - ${it.task.title}"
                                } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.hint_pilih_task_pic),
                                        color = textSecondary,
                                        fontSize = 13.sp
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !uiState.isSubmittingAction) {
                                        showTaskDropdown = true
                                    },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = navy
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(radiusMedium),
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = textPrimary,
                                    disabledPlaceholderColor = textSecondary,
                                    disabledContainerColor = surfaceColor,
                                    disabledBorderColor = borderColor,
                                    disabledTrailingIconColor = navy
                                )
                            )

                            DropdownMenu(
                                expanded = showTaskDropdown,
                                onDismissRequest = { showTaskDropdown = false },
                                modifier = Modifier
                                    .heightIn(max = 360.dp)
                                    .background(surfaceColor)
                            ) {
                                assignableTasks.forEach { opt ->
                                    val isUnassigned = opt.task.assigneeId == null
                                    val picStatusLabel = if (isUnassigned) {
                                        stringResource(R.string.label_dropdown_pic_baru)
                                    } else {
                                        stringResource(
                                            R.string.label_dropdown_ganti_pic_format,
                                            opt.task.assigneeName.orEmpty().ifBlank { "-" }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = opt.task.title,
                                                    color = textPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = opt.projectName,
                                                    color = textSecondary,
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = picStatusLabel,
                                                    color = if (isUnassigned) orange else navy,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isUnassigned) FontWeight.SemiBold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedTaskId = opt.task.id
                                            showTaskDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val targetTaskId = selectedTaskOption?.task?.id ?: return@Button
                                viewModel.assignPic(targetTaskId, selectedCrew.id) { msg, ok ->
                                    onShowMessage(msg)
                                    if (ok) {
                                        selectedTaskId = null
                                        onAssignmentChanged()
                                    }
                                }
                            },
                            enabled = !uiState.isSubmittingAction && selectedTaskOption != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(buttonHeight),
                            shape = RoundedCornerShape(radiusPill),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = orange,
                                contentColor = white
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.tombol_tetapkan_pic),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(padMedium))
            }
        }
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
                    text = stringResource(R.string.title_tim_crew),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    text = stringResource(R.string.sub_tim_crew),
                    fontSize = 13.sp,
                    color = textSecondary
                )
            }

            Surface(
                shape = CircleShape,
                color = surfaceSoft,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = { viewModel.loadAll() }) {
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
                    text = stringResource(R.string.hint_cari_crew),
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
                    onCobaLagi = { viewModel.loadAll() }
                )
            }

            uiState.crews.isEmpty() -> {
                val isSearching = uiState.searchQuery.isNotBlank()
                TampilanKosong(
                    judul = stringResource(
                        if (isSearching) R.string.kosong_cari_crew_judul else R.string.kosong_crew_judul
                    ),
                    deskripsi = stringResource(
                        if (isSearching) R.string.kosong_cari_crew_desc else R.string.kosong_crew_desc
                    )
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(padMedium),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(uiState.crews, key = { it.id }) { crew ->
                        KartuCrew(
                            crew = crew,
                            radiusLarge = radiusLarge,
                            radiusPill = radiusPill,
                            onManage = { selectedCrewId = crew.id }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuCrew(
    crew: CrewMemberItem,
    radiusLarge: androidx.compose.ui.unit.Dp,
    radiusPill: androidx.compose.ui.unit.Dp,
    onManage: () -> Unit
) {
    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radiusLarge))
            .clickable(onClick = onManage),
        shape = RoundedCornerShape(radiusLarge),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padMedium + 2.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = surfaceSoft,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = navy,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = crew.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = crew.email,
                        fontSize = 12.sp,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(padSmall)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = surfaceSoft
                        ) {
                            Text(
                                text = crew.specialization,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = navy,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.label_task_aktif_format, crew.activeTaskCount),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = textSecondary
                        )
                    }
                }

                StatusBadge(status = stringResource(R.string.label_badge_crew))
            }

            OutlinedButton(
                onClick = onManage,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(radiusPill),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = stringResource(R.string.tombol_kelola_crew),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = navy
                )
            }
        }
    }
}
