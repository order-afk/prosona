package app.dinle.qa

import app.dinle.data.AppLanguage

/** How many languages the interface is in. A new one is counted here on purpose. */
internal const val UI_LANGUAGES: Int = 26

/** The languages Android lays the interface out from right to left in. */
internal val AppLanguage.isRtl: Boolean get() = this == AppLanguage.AR || this == AppLanguage.UR
