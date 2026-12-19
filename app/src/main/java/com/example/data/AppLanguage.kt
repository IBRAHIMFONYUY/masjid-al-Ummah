package com.example.data

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortLabel: String,
    val isRtl: Boolean
) {
    SYSTEM("system", "System", "Auto", false),
    ENGLISH("en", "English", "EN", false),
    FRENCH("fr", "Français", "FR", false),
    ARABIC("ar", "العربية", "عر", true);

    val layoutDirection: LayoutDirection
        get() = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    fun resolveLocale(defaultLocale: Locale = Locale.getDefault()): Locale = when (this) {
        SYSTEM -> defaultLocale
        ENGLISH -> Locale.ENGLISH
        FRENCH -> Locale.FRENCH
        ARABIC -> Locale.Builder().setLanguage("ar").build()
    }

    fun resolveEffective(defaultLocale: Locale = Locale.getDefault()): AppLanguage = when (this) {
        ENGLISH -> ENGLISH
        FRENCH -> FRENCH
        ARABIC -> ARABIC
        SYSTEM -> when (defaultLocale.language.lowercase(Locale.ROOT)) {
            "fr" -> FRENCH
            "ar" -> ARABIC
            else -> ENGLISH
        }
    }

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalHostActivity = staticCompositionLocalOf<Activity?> { null }

@Composable
fun tr(en: String, fr: String, ar: String): String = when (LocalAppLanguage.current.resolveEffective()) {
    AppLanguage.FRENCH -> fr
    AppLanguage.ARABIC -> ar
    else -> en
}

fun trText(language: AppLanguage, en: String, fr: String, ar: String): String =
    when (language.resolveEffective()) {
        AppLanguage.FRENCH -> fr
        AppLanguage.ARABIC -> ar
        else -> en
    }

fun Context.createLocalizedContext(language: AppLanguage): Context {
    if (language == AppLanguage.SYSTEM) return this
    val locale = language.resolveLocale()
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}

