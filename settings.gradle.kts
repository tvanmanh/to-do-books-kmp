pluginManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

rootProject.name = "BOOKS"

include(
    ":app",
    ":composeApp",
    ":data:network",
    ":data:database",
    ":data:repository",
    ":domain",
    ":di",
    ":navigation",
    ":presentation:home",
    ":presentation:call",
    ":presentation:buy",
    ":presentation:sell",
    ":presentation:sync",
    ":shared",
)
