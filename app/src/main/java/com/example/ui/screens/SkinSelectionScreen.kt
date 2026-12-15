package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.media.BitmapLoader
import com.example.media.CustomAssetSlot
import com.example.media.ImageValidationResult
import com.example.model.AppSettingsState
import com.example.model.BackgroundSkin
import com.example.model.CharacterSkin
import com.example.model.ObstacleSkin
import com.example.model.SkinCategory
import com.example.ui.components.AssetSpecCard
import com.example.ui.components.CharacterPreviewBox
import com.example.ui.components.ImageValidationPreviewDialog
import com.example.ui.components.PipePairPreviewBox
import com.example.ui.components.PixelBackgroundBackdrop
import com.example.ui.components.PixelSquareBitmap
import com.example.ui.theme.BatGold
import com.example.ui.theme.GothamBorder
import com.example.ui.theme.GothamMidnight
import com.example.ui.theme.GothamSurface
import com.example.ui.theme.GothamSurfaceVariant
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkinSelectionScreen(
    appState: AppSettingsState,
    pendingImageUpload: Pair<CustomAssetSlot, ImageValidationResult>?,
    onApplyCharacter: (String) -> Unit,
    onApplyObstacle: (String) -> Unit,
    onApplyBackground: (String) -> Unit,
    onRestoreDefaultBackground: () -> Unit,
    onSaveCustomPngName: (String) -> Unit,
    onSaveCustomGifName: (String) -> Unit,
    onPickImage: (Uri, CustomAssetSlot) -> Unit,
    onConfirmImageUpload: () -> Unit,
    onDismissImageUpload: () -> Unit,
    onPlayButtonSfx: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onPlayButtonSfx()
        onBack()
    }

    var activeCategory by remember { mutableStateOf(SkinCategory.VIGILANTE) }
    var previewCharId by remember { mutableStateOf<String?>(null) }
    var previewObstacleId by remember { mutableStateOf<String?>(null) }
    var previewBackgroundId by remember { mutableStateOf<String?>(null) }

    var pendingSlotForPicker by remember { mutableStateOf<CustomAssetSlot?>(null) }
    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val slot = pendingSlotForPicker
        if (uri != null && slot != null) {
            onPickImage(uri, slot)
        }
    }

    fun launchPickerFor(slot: CustomAssetSlot) {
        onPlayButtonSfx()
        pendingSlotForPicker = slot
        val mime = if (slot == CustomAssetSlot.CHARACTER_GIF) arrayOf("image/gif") else arrayOf("image/png")
        documentLauncher.launch(mime)
    }

    if (pendingImageUpload != null) {
        ImageValidationPreviewDialog(
            slot = pendingImageUpload.first,
            result = pendingImageUpload.second,
            onConfirm = {
                onPlayButtonSfx()
                onConfirmImageUpload()
            },
            onDismiss = {
                onPlayButtonSfx()
                onDismissImageUpload()
            }
        )
    }

    Scaffold(
        containerColor = GothamMidnight,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("选择皮肤", fontWeight = FontWeight.Bold, color = BatGold) },
                navigationIcon = {
                    IconButton(
                        onClick = { onPlayButtonSfx(); onBack() },
                        modifier = Modifier.testTag("skins_back_button")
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
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabRow(
                selectedTabIndex = activeCategory.ordinal,
                containerColor = GothamSurface,
                contentColor = BatGold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeCategory.ordinal]),
                        color = BatGold
                    )
                }
            ) {
                SkinCategory.entries.forEach { cat ->
                    Tab(
                        selected = activeCategory == cat,
                        onClick = {
                            onPlayButtonSfx()
                            activeCategory = cat
                        },
                        text = {
                            Text(
                                text = cat.title,
                                fontWeight = if (activeCategory == cat) FontWeight.Bold else FontWeight.Normal,
                                color = if (activeCategory == cat) BatGold else InkSecondary
                            )
                        },
                        modifier = Modifier.testTag("skin_tab_${cat.name.lowercase()}")
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeCategory) {
                    SkinCategory.VIGILANTE -> {
                        VigilanteCategoryContent(
                            appState = appState,
                            previewCharId = previewCharId,
                            onPreviewChar = { id ->
                                onPlayButtonSfx()
                                previewCharId = id
                            },
                            onConfirmApply = { id ->
                                onPlayButtonSfx()
                                onApplyCharacter(id)
                                previewCharId = null
                            },
                            onCancelPreview = {
                                onPlayButtonSfx()
                                previewCharId = null
                            },
                            onSaveCustomPngName = {
                                onPlayButtonSfx()
                                onSaveCustomPngName(it)
                            },
                            onSaveCustomGifName = {
                                onPlayButtonSfx()
                                onSaveCustomGifName(it)
                            },
                            onUploadPng = { launchPickerFor(CustomAssetSlot.CHARACTER_PNG) },
                            onUploadGif = { launchPickerFor(CustomAssetSlot.CHARACTER_GIF) }
                        )
                    }
                    SkinCategory.OBSTACLE -> {
                        ObstacleCategoryContent(
                            appState = appState,
                            previewObstacleId = previewObstacleId,
                            onPreviewObstacle = { id ->
                                onPlayButtonSfx()
                                previewObstacleId = id
                            },
                            onConfirmApply = { id ->
                                onPlayButtonSfx()
                                onApplyObstacle(id)
                                previewObstacleId = null
                            },
                            onCancelPreview = {
                                onPlayButtonSfx()
                                previewObstacleId = null
                            },
                            onUploadCap = { launchPickerFor(CustomAssetSlot.PIPE_CAP) },
                            onUploadBody = { launchPickerFor(CustomAssetSlot.PIPE_BODY) }
                        )
                    }
                    SkinCategory.BACKGROUND -> {
                        BackgroundCategoryContent(
                            appState = appState,
                            previewBackgroundId = previewBackgroundId,
                            onPreviewBackground = { id ->
                                onPlayButtonSfx()
                                previewBackgroundId = id
                            },
                            onConfirmApply = { id ->
                                onPlayButtonSfx()
                                onApplyBackground(id)
                                previewBackgroundId = null
                            },
                            onCancelPreview = {
                                onPlayButtonSfx()
                                previewBackgroundId = null
                            },
                            onRestoreDefaultBackground = {
                                onPlayButtonSfx()
                                previewBackgroundId = null
                                onRestoreDefaultBackground()
                            },
                            onUploadBg = { launchPickerFor(CustomAssetSlot.BACKGROUND_PNG) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VigilanteCategoryContent(
    appState: AppSettingsState,
    previewCharId: String?,
    onPreviewChar: (String) -> Unit,
    onConfirmApply: (String) -> Unit,
    onCancelPreview: () -> Unit,
    onSaveCustomPngName: (String) -> Unit,
    onSaveCustomGifName: (String) -> Unit,
    onUploadPng: () -> Unit,
    onUploadGif: () -> Unit
) {
    val activeChar = appState.resolveActiveCharacter()
    val customPngSkin = CharacterSkin.CustomStaticPng(appState.customPngName, appState.customPngPath)
    val customGifSkin = CharacterSkin.CustomDynamicGif(appState.customGifName, appState.customGifPath)
    val allTenCharacters: List<CharacterSkin> = CharacterSkin.builtIns + customPngSkin + customGifSkin

    val previewSkin = previewCharId?.let { id -> allTenCharacters.find { it.id == id } }

    // Preview + Confirm Panel (strictly requires confirmation before applying)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(1.5.dp, if (previewSkin != null) BatGold else GothamBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (previewSkin != null) "预览义警（需点击确认才正式应用）" else "当前已应用义警：${activeChar.name}",
                color = if (previewSkin != null) BatGold else InkSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            val shown = previewSkin ?: activeChar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .background(GothamMidnight, RoundedCornerShape(10.dp))
                        .border(1.dp, GothamBorder, RoundedCornerShape(10.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CharacterPreviewBox(character = shown, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(shown.name, color = InkPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (shown) {
                            is CharacterSkin.BuiltIn -> "内置静态角色（名称不可编辑）"
                            is CharacterSkin.CustomStaticPng -> "独立静态 PNG 自定义角色"
                            is CharacterSkin.CustomDynamicGif -> "独立动态 GIF 自定义角色（循环播放）"
                        },
                        color = InkSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            if (previewSkin != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val canApply = when (previewSkin) {
                    is CharacterSkin.BuiltIn -> true
                    is CharacterSkin.CustomStaticPng -> previewSkin.filePath != null
                    is CharacterSkin.CustomDynamicGif -> previewSkin.filePath != null
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onCancelPreview,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("cancel_char_preview"),
                        border = BorderStroke(1.dp, GothamBorder)
                    ) {
                        Text("取消预览", color = InkPrimary)
                    }
                    Button(
                        onClick = { onConfirmApply(previewSkin.id) },
                        enabled = canApply,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_char_apply"),
                        colors = ButtonDefaults.buttonColors(containerColor = BatGold, contentColor = GothamMidnight)
                    ) {
                        Text(if (canApply) "确认应用" else "请先上传图片", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Text("内置 8 位义警（点击预览）", color = InkSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

    // 2-column grid of the 8 built-in characters
    CharacterSkin.builtIns.chunked(2).forEach { rowItems ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            rowItems.forEach { item ->
                CharacterChoiceCard(
                    skin = item,
                    isApplied = appState.selectedCharacterId == item.id,
                    isPreviewing = previewCharId == item.id,
                    onClick = { onPreviewChar(item.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Independent Custom Static PNG Slot
    Text("自定义静态角色槽位 (PNG)", color = BatGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CharacterChoiceCard(
            skin = customPngSkin,
            isApplied = appState.selectedCharacterId == customPngSkin.id,
            isPreviewing = previewCharId == customPngSkin.id,
            onClick = { onPreviewChar(customPngSkin.id) },
            modifier = Modifier.fillMaxWidth()
        )
    }
    NicknameEditorRow(
        label = "静态角色昵称（最多8字符）",
        currentName = appState.customPngName,
        testTag = "custom_png_nickname_input",
        onSave = {
            onSaveCustomPngName(it)
        }
    )
    AssetSpecCard(
        slot = CustomAssetSlot.CHARACTER_PNG,
        onPickFile = onUploadPng,
        buttonText = if (appState.customPngPath == null) "上传静态 PNG 角色" else "替换静态 PNG 角色",
        buttonTestTag = "upload_custom_png_button"
    )

    // Independent Custom Dynamic GIF Slot
    Spacer(modifier = Modifier.height(6.dp))
    Text("额外自定义动态角色槽位 (GIF)", color = BatGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    CharacterChoiceCard(
        skin = customGifSkin,
        isApplied = appState.selectedCharacterId == customGifSkin.id,
        isPreviewing = previewCharId == customGifSkin.id,
        onClick = { onPreviewChar(customGifSkin.id) },
        modifier = Modifier.fillMaxWidth()
    )
    NicknameEditorRow(
        label = "动态 GIF 角色昵称（最多8字符）",
        currentName = appState.customGifName,
        testTag = "custom_gif_nickname_input",
        onSave = {
            onSaveCustomGifName(it)
        }
    )
    AssetSpecCard(
        slot = CustomAssetSlot.CHARACTER_GIF,
        onPickFile = onUploadGif,
        buttonText = if (appState.customGifPath == null) "上传动态 GIF 角色" else "替换动态 GIF 角色",
        buttonTestTag = "upload_custom_gif_button"
    )
}

@Composable
private fun CharacterChoiceCard(
    skin: CharacterSkin,
    isApplied: Boolean,
    isPreviewing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isPreviewing -> BatGold
        isApplied -> InkPrimary
        else -> GothamBorder
    }
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("char_card_${skin.id}"),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(if (isPreviewing || isApplied) 2.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(GothamMidnight, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                CharacterPreviewBox(character = skin, modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = skin.name,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isApplied -> "使用中"
                        isPreviewing -> "预览中"
                        skin.isAnimatedGif -> "动态 GIF"
                        skin.isCustom -> "静态 PNG"
                        else -> "点击预览"
                    },
                    color = if (isApplied || isPreviewing) BatGold else InkSecondary,
                    fontSize = 11.sp
                )
            }
            if (isApplied) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "使用中",
                    tint = BatGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun NicknameEditorRow(
    label: String,
    currentName: String,
    testTag: String,
    onSave: (String) -> Unit
) {
    var draft by remember(currentName) { mutableStateOf(currentName) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = { input ->
                if (input.length <= CharacterSkin.MAX_CUSTOM_NICKNAME_LENGTH) {
                    draft = input
                }
            },
            label = { Text(label, fontSize = 12.sp) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BatGold,
                unfocusedBorderColor = GothamBorder,
                focusedTextColor = InkPrimary,
                unfocusedTextColor = InkPrimary
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        )
        Button(
            onClick = { onSave(draft) },
            modifier = Modifier.height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GothamSurfaceVariant, contentColor = BatGold),
            border = BorderStroke(1.dp, BatGold)
        ) {
            Text("保存昵称", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ObstacleCategoryContent(
    appState: AppSettingsState,
    previewObstacleId: String?,
    onPreviewObstacle: (String) -> Unit,
    onConfirmApply: (String) -> Unit,
    onCancelPreview: () -> Unit,
    onUploadCap: () -> Unit,
    onUploadBody: () -> Unit
) {
    val activeObstacle = appState.resolveActiveObstacle()
    val customObstacle = ObstacleSkin.Custom(appState.customPipeCapPath, appState.customPipeBodyPath)
    val allObstacles: List<ObstacleSkin> = ObstacleSkin.builtIns + customObstacle
    val previewSkin = previewObstacleId?.let { id -> allObstacles.find { it.id == id } }
    val shown = previewSkin ?: activeObstacle

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(1.5.dp, if (previewSkin != null) BatGold else GothamBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (previewSkin != null) "预览障碍拼接效果（需点击确认才正式应用）" else "当前已应用障碍：${activeObstacle.name}",
                color = if (previewSkin != null) BatGold else InkSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(width = 86.dp, height = 112.dp)
                        .background(GothamMidnight, RoundedCornerShape(8.dp))
                        .border(1.dp, GothamBorder, RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PipePairPreviewBox(obstacle = shown, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(shown.name, color = InkPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("上方使用反向端头连接柱身向上延伸；下方使用正向端头连接柱身向下延伸。", color = InkSecondary, fontSize = 12.sp)
                }
            }
            if (previewSkin != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val canApply = previewSkin !is ObstacleSkin.Custom ||
                    (previewSkin.capPath != null && previewSkin.bodyPath != null)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onCancelPreview,
                        modifier = Modifier.weight(1f).height(48.dp),
                        border = BorderStroke(1.dp, GothamBorder)
                    ) {
                        Text("取消预览", color = InkPrimary)
                    }
                    Button(
                        onClick = { onConfirmApply(previewSkin.id) },
                        enabled = canApply,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_obstacle_apply"),
                        colors = ButtonDefaults.buttonColors(containerColor = BatGold, contentColor = GothamMidnight)
                    ) {
                        Text(if (canApply) "确认应用" else "需同时上传端头与柱身", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    Text("内置 4 套障碍（点击预览）", color = InkSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    ObstacleSkin.builtIns.forEach { obs ->
        val isApplied = appState.selectedObstacleId == obs.id
        val isPrev = previewObstacleId == obs.id
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPreviewObstacle(obs.id) }
                .testTag("obstacle_card_${obs.id}"),
            colors = CardDefaults.cardColors(containerColor = GothamSurface),
            border = BorderStroke(if (isPrev || isApplied) 2.dp else 1.dp, if (isPrev) BatGold else if (isApplied) InkPrimary else GothamBorder),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(width = 52.dp, height = 66.dp).background(GothamMidnight, RoundedCornerShape(6.dp)).padding(3.dp)
                ) {
                    PipePairPreviewBox(obstacle = obs, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(obs.name, color = InkPrimary, fontWeight = FontWeight.Bold)
                    Text(if (isApplied) "使用中" else if (isPrev) "预览中" else "点击预览", color = if (isApplied || isPrev) BatGold else InkSecondary, fontSize = 12.sp)
                }
                if (isApplied) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "使用中", tint = BatGold)
                }
            }
        }
    }

    Text("自定义障碍槽位（端头与柱身分别上传保存）", color = BatGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPreviewObstacle(customObstacle.id) }
            .testTag("obstacle_card_custom_pipe"),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(
            if (previewObstacleId == customObstacle.id || appState.selectedObstacleId == customObstacle.id) 2.dp else 1.dp,
            if (previewObstacleId == customObstacle.id) BatGold else GothamBorder
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(width = 52.dp, height = 66.dp).background(GothamMidnight, RoundedCornerShape(6.dp)).padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                PipePairPreviewBox(obstacle = customObstacle, modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("自定义障碍", color = InkPrimary, fontWeight = FontWeight.Bold)
                val capStatus = if (appState.customPipeCapPath != null) "端头已上传" else "端头未上传"
                val bodyStatus = if (appState.customPipeBodyPath != null) "柱身已上传" else "柱身未上传"
                Text("$capStatus · $bodyStatus", color = InkSecondary, fontSize = 12.sp)
            }
        }
    }

    AssetSpecCard(
        slot = CustomAssetSlot.PIPE_CAP,
        onPickFile = onUploadCap,
        buttonText = if (appState.customPipeCapPath == null) "上传自定义障碍端头" else "替换自定义障碍端头",
        buttonTestTag = "upload_custom_pipe_cap_button"
    )

    AssetSpecCard(
        slot = CustomAssetSlot.PIPE_BODY,
        onPickFile = onUploadBody,
        buttonText = if (appState.customPipeBodyPath == null) "上传自定义障碍柱身" else "替换自定义障碍柱身",
        buttonTestTag = "upload_custom_pipe_body_button"
    )
}

@Composable
private fun BackgroundCategoryContent(
    appState: AppSettingsState,
    previewBackgroundId: String?,
    onPreviewBackground: (String) -> Unit,
    onConfirmApply: (String) -> Unit,
    onCancelPreview: () -> Unit,
    onRestoreDefaultBackground: () -> Unit,
    onUploadBg: () -> Unit
) {
    val context = LocalContext.current
    val activeBg = appState.resolveActiveBackground()
    val customBg = BackgroundSkin.Custom(appState.customBgPath)
    val allBgs: List<BackgroundSkin> = BackgroundSkin.builtIns + customBg
    val previewSkin = previewBackgroundId?.let { id -> allBgs.find { it.id == id } }
    val shown = previewSkin ?: activeBg

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(1.5.dp, if (previewSkin != null) BatGold else GothamBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (previewSkin != null) "预览背景（需点击确认才正式应用）" else "当前已应用背景：${activeBg.name}",
                color = if (previewSkin != null) BatGold else InkSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .border(1.dp, GothamBorder, RoundedCornerShape(8.dp))
            ) {
                PixelBackgroundBackdrop(
                    backgroundSkin = shown,
                    modifier = Modifier.fillMaxSize(),
                    scrimAlpha = 0f
                )
            }
            if (shown is BackgroundSkin.BuiltIn && shown.seamlessNote != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "素材说明：${shown.seamlessNote}（已保持原始素材未修改）",
                    color = InkSecondary,
                    fontSize = 11.sp
                )
            }
            if (previewSkin != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val canApply = previewSkin !is BackgroundSkin.Custom || previewSkin.filePath != null
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onCancelPreview,
                        modifier = Modifier.weight(1f).height(48.dp),
                        border = BorderStroke(1.dp, GothamBorder)
                    ) {
                        Text("取消预览", color = InkPrimary)
                    }
                    Button(
                        onClick = { onConfirmApply(previewSkin.id) },
                        enabled = canApply,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_bg_apply"),
                        colors = ButtonDefaults.buttonColors(containerColor = BatGold, contentColor = GothamMidnight)
                    ) {
                        Text(if (canApply) "确认应用" else "请先上传背景", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    OutlinedButton(
        onClick = onRestoreDefaultBackground,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("restore_default_bg_button"),
        border = BorderStroke(1.dp, BatGold)
    ) {
        Text("恢复默认背景（01号）", color = BatGold, fontWeight = FontWeight.Bold)
    }

    Text("内置 8 张背景（点击预览）", color = InkSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

    BackgroundSkin.builtIns.chunked(2).forEach { rowItems ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            rowItems.forEach { bg ->
                val bmp = remember(bg.resId) { BitmapLoader.loadDrawable(context, bg.resId) }
                val isApplied = appState.selectedBackgroundId == bg.id
                val isPrev = previewBackgroundId == bg.id
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onPreviewBackground(bg.id) }
                        .testTag("bg_card_${bg.id}"),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface),
                    border = BorderStroke(if (isPrev || isApplied) 2.dp else 1.dp, if (isPrev) BatGold else if (isApplied) InkPrimary else GothamBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .background(GothamMidnight, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSquareBitmap(bitmap = bmp, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(bg.name, color = InkPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        Text(
                            text = if (isApplied) "使用中" else if (isPrev) "预览中" else "点击预览",
                            color = if (isApplied || isPrev) BatGold else InkSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    Text("自定义背景槽位 (PNG)", color = BatGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPreviewBackground(customBg.id) }
            .testTag("bg_card_custom_bg"),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(
            if (previewBackgroundId == customBg.id || appState.selectedBackgroundId == customBg.id) 2.dp else 1.dp,
            if (previewBackgroundId == customBg.id) BatGold else GothamBorder
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val customBmp = remember(appState.customBgPath) { BitmapLoader.loadPngFile(appState.customBgPath) }
            Box(
                modifier = Modifier.size(64.dp).background(GothamMidnight, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (customBmp != null) {
                    PixelSquareBitmap(bitmap = customBmp, modifier = Modifier.fillMaxSize())
                } else {
                    Text("未上传", color = InkSecondary, fontSize = 11.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("自定义背景", color = InkPrimary, fontWeight = FontWeight.Bold)
                Text(
                    text = if (appState.selectedBackgroundId == customBg.id) "使用中" else if (appState.customBgPath != null) "已上传（点击预览）" else "尚未上传自定义背景",
                    color = InkSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }

    AssetSpecCard(
        slot = CustomAssetSlot.BACKGROUND_PNG,
        onPickFile = onUploadBg,
        buttonText = if (appState.customBgPath == null) "上传自定义背景 PNG" else "替换自定义背景 PNG",
        buttonTestTag = "upload_custom_bg_button"
    )
}
