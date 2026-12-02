package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.utils.DataContainer

@Composable
fun ModalBottomSheetItems(list: List<DataContainer>, name: String, icon: Int) {
    Column {
        ListItem(
            leadingContent = {
                Icon(
                    painterResource(icon),
                    contentDescription = null
                )
            },
            headlineContent = {
                Text(text = name, modifier = Modifier.basicMarquee(), maxLines = 1)
            }
        )
        HorizontalDivider()
        list.forEach { (text, icon, onClick) ->
            ListItem(
                modifier = Modifier.clickable { onClick() },
                leadingContent = {
                    Icon(painterResource(icon), contentDescription = null)
                },
                headlineContent = {
                    Text(text = stringResource(text))
                }
            )
        }
    }
}