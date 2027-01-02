package com.sylestia.toolhubs.fancy

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sylestia.toolhubs.designsystem.ToolHubsTheme
import com.sylestia.toolhubs.fancy.ui.FancyApp

class MainActivity : ComponentActivity() {

    private val resumeTick = mutableIntStateOf(0)
    private var shareToken by mutableStateOf(0)
    private var shareText by mutableStateOf<String?>(null)
    private var shareUri by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        enableEdgeToEdge()
        setContent {
            ToolHubsTheme {
                FancyApp(
                    resumeTick = resumeTick.intValue,
                    shareToken = shareToken,
                    shareText = shareText,
                    shareUri = shareUri,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        resumeTick.intValue++
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val type = intent.type.orEmpty()
        if (type.startsWith("image/")) {
            val uri: Uri? = runCatching {
                if (Build.VERSION.SDK_INT >= 33) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
                }
            }.getOrNull() ?: return
            shareUri = uri.toString()
            shareText = intent.getStringExtra(Intent.EXTRA_TEXT)
            shareToken++
        } else if (type.startsWith("text/")) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
            if (text.isNotEmpty()) {
                shareText = text
                shareUri = null
                shareToken++
            }
        }
    }
}
