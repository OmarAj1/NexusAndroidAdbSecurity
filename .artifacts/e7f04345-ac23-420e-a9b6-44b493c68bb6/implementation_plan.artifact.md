# Fix Bouncy Castle Duplicate Class Conflict

The project is experiencing build failures due to duplicate classes between `bcprov-jdk15to18` and `bcprov-jdk18on`. This is a common issue when multiple libraries depend on different flavors of Bouncy Castle.

## Proposed Changes

### [app](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/build.gradle.kts)

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/build.gradle.kts)
I will add a `resolutionStrategy` to the `configurations.all` block to substitute the older `bcprov-jdk15to18` with the newer `bcprov-jdk18on`. This ensures that Gradle treats them as the same library and picks the newer version.

```kotlin
configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("org.bouncycastle:bcprov-jdk15to18")).using(module("org.bouncycastle:bcprov-jdk18on:1.85"))
    }
}
```

Alternatively, I will check if I can just exclude the older one from specific dependencies if I can identify them. Given `gradlew dependencies` is currently failing due to environmental/version issues (AGP 9.3.0), the `resolutionStrategy` is the most robust way to fix the conflict globally.

## Verification Plan

### Manual Verification
1. Run `./gradlew clean` to ensure a fresh state.
2. Run `./gradlew assembleDebug` (or equivalent) to verify that the duplicate class error is resolved.
3. If the `AndroidLocationsBuildService` error persists, I will recommend investigating the AGP/Gradle version compatibility, but the Bouncy Castle conflict itself should be addressed by the substitution.
