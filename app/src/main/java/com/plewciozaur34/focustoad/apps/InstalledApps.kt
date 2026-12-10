package com.plewciozaur34.focustoad.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.text.Collator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val ICON_SIZE_PX = 128

/** An app on the phone. The package name is its unique ID, the name is what you see. */
data class InstalledApp(
    val packageName: String,
    val name: String,
    val icon: ImageBitmap? = null
)

/** Every app that has an icon in the phone's app drawer, except FocusToad. */
suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
    val packageManager = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val apps = packageManager
        .queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0))
        .map { it.activityInfo.applicationInfo }
        // An app with two icons in the drawer would otherwise be listed twice.
        .distinctBy { it.packageName }
        .map {
            InstalledApp(
                packageName = it.packageName,
                name = it.loadLabel(packageManager).toString(),
                icon = it.loadIcon(packageManager)
                    .toBitmap(ICON_SIZE_PX, ICON_SIZE_PX)
                    .asImageBitmap()
            )
        }
    arrangeApps(apps, ownPackageName = context.packageName)
}

/** Leaves out FocusToad itself and sorts the rest by name. */
fun arrangeApps(apps: List<InstalledApp>, ownPackageName: String): List<InstalledApp> {
    val alphabetical = Collator.getInstance()
    return apps
        .filter { it.packageName != ownPackageName }
        .sortedWith { first, second -> alphabetical.compare(first.name, second.name) }
}
