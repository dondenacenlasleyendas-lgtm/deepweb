package com.example.deepweb

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import com.example.deepweb.model.SecurityManager
import com.example.deepweb.ui.DeepWebScreen
import com.example.deepweb.ui.LockScreen
import com.example.deepweb.ui.theme.DeepwebTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val securityManager = SecurityManager(this)
        enableEdgeToEdge()
        setContent {
            DeepwebTheme {
                var isLocked by remember { mutableStateOf(true) }
                
                if (isLocked) {
                    LockScreen(
                        securityManager = securityManager,
                        onUnlocked = { isLocked = false }
                    )
                } else {
                    DeepWebScreen()
                }
            }
        }
    }
}
