package com.minimal.launcher.data

object DefaultCategories {
    val initial: List<AppCategory> = listOf(
        AppCategory(
            id = "communication",
            name = "Communication",
            description = "Messaging, calls, email"
        ),
        AppCategory(
            id = "social",
            name = "Social",
            description = "Social networks and communities"
        ),
        AppCategory(
            id = "banking",
            name = "Finance & Banking",
            description = "Banks, UPI, wallets, investments"
        ),
        AppCategory(
            id = "shopping",
            name = "Shopping",
            description = "Marketplaces, groceries, deliveries"
        ),
        AppCategory(
            id = "productivity",
            name = "Productivity",
            description = "Notes, docs, calendar, tasks"
        ),
        AppCategory(
            id = "audio_music",
            name = "Music & Audio",
            description = "Music, podcasts, radio"
        ),
        AppCategory(
            id = "video_players",
            name = "Video & Streaming",
            description = "Video players, streaming, TV"
        ),
        AppCategory(
            id = "photography",
            name = "Photography",
            description = "Camera, gallery, photo editors"
        ),
        AppCategory(
            id = "travel",
            name = "Maps & Travel",
            description = "Navigation, rides, transit, flights"
        ),
        AppCategory(
            id = "food",
            name = "Food & Drink",
            description = "Dining, recipes, food delivery"
        ),
        AppCategory(
            id = "health",
            name = "Health & Fitness",
            description = "Workouts, medical, mindfulness"
        ),
        AppCategory(
            id = "news",
            name = "News & Magazines",
            description = "News, weather, articles"
        ),
        AppCategory(
            id = "education",
            name = "Books & Education",
            description = "Reading, courses, reference"
        ),
        AppCategory(
            id = "entertainment",
            name = "Games",
            description = "Games and interactive play"
        ),
        AppCategory(
            id = "utilities",
            name = "Tools & Utilities",
            description = "Browsers, files, calculator, settings"
        ),
        AppCategory(
            id = "other",
            name = "Other",
            description = "Apps that don't fit another category"
        )
    ).sortedWith(compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() })
}
