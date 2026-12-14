package com.argy.sitelog.uicontroller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.argy.sitelog.modeldata.UserProfile
import com.argy.sitelog.ui.theme.SiteLogBackground
import com.argy.sitelog.ui.theme.SiteLogBorder
import com.argy.sitelog.ui.theme.SiteLogNavy
import com.argy.sitelog.ui.theme.SiteLogSurface
import com.argy.sitelog.ui.theme.SiteLogTextPrimary
import com.argy.sitelog.ui.theme.SiteLogTextSecondary
import com.argy.sitelog.ui.theme.StatusRejectedText
import com.argy.sitelog.uicontroller.route.DestinasiDokumentasiCrew
import com.argy.sitelog.uicontroller.route.DestinasiLaporan
import com.argy.sitelog.uicontroller.route.DestinasiLogin
import com.argy.sitelog.uicontroller.route.DestinasiProfil
import com.argy.sitelog.uicontroller.route.DestinasiProyek
import com.argy.sitelog.uicontroller.route.DestinasiRegister
import com.argy.sitelog.uicontroller.route.DestinasiTimCrew
import com.argy.sitelog.uicontroller.route.DestinasiTugasCrew
import com.argy.sitelog.uicontroller.route.DestinasiVerifikasi
import com.argy.sitelog.view.DialogKonfirmasiHapus
import com.argy.sitelog.view.HalamanLogin
import com.argy.sitelog.view.HalamanRegister
import com.argy.sitelog.view.OpsiUnggahCepat
import com.argy.sitelog.view.SiteLogBottomBar
import com.argy.sitelog.view.SiteLogTopAppBar
import com.argy.sitelog.view.StatusBadge
import com.argy.sitelog.view.TampilanMemuat
import com.argy.sitelog.viewmodel.PenyediaViewModel
import com.argy.sitelog.viewmodel.SessionUiState
import com.argy.sitelog.viewmodel.SessionViewModel
import kotlinx.coroutines.launch

@Composable
fun SiteLogApp(
    sessionViewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val sessionState by sessionViewModel.sessionState.collectAsState()
    val isLoggingOut by sessionViewModel.isLoggingOut.collectAsState()
    var loginBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        sessionViewModel.sessionExpiredFlow.collect {
            loginBanner = "Sesi Anda telah berakhir. Silakan masuk kembali."
        }
    }

    when (val state = sessionState) {
        is SessionUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                TampilanMemuat("Memeriksa sesi SiteLog...")
            }
        }

        is SessionUiState.Unauthenticated -> {
            val authNavController = rememberNavController()
            NavHost(
                navController = authNavController,
                startDestination = DestinasiLogin.route
            ) {
                composable(DestinasiLogin.route) {
                    HalamanLogin(
                        infoBanner = loginBanner,
                        onConsumeInfoBanner = { loginBanner = null },
                        onNavigateToRegister = {
                            authNavController.navigate(DestinasiRegister.route)
                        },
                        onLoginSuccess = {
                            // SessionFlow otomatis mengalihkan ke Beranda sesuai peran
                        }
                    )
                }
                composable(DestinasiRegister.route) {
                    HalamanRegister(
                        onNavigateBack = { authNavController.popBackStack() },
                        onRegisterSuccess = { msg ->
                            loginBanner = msg
                            authNavController.popBackStack()
                        }
                    )
                }
            }
        }

        is SessionUiState.Authenticated -> {
            BerandaUtamaShell(
                user = state.session.user,
                isLoggingOut = isLoggingOut,
                onLogout = {
                    sessionViewModel.logout {
                        loginBanner = "Anda telah keluar dari akun."
                    }
                }
            )
        }
    }
}

