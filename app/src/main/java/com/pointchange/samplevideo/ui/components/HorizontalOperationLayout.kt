package com.pointchange.samplevideo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.pointchange.samplevideo.ui.components.resusable.DrawerPosition
import com.pointchange.samplevideo.ui.components.resusable.ModelDrawerSheet
import com.pointchange.samplevideo.ui.view.SecondSheetState
import com.pointchange.samplevideo.ui.view.SheetState

@Composable
fun HorizontalOperationLayout(
    sheetState: SheetState,
    onCloseSheetState: () -> Unit,
    sheetContent: @Composable () -> Unit,
    secondSheetState: SecondSheetState,
    sheetSecondContent: @Composable () -> Unit,
    onCloseSecondSheetState: () -> Unit

) {

    ModelDrawerSheet(
        isOpen = sheetState != SheetState.NULL,
        onDismissRequest = onCloseSheetState,
        position = DrawerPosition.Start,
        drawerWidth = if (SheetState.PLAYLIST == sheetState) 360.dp else 280.dp
    ) {
        sheetContent()
    }

    ModelDrawerSheet(
        isOpen = secondSheetState != SecondSheetState.NULL,
        onDismissRequest = onCloseSecondSheetState,
        position = DrawerPosition.End,
        drawerWidth = 280.dp
    ) {
        sheetSecondContent()
    }

}