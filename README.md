# Slippers Switcher

Planned local, cross-platform CLI for backing up your own Spotify playlists to versioned JSON and XLSX (one sheet per playlist). Migration can start from an existing JSON backup. Spotify Web API is the primary source. The preferred destination integration, YouTube Data API, requires YouTube Music compatibility checks. Provider permissions for long-term exports, Liked Songs and cross-service metadata transfer remain unresolved.

Java 21, Gradle Kotlin DSL, CLI first; JavaFX desktop UI after the functional MVP. Windows, macOS and Linux. No server, database or Python runtime.

## Build and test

Install JDK 21 and set JAVA_HOME to its location. From the project root run `./gradlew clean build` on macOS/Linux or `.\gradlew.bat clean build` in Windows PowerShell. The wrapper downloads Gradle and the build resolves test dependencies on first use.

The project currently provides the package skeleton and test infrastructure only. There is no runnable CLI yet.
