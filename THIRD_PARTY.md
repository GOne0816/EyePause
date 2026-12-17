# Third-party components

EyePause uses AndroidX CameraX and Lifecycle, Google ML Kit face detection, and MediaPipe Tasks Vision. Dependency versions are listed in [build.gradle](build.gradle).

The bundled [Google MediaPipe Face Landmarker model](https://ai.google.dev/edge/mediapipe/solutions/vision/face_landmarker) is used for on-device iris tracking.

- [Original model bundle (float16, version 1)](https://storage.googleapis.com/mediapipe-models/face_landmarker/face_landmarker/float16/1/face_landmarker.task)
- SHA-256 `64184e229b263107bc2b804c6625db1341ff2bb731874b0bcc2fe6544e0bc9ff`

Third-party software and models remain subject to their respective terms. EyePause is independent of the video services it supports.
