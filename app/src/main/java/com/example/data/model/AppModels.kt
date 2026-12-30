package com.example.data.model

import com.google.mlkit.nl.translate.TranslateLanguage

enum class TranslationMode(val label: String, val description: String) {
  AUTOMATIC("Automatic", "Uses online when available, falls back to on-device ML Kit"),
  ONLINE("Online", "Fast cloud translation via Googletrans-compatible interface"),
  OFFLINE("Offline", "Private on-device translation using downloaded ML Kit models")
}

enum class TranslationEngine(val id: String, val displayLabel: String, val shortLabel: String) {
  ML_KIT_OFFLINE("mlkit_offline", "On-Device • ML Kit", "ML Kit"),
  GOOGLETRANS_ONLINE("googletrans_online", "Online • Googletrans", "Online")
}

enum class ThemeMode(val label: String) {
  DARK("Dark"),
  LIGHT("Light"),
  SYSTEM("System default")
}

enum class FontSizeScale(val label: String, val factor: Float) {
  SMALL("Compact", 0.90f),
  NORMAL("Default", 1.00f),
  LARGE("Large", 1.15f)
}

enum class ModelStatus {
  NOT_DOWNLOADED,
  DOWNLOADING,
  DOWNLOADED,
  DELETING,
  FAILED,
  UNSUPPORTED
}

data class LanguageModelState(
  val language: LanguageInfo,
  val status: ModelStatus = ModelStatus.NOT_DOWNLOADED,
  val progress: Float = 0f,
  val errorMessage: String? = null
)

data class LanguageInfo(
  val code: String,
  val name: String,
  val nativeName: String,
  val mlKitTag: String? = null,
  val approxSizeMb: Int = 30
) {
  val isOfflineSupported: Boolean get() = mlKitTag != null
}

data class UserPreferences(
  val onboardingCompleted: Boolean = false,
  val appLanguage: String = "en",
  val defaultSourceLang: String = "auto",
  val defaultTargetLang: String = "es",
  val translationMode: TranslationMode = TranslationMode.AUTOMATIC,
  val autoDetectLanguage: Boolean = true,
  val autoSaveHistory: Boolean = true,
  val requireWifiForModels: Boolean = false,
  val themeMode: ThemeMode = ThemeMode.DARK,
  val dynamicColors: Boolean = false,
  val fontSizeScale: FontSizeScale = FontSizeScale.NORMAL,
  val animationsEnabled: Boolean = true,
  val ttsSpeed: Float = 1.0f,
  val ttsPitch: Float = 1.0f,
  val ttsVoiceName: String = "",
  val speechLanguage: String = "auto"
)

data class TranslationResult(
  val sourceText: String,
  val translatedText: String,
  val sourceLangCode: String,
  val detectedLangCode: String?,
  val targetLangCode: String,
  val engine: TranslationEngine
)

object SupportedLanguages {
  val AUTO = LanguageInfo(code = "auto", name = "Detect language", nativeName = "Auto")

