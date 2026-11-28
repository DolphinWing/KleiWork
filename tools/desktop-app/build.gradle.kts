import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.text.SimpleDateFormat
import java.util.Date

val releaseAppVersion: String = providers.gradleProperty("releaseAppVersion").get()
val releaseAppRevision = SimpleDateFormat("yy.M.d").format(Date()) ?: "0"
val appInfoName = "OniTranslator"
val appInfoDescription = "ONI PO Translate Helper"
val appInfoVendor = "DolphinWing"
val appInfoCopyright = "Copyright (c) 2026 DolphinWing"

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.versions.plugin)
}

val projectGroup: String = providers.gradleProperty("projectGroup").get()
group = projectGroup
version = releaseAppVersion

repositories {
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.ui.tooling)
    implementation(libs.compose.components.resources)

    // https://github.com/houbb/opencc4j
    implementation(libs.opencc4j)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

compose.desktop {
    application {
        mainClass = "MainKt"

        // https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html
        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            // Required for JDK HttpClient (GeminiClient) and Unsafe references in bundled jlink runtime
            modules("java.net.http", "jdk.unsupported")

            packageName = appInfoName
            packageVersion = releaseAppVersion
            version = releaseAppVersion
            description = appInfoDescription
            vendor = appInfoVendor
            copyright = appInfoCopyright

            windows {
                dirChooser = true
                packageVersion = releaseAppVersion
                msiPackageVersion = releaseAppVersion
                // exePackageVersion = releaseAppVersion
                upgradeUuid = "f33ea1be-e738-43e0-9918-9360b0620fc0"
                // https://slack-chats.kotlinlang.org/t/26915548/i-m-trying-to-set-the-icon-for-a-desktop-application-in-kotl
                iconFile.set(File("src/main/resources/nisbet_ponder.ico"))
            }

            linux {
                debMaintainer = "dolphinwing74+github@gmail.com"
                packageVersion = releaseAppVersion
                debPackageVersion = releaseAppVersion
                // rpmPackageVersion = releaseAppVersion
                appRelease = releaseAppRevision
            }
        }

        args += listOf("v=$releaseAppVersion")
    }
}

compose.resources {
    // https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-usage.html
}

tasks.withType<com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask> {
    rejectVersionIf {
        isNonStable(candidate.version)
    }

    gradleReleaseChannel = "current"
}

fun isNonStable(version: String): Boolean {
    val uppercaseVersion = version.uppercase()
    return listOf("ALPHA", "BETA", "RC", "SNAPSHOT", "M", "DEV").any {
        uppercaseVersion.contains(it)
    }
}

tasks.register<PackageInnoSetupTask>("packageInnoSetup") {
    group = "distribution"
    description = "Builds a Windows Inno Setup installer from the createDistributable app image."
    dependsOn("createDistributable")

    appName.set(appInfoName)
    appVersion.set(releaseAppVersion)
    appPublisher.set(appInfoVendor)
    appDescription.set(appInfoDescription)
    appCopyright.set(appInfoCopyright)
    isccPathOverride.set(
        providers.gradleProperty("isccPath")
            .orElse(providers.environmentVariable("ISCC_PATH"))
            .orElse("")
    )
    appImageDir.set(layout.buildDirectory.dir("compose/binaries/main/app/$appInfoName"))
    issFile.set(layout.projectDirectory.file("installer.iss"))
    iconFile.set(layout.projectDirectory.file("src/main/resources/nisbet_ponder.ico"))
    outputDir.set(layout.buildDirectory.dir("installer"))
}
