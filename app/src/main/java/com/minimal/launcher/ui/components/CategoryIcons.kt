package com.minimal.launcher.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector
import com.minimal.launcher.data.AppCategory
import kotlin.math.abs

object CategoryIcons {

    private val customPool: List<ImageVector> = listOf(
        Icons.Outlined.Folder,
        Icons.Outlined.WorkOutline,
        Icons.Outlined.StarOutline,
        Icons.Outlined.BookmarkBorder,
        Icons.Outlined.AutoAwesome,
        Icons.Outlined.Layers,
        Icons.Outlined.Bolt
    )

    fun iconFor(category: AppCategory): ImageVector {
        return when (category.id) {
            "communication" -> Icons.Outlined.ChatBubbleOutline
            "social" -> Icons.Outlined.PeopleOutline
            "banking" -> Icons.Outlined.AccountBalance
            "shopping" -> Icons.Outlined.ShoppingBag
            "productivity" -> Icons.Outlined.CheckCircleOutline
            "audio_music" -> Icons.Outlined.MusicNote
            "video_players" -> Icons.Outlined.PlayCircleOutline
            "photography" -> Icons.Outlined.PhotoCamera
            "travel" -> Icons.Outlined.Explore
            "food" -> Icons.Outlined.Restaurant
            "health" -> Icons.Outlined.FavoriteBorder
            "news" -> Icons.Outlined.Newspaper
            "education" -> Icons.Outlined.MenuBook
            "entertainment" -> Icons.Outlined.SportsEsports
            "utilities" -> Icons.Outlined.Build
            "other" -> Icons.Outlined.MoreHoriz
            else -> {
                val idx = abs(category.id.hashCode()) % customPool.size
                customPool[idx]
            }
        }
    }
}
