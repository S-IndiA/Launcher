package com.minimal.launcher.data

import android.content.pm.ApplicationInfo

/**
 * Suggests a core-nature category ID for an app based on package/name heuristics
 * and Android's ApplicationInfo.category metadata.
 */
object AppCategorizer {

    private val keywordRules: List<Pair<String, List<String>>> = listOf(
        "banking" to listOf(
            "bank", "pay", "upi", "wallet", "finance", "invest", "stock", "trade",
            "gpay", "nbu.paisa", "phonepe", "paytm", "cred", "razorpay", "paypal",
            "venmo", "cashapp", "chase", "wellsfargo", "citibank", "hdfc", "icici",
            "sbi", "axis", "kotak", "zerodha", "kite", "groww", "robinhood", "coinbase"
        ),
        "shopping" to listOf(
            "shop", "store", "mart", "cart", "amazon", "flipkart", "myntra", "ajio",
            "meesho", "ebay", "etsy", "shopify", "walmart", "target", "bestbuy",
            "blinkit", "zepto", "instamart", "bigbasket", "swiggy", "zomato",
            "doordash", "ubereats", "instacart", "ikea", "nykaa"
        ),
        "communication" to listOf(
            "whatsapp", "telegram", "signal", "viber", "line", "wechat", "discord",
            "slack", "teams", "zoom", "meet", "gmail", "outlook", "mail", "spark",
            "protonmail", "dialer", "phone", "contacts", "messaging", "mms", "sms"
        ),
        "travel" to listOf(
            "maps", "uber", "ola", "lyft", "rapido", "grab", "bolt", "waze",
            "transit", "moovit", "irctc", "makemytrip", "goibibo", "airbnb",
            "booking", "expedia", "skyscanner", "flight", "airline", "metro", "rail"
        ),
        "health" to listOf(
            "health", "fitness", "fit", "workout", "strava", "peloton", "nike.plus",
            "myfitnesspal", "calm", "headspace", "sleep", "med", "pharma", "practo",
            "1mg", "apollo", "garmin", "fitbit", "oura"
        ),
        "productivity" to listOf(
            "notion", "obsidian", "evernote", "onenote", "keep", "notes", "docs",
            "sheets", "slides", "drive", "dropbox", "onedrive", "calendar", "todo",
            "ticktick", "todoist", "trello", "asana", "jira", "linear", "chatgpt",
            "claude", "gemini", "copilot", "scanner", "pdf", "office", "word", "excel"
        ),
        "social" to listOf(
            "instagram", "facebook", "katana", "twitter", "x.com", "threads",
            "reddit", "tiktok", "musically", "snapchat", "pinterest", "linkedin",
            "youtube", "spotify", "apple.android.music", "soundcloud", "twitch",
            "netflix", "primevideo", "hotstar", "disney", "hulu", "podcast"
        ),
        "entertainment" to listOf(
            "game", "play.games", "steam", "epic", "roblox", "minecraft", "pubg",
            "chess", "sudoku", "kindle", "audible", "wattpad", "goodreads", "comic"
        ),
        "utilities" to listOf(
            "settings", "calculator", "clock", "alarm", "camera", "gallery", "photos",
            "files", "filemanager", "compass", "weather", "flashlight", "authenticator",
            "bitwarden", "1password", "lastpass", "keepass", "vpn", "terminal", "browser",
            "chrome", "firefox", "brave", "edge", "duckduckgo", "foldr", "launcher"
        )
    )

    fun suggestCategoryId(
        packageName: String,
        label: String,
        androidCategory: Int,
        availableCategoryIds: Set<String>
    ): String? {
        val haystack = "${packageName.lowercase()} ${label.lowercase()}"

        for ((categoryId, keywords) in keywordRules) {
            if (categoryId in availableCategoryIds && keywords.any { haystack.contains(it) }) {
                return categoryId
            }
        }

        val fallbackId = when (androidCategory) {
            ApplicationInfo.CATEGORY_GAME -> "entertainment"
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE,
            ApplicationInfo.CATEGORY_SOCIAL,
            ApplicationInfo.CATEGORY_NEWS -> "social"
            ApplicationInfo.CATEGORY_MAPS -> "travel"
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> "productivity"
            else -> null
        }

        return if (fallbackId != null && fallbackId in availableCategoryIds) fallbackId else null
    }
}
