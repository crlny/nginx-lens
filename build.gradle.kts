plugins {
    id("java")
    id("org.jetbrains.intellij.platform")
}

group = "com.agomuseum.nginxlens"
version = "0.7.28"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    compileOnly("org.jetbrains:annotations:24.0.1")

    intellijPlatform {
        intellijIdea("2026.1")
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "241"
            untilBuild = "263.*"
        }
    }
}
