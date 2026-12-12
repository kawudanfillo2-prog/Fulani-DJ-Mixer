# Fulani DJ Mixer

Android landscape DJ-mixer prototype built with Kotlin and Jetpack Compose.

## Current implemented controls

- Two independent local audio decks with audio file picking, play/pause, cue-to-start and seeking.
- Master output and crossfader.
- Pitch-rate adjustment using Android PlaybackParams. Speed and pitch are coupled; this is not key-lock time-stretch.
- Manually adjustable BPM per deck. The Sync button matches one deck's playback rate to the BPM value entered for the other deck. BPM is not detected automatically.
- Four stored hot-cue positions per deck.
- Manual A/B loop points and a segment-repeat toggle, alongside whole-track repeat support in the playback controller.
- Three-band Android Equalizer and basic PresetReverb where supported by the handset.
- Eight independent sampler pads. Load an audio file into each pad from device storage, then tap to replay it.
- Deck and mixer panels scroll vertically to fit smaller displays.

## Known limitations

This is an MVP, not a professional low-latency DJ engine. The requested reference screenshot is not yet embedded in the app as a pixel-identical background; the current screen is a Compose-built layout, not an exact copy of that screenshot. The supplied APK archive's 84 OGG sample files and preset assets have not yet been imported into this repository; sampler pads currently load user-selected audio files from the device.

Automatic BPM detection, beat-grid analysis, quantized loops, beat-synced effects, scratch DSP, key-lock/time-stretch, Echo/Flanger/Phaser DSP, a true variable low/high-pass filter, MIDI input, recording of the mixed master output, playlist management and Auto DJ are not implemented. Android audio effects vary by device. Sync uses manually entered BPM values and PlaybackParams, not audio analysis.

## Build

Open in Android Studio with JDK 17 and Android SDK 35, or push to `main` to trigger GitHub Actions. The workflow runs `gradle assembleDebug` and uploads the debug APK as an artifact.

Application ID: `com.fulanidj.mixer`.
