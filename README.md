# Fulani DJ Mixer

A new Android DJ-mixer project using Kotlin, Jetpack Compose, and Android MediaPlayer.

## Current app foundation
- Landscape dual-deck layout (Deck A / Deck B)
- Select local audio files using Android document picker
- Play, pause, cue-to-start, and per-deck loop
- Master volume and crossfader
- Basic playback pitch adjustment
- Dark mixer UI with blue/pink deck accents
- GitHub Actions debug APK workflow

## Build
GitHub Actions builds a debug APK on pushes to `main` and uploads it as the artifact `Fulani-DJ-Mixer-debug`.

Open the **Actions** tab, select the latest successful **Android CI** run, and download the artifact.

## Not yet implemented / verified
This is an early playable foundation, not yet a complete VirtualDJ replacement. The supplied reference screenshot and extracted sample-bank assets still need to be committed into this remote repository. Advanced beat-grid analysis, BPM detection/beatmatching, 3-band EQ DSP, effects rack (echo/reverb/flanger/phaser), hot cues, loop length controls, sampler sample loading, recording, and Auto DJ remain future implementation and device-test tasks.

## Package
`com.fulanidj.mixer`
