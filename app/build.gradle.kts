import java.util.Properties

val localProperties = Properties()
localProperties.load(
    rootProject.file("local.properties").inputStream()
)

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.myapplication"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 32
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        manifestPlaceholders["appAuthRedirectScheme"] = "bookapp"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "GOOGLE_BOOKS_API_KEY",
            "\"${localProperties["GOOGLE_BOOKS_API_KEY"]}\""
        )

        buildConfigField(
            "String",
            "GATEWAY_API_KEY",
            "\"${localProperties["GATEWAY_API_KEY"]}\""
        )

        buildConfigField(
            "String",
            "COGNITO_DOMAIN",
            "\"${localProperties["COGNITO_DOMAIN"]}\""
        )

        buildConfigField(
            "String",
            "COGNITO_CLIENT_ID",
            "\"${localProperties["COGNITO_CLIENT_ID"]}\""
        )
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.room3.common)
    implementation(libs.androidx.room3.runtime)
    ksp(libs.androidx.room3.compiler)

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("net.openid:appauth:0.11.1")
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    implementation(libs.material)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}