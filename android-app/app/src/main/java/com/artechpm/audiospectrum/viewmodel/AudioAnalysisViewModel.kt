package com.artechpm.audiospectrum.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artechpm.audiospectrum.audio.AudioProcessor
import com.artechpm.audiospectrum.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AudioAnalysisViewModel : ViewModel() {

    private val audioProcessor = AudioProcessor()

    // UI State
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _spectrumData = MutableStateFlow<AudioSpectrumData?>(null)
    val spectrumData: StateFlow<AudioSpectrumData?> = _spectrumData.asStateFlow()

    private val _recommendations = MutableStateFlow<List<Recommendation>>(emptyList())
    val recommendations: StateFlow<List<Recommendation>> = _recommendations.asStateFlow()

    private val _instrumentProfiles = MutableStateFlow<Map<InstrumentType, InstrumentProfile>>(emptyMap())
    val instrumentProfiles: StateFlow<Map<InstrumentType, InstrumentProfile>> = _instrumentProfiles.asStateFlow()

    private val _ambientBaseline = MutableStateFlow<AmbientBaseline?>(null)
    val ambientBaseline: StateFlow<AmbientBaseline?> = _ambientBaseline.asStateFlow()

    private val _roomAcoustics = MutableStateFlow<RoomAcousticsData?>(null)
    val roomAcoustics: StateFlow<RoomAcousticsData?> = _roomAcoustics.asStateFlow()

    // Settings
    private val _fftSize = MutableStateFlow(2048)
    val fftSize: StateFlow<Int> = _fftSize.asStateFlow()

    private val _smoothing = MutableStateFlow(0.8f)
    val smoothing: StateFlow<Float> = _smoothing.asStateFlow()

    private val _gain = MutableStateFlow(1.0f)
    val gain: StateFlow<Float> = _gain.asStateFlow()

    private val _spectrumMode = MutableStateFlow(SpectrumMode.BARS)
    val spectrumMode: StateFlow<SpectrumMode> = _spectrumMode.asStateFlow()

    private val _scaleMode = MutableStateFlow(ScaleMode.LOGARITHMIC)
    val scaleMode: StateFlow<ScaleMode> = _scaleMode.asStateFlow()

    private val _mixingPreset = MutableStateFlow<MixingPreset?>(null)
    val mixingPreset: StateFlow<MixingPreset?> = _mixingPreset.asStateFlow()

    // Status
    private val _isRecordingAmbient = MutableStateFlow(false)
    val isRecordingAmbient: StateFlow<Boolean> = _isRecordingAmbient.asStateFlow()

    private val _isRecordingInstrument = MutableStateFlow(false)
    val isRecordingInstrument: StateFlow<Boolean> = _isRecordingInstrument.asStateFlow()

    private val _currentMappingInstrument = MutableStateFlow<InstrumentType?>(null)
    val currentMappingInstrument: StateFlow<InstrumentType?> = _currentMappingInstrument.asStateFlow()

    init {
        setupAudioProcessor()
    }

    private fun setupAudioProcessor() {
        audioProcessor.onSpectrumData = { data ->
            _spectrumData.value = data
            updateRecommendations(data)
        }
    }

    fun startAnalysis() {
        viewModelScope.launch {
            try {
                audioProcessor.startRecording()
                _isAnalyzing.value = true
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun stopAnalysis() {
        viewModelScope.launch {
            audioProcessor.stopRecording()
            _isAnalyzing.value = false
        }
    }

    fun recordAmbientBaseline() {
        viewModelScope.launch {
            _isRecordingAmbient.value = true
            audioProcessor.recordAmbientBaseline { baseline ->
                _ambientBaseline.value = baseline
                _isRecordingAmbient.value = false
            }
        }
    }

    fun clearAmbientBaseline() {
        _ambientBaseline.value = null
    }

    fun startInstrumentMapping(instrument: InstrumentType) {
        _currentMappingInstrument.value = instrument
        _isRecordingInstrument.value = true
        
        viewModelScope.launch {
            audioProcessor.recordInstrumentSamples(instrument) { profile ->
                val currentProfiles = _instrumentProfiles.value.toMutableMap()
                currentProfiles[instrument] = profile
                _instrumentProfiles.value = currentProfiles
                _isRecordingInstrument.value = false
                _currentMappingInstrument.value = null
            }
        }
    }

    fun clearInstrumentMap() {
        _instrumentProfiles.value = emptyMap()
    }

    fun updateFFTSize(size: Int) {
        _fftSize.value = size
        audioProcessor.setFFTSize(size)
    }

    fun updateSmoothing(smoothing: Float) {
        _smoothing.value = smoothing
        audioProcessor.setSmoothing(smoothing)
    }

    fun updateGain(gain: Float) {
        _gain.value = gain
        audioProcessor.setGain(gain)
    }

    fun updateSpectrumMode(mode: SpectrumMode) {
        _spectrumMode.value = mode
    }

    fun updateScaleMode(mode: ScaleMode) {
        _scaleMode.value = mode
    }

    fun updateMixingPreset(preset: MixingPreset?) {
        _mixingPreset.value = preset
    }

    private fun updateRecommendations(data: AudioSpectrumData) {
        val newRecommendations = mutableListOf<Recommendation>()
        
        // Analyze frequency balance
        val ambient = _ambientBaseline.value
        if (ambient != null) {
            // Compare with ambient baseline
            val maskingThreshold = calculateMaskingThreshold(ambient.spectrum)
            
            for (i in data.frequencies.indices) {
                val freq = data.frequencies[i]
                val magnitude = data.magnitudes[i]
                val ambientLevel = ambient.spectrum[i]
                
                if (magnitude > ambientLevel + maskingThreshold) {
                    val importance = when {
                        magnitude > ambientLevel + 20f -> RecommendationImportance.CRITICAL
                        magnitude > ambientLevel + 15f -> RecommendationImportance.IMPORTANT
                        magnitude > ambientLevel + 10f -> RecommendationImportance.MODERATE
                        else -> RecommendationImportance.MINOR
                    }
                    
                    newRecommendations.add(
                        Recommendation(
                            id = "freq_${freq.toInt()}",
                            message = "Frequency ${freq.toInt()}Hz is ${if (magnitude > ambientLevel) "too loud" else "too quiet"}",
                            importance = importance,
                            frequency = freq,
                            adjustment = if (magnitude > ambientLevel) "Reduce by ${(magnitude - ambientLevel).toInt()}dB" else "Increase by ${(ambientLevel - magnitude).toInt()}dB"
                        )
                    )
                }
            }
        }
        
        // Analyze instrument ranges
        val profiles = _instrumentProfiles.value
        for ((instrument, profile) in profiles) {
            val instrumentFreqs = data.frequencies.filter { 
                it >= profile.frequencyRange.first && it <= profile.frequencyRange.second 
            }
            
            if (instrumentFreqs.isNotEmpty()) {
                val avgMagnitude = instrumentFreqs.map { freq ->
                    val index = data.frequencies.indexOfFirst { it == freq }
                    if (index >= 0) data.magnitudes[index] else 0f
                }.average().toFloat()
                
                if (avgMagnitude > profile.averageMagnitude * 1.5f) {
                    newRecommendations.add(
                        Recommendation(
                            id = "instrument_${instrument.name}",
                            message = "${instrument.name} is too loud in mix",
                            importance = RecommendationImportance.IMPORTANT,
                            frequency = (profile.frequencyRange.first + profile.frequencyRange.second) / 2,
                            adjustment = "Reduce ${instrument.name} by ${(avgMagnitude - profile.averageMagnitude).toInt()}dB",
                            instrument = instrument.name
                        )
                    )
                }
            }
        }
        
        _recommendations.value = newRecommendations.take(10) // Limit to 10 recommendations
    }

    private fun calculateMaskingThreshold(ambientSpectrum: FloatArray): Float {
        // Simple masking threshold calculation
        return ambientSpectrum.average().toFloat() * 0.1f
    }

    override fun onCleared() {
        super.onCleared()
        audioProcessor.stopRecording()
    }
}