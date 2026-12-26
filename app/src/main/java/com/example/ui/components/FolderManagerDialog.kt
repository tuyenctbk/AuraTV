package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.data.model.AppItem
import com.example.data.model.AppType
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant

private val BUILT_IN_FOLDERS = setOf("All", "Favorites", "TV Apps", "Sideloaded", "System", "Games", "Media", "Tools", "Streaming")

@Composable
fun FolderManagerDialog(
    allApps: List<AppItem>,
    existingCategories: List<String>,
    categoriesOrder: List<String> = emptyList(),
    accentColor: Color = TvFocusGlow,
    onMoveAppToCategory: (AppItem, String) -> Unit,
    onCreateFolder: ((String) -> Unit)? = null,
    onRenameFolder: ((String, String) -> Unit)? = null,
    onDeleteFolder: ((String) -> Unit)? = null,
    onReorderFolders: ((List<String>) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var newFolderName by remember { mutableStateOf("") }
    var showCreateInput by remember { mutableStateOf(false) }
    var renamingFolder by remember { mutableStateOf<String?>(null) }
    var renameText by remember { mutableStateOf("") }

    val folders = remember(existingCategories, allApps, categoriesOrder) {
        val ordered = categoriesOrder.filter { it != "All" && it != "Favorites" && it.isNotBlank() }
        val extras = (existingCategories + allApps.map { it.category })
            .distinct()
            .filter { it != "All" && it != "Favorites" && it.isNotBlank() && !ordered.contains(it) }
        ordered + extras
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .width(640.dp)
                .fillMaxHeight(0.85f)
                .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("folder_manager_dialog")
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.folder_manager),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (selectedFolder == null) {
                                stringResource(R.string.folder_manager_desc)
                            } else {
                                stringResource(R.string.folder_title_label, localizedCategoryName(selectedFolder ?: ""))
                            },
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }

                    var isCloseFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isCloseFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                            .onFocusChanged { isCloseFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                if (selectedFolder != null) {
                                    selectedFolder = null
                                } else {
                                    onDismiss()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = if (isCloseFocused) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedFolder == null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.user_defined_folders),
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        var isCreateFocused by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCreateFocused) accentColor else accentColor.copy(alpha = 0.2f))
                                .border(
                                    1.dp,
                                    if (isCreateFocused) accentColor else accentColor.copy(alpha = 0.45f),
                                    RoundedCornerShape(12.dp)
                                )
                                .onFocusChanged { isCreateFocused = it.isFocused }
                                .focusable()
                                .clickable { showCreateInput = !showCreateInput }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("folder_create_toggle"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.new_folder),
                                tint = if (isCreateFocused) Color.Black else accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.new_folder),
                                color = if (isCreateFocused) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (showCreateInput) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, accentColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicTextField(
                                value = newFolderName,
                                onValueChange = { newFolderName = it },
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                cursorBrush = SolidColor(accentColor),
                                modifier = Modifier.weight(1f),
                                decorationBox = { innerTextField ->
                                    if (newFolderName.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.enter_folder_name),
                                            color = Color.White.copy(alpha = 0.35f),
                                            fontSize = 13.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            )

                            var isConfirmFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isConfirmFocused) Color.White else accentColor)
                                    .onFocusChanged { isConfirmFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        val trimmed = newFolderName.replace(",", " ").trim()
                                        if (trimmed.isNotEmpty() && !trimmed.equals("All", ignoreCase = true)) {
                                            onCreateFolder?.invoke(trimmed)
                                            selectedFolder = trimmed
                                            newFolderName = ""
                                            showCreateInput = false
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.create),
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(folders, key = { _, name -> name }) { index, folderName ->
                            val appCount = allApps.count { it.category == folderName }
                            val isCustomFolder = folderName !in BUILT_IN_FOLDERS
                            val isRenamingThis = renamingFolder == folderName

                            if (isRenamingThis) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(TvSurfaceVariant.copy(alpha = 0.7f))
                                        .border(1.dp, accentColor, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BasicTextField(
                                        value = renameText,
                                        onValueChange = { renameText = it },
                                        singleLine = true,
                                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                        cursorBrush = SolidColor(accentColor),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    FolderActionButton(
                                        icon = Icons.Default.Check,
                                        contentDescription = stringResource(R.string.save),
                                        accentColor = accentColor,
                                        onClick = {
                                            val trimmed = renameText.replace(",", " ").trim()
                                            if (trimmed.isNotEmpty() && !trimmed.equals("All", ignoreCase = true) && trimmed != folderName) {
                                                onRenameFolder?.invoke(folderName, trimmed)
                                            }
                                            renamingFolder = null
                                        }
                                    )
                                    FolderActionButton(
                                        icon = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.cancel),
                                        accentColor = accentColor,
                                        onClick = { renamingFolder = null }
                                    )
                                }
                            } else {
                                var isFolderFocused by remember { mutableStateOf(false) }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isFolderFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.4f))
                                        .border(
                                            1.dp,
                                            if (isFolderFocused) accentColor else Color.Transparent,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .onFocusChanged { isFolderFocused = it.isFocused }
                                            .focusable()
                                            .clickable { selectedFolder = folderName }
                                            .padding(vertical = 4.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FolderOpen,
                                            contentDescription = folderName,
                                            tint = if (isFolderFocused) Color.Black else accentColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = localizedCategoryName(folderName),
                                                color = if (isFolderFocused) Color.Black else Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = stringResource(R.string.apps_count_inside, appCount),
                                                color = if (isFolderFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.55f),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    if (onReorderFolders != null) {
                                        if (index > 0) {
                                            FolderActionButton(
                                                icon = Icons.Default.ArrowUpward,
                                                contentDescription = stringResource(R.string.move_folder_up),
                                                accentColor = accentColor,
                                                onClick = {
                                                    val mutable = folders.toMutableList()
                                                    val item = mutable.removeAt(index)
                                                    mutable.add(index - 1, item)
                                                    onReorderFolders(mutable)
                                                }
                                            )
                                        }
                                        if (index < folders.lastIndex) {
                                            FolderActionButton(
                                                icon = Icons.Default.ArrowDownward,
                                                contentDescription = stringResource(R.string.move_folder_down),
                                                accentColor = accentColor,
                                                onClick = {
                                                    val mutable = folders.toMutableList()
                                                    val item = mutable.removeAt(index)
                                                    mutable.add(index + 1, item)
                                                    onReorderFolders(mutable)
                                                }
                                            )
                                        }
                                    }

                                    if (isCustomFolder && onRenameFolder != null) {
                                        FolderActionButton(
                                            icon = Icons.Default.Edit,
                                            contentDescription = stringResource(R.string.rename_folder),
                                            accentColor = accentColor,
                                            onClick = {
                                                renameText = folderName
                                                renamingFolder = folderName
                                            }
                                        )
                                    }

                                    if (isCustomFolder && onDeleteFolder != null) {
                                        FolderActionButton(
                                            icon = Icons.Default.Delete,
                                            contentDescription = stringResource(R.string.delete_folder),
                                            accentColor = accentColor,
                                            isDestructive = true,
                                            onClick = { onDeleteFolder(folderName) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val currentTargetFolder = selectedFolder ?: ""
                    Text(
                        text = stringResource(R.string.toggle_apps_folder_desc, localizedCategoryName(currentTargetFolder)),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(allApps, key = { it.packageName }) { app ->
                            val isInFolder = app.category == currentTargetFolder
                            var isAppFocused by remember { mutableStateOf(false) }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isAppFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.35f))
                                    .border(
                                        1.dp,
                                        if (isAppFocused) accentColor else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .onFocusChanged { isAppFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        val newCat = if (isInFolder) {
                                            when (app.appType) {
                                                AppType.LEANBACK -> "TV Apps"
                                                AppType.SIDELOADED -> "Sideloaded"
                                                AppType.SYSTEM -> "System"
                                                AppType.WEB_SHORTCUT -> "Streaming"
                                            }
                                        } else {
                                            currentTargetFolder
                                        }
                                        onMoveAppToCategory(app, newCat)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val appBitmap = remember(app.iconDrawable) {
                                    try {
                                        app.iconDrawable?.toBitmap(64, 64)?.asImageBitmap()
                                    } catch (e: Exception) {
                                        null
                                    }
                                }

                                if (appBitmap != null) {
                                    Image(
                                        bitmap = appBitmap,
                                        contentDescription = app.label,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(TvSurfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Apps,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        color = if (isAppFocused) Color.Black else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = stringResource(R.string.current_folder_label, localizedCategoryName(app.category)),
                                        color = if (isAppFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.55f),
                                        fontSize = 11.sp
                                    )
                                }

                                if (isInFolder) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = stringResource(R.string.in_folder),
                                        tint = if (isAppFocused) Color.Black else Color(0xFF10B981),
                                        modifier = Modifier.size(20.dp)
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
private fun FolderActionButton(
    icon: ImageVector,
    contentDescription: String,
    accentColor: Color,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isFocused && isDestructive -> Color(0xFFEF4444)
                    isFocused -> accentColor
                    isDestructive -> Color(0xFFEF4444).copy(alpha = 0.14f)
                    else -> Color.White.copy(alpha = 0.08f)
                }
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = when {
                isFocused -> Color.Black
                isDestructive -> Color(0xFFF87171)
                else -> Color.White.copy(alpha = 0.85f)
            },
            modifier = Modifier.size(16.dp)
        )
    }
}
