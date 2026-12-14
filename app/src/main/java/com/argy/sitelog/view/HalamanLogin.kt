package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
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
import com.argy.sitelog.viewmodel.LoginViewModel
import com.argy.sitelog.viewmodel.PenyediaViewModel

@Composable
fun HalamanLogin(
    infoBanner: String? = null,
    onConsumeInfoBanner: () -> Unit = {},
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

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
    val radiusLarge = dimensionResource(R.dimen.radius_large)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    LaunchedEffect(infoBanner) {
        if (!infoBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(infoBanner)
            onConsumeInfoBanner()
        }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            SiteLogTopAppBar(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.subtitle_app)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = padLarge, vertical = padMedium)
        ) {
            Text(
                text = stringResource(R.string.judul_login),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = primaryText
            )
            Spacer(modifier = Modifier.height(padExtraSmall))
            Text(
                text = stringResource(R.string.subjudul_login),
                fontSize = 13.sp,
                color = secondaryText
            )

            Spacer(modifier = Modifier.height(padMedium))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radiusLarge),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, borderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = padLarge, horizontal = padMedium),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_sitelog_logo),
                        contentDescription = stringResource(R.string.logo_desc),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_logo))
                    )
                    Spacer(modifier = Modifier.height(padSmall))
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.subtitle_hero),
                        fontSize = 12.sp,
                        color = secondaryText
                    )
                }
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
                placeholder = { Text(stringResource(R.string.hint_email_login), color = secondaryText) },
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
                text = stringResource(R.string.label_kata_sandi),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = secondaryText
            )
            Spacer(modifier = Modifier.height(padExtraSmall))
            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.hint_kata_sandi), color = secondaryText) },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.passwordError != null,
                supportingText = uiState.passwordError?.let { err -> { Text(err) } },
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
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (!uiState.isLoading) {
                            viewModel.login(onLoginSuccess)
                        }
                    }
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

            Button(
                onClick = { viewModel.login(onLoginSuccess) },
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
                        text = stringResource(R.string.login),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(padSmall))

            OutlinedButton(
                onClick = onNavigateToRegister,
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight),
                shape = RoundedCornerShape(radiusMedium),
                border = BorderStroke(1.dp, borderColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = surfaceColor,
                    contentColor = primaryText
                )
            ) {
                Text(
                    text = stringResource(R.string.daftar_akun_crew),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(padMedium))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(infoBg, RoundedCornerShape(radiusMedium))
                    .padding(padMedium)
            ) {
                Text(
                    text = stringResource(R.string.info_seeding_login),
                    fontSize = 12.sp,
                    color = navy,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(padSmall))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radiusMedium),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Column(modifier = Modifier.padding(padMedium)) {
                    Text(
                        text = stringResource(R.string.judul_keamanan_sesi),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryText
                    )
                    Spacer(modifier = Modifier.height(padExtraSmall))
                    Text(
                        text = stringResource(R.string.desc_keamanan_sesi),
                        fontSize = 12.sp,
                        color = secondaryText,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(padMedium))
        }
    }
}
