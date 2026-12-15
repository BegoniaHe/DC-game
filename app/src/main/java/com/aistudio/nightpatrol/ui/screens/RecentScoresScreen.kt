package com.aistudio.nightpatrol.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.aistudio.nightpatrol.ui.components.AdaptiveContentContainer
import com.aistudio.nightpatrol.ui.components.DifficultySelectorRow
import com.aistudio.nightpatrol.ui.components.label
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary

/** The most recent runs of the selected difficulty, newest first. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentScoresScreen(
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

    val recentScores = appState.scoresByDifficulty[viewedDifficulty]?.recentScores ?: emptyList()

    Scaffold(
        containerColor = GothamMidnight,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.scores_recent_title),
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
                        modifier = Modifier.testTag("recent_scores_back_button"),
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
            AdaptiveContentContainer(modifier = Modifier.fillMaxSize()) {
                DifficultySelectorRow(
                    selected = viewedDifficulty,
                    onSelect = {
                        onPlayButtonSfx()
                        viewedDifficulty = it
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text =
                        stringResource(
                            R.string.scores_recent_viewing_difficulty,
                            viewedDifficulty.label(),
                        ),
                    color = BatGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.testTag("recent_scores_difficulty_label"),
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (recentScores.isEmpty()) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = pluralStringResource(R.plurals.scores_recent_empty, 0),
                            color = InkSecondary,
                            fontSize = 15.sp,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(recentScores) { index, score ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors =
                                    CardDefaults.cardColors(
                                        containerColor = GothamSurface,
                                    ),
                                border =
                                    BorderStroke(
                                        1.dp,
                                        if (index == 0) BatGold else GothamBorder,
                                    ),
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
                                        text =
                                            if (index == 0) {
                                                pluralStringResource(
                                                    R.plurals.scores_recent_entry_latest,
                                                    1,
                                                )
                                            } else {
                                                pluralStringResource(
                                                    R.plurals.scores_recent_entry_index,
                                                    index + 1,
                                                    index + 1,
                                                )
                                            },
                                        color = if (index == 0) BatGold else InkSecondary,
                                        fontWeight =
                                            if (index == 0) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                    )
                                    Text(
                                        text = stringResource(R.string.common_score_value, score),
                                        color = InkPrimary,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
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
