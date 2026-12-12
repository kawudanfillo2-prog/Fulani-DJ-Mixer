# Fulani DJ Mixer

Android landscape DJ-mixer prototype built with Kotlin and Jetpack Compose.

## Current working controls

- Two independent local audio decks with file picking, play/pause, cue-to-start and seek.
- Master output and crossfader.
- Pitch-rate adjustment (0.8x–1.2x) using Android PlaybackParams; pitch changes with speed.
- Manual BPM fields per deck and a Sync button that matches the selected deck to the other deck's entered BPM value. BPM is manually entered; this app does not detect BPM or analyse beats automatically.
- Four stored hot-cue positions per deck.
- Whole-track repeat per deck.
- Three-band Android Equalizer and basic PresetReverb where supported by the handset.
- Eight independently loadable sample pads. Select an audio file for a pad, then tap it to replay.

## Important limitations

This is still an MVP and not a professional low-latency DJ engine. The reference screenshot has not yet been embedded into the repository as a pixel-identical app background. The current screen is a functional Compose layout and is not a faithful reproduction of that screenshot. The supplied APK archive contains 84 OGG sample files and preset assets, but these have not yet been bundled into this repository; the eight pads currently load samples selected from the device. Automatic BPM detection, beat-grid/quantized loops, beat-synced effects, scratch DSP, key-lock time-stretch, Echo/Flanger/Phaser, true low/high-pass filter, playlist queue, MIDI input, recording of the mixed master output, and Auto DJ are not implemented.

Android `MediaPlayer` is used for deck playback. Android audio effects vary by device. Manual tempo sync is based on user-entered BPM values, not audio analysis. Pitch and playback speed are coupled.

## Build

Open in Android Studio with JDK 17 and Android SDK 35, or push to `main` to trigger GitHub Actions. The workflow runs `gradle assembleDebug` and uploads the debug APK as an artifact.

Application ID: `com.fulanidj.mixer`.
