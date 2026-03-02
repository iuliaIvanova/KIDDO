package com.example.parentingsupport.navigation

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register" // (îl poți lăsa, dar nu-l mai folosim)
    const val HOME = "home"
    const val RESET_PASSWORD = "reset_password"

    // ✅ Register flow (3 pași)
    const val REGISTER_NAME = "register_name"
    const val REGISTER_PHONE = "register_phone"
    const val REGISTER_EMAIL = "register_email"
    const val REGISTER_PROFILE = "register_profile"
}