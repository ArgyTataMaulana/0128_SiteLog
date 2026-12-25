package com.argy.sitelog.repositori

import android.app.Application
import android.content.Context
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.argy.sitelog.apiservice.AuthInterceptor
import com.argy.sitelog.apiservice.AuthRefreshApi
import com.argy.sitelog.apiservice.ServiceApiSiteLog
import com.argy.sitelog.apiservice.TokenAuthenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val tokenManager: TokenManager
    val okHttpClient: OkHttpClient
    val serviceApiSiteLog: ServiceApiSiteLog
    val repositoryAuth: RepositoryAuth
    val repositoryProyek: RepositoryProyek
    val repositoryTask: RepositoryTask
    val repositoryCrew: RepositoryCrew
    val repositoryDokumentasi: RepositoryDokumentasi
    val repositoryVerifikasi: RepositoryVerifikasi
}

class DefaultContainerApp(context: Context) : ContainerApp {

    override val tokenManager: TokenManager = TokenManager(context.applicationContext)

    private val safeLoggingInterceptor: HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        // Hanya mencatat metode/URL/status tanpa isi token (NFR-SEC-07)
        level = HttpLoggingInterceptor.Level.BASIC
        redactHeader("Authorization")
    }

    private val refreshClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(safeLoggingInterceptor)
        .build()

    private val authRefreshApi: AuthRefreshApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(refreshClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AuthRefreshApi::class.java)

    override val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(tokenManager, authRefreshApi))
        .addInterceptor(safeLoggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    override val serviceApiSiteLog: ServiceApiSiteLog by lazy {
        retrofit.create(ServiceApiSiteLog::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        NetworkRepositoryAuth(serviceApiSiteLog, tokenManager)
    }

    override val repositoryProyek: RepositoryProyek by lazy {
        NetworkRepositoryProyek(serviceApiSiteLog)
    }

    override val repositoryTask: RepositoryTask by lazy {
        NetworkRepositoryTask(serviceApiSiteLog)
    }

    override val repositoryCrew: RepositoryCrew by lazy {
        NetworkRepositoryCrew(serviceApiSiteLog)
    }

    override val repositoryDokumentasi: RepositoryDokumentasi by lazy {
        NetworkRepositoryDokumentasi(serviceApiSiteLog)
    }

    override val repositoryVerifikasi: RepositoryVerifikasi by lazy {
        NetworkRepositoryVerifikasi(serviceApiSiteLog)
    }

    companion object {
        // Emulator Android Studio: http://10.0.2.2:8000/api/
        // HP fisik via USB (adb reverse tcp:8000 tcp:8000): http://127.0.0.1:8000/api/
        const val BASE_URL = "http://10.0.2.2:8000/api/"
        private const val TIMEOUT_SECONDS = 30L
    }
}

class AplikasiSiteLog : Application(), ImageLoaderFactory {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient { container.okHttpClient }
            .crossfade(true)
            .build()
    }
}
