package com.solidkey.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solidkey.painpoints.depth.OGCorridorSpec
import com.solidkey.painpoints.depth.OGCorridorView
import com.solidkey.painpoints.depth.OGCorridors
import com.solidkey.painpoints.depth.OGDepthHaze
import com.solidkey.painpoints.depth.OGPathDynamics
import com.solidkey.painpoints.depth.OGPerspectiveCamera

private data class CorridorPreset(val label: String, val spec: OGCorridorSpec)

private val CORRIDOR_PRESETS = listOf(
    CorridorPreset("Temple", OGCorridors.Temple),
    CorridorPreset("Cave",   OGCorridors.Cave),
    CorridorPreset("Sci-Fi", OGCorridors.SciFi),
    CorridorPreset("Wide",   OGCorridorSpec(
        halfWidth = 400f, height = 280f,
        floorColor = "#0F1A0A", floorAltColor = "#0A1206",
        ceilingColor = "#080E06", ceilingAltColor = "#060C05",
        leftWallColor = "#0A1508", rightWallColor = "#0E1A0A",
        wallHighlightColor = "#1A2F14",
        archColor = "#1A2D10", archGlowColor = "#1422330A",
        haze = OGDepthHaze(color = "#AA0A1A0A", nearZ = 200f, farZ = 1200f),
        path = OGPathDynamics(bendAmplitude = 100f, cameraFollowStrength = 0.4f, seed = 7L),
        torchColor = "#88FF44", torchGlowColor = "#44448833",
    )),
)

@Composable
fun CorridorScreen() {
    var presetIdx by remember { mutableStateOf(0) }
    var spec      by remember { mutableStateOf(CORRIDOR_PRESETS[0].spec) }
    var playing   by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize()) {
        OGCorridorView(
            spec     = spec,
            modifier = Modifier.fillMaxWidth().weight(1f),
            playing  = playing,
        )

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CORRIDOR_PRESETS.forEachIndexed { i, p ->
                    FilterChip(
                        selected = presetIdx == i,
                        onClick  = { presetIdx = i; spec = p.spec },
                        label    = { Text(p.label, fontSize = 12.sp) },
                    )
                }
            }

            CorridorSlider("speed", spec.scrollSpeed, 40f, 500f) {
                spec = spec.copy(scrollSpeed = it)
            }
            CorridorSlider("bend", spec.path.bendAmplitude, 0f, 300f) {
                spec = spec.copy(path = spec.path.copy(bendAmplitude = it))
            }
            CorridorSlider("width", spec.halfWidth, 80f, 500f) {
                spec = spec.copy(halfWidth = it)
            }
            CorridorSlider("height", spec.height, 100f, 600f) {
                spec = spec.copy(height = it)
            }
            CorridorSlider("cam follow", spec.path.cameraFollowStrength, 0f, 1f) {
                spec = spec.copy(path = spec.path.copy(cameraFollowStrength = it))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(playing, { playing = it })
                Text(
                    if (playing) "  running" else "  paused",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun CorridorSlider(
    label: String, value: Float, min: Float, max: Float, onChange: (Float) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$label ${value.toInt()}",
            fontSize = 12.sp,
            modifier = Modifier.padding(end = 8.dp),
        )
        Slider(value = value, onValueChange = onChange, valueRange = min..max)
    }
}
