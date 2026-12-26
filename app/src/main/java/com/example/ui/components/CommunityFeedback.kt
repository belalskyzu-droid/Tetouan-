package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.UiStrings
import com.example.data.model.AppRating
import com.example.data.model.AppRatingStats
import com.example.data.model.AppStats
import com.example.ui.theme.HeritageBrass
import java.util.Locale

@Composable
fun CommunityStatsStrip(
    appStats: AppStats,
    appRatingStats: AppRatingStats,
    placesCount: Int,
    strings: UiStrings,
    onRateAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("community_stats_strip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp)
        ) {
            // Visitors count
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .testTag("visitors_count_tile")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = strings.visitorsLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatCompactNumber(appStats.totalVisits),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = strings.visitorsLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            VerticalDivider(
                modifier = Modifier.height(38.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // App rating (clickable shortcut)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onRateAppClick)
                    .padding(vertical = 4.dp, horizontal = 4.dp)
                    .testTag("app_rating_stat_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = strings.appRatingTitle,
                    tint = HeritageBrass,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (appRatingStats.count > 0) {
                        String.format(Locale.US, "%.1f", appRatingStats.average)
                    } else {
                        "—"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = if (appRatingStats.count > 0) {
                        "${appRatingStats.count} ${strings.appRatingsCountSuffix}"
                    } else {
                        strings.rateAppCta
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            VerticalDivider(
                modifier = Modifier.height(38.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Verified places count
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Place,
                    contentDescription = strings.placesCountSuffix,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = placesCount.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = strings.placesCountSuffix,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AppRatingSectionCard(
    appStats: AppStats,
    appRatingStats: AppRatingStats,
    currentUserRating: AppRating?,
    strings: UiStrings,
    onOpenRatingDialog: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeStars = currentUserRating?.stars ?: 0

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_rating_section_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.appRatingTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = strings.appRatingSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (appRatingStats.count > 0) {
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = HeritageBrass,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", appRatingStats.average),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Quick interactive 5-star row with accessible 48.dp touch targets
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                (1..5).forEach { star ->
                    val filled = star <= activeStars
                    val tint by animateColorAsState(
                        targetValue = if (filled) HeritageBrass else MaterialTheme.colorScheme.outline,
                        animationSpec = spring(),
                        label = "star_tint_$star"
                    )
                    IconButton(
                        onClick = { onOpenRatingDialog(star) },
                        modifier = Modifier.testTag("quick_app_star_$star")
                    ) {
                        Icon(
                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "$star ${strings.ratingLabel}",
                            tint = tint,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            if (currentUserRating != null) {
                Text(
                    text = "${strings.yourRatingLabel}: ${currentUserRating.stars}/5" +
                        (currentUserRating.comment?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = buildString {
                            append(formatCompactNumber(appStats.uniqueVisitors))
                            append(" ")
                            append(strings.uniqueVisitorsLabel)
                            if (appRatingStats.count > 0) {
                                append(" · ")
                                append(appRatingStats.count)
                                append(" ")
                                append(strings.appRatingsCountSuffix)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = { onOpenRatingDialog(if (activeStars in 1..5) activeStars else 5) },
                    modifier = Modifier.testTag("open_app_rating_dialog_button")
                ) {
                    Text(if (currentUserRating != null) strings.updateAppRatingCta else strings.rateAppCta)
                }
            }
        }
    }
}

@Composable
fun AppRatingDialog(
    initialRating: Int,
    existingRating: AppRating?,
    appRatings: List<AppRating>,
    appRatingStats: AppRatingStats,
    isSubmitting: Boolean,
    strings: UiStrings,
    onSubmit: (Int, String?) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStars by remember(initialRating, existingRating) {
        mutableIntStateOf(
            when {
                initialRating in 1..5 -> initialRating
                existingRating != null -> existingRating.stars
                else -> 5
            }
        )
    }
    var comment by remember(existingRating) {
        mutableStateOf(existingRating?.comment.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.appRatingTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = strings.appRatingSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    (1..5).forEach { star ->
                        val selected = star <= selectedStars
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier.testTag("app_rating_star_$star")
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star ${strings.ratingLabel}",
                                tint = if (selected) HeritageBrass else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { if (it.length <= 600) comment = it },
                    placeholder = { Text(strings.appRatingCommentHint) },
                    maxLines = 4,
                    supportingText = {
                        Text("${comment.length}/600")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_rating_comment_input")
                )

                if (existingRating != null) {
                    TextButton(
                        onClick = onDelete,
                        enabled = !isSubmitting,
                        modifier = Modifier.testTag("app_rating_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.deleteReviewButton,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                if (appRatingStats.count > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "${strings.recentAppRatingsTitle} · ${String.format(Locale.US, "%.1f", appRatingStats.average)}★ (${appRatingStats.count})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    appRatings.filter { !it.comment.isNullOrBlank() }.take(3).forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${entry.userDisplayName} · ${entry.stars}★",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                entry.comment?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedStars, comment) },
                enabled = !isSubmitting && selectedStars in 1..5,
                modifier = Modifier.testTag("app_rating_submit_button")
            ) {
                Text(if (existingRating != null) strings.updateReviewButton else strings.submitReviewButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

fun formatCompactNumber(value: Long): String = when {
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 10_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> value.toString()
}
