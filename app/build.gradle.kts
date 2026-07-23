plugins {
    alias(libs.plugins.android.application)
}

configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("org.bouncycastle:bcprov-jdk15to18")).using(module("org.bouncycastle:bcprov-jdk18on:1.85"))
    }
}

android {
    namespace = "com.example.nexus"
    compileSdk = 36

    tasks.register("npmInstall", Exec::class) {
        workingDir = rootProject.file("nexus-web")
        inputs.file(rootProject.file("nexus-web/package.json"))
        outputs.dir(rootProject.file("nexus-web/node_modules"))
        commandLine(
            if (System.getProperty("os.name").lowercase().contains("windows")) "npm.cmd" else "npm",
            "install",
            "--legacy-peer-deps"
        )
    }

    tasks.register("buildReactApp", Exec::class) {
        dependsOn("npmInstall")
        workingDir = rootProject.file("nexus-web")
        commandLine(if (System.getProperty("os.name").lowercase().contains("windows")) "npm.cmd" else "npm", "run", "build")
    }

    tasks.named("preBuild") {
        dependsOn("buildReactApp")
    }

    defaultConfig {
        applicationId = "com.example.nexus"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }

        externalNativeBuild {
            cmake {
                cppFlags += ""
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }
    
    packaging {
        resources {
            excludes += "org/bouncycastle/x509/CertPathReviewerMessages_de.properties"
            excludes += "org/bouncycastle/x509/CertPathReviewerMessages.properties"
            excludes += "META-INF/LICENSE.md"
            excludes += "META-INF/NOTICE.md"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.libadb.android)
    implementation(libs.conscrypt.android)
    implementation(libs.bcpkix.jdk18on)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}