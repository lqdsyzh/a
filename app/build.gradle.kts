plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.horizon.aiworkstation"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.horizon.aiworkstation"
        minSdk = 26
        targetSdk = 35
        versionCode = 23
        versionName = "0.8.1"
    }
    buildTypes {
        debug { applicationIdSuffix = ".agentpreview"; versionNameSuffix = "-agent-preview" }
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
