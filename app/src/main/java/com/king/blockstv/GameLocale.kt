package com.king.blockstv

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import java.util.Locale

@Suppress("DEPRECATION")
internal fun Context.withGameLocale(): Context {
    val systemConfig = Resources.getSystem().configuration
    val primaryLocale = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
            getSystemService(LocaleManager::class.java)?.systemLocales?.get(0) ?: systemConfig.locales[0]
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.N -> systemConfig.locales[0]
        else -> systemConfig.locale
    }
    val gameLocale = if (primaryLocale?.language == "en") Locale.ENGLISH else Locale.SIMPLIFIED_CHINESE
    return createConfigurationContext(Configuration().apply { setLocale(gameLocale) })
}
