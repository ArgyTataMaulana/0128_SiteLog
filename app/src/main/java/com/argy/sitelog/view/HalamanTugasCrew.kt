package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.KonstantaTask
import com.argy.sitelog.viewmodel.PenyediaViewModel
import com.argy.sitelog.viewmodel.TugasCrewViewModel

@Composable
fun HalamanTugasCrew(
    specialization: String,
    refreshSignal: Boolean,
    onConsumeRefresh: () -> Unit,
    onOpenTask: (Int, Int) -> Unit,
    viewModel: TugasCrewViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(refreshSignal) {
        if (refreshSignal) {
            viewModel.loadAssignedTasks()
            onConsumeRefresh()
        }
    }

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)

    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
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
                    text = stringResource(R.string.title_tugas_saya),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    text = "${stringResource(R.string.label_spesialisasi_profil)}: $specialization",
                    fontSize = 13.sp,
                    color = textSecondary
                )
            }

            Surface(
                shape = CircleShape,
                color = surfaceSoft,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = { viewModel.loadAssignedTasks() }) {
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
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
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

        Spacer(modifier = Modifier.height(padSmall))

        when {
            uiState.isLoading -> {
                TampilanMemuat()
            }

            uiState.errorMessage != null -> {
                TampilanError(
                    pesan = uiState.errorMessage.orEmpty(),
                    onCobaLagi = { viewModel.loadAssignedTasks() }
                )
            }

            uiState.filteredTasks.isEmpty() -> {
                val isFiltered = uiState.searchQuery.isNotBlank() || uiState.selectedCategory != null
                TampilanKosong(
                    judul = stringResource(
                        if (isFiltered) R.string.kosong_cari_task_judul else R.string.kosong_tugas_crew_judul
                    ),
                    deskripsi = stringResource(
                        if (isFiltered) R.string.kosong_cari_task_desc else R.string.kosong_tugas_crew_desc
                    )
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(padMedium),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                ) {
                    items(uiState.filteredTasks, key = { it.task.id }) { item ->
                        KartuTaskWbs(
                            task = item.task,
                            projectLabel = item.projectName,
                            onClick = { onOpenTask(item.projectId, item.task.id) }
                        )
                    }
                }
            }
        }
    }
}
