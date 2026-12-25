package com.argy.sitelog.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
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
import com.argy.sitelog.modeldata.ProjectReportRow
import com.argy.sitelog.util.CsvExporter
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.LaporanViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanLaporan(
    initialProjectId: Int = -1,
    refreshSignal: Boolean,
    onConsumeRefresh: () -> Unit,
    onShowMessage: (String) -> Unit,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showProjectPicker by remember { mutableStateOf(false) }
    var pendingFileName by remember { mutableStateOf("SiteLog_Rekap.csv") }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(
                context = context,
                uri = uri,
                suggestedFileName = pendingFileName,
                onSuccess = onShowMessage,
                onError = onShowMessage
            )
        }
    }

    LaunchedEffect(initialProjectId) {
        viewModel.initialize(preferredProjectId = initialProjectId)
    }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal) {
            viewModel.refresh()
            onConsumeRefresh()
        }
    }

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusLarge = dimensionResource(R.dimen.radius_large)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)
    val radiusPill = dimensionResource(R.dimen.radius_pill)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val infoBg = colorResource(R.color.sitelog_info_bg)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val approvedText = colorResource(R.color.status_approved_text)
    val infoText = colorResource(R.color.status_info_text)
    val pendingText = colorResource(R.color.status_pending_text)
    val white = colorResource(R.color.white)

    val selectedProject: ProjectItem? = uiState.projects.firstOrNull { it.id == uiState.selectedProjectId }

    if (showProjectPicker && uiState.projects.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showProjectPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = surfaceColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = padLarge)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(padSmall)
            ) {
                Text(
                    text = stringResource(R.string.judul_sheet_pilih_proyek),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                uiState.projects.forEach { proj ->
                    val isSelected = proj.id == uiState.selectedProjectId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showProjectPicker = false
                                viewModel.selectProject(proj.id)
                            },
                        shape = RoundedCornerShape(radiusMedium),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) infoBg else surfaceColor
                        ),
                        border = BorderStroke(1.dp, if (isSelected) navy else borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(padMedium),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = proj.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!proj.client.isNullOrBlank()) {
                                    Text(
                                        text = proj.client,
                                        fontSize = 12.sp,
                                        color = textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = navy,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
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
                        text = stringResource(R.string.title_laporan),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = stringResource(R.string.sub_laporan_ekspor),
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                }

                IconButton(onClick = { viewModel.refresh() }) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.muat_ulang),
                        tint = navy
                    )
                }
            }
        }

        if (uiState.projects.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.label_pilih_proyek_laporan),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textSecondary,
                        letterSpacing = 0.6.sp
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showProjectPicker = true },
                        shape = RoundedCornerShape(radiusMedium),
                        colors = CardDefaults.cardColors(containerColor = surfaceColor),
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = padMedium, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedProject?.name.orEmpty(),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!selectedProject?.client.isNullOrBlank()) {
                                    Text(
                                        text = selectedProject?.client.orEmpty(),
                                        fontSize = 12.sp,
                                        color = textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.judul_sheet_pilih_proyek),
                                tint = navy
                            )
                        }
                    }
                }
            }
        }

        when {
            uiState.isLoadingProjects || (uiState.isLoadingReport && uiState.report == null) -> {
                item { TampilanMemuat() }
            }

            uiState.errorMessage != null && uiState.report == null -> {
                item {
                    TampilanError(
                        pesan = uiState.errorMessage.orEmpty(),
                        onCobaLagi = { viewModel.refresh() }
                    )
                }
            }

            uiState.projects.isEmpty() -> {
                item {
                    TampilanKosong(
                        judul = stringResource(R.string.kosong_laporan_proyek_judul),
                        deskripsi = stringResource(R.string.kosong_laporan_proyek_desc)
                    )
                }
            }

            uiState.report != null -> {
                val report = uiState.report!!
                val project = report.project

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radiusLarge),
                        colors = CardDefaults.cardColors(containerColor = surfaceColor),
                        border = BorderStroke(1.dp, borderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(padLarge),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = project.name.uppercase(Locale.ROOT),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textSecondary,
                                    letterSpacing = 0.6.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.size(padSmall))
                                StatusBadge(status = project.status)
                            }

                            Text(
                                text = DateFormatter.formatProgressPercent(project.progressPercent),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = navy
                            )

                            Text(
                                text = stringResource(
                                    R.string.label_progress_fisik_proyek_format,
                                    uiState.totalTasksCount
                                ),
                                fontSize = 13.sp,
                                color = textSecondary
                            )

                            LinearProgressIndicator(
                                progress = {
                                    (project.progressPercent / 100.0).toFloat().coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = navy,
                                trackColor = surfaceSoft,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radiusLarge),
                        colors = CardDefaults.cardColors(containerColor = surfaceColor),
                        border = BorderStroke(1.dp, borderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(padLarge)) {
                            BarisStatistikLaporan(
                                label = stringResource(R.string.label_stat_total_task),
                                nilai = uiState.totalTasksCount,
                                nilaiColor = textPrimary
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = borderColor
                            )
                            BarisStatistikLaporan(
                                label = stringResource(R.string.label_stat_completed),
                                nilai = uiState.completedCount,
                                nilaiColor = approvedText
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = borderColor
                            )
                            BarisStatistikLaporan(
                                label = stringResource(R.string.label_stat_in_progress),
                                nilai = uiState.inProgressCount,
                                nilaiColor = infoText
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = borderColor
                            )
                            BarisStatistikLaporan(
                                label = stringResource(R.string.label_stat_pending),
                                nilai = uiState.pendingCount,
                                nilaiColor = pendingText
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
                        Column(
                            modifier = Modifier.padding(padMedium),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.info_format_csv_saf),
                                fontSize = 12.sp,
                                color = textSecondary,
                                lineHeight = 18.sp
                            )
                            if (!uiState.lastExportedFileName.isNullOrBlank()) {
                                Text(
                                    text = stringResource(
                                        R.string.info_csv_terakhir_format,
                                        uiState.lastExportedFileName.orEmpty()
                                    ),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = navy
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            val suggested = CsvExporter.buildSuggestedFileName(project.name)
                            pendingFileName = suggested
                            createCsvLauncher.launch(suggested)
                        },
                        enabled = !uiState.isExporting && !uiState.isLoadingReport,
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
                        if (uiState.isExporting) {
                            CircularProgressIndicator(
                                color = white,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(padSmall))
                            Text(
                                text = stringResource(R.string.msg_mengekspor_csv),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(padSmall))
                            Text(
                                text = stringResource(R.string.tombol_simpan_csv),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = stringResource(R.string.label_rincian_wbs_laporan),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }

                if (report.rows.isEmpty()) {
                    item {
                        TampilanKosong(
                            judul = stringResource(R.string.kosong_laporan_task_judul),
                            deskripsi = stringResource(R.string.kosong_laporan_task_desc)
                        )
                    }
                } else {
                    items(report.rows, key = { it.taskId }) { row ->
                        KartuBarisLaporanTask(row = row)
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisStatistikLaporan(
    label: String,
    nilai: Int,
    nilaiColor: androidx.compose.ui.graphics.Color
) {
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            color = textPrimary
        )
        Text(
            text = nilai.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = nilaiColor
        )
    }
}

@Composable
private fun KartuBarisLaporanTask(row: ProjectReportRow) {
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusLarge = dimensionResource(R.dimen.radius_large)

    val surfaceColor = colorResource(R.color.sitelog_surface)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val pendingBg = colorResource(R.color.status_pending_bg)
    val pendingText = colorResource(R.color.status_pending_text)
    val approvedBg = colorResource(R.color.status_approved_bg)
    val approvedText = colorResource(R.color.status_approved_text)
    val rejectedBg = colorResource(R.color.status_rejected_bg)
    val rejectedText = colorResource(R.color.status_rejected_text)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(radiusLarge),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(padMedium),
            verticalArrangement = Arrangement.spacedBy(padSmall)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = row.taskTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(padSmall))
                StatusBadge(status = row.taskStatus)
            }

            Text(
                text = "${row.category} · ${stringResource(R.string.label_pic_format, row.picName)}",
                fontSize = 12.sp,
                color = textSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PillJumlahDoc(
                    text = stringResource(R.string.label_count_pending_format, row.pendingCount),
                    bgColor = pendingBg,
                    textColor = pendingText
                )
                PillJumlahDoc(
                    text = stringResource(R.string.label_count_approved_format, row.approvedCount),
                    bgColor = approvedBg,
                    textColor = approvedText
                )
                PillJumlahDoc(
                    text = stringResource(R.string.label_count_rejected_format, row.rejectedCount),
                    bgColor = rejectedBg,
                    textColor = rejectedText
                )
            }
        }
    }
}

@Composable
private fun PillJumlahDoc(
    text: String,
    bgColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
