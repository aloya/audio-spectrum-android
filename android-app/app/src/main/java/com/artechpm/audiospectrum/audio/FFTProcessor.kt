package com.artechpm.audiospectrum.audio

import kotlin.math.*

class FFTProcessor {
    
    fun fft(input: FloatArray): Pair<FloatArray, FloatArray> {
        val n = input.size
        val frequencies = FloatArray(n / 2)
        val magnitudes = FloatArray(n / 2)
        
        // Generate frequency bins
        for (i in 0 until n / 2) {
            frequencies[i] = i.toFloat() * 44100f / n
        }
        
        // Apply window function (Hanning window)
        val windowed = input.mapIndexed { index, value ->
            value * (0.5 * (1 - cos(2 * PI * index / (n - 1))))
        }.toFloatArray()
        
        // Perform FFT
        val fftResult = performFFT(windowed)
        
        // Calculate magnitudes
        for (i in 0 until n / 2) {
            val real = fftResult[i * 2]
            val imag = fftResult[i * 2 + 1]
            magnitudes[i] = sqrt(real * real + imag * imag)
        }
        
        return Pair(frequencies, magnitudes)
    }
    
    private fun performFFT(input: FloatArray): FloatArray {
        val n = input.size
        val output = input.clone()
        
        // Bit-reverse permutation
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            
            if (i < j) {
                val temp = output[i]
                output[i] = output[j]
                output[j] = temp
            }
        }
        
        // Cooley-Tukey FFT
        var length = 2
        while (length <= n) {
            val angle = -2 * PI / length
            val wlenReal = cos(angle)
            val wlenImag = sin(angle)
            
            var i = 0
            while (i < n) {
                var wReal = 1.0
                var wImag = 0.0
                
                for (j in 0 until length / 2) {
                    val u = output[i + j]
                    val v = output[i + j + length / 2]
                    
                    val tReal = u + v
                    val tImag = 0.0
                    
                    output[i + j] = tReal.toFloat()
                    output[i + j + length / 2] = ((u - v) * wReal - tImag * wImag).toFloat()
                    
                    val nextWReal = wReal * wlenReal - wImag * wlenImag
                    val nextWImag = wReal * wlenImag + wImag * wlenReal
                    wReal = nextWReal
                    wImag = nextWImag
                }
                
                i += length
            }
            length *= 2
        }
        
        return output
    }
}