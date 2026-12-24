package com.cyber004.masjidkutv

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.cyber004.masjidkutv.ui.screens.HomeScreen
import com.cyber004.masjidkutv.ui.theme.MasjidKUTheme
import com.cyber004.masjidkutv.viewmodel.MasjidTVViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MasjidTVViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Safety handler to capture and log crashes
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            android.util.Log.e("MasjidKU-TV", "FATAL EXCEPTION in thread ${thread.name}: ${throwable.message}", throwable)
            defaultHandler?.uncaughtException(thread, throwable)
        }

        // Keep screen on continuously for digital mosque signage TV (24/7 display)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        // Hide system status and navigation bars for clean TV display
        try {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } catch (_: Exception) {}

        setContent {
            MasjidKUTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
    }

    private val rfidBuffer = StringBuilder()
    private var lastKeyTimestamp = 0L

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (event.action == android.view.KeyEvent.ACTION_DOWN) {
            val now = System.currentTimeMillis()
            val unicodeChar = event.unicodeChar

            if (event.keyCode == android.view.KeyEvent.KEYCODE_ENTER || event.keyCode == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER) {
                val scannedCode = rfidBuffer.toString().trim()
                rfidBuffer.clear()
                if (scannedCode.isNotEmpty()) {
                    android.util.Log.i("MainActivity", "RFID USB Reader scanned: $scannedCode")
                    viewModel.processRfidScan(scannedCode)
                    return true
                }
            } else if (unicodeChar != 0) {
                val c = unicodeChar.toChar()
                if (c.isLetterOrDigit()) {
                    if (now - lastKeyTimestamp > 800) {
                        rfidBuffer.clear()
                    }
                    rfidBuffer.append(c)
                    lastKeyTimestamp = now
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
