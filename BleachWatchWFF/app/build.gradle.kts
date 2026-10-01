plugins {
    id("com.android.application")
}

android {
    namespace = "com.rabiata.bleachwatch"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.rabiata.bleachwatch.gotei13"
        minSdk = 33        // Wear OS 4 = Watch Face Format v1 (Galaxy Watch 4 and newer)
        targetSdk = 33
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        debug {
            isMinifyEnabled = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = false   // never shrink: every drawable is referenced only from watchface.xml
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}
