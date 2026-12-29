import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val secretsFile = rootProject.file("secrets.properties")
val secrets = Properties().apply {
    if (secretsFile.exists()) {
        secretsFile.inputStream().use { load(it) }
    }
}

fun secretFor(key: String): String =
    (secrets.getProperty(key) ?: "").replace("\"", "\\\"")

android {
    namespace = "com.roamrr"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.roamrr"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            resValue("string", "app_name", "Roamrr Dev")
            buildConfigField("String", "SUPABASE_URL", "\"${secretFor("dev.supabase.url")}\"")
            buildConfigField("String", "SUPABASE_ANON_KEY", "\"${secretFor("dev.supabase.anonKey")}\"")
        }
        create("uat") {
            dimension = "environment"
            applicationIdSuffix = ".uat"
            resValue("string", "app_name", "Roamrr UAT")
            buildConfigField("String", "SUPABASE_URL", "\"${secretFor("uat.supabase.url")}\"")
            buildConfigField("String", "SUPABASE_ANON_KEY", "\"${secretFor("uat.supabase.anonKey")}\"")
        }
        create("prod") {
            dimension = "environment"
            resValue("string", "app_name", "Roamrr")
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
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":persistence"))
    implementation(project(":networking"))
    implementation(project(":design"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    testImplementation(libs.junit)
}
