pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "NovaLauncher"
include(":launcher")
// NOT: /client ayri bir Gradle build'idir (Fabric Loom). Bkz. client/settings.gradle
