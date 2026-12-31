package com.example.physics

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Real AGSL liquid glass shader (Android 13+ / API 33+) with sinusoidal optical refraction
 * and tilt-reactive specular sheen. Safely no-ops on API 24-32 where Compose glass fallback renders.
 */
object LiquidGlassAgsl {
    private const val SHADER_SRC = """
        uniform shader contents;
        uniform float2 uResolution;
        uniform float uTiltX;
        uniform float uTiltY;
        uniform float uStrength;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0, 1.0));
            float wave = sin((uv.x * 12.0) + uTiltX * 3.0) * cos((uv.y * 10.0) + uTiltY * 3.0);
            float2 offset = float2(wave * uStrength * 3.2, wave * uStrength * 2.4);
            half4 col = contents.eval(fragCoord + offset);
            float edge = smoothstep(0.0, 0.20, min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y)));
            float rim = (1.0 - edge) * (0.14 + 0.12 * clamp(uTiltX - uTiltY, -1.0, 1.0));
            return half4(min(col.rgb + half3(rim), half3(1.0)), col.a);
        }
    """

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createShader(): RuntimeShader = RuntimeShader(SHADER_SRC)
}

fun Modifier.liquidGlassRefraction(
    tiltX: Float,
    tiltY: Float,
    strength: Float = 0.8f,
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || strength <= 0.01f) {
        return@composed this
    }
    val shader = remember { runCatching { LiquidGlassAgsl.createShader() }.getOrNull() }
    if (shader == null) {
        this
    } else {
        this.graphicsLayer {
            shader.setFloatUniform("uResolution", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
            shader.setFloatUniform("uTiltX", tiltX.coerceIn(-1f, 1f))
            shader.setFloatUniform("uTiltY", tiltY.coerceIn(-1f, 1f))
            shader.setFloatUniform("uStrength", strength.coerceIn(0f, 1.5f))
            renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "contents")
                .asComposeRenderEffect()
        }
    }
}
