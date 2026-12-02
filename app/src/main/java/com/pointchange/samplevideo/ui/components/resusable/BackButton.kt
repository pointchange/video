package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.ui.nav.Navigation3Manager

@Composable
fun BackButton( onBack: () -> Unit = { Navigation3Manager.pop() }) {
    IconButton(onClick = onBack) {
        Icon(
            painter = painterResource(R.drawable.round_arrow_back_ios_24),
            contentDescription = stringResource(R.string.back),
        )
    }
}