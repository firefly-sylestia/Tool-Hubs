package com.sylestia.toolhubs.contacts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sylestia.toolhubs.contacts.ui.ContactsApp
import com.sylestia.toolhubs.designsystem.ToolHubsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToolHubsTheme {
                ContactsApp()
            }
        }
    }
}
