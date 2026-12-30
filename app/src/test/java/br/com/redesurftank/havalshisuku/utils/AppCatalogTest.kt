package br.com.redesurftank.havalshisuku.utils

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCatalogTest {

    private fun entry(extra: String = "") =
            """[{"appName":"Radio","appVersion":"1.4.6","appPackageName":"a.b","appLink":"https://x/y.apk"$extra}]"""

    @Test
    fun readsTheOptionalIconAndHash() {
        val app = AppCatalog.parse(entry(""","appIcon":"https://x/i.png","appSha256":"AB12"""")).single()
        assertEquals("Radio", app.name)
        assertEquals("1.4.6", app.version)
        assertEquals("a.b", app.packageName)
        assertEquals("https://x/y.apk", app.link)
        assertEquals("https://x/i.png", app.iconUrl)
        assertEquals("AB12", app.sha256)
    }

    @Test
    fun oldFormatWithoutHashStillLoads() {
        val plain = AppCatalog.parse(entry()).single()
        assertNull(plain.iconUrl)
        assertNull(plain.sha256)
        val nulls = AppCatalog.parse(entry(""","appIcon":"null","appSha256":null""")).single()
        assertNull(nulls.iconUrl)
        assertNull(nulls.sha256)
    }

    @Test
    fun aDownloadIsRefusedOnlyWhenTheCatalogHashDiffers() {
        val part = File.createTempFile("app", ".part")
        try {
            part.writeText("apk-bytes")
            val hash = ImpulseHomeUpdater.sha256Hex(part)
            fun accepted(extra: String) =
                    SessionApkCache.matches(part, AppCatalog.parse(entry(extra)).single().sha256)
            assertTrue(accepted(""","appSha256":"$hash""""))
            assertFalse(accepted(""","appSha256":"${"0".repeat(64)}""""))
            assertTrue(accepted(""))
        } finally {
            part.delete()
        }
    }
}
