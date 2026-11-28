plugins {
    id("com.android.application")
}

val releaseKeystore = System.getenv("XIAOCAN_KEYSTORE_PATH")
val releaseStorePassword = System.getenv("XIAOCAN_KEYSTORE_PASSWORD")
val releaseKeyAlias = System.getenv("XIAOCAN_KEY_ALIAS")
val releaseKeyPassword = System.getenv("XIAOCAN_KEY_PASSWORD")
val hasReleaseSigning = listOf(releaseKeystore, releaseStorePassword, releaseKeyAlias, releaseKeyPassword)
    .all { !it.isNullOrBlank() }

android {
    namespace = "io.github.jessire.xiaocanpurify"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.jessire.xiaocanpurify"
        minSdk = 26
        targetSdk = 35
        versionCode = 30
        versionName = "2.1.1-yz.2"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystore!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly("io.github.libxposed:api:102.0.0")
    implementation("io.github.libxposed:service:102.0.0")
}

// Fail before execution, including when packaging tasks would otherwise be up-to-date.
gradle.taskGraph.whenReady {
    if (!hasReleaseSigning && allTasks.any {
            it.name == "packageRelease" || it.name == "packageReleaseBundle" || it.name == "signReleaseBundle"
        }) {
        throw GradleException("Release signing is required: set XIAOCAN_KEYSTORE_PATH, XIAOCAN_KEYSTORE_PASSWORD, XIAOCAN_KEY_ALIAS and XIAOCAN_KEY_PASSWORD")
    }
}
