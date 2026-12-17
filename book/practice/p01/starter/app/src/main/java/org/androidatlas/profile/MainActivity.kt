// JunyoungJung · 2026-12-17
package org.androidatlas.profile

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ProfileApp() }
    }
}

data class Profile(val name: String, val role: String, val bio: String, val email: String?)

@Composable
fun ProfileApp() {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFF8BE1CC), onPrimary = Color(0xFF053A32),
            background = Color(0xFF101B1C), surface = Color(0xFF1B2A2C),
            onSurface = Color(0xFFEDF5F4), onSurfaceVariant = Color(0xFFBECECB)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF00685B), background = Color(0xFFE7F2EF),
            surface = Color.White, onSurface = Color(0xFF142B30),
            onSurfaceVariant = Color(0xFF455C61)
        )
    }
    MaterialTheme(colorScheme = colors) {
        var second by rememberSaveable { mutableStateOf(false) }
        val profile = if (second) {
            Profile(
                stringResource(R.string.second_name), stringResource(R.string.second_role),
                stringResource(R.string.second_bio), null
            )
        } else {
            Profile(
                stringResource(R.string.first_name), stringResource(R.string.first_role),
                stringResource(R.string.first_bio), stringResource(R.string.first_email)
            )
        }
        Surface(Modifier.fillMaxSize(), color = colors.background) {
            Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.Center) {
                ProfileCard(profile, onSwitch = { second = !second })
            }
        }
    }
}

@Preview(name = "좁은 창", widthDp = 320, heightDp = 520)
@Composable
fun CompactPreview() = ProfileApp()

@Preview(
    name = "큰 글자와 어두운 테마", widthDp = 320, heightDp = 520,
    fontScale = 1.6f, uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun LargePreview() = ProfileApp()
