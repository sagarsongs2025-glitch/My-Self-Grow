package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AnimatedScoreRing
import com.example.ui.components.BotanicalCard
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.GradientProgressBar
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestMain
import com.example.ui.theme.GoldBright
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.TrackSubTab
import com.example.ui.viewmodel.formatReadableDate

@Composable
fun HomeScreen(
    state: MainUiState,
    strings: AppStrings,
    onOpenTrack: (TrackSubTab) -> Unit,
    onOpenDiary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val score = state.activeScore
    val dayOfMonth = state.activeDate.takeLast(2).toIntOrNull() ?: 1
    val quote = strings.quotes[dayOfMonth % strings.quotes.size]
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_home_hero)
    } else null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Score Hero Card with botanical morning rays background
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .testTag("home_score_hero"),
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 6.dp,
            color = ForestMain,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = R.drawable.img_home_hero,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ForestDark.copy(alpha = 0.72f),
                                    ForestMain.copy(alpha = 0.42f),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                        ) {
                            Text(
                                text = strings.greeting,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatReadableDate(state.activeDate, strings.isHindi),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE8E1D3).copy(alpha = 0.9f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = if (score.diary == 0) strings.pendingDiary else strings.completedDiary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        AnimatedScoreRing(score = score.total, maxScore = 100)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HeroStatBox(
                            value = "${state.streak}",
                            label = strings.streak,
                            modifier = Modifier.weight(1f),
                        )
                        HeroStatBox(
                            value = "${score.doneCount}/6",
                            label = strings.sections,
                            modifier = Modifier.weight(1f),
                        )
                        HeroStatBox(
                            value = "${state.activeMonthAvg}",
                            label = strings.monthAvg,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Daily Thought Card
        BotanicalCard {
            CardHeaderRow(title = strings.dailyThought, badge = strings.focusBadge)
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = BurnishedGold,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = quote,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Score Breakdown Card
        BotanicalCard {
            CardHeaderRow(
                title = strings.scoreBreakdown,
                badge = "${score.total}/100",
            )
            val rows = listOf(
                Triple(strings.loaTitle.substringBefore(" ("), score.loa, 20),
                Triple(strings.fearTitle.substringBefore(" &").substringBefore(" और"), score.fear, 15),
                Triple(strings.mindTitle, score.mind, 20),
                Triple(strings.learnTitle.substringBefore(" &").substringBefore(" और"), score.learn, 20),
                Triple(strings.catShortGrat, score.grat, 15),
                Triple(strings.quickDiary, score.diary, 10),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { (label, value, max) ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$value / $max",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        GradientProgressBar(progress = value.toFloat() / max.toFloat())
                    }
                }
            }
        }

        // Quick Start 2x2 Grid
        BotanicalCard {
            CardHeaderRow(title = strings.quickStart)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickStartTile(
                        title = strings.quickLoa,
                        points = "${score.loa}/20",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = { onOpenTrack(TrackSubTab.LOA) },
                        modifier = Modifier.weight(1f).testTag("quick_loa_button"),
                    )
                    QuickStartTile(
                        title = strings.quickFear,
                        points = "${score.fear}/15",
                        icon = Icons.Rounded.Shield,
                        onClick = { onOpenTrack(TrackSubTab.FEAR) },
                        modifier = Modifier.weight(1f).testTag("quick_fear_button"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickStartTile(
                        title = strings.quickMind,
                        points = "${score.mind}/20",
                        icon = Icons.Rounded.SelfImprovement,
                        onClick = { onOpenTrack(TrackSubTab.MIND) },
                        modifier = Modifier.weight(1f).testTag("quick_mind_button"),
                    )
                    QuickStartTile(
                        title = strings.quickDiary,
                        points = "${score.diary}/10",
                        icon = Icons.Rounded.NightlightRound,
                        onClick = onOpenDiary,
                        modifier = Modifier.weight(1f).testTag("quick_diary_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = GoldBright,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE8E1D3).copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun QuickStartTile(
    title: String,
    points: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                )
                Text(
                    text = points,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
