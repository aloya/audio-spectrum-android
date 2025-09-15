# Professional Audio Spectrum Analyzer

A comprehensive real-time audio spectrum analyzer designed for room acoustics analysis, music mixing, and professional audio engineering. Available as both a web application and Android mobile app.

## 🎵 Features

### Core Functionality
- **Real-time Audio Analysis**: Live spectrum visualization with multiple display modes
- **Ambient Noise Compensation**: Record room baseline and subtract from live audio
- **Instrument Isolation**: Smart mapping of individual instruments and their frequency ranges
- **Professional Audio Meters**: Peak, RMS, VU, and Crest Factor measurements
- **Advanced Analysis**: THD calculation, dynamic range, frequency response analysis

### Visualizations
- **Spectrum Display**: Color-coded frequency bars with instrument range overlays
- **Waterfall Display**: Time-frequency visualization showing audio evolution
- **Instrument Mapping**: Colored boxes showing instrument frequency ranges on spectrum
- **Ambient Overlay**: Dashed line showing recorded ambient noise floor

### Room Acoustics
- **Chirp Test**: RT60 measurement for reverb analysis
- **Echo Detection**: Real-time echo and reflection analysis
- **Room Mode Analysis**: Frequency response analysis for room tuning

### Mixing Recommendations
- **Live Recommendations**: Real-time mixing suggestions with importance levels
- **Instrument Balance**: Suggestions for proper instrument frequency balance
- **Masking Detection**: Identifies frequency masking between instruments
- **Preset Integration**: Common mixing presets for different music styles

## 📱 Platforms

### Web Application (`audio-spectrum-analyzer.html`)
- **Browser-based**: Works in modern browsers with Web Audio API support
- **No Installation**: Simply open the HTML file in your browser
- **Cross-platform**: Works on Windows, macOS, Linux, and mobile browsers
- **Real-time Processing**: Uses Web Audio API for low-latency audio analysis

### Android Application (`android-app/`)
- **Native Performance**: Built with Kotlin and Jetpack Compose
- **Professional UI**: Material Design with dark theme optimized for audio work
- **Background Processing**: Continues analysis when app is backgrounded
- **Android Studio Ready**: Complete project structure for immediate development

## 🚀 Quick Start

### Web Application
1. Open `audio-spectrum-analyzer.html` in your browser
2. Click "Start Analysis" and allow microphone access
3. Record ambient baseline for room compensation
4. Start playing music and see real-time analysis

### Android Application
1. Open `android-app/` in Android Studio
2. Build and run on Android device or emulator
3. Grant microphone permissions when prompted
4. Use the same workflow as the web version

## 🎛️ Controls

### Audio Controls
- **Start/Stop Analysis**: Begin or end audio processing
- **Gain Control**: Adjust input sensitivity
- **FFT Size**: Choose between 256, 512, 1024, 2048, 4096 samples
- **Smoothing**: Reduce flicker in spectrum display

### Recording Features
- **Ambient Recording**: Capture room noise baseline
- **Instrument Mapping**: Isolate and map individual instruments
- **Audio Recording**: Record analysis sessions

### Display Options
- **Spectrum Modes**: Bars, Line, Area, Dots
- **Scale Modes**: Linear, Logarithmic
- **Waterfall Speed**: Adjust time-frequency update rate
- **Visual Feedback**: Toggle various display elements

## 🎯 Use Cases

### Music Production
- **Studio Mixing**: Real-time frequency analysis during recording
- **Live Sound**: Monitor frequency balance during performances
- **Instrument Tuning**: Identify frequency conflicts between instruments

### Room Acoustics
- **Studio Setup**: Analyze room frequency response
- **Speaker Placement**: Optimize speaker positioning
- **Acoustic Treatment**: Identify problem frequencies for treatment

### Audio Engineering
- **Mastering**: Monitor frequency balance during mastering
- **Live Events**: Real-time audio monitoring
- **Educational**: Learn about frequency relationships in audio

## 🔧 Technical Details

### Web Application
- **Web Audio API**: Real-time audio processing
- **Canvas API**: High-performance spectrum visualization
- **FFT Analysis**: Fast Fourier Transform for frequency analysis
- **Responsive Design**: Works on desktop and mobile devices

### Android Application
- **AudioRecord API**: Low-latency audio capture
- **Jetpack Compose**: Modern Android UI framework
- **Kotlin**: Type-safe Android development
- **Material Design**: Professional audio application interface

## 📊 Analysis Features

### Frequency Analysis
- **Peak Detection**: Identify dominant frequencies
- **Harmonic Analysis**: THD calculation and harmonic content
- **Dynamic Range**: Measure audio dynamic range
- **Frequency Response**: Analyze overall frequency characteristics

### Instrument Mapping
- **Automatic Detection**: Smart instrument frequency identification
- **Manual Mapping**: User-guided instrument isolation
- **Range Visualization**: Color-coded frequency range display
- **Overlap Detection**: Identify frequency conflicts between instruments

### Ambient Compensation
- **Noise Floor Recording**: Capture room ambient noise
- **Real-time Subtraction**: Remove ambient noise from live audio
- **SNR Calculation**: Signal-to-noise ratio analysis
- **Masking Threshold**: Dynamic masking threshold calculation

## 🎨 Visual Design

### Color Scheme
- **Professional Dark Theme**: Optimized for low-light audio work
- **Frequency Color Coding**: Different colors for different frequency ranges
- **Instrument Colors**: Unique colors for each instrument type
- **Importance Indicators**: Color-coded recommendation importance

### Layout
- **Control Panel**: All controls organized at the top
- **Live Recommendations**: Real-time suggestions above spectrum
- **Spectrum Display**: Main visualization with instrument overlays
- **Info Panels**: Detailed analysis information below

## 🔒 Permissions

### Web Application
- **Microphone Access**: Required for audio input
- **Browser Compatibility**: Modern browsers with Web Audio API support

### Android Application
- **RECORD_AUDIO**: Required for microphone access
- **INTERNET**: Optional for future cloud features

## 🛠️ Development

### Building the Android App
```bash
cd android-app
./gradlew build
./gradlew assembleDebug
```

### Customization
- **Instrument Profiles**: Modify frequency ranges in code
- **Color Schemes**: Adjust colors in CSS (web) or theme files (Android)
- **Analysis Parameters**: Tune FFT settings and thresholds
- **UI Layout**: Modify HTML/CSS (web) or Compose layouts (Android)

## 📈 Performance

### Web Application
- **60 FPS**: Smooth real-time visualization
- **Low Latency**: Minimal delay between audio input and display
- **Efficient Processing**: Optimized FFT and canvas rendering

### Android Application
- **Native Performance**: Hardware-accelerated audio processing
- **Background Processing**: Continues analysis when app is backgrounded
- **Memory Efficient**: Optimized for mobile device constraints

## 🎵 Music Industry Applications

### Target Users
- **Audio Engineers**: Professional mixing and mastering
- **Musicians**: Real-time frequency monitoring
- **Sound Technicians**: Live event audio management
- **Studio Owners**: Room acoustics analysis
- **Music Producers**: Instrument balance optimization

### Commercial Potential
- **Professional Audio Market**: $2.5B+ industry
- **Mobile Audio Apps**: Growing market segment
- **Subscription Model**: Monthly/yearly access to advanced features
- **Enterprise Licensing**: Studio and venue licensing options

## 📝 License

This project is open source and available under the MIT License.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

## 📞 Support

For technical support or feature requests, please open an issue in the repository.

---

**Professional Audio Spectrum Analyzer** - Bringing professional audio analysis to your browser and mobile device.