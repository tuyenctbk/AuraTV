package com.soloprono.auratv.feature.ambient

import com.soloprono.auratv.feature.ambient.data.AmbientLandscapeCollection
import com.soloprono.auratv.feature.ambient.data.AmbientRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AmbientRepositoryTest {

    @Test
    fun `offline starter collection ships ready with zero remote dependencies`() {
        val repo = AmbientRepository()
        val offlineItems = repo.getCuratedCollection(AmbientLandscapeCollection.OFFLINE_STARTER)
        assertTrue(offlineItems.size >= 2)
        assertTrue(offlineItems.all { it.isOfflineStarter && it.offlineGradientColors.size >= 2 })
    }

    @Test
    fun `normalizeSparkline clamps points inside visual bounds`() {
        val repo = AmbientRepository()
        val points = repo.normalizeSparkline(listOf(100.0, 120.0, 90.0, 150.0, 140.0))
        assertEquals(5, points.size)
        assertTrue(points.all { it in 0.1f..0.9f })
        assertFalse(repo.getCuratedCollection(AmbientLandscapeCollection.MOUNTAINS).isEmpty())
    }
}
