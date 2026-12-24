package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import com.argy.sitelog.modeldata.ProjectRequest
import com.argy.sitelog.util.DateFormatter
import com.argy.sitelog.viewmodel.FormProyekViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanFormProyek(
    projectId: Int,
    onSaved: (String) -> Unit,
    viewModel: FormProyekViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var activeDateTarget by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(projectId) {
        viewModel.initForm(projectId)
    }

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)
    val radiusPill = dimensionResource(R.dimen.radius_pill)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    val navy = colorResource(R.color.sitelog_navy)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val infoBg = colorResource(R.color.sitelog_info_bg)
    val borderColor = colorResource(R.color.sitelog_border)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)
    val errorBg = colorResource(R.color.status_rejected_bg)
    val errorText = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    if (activeDateTarget != null) {
        val isEndDateTarget = activeDateTarget == "end"
        val initialMillis = if (isEndDateTarget) {
            DateFormatter.isoDateToEpochMillis(uiState.targetEndDate)
        } else {
            DateFormatter.isoDateToEpochMillis(uiState.startDate)
        }
        val minEndMillis = if (isEndDateTarget) {
            val startMillis = DateFormatter.isoDateToEpochMillis(uiState.startDate) ?: 0L
            val todayMillis = DateFormatter.isoDateToEpochMillis(DateFormatter.todayIsoWib()) ?: 0L
            if (!uiState.isEditMode || uiState.status != "Completed") {
                maxOf(todayMillis, startMillis)
            } else {
                startMillis
            }
        } else {
            Long.MIN_VALUE
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= minEndMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { activeDateTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val iso = DateFormatter.epochMillisToIsoDate(millis)
                            if (activeDateTarget == "start") {
                                viewModel.onStartDateChange(iso)
                            } else {
                                viewModel.onTargetEndDateChange(iso)
                            }
                        }
                        activeDateTarget = null
                    }
                ) {
                    Text(stringResource(R.string.pilih), color = navy, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDateTarget = null }) {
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
                if (uiState.isEditMode) R.string.title_edit_proyek else R.string.title_tambah_proyek
            ),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
        Text(
            text = stringResource(R.string.sub_form_proyek),
            fontSize = 13.sp,
            color = textSecondary
        )

        if (!uiState.generalError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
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

        FormFieldLabel(text = stringResource(R.string.label_nama_proyek))
        OutlinedTextField(
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.hint_nama_proyek), color = textSecondary) },
            singleLine = true,
            enabled = !uiState.isSaving,
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let { err -> { Text(err) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            shape = RoundedCornerShape(radiusMedium),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = surfaceColor,
                unfocusedContainerColor = surfaceColor,
                focusedBorderColor = navy,
                unfocusedBorderColor = borderColor
            )
        )

        FormFieldLabel(text = stringResource(R.string.label_klien_proyek))
        OutlinedTextField(
            value = uiState.client,
            onValueChange = viewModel::onClientChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.hint_klien_proyek), color = textSecondary) },
            singleLine = true,
            enabled = !uiState.isSaving,
            isError = uiState.clientError != null,
            supportingText = uiState.clientError?.let { err -> { Text(err) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            shape = RoundedCornerShape(radiusMedium),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = surfaceColor,
                unfocusedContainerColor = surfaceColor,
                focusedBorderColor = navy,
                unfocusedBorderColor = borderColor
            )
        )

        FormFieldLabel(text = stringResource(R.string.label_lokasi_proyek))
        OutlinedTextField(
            value = uiState.location,
            onValueChange = viewModel::onLocationChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.hint_lokasi_proyek), color = textSecondary) },
            singleLine = true,
            enabled = !uiState.isSaving,
            isError = uiState.locationError != null,
            supportingText = uiState.locationError?.let { err -> { Text(err) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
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
            horizontalArrangement = Arrangement.spacedBy(padSmall + 4.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormFieldLabel(text = stringResource(R.string.label_tanggal_mulai))
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = DateFormatter.formatDateDisplay(uiState.startDate),
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.isSaving) { activeDateTarget = "start" },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = navy,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    isError = uiState.startDateError != null,
                    supportingText = uiState.startDateError?.let { err -> { Text(err) } },
                    shape = RoundedCornerShape(radiusMedium),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = textPrimary,
                        disabledContainerColor = surfaceColor,
                        disabledBorderColor = if (uiState.startDateError != null) errorText else borderColor,
                        disabledTrailingIconColor = navy
                    )
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                FormFieldLabel(text = stringResource(R.string.label_target_selesai))
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = DateFormatter.formatDateDisplay(uiState.targetEndDate),
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.isSaving) { activeDateTarget = "end" },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = navy,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    isError = uiState.targetEndDateError != null,
                    supportingText = uiState.targetEndDateError?.let { err -> { Text(err) } },
                    shape = RoundedCornerShape(radiusMedium),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = textPrimary,
                        disabledContainerColor = surfaceColor,
                        disabledBorderColor = if (uiState.targetEndDateError != null) errorText else borderColor,
                        disabledTrailingIconColor = navy
                    )
                )
            }
        }

        FormFieldLabel(text = stringResource(R.string.label_status_proyek))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(padSmall),
            verticalArrangement = Arrangement.spacedBy(padSmall)
        ) {
            ProjectRequest.PILIHAN_STATUS_PROYEK.forEach { pilihan ->
                val selected = uiState.status == pilihan
                FilterChip(
                    selected = selected,
                    onClick = { if (!uiState.isSaving) viewModel.onStatusChange(pilihan) },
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

        if (!uiState.statusError.isNullOrBlank()) {
            Text(
                text = uiState.statusError.orEmpty(),
                color = errorText,
                fontSize = 12.sp
            )
        }

        Surface(
            shape = RoundedCornerShape(radiusMedium),
            color = infoBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.info_progres_otomatis_proyek),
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
                    text = stringResource(
                        if (uiState.isEditMode) R.string.tombol_perbarui_proyek else R.string.tombol_simpan_proyek
                    ),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(padLarge))
    }
}

@Composable
internal fun FormFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = colorResource(R.color.sitelog_text_secondary),
        letterSpacing = 0.4.sp
    )
}
