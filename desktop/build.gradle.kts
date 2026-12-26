import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.compose")
}

group = "io.hirotaka.discordbotclient"
version = "1.2.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

sourceSets {
    main {
        kotlin {
            srcDir("../app/src/main/java")
            include(
                "io/hirotaka/discordbotclient/data/DiscordModels.kt",
                "io/hirotaka/discordbotclient/data/DiscordApi.kt",
                "io/hirotaka/discordbotclient/data/DiscordGateway.kt",
                "io/hirotaka/discordbotclient/data/DiscordPermissions.kt",
                "io/hirotaka/discordbotclient/data/DiscordMentionHelper.kt",
                "io/hirotaka/discordbotclient/data/BugReportSender.kt",
                "io/hirotaka/discordbotclient/desktop/**",
                "io/hirotaka/discordbotclient/data/DesktopTokenStore.kt",
            )
        }
    }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
}

compose.desktop {
    application {
        mainClass = "io.hirotaka.discordbotclient.desktop.DesktopAppKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb)
            packageName = "DiscordBotClient"
            packageVersion = "1.2.0"
            description = "Discord Bot Client for Windows, macOS, and Linux"
            vendor = "Hirotaka"
            includeAllModules = true

            linux {
                packageName = "discord-bot-client"
                menuGroup = "Network"
                shortcut = true
                appCategory = "Network"
            }
            windows {
                menu = true
                menuGroup = "Discord Bot Client"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                console = false
                upgradeUuid = "8d3e4f9a-5b2c-4e1a-9f6d-1c2b3a4d5e6f"
            }
            macOS {
                bundleID = "io.hirotaka.discordbotclient"
                dockName = "Discord Bot Client"
                appCategory = "public.app-category.social-networking"
            }
        }
    }
}
