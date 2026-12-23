package com.pintarkey.ime.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pintarkey.ime.core.EnterActionType
import com.pintarkey.ime.core.KeyType
import com.pintarkey.ime.core.KeyboardLayoutData
import com.pintarkey.ime.ime.KeyboardMode
import com.pintarkey.ime.ime.KeyboardUiState
import com.pintarkey.ime.ime.ShiftState

@Composable
fun KeyboardScreen(
    state: KeyboardUiState,
    onChar: (String) -> Unit,
    onShiftTap: () -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleSymbolPage: () -> Unit,
    onToggleLanguage: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onShowAlternates: (String, List<String>) -> Unit,
    onDismissAlternates: () -> Unit
) {
    val backgroundColor = Color(0xFFEDF1F5)
    val specialKeyColor = Color(0xFFD2DAE3)
    val accentColor = Color(0xFF1A73E8)

    val rows = when (state.mode) {
        KeyboardMode.ALPHA -> KeyboardLayoutData.qwertyRows
        KeyboardMode.SYMBOLS_1 -> KeyboardLayoutData.symbolPage1Rows
        KeyboardMode.SYMBOLS_2 -> KeyboardLayoutData.symbolPage2Rows
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        if (state.inputContext.isSensitiveField) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mode Privasi Aktif: AI, clipboard, dan pembelajaran kata dinonaktifkan",
                    color = Color(0xFF475569),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (state.activeAlternates.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFFFFF))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.activeAlternates.forEach { alt ->
                    Text(
                        text = alt,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1F1F1F),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE8EEF5))
                            .clickable { onChar(alt) }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "✕",
                    fontSize = 14.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier
                        .clickable { onDismissAlternates() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        rows.forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.mode == KeyboardMode.ALPHA && rowIndex == 1) {
                    Spacer(modifier = Modifier.width(16.dp))
                }

                row.forEach { key ->
                    val displayLabel = when (key.type) {
                        KeyType.CHAR -> if (state.mode == KeyboardMode.ALPHA && state.isUpperCase) {
                            key.label.uppercase()
                        } else {
                            key.label
                        }
                        KeyType.SHIFT -> when (state.shiftState) {
                            ShiftState.OFF -> "⇧"
                            ShiftState.ON -> "⬆"
                            ShiftState.CAPS_LOCK -> "⇪"
                        }
                        KeyType.LANGUAGE -> state.language.code.uppercase()
                        KeyType.ENTER -> when (state.enterAction) {
                            EnterActionType.GO -> "Buka"
                            EnterActionType.SEARCH -> "Cari"
                            EnterActionType.SEND -> "Kirim"
                            EnterActionType.NEXT -> "Lanjut"
                            EnterActionType.DONE -> "Selesai"
                            EnterActionType.ENTER -> "↵"
                        }
                        else -> key.label
                    }

                    when (key.type) {
                        KeyType.BACKSPACE -> RepeatableKeyButton(
                            label = displayLabel,
                            modifier = Modifier.weight(key.weight),
                            containerColor = specialKeyColor,
                            onTick = onBackspace
                        )

                        KeyType.SPACE -> SpaceBarButton(
                            languageLabel = state.language.label,
                            modifier = Modifier.weight(key.weight),
                            onTap = onSpace,
                            onMoveCursor = onMoveCursor
                        )

                        KeyType.SHIFT -> KeyButton(
                            label = displayLabel,
                            modifier = Modifier.weight(key.weight),
                            containerColor = if (state.shiftState != ShiftState.OFF) accentColor else specialKeyColor,
                            contentColor = if (state.shiftState != ShiftState.OFF) Color.White else Color(0xFF1F1F1F),
                            isSpecial = true,
                            onClick = onShiftTap
                        )

                        KeyType.ENTER -> KeyButton(
                            label = displayLabel,
                            modifier = Modifier.weight(key.weight),
                            containerColor = accentColor,
                            pressedColor = Color(0xFF1558B0),
                            contentColor = Color.White,
                            isSpecial = true,
                            onClick = onEnter
                        )

                        KeyType.SYMBOLS_TOGGLE -> KeyButton(
                            label = displayLabel,
                            modifier = Modifier.weight(key.weight),
                            containerColor = specialKeyColor,
                            isSpecial = true,
                            onClick = onToggleSymbols
                        )

                        KeyType.SYMBOLS_PAGE_TOGGLE -> KeyButton(
                            label = displayLabel,
                            modifier = Modifier.weight(key.weight),
                            containerColor = specialKeyColor,
                            isSpecial = true,
                            onClick = onToggleSymbolPage
                        )

                        KeyType.LANGUAGE -> KeyButton(
                            label = displayLabel,
                            modifier = Modifier.weight(key.weight),
                            containerColor = specialKeyColor,
                            isSpecial = true,
                            onClick = onToggleLanguage
                        )

                        KeyType.CHAR -> KeyButton(
                            label = displayLabel,
                            modifier = Modifier.weight(key.weight),
                            onClick = { onChar(key.output) },
                            onLongPress = if (key.alternates.isNotEmpty()) {
                                { onShowAlternates(key.label, key.alternates) }
                            } else null
                        )
                    }
                }

                if (state.mode == KeyboardMode.ALPHA && rowIndex == 1) {
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }
        }
    }
}
