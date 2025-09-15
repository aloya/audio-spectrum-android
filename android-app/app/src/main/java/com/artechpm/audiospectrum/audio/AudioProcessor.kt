package com.artechpm.audiospectrum.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.artechpm.audiospectrum.data.AudioSpectrumData
import com.artechpm.audiospectrum.data.AmbientBaseline
import com.artechpm.audiospectrum.data.InstrumentType
import com.artechpm.audiospectrum.data.InstrumentProfile
import kotlinx.coroutines.*
import kotlin.math.*

class AudioProcessor {
    
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private var recordingJob: Job? = null
    
    private var fftSize = 2048
    private var smoothing = 0.8f
    private var gain = 1.0f
    
    private val fftProcessor = FFTProcessor()
    private val sampleRate = 44100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    
    private var previousMagnitudes: FloatArray? = null
    
    var onSpectrumData: ((AudioSpectrumData) -> Unit)? = null
    
    fun startRecording() {
        if (isRecording) return
        
        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize
        )
        
        audioRecord?.startRecording()
        isRecording = true
        
        recordingJob = CoroutineScope(Dispatchers.IO).launch {
            processAudio()
        }
    }
    
    fun stopRecording() {
        isRecording = false
        recordingJob?.cancel()
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
    
    private suspend fun processAudio() {
        val bufferSize = fftSize
        val buffer = ShortArray(bufferSize)
        
        while (isRecording) {
            val bytesRead = audioRecord?.read(buffer, 0, bufferSize) ?: 0
            
            if (bytesRead > 0) {
                val audioData = buffer.map { it.toFloat() / Short.MAX_VALUE }.toFloatArray()
                val spectrumData = processAudioData(audioData)
                onSpectrumData?.invoke(spectrumData)
            }
            
            delay(50) // ~20 FPS
        }
    }
    
    private fun processAudioData(audioData: FloatArray): AudioSpectrumData {
        // Apply gain
        val gainedData = audioData.map { it * gain }.toFloatArray()
        
        // Calculate FFT
        val fftResult = fftProcessor.fft(gainedData)
        val frequencies = fftResult.first
        val magnitudes = fftResult.second
        
        // Apply smoothing
        val smoothedMagnitudes = if (previousMagnitudes != null) {
            magnitudes.mapIndexed { index, current ->
                val previous = previousMagnitudes!![index]
                previous * smoothing + current * (1 - smoothing)
            }.toFloatArray()
        } else {
            magnitudes
        }
        previousMagnitudes = smoothedMagnitudes
        
        // Calculate audio metrics
        val peak = gainedData.maxOrNull() ?: 0f
        val rms = sqrt(gainedData.map { it * it }.average()).toFloat()
        val vu = 20 * log10(rms + 1e-10f)
        val crestFactor = if (rms > 0) peak / rms else 0f
        val fundamentalFreq = findFundamentalFrequency(frequencies, smoothedMagnitudes)
        val thd = calculateTHD(smoothedMagnitudes)
        val dynamicRange = calculateDynamicRange(smoothedMagnitudes)
        
        return AudioSpectrumData(
            frequencies = frequencies,
            magnitudes = smoothedMagnitudes,
            timeData = gainedData,
            peak = peak,
            rms = rms,
            vu = vu,
            crestFactor = crestFactor,
            fundamentalFreq = fundamentalFreq,
            thd = thd,
            dynamicRange = dynamicRange
        )
    }
    
    fun recordAmbientBaseline(callback: (AmbientBaseline) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val samples = mutableListOf<FloatArray>()
            val duration = 5000L // 5 seconds
            val startTime = System.currentTimeMillis()
            
            while (System.currentTimeMillis() - startTime < duration) {
                val bufferSize = fftSize
                val buffer = ShortArray(bufferSize)
                val bytesRead = audioRecord?.read(buffer, 0, bufferSize) ?: 0
                
                if (bytesRead > 0) {
                    val audioData = buffer.map { it.toFloat() / Short.MAX_VALUE }.toFloatArray()
                    val fftResult = fftProcessor.fft(audioData)
                    samples.add(fftResult.second)
                }
                
                delay(100)
            }
            
            // Average all samples
            val averagedSpectrum = if (samples.isNotEmpty()) {
                val sum = FloatArray(samples[0].size)
                samples.forEach { sample ->
                    sample.forEachIndexed { index, value ->
                        sum[index] += value
                    }
                }
                sum.map { it / samples.size }.toFloatArray()
            } else {
                FloatArray(fftSize / 2)
            }
            
            val baseline = AmbientBaseline(
                spectrum = averagedSpectrum,
                timestamp = System.currentTimeMillis(),
                samples = samples.size
            )
            
            callback(baseline)
        }
    }
    
    fun recordInstrumentSamples(instrument: InstrumentType, callback: (InstrumentProfile) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val samples = mutableListOf<FloatArray>()
            val duration = 10000L // 10 seconds
            val startTime = System.currentTimeMillis()
            
            while (System.currentTimeMillis() - startTime < duration) {
                val bufferSize = fftSize
                val buffer = ShortArray(bufferSize)
                val bytesRead = audioRecord?.read(buffer, 0, bufferSize) ?: 0
                
                if (bytesRead > 0) {
                    val audioData = buffer.map { it.toFloat() / Short.MAX_VALUE }.toFloatArray()
                    val fftResult = fftProcessor.fft(audioData)
                    samples.add(fftResult.second)
                }
                
                delay(100)
            }
            
            // Analyze samples to create instrument profile
            val profile = analyzeInstrumentSamples(samples, instrument)
            callback(profile)
        }
    }
    
    private fun analyzeInstrumentSamples(samples: List<FloatArray>, instrument: InstrumentType): InstrumentProfile {
        if (samples.isEmpty()) {
            return InstrumentProfile(
                name = instrument.name,
                frequencyRange = Pair(0f, 0f),
                peakFrequencies = emptyList(),
                averageMagnitude = 0f,
                samples = 0
            )
        }
        
        val averagedSpectrum = samples.fold(FloatArray(samples[0].size)) { acc, sample ->
            sample.forEachIndexed { index, value ->
                acc[index] += value
            }
            acc
        }.map { it / samples.size }.toFloatArray()
        
        // Find frequency range
        val threshold = averagedSpectrum.maxOrNull()!! * 0.1f
        val activeIndices = averagedSpectrum.mapIndexedNotNull { index, value ->
            if (value > threshold) index else null
        }
        
        val frequencyRange = if (activeIndices.isNotEmpty()) {
            val minFreq = activeIndices.minOrNull()!! * sampleRate / fftSize
            val maxFreq = activeIndices.maxOrNull()!! * sampleRate / fftSize
            Pair(minFreq, maxFreq)
        } else {
            Pair(0f, 0f)
        }
        
        // Find peak frequencies
        val peakFrequencies = averagedSpectrum.mapIndexed { index, value ->
            if (value > threshold) index * sampleRate / fftSize else null
        }.filterNotNull()
        
        val averageMagnitude = averagedSpectrum.average().toFloat()
        
        return InstrumentProfile(
            name = instrument.name,
            frequencyRange = frequencyRange,
            peakFrequencies = peakFrequencies,
            averageMagnitude = averageMagnitude,
            samples = samples.size
        )
    }
    
    private fun findFundamentalFrequency(frequencies: FloatArray, magnitudes: FloatArray): Float {
        val maxIndex = magnitudes.indices.maxByOrNull { magnitudes[it] } ?: 0
        return frequencies[maxIndex]
    }
    
    private fun calculateTHD(magnitudes: FloatArray): Float {
        // Simplified THD calculation
        val fundamental = magnitudes.maxOrNull() ?: 0f
        val harmonics = magnitudes.filter { it > fundamental * 0.1f }.sum()
        return if (fundamental > 0) harmonics / fundamental else 0f
    }
    
    private fun calculateDynamicRange(magnitudes: FloatArray): Float {
        val max = magnitudes.maxOrNull() ?: 0f
        val min = magnitudes.filter { it > 0 }.minOrNull() ?: 0f
        return if (min > 0) 20 * log10(max / min) else 0f
    }
    
    fun setFFTSize(size: Int) {
        fftSize = size
    }
    
    fun setSmoothing(smoothing: Float) {
        this.smoothing = smoothing
    }
    
    fun setGain(gain: Float) {
        this.gain = gain
    }
}