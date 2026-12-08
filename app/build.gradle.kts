import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val localProperties = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) localFile.inputStream().use { load(it) }
}
val telegramApiId = providers.environmentVariable("TELEGRAM_API_ID")
    .orElse(localProperties.getProperty("TELEGRAM_API_ID", ""))
    .get()
val telegramApiHash = providers.environmentVariable("TELEGRAM_API_HASH")
    .orElse(localProperties.getProperty("TELEGRAM_API_HASH", ""))
    .get()

android {
    namespace = "com.ghostgram.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.ghostgram.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "TELEGRAM_API_ID", "\"$telegramApiId\"")
        buildConfigField("String", "TELEGRAM_API_HASH", "\"$telegramApiHash\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}