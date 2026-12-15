package com.aistudio.nightpatrol.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.Difficulty
import com.aistudio.nightpatrol.ui.components.AdaptiveContentContainer
import com.aistudio.nightpatrol.ui.components.DifficultySelectorRow
import com.aistudio.nightpatrol.ui.components.label
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary

/** High score of the selected difficulty, plus a summary row for every difficulty. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighScoresScreen(
    appState: AppSettingsState,
    onPlayButtonSfx: () -> Unit,
    onBack: () -> Unit,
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
                title = {
                    Text(
                        text = stringResource(R.string.scores_high_title),
                        fontWeight = FontWeight.Bold,
                        color = BatGold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onPlayButtonSfx()
                            onBack()
                        },
                        modifier = Modifier.testTag("high_scores_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                            tint = InkPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GothamSurface),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AdaptiveContentContainer {
                DifficultySelectorRow(
                    selected = viewedDifficulty,
                    onSelect = {
                        onPlayButtonSfx()
                        viewedDifficulty = it
                    },
                )
                Spacer(modifier = Modifier.height(14.dp))

                val difficultyScores = appState.scoresByDifficulty[viewedDifficulty]
                val currentHigh = difficultyScores?.highScore ?: 0
                val recentCount = difficultyScores?.recentScores?.size ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface),
                    border = BorderStroke(1.5.dp, BatGold),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text =
                                stringResource(
                                    R.string.scores_viewing_difficulty,
                                    viewedDifficulty.label(),
                                ),
                            color = BatGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.testTag("high_scores_difficulty_label"),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "$currentHigh",
                            color = InkPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 52.sp,
                            modifier = Modifier.testTag("high_score_value"),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text =
                                pluralStringResource(
                                    R.plurals.scores_recorded_run_count,
                                    recentCount,
                                    recentCount,
                                ),
                            color = InkSecondary,
                            fontSize = 13.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.scores_overview_title),
                    color = InkSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))

                Difficulty.entries.forEach { diff ->
                    val score = appState.scoresByDifficulty[diff]?.highScore ?: 0
                    val isViewed = diff == viewedDifficulty
                    Card(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = GothamSurface),
                        border = BorderStroke(1.dp, if (isViewed) BatGold else GothamBorder),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = diff.label(),
                                color = if (isViewed) BatGold else InkPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(R.string.common_score_value, score),
                                color = InkPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}
