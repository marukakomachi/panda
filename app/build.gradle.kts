plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "jp.maruka.komachi"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "jp.maruka.komachi"
        minSdk = 24
        targetSdk = 37
        versionCode = 7
        versionName = "1.33"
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

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.recyclerview)
    testImplementation(libs.junit)
}
