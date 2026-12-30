package com.soloprono.auratv.core.storage

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CoreStorageTest {

    @Test
    fun `hub preferences clamps cache cap and persists shelf toggle`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = HubPreferences(ctx)
        prefs.setMediaCacheCapMb(10)
        assertEquals(50, prefs.load().mediaCacheCapMb)
        prefs.setMediaCacheCapMb(250)
        assertEquals(250, prefs.load().mediaCacheCapMb)
        prefs.setShowSoloPronoShelf(false)
        assertEquals(false, prefs.load().showSoloPronoShelf)
        prefs.setShowSoloPronoShelf(true)
        assertEquals(true, prefs.load().showSoloPronoShelf)
    }

    @Test
    fun `media resume store saves resume items and encrypted smb share credentials`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = MediaResumeStore(ctx)

        store.saveResumeItem(
            MediaResumeItem(
                mediaKey = "local:/movies/demo.mkv",
                title = "Demo Movie.mkv",
                uriOrPath = "/movies/demo.mkv",
                sourceKind = MediaSourceKind.LOCAL_USB,
                positionMs = 120_000L,
                durationMs = 600_000L,
                lastPlayedAt = 1735000000000L
            )
        )
        assertEquals(120_000L, store.getPositionMs("local:/movies/demo.mkv"))
        assertEquals(0.2f, store.getResumeItems().first().progressFraction, 0.01f)

        val share = SmbShareConfig(
            id = "nas-1",
            displayName = "Living Room NAS",
            host = "192.168.1.50",
            shareName = "Movies",
            username = "media",
            password = "secret-nas-password"
        )
        store.saveSmbShare(share)
        val loaded = store.getSmbShares().first { it.id == "nas-1" }
        assertEquals("192.168.1.50", loaded.host)
        assertEquals("secret-nas-password", loaded.password)

        store.deleteSmbShare("nas-1")
        assertTrue(store.getSmbShares().none { it.id == "nas-1" })
    }
}
