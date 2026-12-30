import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

fun loadEnvConfig(name: String): Properties =
    Properties().apply {
        rootProject.file("config/$name.properties").inputStream().use(::load)
    }

val devEnv = loadEnvConfig("dev")
val uatEnv = loadEnvConfig("uat")
val prodEnv = loadEnvConfig("prod")

val secretsFile = rootProject.file("secrets.properties")
val secrets =
    Properties().apply {
        if (secretsFile.exists()) {
            secretsFile.inputStream().use(::load)
        }
    }

fun secretFor(key: String): String = (secrets.getProperty(key) ?: "").replace("\"", "\\\"")

android {
    namespace = "com.roamrr"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 0
            }
    }

    defaultConfig {
        applicationId = "com.roamrr"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            resValue("string", "app_name", devEnv.getProperty("APP_DISPLAY_NAME"))
            buildConfigField("String", "ENVIRONMENT", "\"dev\"")
            buildConfigField("String", "DEEP_LINK_SCHEME", "\"${devEnv.getProperty("DEEP_LINK_SCHEME")}\"")
            buildConfigField("String", "MAP_STYLE_URL", "\"${devEnv.getProperty("MAP_STYLE_URL")}\"")
            buildConfigField("String", "SUPABASE_URL", "\"${secretFor("dev.supabase.url")}\"")
            buildConfigField("String", "SUPABASE_ANON_KEY", "\"${secretFor("dev.supabase.anonKey")}\"")
        }
        create("uat") {
            dimension = "environment"
            applicationIdSuffix = ".uat"
            resValue("string", "app_name", uatEnv.getProperty("APP_DISPLAY_NAME"))
            buildConfigField("String", "ENVIRONMENT", "\"uat\"")
            buildConfigField("String", "DEEP_LINK_SCHEME", "\"${uatEnv.getProperty("DEEP_LINK_SCHEME")}\"")
            buildConfigField("String", "MAP_STYLE_URL", "\"${uatEnv.getProperty("MAP_STYLE_URL")}\"")
            buildConfigField("String", "SUPABASE_URL", "\"${secretFor("uat.supabase.url")}\"")
            buildConfigField("String", "SUPABASE_ANON_KEY", "\"${secretFor("uat.supabase.anonKey")}\"")
        }
        create("prod") {
            dimension = "environment"
            resValue("string", "app_name", prodEnv.getProperty("APP_DISPLAY_NAME"))
            buildConfigField("String", "ENVIRONMENT", "\"prod\"")
            buildConfigField("String", "DEEP_LINK_SCHEME", "\"${prodEnv.getProperty("DEEP_LINK_SCHEME")}\"")
            buildConfigField("String", "MAP_STYLE_URL", "\"${prodEnv.getProperty("MAP_STYLE_URL")}\"")
            buildConfigField("String", "SUPABASE_URL", "\"${secretFor("prod.supabase.url")}\"")
            buildConfigField("String", "SUPABASE_ANON_KEY", "\"${secretFor("prod.supabase.anonKey")}\"")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

detekt {
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
}

dependencies {
    implementation(project(":core"))
    implementation(project(":persistence"))
    implementation(project(":networking"))
    implementation(project(":design"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.browser)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
