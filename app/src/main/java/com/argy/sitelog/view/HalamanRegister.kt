package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.R
import com.argy.sitelog.viewmodel.PenyediaViewModel
import com.argy.sitelog.viewmodel.RegisterViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HalamanRegister(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (String) -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    val navy = colorResource(R.color.sitelog_navy)
    val bgColor = colorResource(R.color.sitelog_background)
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val infoBg = colorResource(R.color.sitelog_info_bg)
    val borderColor = colorResource(R.color.sitelog_border)
    val primaryText = colorResource(R.color.sitelog_text_primary)
    val secondaryText = colorResource(R.color.sitelog_text_secondary)
    val errorBg = colorResource(R.color.status_rejected_bg)
    val errorText = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    val padExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padLarge = dimensionResource(R.dimen.padding_large)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    Scaffold(
        containerColor = bgColor,
        topBar = {
            SiteLogTopAppBar(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.subjudul_register),
                showBack = true,
                onBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = padLarge, vertical = padMedium)
        ) {
            Text(
                text = stringResource(R.string.judul_register),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = primaryText
            )
            Spacer(modifier = Modifier.height(padExtraSmall))
            Text(
                text = stringResource(R.string.subjudul_register),
                fontSize = 13.sp,
                color = secondaryText
            )

            Spacer(modifier = Modifier.height(padMedium))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(infoBg, RoundedCornerShape(radiusMedium))
                    .padding(padMedium)
            ) {
                Text(
                    text = stringResource(R.string.info_seeding_register),
                    fontSize = 12.sp,
                    color = navy,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(padMedium))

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
                Spacer(modifier = Modifier.height(padSmall))
            }

            Text(
                text = stringResource(R.string.label_nama_lengkap),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = secondaryText
            )
            Spacer(modifier = Modifier.height(padExtraSmall))
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.hint_nama_lengkap), color = secondaryText) },
                singleLine = true,
                enabled = !uiState.isLoading,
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

            Spacer(modifier = Modifier.height(padSmall))

            Text(
                text = stringResource(R.string.label_email),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = secondaryText
            )
            Spacer(modifier = Modifier.height(padExtraSmall))
            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.hint_email_register), color = secondaryText) },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.emailError != null,
                supportingText = uiState.emailError?.let { err -> { Text(err) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(radiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor,
                    focusedBorderColor = navy,
                    unfocusedBorderColor = borderColor
                )
            )

            Spacer(modifier = Modifier.height(padSmall))

            Text(
                text = stringResource(R.string.label_kata_sandi_min),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = secondaryText
            )
            Spacer(modifier = Modifier.height(padExtraSmall))
            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.hint_kata_sandi_min), color = secondaryText) },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.passwordError != null,
                supportingText = {
                    Text(
                        text = uiState.passwordError ?: stringResource(R.string.info_validasi_register)
                    )
                },
                visualTransformation = if (uiState.passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = viewModel::togglePasswordVisibility) {
                        Icon(
                            imageVector = if (uiState.passwordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = stringResource(R.string.tampilkan_sandi),
                            tint = secondaryText
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(radiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor,
                    focusedBorderColor = navy,
                    unfocusedBorderColor = borderColor
                )
            )

            Spacer(modifier = Modifier.height(padMedium))

            Text(
                text = stringResource(R.string.label_spesialisasi),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = secondaryText
            )
            Spacer(modifier = Modifier.height(padSmall))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(padSmall),
                verticalArrangement = Arrangement.spacedBy(padSmall)
            ) {
                RegisterViewModel.PILIHAN_SPESIALISASI.forEach { pilihan ->
                    val selected = uiState.specialization == pilihan
                    FilterChip(
                        selected = selected,
                        onClick = { if (!uiState.isLoading) viewModel.onSpecializationChange(pilihan) },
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
                            labelColor = primaryText,
                            selectedContainerColor = navy,
                            selectedLabelColor = white
                        )
                    )
                }
            }

            if (!uiState.specializationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(padExtraSmall))
                Text(
                    text = uiState.specializationError.orEmpty(),
                    color = errorText,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(padLarge))

            Button(
                onClick = { viewModel.register(onRegisterSuccess) },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight),
                shape = RoundedCornerShape(radiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = navy,
                    contentColor = white
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = white,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = stringResource(R.string.daftar_sekarang),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(padMedium))
        }
    }
}
