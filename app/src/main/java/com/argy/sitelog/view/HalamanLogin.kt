package com.argy.sitelog.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.sitelog.ui.theme.SiteLogBackground
import com.argy.sitelog.ui.theme.SiteLogBorder
import com.argy.sitelog.ui.theme.SiteLogInfoBg
import com.argy.sitelog.ui.theme.SiteLogNavy
import com.argy.sitelog.ui.theme.SiteLogSurface
import com.argy.sitelog.ui.theme.SiteLogTextPrimary
import com.argy.sitelog.ui.theme.SiteLogTextSecondary
import com.argy.sitelog.ui.theme.StatusRejectedBg
import com.argy.sitelog.ui.theme.StatusRejectedText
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

    Scaffold(
        containerColor = SiteLogBackground,
        topBar = {
            SiteLogTopAppBar(
                title = "SiteLog",
                subtitle = "Manajemen dokumentasi proyek"
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "Masuk ke Akun Anda",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SiteLogTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "SiteLog - Manajemen dokumentasi proyek",
                fontSize = 13.sp,
                color = SiteLogTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Kartu Hero sesuai Prototype SRS (hlm. 83)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SiteLogSurface),
                border = BorderStroke(1.dp, SiteLogBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Logo SiteLog",
                        tint = SiteLogNavy,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SiteLog",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SiteLogTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Manajemen Progres & Dokumentasi Lapangan",
                        fontSize = 12.sp,
                        color = SiteLogTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (!uiState.generalError.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusRejectedBg)
                ) {
                    Text(
                        text = uiState.generalError.orEmpty(),
                        color = StatusRejectedText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = "EMAIL",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SiteLogTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("supervisor@sitelog.id", color = SiteLogTextSecondary) },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.emailError != null,
                supportingText = uiState.emailError?.let { err -> { Text(err) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SiteLogSurface,
                    unfocusedContainerColor = SiteLogSurface,
                    focusedBorderColor = SiteLogNavy,
                    unfocusedBorderColor = SiteLogBorder
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "KATA SANDI",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SiteLogTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Masukkan kata sandi", color = SiteLogTextSecondary) },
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
                            contentDescription = "Tampilkan kata sandi",
                            tint = SiteLogTextSecondary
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
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SiteLogSurface,
                    unfocusedContainerColor = SiteLogSurface,
                    focusedBorderColor = SiteLogNavy,
                    unfocusedBorderColor = SiteLogBorder
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.login(onLoginSuccess) },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SiteLogNavy,
                    contentColor = Color.White
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "Masuk",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onNavigateToRegister,
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SiteLogBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SiteLogSurface,
                    contentColor = SiteLogTextPrimary
                )
            ) {
                Text(
                    text = "Daftar akun Crew",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Kartu catatan seeding (REQ-AUTH-03)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SiteLogInfoBg, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Akun Supervisor disediakan melalui seeding. Registrasi publik hanya membuat akun Crew.",
                    fontSize = 12.sp,
                    color = SiteLogNavy,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SiteLogSurface),
                border = BorderStroke(1.dp, SiteLogBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Keamanan sesi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SiteLogTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Access Token 15 menit - Refresh Token 7 hari - satu sesi aktif per akun.",
                        fontSize = 12.sp,
                        color = SiteLogTextSecondary,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
