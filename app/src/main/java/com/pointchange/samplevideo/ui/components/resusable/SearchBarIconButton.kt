package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.utils.DataContainer

@Composable
fun SearchBarIconButton(dataContainer: DataContainer, tint: Color? = null,show: Boolean=true) {
    if(show){
        IconButton(onClick = { dataContainer.handle() }) {
            Icon(
                painter = painterResource(dataContainer.icon),
                contentDescription = stringResource(dataContainer.text),
                tint = tint ?: LocalContentColor.current
            )
        }
    }

}