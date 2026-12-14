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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.UserProfile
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
import com.argy.sitelog.view.RadialUploadMenuOverlay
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

    val msgExpired = stringResource(R.string.msg_sesi_berakhir)
    val msgLoggedOut = stringResource(R.string.msg_sudah_logout)

    LaunchedEffect(Unit) {
        sessionViewModel.sessionExpiredFlow.collect {
            loginBanner = msgExpired
        }
    }

    when (val state = sessionState) {
        is SessionUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                TampilanMemuat(stringResource(R.string.msg_memeriksa_sesi))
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
                        onLoginSuccess = { }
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
                        loginBanner = msgLoggedOut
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
        DestinasiProyek.route -> if (isSupervisor) {
            stringResource(R.string.sub_proyek_sup)
        } else {
            stringResource(R.string.sub_proyek_crew)
        }
        DestinasiTimCrew.route -> stringResource(R.string.sub_tim_crew)
        DestinasiVerifikasi.route -> stringResource(R.string.sub_verifikasi)
        DestinasiLaporan.route -> stringResource(R.string.sub_laporan)
        DestinasiTugasCrew.route -> stringResource(R.string.sub_tugas_crew)
        DestinasiDokumentasiCrew.route -> stringResource(R.string.sub_dokumentasi)
        DestinasiProfil.route -> stringResource(R.string.sub_profil)
        else -> stringResource(R.string.subtitle_app)
    }

    val msgKamera = stringResource(R.string.msg_quick_kamera)
    val msgGaleri = stringResource(R.string.msg_quick_galeri)
    val msgInsidental = stringResource(R.string.msg_quick_insidental)
    val msgDefault = stringResource(R.string.msg_quick_default)
    var isUploadDialExpanded by remember { mutableStateOf(false) }

    val handleQuickUpload: (OpsiUnggahCepat?) -> Unit = { opsi ->
        val pesan = when (opsi) {
            OpsiUnggahCepat.KAMERA -> msgKamera
            OpsiUnggahCepat.GALERI -> msgGaleri
            OpsiUnggahCepat.INSIDENTAL -> msgInsidental
            null -> msgDefault
        }
        coroutineScope.launch {
            snackbarHostState.showSnackbar(pesan)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = colorResource(R.color.sitelog_background),
            topBar = {
                val isOnSupervisorProfile = isSupervisor && currentRoute == DestinasiProfil.route
                SiteLogTopAppBar(
                    title = stringResource(R.string.app_name),
                    subtitle = topSubtitle,
                    showBack = isOnSupervisorProfile,
                    onBack = { mainNavController.popBackStack() },
                    onProfileClick = if (isSupervisor && !isOnSupervisorProfile) {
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
                        isUploadDialExpanded = false
                        mainNavController.navigate(targetRoute) {
                            popUpTo(DestinasiProyek.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onQuickUpload = handleQuickUpload,
                    isUploadDialExpanded = isUploadDialExpanded,
                    onUploadDialExpandedChange = { isUploadDialExpanded = it }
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
                        judul = stringResource(
                            if (isSupervisor) R.string.title_daftar_proyek else R.string.title_proyek_ditugaskan
                        ),
                        subjudul = "Halo, ${user.name} (${user.role})",
                        deskripsi = stringResource(R.string.desc_gate6_proyek)
                    )
                }
                composable(DestinasiTugasCrew.route) {
                    PlaceholderModulTab(
                        judul = stringResource(DestinasiTugasCrew.titleRes),
                        subjudul = "${stringResource(R.string.label_spesialisasi_profil)}: ${user.specialization}",
                        deskripsi = stringResource(R.string.desc_gate6_tugas)
                    )
                }
                composable(DestinasiTimCrew.route) {
                    PlaceholderModulTab(
                        judul = stringResource(DestinasiTimCrew.titleRes),
                        subjudul = stringResource(R.string.sub_tim_crew),
                        deskripsi = stringResource(R.string.desc_gate7_crew)
                    )
                }
                composable(DestinasiDokumentasiCrew.route) {
                    PlaceholderModulTab(
                        judul = stringResource(DestinasiDokumentasiCrew.titleRes),
                        subjudul = stringResource(R.string.sub_dokumentasi),
                        deskripsi = stringResource(R.string.desc_gate8_doc)
                    )
                }
                composable(DestinasiVerifikasi.route) {
                    PlaceholderModulTab(
                        judul = stringResource(DestinasiVerifikasi.titleRes),
                        subjudul = stringResource(R.string.sub_verifikasi),
                        deskripsi = stringResource(R.string.desc_gate9_verif)
                    )
                }
                composable(DestinasiLaporan.route) {
                    PlaceholderModulTab(
                        judul = stringResource(DestinasiLaporan.titleRes),
                        subjudul = stringResource(R.string.sub_laporan),
                        deskripsi = stringResource(R.string.desc_gate9_laporan)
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

        if (!isSupervisor) {
            RadialUploadMenuOverlay(
                expanded = isUploadDialExpanded,
                onDismiss = { isUploadDialExpanded = false },
                onSelectOption = { opsi ->
                    isUploadDialExpanded = false
                    handleQuickUpload(opsi)
                }
            )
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
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = judul,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.sitelog_text_primary)
        )
        Text(
            text = subjudul,
            fontSize = 13.sp,
            color = colorResource(R.color.sitelog_text_secondary)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_large)),
            colors = CardDefaults.cardColors(containerColor = colorResource(R.color.sitelog_surface)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, colorResource(R.color.sitelog_border))
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                Text(
                    text = deskripsi,
                    fontSize = 14.sp,
                    color = colorResource(R.color.sitelog_text_primary),
                    lineHeight = 21.sp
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

    val padLarge = dimensionResource(R.dimen.padding_large)
    val padMedium = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val primaryText = colorResource(R.color.sitelog_text_primary)
    val secondaryText = colorResource(R.color.sitelog_text_secondary)
    val navy = colorResource(R.color.sitelog_navy)
    val borderColor = colorResource(R.color.sitelog_border)
    val white = colorResource(R.color.white)

    if (showLogoutDialog) {
        DialogKonfirmasiHapus(
            title = stringResource(R.string.judul_dialog_logout),
            message = stringResource(R.string.pesan_dialog_logout),
            confirmText = stringResource(R.string.keluar),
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
            .padding(padLarge),
        verticalArrangement = Arrangement.spacedBy(padMedium)
    ) {
        Text(
            text = stringResource(DestinasiProfil.titleRes),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = primaryText
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_large)),
            colors = CardDefaults.cardColors(containerColor = colorResource(R.color.sitelog_surface)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(padLarge),
                verticalArrangement = Arrangement.spacedBy(padMedium)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(padSmall + 4.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colorResource(R.color.sitelog_surface_soft),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = navy,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText
                        )
                        Text(
                            text = user.email,
                            fontSize = 13.sp,
                            color = secondaryText
                        )
                    }
                    StatusBadge(status = user.role)
                }

                HorizontalDivider(color = borderColor)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.label_spesialisasi_profil),
                        fontSize = 13.sp,
                        color = secondaryText
                    )
                    Text(
                        text = user.specialization,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryText
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.label_keamanan_profil),
                        fontSize = 13.sp,
                        color = secondaryText
                    )
                    Text(
                        text = stringResource(R.string.nilai_keamanan_profil),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = navy
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(padSmall))

        Button(
            onClick = { showLogoutDialog = true },
            enabled = !isLoggingOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.status_rejected_text),
                contentColor = white
            )
        ) {
            if (isLoggingOut) {
                CircularProgressIndicator(
                    color = white,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(padSmall))
                Text(
                    text = stringResource(R.string.tombol_logout),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
