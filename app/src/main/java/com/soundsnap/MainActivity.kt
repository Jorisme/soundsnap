package com.soundsnap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.soundsnap.feature.recording.DebugTranscriptBus
import com.soundsnap.navigation.SoundSnapNavGraph
import com.soundsnap.ui.theme.SoundSnapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var debugReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoundSnapTheme {
                SoundSnapNavGraph()
            }
        }
        if (BuildConfig.DEBUG) {
            registerDebugTranscriptReceiver()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        debugReceiver?.let {
            runCatching { unregisterReceiver(it) }
            debugReceiver = null
        }
    }

    /**
     * Debug-only: `adb shell am broadcast -a com.soundsnap.DEBUG_INJECT_TRANSCRIPT --es text "..."`
     * forwards the text into [DebugTranscriptBus], which the
     * `HomeScreenViewModel` collects and replays as a FINAL STT update.
     * Gated behind [BuildConfig.DEBUG] — release builds never register.
     */
    private fun registerDebugTranscriptReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val text = intent?.getStringExtra("text") ?: return
                Log.d(TAG, "DEBUG_INJECT_TRANSCRIPT received: $text")
                DebugTranscriptBus.inject(text)
            }
        }
        val filter = IntentFilter(ACTION_DEBUG_INJECT_TRANSCRIPT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(receiver, filter)
        }
        debugReceiver = receiver
    }

    companion object {
        private const val TAG = "SoundSnapDebug"
        const val ACTION_DEBUG_INJECT_TRANSCRIPT = "com.soundsnap.DEBUG_INJECT_TRANSCRIPT"
    }
}
