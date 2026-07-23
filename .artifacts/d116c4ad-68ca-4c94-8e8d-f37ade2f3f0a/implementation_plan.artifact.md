# Implementation Plan - Modernization: Android 16 (API 36) & Dependency Updates

This plan outlines the steps to upgrade the application to target Android 16 (API level 36) and update all project dependencies to their latest stable versions for maximum security and performance.

## User Review Required

> [!IMPORTANT]
> - **SDK 36 Jump**: This is the latest cutting-edge API level. Some legacy behaviors might change, especially regarding background processes and storage.
> - **Dependency Refresh**: Updating core security libraries (Bouncy Castle, Conscrypt) and UI libraries (Material 3) ensures compatibility with the new SDK but may require minor code adjustments.

## Proposed Changes

### 1. Build Configuration & SDK

#### [MODIFY] [build.gradle.kts](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/build.gradle.kts)
- Set `compileSdk` to `36`.
- Set `targetSdk` to `36`.

### 2. Dependency Management

#### [MODIFY] [libs.versions.toml](file:///C:/Users/bla/NexusAndroidAdbSecurity/gradle/libs.versions.toml)
Update the following versions to their latest stable releases:
- **Kotlin**: `2.2.21` -> `2.4.10`
- **Material**: `1.13.0` -> `1.14.0`
- **Conscrypt**: `2.5.3` -> `2.6.1`
- **Bouncy Castle**: Replace `bcpkix-jdk15on` (`1.70`) with **`bcpkix-jdk18on`** (`1.85`).
- **Libadb-android**: `3.1.0` -> `3.1.1`
- **AGP**: Ensure it remains at `9.3.0`.

### 3. Java Interface Adjustments

#### [MODIFY] [ConsolidatedWebAppInterface.java](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/java/com/example/nexus/interfaces/ConsolidatedWebAppInterface.java)
- Ensure all `PackageManager` calls are compatible with API 36 restrictions.
- Update any deprecated method calls resulting from the library upgrades.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:assembleDebug` to verify the build lifecycle with the new versions.
- Check for "Duplicate Class" or "Incompatible Version" errors during sync.

### Manual Verification
1. **Connectivity**: Test ADB pairing and shell execution.
2. **Security**: Verify that TLS/SSL components (using updated Conscrypt/Bouncy Castle) initialize correctly.
3. **UI**: Check that the Material UI components render correctly under the new SDK.
