package br.com.redesurftank.havalshisuku.models

data class AppInfo(
    val name: String,
    val version: String,
    val packageName: String,
    val link: String,
    val iconUrl: String? = null,
    /** SHA-256 esperado do APK. Sem ele, o download não é conferido. */
    val sha256: String? = null
)