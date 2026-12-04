package com.nuvio.app.features.tvremote.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the TV remote seek bar in its states to PNGs (build/seekbar-shots) so the look
 * can be checked on a PC without a phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h800dp-xxhdpi")
class SeekBarRenderTest {
    @get:Rule
    val compose = createComposeRule()

    private val ambient = Color(0xFFB4584A)

    private fun shot(name: String, positionMs: Long, durationMs: Long, enabled: Boolean) {
        compose.setContent {
            Box(
                Modifier
                    .testTag("bar")
                    .width(360.dp)
                    .background(Color(0xFF1E1716))
                    .padding(horizontal = 24.dp, vertical = 40.dp),
            ) {
                SeekBar(positionMs = positionMs, durationMs = durationMs, ambient = ambient, enabled = enabled)
            }
        }
        val bitmap = compose.onNodeWithTag("bar").captureToImage().asAndroidBitmap()
        val dir = File(System.getProperty("seekbar.shots") ?: "build/seekbar-shots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun loading() = shot("1-loading", 0L, 0L, enabled = false)
    @Test fun start() = shot("2-start", 0L, 3_600_000L, enabled = true)
    @Test fun early() = shot("3-early", 60_000L, 3_600_000L, enabled = true)
    @Test fun middle() = shot("4-middle", 1_800_000L, 3_600_000L, enabled = true)
    @Test fun end() = shot("5-end", 3_600_000L, 3_600_000L, enabled = true)
}
