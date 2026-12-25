package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AppMetadataEntity
import com.example.data.db.GhostDatabase
import com.example.data.model.AppType
import com.example.data.repository.LauncherRepository
import com.example.util.VaultSecurity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LauncherRepositoryTest {

    private lateinit var context: Context
    private lateinit var db: GhostDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, GhostDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `appsFlow handles null icon banner and missing custom banner without crashing`() = runBlocking {
        val shadowPm = shadowOf(context.packageManager)

        val leanbackResolve = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = "com.test.tvapp"
                name = "com.test.tvapp.MainActivity"
                applicationInfo = ApplicationInfo().apply {
                    packageName = "com.test.tvapp"
                    flags = 0
                }
            }
            nonLocalizedLabel = "Test TV App"
        }

        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        shadowPm.addResolveInfoForIntent(leanbackIntent, leanbackResolve)

        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())
        val apps = repo.appsFlow.first()

        assertEquals(1, apps.size)
        assertEquals("com.test.tvapp", apps[0].packageName)
        assertNull(apps[0].customBannerPath)
        assertNull(apps[0].bannerDrawable)
    }

    @Test
    fun `saveAppDisplayOrders persists custom order across existing and new metadata`() = runBlocking {
        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())
        db.appDao().insertOrUpdate(
            AppMetadataEntity(
                packageName = "com.alpha",
                customTitle = "Alpha TV",
                category = "Favorites"
            )
        )

        repo.saveAppDisplayOrders(listOf("com.beta", "com.alpha", "com.gamma"))

        val beta = db.appDao().getMetadata("com.beta")
        val alpha = db.appDao().getMetadata("com.alpha")
        val gamma = db.appDao().getMetadata("com.gamma")

        assertEquals(0, beta?.displayOrder)
        assertEquals(1, alpha?.displayOrder)
        assertEquals("Alpha TV", alpha?.customTitle)
        assertEquals("Favorites", alpha?.category)
        assertEquals(2, gamma?.displayOrder)
    }

    @Test
    fun `setAppCustomTitle and renameCategory update metadata and categoriesOrder`() = runBlocking {
        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())
        val initial = repo.getSettings().copy(categoriesOrder = "Favorites,Anime,Tools")
        repo.updateSettings(initial)

        repo.setAppCategory("com.demo.stream", "Anime")
        repo.setAppCustomTitle("com.demo.stream", "  Demo Cinema  ")
        repo.renameCategory("Anime", "Cartoons")

        val meta = db.appDao().getMetadata("com.demo.stream")
        assertEquals("Demo Cinema", meta?.customTitle)
        assertEquals("Cartoons", meta?.category)
        assertEquals("Favorites,Cartoons,Tools", repo.getSettings().categoriesOrder)

        repo.setAppCustomTitle("com.demo.stream", "   ")
        assertNull(db.appDao().getMetadata("com.demo.stream")?.customTitle)
    }

    @Test
    fun `resetAllLaunchStats clears counts and timestamps while preserving custom metadata`() = runBlocking {
        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())
        db.appDao().insertOrUpdate(
            AppMetadataEntity(
                packageName = "com.kept.app",
                customTitle = "Pinned Cinema",
                category = "Favorites",
                fastLaunchKey = 3,
                displayOrder = 4,
                launchCount = 19,
                lastLaunchedTime = 1730000000000L
            )
        )

        repo.resetAllLaunchStats()

        val meta = db.appDao().getMetadata("com.kept.app")
        assertEquals(0, meta?.launchCount)
        assertEquals(0L, meta?.lastLaunchedTime)
        assertEquals("Pinned Cinema", meta?.customTitle)
        assertEquals("Favorites", meta?.category)
        assertEquals(3, meta?.fastLaunchKey)
        assertEquals(4, meta?.displayOrder)
    }

    @Test
    fun `export and import config json roundtrip preserves full settings and app metadata`() = runBlocking {
        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())
        val pinHash = VaultSecurity.hashPin("7890")
        val initial = repo.getSettings().copy(
            columnsCount = 6,
            cardRatio = "1:1",
            showLabels = false,
            accentColorHex = "#38BDF8",
            vaultPinHash = pinHash,
            vaultSequence = "UP,DOWN,RIGHT,LEFT",
            use24HourClock = false,
            showSpotlightBanner = false,
            screensaverStyle = "AMBIENT_RING",
            screensaverWallpaperTint = true,
            showNetworkWidget = false,
            autoHideSideloaded = true,
            sortOrder = "CUSTOM",
            showAppBadges = false,
            showQuickLaunchRow = false,
            pinnedSpotlightPackage = "com.example.media",
            startupAppPackage = "com.example.media",
            isGuestModeEnabled = true,
            focusClickSoundEnabled = true,
            nightDimEnabled = true,
            nightDimStartHour = 21,
            nightDimEndHour = 5,
            layoutMode = "ROWS",
            overscanMarginDp = 16
        )
        repo.updateSettings(initial)

        val appMeta = AppMetadataEntity(
            packageName = "com.example.media",
            customBannerPath = "/sdcard/AuraTV/media.png",
            customTitle = "Media Hub",
            category = "Favorites",
            isHidden = true,
            fastLaunchKey = 7,
            displayOrder = 2,
            launchCount = 12,
            lastLaunchedTime = 1735000000000L,
            isGuestApproved = true,
            shortcutUrl = "https://app.plex.tv"
        )
        db.appDao().insertOrUpdate(appMeta)

        val json = repo.exportBackupJson(emptyList(), initial)

        // Overwrite DB with defaults before restoring
        repo.updateSettings(
            initial.copy(
                columnsCount = 4,
                cardRatio = "16:9",
                showLabels = true,
                accentColorHex = "#D0BCFF",
                vaultPinHash = "",
                vaultSequence = "UP,UP,DOWN,LEFT",
                use24HourClock = true,
                showSpotlightBanner = true,
                screensaverStyle = "DIGITAL",
                screensaverWallpaperTint = false,
                showNetworkWidget = true,
                autoHideSideloaded = false,
                sortOrder = "ALPHABETICAL",
                showAppBadges = true,
                showQuickLaunchRow = true,
                pinnedSpotlightPackage = "",
                startupAppPackage = "",
                isGuestModeEnabled = false,
                focusClickSoundEnabled = false,
                nightDimEnabled = false,
                nightDimStartHour = 22,
                nightDimEndHour = 6,
                layoutMode = "GRID",
                overscanMarginDp = 0
            )
        )
        db.appDao().clearAll()

        repo.importBackupJson(json)

        val restoredSettings = repo.getSettings()
        assertEquals(6, restoredSettings.columnsCount)
        assertEquals("1:1", restoredSettings.cardRatio)
        assertEquals(false, restoredSettings.showLabels)
        assertEquals("#38BDF8", restoredSettings.accentColorHex)
        assertEquals(pinHash, restoredSettings.vaultPinHash)
        assertEquals("UP,DOWN,RIGHT,LEFT", restoredSettings.vaultSequence)
        assertEquals(false, restoredSettings.use24HourClock)
        assertEquals(false, restoredSettings.showSpotlightBanner)
        assertEquals("AMBIENT_RING", restoredSettings.screensaverStyle)
        assertEquals(true, restoredSettings.screensaverWallpaperTint)
        assertEquals(false, restoredSettings.showNetworkWidget)
        assertEquals(true, restoredSettings.autoHideSideloaded)
        assertEquals("CUSTOM", restoredSettings.sortOrder)
        assertEquals(false, restoredSettings.showAppBadges)
        assertEquals(false, restoredSettings.showQuickLaunchRow)
        assertEquals("com.example.media", restoredSettings.pinnedSpotlightPackage)
        assertEquals("com.example.media", restoredSettings.startupAppPackage)
        assertTrue(restoredSettings.isGuestModeEnabled)
        assertTrue(restoredSettings.focusClickSoundEnabled)
        assertTrue(restoredSettings.nightDimEnabled)
        assertEquals(21, restoredSettings.nightDimStartHour)
        assertEquals(5, restoredSettings.nightDimEndHour)
        assertEquals("ROWS", restoredSettings.layoutMode)
        assertEquals(16, restoredSettings.overscanMarginDp)

        val preview = repo.parseBackupPreview(json)
        assertTrue(preview.hasSettings)
        assertEquals(6, preview.columnsCount)
        assertEquals("1:1", preview.cardRatio)
        assertEquals("CUSTOM", preview.sortOrder)
        assertTrue(preview.hasCustomVaultPin)
        assertEquals("com.example.media", preview.startupAppPackage)
        assertEquals(1, preview.appsCount)
        assertEquals(1, preview.hiddenCount)
        assertEquals(1, preview.hotkeysCount)
        assertEquals(1, preview.customBannersCount)
        assertEquals(1, preview.customTitlesCount)

        val restoredApp = db.appDao().getMetadata("com.example.media")
        assertEquals("/sdcard/AuraTV/media.png", restoredApp?.customBannerPath)
        assertEquals("Media Hub", restoredApp?.customTitle)
        assertEquals("Favorites", restoredApp?.category)
        assertTrue(restoredApp?.isHidden == true)
        assertEquals(7, restoredApp?.fastLaunchKey)
        assertEquals(2, restoredApp?.displayOrder)
        assertEquals(12, restoredApp?.launchCount)
        assertEquals(1735000000000L, restoredApp?.lastLaunchedTime)
        assertTrue(restoredApp?.isGuestApproved == true)
        assertEquals("https://app.plex.tv", restoredApp?.shortcutUrl)
    }

    @Test
    fun `setAppGuestApproved and batch updates preserve other metadata`() = runBlocking {
        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())
        db.appDao().insertOrUpdate(
            AppMetadataEntity(
                packageName = "com.kids.tv",
                customTitle = "Kids Hub",
                category = "TV Apps"
            )
        )

        repo.setAppGuestApproved("com.kids.tv", true)
        repo.setAppsGuestApprovedBatch(listOf("com.kids.tv", "com.kids.games"), true)

        val kidsTv = db.appDao().getMetadata("com.kids.tv")
        val kidsGames = db.appDao().getMetadata("com.kids.games")
        assertTrue(kidsTv?.isGuestApproved == true)
        assertEquals("Kids Hub", kidsTv?.customTitle)
        assertEquals("TV Apps", kidsTv?.category)
        assertTrue(kidsGames?.isGuestApproved == true)

        repo.setAppsGuestApprovedBatch(listOf("com.kids.tv", "com.kids.games"), false)
        assertFalse(db.appDao().getMetadata("com.kids.tv")?.isGuestApproved == true)
        assertFalse(db.appDao().getMetadata("com.kids.games")?.isGuestApproved == true)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseBackupPreview rejects unrelated json objects`() = runBlocking {
        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())
        repo.parseBackupPreview("""{"hello":"world"}""")
        Unit
    }

    @Test
    fun `upsertWebShortcut and deleteWebShortcut emit WEB_SHORTCUT items and normalize urls`() = runBlocking {
        val repo = LauncherRepository(context, db.appDao(), db.settingsDao())

        assertEquals("https://app.plex.tv", repo.normalizeShortcutUrl("app.plex.tv"))
        assertEquals("http://192.168.1.50:8096", repo.normalizeShortcutUrl("192.168.1.50:8096"))

        val pkgId = repo.upsertWebShortcut(
            existingPackageName = null,
            title = "Plex Server",
            rawUrl = "app.plex.tv",
            category = "Media"
        )
        assertTrue(pkgId.startsWith("web_shortcut_"))

        val afterCreate = repo.appsFlow.first()
        val createdItem = afterCreate.firstOrNull { it.packageName == pkgId }
        assertEquals(AppType.WEB_SHORTCUT, createdItem?.appType)
        assertEquals("Plex Server", createdItem?.label)
        assertEquals("https://app.plex.tv", createdItem?.shortcutUrl)
        assertEquals("Media", createdItem?.category)

        repo.upsertWebShortcut(
            existingPackageName = pkgId,
            title = "Jellyfin Local",
            rawUrl = "192.168.1.50:8096",
            category = "Streaming"
        )

        val afterUpdate = repo.appsFlow.first()
        val updatedItem = afterUpdate.firstOrNull { it.packageName == pkgId }
        assertEquals("Jellyfin Local", updatedItem?.label)
        assertEquals("http://192.168.1.50:8096", updatedItem?.shortcutUrl)
        assertEquals("Streaming", updatedItem?.category)

        repo.deleteWebShortcut(pkgId)
        val afterDelete = repo.appsFlow.first()
        assertNull(afterDelete.firstOrNull { it.packageName == pkgId })
    }
}
