package app.scamlens.android.ui.shell

import androidx.annotation.StringRes
import app.scamlens.android.R

enum class AppDestination(
    @StringRes val labelRes: Int,
    @StringRes val contentDescriptionRes: Int,
    val badgeLetter: String,
) {
    Home(R.string.nav_home, R.string.nav_home_cd, "H"),
    Check(R.string.nav_check, R.string.nav_check_cd, "C"),
    History(R.string.nav_history, R.string.nav_history_cd, "L"),
    Settings(R.string.nav_settings, R.string.nav_settings_cd, "S"),
}
