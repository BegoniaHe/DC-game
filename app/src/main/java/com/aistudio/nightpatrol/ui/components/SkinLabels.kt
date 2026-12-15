package com.aistudio.nightpatrol.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aistudio.nightpatrol.model.BackgroundSkin
import com.aistudio.nightpatrol.model.CharacterSkin
import com.aistudio.nightpatrol.model.Difficulty
import com.aistudio.nightpatrol.model.ObstacleSkin
import com.aistudio.nightpatrol.model.SkinCategory

/**
 * Resolves the resource-backed labels of the game models.
 *
 * The models only store `@StringRes` ids so that no user-visible text lives outside
 * `strings.xml`; Compose call sites go through these helpers instead.
 */
@Composable
fun Difficulty.label(): String = stringResource(labelRes)

@Composable
fun SkinCategory.title(): String = stringResource(titleRes)

@Composable
fun CharacterSkin.displayName(): String =
    when (this) {
        is CharacterSkin.BuiltIn -> {
            stringResource(nameRes)
        }

        is CharacterSkin.CustomStaticPng -> {
            name ?: stringResource(CharacterSkin.DEFAULT_CUSTOM_PNG_NAME_RES)
        }

        is CharacterSkin.CustomDynamicGif -> {
            name ?: stringResource(CharacterSkin.DEFAULT_CUSTOM_GIF_NAME_RES)
        }
    }

@Composable
fun ObstacleSkin.displayName(): String = stringResource(nameRes)

@Composable
fun BackgroundSkin.displayName(): String = stringResource(nameRes)
