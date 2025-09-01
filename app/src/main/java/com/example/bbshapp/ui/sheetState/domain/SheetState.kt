package com.example.bbshapp.ui.sheetState.domain

data class SheetState(
    val sheet: SheetType = SheetType.None,
)

sealed class SheetType {
    object None : SheetType()
    object Auth : SheetType()
    object Bucket : SheetType()
    object Orders : SheetType()
    object Messages : SheetType()
    object UserEdit : SheetType()
    object MenuCarousel : SheetType()
}

