@file:Suppress("UNUSED_VARIABLE")

import com.android.build.gradle.AppExtension
import com.android.build.gradle.BaseExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.util.*

buildscript {
    repositories {
        mavenCentral()
        google()
        maven("https://raw.githubusercontent.com/MetaCubeX/maven-backup/main/releases")
    }
    dependencies {
        classpath(libs.build.android)
        classpath(libs.build.kotlin.common)
        classpath(libs.build.kotlin.serialization)
        classpath(libs.build.ksp)
        classpath(libs.build.golang)
    }
}

subprojects {
    repositories {
        mavenCentral()
        google()
        maven("https://raw.githubusercontent.com/MetaCubeX/maven-backup/main/releases")
    }

    val isApp = name == "app"

    apply(plugin = if (isApp) "com.android.application" else "com.android.library")

    extensions.configure<BaseExtension> {
        namespace = if (isApp) "com.nex.clash" else "com.nex.clash.$name"

        defaultConfig {
            if (isApp) {
                applicationId = "com.nex.clash"
            }

            // Android 11 (API 30) .. Android 16 (API 36)
            minSdk = 30
            targetSdk = 34

            versionName = "1.0.0"
            versionCode = 100000

            resValue("string", "release_name", "v$versionName")
            resValue("integer", "release_code", "$versionCode")

            externalNativeBuild {
                cmake {
                    abiFilters("arm64-v8a", "armeabi-v7a")
                }
            }

            if (!isApp) {
                consumerProguardFiles("consumer-rules.pro")
            } else {
                resourceConfigurations += listOf("en", "zh", "zh-rTW", "zh-rHK")
            }
        }

        ndkVersion = "27.2.12479018"

        compileSdkVersion(35)

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }

        if (isApp) {
            packagingOptions {
                resources {
                    excludes.add("DebugProbesKt.bin")
                    excludes.add("META-INF/*.version")
                    excludes.add("META-INF/proguard/**")
                    excludes.add("**/*.kotlin_builtins")
                    excludes.add("**/*.kotlin_metadata")
                }
                jniLibs {
                    useLegacyPackaging = true
                }
            }
        }

        flavorDimensions("feature")

        productFlavors {
            create("foss") {
                isDefault = true
                dimension = "feature"

                buildConfigField("boolean", "PREMIUM", "Boolean.parseBoolean(\"false\")")
            }
        }

        signingConfigs {
            val keystore = rootProject.file("signing.properties")
            if (keystore.exists()) {
                create("release") {
                    val prop = Properties().apply {
                        keystore.inputStream().use(this::load)
                    }

                    storeFile = rootProject.file(prop.getProperty("keystore.path")!!)
                    storePassword = prop.getProperty("keystore.password")!!
                    keyAlias = prop.getProperty("key.alias")!!
                    keyPassword = prop.getProperty("key.password")!!
                }
            }
        }

        buildTypes {
            named("release") {
                isMinifyEnabled = isApp
                isShrinkResources = isApp
                signingConfig = signingConfigs.findByName("release")
                proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro"
                )
            }
            named("debug") {
                versionNameSuffix = ".debug"
            }
        }

        dataBinding {
            isEnabled = name != "hideapi"
        }

        buildFeatures.apply {
            buildConfig = true
            resValues = true
        }

        lintOptions {
            isCheckReleaseBuilds = false
            isAbortOnError = false
        }

        if (isApp) {
            this as AppExtension

            splits {
                abi {
                    isEnable = true
                    reset()
                    include("arm64-v8a", "armeabi-v7a")
                    isUniversalApk = true
                }
            }
        }
    }

    if (isApp) {
        extensions.findByType(BasePluginExtension::class.java)?.archivesName?.set("NexClash")
    }

    tasks.withType<KotlinCompile>().configureEach {
        kotlinOptions {
            jvmTarget = "17"
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
