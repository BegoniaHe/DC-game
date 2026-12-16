package com.aistudio.nightpatrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.model.Difficulty
import com.aistudio.nightpatrol.ui.theme.NightBorderStrong
import com.aistudio.nightpatrol.ui.theme.NightControl
import com.aistudio.nightpatrol.ui.theme.NightGoldEdge
import com.aistudio.nightpatrol.ui.theme.NightGoldFill
import com.aistudio.nightpatrol.ui.theme.NightInkSubtle
import com.aistudio.nightpatrol.ui.theme.NightOnGold

/**
 * 难度切换分段控件：被记录页与设置页共用。
 */
@Composable
fun DifficultyButtonGrid(
    selectedDifficulty: Difficulty,
    onSelect: (Difficulty) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Difficulty.entries.forEach { level ->
            val active = level == selectedDifficulty
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .background(if (active) NightGoldFill else NightControl)
                        .border(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) NightGoldEdge else NightBorderStrong,
                        ).clickable(role = Role.Button) { onSelect(level) }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .testTag("${testTagPrefix}_${level.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = level.label(),
                    color = if (active) NightOnGold else NightInkSubtle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
