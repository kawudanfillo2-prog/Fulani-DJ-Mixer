# Fulani DJ Mixer

A fresh Android DJ mixer project inspired by the supplied DJ Studio NextGen reference layout. The reference screen is preserved as an image asset in the local project; interactive controls are layered over it.

## Android build
The project uses Kotlin, Android Gradle Plugin, and GitHub Actions. Push to `main` to trigger the Android debug build workflow.

## Current implementation status
- Dual-deck interface foundation
- Local audio selection and playback foundation
- Transport controls and mixer UI
- Bundled sample banks, MIDI mapping references, fonts, and waveform shader assets (where licensing permits)
- Debug APK CI workflow

Advanced DSP features such as beatmatching, pitch/time-stretch, full EQ processing, effects chains, recording, and automatic mixing require further implementation and device testing.

## Build locally
Open this repository in Android Studio and run the `app` debug configuration.
