package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SUPPORT_EMAIL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun appBranding_andSupportEmail_areConfigured() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Ultimate Fitness House", context.getString(R.string.app_name))
        assertEquals(SUPPORT_EMAIL, context.getString(R.string.support_email))
        assertEquals("manasverma131@gmail.com", SUPPORT_EMAIL)
    }

    @Test
    fun firestoreDatabaseId_isConfiguredAndNotDefault() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbId = context.getString(R.string.firestore_database_id)
        assertTrue("Expected non-blank named Firestore database ID", dbId.isNotBlank())
        assertTrue("Expected named database, not (default)", dbId != "(default)")
    }
}
