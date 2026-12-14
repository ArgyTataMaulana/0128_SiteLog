package com.argy.sitelog.uicontroller.route

import com.argy.sitelog.R

object DestinasiProyek : DestinasiNavigasi {
    override val route: String = "proyek"
    override val titleRes: Int = R.string.title_daftar_proyek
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

object DestinasiVerifikasi : DestinasiNavigasi {
    override val route: String = "verifikasi"
    override val titleRes: Int = R.string.title_verifikasi
}

object DestinasiLaporan : DestinasiNavigasi {
    override val route: String = "laporan"
    override val titleRes: Int = R.string.title_laporan
}

object DestinasiProfil : DestinasiNavigasi {
    override val route: String = "profil"
    override val titleRes: Int = R.string.title_profil
}