  val ALL: List<LanguageInfo> = listOf(
    LanguageInfo("en", "English", "English", TranslateLanguage.ENGLISH, 30),
    LanguageInfo("bn", "Bengali", "বাংলা", TranslateLanguage.BENGALI, 34),
    LanguageInfo("es", "Spanish", "Español", TranslateLanguage.SPANISH, 30),
    LanguageInfo("fr", "French", "Français", TranslateLanguage.FRENCH, 32),
    LanguageInfo("de", "German", "Deutsch", TranslateLanguage.GERMAN, 31),
    LanguageInfo("ja", "Japanese", "日本語", TranslateLanguage.JAPANESE, 36),
    LanguageInfo("ko", "Korean", "한국어", TranslateLanguage.KOREAN, 33),
    LanguageInfo("zh", "Chinese", "中文", TranslateLanguage.CHINESE, 38),
    LanguageInfo("hi", "Hindi", "हिन्दी", TranslateLanguage.HINDI, 32),
    LanguageInfo("ar", "Arabic", "العربية", TranslateLanguage.ARABIC, 33),
    LanguageInfo("pt", "Portuguese", "Português", TranslateLanguage.PORTUGUESE, 30),
    LanguageInfo("ru", "Russian", "Русский", TranslateLanguage.RUSSIAN, 32),
    LanguageInfo("it", "Italian", "Italiano", TranslateLanguage.ITALIAN, 30),
    LanguageInfo("tr", "Turkish", "Türkçe", TranslateLanguage.TURKISH, 30),
    LanguageInfo("nl", "Dutch", "Nederlands", TranslateLanguage.DUTCH, 30),
    LanguageInfo("pl", "Polish", "Polski", TranslateLanguage.POLISH, 30),
    LanguageInfo("vi", "Vietnamese", "Tiếng Việt", TranslateLanguage.VIETNAMESE, 31),
    LanguageInfo("th", "Thai", "ไทย", TranslateLanguage.THAI, 31),
    LanguageInfo("id", "Indonesian", "Bahasa Indonesia", TranslateLanguage.INDONESIAN, 29),
    LanguageInfo("ms", "Malay", "Bahasa Melayu", TranslateLanguage.MALAY, 29),
    LanguageInfo("ur", "Urdu", "اردو", TranslateLanguage.URDU, 32),
    LanguageInfo("fa", "Persian", "فارسی", TranslateLanguage.PERSIAN, 32),
    LanguageInfo("ta", "Tamil", "தமிழ்", TranslateLanguage.TAMIL, 34),
    LanguageInfo("te", "Telugu", "తెలుగు", TranslateLanguage.TELUGU, 34),
    LanguageInfo("mr", "Marathi", "मराठी", TranslateLanguage.MARATHI, 33),
    LanguageInfo("gu", "Gujarati", "ગુજરાતી", TranslateLanguage.GUJARATI, 33),
    LanguageInfo("kn", "Kannada", "ಕನ್ನಡ", TranslateLanguage.KANNADA, 33),
    LanguageInfo("sv", "Swedish", "Svenska", TranslateLanguage.SWEDISH, 29),
    LanguageInfo("no", "Norwegian", "Norsk", TranslateLanguage.NORWEGIAN, 29),
    LanguageInfo("da", "Danish", "Dansk", TranslateLanguage.DANISH, 29),
    LanguageInfo("fi", "Finnish", "Suomi", TranslateLanguage.FINNISH, 29),
    LanguageInfo("cs", "Czech", "Čeština", TranslateLanguage.CZECH, 30),
    LanguageInfo("sk", "Slovak", "Slovenčina", TranslateLanguage.SLOVAK, 29),
    LanguageInfo("uk", "Ukrainian", "Українська", TranslateLanguage.UKRAINIAN, 32),
    LanguageInfo("el", "Greek", "Ελληνικά", TranslateLanguage.GREEK, 31),
    LanguageInfo("he", "Hebrew", "עברית", TranslateLanguage.HEBREW, 30),
    LanguageInfo("ro", "Romanian", "Română", TranslateLanguage.ROMANIAN, 30),
    LanguageInfo("hu", "Hungarian", "Magyar", TranslateLanguage.HUNGARIAN, 30),
    LanguageInfo("bg", "Bulgarian", "Български", TranslateLanguage.BULGARIAN, 30),
    LanguageInfo("hr", "Croatian", "Hrvatski", TranslateLanguage.CROATIAN, 29),
    LanguageInfo("ca", "Catalan", "Català", TranslateLanguage.CATALAN, 29),
    LanguageInfo("tl", "Tagalog", "Tagalog", TranslateLanguage.TAGALOG, 29),
    LanguageInfo("sw", "Swahili", "Kiswahili", TranslateLanguage.SWAHILI, 28),
    LanguageInfo("af", "Afrikaans", "Afrikaans", TranslateLanguage.AFRIKAANS, 28),
    LanguageInfo("sq", "Albanian", "Shqip", TranslateLanguage.ALBANIAN, 28),
    LanguageInfo("be", "Belarusian", "Беларуская", TranslateLanguage.BELARUSIAN, 30),
    LanguageInfo("eo", "Esperanto", "Esperanto", TranslateLanguage.ESPERANTO, 27),
    LanguageInfo("et", "Estonian", "Eesti", TranslateLanguage.ESTONIAN, 29),
    LanguageInfo("gl", "Galician", "Galego", TranslateLanguage.GALICIAN, 29),
    LanguageInfo("ka", "Georgian", "ქართული", TranslateLanguage.GEORGIAN, 31),
    LanguageInfo("ht", "Haitian Creole", "Kreyòl", TranslateLanguage.HAITIAN_CREOLE, 28),
    LanguageInfo("is", "Icelandic", "Íslenska", TranslateLanguage.ICELANDIC, 29),
    LanguageInfo("ga", "Irish", "Gaeilge", TranslateLanguage.IRISH, 29),
    LanguageInfo("lv", "Latvian", "Latviešu", TranslateLanguage.LATVIAN, 29),
    LanguageInfo("lt", "Lithuanian", "Lietuvių", TranslateLanguage.LITHUANIAN, 29),
    LanguageInfo("mk", "Macedonian", "Македонски", TranslateLanguage.MACEDONIAN, 30),
    LanguageInfo("mt", "Maltese", "Malti", TranslateLanguage.MALTESE, 28),
    LanguageInfo("sl", "Slovenian", "Slovenščina", TranslateLanguage.SLOVENIAN, 29),
    LanguageInfo("cy", "Welsh", "Cymraeg", TranslateLanguage.WELSH, 29),
    // Online-only languages to demonstrate UNSUPPORTED state transparently in Offline Manager
    LanguageInfo("ne", "Nepali", "नेपाली", null, 0),
    LanguageInfo("si", "Sinhala", "සිංහල", null, 0),
    LanguageInfo("pa", "Punjabi", "ਪੰਜਾਬੀ", null, 0),
    LanguageInfo("my", "Burmese", "မြန်မာ", null, 0),
    LanguageInfo("km", "Khmer", "ខ្មែរ", null, 0)
  )

  val APP_UI_LANGUAGES: List<LanguageInfo> = listOf(
    LanguageInfo("en", "English", "English", TranslateLanguage.ENGLISH, 30),
    LanguageInfo("bn", "Bengali", "বাংলা", TranslateLanguage.BENGALI, 34),
    LanguageInfo("es", "Spanish", "Español", TranslateLanguage.SPANISH, 30),
    LanguageInfo("fr", "French", "Français", TranslateLanguage.FRENCH, 32),
    LanguageInfo("de", "German", "Deutsch", TranslateLanguage.GERMAN, 31),
    LanguageInfo("hi", "Hindi", "हिन्दी", TranslateLanguage.HINDI, 32),
    LanguageInfo("ar", "Arabic", "العربية", TranslateLanguage.ARABIC, 33)
  )

  private val byCode = (ALL + AUTO).associateBy { it.code }

  fun findByCode(code: String): LanguageInfo =
    byCode[code.lowercase()] ?: LanguageInfo(code, code.uppercase(), code, null, 0)

  fun offlineSupported(): List<LanguageInfo> = ALL.filter { it.isOfflineSupported }
}
