plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val keystorePath: String? = System.getenv("SIGNING_KEYSTORE")

android {
    namespace = "se.jonsolberg.dager"
    compileSdk = 35

    defaultConfig {
        applicationId = "se.jonsolberg.dager"
        minSdk = 26
        targetSdk = 35
        versionCode = 8
        versionName = "1.5.0"
    }

    signingConfigs {
        create("release") {
            if (keystorePath != null) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName(if (keystorePath != null) "release" else "debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    sourceSets.getByName("main").assets.srcDir(layout.buildDirectory.dir("web"))
}

// The app shows the same picture as the web version: ../index.html is bundled as its asset.
val copyWeb = tasks.register<Copy>("copyWeb") {
    from(rootProject.file("../index.html"))
    into(layout.buildDirectory.dir("web"))
    val version = android.defaultConfig.versionName
    val page = rootProject.file("../index.html")
    doFirst { check("const VERSION = '$version'" in page.readText()) { "index.html must have the same version as the app: $version" } }
}
tasks.named("preBuild") { dependsOn(copyWeb) }
