package com.example.jalon.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.example.jalon.ui.theme.*

fun Modifier.glass(tint: Color, shape: Shape): Modifier = this
    .clip(shape)
    .background(tint.copy(alpha = 0.6f))
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.08f)),
        ),
        shape = shape,
    )

@Composable
fun AuroraBackground(content: @Composable BoxScope.() -> Unit) {
    val base = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(base)
                val radius = size.width * 0.8f
                fun halo(color: Color, center: Offset) = drawCircle(
                    brush = Brush.radialGradient(
                        listOf(color.copy(alpha = 0.28f), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
                halo(Blue, Offset(0f, size.height * 0.1f))
                halo(Violet, Offset(size.width, size.height * 0.4f))
                halo(Coral, Offset(size.width * 0.2f, size.height))
            },
        content = content,
    )
}

@Composable
fun GlassPage(
    title: String,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        content()
    }
}