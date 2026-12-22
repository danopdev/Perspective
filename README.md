# Perspective #

Android application to fix perspective in photos.
Internaly it uses OpenCL to load / save and warp photos.

There is an auto-detection (but doesn't work correctly all the time).
If detected corners are invalid, the current selection is kept.

For edit mode you can lock a direction (horizontal or vertical) so you can move points only in one direction.

* [Screenshots](#screenshots)
* [Release build](#release-build)
* [To Do](#to-do)

## Screenshots ##

Initial perspective | Auto-detected perspective | Warped preview
--- | --- | ---
![Initial perspective](examples/screenshots/initial_perspective_small.jpg) | ![Warped perspective](examples/screenshots/auto_perspective_small.jpg) | ![Warped preview](examples/screenshots/warped_preview_small.jpg)

## Release build ##

With JDK 17 and Android SDK Platform 36 installed, run `./build-release.sh` to build the unsigned release APK in `app/build/outputs/apk/release`. Additional arguments are passed to Gradle.

The app supports Android 10 and newer. Edited images are saved to `Pictures/Perspective` without broad storage permission.

The bundled arm64 OpenCV libraries are aligned for 16 KB memory pages.

## To Do ##

* Add "UNDO / REDO" buttons
