package com.solidkey.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solidkey.painpoints.depth.OGAtmosphereSpec
import com.solidkey.painpoints.depth.OGAtmosphereView
import com.solidkey.painpoints.depth.OGAtmospheres
import com.solidkey.painpoints.depth.OGBillboardItem
import com.solidkey.painpoints.depth.OGBillboardShape
import com.solidkey.painpoints.depth.OGBillboardSpec
import com.solidkey.painpoints.depth.OGPerspectiveCamera
import com.solidkey.painpoints.depth.OGScrollDepthSpec
import com.solidkey.painpoints.depth.OGScrollDepthView
import com.solidkey.painpoints.depth.OGScrollDepths
import com.solidkey.painpoints.depth.drawOGBillboards
import com.solidkey.painpoints.depth.resolveColors

private enum class DepthTab(val label: String) { Sky("Sky"), Scroll("Scroll"), Billboards("Billboards") }

// ── Sky presets ───────────────────────────────────────────────────────────────

private data class SkyPreset(val label: String, val spec: OGAtmosphereSpec)

private val SKY_PRESETS = listOf(
    SkyPreset("Default",  OGAtmosphereSpec()),
    SkyPreset("Dawn",     OGAtmospheres.Dawn),
    SkyPreset("Night",    OGAtmospheres.Night),
    SkyPreset("Alien",    OGAtmospheres.Alien),
    SkyPreset("Overcast", OGAtmospheres.Overcast),
)

// ── Scroll presets ────────────────────────────────────────────────────────────

private data class ScrollPreset(val label: String, val spec: OGScrollDepthSpec)

private val SCROLL_PRESETS = listOf(
    ScrollPreset("Default", OGScrollDepthSpec()),
    ScrollPreset("Jungle",  OGScrollDepths.Jungle),
    ScrollPreset("Space",   OGScrollDepths.Space),
    ScrollPreset("Cave",    OGScrollDepths.Cave),
)

// ── Billboard scenes ──────────────────────────────────────────────────────────

private data class BillboardScene(val label: String, val spec: OGBillboardSpec)

