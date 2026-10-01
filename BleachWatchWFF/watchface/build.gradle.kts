import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Release signing: put your upload keystore details in <root>/keystore.properties
// (see keystore.properties.example). The file is git-ignored. Without it the
// release build falls back to the debug key so local builds still work.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.rabiata.gotei13"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rabiata.gotei13"
        // Watch Face Format v1 = Wear OS 4 (API 33): Galaxy Watch 4 and newer.
        minSdk = 33
        // Google Play requires new Wear OS apps to target API 35 (deadline 31 Aug 2026).
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            if (keystoreProps.isNotEmpty()) {
                storeFile = rootProject.file(keystoreProps["storeFile"] as String)
                storePassword = keystoreProps["storePassword"] as String
                keyAlias = keystoreProps["keyAlias"] as String
                keyPassword = keystoreProps["keyPassword"] as String
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = true
        }
        release {
            isMinifyEnabled = true
            // Every drawable is referenced only from res/raw/watchface.xml, which the
            // resource shrinker cannot see. Never enable shrinkResources.
            isShrinkResources = false
            signingConfig = if (keystoreProps.isNotEmpty()) signingConfigs.getByName("release")
                            else signingConfigs.getByName("debug")
        }
    }

    bundle {
        // A WFF package has no code and one resource set; keep the bundle monolithic.
        language.enableSplit = false
        density.enableSplit = false
        abi.enableSplit = false
    }
}
