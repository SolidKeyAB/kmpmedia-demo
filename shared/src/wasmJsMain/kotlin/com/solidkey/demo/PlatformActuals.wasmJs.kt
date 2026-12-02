package com.solidkey.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

// ── Camera permission ────────────────────────────────────────────────────────
@Composable
actual fun rememberCameraPermission(): CameraPermission =
    CameraPermission(granted = false, request = {})

// ── Device tilt ──────────────────────────────────────────────────────────────
@Composable
actual fun deviceTiltSupported(): Boolean = false

@Composable
actual fun rememberDevicePitch(enabled: Boolean): State<Float> =
    remember { mutableStateOf(0f) }

// ── Photo picker ─────────────────────────────────────────────────────────────
@Composable
actual fun rememberPhotoPicker(
    onPicked: (PhotoSource) -> Unit,
    onError: (String) -> Unit,
): PhotoPickerHandle = remember {
    object : PhotoPickerHandle {
        override fun launch() = onError("Photo picker not available on web")
    }
}

// ── GIF saver ────────────────────────────────────────────────────────────────
@Composable
actual fun rememberGifSaver(): GifSaver = remember {
    GifSaver { _, _ -> false }
}

// ── MP4 saver ────────────────────────────────────────────────────────────────
@Composable
actual fun rememberMp4Saver(): Mp4Saver = remember {
    Mp4Saver { _, _ -> false }
}
