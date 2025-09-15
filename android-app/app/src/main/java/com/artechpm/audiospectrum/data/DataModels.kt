package com.artechpm.audiospectrum.data

data class AudioSpectrumData(
    val frequencies: FloatArray,
    val magnitudes: FloatArray,
    val timeData: FloatArray,
    val peak: Float,
    val rms: Float,
    val vu: Float,
    val crestFactor: Float,
    val fundamentalFreq: Float,
    val thd: Float,
    val dynamicRange: Float
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as AudioSpectrumData

        if (!frequencies.contentEquals(other.frequencies)) return false
        if (!magnitudes.contentEquals(other.magnitudes)) return false
        if (!timeData.contentEquals(other.timeData)) return false
        if (peak != other.peak) return false
        if (rms != other.rms) return false
        if (vu != other.vu) return false
        if (crestFactor != other.crestFactor) return false
        if (fundamentalFreq != other.fundamentalFreq) return false
        if (thd != other.thd) return false
        if (dynamicRange != other.dynamicRange) return false

        return true
    }

    override fun hashCode(): Int {
        var result = frequencies.contentHashCode()
        result = 31 * result + magnitudes.contentHashCode()
        result = 31 * result + timeData.contentHashCode()
        result = 31 * result + peak.hashCode()
        result = 31 * result + rms.hashCode()
        result = 31 * result + vu.hashCode()
        result = 31 * result + crestFactor.hashCode()
        result = 31 * result + fundamentalFreq.hashCode()
        result = 31 * result + thd.hashCode()
        result = 31 * result + dynamicRange.hashCode()
        return result
    }
}

data class Recommendation(
    val id: String,
    val message: String,
    val importance: RecommendationImportance,
    val frequency: Float,
    val adjustment: String,
    val instrument: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class RecommendationImportance {
    CRITICAL, IMPORTANT, MODERATE, MINOR
}

data class InstrumentProfile(
    val name: String,
    val frequencyRange: Pair<Float, Float>,
    val peakFrequencies: List<Float>,
    val averageMagnitude: Float,
    val samples: Int = 0
)

data class AmbientBaseline(
    val spectrum: FloatArray,
    val timestamp: Long,
    val samples: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as AmbientBaseline

        if (!spectrum.contentEquals(other.spectrum)) return false
        if (timestamp != other.timestamp) return false
        if (samples != other.samples) return false

        return true
    }

    override fun hashCode(): Int {
        var result = spectrum.contentHashCode()
        result = 31 * result + timestamp.hashCode()
        result = 31 * result + samples
        return result
    }
}

data class RoomAcousticsData(
    val rt60: Float,
    val echoDetected: Boolean,
    val roomModes: List<Float>,
    val frequencyResponse: FloatArray,
    val reverbTime: Float
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RoomAcousticsData

        if (rt60 != other.rt60) return false
        if (echoDetected != other.echoDetected) return false
        if (roomModes != other.roomModes) return false
        if (!frequencyResponse.contentEquals(other.frequencyResponse)) return false
        if (reverbTime != other.reverbTime) return false

        return true
    }

    override fun hashCode(): Int {
        var result = rt60.hashCode()
        result = 31 * result + echoDetected.hashCode()
        result = 31 * result + roomModes.hashCode()
        result = 31 * result + frequencyResponse.contentHashCode()
        result = 31 * result + reverbTime.hashCode()
        return result
    }
}

data class MixingPreset(
    val name: String,
    val targetCurve: FloatArray,
    val description: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MixingPreset

        if (name != other.name) return false
        if (!targetCurve.contentEquals(other.targetCurve)) return false
        if (description != other.description) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + targetCurve.contentHashCode()
        result = 31 * result + description.hashCode()
        return result
    }
}

enum class SpectrumMode {
    BARS, LINE, AREA, DOTS
}

enum class ScaleMode {
    LINEAR, LOGARITHMIC
}

enum class InstrumentType {
    BASS_DRUM, SNARE_DRUM, HI_HAT, GUITAR, BASS_GUITAR, VOCALS, PIANO, OTHER
}