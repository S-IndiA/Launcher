package com.minimal.launcher.data

object DefaultCategories {
    val initial: List<AppCategory> = listOf(
        AppCategory(
            id = "banking",
            name = "Banking & Finance",
            description = "Banks, UPI, wallets, investments"
        ),
        AppCategory(
            id = "shopping",
            name = "Shopping",
            description = "Marketplaces, groceries, deliveries"
        ),
        AppCategory(
            id = "communication",
            name = "Communication",
            description = "Messaging, calls, email"
        ),
        AppCategory(
            id = "social",
            name = "Social & Media",
            description = "Social feeds, video, music, podcasts"
        ),
        AppCategory(
            id = "productivity",
            name = "Productivity",
            description = "Notes, docs, calendar, tasks"
        ),
        AppCategory(
            id = "travel",
            name = "Travel & Maps",
            description = "Navigation, rides, transit, flights"
        ),
        AppCategory(
            id = "health",
            name = "Health & Fitness",
            description = "Workouts, medical, mindfulness"
        ),
        AppCategory(
            id = "entertainment",
            name = "Games & Reading",
            description = "Games, books, streaming"
        ),
        AppCategory(
            id = "utilities",
            name = "Utilities & System",
            description = "Tools, camera, files, settings"
        )
    )
}
