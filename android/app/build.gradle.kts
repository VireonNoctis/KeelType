plugins {
    id("com.android.application")
}

android {
    namespace = "dev.keeltype.app"
    compileSdk = providers.gradleProperty("keeltype.compileSdk").orNull?.toInt() ?: 37

    defaultConfig {
        applicationId = "dev.keeltype.app"
        minSdk = 26
        targetSdk = providers.gradleProperty("keeltype.targetSdk").orNull?.toInt() ?: 37
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        buildConfig = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
        }
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
