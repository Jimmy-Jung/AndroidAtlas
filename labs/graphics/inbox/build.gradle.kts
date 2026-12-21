// 정준영 · 2026-12-21
plugins { id("com.android.application") }
android {
    namespace = "org.androidatlas.inbox"
    compileSdk = 36
    defaultConfig {
        minSdk = 31
        targetSdk = 36
    }
    buildTypes {
        release {
            val shrink = providers.gradleProperty("shrink").orNull != "off"
            isMinifyEnabled = shrink
            isShrinkResources = shrink
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}
