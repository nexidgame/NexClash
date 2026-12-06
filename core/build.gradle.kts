import com.github.kr328.golang.GolangBuildTask
import com.github.kr328.golang.GolangPlugin
import java.io.FileOutputStream
import java.net.URL
import java.time.Duration

plugins {
    kotlin("android")
    id("com.android.library")
    id("kotlinx-serialization")
    id("golang-android")
}

val geoipDatabaseUrls = listOf(
    "https://github.com/MetaCubeX/meta-rules-dat/releases/latest/download/country.mmdb",
    "https://github.com/Loyalsoldier/geoip/releases/latest/download/Country.mmdb",
    "https://github.com/Dreamacro/maxmind-geoip/releases/latest/download/Country.mmdb"
)
val geoipInvalidate = Duration.ofDays(7)!!
val geoipOutput = buildDir.resolve("intermediates/golang_blob")
val golangSource = file("src/main/golang/native")

golang {
    sourceSets {
        create("foss") {
            tags.set(listOf("foss"))
            srcDir.set(file("src/foss/golang"))
        }
        all {
            fileName.set("libclash.so")
            packageName.set("cfa/native")
        }
    }
}

android {
    productFlavors {
        all {
            externalNativeBuild {
                cmake {
                    arguments("-DGO_SOURCE:STRING=${golangSource}")
                    arguments("-DGO_OUTPUT:STRING=${GolangPlugin.outputDirOf(project, null, null)}")
                    arguments("-DFLAVOR_NAME:STRING=$name")
                }
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
}

dependencies {
    implementation(project(":common"))

    implementation(libs.androidx.core)
    implementation(libs.kotlin.coroutine)
    implementation(libs.kotlin.serialization.json)
}

afterEvaluate {
    tasks.withType(GolangBuildTask::class.java).forEach {
        it.inputs.dir(golangSource)
    }
}

task("downloadGeoipDatabase") {
    val databaseFile = geoipOutput.resolve("Country.mmdb")
    val moduleFile = geoipOutput.resolve("go.mod")
    val sourceFile = geoipOutput.resolve("blob.go")

    val moduleContent = """
        module "cfa/blob"
    """.trimIndent()

    val sourceContent = """
        package blob
        
        import _ "embed"
        
        //go:embed Country.mmdb
        var GeoipDatabase []byte
    """.trimIndent()

    outputs.dir(geoipOutput)

    onlyIf {
        System.currentTimeMillis() - databaseFile.lastModified() > geoipInvalidate.toMillis()
    }

    doLast {
        geoipOutput.mkdirs()

        moduleFile.writeText(moduleContent)
        sourceFile.writeText(sourceContent)

        var lastError: Throwable? = null
        var downloaded = false

        for (url in geoipDatabaseUrls) {
            try {
                val connection = URL(url).openConnection().apply {
                    connectTimeout = 30_000
                    readTimeout = 120_000
                }

                connection.getInputStream().use { input ->
                    FileOutputStream(databaseFile).use { output ->
                        input.copyTo(output)
                    }
                }

                if (databaseFile.length() > 100_000) {
                    downloaded = true
                    break
                }
            } catch (e: Exception) {
                lastError = e
            }
        }

        if (!downloaded) {
            throw GradleException("Unable to download Country.mmdb", lastError)
        }
    }
}

afterEvaluate {
    val downloadTask = tasks["downloadGeoipDatabase"]

    tasks.forEach {
        if (it.name.startsWith("externalGolangBuild")) {
            it.dependsOn(downloadTask)
        }
    }
}

// AGP 8: tugas CMake (libbridge.so) membutuhkan libclash.h / libclash.so hasil build Go,
// jadi pastikan tugas build Go selalu berjalan lebih dulu untuk varian yang sama.
afterEvaluate {
    val golangTasks = tasks.withType(GolangBuildTask::class.java)

    tasks.matching {
        it.name.startsWith("configureCMake") || it.name.startsWith("buildCMake")
    }.configureEach {
        val cmakeTask = this
        val isDebug = cmakeTask.name.contains("Debug")

        dependsOn(golangTasks.matching { go ->
            if (isDebug) go.name.contains("Debug") else go.name.contains("Release")
        })
    }
}
