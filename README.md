<h1 align="center">EyePause</h1>

<p align="center">
  <strong>Look away to pause. Look back to resume.</strong><br>
  Hands-free video playback for Android using on-device face and eye tracking.
</p>

<p align="center">
  <a href="https://github.com/GOne0816/EyePause/releases/download/v1.0/EyePause-1.0.apk"><img src="docs/images/download.svg" width="264" alt="Download EyePause v1.0 APK"></a>
  <br>
  Android 11+ · ARM64 · Front camera · 43.7 MB
</p>

<p align="center">
  <a href="https://github.com/GOne0816/EyePause/releases/tag/v1.0">Release notes</a> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="PRIVACY.md">Privacy</a> ·
  <a href="https://github.com/GOne0816/EyePause/issues">Report a bug</a>
</p>

## Screenshots

<p align="center">
  <a href="docs/images/dashboard.png"><img src="docs/images/dashboard.png" width="31%" alt="EyePause dashboard with Smart Auto, instant pause and battery saver"></a>
  &nbsp;
  <a href="docs/images/tracking.png"><img src="docs/images/tracking.png" width="31%" alt="Eye tracking with sensitivity settings and personal calibration"></a>
  &nbsp;
  <a href="docs/images/controls.png"><img src="docs/images/controls.png" width="31%" alt="Smart controls with resume timing, Bluetooth and per-app settings"></a>
</p>

<p align="center"><sub>EyePause 1.0 on Samsung Galaxy S23 FE · Android 16</sub></p>

## Quick start

1. [Download the APK](https://github.com/GOne0816/EyePause/releases/download/v1.0/EyePause-1.0.apk) and install it. Keep Play Protect enabled. Open EyePause and grant camera access.
2. Choose a **Playback mode** below. For a first test without Accessibility access, select **Media buttons** with a player that responds to headset controls.
3. Pick a **Pause delay**. Try one second first, or choose **Instant** for the fastest response.
4. Turn on **Fast auto-resume** if you want playback to restart when you look back. Choose a window of 5 to 60 seconds in **Smart controls**.
5. Tap **Start detection**, play a video with sound and face the screen for a moment. Look away, then look back within the resume window.

**Want to pause with just your eyes?** Open **Eye tracking**, hold the phone at your usual viewing distance and follow the five calibration dots in steady light. Choose a lower sensitivity if small movements trigger pauses.

## Playback modes

| Mode | When to use it | Accessibility |
| --- | --- | --- |
| **Smart Auto** | Switch between enabled apps. Set a separate delay for each player, including YouTube, Shorts, Instagram Reels, VLC and Samsung Gallery. | Required |
| **Reels only** | Watch full-screen Instagram Reels in portrait with sound on. | Required |
| **Media buttons** | Send standard Android play and pause commands. Android chooses the receiving player. | Not required |

Use the **Quick Settings tile** or **home screen widget** to control detection without opening EyePause. **Bluetooth audio only** waits for headphones or a speaker to connect. Battery saver reduces tracking frequency, and thermal protection pauses camera use when the phone gets too hot.

## Camera and privacy

EyePause processes camera frames on your device. It stores calibration values locally and does not save photos or video. The APK has no Internet permission.

- **Fast auto-resume** keeps the camera active after EyePause pauses a video, up to the selected timeout. Only pauses initiated by EyePause qualify for automatic resume. Stop detection to release the camera.
- **EyePause Reels** is an Accessibility service that can inspect screen content and perform taps. Smart Auto uses it to identify the active app. Reels and Shorts use it to tap the player. Enable it only if you trust the build.

Read the [privacy and permissions guide](PRIVACY.md) before granting access.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| A video keeps playing | Turn on sound and check that the app is enabled in Smart controls. Muted clips may go undetected. |
| Reels or Shorts do not pause | Check that a single tap toggles playback in your app version. Layout changes can affect detection. |
| Playback stays paused | Check Fast auto-resume and the timeout. A manual tap, a different clip or a Bluetooth connection change can cancel a pending resume. After a gaze-triggered pause, EyePause waits for a valid gaze reading. |
| Tracking feels inconsistent | Improve lighting, keep one face in view and recalibrate. Glasses and changing the phone angle can affect results. |

Player support varies by device and app version. If you [open an issue](https://github.com/GOne0816/EyePause/issues), include your device, Android version, player version, playback mode and steps to reproduce.

## Build and test

Use Gradle 9.3.1, JDK 17 or 21, Android SDK platform 36 and Build Tools 36.0.0. Set `ANDROID_HOME` and `JAVA_HOME`, then run these commands from the repository root.

```sh
gradle assembleDebug
gradle assembleRelease
```

Run the logic tests in PowerShell.

```powershell
./test.ps1
```

The release task produces an unsigned APK in `build/outputs/apk/release/`. Sign and verify it with Android `apksigner`. The published v1.0 APK retains the development certificate used by v0.9.4 for in-place updates. Signing keys are excluded from this repository.

<details>
<summary>Verify the v1.0 APK with SHA-256</summary>

```text
7c54f7bbee50857dbbab7e3714f61dd50a987a2c88721eef66fb0f67db9e7a26
```

</details>

[Third-party components and model information](THIRD_PARTY.md)
