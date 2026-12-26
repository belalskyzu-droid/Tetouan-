package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.core.UiStrings
import com.example.core.categoryLabel
import com.example.data.model.PlaceCategory
import com.example.ui.theme.HeritageBrass
import com.example.ui.theme.IconGradAtmsBottom
import com.example.ui.theme.IconGradAtmsTop
import com.example.ui.theme.IconGradAttractionsBottom
import com.example.ui.theme.IconGradAttractionsTop
import com.example.ui.theme.IconGradBeachesBottom
import com.example.ui.theme.IconGradBeachesTop
import com.example.ui.theme.IconGradChurchesBottom
import com.example.ui.theme.IconGradChurchesTop
import com.example.ui.theme.IconGradGymsBottom
import com.example.ui.theme.IconGradGymsTop
import com.example.ui.theme.IconGradHammamsBottom
import com.example.ui.theme.IconGradHammamsTop
import com.example.ui.theme.IconGradHealthBottom
import com.example.ui.theme.IconGradHealthTop
import com.example.ui.theme.IconGradHotelsBottom
import com.example.ui.theme.IconGradHotelsTop
import com.example.ui.theme.IconGradKidsBottom
import com.example.ui.theme.IconGradKidsTop
import com.example.ui.theme.IconGradMallsBottom
import com.example.ui.theme.IconGradMallsTop
import com.example.ui.theme.IconGradMedinaBottom
import com.example.ui.theme.IconGradMedinaTop
import com.example.ui.theme.IconGradMosquesBottom
import com.example.ui.theme.IconGradMosquesTop
import com.example.ui.theme.IconGradParksBottom
import com.example.ui.theme.IconGradParksTop
import com.example.ui.theme.IconGradRestaurantsBottom
import com.example.ui.theme.IconGradRestaurantsTop
import com.example.ui.theme.IconGradShrinesBottom
import com.example.ui.theme.IconGradShrinesTop
import com.example.ui.theme.IconGradSouksBottom
import com.example.ui.theme.IconGradSouksTop
import com.example.ui.theme.IconGradTransportBottom
import com.example.ui.theme.IconGradTransportTop

fun categoryGradient(category: PlaceCategory): Brush {
    val (top, bottom) = when (category) {
        PlaceCategory.ATTRACTIONS -> IconGradAttractionsTop to IconGradAttractionsBottom
        PlaceCategory.MEDINA -> IconGradMedinaTop to IconGradMedinaBottom
        PlaceCategory.BEACHES -> IconGradBeachesTop to IconGradBeachesBottom
        PlaceCategory.MOSQUES -> IconGradMosquesTop to IconGradMosquesBottom
        PlaceCategory.CHURCHES -> IconGradChurchesTop to IconGradChurchesBottom
        PlaceCategory.SHRINES -> IconGradShrinesTop to IconGradShrinesBottom
        PlaceCategory.HOTELS -> IconGradHotelsTop to IconGradHotelsBottom
        PlaceCategory.RESTAURANTS -> IconGradRestaurantsTop to IconGradRestaurantsBottom
        PlaceCategory.HAMMAMS -> IconGradHammamsTop to IconGradHammamsBottom
        PlaceCategory.GYMS -> IconGradGymsTop to IconGradGymsBottom
        PlaceCategory.PARKS -> IconGradParksTop to IconGradParksBottom
        PlaceCategory.KIDS_PLAY -> IconGradKidsTop to IconGradKidsBottom
        PlaceCategory.SOUKS -> IconGradSouksTop to IconGradSouksBottom
        PlaceCategory.MALLS -> IconGradMallsTop to IconGradMallsBottom
        PlaceCategory.HEALTH -> IconGradHealthTop to IconGradHealthBottom
        PlaceCategory.TRANSPORT -> IconGradTransportTop to IconGradTransportBottom
        PlaceCategory.ATMS -> IconGradAtmsTop to IconGradAtmsBottom
    }
    return Brush.verticalGradient(colors = listOf(top, bottom))
}

@Composable
fun CategorySquircleBadge(
    category: PlaceCategory,
    size: Dp = 62.dp,
    iconSize: Dp = 30.dp,
    selected: Boolean = false,
    count: Int? = null,
    modifier: Modifier = Modifier
) {
    val shape = remember(size) {
        MoorishArchShape(archHeightFraction = 0.44f, bottomCornerRadius = (size.value * 0.24f).dp)
    }
    Box(modifier = modifier.size(size)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (selected) 8.dp else 4.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.25f)
                )
                .clip(shape)
                .background(categoryGradient(category))
                .border(
                    width = if (selected) 2.5.dp else 1.4.dp,
                    color = if (selected) Color.White else HeritageBrass.copy(alpha = 0.58f),
                    shape = shape
                )
        ) {
            // Subtle glossy top reflection reminiscent of modern phone launcher icons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(size * 0.45f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.26f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(iconSize)
            )
        }
        if (count != null && count > 0) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun CategoryAppIconGrid(
    categories: List<PlaceCategory>,
    countsByCategory: Map<PlaceCategory, Int>,
    selectedCategory: PlaceCategory?,
    lang: AppLanguage,
    onSelect: (PlaceCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth >= 700.dp -> 6
            maxWidth >= 500.dp -> 5
            else -> 4
        }
        val rows = remember(categories, columns) { categories.chunked(columns) }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            rows.forEach { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { cat ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val scale by animateFloatAsState(
                            targetValue = if (pressed) 0.91f else 1f,
                            label = "icon_press_scale"
                        )
                        val label = categoryLabel(cat, lang)
                        val isSelected = selectedCategory == cat
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .scale(scale)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelect(cat) }
                                )
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("cat_chip_${cat.name}")
                        ) {
                            CategorySquircleBadge(
                                category = cat,
                                size = 60.dp,
                                iconSize = 29.dp,
                                selected = isSelected,
                                count = countsByCategory[cat]
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.sp
                            )
                        }
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun EasyBackHeader(
    title: String,
    subtitle: String? = null,
    strings: UiStrings,
    onBack: () -> Unit,
    leadingBadge: @Composable (() -> Unit)? = null,
    trailingAction: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("easy_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.backLabel,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (leadingBadge != null) {
                leadingBadge()
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingAction != null) {
                trailingAction()
            }
        }
    }
}
