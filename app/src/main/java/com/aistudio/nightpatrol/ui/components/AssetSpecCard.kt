package com.aistudio.nightpatrol.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.CustomAssetSlot
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurfaceVariant
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary

/** Explains the upload rules of [slot] and offers the button that opens the file picker. */
@Composable
fun AssetSpecCard(
    slot: CustomAssetSlot,
    onPickFile: () -> Unit,
    buttonText: String,
    buttonTestTag: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GothamSurfaceVariant),
        border = BorderStroke(1.dp, GothamBorder),
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text =
                    stringResource(
                        R.string.asset_spec_card_title,
                        stringResource(slot.titleRes),
                    ),
                color = BatGold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text =
                    stringResource(
                        R.string.asset_spec_format_line,
                        stringResource(slot.formatRuleRes),
                    ),
                color = InkPrimary,
                fontSize = 12.sp,
            )
            Text(
                text =
                    stringResource(
                        R.string.asset_spec_size_line,
                        stringResource(slot.sizeRuleRes),
                    ),
                color = InkPrimary,
                fontSize = 12.sp,
            )
            Text(
                text =
                    stringResource(
                        R.string.asset_spec_ratio_line,
                        stringResource(slot.ratioRuleRes),
                    ),
                color = InkPrimary,
                fontSize = 12.sp,
            )
            slot.noteResIds.forEach { noteResId ->
                Text(
                    text =
                        stringResource(
                            R.string.asset_spec_note_line,
                            stringResource(noteResId),
                        ),
                    color = InkSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onPickFile,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(buttonTestTag),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = BatGold,
                        contentColor = GothamMidnight,
                    ),
            ) {
                Text(buttonText, fontWeight = FontWeight.Bold)
            }
        }
    }
}
