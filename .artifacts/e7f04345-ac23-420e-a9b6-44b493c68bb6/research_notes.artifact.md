# Bouncy Castle Duplicate Class Conflict Research

## Symptom
The build fails with `Duplicate class` errors between:
- `bcprov-jdk15to18-1.81.jar`
- `bcprov-jdk18on-1.85.jar`

## Current Dependencies
From `app/build.gradle.kts` and `gradle/libs.versions.toml`:
- `libs.bcpkix.jdk18on` -> `org.bouncycastle:bcpkix-jdk18on:1.85` (This likely pulls in `bcprov-jdk18on:1.85`)
- `libs.libadb.android` -> `com.github.MuntashirAkon:libadb-android:3.1.1`
- `libs.sun-security-android` -> `com.github.MuntashirAkon:sun-security-android:1.1`
- `libs.conscrypt.android` -> `org.conscrypt:conscrypt-android:2.6.1`

## Analysis
- `bcprov-jdk15to18` and `bcprov-jdk18on` contain the same classes but have different artifact IDs. Gradle's default conflict resolution (which picks the highest version of the *same* artifact) doesn't work because they are different artifacts.
- `bcprov-jdk18on` is the modern version.
- `bcprov-jdk15to18` is likely being pulled transitively by `libadb-android` or `sun-security-android`.

## Proposed Solution
Use `dependencySubstitution` in the `app/build.gradle.kts` or a `configurations.all` block to replace all instances of `bcprov-jdk15to18` with `bcprov-jdk18on`.
Alternatively, exclude `bcprov-jdk15to18` from the dependencies that pull it in.

## Gradle Issue
`./gradlew help` and `./gradlew :app:dependencies` are failing with `Failed to create service 'AndroidLocationsBuildService'`. This might be due to `agp = "9.3.0"` being used, which seems unusually high (latest stable is 8.5.x).
- I should probably check if downgrading AGP is also needed, but the user specifically asked about the Bouncy Castle error.
