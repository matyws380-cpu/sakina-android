package com.example.khushu

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object KhushuFocusManager {

  private val distractingPackages =
    setOf(
      "com.zhiliaoapp.musically",
      "com.ss.android.ugc.trill",
      "com.instagram.android",
      "com.facebook.katana",
      "com.facebook.orca",
      "com.google.android.youtube",
      "com.twitter.android",
      "com.snapchat.android",
      "com.whatsapp",
      "org.telegram.messenger",
      "com.reddit.frontpage",
      "com.pinterest",
      "tv.twitch.android.app",
      "com.netflix.mediaclient",
    )

  private val staticEssentialPackages =
    setOf(
      "com.android.systemui",
      "com.android.dialer",
      "com.google.android.dialer",
      "com.samsung.android.dialer",
      "com.android.server.telecom",
      "com.android.phone",
      "com.android.incallui",
      "com.android.packageinstaller",
      "com.google.android.packageinstaller",
      "com.android.permissioncontroller",
      "com.google.android.permissioncontroller",
      "com.google.android.inputmethod.latin",
      "com.samsung.android.honeyboard",
      "com.android.deskclock",
      "com.google.android.deskclock",
    )

  fun hasUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
    val mode =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
          AppOpsManager.OPSTR_GET_USAGE_STATS,
          Process.myUid(),
          context.packageName,
        )
      } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(
          AppOpsManager.OPSTR_GET_USAGE_STATS,
          Process.myUid(),
          context.packageName,
        )
      }
    return mode == AppOpsManager.MODE_ALLOWED
  }

  fun hasOverlayPermission(context: Context): Boolean = Settings.canDrawOverlays(context)

  fun openUsageAccessSettings(context: Context) {
    val intent =
      Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(intent) }
  }

  fun openOverlaySettings(context: Context) {
    val intent =
      Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}"),
      ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(intent) }
  }

  fun startFocusService(context: Context) {
    val intent = Intent(context, KhushuFocusService::class.java)
    ContextCompat.startForegroundService(context, intent)
  }

  fun stopFocusService(context: Context) {
    val intent = Intent(context, KhushuFocusService::class.java)
    context.stopService(intent)
  }

  fun resolveEssentialAllowedPackages(context: Context): Set<String> {
    val pm = context.packageManager
    val allowed = staticEssentialPackages.toMutableSet()
    allowed.add(context.packageName)

    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val dialIntent = Intent(Intent.ACTION_DIAL)
    listOf(homeIntent, dialIntent).forEach { probe ->
      val resolved =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(probe, PackageManager.ResolveInfoFlags.of(0L))
        } else {
          @Suppress("DEPRECATION")
          pm.queryIntentActivities(probe, 0)
        }
      resolved.forEach { info ->
        info.activityInfo?.packageName?.let { allowed.add(it) }
      }
    }
    return allowed
  }

  suspend fun loadLaunchableApps(context: Context): List<InstalledAppInfo> =
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
      val resolved =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
          @Suppress("DEPRECATION")
          pm.queryIntentActivities(mainIntent, 0)
        }

      resolved
        .mapNotNull { info ->
          val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
          if (pkg == context.packageName) return@mapNotNull null
          val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
          if (label.isEmpty()) return@mapNotNull null
          InstalledAppInfo(
            packageName = pkg,
            appName = label,
            isSuggestedDistraction = distractingPackages.contains(pkg),
          )
        }
        .distinctBy { it.packageName }
        .sortedWith(
          compareByDescending<InstalledAppInfo> { it.isSuggestedDistraction }
            .thenBy { it.appName.lowercase() }
        )
    }
}
