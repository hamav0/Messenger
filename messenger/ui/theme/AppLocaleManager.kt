package com.hamav.messenger.ui.theme

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import com.hamav.messenger.R

enum class AppLanguage(val tag: String, val labelResId: Int) {
    SYSTEM("", R.string.systemLang),
    RUSSIAN("ru", R.string.russian),
    ENGLISH("en", R.string.english)
}

object AppLocaleManager {
    fun getCurrentLanguage(context: Context): AppLanguage {
        val localeManager = context.getSystemService(LocaleManager::class.java)
        val currentLocales = localeManager.applicationLocales
        if (currentLocales.isEmpty) return AppLanguage.SYSTEM

        val langTag = currentLocales[0]?.language ?: ""
        return AppLanguage.entries.find { it.tag == langTag } ?: AppLanguage.SYSTEM
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        val localeManager = context.getSystemService(LocaleManager::class.java)
        localeManager.applicationLocales = if (language == AppLanguage.SYSTEM) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(language.tag)
        }
    }
}
