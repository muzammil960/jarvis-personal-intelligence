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

rootProject.name = "JARVIS"

include(
    ":app",
    ":core:common",
    ":core:designsystem",
    ":core:database",
    ":core:security",
    ":core:network",
    ":core:preferences",
    ":core:testing",
    ":feature:onboarding",
    ":feature:dashboard",
    ":feature:assistant",
    ":feature:voice",
    ":feature:devicecontrol",
    ":feature:memory",
    ":feature:automation",
    ":feature:tasks",
    ":feature:files",
    ":feature:productivity",
    ":feature:business",
    ":feature:systemmonitor",
    ":feature:overlay",
    ":feature:pclink",
    ":feature:settings",
    ":feature:localai",
    ":feature:team",
)
