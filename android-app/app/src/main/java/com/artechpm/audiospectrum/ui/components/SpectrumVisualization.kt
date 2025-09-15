package com.artechpm.audiospectrum.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.artechpm.audiospectrum.data.AudioSpectrumData
import kotlin.math.*

@Composable
fun SpectrumVisualization(
    spectrumData: AudioSpectrumData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Audio Spectrum",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Spectrum Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.Black)
                    .border(1.dp, Color.Gray)
            ) {
                drawSpectrum(spectrumData)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Audio Metrics
            AudioMetrics(spectrumData = spectrumData)
        }
    }
}

private fun DrawScope.drawSpectrum(spectrumData: AudioSpectrumData) {
    val canvasWidth = size.width
    val canvasHeight = size.height
    val padding = 20f
    
    val drawWidth = canvasWidth - 2 * padding
    val drawHeight = canvasHeight - 2 * padding
    
    // Draw background
    drawRect(
        color = Color.Black,
        size = Size(canvasWidth, canvasHeight)
    )
    
    // Draw grid
    drawGrid(padding, drawWidth, drawHeight)
    
    // Draw spectrum bars
    drawSpectrumBars(spectrumData, padding, drawWidth, drawHeight)
    
    // Draw frequency labels
    drawFrequencyLabels(padding, drawWidth, drawHeight)
}

private fun DrawScope.drawGrid(
    padding: Float,
    drawWidth: Float,
    drawHeight: Float
) {
    val gridColor = Color.Gray.copy(alpha = 0.3f)
    
    // Horizontal grid lines
    for (i in 0..10) {
        val y = padding + (drawHeight * i / 10)
        drawLine(
            color = gridColor,
            start = Offset(padding, y),
            end = Offset(padding + drawWidth, y),
            strokeWidth = 1f
        )
    }
    
    // Vertical grid lines
    for (i in 0..10) {
        val x = padding + (drawWidth * i / 10)
        drawLine(
            color = gridColor,
            start = Offset(x, padding),
            end = Offset(x, padding + drawHeight),
            strokeWidth = 1f
        )
    }
}

private fun DrawScope.drawSpectrumBars(
    spectrumData: AudioSpectrumData,
    padding: Float,
    drawWidth: Float,
    drawHeight: Float
) {
    val frequencies = spectrumData.frequencies
    val magnitudes = spectrumData.magnitudes
    
    if (frequencies.isEmpty() || magnitudes.isEmpty()) return
    
    val barWidth = drawWidth / frequencies.size
    val maxMagnitude = magnitudes.maxOrNull() ?: 1f
    
    frequencies.forEachIndexed { index, _ ->
        val magnitude = magnitudes[index]
        val barHeight = (magnitude / maxMagnitude) * drawHeight
        
        val x = padding + (index * barWidth)
        val y = padding + drawHeight - barHeight
        
        // Color based on frequency
        val color = getFrequencyColor(frequencies[index])
        
        drawRect(
            color = color,
            topLeft = Offset(x, y),
            size = Size(barWidth * 0.8f, barHeight)
        )
    }
}

private fun DrawScope.drawFrequencyLabels(
    padding: Float,
    drawWidth: Float,
    drawHeight: Float
) {
    val labelColor = Color.White
    val labelSize = 12f
    
    // Frequency labels (simplified)
    val frequencies = listOf("20Hz", "100Hz", "1kHz", "10kHz", "20kHz")
    val positions = listOf(0f, 0.25f, 0.5f, 0.75f, 1f)
    
    frequencies.forEachIndexed { index, freq ->
        val x = padding + (drawWidth * positions[index])
        val y = padding + drawHeight + 15f
        
        drawContext.canvas.nativeCanvas.drawText(
            freq,
            x,
            y,
            android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = labelSize
                textAlign = android.graphics.Paint.Align.CENTER
            }
        )
    }
}

private fun getFrequencyColor(frequency: Float): Color {
    return when {
        frequency < 100 -> Color.Red
        frequency < 1000 -> Color.Yellow
        frequency < 5000 -> Color.Green
        frequency < 10000 -> Color.Cyan
        else -> Color.Blue
    }
}

@Composable
fun AudioMetrics(
    spectrumData: AudioSpectrumData,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        MetricItem(
            label = "Peak",
            value = String.format("%.2f", spectrumData.peak)
        )
        
        MetricItem(
            label = "RMS",
            value = String.format("%.2f", spectrumData.rms)
        )
        
        MetricItem(
            label = "VU",
            value = String.format("%.1f", spectrumData.vu)
        )
        
        MetricItem(
            label = "Crest",
            value = String.format("%.1f", spectrumData.crestFactor)
        )
    }
    
    Spacer(modifier = Modifier.height(8.dp))
    
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        MetricItem(
            label = "Fundamental",
            value = String.format("%.0f Hz", spectrumData.fundamentalFreq)
        )
        
        MetricItem(
            label = "THD",
            value = String.format("%.2f", spectrumData.thd)
        )
        
        MetricItem(
            label = "Dynamic Range",
            value = String.format("%.1f dB", spectrumData.dynamicRange)
        )
    }
}

@Composable
fun MetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}