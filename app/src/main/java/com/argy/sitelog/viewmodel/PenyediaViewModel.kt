package com.argy.sitelog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.argy.sitelog.modeldata.UserSession
import com.argy.sitelog.repositori.AplikasiSiteLog
import com.argy.sitelog.repositori.RepositoryAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class SessionUiState {
    data object Loading : SessionUiState()
    data object Unauthenticated : SessionUiState()
    data class Authenticated(val session: UserSession) : SessionUiState()
}

class SessionViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    val sessionState: StateFlow<SessionUiState> = repositoryAuth.sessionFlow
        .map { session ->
            if (session != null && session.isLoggedIn) {
                SessionUiState.Authenticated(session)
            } else {
                SessionUiState.Unauthenticated
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SessionUiState.Loading
        )

    val sessionExpiredFlow = repositoryAuth.sessionExpiredFlow

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    fun logout(onComplete: () -> Unit = {}) {
        if (_isLoggingOut.value) return
        viewModelScope.launch {
            _isLoggingOut.value = true
            repositoryAuth.logout()
            _isLoggingOut.value = false
            onComplete()
        }
    }
}

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            SessionViewModel(aplikasiSiteLog().container.repositoryAuth)
        }
        initializer {
            LoginViewModel(aplikasiSiteLog().container.repositoryAuth)
        }
        initializer {
            RegisterViewModel(aplikasiSiteLog().container.repositoryAuth)
        }
        initializer {
            DaftarProyekViewModel(aplikasiSiteLog().container.repositoryProyek)
        }
        initializer {
            FormProyekViewModel(aplikasiSiteLog().container.repositoryProyek)
        }
        initializer {
            DetailProyekViewModel(
                aplikasiSiteLog().container.repositoryProyek,
                aplikasiSiteLog().container.repositoryTask
            )
        }
        initializer {
            FormTaskViewModel(
                aplikasiSiteLog().container.repositoryProyek,
                aplikasiSiteLog().container.repositoryTask
            )
        }
        initializer {
            DetailTaskViewModel(
                aplikasiSiteLog().container.repositoryProyek,
                aplikasiSiteLog().container.repositoryTask
            )
        }
        initializer {
            TugasCrewViewModel(aplikasiSiteLog().container.repositoryTask)
        }
        initializer {
            TimCrewViewModel(aplikasiSiteLog().container.repositoryCrew)
        }
        initializer {
            GaleriDokumentasiViewModel(
                aplikasiSiteLog().container.repositoryProyek,
                aplikasiSiteLog().container.repositoryDokumentasi
            )
        }
        initializer {
            UnggahDokumentasiViewModel(
                aplikasiSiteLog().container.repositoryProyek,
                aplikasiSiteLog().container.repositoryTask,
                aplikasiSiteLog().container.repositoryDokumentasi
            )
        }
        initializer {
            DetailDokumentasiViewModel(aplikasiSiteLog().container.repositoryDokumentasi)
        }
        initializer {
            VerifikasiViewModel(aplikasiSiteLog().container.repositoryVerifikasi)
        }
        initializer {
            LaporanViewModel(
                aplikasiSiteLog().container.repositoryProyek,
                aplikasiSiteLog().container.repositoryVerifikasi
            )
        }
    }
}

fun CreationExtras.aplikasiSiteLog(): AplikasiSiteLog =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiSiteLog)
