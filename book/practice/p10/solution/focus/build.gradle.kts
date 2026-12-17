// JunyoungJung · 2026-12-17
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "org.androidatlas.focus"
    compileSdk = 36
    defaultConfig {
        applicationId = "org.androidatlas.focus"
        minSdk = 26
        targetSdk = 36
    }
}
