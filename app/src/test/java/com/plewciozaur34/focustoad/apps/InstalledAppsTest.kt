package com.plewciozaur34.focustoad.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class InstalledAppsTest {
    @Test
    fun appsAreSortedByNameIgnoringCapitals() {
        val apps = listOf(
            InstalledApp("com.youtube", "YouTube"),
            InstalledApp("com.ebay", "eBay"),
            InstalledApp("com.chrome", "Chrome")
        )

        val names = arrangeApps(apps, ownPackageName = "me").map { it.name }

        assertEquals(listOf("Chrome", "eBay", "YouTube"), names)
    }

    @Test
    fun focusToadIsLeftOut() {
        val apps = listOf(
            InstalledApp("me", "FocusToad"),
            InstalledApp("com.chrome", "Chrome")
        )

        val names = arrangeApps(apps, ownPackageName = "me").map { it.name }

        assertEquals(listOf("Chrome"), names)
    }
}
