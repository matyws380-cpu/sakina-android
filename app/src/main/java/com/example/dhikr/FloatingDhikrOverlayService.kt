package com.example.dhikr

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.example.R
import com.example.data.FloatingDhikrCatalog
import com.example.data.FloatingDhikrEntry
import com.example.data.SakinaPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FloatingDhikrOverlayService : Service() {

  private var windowManager: WindowManager? = null
  private var overlayView: View? = null
  private val handler = Handler(Looper.getMainLooper())
  private val autoHideRunnable = Runnable { stopSelf() }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (!Settings.canDrawOverlays(this)) {
      stopSelf()
      return START_NOT_STICKY
    }

    val text =
      intent?.getStringExtra(EXTRA_DHIKR_TEXT)
        ?: FloatingDhikrCatalog.entries.first().text
    val virtue = intent?.getStringExtra(EXTRA_DHIKR_VIRTUE).orEmpty()
    val ref = intent?.getStringExtra(EXTRA_DHIKR_REF).orEmpty()

    showOrUpdateOverlay(text, virtue, ref)
    handler.removeCallbacks(autoHideRunnable)
    handler.postDelayed(autoHideRunnable, 10_000L)
    return START_NOT_STICKY
  }

  private fun showOrUpdateOverlay(text: String, virtue: String, ref: String) {
    val wm = getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: run {
      stopSelf()
      return
    }
    windowManager = wm

    if (overlayView == null) {
      val inflater = LayoutInflater.from(this)
      val view = inflater.inflate(R.layout.floating_dhikr_overlay, null)
      val layoutType =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
          @Suppress("DEPRECATION")
          WindowManager.LayoutParams.TYPE_PHONE
        }
      val params =
        WindowManager.LayoutParams(
          WindowManager.LayoutParams.MATCH_PARENT,
          WindowManager.LayoutParams.WRAP_CONTENT,
          layoutType,
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
          PixelFormat.TRANSLUCENT,
        ).apply {
          gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
          y = 96
        }

      view.findViewById<TextView>(R.id.floating_dhikr_close)?.setOnClickListener {
        stopSelf()
      }

      view.findViewById<TextView>(R.id.floating_dhikr_complete_btn)?.setOnClickListener {
        CoroutineScope(Dispatchers.IO).launch {
          SakinaPreferencesRepository(applicationContext).incrementTasbih()
        }
        stopSelf()
      }

      view.findViewById<TextView>(R.id.floating_dhikr_next_btn)?.setOnClickListener {
        CoroutineScope(Dispatchers.IO).launch {
          val repo = SakinaPreferencesRepository(applicationContext)
          val s = repo.stateFlow.first()
          val (nextEntry, nextIdx) =
            FloatingDhikrCatalog.pickAtIndex(s.floatingDhikrMode, s.floatingDhikrNextIndex)
          repo.setFloatingDhikrNextIndex(nextIdx)
          handler.post {
            bindOverlayText(view, nextEntry.text, nextEntry.virtue, nextEntry.reference)
            handler.removeCallbacks(autoHideRunnable)
            handler.postDelayed(autoHideRunnable, 10_000L)
          }
        }
      }

      runCatching {
        wm.addView(view, params)
        overlayView = view
      }.onFailure {
        stopSelf()
        return
      }
    }

    overlayView?.let { bindOverlayText(it, text, virtue, ref) }
  }

  private fun bindOverlayText(view: View, text: String, virtue: String, ref: String) {
    view.findViewById<TextView>(R.id.floating_dhikr_text)?.text = text
    val sub = if (ref.isNotBlank()) "$virtue ($ref)" else virtue
    view.findViewById<TextView>(R.id.floating_dhikr_virtue)?.text = sub
  }

  override fun onDestroy() {
    handler.removeCallbacks(autoHideRunnable)
    overlayView?.let { view ->
      runCatching { windowManager?.removeView(view) }
    }
    overlayView = null
    super.onDestroy()
  }

  companion object {
    private const val EXTRA_DHIKR_TEXT = "extra_dhikr_text"
    private const val EXTRA_DHIKR_VIRTUE = "extra_dhikr_virtue"
    private const val EXTRA_DHIKR_REF = "extra_dhikr_ref"

    fun showEntry(context: Context, entry: FloatingDhikrEntry) {
      val intent =
        Intent(context, FloatingDhikrOverlayService::class.java).apply {
          putExtra(EXTRA_DHIKR_TEXT, entry.text)
          putExtra(EXTRA_DHIKR_VIRTUE, entry.virtue)
          putExtra(EXTRA_DHIKR_REF, entry.reference)
        }
      runCatching { context.startService(intent) }
    }
  }
}
