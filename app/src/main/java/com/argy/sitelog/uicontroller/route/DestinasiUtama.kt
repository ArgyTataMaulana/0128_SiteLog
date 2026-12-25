package com.argy.sitelog.uicontroller.route

import com.argy.sitelog.R

object DestinasiProyek : DestinasiNavigasi {
    override val route: String = "proyek"
    override val titleRes: Int = R.string.title_daftar_proyek
}

object DestinasiFormProyek : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    override val route: String = "proyek_form?$ARG_PROJECT_ID={$ARG_PROJECT_ID}"
    override val titleRes: Int = R.string.title_tambah_proyek

    fun createRoute(projectId: Int = -1): String = "proyek_form?$ARG_PROJECT_ID=$projectId"
}

object DestinasiDetailProyek : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    override val route: String = "proyek_detail/{$ARG_PROJECT_ID}"
    override val titleRes: Int = R.string.title_detail_proyek

    fun createRoute(projectId: Int): String = "proyek_detail/$projectId"
}

object DestinasiFormTask : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    const val ARG_TASK_ID = "taskId"
    override val route: String = "task_form/{$ARG_PROJECT_ID}?$ARG_TASK_ID={$ARG_TASK_ID}"
    override val titleRes: Int = R.string.title_tambah_task

    fun createRoute(projectId: Int, taskId: Int = -1): String =
        "task_form/$projectId?$ARG_TASK_ID=$taskId"
}

object DestinasiDetailTask : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    const val ARG_TASK_ID = "taskId"
    override val route: String = "task_detail/{$ARG_PROJECT_ID}/{$ARG_TASK_ID}"
    override val titleRes: Int = R.string.title_detail_task

    fun createRoute(projectId: Int, taskId: Int): String = "task_detail/$projectId/$taskId"
}

object DestinasiTugasCrew : DestinasiNavigasi {
    override val route: String = "tugas_crew"
    override val titleRes: Int = R.string.title_tugas_saya
}

object DestinasiTimCrew : DestinasiNavigasi {
    override val route: String = "tim_crew"
    override val titleRes: Int = R.string.title_tim_crew
}

object DestinasiDokumentasiCrew : DestinasiNavigasi {
    override val route: String = "dokumentasi_crew"
    override val titleRes: Int = R.string.title_dokumentasi
}

object DestinasiGaleriTask : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    const val ARG_TASK_ID = "taskId"
    override val route: String = "doc_galeri/{$ARG_PROJECT_ID}/{$ARG_TASK_ID}"
    override val titleRes: Int = R.string.title_dokumentasi

    fun createRoute(projectId: Int, taskId: Int): String = "doc_galeri/$projectId/$taskId"
}

object DestinasiUnggahDokumentasi : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    const val ARG_TASK_ID = "taskId"
    const val ARG_MODE = "mode"
    override val route: String =
        "doc_unggah?$ARG_PROJECT_ID={$ARG_PROJECT_ID}&$ARG_TASK_ID={$ARG_TASK_ID}&$ARG_MODE={$ARG_MODE}"
    override val titleRes: Int = R.string.title_unggah_dokumentasi

    fun createRoute(projectId: Int = -1, taskId: Int = -1, mode: String = "default"): String =
        "doc_unggah?$ARG_PROJECT_ID=$projectId&$ARG_TASK_ID=$taskId&$ARG_MODE=$mode"
}

object DestinasiDetailDokumentasi : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    const val ARG_TASK_ID = "taskId"
    const val ARG_DOC_ID = "docId"
    override val route: String = "doc_detail/{$ARG_PROJECT_ID}/{$ARG_TASK_ID}/{$ARG_DOC_ID}"
    override val titleRes: Int = R.string.title_detail_dokumentasi

    fun createRoute(projectId: Int, taskId: Int, docId: Int): String =
        "doc_detail/$projectId/$taskId/$docId"
}

object DestinasiVerifikasi : DestinasiNavigasi {
    override val route: String = "verifikasi"
    override val titleRes: Int = R.string.title_verifikasi
}

object DestinasiLaporan : DestinasiNavigasi {
    override val route: String = "laporan"
    override val titleRes: Int = R.string.title_laporan
}

object DestinasiLaporanProyek : DestinasiNavigasi {
    const val ARG_PROJECT_ID = "projectId"
    override val route: String = "laporan_proyek/{$ARG_PROJECT_ID}"
    override val titleRes: Int = R.string.title_laporan

    fun createRoute(projectId: Int): String = "laporan_proyek/$projectId"
}

object DestinasiProfil : DestinasiNavigasi {
    override val route: String = "profil"
    override val titleRes: Int = R.string.title_profil
}
