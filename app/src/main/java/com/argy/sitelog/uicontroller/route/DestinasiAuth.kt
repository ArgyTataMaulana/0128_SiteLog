package com.argy.sitelog.uicontroller.route

import com.argy.sitelog.R

object DestinasiLogin : DestinasiNavigasi {
    override val route: String = "login"
    override val titleRes: Int = R.string.login
}

object DestinasiRegister : DestinasiNavigasi {
    override val route: String = "register"
    override val titleRes: Int = R.string.judul_register
}
