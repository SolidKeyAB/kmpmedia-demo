package com.solidkey.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.math.abs
import kotlin.math.atan2

// ── Camera permission ─────────────────────────────────────────────────────────
// Web: check Permissions API, update state live. The browser shows its own native
// dialog when getUserMedia fires (from OGCameraPreview), so request() just primes it.

@JsFun("""
(onChange) => {
    if (!navigator.permissions) { onChange('denied'); return () => {}; }
    navigator.permissions.query({ name: 'camera' })
        .then(status => {
            onChange(status.state);
            status.onchange = () => onChange(status.state);
        })
        .catch(() => onChange('denied'));
    return () => {};
}
""")
private external fun queryCameraPermission(onChange: (String) -> Unit): JsAny

@JsFun("(fn) => fn()")
private external fun invokeJsFn(fn: JsAny)

@JsFun("() => { navigator.mediaDevices && navigator.mediaDevices.getUserMedia({video:true}).then(s=>s.getTracks().forEach(t=>t.stop())).catch(()=>{}); }")
private external fun primeCameraPermission()

@Composable
actual fun rememberCameraPermission(): CameraPermission {
    var state by remember { mutableStateOf("prompt") }

    DisposableEffect(Unit) {
        val cleanup = queryCameraPermission { s -> state = s }
        onDispose { invokeJsFn(cleanup) }
    }

    return CameraPermission(
        granted = state == "granted",
        request = { primeCameraPermission() }
    )
}

// ── Device tilt ───────────────────────────────────────────────────────────────
// Web DeviceMotionEvent: accelerationIncludingGravity.{x,y,z} like a gyroscope.
// Pitch = angle around X axis via atan2(z, y), normalized the same way as Android.

private const val PITCH_NEUTRAL = 0.85f
private const val PITCH_SPAN = 0.70f
private const val PITCH_DEADZONE = 0.06f
private const val SMOOTH_ALPHA = 0.18f

@JsFun("() => typeof DeviceMotionEvent !== 'undefined'")
private external fun isDeviceMotionAvailable(): Boolean

@JsFun("""
(onMotion) => {
    function handler(e) {
        const g = e.accelerationIncludingGravity;
        if (g) onMotion(g.y || 0, g.z || 0);
    }
    window.addEventListener('devicemotion', handler);
    return () => window.removeEventListener('devicemotion', handler);
}
""")
private external fun listenDeviceMotion(onMotion: (Double, Double) -> Unit): JsAny

@Composable
actual fun deviceTiltSupported(): Boolean = remember { isDeviceMotionAvailable() }

@Composable
actual fun rememberDevicePitch(enabled: Boolean): State<Float> {
    val pitch = remember { mutableStateOf(0f) }
    var smoothed by remember { mutableStateOf(Float.NaN) }

    DisposableEffect(enabled) {
        if (!enabled) {
            pitch.value = 0f
            return@DisposableEffect onDispose {}
        }
        val cleanup = listenDeviceMotion { ay, az ->
            val raw = atan2(az.toFloat(), ay.toFloat())
            smoothed = if (smoothed.isNaN()) raw else smoothed + (raw - smoothed) * SMOOTH_ALPHA
            val delta = smoothed - PITCH_NEUTRAL
            var n = (delta / PITCH_SPAN).coerceIn(-1f, 1f)
            if (abs(delta) < PITCH_DEADZONE) n = 0f
            pitch.value = n
        }
        onDispose { invokeJsFn(cleanup) }
    }

    return pitch
}

// ── Photo picker ──────────────────────────────────────────────────────────────
// Web: programmatic <input type="file"> → File API → blob URL → PhotoSource.Url.
// No local file saving possible, but PhotoSource.Url feeds into our real loadImageFromUrl.

@JsFun("""
(onPicked, onError) => {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'image/*';
    input.onchange = () => {
        const file = input.files && input.files[0];
        if (!file) return;
        const url = URL.createObjectURL(file);
        onPicked(url);
    };
    input.click();
}
""")
private external fun openFilePicker(onPicked: (String) -> Unit, onError: (String) -> Unit)

@Composable
actual fun rememberPhotoPicker(
    onPicked: (PhotoSource) -> Unit,
    onError: (String) -> Unit,
): PhotoPickerHandle = remember {
    object : PhotoPickerHandle {
        override fun launch() {
            openFilePicker(
                onPicked = { blobUrl -> onPicked(PhotoSource.Url(blobUrl)) },
                onError = onError
            )
        }
    }
}

// ── GIF saver ─────────────────────────────────────────────────────────────────
// Web: bytes → base64 string → atob → Uint8Array → Blob → <a download> click.
// Passing bytes as base64 avoids the Array<Int> interop restriction in Kotlin/Wasm.

@JsFun("""
(b64, mime, filename) => {
    try {
        const bytes = Uint8Array.from(atob(b64), c => c.charCodeAt(0));
        const blob = new Blob([bytes], { type: mime });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = filename;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        setTimeout(() => URL.revokeObjectURL(url), 1000);
        return true;
    } catch(e) { return false; }
}
""")
private external fun downloadBase64AsFile(b64: String, mime: String, filename: String): Boolean

@OptIn(ExperimentalEncodingApi::class)
@Composable
actual fun rememberGifSaver(): GifSaver = remember {
    GifSaver { name, bytes ->
        try { downloadBase64AsFile(Base64.encode(bytes), "image/gif", "$name.gif") }
        catch (_: Exception) { false }
    }
}

// ── MP4 saver ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalEncodingApi::class)
@Composable
actual fun rememberMp4Saver(): Mp4Saver = remember {
    Mp4Saver { name, bytes ->
        try { downloadBase64AsFile(Base64.encode(bytes), "video/mp4", name) }
        catch (_: Exception) { false }
    }
}
