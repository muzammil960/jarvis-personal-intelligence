package com.muzammil.jarvis.ui.navigation

object JarvisDestinations {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val ASSISTANT = "assistant"
    const val MEMORY = "memory"
    const val TASKS = "tasks"
    const val SETTINGS = "settings"
    const val VOICE = "voice"
    const val AUTOMATION = "automation"
    const val FILES = "files"
    const val PRODUCTIVITY = "productivity"
    const val BUSINESS = "business"
    const val OVERLAY = "overlay"
    const val LOCAL_AI = "localai"
    const val SYSTEM_MONITOR = "systemmonitor"

    val bottomNavRoutes = listOf(
        DASHBOARD,
        ASSISTANT,
        MEMORY,
        TASKS,
        SETTINGS,
    )
}
