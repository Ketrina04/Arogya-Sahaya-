package com.mindmatrix.arogyaSahaya.ui

sealed class Screen(val route: String) {
    object Home        : Screen("home")
    object Profile     : Screen("profile")
    object Medications : Screen("medications")
    object AddMed      : Screen("add_medication")
    object VitalLog    : Screen("vital_log")
    object VitalChart  : Screen("vital_chart")
    object ASHAConnect : Screen("asha_connect")
    object SOS         : Screen("sos")
}
