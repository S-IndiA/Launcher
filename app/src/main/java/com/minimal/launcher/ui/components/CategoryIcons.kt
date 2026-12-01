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
import androidx.compose.material.icons.outlined.Public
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
            "banking" -> Icons.Outlined.AccountBalance
            "shopping" -> Icons.Outlined.ShoppingBag
            "communication" -> Icons.Outlined.ChatBubbleOutline
            "social" -> Icons.Outlined.Public
            "productivity" -> Icons.Outlined.CheckCircleOutline
            "travel" -> Icons.Outlined.Explore
            "health" -> Icons.Outlined.FavoriteBorder
            "entertainment" -> Icons.Outlined.SportsEsports
            "utilities" -> Icons.Outlined.Build
            else -> {
                val idx = abs(category.id.hashCode()) % customPool.size
                customPool[idx]
            }
        }
    }
}
