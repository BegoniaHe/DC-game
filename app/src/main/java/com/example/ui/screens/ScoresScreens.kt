package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettingsState
import com.example.model.Difficulty
import com.example.ui.theme.BatGold
import com.example.ui.theme.GothamBorder
import com.example.ui.theme.GothamMidnight
import com.example.ui.theme.GothamSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighScoresScreen(
    appState: AppSettingsState,
    onPlayButtonSfx: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onPlayButtonSfx()
        onBack()
    }

    var viewedDifficulty by remember(appState.selectedDifficulty) {
        mutableStateOf(appState.selectedDifficulty)
    }

    Scaffold(
        containerColor = GothamMidnight,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("历史最高分", fontWeight = FontWeight.Bold, color = BatGold) },
                navigationIcon = {
                    IconButton(
                        onClick = { onPlayButtonSfx(); onBack() },
                        modifier = Modifier.testTag("high_scores_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = InkPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GothamSurface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                DifficultySelectorRow(
                    selected = viewedDifficulty,
                    onSelect = {
                        onPlayButtonSfx()
                        viewedDifficulty = it
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))

                val currentHigh = appState.scoresByDifficulty[viewedDifficulty]?.highScore ?: 0
                val recentCount = appState.scoresByDifficulty[viewedDifficulty]?.recentScores?.size ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface),
                    border = BorderStroke(1.5.dp, BatGold),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "当前查看难度：${viewedDifficulty.displayName}",
                            color = BatGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.testTag("high_scores_difficulty_label")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "$currentHigh",
                            color = InkPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 52.sp,
                            modifier = Modifier.testTag("high_score_value")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "最近记录局数：$recentCount 次",
                            color = InkSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text("各难度最高分总览", color = InkSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                Difficulty.entries.forEach { diff ->
                    val score = appState.scoresByDifficulty[diff]?.highScore ?: 0
                    val isViewed = diff == viewedDifficulty
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = GothamSurface),
                        border = BorderStroke(1.dp, if (isViewed) BatGold else GothamBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = diff.displayName,
                                color = if (isViewed) BatGold else InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$score 分",
                                color = InkPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentScoresScreen(
    appState: AppSettingsState,
    onPlayButtonSfx: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onPlayButtonSfx()
        onBack()
    }

    var viewedDifficulty by remember(appState.selectedDifficulty) {
        mutableStateOf(appState.selectedDifficulty)
    }

    val recentScores = appState.scoresByDifficulty[viewedDifficulty]?.recentScores ?: emptyList()

    Scaffold(
        containerColor = GothamMidnight,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("最近20次成绩", fontWeight = FontWeight.Bold, color = BatGold) },
                navigationIcon = {
                    IconButton(
                        onClick = { onPlayButtonSfx(); onBack() },
                        modifier = Modifier.testTag("recent_scores_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = InkPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GothamSurface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
            ) {
                DifficultySelectorRow(
                    selected = viewedDifficulty,
                    onSelect = {
                        onPlayButtonSfx()
                        viewedDifficulty = it
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "当前查看难度：${viewedDifficulty.displayName}（最多保留最近 20 次）",
                    color = BatGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.testTag("recent_scores_difficulty_label")
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (recentScores.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "该难度暂无夜巡成绩，快去挑战吧！",
                            color = InkSecondary,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(recentScores) { index, score ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = GothamSurface),
                                border = BorderStroke(1.dp, if (index == 0) BatGold else GothamBorder),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (index == 0) "第 1 条（最新）" else "第 ${index + 1} 条",
                                        color = if (index == 0) BatGold else InkSecondary,
                                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = "$score 分",
                                        color = InkPrimary,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DifficultySelectorRow(
    selected: Difficulty,
    onSelect: (Difficulty) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Difficulty.entries.forEach { diff ->
            val isSel = diff == selected
            FilterChip(
                selected = isSel,
                onClick = { onSelect(diff) },
                label = {
                    Text(
                        text = diff.displayName,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = GothamSurface,
                    labelColor = InkPrimary,
                    selectedContainerColor = BatGold,
                    selectedLabelColor = GothamMidnight
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSel,
                    borderColor = GothamBorder,
                    selectedBorderColor = BatGold
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )
        }
    }
}