@Composable
private fun BerandaUtamaShell(
    user: UserProfile,
    isLoggingOut: Boolean,
    onLogout: () -> Unit
) {
    val mainNavController = rememberNavController()
    val navBackStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: DestinasiProyek.route
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val isSupervisor = user.role.equals("SUPERVISOR", ignoreCase = true)

    val topSubtitle = when (currentRoute) {
        DestinasiProyek.route -> if (isSupervisor) "Supervisor - Kelola proyek konstruksi" else "Crew - Proyek ditugaskan"
        DestinasiTimCrew.route -> "Daftar Crew dan penugasan PIC"
        DestinasiVerifikasi.route -> "Antrean verifikasi bukti lapangan"
        DestinasiLaporan.route -> "Rekap progres dan ekspor CSV"
        DestinasiTugasCrew.route -> "Daftar item pekerjaan lapangan"
        DestinasiDokumentasiCrew.route -> "Galeri dokumentasi foto"
        DestinasiProfil.route -> "Profil sesi & keamanan akun"
        else -> "Manajemen dokumentasi proyek"
    }

    Scaffold(
        containerColor = SiteLogBackground,
        topBar = {
            SiteLogTopAppBar(
                title = "SiteLog",
                subtitle = topSubtitle,
                onProfileClick = if (isSupervisor) {
                    {
                        mainNavController.navigate(DestinasiProfil.route) {
                            launchSingleTop = true
                        }
                    }
                } else {
                    null
                }
            )
        },
        bottomBar = {
            SiteLogBottomBar(
                role = user.role,
                currentRoute = currentRoute,
                onNavigate = { targetRoute ->
                    mainNavController.navigate(targetRoute) {
                        popUpTo(DestinasiProyek.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onQuickUpload = { opsi: OpsiUnggahCepat? ->
                    val pesan = when (opsi) {
                        OpsiUnggahCepat.KAMERA -> "Aksi cepat: Ambil Foto Kamera (aktif di Gate 8)"
                        OpsiUnggahCepat.GALERI -> "Aksi cepat: Pilih Foto dari Galeri (aktif di Gate 8)"
                        OpsiUnggahCepat.INSIDENTAL -> "Aksi cepat: Laporan Insidental ON (aktif di Gate 8)"
                        null -> "Buka Unggah Bukti Lapangan UI-D2 (aktif di Gate 8; tahan lama untuk 3 opsi cepat)"
                    }
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(pesan)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = mainNavController,
            startDestination = DestinasiProyek.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(DestinasiProyek.route) {
                PlaceholderModulTab(
                    judul = if (isSupervisor) "Daftar Proyek" else "Proyek Ditugaskan",
                    subjudul = "Halo, ${user.name} (${user.role})",
                    deskripsi = "Modul Proyek & WBS (UI-P1, UI-P2, UI-P3, UI-T1, UI-T2) akan dibangun pada Gate 6."
                )
            }
            composable(DestinasiTugasCrew.route) {
                PlaceholderModulTab(
                    judul = "Tugas Lapangan",
                    subjudul = "Spesialisasi: ${user.specialization}",
                    deskripsi = "Daftar task PIC dan ubah status Pending/In Progress akan dibangun pada Gate 6."
                )
            }
            composable(DestinasiTimCrew.route) {
                PlaceholderModulTab(
                    judul = "Tim Lapangan & PIC",
                    subjudul = "Manajemen personil Crew",
                    deskripsi = "Daftar Crew, ubah spesialisasi, dan penugasan PIC (UI-C1) akan dibangun pada Gate 7."
                )
            }
            composable(DestinasiDokumentasiCrew.route) {
                PlaceholderModulTab(
                    judul = "Galeri Dokumentasi",
                    subjudul = "Bukti kerja ber-watermark",
                    deskripsi = "Galeri dokumentasi, kamera/galeri, watermark Canvas, GPS, kompresi <= 1 MB, dan cache lokal akan dibangun pada Gate 8."
                )
            }
            composable(DestinasiVerifikasi.route) {
                PlaceholderModulTab(
                    judul = "Verifikasi Dokumentasi",
                    subjudul = "Approve / Reject bukti lapangan",
                    deskripsi = "Antrean verifikasi mutu dan catatan evaluasi (UI-V1) akan dibangun pada Gate 9."
                )
            }
            composable(DestinasiLaporan.route) {
                PlaceholderModulTab(
                    judul = "Rekap Laporan Proyek",
                    subjudul = "Ekspor CSV lokal via SAF",
                    deskripsi = "Rekap progres proyek dan ekspor CSV (UI-V2) akan dibangun pada Gate 9."
                )
            }
            composable(DestinasiProfil.route) {
                HalamanProfilSesi(
                    user = user,
                    isLoggingOut = isLoggingOut,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun PlaceholderModulTab(
    judul: String,
    subjudul: String,
    deskripsi: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = judul,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = SiteLogTextPrimary
        )
        Text(
            text = subjudul,
            fontSize = 13.sp,
            color = SiteLogTextSecondary
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SiteLogSurface),
            border = BorderStroke(1.dp, SiteLogBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = deskripsi,
                    fontSize = 14.sp,
                    color = SiteLogTextPrimary,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun HalamanProfilSesi(
    user: UserProfile,
    isLoggingOut: Boolean,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        DialogKonfirmasiHapus(
            title = "Keluar dari SiteLog?",
            message = "Token sesi di perangkat dan Refresh Token di server akan dibatalkan.",
            confirmText = "Keluar",
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Profil Akun",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = SiteLogTextPrimary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SiteLogSurface),
            border = BorderStroke(1.dp, SiteLogBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = SiteLogNavy,
                        modifier = Modifier.size(48.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SiteLogTextPrimary
                        )
                        Text(
                            text = user.email,
                            fontSize = 13.sp,
                            color = SiteLogTextSecondary
                        )
                    }
                    StatusBadge(status = user.role)
                }

                HorizontalDivider(color = SiteLogBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Spesialisasi", fontSize = 13.sp, color = SiteLogTextSecondary)
                    Text(
                        text = user.specialization,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SiteLogTextPrimary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Keamanan Sesi", fontSize = 13.sp, color = SiteLogTextSecondary)
                    Text(
                        text = "JWT 15m + Refresh 7h",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SiteLogNavy
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { showLogoutDialog = true },
            enabled = !isLoggingOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = StatusRejectedText,
                contentColor = Color.White
            )
        ) {
            if (isLoggingOut) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Keluar (Logout)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
