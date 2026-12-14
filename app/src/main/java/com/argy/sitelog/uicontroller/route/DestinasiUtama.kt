package com.argy.sitelog.uicontroller.route

object DestinasiProyek : DestinasiNavigasi {
    override val route: String = "proyek"
    override val title: String = "Daftar Proyek"
}

object DestinasiTugasCrew : DestinasiNavigasi {
    override val route: String = "tugas_crew"
    override val title: String = "Tugas Saya"
}

object DestinasiTimCrew : DestinasiNavigasi {
    override val route: String = "tim_crew"
    override val title: String = "Tim Lapangan & PIC"
}

object DestinasiDokumentasiCrew : DestinasiNavigasi {
    override val route: String = "dokumentasi_crew"
    override val title: String = "Dokumentasi"
}

object DestinasiVerifikasi : DestinasiNavigasi {
    override val route: String = "verifikasi"
    override val title: String = "Verifikasi Dokumentasi"
}

object DestinasiLaporan : DestinasiNavigasi {
    override val route: String = "laporan"
    override val title: String = "Rekap Laporan Proyek"
}

object DestinasiProfil : DestinasiNavigasi {
    override val route: String = "profil"
    override val title: String = "Profil Akun"
}
