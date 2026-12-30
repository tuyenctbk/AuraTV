package com.soloprono.auratv.feature.media

import com.soloprono.auratv.core.storage.SmbShareConfig
import com.soloprono.auratv.feature.media.data.MediaFileFilter
import com.soloprono.auratv.feature.media.data.SmbClientManager
import com.soloprono.auratv.feature.media.ui.formatMediaTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaHubTest {

    @Test
    fun `media file filter accepts video and audio formats and rejects non-media`() {
        assertTrue(MediaFileFilter.isPlayable("Dune.Part.Two.2160p.HEVC.mkv"))
        assertTrue(MediaFileFilter.isPlayable("demo.mp4"))
        assertTrue(MediaFileFilter.isPlayable("soundtrack.flac"))
        assertFalse(MediaFileFilter.isPlayable("readme.txt"))
        assertFalse(MediaFileFilter.isPlayable("archive.zip"))
    }

    @Test
    fun `formatMediaTime and SMB guest auth behave accurately`() {
        assertEquals("02:05", formatMediaTime(125_000L))
        assertEquals("1:01:05", formatMediaTime(3_665_000L))

        val smb = SmbClientManager()
        val guest = SmbShareConfig(displayName = "Guest", host = "192.168.1.2", shareName = "Public")
        assertTrue(smb.buildAuth(guest).isGuest)
    }
}
