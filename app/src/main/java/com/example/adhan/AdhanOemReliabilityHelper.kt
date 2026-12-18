package com.example.adhan

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep

enum class DeviceOemFamily(val arabicLabel: String, val guidance: String) {
  XIAOMI(
    arabicLabel = "شاومي / ريدمي / بوكو (MIUI / HyperOS)",
    guidance = "فعّل التشغيل التلقائي (Autostart) واختر «لا قيود» للبطارية ليصل الأذان في وقته والهاتف مغلق.",
  ),
  OPPO_REALME(
    arabicLabel = "أوبو / ريلمي / ون بلس (ColorOS)",
    guidance = "اسمح بالتشغيل في الخلفية والتشغيل التلقائي، وتأكد من عدم تقييد البطارية.",
  ),
  VIVO(
    arabicLabel = "فيفو / iQOO (Funtouch / OriginOS)",
    guidance = "أضف سكينة إلى تطبيقات التشغيل التلقائي واستثنها من تحسين البطارية.",
  ),
  HUAWEI(
    arabicLabel = "هواوي / هونر (EMUI / MagicOS)",
    guidance = "من إدارة تشغيل التطبيقات، اجعل إدارة سكينة يدوية وفعّل البدء التلقائي والتشغيل في الخلفية.",
  ),
  SAMSUNG(
    arabicLabel = "سامسونج (One UI)",
    guidance = "أزل سكينة من قائمة التطبيقات النائمة واختر «غير مقيد» للبطارية لضمان دقة الأذان.",
  ),
  STANDARD(
    arabicLabel = "أندرويد قياسي (Pixel / Motorola / غيره)",
    guidance = "تأكد من السماح بالمنبهات الدقيقة واستثناء سكينة من تحسين البطارية.",
  ),
}

data class AdhanReliabilitySnapshot(
  val oemFamily: DeviceOemFamily,
  val notificationsEnabled: Boolean,
  val exactAlarmsPermitted: Boolean,
  val ignoringBatteryOptimizations: Boolean,
  val fullScreenIntentPermitted: Boolean,
  val hasDndPolicyAccess: Boolean,
)

object AdhanOemReliabilityHelper {

  fun detectOemFamily(manufacturer: String = Build.MANUFACTURER, brand: String = Build.BRAND): DeviceOemFamily {
    val combined = "${manufacturer.lowercase()} ${brand.lowercase()}"
    return when {
      combined.contains("xiaomi") || combined.contains("redmi") || combined.contains("poco") ->
        DeviceOemFamily.XIAOMI
      combined.contains("oppo") || combined.contains("realme") || combined.contains("oneplus") ->
        DeviceOemFamily.OPPO_REALME
      combined.contains("vivo") || combined.contains("iqoo") ->
        DeviceOemFamily.VIVO
      combined.contains("huawei") || combined.contains("honor") ->
        DeviceOemFamily.HUAWEI
      combined.contains("samsung") ->
        DeviceOemFamily.SAMSUNG
      else -> DeviceOemFamily.STANDARD
    }
  }

  fun inspect(context: Context): AdhanReliabilitySnapshot {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    val notifOk =
      runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }.getOrDefault(true)
    val exactOk =
      am != null && (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms())
    val batteryOk =
      pm != null && runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrDefault(false)
    val fullScreenOk =
      Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE ||
        runCatching { nm?.canUseFullScreenIntent() == true }.getOrDefault(true)
    val dndOk = runCatching { nm?.isNotificationPolicyAccessGranted == true }.getOrDefault(false)

