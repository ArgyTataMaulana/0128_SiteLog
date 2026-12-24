package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.KonstantaTask
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.FormTaskViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanFormTask(
    projectId: Int,
    taskId: Int,
    onSaved: (String) -> Unit,
    viewModel: FormTaskViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDueDatePicker by remember { mutableStateOf(false) }
    var showPicMenu by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }

    LaunchedEffect(projectId, taskId) {
        viewModel.initForm(projectId, taskId)
    }

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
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
    val errorBg = colorResource(R.color.status_rejected_bg)
    val errorText = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    if (showDueDatePicker) {
        val todayMillis = DateFormatter.isoDateToEpochMillis(DateFormatter.todayIsoWib()) ?: 0L
        val minDueMillis = if (!uiState.isEditMode) todayMillis else Long.MIN_VALUE
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateFormatter.isoDateToEpochMillis(uiState.dueDate),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= minDueMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDueDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.onDueDateChange(DateFormatter.epochMillisToIsoDate(millis))
                        }
                        showDueDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.pilih), color = navy, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDueDatePicker = false }) {
                    Text(stringResource(R.string.batal), color = textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (uiState.isLoadingInitial) {
        TampilanMemuat()
        return
    }

    val selectedCrewLabel = uiState.crewList
        .firstOrNull { it.id == uiState.assigneeId }
        ?.let { "${it.name} - ${it.specialization}" }
        ?: stringResource(R.string.label_pic_belum)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = padLarge, vertical = padSmall),
        verticalArrangement = Arrangement.spacedBy(padSmall)
    ) {
        Text(
            text = stringResource(
                if (uiState.isEditMode) R.string.title_edit_task else R.string.title_tambah_task
            ),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
        Text(
            text = uiState.projectName.ifBlank { stringResource(R.string.sub_form_task) },
            fontSize = 13.sp,
            color = textSecondary
        )

        if (!uiState.generalError.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radiusMedium),
                colors = CardDefaults.cardColors(containerColor = errorBg)
            ) {
                Text(
                    text = uiState.generalError.orEmpty(),
                    color = errorText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(padMedium)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        FormFieldLabel(text = stringResource(R.string.label_judul_task))
        OutlinedTextField(
            value = uiState.title,
            onValueChange = viewModel::onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.hint_judul_task), color = textSecondary) },
            singleLine = true,
            enabled = !uiState.isSaving,
            isError = uiState.titleError != null,
            supportingText = uiState.titleError?.let { err -> { Text(err) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            shape = RoundedCornerShape(radiusMedium),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = surfaceColor,
                unfocusedContainerColor = surfaceColor,
                focusedBorderColor = navy,
                unfocusedBorderColor = borderColor
            )
        )

        FormFieldLabel(text = stringResource(R.string.label_deskripsi_task))
        OutlinedTextField(
            value = uiState.description,
            onValueChange = viewModel::onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.hint_deskripsi_task), color = textSecondary) },
            minLines = 3,
            maxLines = 5,
            enabled = !uiState.isSaving,
            shape = RoundedCornerShape(radiusMedium),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = surfaceColor,
                unfocusedContainerColor = surfaceColor,
                focusedBorderColor = navy,
                unfocusedBorderColor = borderColor
            )
        )

        Spacer(modifier = Modifier.height(2.dp))

        FormFieldLabel(text = stringResource(R.string.label_kategori_task))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(padSmall),
            verticalArrangement = Arrangement.spacedBy(padSmall)
        ) {
            KonstantaTask.PILIHAN_KATEGORI_TASK.forEach { pilihan ->
                val selected = uiState.category == pilihan
                FilterChip(
                    selected = selected,
                    onClick = { if (!uiState.isSaving) viewModel.onCategoryChange(pilihan) },
                    label = {
                        Text(
                            text = pilihan,
                            fontSize = 13.sp,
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

        if (!uiState.categoryError.isNullOrBlank()) {
            Text(text = uiState.categoryError.orEmpty(), color = errorText, fontSize = 12.sp)
        }

        FormFieldLabel(text = stringResource(R.string.label_tenggat_task))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(padSmall)
        ) {
            OutlinedTextField(
                value = if (uiState.dueDate.isBlank()) {
                    ""
                } else {
                    DateFormatter.formatDateDisplay(uiState.dueDate)
                },
                onValueChange = {},
                readOnly = true,
                enabled = false,
                placeholder = { Text(stringResource(R.string.hint_pilih_tanggal), color = textSecondary) },
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !uiState.isSaving) { showDueDatePicker = true },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = navy,
                        modifier = Modifier.size(18.dp)
                    )
                },
                isError = uiState.dueDateError != null,
                supportingText = uiState.dueDateError?.let { err -> { Text(err) } },
                shape = RoundedCornerShape(radiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = textPrimary,
                    disabledPlaceholderColor = textSecondary,
                    disabledContainerColor = surfaceColor,
                    disabledBorderColor = if (uiState.dueDateError != null) errorText else borderColor,
                    disabledTrailingIconColor = navy
                )
            )
            if (uiState.dueDate.isNotBlank()) {
                IconButton(
                    onClick = { if (!uiState.isSaving) viewModel.onDueDateChange("") }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.batal),
                        tint = textSecondary
                    )
                }
            }
        }

        FormFieldLabel(text = stringResource(R.string.label_pic_crew))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedCrewLabel,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !uiState.isSaving) { showPicMenu = true },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = navy
                    )
                },
                isError = uiState.assigneeError != null,
                supportingText = uiState.assigneeError?.let { err -> { Text(err) } },
                shape = RoundedCornerShape(radiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = textPrimary,
                    disabledContainerColor = surfaceColor,
                    disabledBorderColor = if (uiState.assigneeError != null) errorText else borderColor,
                    disabledTrailingIconColor = navy
                )
            )

            DropdownMenu(
                expanded = showPicMenu,
                onDismissRequest = { showPicMenu = false },
                modifier = Modifier.background(surfaceColor)
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.label_pic_belum),
                            color = textSecondary
                        )
                    },
                    onClick = {
                        viewModel.onAssigneeChange(null)
                        showPicMenu = false
                    }
                )
                uiState.crewList.forEach { crew ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${crew.name} - ${crew.specialization}",
                                color = textPrimary,
                                fontWeight = if (crew.id == uiState.assigneeId) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            viewModel.onAssigneeChange(crew.id)
                            showPicMenu = false
                        }
                    )
                }
            }
        }

        FormFieldLabel(text = stringResource(R.string.label_status_task))
        val canChangeStatus = uiState.isEditMode && !uiState.isCompletedLocked
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = uiState.status,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = canChangeStatus && !uiState.isSaving) { showStatusMenu = true },
                trailingIcon = if (canChangeStatus) {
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
                isError = uiState.statusError != null,
                supportingText = uiState.statusError?.let { err -> { Text(err) } },
                shape = RoundedCornerShape(radiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = if (canChangeStatus) textPrimary else textSecondary,
                    disabledContainerColor = if (canChangeStatus) surfaceColor else surfaceSoft,
                    disabledBorderColor = if (uiState.statusError != null) errorText else borderColor,
                    disabledTrailingIconColor = navy
                )
            )

            if (canChangeStatus) {
                DropdownMenu(
                    expanded = showStatusMenu,
                    onDismissRequest = { showStatusMenu = false },
                    modifier = Modifier.background(surfaceColor)
                ) {
                    KonstantaTask.PILIHAN_STATUS_MANUAL.forEach { statusOption ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = statusOption,
                                    color = textPrimary,
                                    fontWeight = if (statusOption == uiState.status) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                viewModel.onStatusChange(statusOption)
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
                    when {
                        !uiState.isEditMode -> R.string.info_br3_task_baru
                        uiState.isCompletedLocked -> R.string.info_br3_task_locked
                        else -> R.string.info_br3_task_edit
                    }
                ),
                fontSize = 12.sp,
                color = navy,
                lineHeight = 18.sp,
                modifier = Modifier.padding(padMedium)
            )
        }

        Spacer(modifier = Modifier.height(padSmall))

        Button(
            onClick = { viewModel.submit(onSaved) },
            enabled = !uiState.isSaving,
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
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    color = white,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.tombol_simpan_task),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(padLarge))
    }
}
