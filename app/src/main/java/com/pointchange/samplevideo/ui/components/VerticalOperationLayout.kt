package com.pointchange.samplevideo.ui.components

import androidx.compose.runtime.Composable
import com.pointchange.samplevideo.ui.components.resusable.PlayerBottomSheet
import com.pointchange.samplevideo.ui.view.SecondSheetState
import com.pointchange.samplevideo.ui.view.SheetState

@Composable
fun VerticalOperationLayout(
    sheetState: SheetState,
    onCloseSheetState: () -> Unit,
    sheetContent: @Composable () -> Unit,
    secondSheetState: SecondSheetState,
    onCloseSecondSheetState: () -> Unit,
    secondSheetContent: @Composable () -> Unit
) {
    if (sheetState != SheetState.NULL) {
        PlayerBottomSheet(
            onDismissRequest = onCloseSheetState
        ) {
            sheetContent()
        }
    }
    if (secondSheetState != SecondSheetState.NULL) {
        PlayerBottomSheet(
            onDismissRequest = onCloseSecondSheetState
        ) {
            secondSheetContent()
        }
    }
}