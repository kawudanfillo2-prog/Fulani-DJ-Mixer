# Fulani DJ Mixer

Android DJ-mixer prototype built with Kotlin, Jetpack Compose and Android MediaPlayer.

## Implemented in this branch
- Landscape dual-deck screen with independent local audio players.
- Android document picker for loading audio into either deck.
- Per-deck play/pause, cue-to-start, whole-track repeat, seek bar and elapsed/duration display.
- Master volume and crossfader with per-deck output gain.
- Basic pitch-speed adjustment (0.8x–1.2x; pitch changes with speed).
- Three-band EQ through Android's Equalizer effect, where supported by the device.
- Basic room reverb through Android PresetReverb, where supported.
- Playback completion and loading/error state handling.
- GitHub Actions debug APK artifact.

## Important: reference screenshot and imported assets
The exact supplied reference screenshot is **not yet committed to this repository**, and this branch does not yet display it as the app's UI. The source archive also contains binary samples, fonts, presets and MIDI mappings that still need to be imported. The current screen is a functional prototype layout, not a pixel-identical copy of the requested screenshot.

## Still outstanding
- Add the exact screenshot as an Android drawable and implement transparent touch zones without stretching or editing the image.
- Import and connect the sample banks and sampler pads.
- Beat/BPM analysis, beat-grid sync and quantized loops.
- Hot-cue memory points, scratch/platter control and professional waveform rendering.
- Echo, flanger, phaser and filter DSP.
- Audio recording/export and Auto DJ queue/crossfade.
- Device testing for simultaneous playback, audio routing, interruptions and stability.
- Signed release build.

A successful CI build verifies compilation only; it does not prove all audio features work on every Android device.
