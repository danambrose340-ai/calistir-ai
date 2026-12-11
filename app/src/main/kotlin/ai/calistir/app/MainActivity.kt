package ai.calistir.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ai.calistir.design.tokens.WirePalette

/**
 * Phase-0 shell. FLAG_SECURE and the real lock graph land in phase 1/2.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Skeleton() }
    }
}

@Composable
private fun Skeleton() {
    MaterialTheme {
        Box(
            modifier = Modifier.fillMaxSize().background(WirePalette.ink),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "CALISTIR", color = WirePalette.text)
        }
    }
}
