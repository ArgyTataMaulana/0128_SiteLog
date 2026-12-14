package com.argy.sitelog.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import com.argy.sitelog.viewmodel.LoginUiState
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

    LaunchedEffect(infoBanner) {
        if (!infoBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(infoBanner)
            onConsumeInfoBanner()
        }
    }

    LoginScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onSubmit = { viewModel.login(onLoginSuccess) },
        onNavigateToRegister = onNavigateToRegister
    )
}

@Composable
private fun LoginScreenContent(
    uiState: LoginUiState,
    snackbarHostState: SnackbarHostState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateToRegister: () -> Unit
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

    val padSmall = dimensionResource(R.dimen.padding_small)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padLarge = dimensionResource(R.dimen.padding_large)
    val radiusMedium = dimensionResource(R.dimen.radius_medium)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    Scaffold(
        containerColor = skyPale,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(skyPale)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Aksen blob biru langit lembut di kanan atas seperti referensi
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = skySoft.copy(alpha = 0.78f),
                    radius = size.width * 0.52f,
                    center = Offset(x = size.width * 0.86f, y = size.height * 0.08f)
                )
                drawCircle(
                    color = skySoft.copy(alpha = 0.42f),
                    radius = size.width * 0.36f,
                    center = Offset(x = size.width * 0.12f, y = size.height * 0.22f)
                )
            }

            // Ilustrasi skyline tower crane & gedung konstruksi di bagian bawah
            Image(
                painter = painterResource(R.drawable.bg_construction_skyline),
                contentDescription = stringResource(R.string.desc_skyline_konstruksi),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )

            // Konten form utama yang bersih & lega
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = padLarge + 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                Image(
                    painter = painterResource(R.drawable.ic_sitelog_logo),
                    contentDescription = stringResource(R.string.logo_desc),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_logo))
                )

                Spacer(modifier = Modifier.height(padMedium))

                val headline = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = navy)) {
                        append(stringResource(R.string.login_headline_bold))
                    }
                    append(" ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = primaryText)) {
                        append(stringResource(R.string.login_headline_rest))
                        append("\n")
                        append(stringResource(R.string.login_headline_line2))
                    }
                }

                Text(
                    text = headline,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(padSmall))

                Text(
                    text = stringResource(R.string.login_subtitle),
                    fontSize = 13.sp,
                    color = secondaryText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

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
                    Spacer(modifier = Modifier.height(padMedium))
                }

                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_email_login),
                            color = secondaryText
                        )
                    },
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
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_kata_sandi),
                            color = secondaryText
                        )
                    },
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
                    supportingText = uiState.passwordError?.let { err -> { Text(err) } },
                    visualTransformation = if (uiState.passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (!uiState.isLoading) {
                                onSubmit()
                            }
                        }
                    ),
                    shape = RoundedCornerShape(radiusMedium),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = surfaceColor.copy(alpha = 0.94f),
                        unfocusedContainerColor = surfaceColor.copy(alpha = 0.88f),
                        focusedBorderColor = navy,
                        unfocusedBorderColor = borderColor
                    )
                )

                Spacer(modifier = Modifier.height(padLarge))

                Button(
                    onClick = onSubmit,
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonHeight),
                    shape = RoundedCornerShape(radiusMedium),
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
                            text = stringResource(R.string.login_btn_upper),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(padMedium))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.belum_punya_akun_prefix),
                        fontSize = 13.sp,
                        color = primaryText
                    )
                    Text(
                        text = stringResource(R.string.daftar_crew_link),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = navy,
                        modifier = Modifier.clickable(enabled = !uiState.isLoading) {
                            onNavigateToRegister()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(padSmall))

                Text(
                    text = stringResource(R.string.info_seeding_login),
                    fontSize = 11.sp,
                    color = secondaryText,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                    modifier = Modifier
                        .background(Color.Transparent)
                        .padding(horizontal = padSmall)
                )

                // Ruang bawah agar konten tidak tertutup skyline konstruksi saat scroll
                Spacer(modifier = Modifier.height(148.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HalamanLoginPreview() {
    SiteLogTheme {
        LoginScreenContent(
            uiState = LoginUiState(email = "supervisor@sitelog.id"),
            snackbarHostState = remember { SnackbarHostState() },
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {},
            onNavigateToRegister = {}
        )
    }
}
