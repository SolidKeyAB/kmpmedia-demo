package com.solidkey.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.solidkey.painpoints.depth.OGInfinitePathSpec
import com.solidkey.painpoints.depth.OGInfinitePathView
import com.solidkey.painpoints.depth.OGPathDynamics
import com.solidkey.painpoints.depth.OGPerspectiveCamera
import com.solidkey.painpoints.depth.OGTreeLineSpec

private data class PathPreset(val label: String, val spec: OGInfinitePathSpec)

private val PRESETS = listOf(
    PathPreset("Forest", OGInfinitePathSpec()),
    PathPreset("Highway", OGInfinitePathSpec(
        skyTopColor = "#080810", skyHorizonColor = "#1A1A30",
        groundHorizonColor = "#101020", groundNearColor = "#181828",
        roadColor = "#303048", shoulderColor = "#1E1E34",
        hazeColor = "#883030AA",
        targetColor = "#8899FF", targetGlowColor = "#228899FF",
        trees = OGTreeLineSpec(treeColor = "#181828", spacing = 90f, sideOffset = 260f),
        path = OGPathDynamics(bendAmplitude = 120f, cameraFollowStrength = 0.25f),
    )),
    PathPreset("Neon", OGInfinitePathSpec(
        skyTopColor = "#050008", skyHorizonColor = "#1A003A",
        groundHorizonColor = "#0E0020", groundNearColor = "#140030",
        roadColor = "#1A0040", shoulderColor = "#0D0028",
        laneMarkColor = "#CCFF44FF",
        hazeColor = "#99550088",
        targetColor = "#FF44FF", targetGlowColor = "#33FF44FF",
        trees = OGTreeLineSpec(treeColor = "#0D0025", treeGlowColor = "#22220040", spacing = 70f),
        path = OGPathDynamics(bendAmplitude = 200f, cameraFollowStrength = 0.45f),
    )),
    PathPreset("Desert", OGInfinitePathSpec(
        skyTopColor = "#080608", skyHorizonColor = "#2A180A",
        groundHorizonColor = "#1E1008", groundNearColor = "#2A1A0A",
        roadColor = "#3A2810", shoulderColor = "#251A08",
        laneMarkColor = "#99FFDD88",
        hazeColor = "#99603820",
        targetColor = "#FFAA44", targetGlowColor = "#22FFAA44",
        trees = OGTreeLineSpec(
            enabled = false,
        ),
        path = OGPathDynamics(bendAmplitude = 90f, cameraFollowStrength = 0.2f, seed = 7L),
    )),
)

@Composable
fun InfinitePathScreen() {
    var presetIdx by remember { mutableStateOf(0) }
    var spec by remember { mutableStateOf(PRESETS[0].spec) }
    var playing by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize()) {
        // ── Full-width path view (fills remaining space above controls)
        OGInfinitePathView(
            spec = spec,
            modifier = Modifier.fillMaxWidth().weight(1f),
            playing = playing,
        )

        // ── Controls panel
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Preset chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PRESETS.forEachIndexed { i, p ->
                    FilterChip(
                        selected = presetIdx == i,
                        onClick = { presetIdx = i; spec = p.spec },
                        label = { Text(p.label, fontSize = 12.sp) },
                    )
                }
            }

            PathSlider("speed", spec.scrollSpeed, 40f, 500f) {
                spec = spec.copy(scrollSpeed = it)
            }
            PathSlider("bend", spec.path.bendAmplitude, 0f, 320f) {
                spec = spec.copy(path = spec.path.copy(bendAmplitude = it))
            }
            PathSlider("cam follow", spec.path.cameraFollowStrength, 0f, 1f) {
                spec = spec.copy(path = spec.path.copy(cameraFollowStrength = it))
            }
            PathSlider("road width", spec.roadHalfWidth, 40f, 240f) {
                spec = spec.copy(roadHalfWidth = it)
            }
            PathSlider("horizon", spec.camera.horizonFraction, 0.25f, 0.65f) {
                spec = spec.copy(camera = spec.camera.copy(horizonFraction = it))
            }
            PathSlider("focal length", spec.camera.focalLength, 100f, 600f) {
                spec = spec.copy(camera = spec.camera.copy(focalLength = it))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(playing, { playing = it })
                Text(
                    if (playing) "  rolling" else "  paused",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun PathSlider(label: String, value: Float, min: Float, max: Float, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$label  ${(value * 10).toInt() / 10f}",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
            modifier = Modifier.width(150.dp),
        )
        Slider(
            value = value.coerceIn(min, max),
            onValueChange = onChange,
            valueRange = min..max,
            modifier = Modifier.weight(1f),
        )
    }
}
