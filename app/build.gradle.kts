import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val secrets = Properties()
val secretsFile = rootProject.file("secrets.properties")
val defaultsFile = rootProject.file("local.defaults.properties")
if (defaultsFile.exists()) {
    defaultsFile.inputStream().use { secrets.load(it) }
}
if (secretsFile.exists()) {
    secretsFile.inputStream().use { secrets.load(it) }
}

android {
    namespace = "hw.hw_1.formulaOvertake"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "hw.hw_1.formulaOvertake"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders["MAPS_API_KEY"] =
            secrets.getProperty("MAPS_API_KEY", "DEFAULT_API_KEY")
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf(
                    "androidx.**",
                    "kotlin.**",
                    "kotlinx.**"
                )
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
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.gson)
    implementation(libs.play.services.location)
    implementation(libs.play.services.maps)
}