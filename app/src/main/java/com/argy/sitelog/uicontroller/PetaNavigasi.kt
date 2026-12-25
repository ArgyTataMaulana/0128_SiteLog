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
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.argy.sitelog.R
import com.argy.sitelog.modeldata.UserProfile
import com.argy.sitelog.uicontroller.route.DestinasiDetailDokumentasi
import com.argy.sitelog.uicontroller.route.DestinasiDetailProyek
import com.argy.sitelog.uicontroller.route.DestinasiDetailTask
import com.argy.sitelog.uicontroller.route.DestinasiDokumentasiCrew
import com.argy.sitelog.uicontroller.route.DestinasiFormProyek
import com.argy.sitelog.uicontroller.route.DestinasiFormTask
import com.argy.sitelog.uicontroller.route.DestinasiGaleriTask
import com.argy.sitelog.uicontroller.route.DestinasiLaporan
import com.argy.sitelog.uicontroller.route.DestinasiLaporanProyek
import com.argy.sitelog.uicontroller.route.DestinasiLogin
import com.argy.sitelog.uicontroller.route.DestinasiProfil
import com.argy.sitelog.uicontroller.route.DestinasiProyek
import com.argy.sitelog.uicontroller.route.DestinasiRegister
import com.argy.sitelog.uicontroller.route.DestinasiTimCrew
import com.argy.sitelog.uicontroller.route.DestinasiTugasCrew
import com.argy.sitelog.uicontroller.route.DestinasiUnggahDokumentasi
import com.argy.sitelog.uicontroller.route.DestinasiVerifikasi
import com.argy.sitelog.view.DialogKonfirmasiHapus
import com.argy.sitelog.view.HalamanDaftarProyek
import com.argy.sitelog.view.HalamanDetailDokumentasi
import com.argy.sitelog.view.HalamanDetailProyek
import com.argy.sitelog.view.HalamanDetailTask
import com.argy.sitelog.view.HalamanFormProyek
import com.argy.sitelog.view.HalamanFormTask
import com.argy.sitelog.view.HalamanGaleriDokumentasi
import com.argy.sitelog.view.HalamanLaporan
import com.argy.sitelog.view.HalamanLogin
import com.argy.sitelog.view.HalamanRegister
import com.argy.sitelog.view.HalamanTimCrew
import com.argy.sitelog.view.HalamanTugasCrew
import com.argy.sitelog.view.HalamanUnggahDokumentasi
import com.argy.sitelog.view.HalamanVerifikasi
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

private const val KEY_SHOULD_REFRESH = "should_refresh"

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

