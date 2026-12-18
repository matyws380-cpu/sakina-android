package com.example.core

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

val LocalReduceMotion = compositionLocalOf { false }

fun isSystemReduceMotionEnabled(context: Context): Boolean {
  return runCatching {
    val scale =
      Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1.0f,
      )
    scale <= 0.05f
  }.getOrDefault(false)
}

@Composable
fun ProvideReduceMotion(
  userReduceMotion: Boolean,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val effective = remember(userReduceMotion, context) {
    userReduceMotion || isSystemReduceMotionEnabled(context)
  }
  CompositionLocalProvider(LocalReduceMotion provides effective, content = content)
}
