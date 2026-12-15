package com.aistudio.nightpatrol.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Widest a column of screen content may get before it is centred instead of stretched. */
val ContentMaxWidth: Dp = 560.dp

/** Widest a dialog-style card may get. */
val DialogMaxWidth: Dp = 420.dp

/**
 * Centres [content] and caps its width so the phone-shaped layout does not stretch edge to edge
 * on a tablet, a foldable or a landscape window.
 *
 * [modifier] is appended after the width constraint, so callers can still add `weight`,
 * scrolling or padding without disturbing the order the constraint was applied in.
 */
@Composable
fun AdaptiveContentContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = ContentMaxWidth,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = maxWidth).then(modifier),
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}