    return AdhanReliabilitySnapshot(
      oemFamily = detectOemFamily(),
      notificationsEnabled = notifOk,
      exactAlarmsPermitted = exactOk,
      ignoringBatteryOptimizations = batteryOk,
      fullScreenIntentPermitted = fullScreenOk,
      hasDndPolicyAccess = dndOk,
    )
  }

  fun buildExactAlarmsRequestIntent(context: Context): Intent? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        data = Uri.parse("package:${context.packageName}")
      }
    }
    return null
  }

  fun buildBatteryExemptionPromptIntent(context: Context): Intent =
    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
      data = Uri.parse("package:${context.packageName}")
    }

  fun openExactAlarmsSettings(context: Context) {
    val intent = buildExactAlarmsRequestIntent(context)?.apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (intent != null && runCatching { context.startActivity(intent) }.isSuccess) return
    openAppDetailsSettings(context)
  }

  fun openBatteryOptimizationSettings(context: Context) {
    val directPrompt = buildBatteryExemptionPromptIntent(context).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (runCatching { context.startActivity(directPrompt) }.isSuccess) return
    val ignoreIntent =
      Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    if (runCatching { context.startActivity(ignoreIntent) }.isSuccess) return
    openAppDetailsSettings(context)
  }

  fun openFullScreenIntentSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      val intent =
        Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
          data = Uri.parse("package:${context.packageName}")
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      if (runCatching { context.startActivity(intent) }.isSuccess) return
    }
    openNotificationSettings(context)
  }

  fun openDndAccessSettings(context: Context) {
    val intent =
      Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    if (runCatching { context.startActivity(intent) }.isSuccess) return
    openAppDetailsSettings(context)
  }

  fun openNotificationSettings(context: Context) {
    val intent =
      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    if (runCatching { context.startActivity(intent) }.isSuccess) return
    openAppDetailsSettings(context)
  }

  fun openOemAutostartOrAppSettings(context: Context) {
    val oemComponents =
      listOf(
        ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
        ComponentName("com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity"),
        ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
        ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
        ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
        ComponentName("com.oplus.safecenter", "com.oplus.safecenter.permission.startup.StartupAppListActivity"),
        ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
        ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
        ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
        ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity"),
      )
    for (component in oemComponents) {
      val intent =
        Intent().apply {
          this.component = component
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      if (runCatching { context.startActivity(intent) }.isSuccess) {
        return
      }
    }
    openAppDetailsSettings(context)
  }

  fun openAppDetailsSettings(context: Context) {
    val intent =
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(intent) }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OemAdhanReliabilitySheet(
  context: Context,
  onDismiss: () -> Unit,
) {
  val snapshot = AdhanOemReliabilityHelper.inspect(context)
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "ضمان عمل الأذان في وقته على جميع الهواتف",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = sakinaCardInk(),
      )

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = RoyalEmeraldDeep,
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, GoldCore.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.PhoneAndroid,
              contentDescription = null,
              tint = GoldBright,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = snapshot.oemFamily.arabicLabel,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
            )
          }
          Text(
            text = snapshot.oemFamily.guidance,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFE6DFCF),
          )
        }
      }

      ReliabilityCheckRow(
        icon = Icons.Filled.Schedule,
        title = "المنبهات الدقيقة للأذان والإقامة",
        subtitle = if (snapshot.exactAlarmsPermitted) "مسموح — يرن في الدقيقة المحددة تماماً" else "يحتاج تفعيل المنبهات الدقيقة",
        isReady = snapshot.exactAlarmsPermitted,
        actionLabel = "ضبط",
        testTag = "oem_exact_alarm_btn",
        onClick = { AdhanOemReliabilityHelper.openExactAlarmsSettings(context) },
      )

      ReliabilityCheckRow(
        icon = Icons.Filled.BatteryChargingFull,
        title = "استثناء البطارية في الخلفية",
        subtitle = if (snapshot.ignoringBatteryOptimizations) "مستثنى — يعمل حتى عند إغلاق التطبيق" else "اختر «غير مقيد» لمنع توقف الأذان",
        isReady = snapshot.ignoringBatteryOptimizations,
        actionLabel = "استثناء",
        testTag = "oem_battery_btn",
        onClick = { AdhanOemReliabilityHelper.openBatteryOptimizationSettings(context) },
      )

      ReliabilityCheckRow(
        icon = Icons.Filled.NotificationsActive,
        title = "ظهور تنبيه الأذان على شاشة القفل",
        subtitle =
          if (snapshot.fullScreenIntentPermitted && snapshot.notificationsEnabled)
            "مفعّل — يظهر نداء الأذان فوراً"
          else "اسمح بالإشعارات وظهور شاشة القفل",
        isReady = snapshot.fullScreenIntentPermitted && snapshot.notificationsEnabled,
        actionLabel = "تفعيل",
        testTag = "oem_fullscreen_btn",
        onClick = { AdhanOemReliabilityHelper.openFullScreenIntentSettings(context) },
      )

      ReliabilityCheckRow(
        icon = Icons.Filled.VolumeUp,
        title = "تجاوز عدم الإزعاج والوضع الصامت",
        subtitle = "يستخدم سكينة قناة المنبه ALARM تلقائياً؛ يمكنك أيضاً منح استثناء عدم الإزعاج",
        isReady = snapshot.hasDndPolicyAccess,
        actionLabel = "إعداد",
        testTag = "oem_dnd_btn",
        onClick = { AdhanOemReliabilityHelper.openDndAccessSettings(context) },
      )

      SakinaGoldButton(
        onClick = { AdhanOemReliabilityHelper.openOemAutostartOrAppSettings(context) },
        modifier = Modifier.fillMaxWidth().testTag("oem_autostart_btn"),
      ) {
        Text("فتح إعدادات التشغيل التلقائي للجهاز", fontWeight = FontWeight.Bold)
      }

      OutlinedButton(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().padding(bottom = 14.dp),
      ) {
        Text("تم", color = sakinaCardAccentInk())
      }
    }
  }
}

@Composable
private fun ReliabilityCheckRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  isReady: Boolean,
  actionLabel: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = if (isReady) Icons.Filled.CheckCircle else icon,
        contentDescription = title,
        tint = if (isReady) Color(0xFF1F9D68) else sakinaCardAccentInk(),
        modifier = Modifier.size(22.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = sakinaCardInk(),
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = sakinaCardMutedInk(),
        )
      }
      OutlinedButton(
        onClick = onClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
      ) {
        Text(actionLabel, color = sakinaCardAccentInk(), fontWeight = FontWeight.Bold)
      }
    }
  }
}
