package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.GhostDatabase
import com.example.data.repository.LauncherRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
