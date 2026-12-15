package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettingsState
import com.example.model.Difficulty
import com.example.ui.components.CharacterPreviewBox
import com.example.ui.components.PixelBackgroundBackdrop
import com.example.ui.theme.BatGold
import com.example.ui.theme.GothamBorder
import com.example.ui.theme.GothamMidnight
import com.example.ui.theme.GothamSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

@Composable
fun HomeScreen(
    appState: AppSettingsState,
    onSelectDifficulty: (Difficulty) -> Unit,
    onStartGame: () -> Unit,
    onOpenHighScores: () -> Unit,
    onOpenRecentScores: () -> Unit,
    onOpenSkins: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayButtonSfx: () -> Unit
) {
    val activeCharacter = remember(appState) { appState.resolveActiveCharacter() }
    val activeBackground = remember(appState) { appState.resolveActiveBackground() }

    Box(modifier = Modifier.fillMaxSize()) {
        PixelBackgroundBackdrop(
            backgroundSkin = activeBackground,
            modifier = Modifier.fillMaxSize(),
            scrimAlpha = 0.48f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Centered Game Title
                Text(
                    text = "夜巡模拟器",
                    style = MaterialTheme.typography.displaySmall,
                    color = BatGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Current Selected Vigilante Showcase (mandatory on Home)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface.copy(alpha = 0.88f)),
                    border = BorderStroke(1.5.dp, BatGold),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .background(GothamMidnight.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                .border(1.dp, GothamBorder, RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CharacterPreviewBox(
                                character = activeCharacter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("home_character_image")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = activeCharacter.name,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.testTag("home_character_name")
                        )
                        if (activeCharacter.isAnimatedGif) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "动态 GIF 义警",
                                color = BatGold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4 Difficulty Selector Chips
                Text(
                    text = "选择夜巡难度",
                    color = InkSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val selected = diff == appState.selectedDifficulty
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onPlayButtonSfx()
                                onSelectDifficulty(diff)
                            },
                            label = {
                                Text(
                                    text = diff.displayName,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = GothamSurface.copy(alpha = 0.85f),
                                labelColor = InkPrimary,
                                selectedContainerColor = BatGold,
                                selectedLabelColor = GothamMidnight
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = GothamBorder,
                                selectedBorderColor = BatGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("difficulty_chip_${diff.id}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 5 Required Home Entry Buttons
                Button(
                    onClick = {
                        onPlayButtonSfx()
                        onStartGame()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("home_start_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BatGold,
                        contentColor = GothamMidnight
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("开始游戏", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                HomeMenuButton(
                    title = "历史最高分",
                    icon = Icons.Filled.EmojiEvents,
                    testTag = "home_high_scores_button",
                    onClick = {
                        onPlayButtonSfx()
                        onOpenHighScores()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                HomeMenuButton(
                    title = "最近20次成绩",
                    icon = Icons.Filled.History,
                    testTag = "home_recent_scores_button",
                    onClick = {
                        onPlayButtonSfx()
                        onOpenRecentScores()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                HomeMenuButton(
                    title = "选择皮肤",
                    icon = Icons.Filled.Palette,
                    testTag = "home_skins_button",
                    onClick = {
                        onPlayButtonSfx()
                        onOpenSkins()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                HomeMenuButton(
                    title = "设置",
                    icon = Icons.Filled.Settings,
                    testTag = "home_settings_button",
                    onClick = {
                        onPlayButtonSfx()
                        onOpenSettings()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HomeMenuButton(
    title: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GothamBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GothamSurface.copy(alpha = 0.88f),
            contentColor = InkPrimary
        )
    ) {
        Icon(icon, contentDescription = null, tint = BatGold, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
