package com.example.applytrack_0122

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.applytrack_0122.ui.navigation.ApplyTrackNavHost
import com.example.applytrack_0122.ui.theme.ApplyTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApplyTrackTheme {
                ApplyTrackNavHost()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ApplyTrackAppPreview() {
    ApplyTrackTheme {
        ApplyTrackNavHost()
    }
}
