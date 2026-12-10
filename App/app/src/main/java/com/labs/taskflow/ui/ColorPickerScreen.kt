package com.labs.taskflow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ColorPickerScreen(initialColor: Color, onDone: (Color) -> Unit, modifier: Modifier = Modifier) {
    val initial = remember(initialColor) { initialColor.toHsv() }
    var hue by remember { mutableFloatStateOf(initial[0]) }
    var sat by remember { mutableFloatStateOf(initial[1]) }
    val sliderState = rememberSliderState(value = initial[2])
    val brightness = sliderState.value
    val currentColor = Color.hsv(hue, sat, brightness)

    Column(
        modifier = modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(currentColor)
        )
        Column {
            Text("Brightness: ${(brightness * 100).roundToInt()}%")
            Slider(state = sliderState, onValueChange = { sliderState.value = it })
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        hue = (change.position.x / size.width * 360f).coerceIn(0f, 360f)
                        sat = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                    }
                }
        ) {
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                )
            )
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.White)))
            drawRect(Color.Black.copy(alpha = 1f - brightness))
            val center = Offset(size.width * (hue / 360f), size.height * (1f - sat))
            drawCircle(color = Color.White, radius = 26f, center = center, style = Stroke(width = 5f))
            drawCircle(color = currentColor, radius = 16f, center = center)
        }
        Button(onClick = { onDone(currentColor) }, modifier = Modifier.align(Alignment.End)) {
            Text("Done")
        }
    }
}

private fun Color.toHsv(): FloatArray {
    val r = red; val g = green; val b = blue
    val mx = max(r, max(g, b)); val mn = min(r, min(g, b)); val d = mx - mn
    val h = when {
        d <= 0f -> 0f
        mx <= r -> 60f * (((g - b) / d + 6f) % 6f)
        mx <= g -> 60f * ((b - r) / d + 2f)
        else -> 60f * ((r - g) / d + 4f)
    }
    val s = if (mx <= 0f) 0f else d / mx
    return floatArrayOf(h, s, mx)
}

@Preview(showBackground = true)
@Preview(showBackground = true, widthDp = 800, heightDp = 360, name = "Landscape")
@Composable
fun ColorPickerPreview() {
    ColorPickerScreen(initialColor = Color.Red, onDone = {})
}
