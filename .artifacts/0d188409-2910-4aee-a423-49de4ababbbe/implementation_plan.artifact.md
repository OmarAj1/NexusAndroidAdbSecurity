# Implementation Plan - Fix Build and Runtime Errors

This plan addresses the AAPT2 resolution error by downgrading AGP/Kotlin and fixes potential Android 14+ crashes related to foreground services.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/bla/NexusAndroidAdbSecurity/gradle/libs.versions.toml)
- Downgrade `agp` from `9.3.1` to `8.7.0`.
- Downgrade `kotlin` from `2.4.10` to `2.0.21`.

### Manifest

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/AndroidManifest.xml)
- Add `<property android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE" ... />` for `ShieldVpnService` and `AdbPairingService`.

### Code Cleanup

#### [MODIFY] [UserMainActivity.java](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/java/com/example/nexus/UserMainActivity.java)
- Remove redundant imports and fully qualified names.
- Fix Lint warnings identified during analysis.

#### [MODIFY] [ConsolidatedWebAppInterface.java](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/java/com/example/nexus/interfaces/ConsolidatedWebAppInterface.java)
- Fix Lint warnings (unused imports, security validation).

## Verification Plan

### Automated Tests
- Run `./gradlew assembleDebug` to verify the build completes successfully.

### Manual Verification
- Deploy to a device (if available) and verify services start without crashing.
