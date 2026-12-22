# Perspective #

Android application to fix perspective in photos.
Internaly it uses OpenCL to load / save and warp photos.

There is an auto-detection (but doesn't work correctly all the time).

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

On Android 10 and newer, edited images are saved to `Pictures/Perspective`. On Android 7–9, choose the save location in the system file picker. No broad storage permission is required.

The bundled OpenCV native libraries are not 16 KB page-size aligned; they need to be rebuilt or replaced for full compatibility with 16 KB Android devices.

## To Do ##

* Add "UNDO / REDO" buttons
