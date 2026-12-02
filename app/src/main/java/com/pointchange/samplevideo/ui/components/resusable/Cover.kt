package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.pointchange.samplevideo.R

enum class CoverType {
    FAVOR,
    VIDEO,
    AUDIO,
}

@Composable
fun Cover(path: String?, coverType: CoverType = CoverType.VIDEO) {
    val painter = painterResource(
        when (coverType) {
            CoverType.FAVOR -> {
                R.drawable.round_favorite_24
            }

            CoverType.VIDEO -> {
                R.drawable.baseline_movie_24
            }

            CoverType.AUDIO -> {
                R.drawable.round_audiotrack_24
            }
        }
    )
    if (path == null) {
        Image(
            painter = painter,
            modifier = Modifier.fillMaxSize(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.tint(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.8f
                )
            )
        )
    } else {
        AsyncImage(
            model = path,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            error = painter,
            placeholder = painter,
            modifier = Modifier.fillMaxSize()
        )
    }
}