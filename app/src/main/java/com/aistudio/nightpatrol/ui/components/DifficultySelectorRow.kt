package com.aistudio.nightpatrol.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.nightpatrol.model.Difficulty
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary

/**
 * The four difficulty chips, evenly spread across the row.
 *
 * [chipContainerColor] lets a screen tune the resting chip background (for example to sit on a
 * translucent card) and [chipTestTagPrefix] appends the [Difficulty.id] to a test tag so screens
 * that need stable handles can opt in.
 */
@Composable
fun DifficultySelectorRow(
    selected: Difficulty,
    onSelect: (Difficulty) -> Unit,
    modifier: Modifier = Modifier,
    chipContainerColor: Color = GothamSurface,
    chipTestTagPrefix: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Difficulty.entries.forEach { diff ->
            val isSel = diff == selected
            FilterChip(
                selected = isSel,
                onClick = { onSelect(diff) },
                label = {
                    Text(
                        text = diff.label(),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                    )
                },
                colors =
                    FilterChipDefaults.filterChipColors(
                        containerColor = chipContainerColor,
                        labelColor = InkPrimary,
                        selectedContainerColor = BatGold,
                        selectedLabelColor = GothamMidnight,
                    ),
                border =
                    FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSel,
                        borderColor = GothamBorder,
                        selectedBorderColor = BatGold,
                    ),
                modifier =
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .then(
                            if (chipTestTagPrefix != null) {
                                Modifier.testTag("$chipTestTagPrefix${diff.id}")
                            } else {
                                Modifier
                            },
                        ),
            )
        }
    }
}
