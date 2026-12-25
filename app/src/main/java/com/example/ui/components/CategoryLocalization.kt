package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.model.AppType

@Composable
fun localizedCategoryName(catName: String): String = when (catName) {
    "All" -> stringResource(R.string.category_all)
    "Favorites" -> stringResource(R.string.category_favorites)
    "Games" -> stringResource(R.string.category_games)
    "Media" -> stringResource(R.string.category_media)
    "Tools" -> stringResource(R.string.category_tools)
    "TV Apps" -> stringResource(R.string.category_tv_apps)
    "Sideloaded" -> stringResource(R.string.category_sideloaded)
    "Streaming" -> stringResource(R.string.category_streaming)
    "Work" -> stringResource(R.string.category_work)
    "System" -> stringResource(R.string.category_system)
    else -> catName
}

@Composable
fun localizedAppTypeName(appType: AppType): String = when (appType) {
    AppType.LEANBACK -> stringResource(R.string.app_type_tv)
    AppType.SIDELOADED -> stringResource(R.string.app_type_sideloaded)
    AppType.SYSTEM -> stringResource(R.string.app_type_system)
    AppType.WEB_SHORTCUT -> stringResource(R.string.app_type_web)
}
