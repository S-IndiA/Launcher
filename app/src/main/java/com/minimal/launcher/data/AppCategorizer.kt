package com.minimal.launcher.data

import android.content.pm.ApplicationInfo
import android.os.Build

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
            "blinkit", "zepto", "instamart", "bigbasket", "ikea", "nykaa"
        ),
        "food" to listOf(
            "swiggy", "zomato", "doordash", "ubereats", "instacart", "starbucks",
            "mcdonalds", "dominos", "food", "restaurant", "recipe", "grubhub"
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
        "audio_music" to listOf(
            "spotify", "apple.android.music", "soundcloud", "ytmusic", "music",
            "podcast", "audible", "shazam", "radio", "deezer", "tidal"
        ),
        "video_players" to listOf(
            "youtube", "netflix", "primevideo", "hotstar", "disney", "hulu",
            "twitch", "vlc", "mxplayer", "vimeo", "crunchyroll"
        ),
        "photography" to listOf(
            "camera", "gallery", "photos", "lightroom", "snapseed", "vsco", "canva"
        ),
        "news" to listOf(
            "news", "weather", "bbc", "cnn", "nytimes", "inshorts", "flipboard", "medium"
        ),
        "education" to listOf(
            "kindle", "duolingo", "coursera", "udemy", "khan", "goodreads", "wattpad", "dictionary"
        ),
        "social" to listOf(
            "instagram", "facebook", "katana", "twitter", "x.com", "threads",
            "reddit", "tiktok", "musically", "snapchat", "pinterest", "linkedin"
        ),
        "entertainment" to listOf(
            "game", "play.games", "steam", "epic", "roblox", "minecraft", "pubg",
            "chess", "sudoku"
        ),
        "utilities" to listOf(
            "settings", "calculator", "clock", "alarm", "files", "filemanager",
            "compass", "flashlight", "authenticator", "bitwarden", "1password",
            "lastpass", "keepass", "vpn", "terminal", "browser", "chrome",
            "firefox", "brave", "edge", "duckduckgo", "mini-launcher", "launcher"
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
            ApplicationInfo.CATEGORY_AUDIO -> "audio_music"
            ApplicationInfo.CATEGORY_VIDEO -> "video_players"
            ApplicationInfo.CATEGORY_IMAGE -> "photography"
            ApplicationInfo.CATEGORY_SOCIAL -> "social"
            ApplicationInfo.CATEGORY_NEWS -> "news"
            ApplicationInfo.CATEGORY_MAPS -> "travel"
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> "productivity"
            else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                androidCategory == ApplicationInfo.CATEGORY_ACCESSIBILITY
            ) {
                "utilities"
            } else {
                null
            }
        }

        return if (fallbackId != null && fallbackId in availableCategoryIds) fallbackId else null
    }
}
