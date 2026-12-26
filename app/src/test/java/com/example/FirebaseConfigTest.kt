package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FirebaseConfigTest {

    @Test
    fun `google services generated resources are valid for mornshield`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val res = context.resources
        val pkg = context.packageName

        fun getResString(name: String): String {
            val id = res.getIdentifier(name, "string", pkg)
            assertTrue("Missing generated string resource: $name", id != 0)
            return res.getString(id)
        }

        val appId = getResString("google_app_id")
        val projectId = getResString("project_id")
        val apiKey = getResString("google_api_key")
        val senderId = getResString("gcm_defaultSenderId")

        assertFalse("google_app_id must not be blank", appId.isBlank())
        assertEquals("mornshield", projectId)
        assertFalse("google_api_key must not be blank", apiKey.isBlank())
        assertFalse("gcm_defaultSenderId must not be blank", senderId.isBlank())

        val firebaseApp = if (FirebaseApp.getApps(context).isNotEmpty()) {
            FirebaseApp.getInstance()
        } else {
            FirebaseApp.initializeApp(context)
        }
        assertTrue("FirebaseApp should initialize cleanly", firebaseApp != null)
        assertEquals("mornshield", firebaseApp!!.options.projectId)
        assertEquals(appId, firebaseApp.options.applicationId)
    }
}
