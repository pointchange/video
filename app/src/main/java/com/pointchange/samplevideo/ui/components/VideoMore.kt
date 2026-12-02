package com.pointchange.samplevideo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.ui.components.resusable.IconTextRow
import com.pointchange.samplevideo.utils.DataContainer

@Composable
fun VideoMore( list: List<DataContainer>): Unit {
    LazyColumn {
        items(items = list) { (text, icon, onClick) ->
            IconTextRow(
                leadingContent = {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null
                    )
                },
                headlineContent = { Text(text = stringResource(text)) },
                onClick = onClick
            )
        }
    }
}