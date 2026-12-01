package com.kelvinht.moneylife.security

import android.Manifest
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.presentation.privacy.PrivacyPolicyActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.xmlpull.v1.XmlPullParser

@RunWith(AndroidJUnit4::class)
class SecurityPrivacyConfigurationTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun financialDataIsExcludedFromEverySupportedSystemBackupRoute() {
        val applicationInfo = context.packageManager.getApplicationInfo(context.packageName, 0)
        val excludedDomains =
            setOf(
                "root",
                "file",
                "database",
                "sharedpref",
                "external",
                "device_root",
                "device_file",
                "device_database",
                "device_sharedpref",
            )

        assertFalse(applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP != 0)
        assertTrue(applicationInfo.fullBackupContent != 0)
        assertEquals(
            excludedDomains,
            readExcludedDomains(applicationInfo.fullBackupContent)["full-backup-content"],
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            assertTrue(applicationInfo.dataExtractionRules != 0)
            val dataExtractionRules = readExcludedDomains(applicationInfo.dataExtractionRules)
            assertEquals(excludedDomains, dataExtractionRules["cloud-backup"])
            assertEquals(excludedDomains, dataExtractionRules["device-transfer"])
        }
    }

    @Test
    fun appDoesNotRequestInternetPermission() {
        @Suppress("DEPRECATION")
        val requestedPermissions =
            context.packageManager
                .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
                .requestedPermissions
                .orEmpty()

        assertFalse(Manifest.permission.INTERNET in requestedPermissions)
    }

    @Test
    fun privacyPolicyDisplaysCsvBackupDisclosure() {
        ActivityScenario.launch(PrivacyPolicyActivity::class.java).use {
            onView(withText(R.string.privacy_backup_body)).check(matches(isDisplayed()))
        }
    }

    private fun readExcludedDomains(resourceId: Int): Map<String, Set<String>> {
        val parser = context.resources.getXml(resourceId)
        val scopes = setOf("full-backup-content", "cloud-backup", "device-transfer")
        val excludedDomains = mutableMapOf<String, MutableSet<String>>()
        var currentScope: String? = null

        try {
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                when (parser.eventType) {
                    XmlPullParser.START_TAG -> {
                        if (parser.name in scopes) currentScope = parser.name
                        if (parser.name == "exclude" && currentScope != null) {
                            parser.getAttributeValue(null, "domain")?.let { domain ->
                                excludedDomains.getOrPut(currentScope!!) { mutableSetOf() }.add(domain)
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        if (parser.name == currentScope) currentScope = null
                    }
                }
            }
        } finally {
            parser.close()
        }

        return excludedDomains.mapValues { (_, domains) -> domains.toSet() }
    }
}
