package com.artechpm.audiospectrum.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.artechpm.audiospectrum.viewmodel.AudioAnalysisViewModel
import com.artechpm.audiospectrum.data.RecommendationImportance

@Composable
fun MainScreen(viewModel: AudioAnalysisViewModel) {
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val spectrumData by viewModel.spectrumData.collectAsStateWithLifecycle()
    val recommendations by viewModel.recommendations.collectAsStateWithLifecycle()
    val instrumentProfiles by viewModel.instrumentProfiles.collectAsStateWithLifecycle()
    val isRecordingAmbient by viewModel.isRecordingAmbient.collectAsStateWithLifecycle()
    val isRecordingInstrument by viewModel.isRecordingInstrument.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Audio Spectrum Analyzer",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Control Panel
        ControlPanel(
            isAnalyzing = isAnalyzing,
            isRecordingAmbient = isRecordingAmbient,
            isRecordingInstrument = isRecordingInstrument,
            onStartAnalysis = { viewModel.startAnalysis() },
            onStopAnalysis = { viewModel.stopAnalysis() },
            onRecordAmbient = { viewModel.recordAmbientBaseline() },
            onClearAmbient = { viewModel.clearAmbientBaseline() },
            onStartInstrumentMapping = { instrument -> viewModel.startInstrumentMapping(instrument) },
            onClearInstrumentMap = { viewModel.clearInstrumentMap() }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Spectrum Visualization
        if (spectrumData != null) {
            SpectrumVisualization(
                spectrumData = spectrumData!!,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Start analysis to see spectrum")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Recommendations
        if (recommendations.isNotEmpty()) {
            RecommendationsPanel(
                recommendations = recommendations,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Instrument Profiles
        if (instrumentProfiles.isNotEmpty()) {
            InstrumentProfilesPanel(
                profiles = instrumentProfiles,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ControlPanel(
    isAnalyzing: Boolean,
    isRecordingAmbient: Boolean,
    isRecordingInstrument: Boolean,
    onStartAnalysis: () -> Unit,
    onStopAnalysis: () -> Unit,
    onRecordAmbient: () -> Unit,
    onClearAmbient: () -> Unit,
    onStartInstrumentMapping: (com.artechpm.audiospectrum.data.InstrumentType) -> Unit,
    onClearInstrumentMap: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Controls",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = if (isAnalyzing) onStopAnalysis else onStartAnalysis,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isAnalyzing) "Stop Analysis" else "Start Analysis")
                }
                
                Button(
                    onClick = onRecordAmbient,
                    enabled = !isRecordingAmbient && !isRecordingInstrument,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isRecordingAmbient) "Recording..." else "Record Ambient")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onClearAmbient,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear Ambient")
                }
                
                Button(
                    onClick = onClearInstrumentMap,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear Instruments")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Instrument Mapping",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(
                modifier = Modifier.height(120.dp)
            ) {
                items(com.artechpm.audiospectrum.data.InstrumentType.values().toList()) { instrument ->
                    Button(
                        onClick = { onStartInstrumentMapping(instrument) },
                        enabled = !isRecordingInstrument,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isRecordingInstrument) "Recording..." else instrument.name,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendationsPanel(
    recommendations: List<com.artechpm.audiospectrum.data.Recommendation>,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Live Recommendations",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(recommendations) { recommendation ->
                    RecommendationItem(recommendation = recommendation)
                }
            }
        }
    }
}

@Composable
fun RecommendationItem(
    recommendation: com.artechpm.audiospectrum.data.Recommendation
) {
    val color = when (recommendation.importance) {
        RecommendationImportance.CRITICAL -> Color.Red
        RecommendationImportance.IMPORTANT -> Color(0xFFFF9800)
        RecommendationImportance.MODERATE -> Color(0xFFFFEB3B)
        RecommendationImportance.MINOR -> Color(0xFF4CAF50)
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = recommendation.message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            
            if (recommendation.instrument != null) {
                Text(
                    text = "Instrument: ${recommendation.instrument}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = recommendation.adjustment,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun InstrumentProfilesPanel(
    profiles: Map<com.artechpm.audiospectrum.data.InstrumentType, com.artechpm.audiospectrum.data.InstrumentProfile>,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Instrument Profiles",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(profiles.entries.toList()) { (instrument, profile) ->
                    InstrumentProfileItem(profile = profile)
                }
            }
        }
    }
}

@Composable
fun InstrumentProfileItem(
    profile: com.artechpm.audiospectrum.data.InstrumentProfile
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = profile.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = "Range: ${profile.frequencyRange.first.toInt()}Hz - ${profile.frequencyRange.second.toInt()}Hz",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Text(
                text = "Samples: ${profile.samples}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}