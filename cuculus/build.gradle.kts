plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "quest.outremer.ultramar.cuculus"
    compileSdk = 35

    defaultConfig {
        applicationId = "quest.outremer.ultramar.cuculus"
        minSdk = 21
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    lint {
        // Private sideloaded legacy-device application, not a Play Store release.
        disable += "ExpiredTargetSdkVersion"
    }
}

dependencies {
    testImplementation(libs.junit)
}