private val BILLBOARD_SCENES = listOf(
    BillboardScene("Temple", OGBillboardSpec(
        items = listOf(
            OGBillboardItem(OGBillboardShape.PILLAR, worldX = -180f, worldZ = 100f, worldWidth = 24f, worldHeight = 180f, color = "#3D2810", loopInterval = 200f),
            OGBillboardItem(OGBillboardShape.PILLAR, worldX =  180f, worldZ = 100f, worldWidth = 24f, worldHeight = 180f, color = "#3D2810", loopInterval = 200f),
            OGBillboardItem(OGBillboardShape.DIAMOND, worldX = 0f, worldZ = 350f, worldWidth = 28f, worldHeight = 28f, color = "#FFCC44", glowColor = "#44FFCC44", loopInterval = 500f),
        ),
    )),
    BillboardScene("Obstacles", OGBillboardSpec(
        items = listOf(
            OGBillboardItem(OGBillboardShape.RECT,     worldX = -55f, worldZ = 400f,  worldWidth = 55f, worldHeight = 50f, color = "#5A3A20"),
            OGBillboardItem(OGBillboardShape.CIRCLE,   worldX =  70f, worldZ = 700f,  worldWidth = 60f, worldHeight = 60f, color = "#6B3010"),
            OGBillboardItem(OGBillboardShape.TRIANGLE, worldX = -20f, worldZ = 1000f, worldWidth = 50f, worldHeight = 70f, color = "#8B1A1A"),
            OGBillboardItem(OGBillboardShape.DIAMOND,  worldX =  30f, worldZ = 300f,  worldWidth = 30f, worldHeight = 30f, color = "#44FFAA", glowColor = "#4444FFAA", loopInterval = 400f),
        ),
    )),
    BillboardScene("Sci-Fi", OGBillboardSpec(
        items = listOf(
            OGBillboardItem(OGBillboardShape.RECT,   worldX = -160f, worldZ = 100f, worldWidth = 18f, worldHeight = 220f, color = "#102040", glowColor = "#441030FF", loopInterval = 300f),
            OGBillboardItem(OGBillboardShape.RECT,   worldX =  160f, worldZ = 100f, worldWidth = 18f, worldHeight = 220f, color = "#102040", glowColor = "#441030FF", loopInterval = 300f),
            OGBillboardItem(OGBillboardShape.CIRCLE, worldX =   0f,  worldZ = 500f, worldWidth = 40f, worldHeight = 40f,  color = "#44AAFF", glowColor = "#6600AAFF", loopInterval = 600f),
        ),
    )),
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun DepthScenesScreen() {
    var tab           by remember { mutableStateOf(DepthTab.Sky) }
    var skyIdx        by remember { mutableStateOf(0) }
    var scrollIdx     by remember { mutableStateOf(0) }
    var billboardIdx  by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        // ── Tab chips ────────────────────────────────────────────────────────
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DepthTab.entries.forEach { t ->
                FilterChip(
                    selected = tab == t,
                    onClick  = { tab = t },
                    label    = { Text(t.label, fontSize = 12.sp) },
                )
            }
        }

        // ── View area ─────────────────────────────────────────────────────────
        when (tab) {
            DepthTab.Sky -> SkyTab(
                skyIdx    = skyIdx,
                onSelect  = { skyIdx = it },
                modifier  = Modifier.fillMaxSize(),
            )
            DepthTab.Scroll -> ScrollTab(
                scrollIdx = scrollIdx,
                onSelect  = { scrollIdx = it },
                modifier  = Modifier.fillMaxSize(),
            )
            DepthTab.Billboards -> BillboardTab(
                sceneIdx = billboardIdx,
                onSelect = { billboardIdx = it },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

// ── Sky tab ───────────────────────────────────────────────────────────────────

@Composable
private fun SkyTab(skyIdx: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        OGAtmosphereView(
            spec     = SKY_PRESETS[skyIdx].spec,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SKY_PRESETS.forEachIndexed { i, p ->
                FilterChip(
                    selected = skyIdx == i,
                    onClick  = { onSelect(i) },
                    label    = { Text(p.label, fontSize = 12.sp) },
                )
            }
        }
    }
}

// ── Scroll tab ────────────────────────────────────────────────────────────────

@Composable
private fun ScrollTab(scrollIdx: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        OGScrollDepthView(
            spec     = SCROLL_PRESETS[scrollIdx].spec,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SCROLL_PRESETS.forEachIndexed { i, p ->
                FilterChip(
                    selected = scrollIdx == i,
                    onClick  = { onSelect(i) },
                    label    = { Text(p.label, fontSize = 12.sp) },
                )
            }
        }
    }
}

// ── Billboard tab ─────────────────────────────────────────────────────────────

@Composable
private fun BillboardTab(sceneIdx: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val billSpec = remember(sceneIdx) { BILLBOARD_SCENES[sceneIdx].spec }
    val billColors = remember(billSpec) { billSpec.items.map { it.resolveColors() } }
    val cam = remember { OGPerspectiveCamera(horizonFraction = 0.42f) }

    var scroll by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = withFrameMillis { it }
        while (true) {
            val now = withFrameMillis { it }
            scroll += 150f * (now - last) / 1000f
            last = now
        }
    }

    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            val w        = size.width
            val h        = size.height
            val horizonY = h * cam.horizonFraction
            val vpX      = w * 0.5f

            // Dark sky
            drawRect(
                Brush.verticalGradient(listOf(Color(0xFF050810.toInt()), Color(0xFF1A2030.toInt())), 0f, horizonY),
                topLeft = Offset.Zero, size = Size(w, horizonY),
            )
            // Ground
            drawRect(
                Brush.verticalGradient(listOf(Color(0xFF0D1008.toInt()), Color(0xFF1A1A14.toInt())), horizonY, h),
                topLeft = Offset(0f, horizonY), size = Size(w, h - horizonY),
            )
            // Billboard overlay
            drawOGBillboards(billSpec, cam, scroll, horizonY, vpX)
        }

        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BILLBOARD_SCENES.forEachIndexed { i, s ->
                FilterChip(
                    selected = sceneIdx == i,
                    onClick  = { onSelect(i) },
                    label    = { Text(s.label, fontSize = 12.sp) },
                )
            }
        }
    }
}
