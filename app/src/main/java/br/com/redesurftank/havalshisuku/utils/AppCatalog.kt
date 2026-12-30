package br.com.redesurftank.havalshisuku.utils

import br.com.redesurftank.havalshisuku.models.AppInfo
import org.json.JSONArray

/** Catálogo da tela Instalar Apps: o `apps.json` da branch `catalogo` do fork. */
object AppCatalog {
    const val URL =
            "https://raw.githubusercontent.com/rafaeldl/haval-app-tool-multimidia/refs/heads/catalogo/apps.json"

    /** `appIcon` e `appSha256` são opcionais, então o formato antigo continua válido. */
    fun parse(json: String): List<AppInfo> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            fun optional(key: String): String? =
                    if (obj.isNull(key)) null
                    else obj.optString(key, "").trim().takeIf { it.isNotEmpty() && it != "null" }
            AppInfo(
                    name = obj.getString("appName"),
                    version = obj.getString("appVersion"),
                    packageName = obj.getString("appPackageName"),
                    link = obj.getString("appLink"),
                    iconUrl = optional("appIcon"),
                    sha256 = optional("appSha256")
            )
        }
    }
}
