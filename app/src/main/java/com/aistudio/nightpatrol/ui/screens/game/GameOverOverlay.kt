package com.aistudio.nightpatrol.ui.screens.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary
import com.aistudio.nightpatrol.ui.theme.VigilanteCrimson

/**
 * The end-of-run card: this run's score, the best score so far and the home / restart actions.
 *
 * [previousBest] is the best score recorded before this run, so a new record can be announced.
 */
@Composable
fun GameOverOverlay(
    score: Int,
    previousBest: Int,
    difficultyName: String,
    characterName: String,
    onPlayButton: () -> Unit,
    onExitToHome: () -> Unit,
    onRestart: () -> Unit,
) {
    val bestAfterRun = maxOf(previousBest, score)
    val isNewBest = score > previousBest && score > 0
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            colors = CardDefaults.cardColors(containerColor = GothamSurface),
            border = BorderStroke(2.dp, BatGold),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.game_over_title),
                    color = VigilanteCrimson,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text =
                        stringResource(
                            R.string.game_over_subtitle,
                            difficultyName,
                            characterName,
                        ),
                    color = InkSecondary,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.game_over_score_label),
                            color = InkSecondary,
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$score",
                            color = BatGold,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            modifier = Modifier.testTag("gameover_score_text"),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text =
                                if (isNewBest) {
                                    stringResource(R.string.game_over_new_best)
                                } else {
                                    stringResource(R.string.game_over_best)
                                },
                            color = if (isNewBest) BatGold else InkSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (isNewBest) FontWeight.Bold else FontWeight.Normal,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$bestAfterRun",
                            color = InkPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlayButton()
                            onExitToHome()
                        },
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gameover_home_button"),
                        border = BorderStroke(1.dp, GothamBorder),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.common_back_to_home),
                            color = InkPrimary,
                        )
                    }
                    Button(
                        onClick = {
                            onPlayButton()
                            onRestart()
                        },
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gameover_restart_button"),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = BatGold,
                                contentColor = GothamMidnight,
                            ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.game_over_restart_button),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
