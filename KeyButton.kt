package com.pintarkey.ime.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun KeyButton(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFFFFFFFF),
    pressedColor: Color = Color(0xFFDDE3EA),
    contentColor: Color = Color(0xFF1F1F1F),
    isSpecial: Boolean = false,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(48.dp)
            .padding(horizontal = 2.5.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (pressed) pressedColor else containerColor)
            .pointerInput(label, onClick, onLongPress) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() },
                    onLongPress = if (onLongPress != null) {
                        { onLongPress() }
                    } else null
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = if (isSpecial) 14.sp else 20.sp,
            fontWeight = if (isSpecial) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
fun RepeatableKeyButton(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFFD2DAE3),
    pressedColor: Color = Color(0xFFB5C2D1),
    contentColor: Color = Color(0xFF1F1F1F),
    onTick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .height(48.dp)
            .padding(horizontal = 2.5.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (pressed) pressedColor else containerColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onTick()
                        val job = scope.launch {
                            delay(380L)
                            while (isActive) {
                                onTick()
                                delay(55L)
                            }
                        }
                        tryAwaitRelease()
                        job.cancel()
                        pressed = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SpaceBarButton(
    languageLabel: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFFFFFFFF),
    pressedColor: Color = Color(0xFFDDE3EA),
    contentColor: Color = Color(0xFF5F6368),
    onTap: () -> Unit,
    onMoveCursor: (Int) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .height(48.dp)
            .padding(horizontal = 2.5.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (pressed) pressedColor else containerColor)
            .pointerInput(onTap) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onTap() }
                )
            }
            .pointerInput(onMoveCursor) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onDragEnd = { dragAccumulated = 0f },
                    onDragCancel = { dragAccumulated = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                        val threshold = 24f
                        if (kotlin.math.abs(dragAccumulated) >= threshold) {
                            val steps = (dragAccumulated / threshold).toInt()
                            onMoveCursor(steps)
                            dragAccumulated -= steps * threshold
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = languageLabel,
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
