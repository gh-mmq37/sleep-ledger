package com.sleepledger.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sleepledger.app.data.SleepRepository
import com.sleepledger.app.ui.AppRoot
import com.sleepledger.app.ui.theme.SleepLedgerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = SleepRepository.get(this)
        setContent {
            SleepLedgerTheme {
                AppRoot(repo)
            }
        }
    }
}