private fun tandaiRefreshParent(navController: NavHostController) {
    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_SHOULD_REFRESH, true)
    runCatching {
        navController.getBackStackEntry(DestinasiProyek.route)
            .savedStateHandle[KEY_SHOULD_REFRESH] = true
    }
    runCatching {
        navController.getBackStackEntry(DestinasiTugasCrew.route)
            .savedStateHandle[KEY_SHOULD_REFRESH] = true
    }
    runCatching {
        navController.getBackStackEntry(DestinasiDokumentasiCrew.route)
            .savedStateHandle[KEY_SHOULD_REFRESH] = true
    }
    runCatching {
        navController.getBackStackEntry(DestinasiVerifikasi.route)
            .savedStateHandle[KEY_SHOULD_REFRESH] = true
    }
    runCatching {
        navController.getBackStackEntry(DestinasiLaporan.route)
            .savedStateHandle[KEY_SHOULD_REFRESH] = true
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

    val isSubScreen = currentRoute.startsWith("proyek_form") ||
        currentRoute.startsWith("proyek_detail") ||
        currentRoute.startsWith("task_form") ||
        currentRoute.startsWith("task_detail") ||
        currentRoute.startsWith("doc_galeri") ||
        currentRoute.startsWith("doc_unggah") ||
        currentRoute.startsWith("doc_detail") ||
        currentRoute.startsWith("laporan_proyek")

    val isOnSupervisorProfile = isSupervisor && currentRoute == DestinasiProfil.route

    val topSubtitle = when {
        currentRoute == DestinasiProyek.route -> if (isSupervisor) {
            stringResource(R.string.sub_proyek_sup)
        } else {
            stringResource(R.string.sub_proyek_crew)
        }
        currentRoute.startsWith("proyek_form") -> stringResource(R.string.sub_form_proyek)
        currentRoute.startsWith("proyek_detail") -> stringResource(R.string.sub_detail_proyek)
        currentRoute.startsWith("task_form") -> stringResource(R.string.sub_form_task)
        currentRoute.startsWith("task_detail") -> stringResource(R.string.sub_detail_task)
        currentRoute.startsWith("doc_galeri") -> stringResource(R.string.sub_dokumentasi)
        currentRoute.startsWith("doc_unggah") -> stringResource(R.string.sub_unggah_dokumentasi)
        currentRoute.startsWith("doc_detail") -> stringResource(R.string.sub_detail_dokumentasi)
        currentRoute.startsWith("laporan_proyek") -> stringResource(R.string.sub_laporan)
        currentRoute == DestinasiTimCrew.route -> stringResource(R.string.sub_tim_crew)
        currentRoute == DestinasiVerifikasi.route -> stringResource(R.string.sub_verifikasi)
        currentRoute == DestinasiLaporan.route -> stringResource(R.string.sub_laporan)
        currentRoute == DestinasiTugasCrew.route -> stringResource(R.string.sub_tugas_crew)
        currentRoute == DestinasiDokumentasiCrew.route -> stringResource(R.string.sub_dokumentasi)
        currentRoute == DestinasiProfil.route -> stringResource(R.string.sub_profil)
        else -> stringResource(R.string.subtitle_app)
    }

    var isUploadDialExpanded by remember { mutableStateOf(false) }

    val showMessage: (String) -> Unit = { pesan ->
        coroutineScope.launch {
            snackbarHostState.showSnackbar(pesan)
        }
    }

    val handleQuickUpload: (OpsiUnggahCepat?) -> Unit = { opsi ->
        val mode = when (opsi) {
            OpsiUnggahCepat.KAMERA -> "camera"
            OpsiUnggahCepat.GALERI -> "gallery"
            OpsiUnggahCepat.INSIDENTAL -> "incident"
            null -> "default"
        }
        mainNavController.navigate(DestinasiUnggahDokumentasi.createRoute(mode = mode))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = colorResource(R.color.sitelog_background),
            topBar = {
                SiteLogTopAppBar(
                    title = stringResource(R.string.app_name),
                    subtitle = topSubtitle,
                    showBack = isSubScreen || isOnSupervisorProfile,
                    onBack = { mainNavController.popBackStack() },
                    onProfileClick = if (isSupervisor && !isOnSupervisorProfile && !isSubScreen) {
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
                if (!isSubScreen) {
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
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            NavHost(
                navController = mainNavController,
                startDestination = DestinasiProyek.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(DestinasiProyek.route) { entry ->
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanDaftarProyek(
                        isSupervisor = isSupervisor,
                        userName = user.name,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onOpenProject = { projectId ->
                            mainNavController.navigate(DestinasiDetailProyek.createRoute(projectId))
                        },
                        onAddProject = {
                            mainNavController.navigate(DestinasiFormProyek.createRoute())
                        }
                    )
                }

                composable(
                    route = DestinasiFormProyek.route,
                    arguments = listOf(
                        navArgument(DestinasiFormProyek.ARG_PROJECT_ID) {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { entry ->
                    val projectId = entry.arguments?.getInt(DestinasiFormProyek.ARG_PROJECT_ID) ?: -1
                    HalamanFormProyek(
                        projectId = projectId,
                        onSaved = { msg ->
                            tandaiRefreshParent(mainNavController)
                            mainNavController.popBackStack()
                            showMessage(msg)
                        }
                    )
                }

                composable(
                    route = DestinasiDetailProyek.route,
                    arguments = listOf(
                        navArgument(DestinasiDetailProyek.ARG_PROJECT_ID) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val projectId = entry.arguments?.getInt(DestinasiDetailProyek.ARG_PROJECT_ID) ?: -1
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanDetailProyek(
                        projectId = projectId,
                        isSupervisor = isSupervisor,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onEditProject = { id ->
                            mainNavController.navigate(DestinasiFormProyek.createRoute(id))
                        },
                        onProjectDeleted = { msg ->
                            tandaiRefreshParent(mainNavController)
                            mainNavController.popBackStack()
                            showMessage(msg)
                        },
                        onAddTask = { id ->
                            mainNavController.navigate(DestinasiFormTask.createRoute(projectId = id))
                        },
                        onOpenTask = { projId, taskId ->
                            mainNavController.navigate(
                                DestinasiDetailTask.createRoute(projectId = projId, taskId = taskId)
                            )
                        },
                        onOpenReport = { id ->
                            mainNavController.navigate(DestinasiLaporanProyek.createRoute(id))
                        },
                        onShowMessage = showMessage
                    )
                }

                composable(
                    route = DestinasiFormTask.route,
                    arguments = listOf(
                        navArgument(DestinasiFormTask.ARG_PROJECT_ID) {
                            type = NavType.IntType
                        },
                        navArgument(DestinasiFormTask.ARG_TASK_ID) {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { entry ->
                    val projectId = entry.arguments?.getInt(DestinasiFormTask.ARG_PROJECT_ID) ?: -1
                    val taskId = entry.arguments?.getInt(DestinasiFormTask.ARG_TASK_ID) ?: -1
                    HalamanFormTask(
                        projectId = projectId,
                        taskId = taskId,
                        onSaved = { msg ->
                            tandaiRefreshParent(mainNavController)
                            mainNavController.popBackStack()
                            showMessage(msg)
                        }
                    )
                }

                composable(
                    route = DestinasiDetailTask.route,
                    arguments = listOf(
                        navArgument(DestinasiDetailTask.ARG_PROJECT_ID) {
                            type = NavType.IntType
                        },
                        navArgument(DestinasiDetailTask.ARG_TASK_ID) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val projectId = entry.arguments?.getInt(DestinasiDetailTask.ARG_PROJECT_ID) ?: -1
                    val taskId = entry.arguments?.getInt(DestinasiDetailTask.ARG_TASK_ID) ?: -1
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanDetailTask(
                        projectId = projectId,
                        taskId = taskId,
                        currentUserId = user.id,
                        isSupervisor = isSupervisor,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onEditTask = { projId, tId ->
                            mainNavController.navigate(
                                DestinasiFormTask.createRoute(projectId = projId, taskId = tId)
                            )
                        },
                        onTaskDeleted = { msg ->
                            tandaiRefreshParent(mainNavController)
                            mainNavController.popBackStack()
                            showMessage(msg)
                        },
                        onStatusUpdated = { msg ->
                            tandaiRefreshParent(mainNavController)
                            showMessage(msg)
                        },
                        onOpenGallery = { projId, tId ->
                            mainNavController.navigate(
                                DestinasiGaleriTask.createRoute(projectId = projId, taskId = tId)
                            )
                        },
                        onUploadPhoto = { projId, tId ->
                            mainNavController.navigate(
                                DestinasiUnggahDokumentasi.createRoute(
                                    projectId = projId,
                                    taskId = tId,
                                    mode = "default"
                                )
                            )
                        },
                        onShowMessage = showMessage
                    )
                }

                composable(
                    route = DestinasiGaleriTask.route,
                    arguments = listOf(
                        navArgument(DestinasiGaleriTask.ARG_PROJECT_ID) {
                            type = NavType.IntType
                        },
                        navArgument(DestinasiGaleriTask.ARG_TASK_ID) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val projectId = entry.arguments?.getInt(DestinasiGaleriTask.ARG_PROJECT_ID) ?: -1
                    val taskId = entry.arguments?.getInt(DestinasiGaleriTask.ARG_TASK_ID) ?: -1
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanGaleriDokumentasi(
                        projectId = projectId,
                        taskId = taskId,
                        isSupervisor = isSupervisor,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onOpenDetail = { projId, tId, docId ->
                            mainNavController.navigate(
                                DestinasiDetailDokumentasi.createRoute(
                                    projectId = projId,
                                    taskId = tId,
                                    docId = docId
                                )
                            )
                        },
                        onUploadNew = { projId, tId ->
                            mainNavController.navigate(
                                DestinasiUnggahDokumentasi.createRoute(
                                    projectId = projId,
                                    taskId = tId,
                                    mode = "default"
                                )
                            )
                        }
                    )
                }

                composable(
                    route = DestinasiUnggahDokumentasi.route,
                    arguments = listOf(
                        navArgument(DestinasiUnggahDokumentasi.ARG_PROJECT_ID) {
                            type = NavType.IntType
                            defaultValue = -1
                        },
                        navArgument(DestinasiUnggahDokumentasi.ARG_TASK_ID) {
                            type = NavType.IntType
                            defaultValue = -1
                        },
                        navArgument(DestinasiUnggahDokumentasi.ARG_MODE) {
                            type = NavType.StringType
                            defaultValue = "default"
                        }
                    )
                ) { entry ->
                    val projectId = entry.arguments?.getInt(DestinasiUnggahDokumentasi.ARG_PROJECT_ID) ?: -1
                    val taskId = entry.arguments?.getInt(DestinasiUnggahDokumentasi.ARG_TASK_ID) ?: -1
                    val mode = entry.arguments?.getString(DestinasiUnggahDokumentasi.ARG_MODE) ?: "default"
                    HalamanUnggahDokumentasi(
                        projectId = projectId,
                        taskId = taskId,
                        initialMode = mode,
                        onUploadSuccess = { _, _, msg ->
                            tandaiRefreshParent(mainNavController)
                            mainNavController.popBackStack()
                            showMessage(msg)
                        },
                        onShowMessage = showMessage
                    )
                }

                composable(
                    route = DestinasiDetailDokumentasi.route,
                    arguments = listOf(
                        navArgument(DestinasiDetailDokumentasi.ARG_PROJECT_ID) {
                            type = NavType.IntType
                        },
                        navArgument(DestinasiDetailDokumentasi.ARG_TASK_ID) {
                            type = NavType.IntType
                        },
                        navArgument(DestinasiDetailDokumentasi.ARG_DOC_ID) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val taskId = entry.arguments?.getInt(DestinasiDetailDokumentasi.ARG_TASK_ID) ?: -1
                    val docId = entry.arguments?.getInt(DestinasiDetailDokumentasi.ARG_DOC_ID) ?: -1
                    HalamanDetailDokumentasi(
                        taskId = taskId,
                        docId = docId,
                        currentUserId = user.id,
                        isSupervisor = isSupervisor,
                        onCaptionUpdated = { msg ->
                            tandaiRefreshParent(mainNavController)
                            showMessage(msg)
                        },
                        onDocDeleted = { msg ->
                            tandaiRefreshParent(mainNavController)
                            mainNavController.popBackStack()
                            showMessage(msg)
                        },
                        onShowMessage = showMessage
                    )
                }

                composable(DestinasiTugasCrew.route) { entry ->
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanTugasCrew(
                        specialization = user.specialization,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onOpenTask = { projId, taskId ->
                            mainNavController.navigate(
                                DestinasiDetailTask.createRoute(projectId = projId, taskId = taskId)
                            )
                        }
                    )
                }

                composable(DestinasiTimCrew.route) {
                    HalamanTimCrew(
                        onShowMessage = showMessage,
                        onAssignmentChanged = {
                            runCatching {
                                mainNavController.getBackStackEntry(DestinasiProyek.route)
                                    .savedStateHandle[KEY_SHOULD_REFRESH] = true
                            }
                        }
                    )
                }
                composable(DestinasiDokumentasiCrew.route) { entry ->
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanGaleriDokumentasi(
                        projectId = -1,
                        taskId = -1,
                        isSupervisor = false,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onOpenDetail = { projId, tId, docId ->
                            mainNavController.navigate(
                                DestinasiDetailDokumentasi.createRoute(
                                    projectId = projId,
                                    taskId = tId,
                                    docId = docId
                                )
                            )
                        },
                        onUploadNew = null
                    )
                }
                composable(DestinasiVerifikasi.route) { entry ->
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanVerifikasi(
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onOpenDetail = { projId, tId, docId ->
                            mainNavController.navigate(
                                DestinasiDetailDokumentasi.createRoute(
                                    projectId = projId,
                                    taskId = tId,
                                    docId = docId
                                )
                            )
                        },
                        onReviewChanged = {
                            runCatching {
                                mainNavController.getBackStackEntry(DestinasiProyek.route)
                                    .savedStateHandle[KEY_SHOULD_REFRESH] = true
                            }
                            runCatching {
                                mainNavController.getBackStackEntry(DestinasiLaporan.route)
                                    .savedStateHandle[KEY_SHOULD_REFRESH] = true
                            }
                        },
                        onShowMessage = showMessage
                    )
                }
                composable(DestinasiLaporan.route) { entry ->
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanLaporan(
                        initialProjectId = -1,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onShowMessage = showMessage
                    )
                }
                composable(
                    route = DestinasiLaporanProyek.route,
                    arguments = listOf(
                        navArgument(DestinasiLaporanProyek.ARG_PROJECT_ID) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val projectId = entry.arguments?.getInt(DestinasiLaporanProyek.ARG_PROJECT_ID) ?: -1
                    val shouldRefresh by entry.savedStateHandle
                        .getStateFlow(KEY_SHOULD_REFRESH, false)
                        .collectAsState()
                    HalamanLaporan(
                        initialProjectId = projectId,
                        refreshSignal = shouldRefresh,
                        onConsumeRefresh = {
                            entry.savedStateHandle[KEY_SHOULD_REFRESH] = false
                        },
                        onShowMessage = showMessage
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

        if (!isSupervisor && !isSubScreen) {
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
