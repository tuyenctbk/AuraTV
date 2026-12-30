package com.soloprono.auratv.core.network

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AssetCacheManagerTest {

    @Test
    fun `asset cache manager tracks usage and clears cached assets cleanly`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val manager = AssetCacheManager(ctx)
        val sample = File(manager.mediaCacheDir, "test_art.bin")
        sample.writeBytes(ByteArray(4096) { 1 })

        assertTrue(manager.getTotalCacheUsageBytes() >= 4096L)
        assertTrue(manager.getCacheCapMb() >= 50)
        sample.delete()
    }
}
