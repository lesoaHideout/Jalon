package com.example.jalon.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

@Composable
fun AgendaPage(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val marginColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val x = 40.dp.toPx()
                drawLine(marginColor, Offset(x, 0f), Offset(x, size.height), 1.5.dp.toPx())
            }
            .padding(start = 56.dp, end = 20.dp, top = 24.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        content()
    }
}