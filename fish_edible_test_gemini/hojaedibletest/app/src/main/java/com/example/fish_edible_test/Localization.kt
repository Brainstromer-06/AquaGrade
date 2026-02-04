package com.example.fish_edible_test

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage { ENGLISH, HINDI, MARATHI }

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalLanguageUpdater = staticCompositionLocalOf<(AppLanguage) -> Unit> { {} }

fun localizedText(language: AppLanguage, english: String, hindi: String, marathi: String): String {
    return when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.HINDI -> hindi
        AppLanguage.MARATHI -> marathi
    }
}

@Composable
fun rememberTranslator(): (String, String, String) -> String {
    val language = LocalAppLanguage.current
    return remember(language) {
        { en: String, hi: String, mr: String -> localizedText(language, en, hi, mr) }
    }
}

