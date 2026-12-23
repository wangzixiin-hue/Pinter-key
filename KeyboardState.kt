package com.pintarkey.ime.ime

import com.pintarkey.ime.core.EnterActionType
import com.pintarkey.ime.core.InputFieldContext

enum class ShiftState {
    OFF,
    ON,
    CAPS_LOCK
}

enum class KeyboardMode {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2
}

enum class KeyboardLanguage(val code: String, val label: String) {
    INDONESIAN("id", "Indonesia"),
    ENGLISH("en", "English")
}

data class KeyboardUiState(
    val shiftState: ShiftState = ShiftState.OFF,
    val mode: KeyboardMode = KeyboardMode.ALPHA,
    val language: KeyboardLanguage = KeyboardLanguage.INDONESIAN,
    val inputContext: InputFieldContext = InputFieldContext(),
    val activeAlternates: List<String> = emptyList(),
    val alternateAnchorLabel: String? = null
) {
    val isUpperCase: Boolean
        get() = shiftState == ShiftState.ON || shiftState == ShiftState.CAPS_LOCK

    val enterAction: EnterActionType
        get() = inputContext.enterAction
}
