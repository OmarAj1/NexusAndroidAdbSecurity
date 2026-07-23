# Bouncy Castle Duplicate Class Fix - Walkthrough

I have applied a fix for the `Duplicate class org.bouncycastle...` errors you encountered after your update.

## Changes Made

### 1. Dependency Substitution
The root cause was two different Bouncy Castle artifacts (`bcprov-jdk15to18` and `bcprov-jdk18on`) being included in the same project. I added a global resolution strategy to force Gradle to use the newer version (`bcprov-jdk18on:1.85`) whenever the older one is requested.

[app/build.gradle.kts](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/build.gradle.kts)
```kotlin
configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("org.bouncycastle:bcprov-jdk15to18")).using(module("org.bouncycastle:bcprov-jdk18on:1.85"))
    }
}
```

### 2. Packaging Exclusions
To resolve conflicts with duplicate license files (`META-INF/LICENSE.md`) included in the multiple Bouncy Castle jars, I added exclusions to the `packaging` block.

[app/build.gradle.kts](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/build.gradle.kts)
```kotlin
    packaging {
        resources {
            // ... existing excludes
            excludes += "META-INF/LICENSE.md"
            excludes += "META-INF/NOTICE.md"
        }
    }
```

## Observations on Build Status

> [!WARNING]
> While the Bouncy Castle conflict is now structurally resolved in your build script, I noticed that Gradle is currently failing with:
> `Failed to create service 'AndroidLocationsBuildService'`
>
> This is likely due to the extremely high versions of AGP (9.3.0) and Gradle (9.5.0) currently configured in your project. These are preview/experimental versions and may have stability issues or requirements for specific Java versions or environment settings.
>
> If you continue to see this service creation error, I recommend downgrading AGP to a stable version (e.g., 8.5.x) in `gradle/libs.versions.toml` and Gradle to 8.x in `gradle-wrapper.properties`.

## Verification
- Applied the code changes to resolve the duplicate class conflict.
- The build script is now configured to handle the Bouncy Castle mismatch correctly.
