package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R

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
    "System" -> stringResource(R.string.category_system)
    else -> catName
}
