package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.R
import com.argy.sitelog.ui.theme.SiteLogTheme
import com.argy.sitelog.viewmodel.PenyediaViewModel
import com.argy.sitelog.viewmodel.RegisterUiState
import com.argy.sitelog.viewmodel.RegisterViewModel

@Composable
fun HalamanRegister(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (String) -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    RegisterScreenContent(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onSpecializationChange = viewModel::onSpecializationChange,
        onSubmit = { viewModel.register(onRegisterSuccess) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegisterScreenContent(
    uiState: RegisterUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSpecializationChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val navy = colorResource(R.color.sitelog_navy)
    val skyPale = colorResource(R.color.sitelog_sky_pale)
    val skySoft = colorResource(R.color.sitelog_sky_soft)
    val surfaceColor = colorResource(R.color.sitelog_surface)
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

    Scaffold(containerColor = skyPale) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(skyPale)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = skySoft.copy(alpha = 0.78f),
                    radius = size.width * 0.50f,
                    center = Offset(x = size.width * 0.88f, y = size.height * 0.06f)
                )
            }

            Image(
                painter = painterResource(R.drawable.bg_construction_skyline),
                contentDescription = stringResource(R.string.desc_skyline_konstruksi),
                contentScale = ContentScale.FillWidth,
                alpha = 0.55f,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = padLarge + 6.dp)
            ) {
                Spacer(modifier = Modifier.height(padSmall))

                Surface(
                    shape = CircleShape,
                    color = colorResource(R.color.sitelog_surface_soft),
                    shadowElevation = 0.dp
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = navy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(padMedium))

                val headline = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = navy)) {
                        append(stringResource(R.string.register_headline_bold))
                    }
                    append(" ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = primaryText)) {
                        append(stringResource(R.string.register_headline_rest))
                    }
                }

                Text(
                    text = headline,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(padExtraSmall))

                Text(
                    text = stringResource(R.string.info_seeding_register),
                    fontSize = 12.sp,
                    color = secondaryText,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(padLarge))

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

                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.hint_nama_lengkap), color = secondaryText) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = if (uiState.name.isNotBlank()) navy else secondaryText
                        )
                    },
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    isError = uiState.nameError != null,
                    supportingText = uiState.nameError?.let { err -> { Text(err) } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(radiusMedium),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = surfaceColor.copy(alpha = 0.94f),
                        unfocusedContainerColor = surfaceColor.copy(alpha = 0.88f),
                        focusedBorderColor = navy,
                        unfocusedBorderColor = borderColor
                    )
                )

                Spacer(modifier = Modifier.height(padSmall))

                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.hint_email_register), color = secondaryText) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = if (uiState.email.isNotBlank()) navy else secondaryText
                        )
                    },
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
                        focusedContainerColor = surfaceColor.copy(alpha = 0.94f),
                        unfocusedContainerColor = surfaceColor.copy(alpha = 0.88f),
                        focusedBorderColor = navy,
                        unfocusedBorderColor = borderColor
                    )
                )

                Spacer(modifier = Modifier.height(padSmall))

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.hint_kata_sandi_min), color = secondaryText) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (uiState.password.isNotBlank()) navy else secondaryText
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = onTogglePasswordVisibility) {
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
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    shape = RoundedCornerShape(radiusMedium),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = surfaceColor.copy(alpha = 0.94f),
                        unfocusedContainerColor = surfaceColor.copy(alpha = 0.88f),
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
                            onClick = { if (!uiState.isLoading) onSpecializationChange(pilihan) },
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
                    onClick = onSubmit,
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonHeight),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = navy,
                        contentColor = white
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.sudah_punya_akun_prefix),
                        fontSize = 13.sp,
                        color = primaryText
                    )
                    Text(
                        text = stringResource(R.string.masuk_link),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = navy,
                        modifier = Modifier.clickable(enabled = !uiState.isLoading) {
                            onNavigateBack()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(140.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HalamanRegisterPreview() {
    SiteLogTheme {
        RegisterScreenContent(
            uiState = RegisterUiState(name = "Rina Kusuma", email = "rina@sitelog.id"),
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSpecializationChange = {},
            onSubmit = {},
            onNavigateBack = {}
        )
    }
}
