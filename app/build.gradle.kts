import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Suara MP3 disimpan sebagai teks Base64 di src/main/sound-b64/*.mp3.b64
// karena snapshot push GitHub hanya membawa UTF-8; biner tidak sampai.
// Task decodeSounds men-decode ke build/generated/soundRes/raw.
val soundB64Dir = layout.projectDirectory.dir("src/main/sound-b64").asFile
val generatedSoundResDir = File(layout.buildDirectory.get().asFile, "generated/soundRes")

android {
    namespace = "com.abyanmengaji.yukngaji"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.abyanmengaji.yukngaji"
        minSdk = 24
        targetSdk = 34
        versionCode = 5
        versionName = "0.5.0"
        resConfigs("en", "in")
    }
    // Debug keystore tetap (Base64, kredensial debug standar) supaya
    // APK debug berikutnya install-over tanpa bentrok tanda tangan.
    val debugKeystoreFile = layout.buildDirectory.file("debug.keystore").get().asFile
    if (!debugKeystoreFile.exists()) {
        debugKeystoreFile.parentFile.mkdirs()
        debugKeystoreFile.writeBytes(Base64.getDecoder().decode(file("debug.keystore.b64").readText().trim()))
    }
    signingConfigs {
        getByName("debug") {
            storeFile = debugKeystoreFile
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    buildTypes {
        debug { isMinifyEnabled = false }
        release { isMinifyEnabled = false }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    sourceSets { getByName("main") { res.srcDirs("src/main/res", generatedSoundResDir) } }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

val decodeSounds = tasks.register("decodeSounds") {
    inputs.dir(soundB64Dir)
    outputs.dir(generatedSoundResDir)
    doLast {
        val rawDir = File(generatedSoundResDir, "raw")
        generatedSoundResDir.deleteRecursively()
        rawDir.mkdirs()
        var n = 0
        soundB64Dir.listFiles()?.filter { it.name.endsWith(".mp3.b64") }?.forEach { f ->
            val out = File(rawDir, f.name.removeSuffix(".b64"))
            out.writeBytes(Base64.getDecoder().decode(f.readText().trim()))
            n++
        }
        println("decodeSounds: $n suara")
    }
}
tasks.named("preBuild") { dependsOn(decodeSounds) }

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    testImplementation("junit:junit:4.13.2")
}
