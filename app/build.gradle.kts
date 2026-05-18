import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "mta.computers.taskmanagerapp"
    compileSdk = 35

    buildFeatures {
        buildConfig = true
        resValues = true
    }

    val props = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        props.load(FileInputStream(localPropertiesFile))
    }

    defaultConfig {
        applicationId = "mta.computers.taskmanagerapp"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val appId = props.getProperty("BACK4APP_APP_ID", "")
        val clientKey = props.getProperty("BACK4APP_CLIENT_KEY", "")
        val serverUrl = props.getProperty("BACK4APP_SERVER_URL", "https://parseapi.back4app.com/")
        val mapsApiKey = props.getProperty("MAPS_API", "")

        buildConfigField("String", "BACK4APP_APP_ID", "\"$appId\"")
        buildConfigField("String", "BACK4APP_CLIENT_KEY", "\"$clientKey\"")
        buildConfigField("String", "BACK4APP_SERVER_URL", "\"$serverUrl\"")

        resValue("string", "back4app_app_id", appId)
        resValue("string", "back4app_client_key", clientKey)
        resValue("string", "back4app_server_url", serverUrl)
        resValue("string", "google_maps_key", mapsApiKey)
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.parse)
    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)
    implementation(libs.glide)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
