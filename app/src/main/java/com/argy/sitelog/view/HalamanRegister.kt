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

    Scaffold(
        containerColor = SiteLogBackground,
        topBar = {
            SiteLogTopAppBar(
                title = "SiteLog",
                subtitle = "Registrasi publik - role Crew",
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
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "Daftar Akun Crew",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SiteLogTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Registrasi publik - role Crew",
                fontSize = 13.sp,
                color = SiteLogTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SiteLogInfoBg, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Registrasi publik otomatis terdaftar sebagai Crew (REQ-AUTH-03). Akun Supervisor disediakan via seeding.",
                    fontSize = 12.sp,
                    color = SiteLogNavy,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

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
                text = "NAMA LENGKAP",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SiteLogTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Rina Kusuma", color = SiteLogTextSecondary) },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.nameError != null,
                supportingText = uiState.nameError?.let { err -> { Text(err) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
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
                placeholder = { Text("rina@sitelog.id", color = SiteLogTextSecondary) },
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
                text = "KATA SANDI - MINIMAL 8 KARAKTER",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SiteLogTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Minimal 8 karakter", color = SiteLogTextSecondary) },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.passwordError != null,
                supportingText = {
                    Text(
                        text = uiState.passwordError
                            ?: "Validasi nama, format email, email belum digunakan, dan kata sandi minimal 8 karakter."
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
                            contentDescription = "Tampilkan kata sandi",
                            tint = SiteLogTextSecondary
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SiteLogSurface,
                    unfocusedContainerColor = SiteLogSurface,
                    focusedBorderColor = SiteLogNavy,
                    unfocusedBorderColor = SiteLogBorder
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "SPESIALISASI LAPANGAN",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SiteLogTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        border = BorderStroke(1.dp, if (selected) SiteLogNavy else SiteLogBorder),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SiteLogSurface,
                            labelColor = SiteLogTextPrimary,
                            selectedContainerColor = SiteLogNavy,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (!uiState.specializationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.specializationError.orEmpty(),
                    color = StatusRejectedText,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { viewModel.register(onRegisterSuccess) },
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
                        text = "Daftar Sekarang",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
