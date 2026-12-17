# EyePause 1.0

Personal Android app for hands-free video pause and resume. The build targets Android 16, supports ARM64 phones with a front camera from Android 11 onward and uses the local.eyepause.lite package.

## Start

Open EyePause and grant camera access. Allow notifications for convenient controls. Media mode uses media keys. Smart Auto and Reels require the optional EyePause Reels accessibility service. Only grant this access if you trust the build. Keep Play Protect on.

Turn on detection, play a supported video with audio, and face the screen for a moment before looking away. Calibrate for iris tracking in steady light. When automatic resume is enabled, the front camera can stay active during the selected resume window after EyePause pauses playback. Stop monitoring to release it.

## Changes

- A gaze-triggered pause now waits for a valid return sample. If tracking stays unavailable until timeout, resume manually.
- Old notification and widget controls cannot restart a stopped session with Resume.
- The widget refreshes when the accessibility service connects or disconnects.
- EyePause development logs are disabled in the release variant.

## Build and verify

Use Gradle 9.3.1 with JDK 17 or 21, Android SDK platform 36 and build tools 36.0.0. Set ANDROID_HOME and JAVA_HOME. From this folder run:

    gradle assembleDebug
    gradle assembleRelease

Run tests with PowerShell from this folder:

    ./test.ps1

Release output is unsigned under build/outputs/apk/release. Sign with Android apksigner and verify before installing. Signing keys are deliberately excluded. The personal 1.0 update uses the same local development certificate as 0.9.4 for upgrade compatibility. Use a private production key and separate application ID for public distribution. Review third-party model and dependency licenses before redistribution.

## Limitations and device tests

Muted clips may not trigger audio detection. Other audio can interfere. Media keys depend on the player. Reels and Shorts depend on the accessibility layout and single-tap behavior. Low light, glasses, multiple faces and camera contention may affect tracking. EyePause cannot guarantee precise gaze or playback state.

After updating, check the saved profile and start detection. Test look-away and return on regular YouTube, Shorts, Reels, Gallery and VLC. Check manual pause, scrolling to a new clip, the resume timeout, lock screen, Bluetooth-only mode, Quick Settings and widget controls. Confirm no unintended resumes or taps and that the camera releases when stopped.

## More information

[Privacy and permissions](PRIVACY.md) · [Third-party components](THIRD_PARTY.md)
