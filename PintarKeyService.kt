package com.pintarkey.ime.ime

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.pintarkey.ime.core.EditorInfoHelper
import com.pintarkey.ime.core.EnterActionType
import com.pintarkey.ime.core.FeedbackManager
import com.pintarkey.ime.ime.ui.KeyboardScreen

class PintarKeyService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private lateinit var feedbackManager: FeedbackManager
    private var uiState by mutableStateOf(KeyboardUiState())
    private var lastShiftTapTimeMs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        feedbackManager = FeedbackManager(this)
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PintarKeyService)
            setViewTreeViewModelStoreOwner(this@PintarKeyService)
            setViewTreeSavedStateRegistryOwner(this@PintarKeyService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                KeyboardScreen(
                    state = uiState,
                    onChar = ::commitChar,
                    onShiftTap = ::toggleShift,
                    onBackspace = ::handleBackspace,
                    onSpace = ::commitSpace,
                    onEnter = ::handleEnter,
                    onToggleSymbols = ::toggleSymbols,
                    onToggleSymbolPage = ::toggleSymbolPage,
                    onToggleLanguage = ::toggleLanguage,
                    onMoveCursor = ::moveCursorBy,
                    onShowAlternates = { label, alts ->
                        uiState = uiState.copy(
                            alternateAnchorLabel = label,
                            activeAlternates = alts
                        )
                    },
                    onDismissAlternates = {
                        uiState = uiState.copy(
                            alternateAnchorLabel = null,
                            activeAlternates = emptyList()
                        )
                    }
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        val parsedContext = EditorInfoHelper.parse(info)
        val initialMode = if (parsedContext.isNumberOnly) KeyboardMode.SYMBOLS_1 else KeyboardMode.ALPHA
        uiState = uiState.copy(
            inputContext = parsedContext,
            mode = initialMode,
            activeAlternates = emptyList(),
            alternateAnchorLabel = null
        )
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    override fun onWindowShown() {
        super.onWindowShown()
        if (lifecycleRegistry.currentState != Lifecycle.State.RESUMED) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }
    }

    override fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
        super.onDestroy()
    }

    private fun commitChar(text: String) {
        val ic = currentInputConnection ?: return
        feedbackManager.performKeyFeedback(isSpecialKey = false)
        val output = if (uiState.mode == KeyboardMode.ALPHA && uiState.isUpperCase && text.length == 1) {
            text.uppercase()
        } else {
            text
        }
        ic.commitText(output, 1)

        if (uiState.shiftState == ShiftState.ON) {
            uiState = uiState.copy(shiftState = ShiftState.OFF)
        }
        if (uiState.activeAlternates.isNotEmpty()) {
            uiState = uiState.copy(activeAlternates = emptyList(), alternateAnchorLabel = null)
        }
    }

    private fun commitSpace() {
        val ic = currentInputConnection ?: return
        feedbackManager.performKeyFeedback(isSpecialKey = false)
        ic.commitText(" ", 1)
    }

    private fun toggleShift() {
        feedbackManager.performKeyFeedback(isSpecialKey = true)
        val now = System.currentTimeMillis()
        val isDoubleTap = (now - lastShiftTapTimeMs) < 350L
        lastShiftTapTimeMs = now

        val next = when (uiState.shiftState) {
            ShiftState.OFF -> ShiftState.ON
            ShiftState.ON -> if (isDoubleTap) ShiftState.CAPS_LOCK else ShiftState.OFF
            ShiftState.CAPS_LOCK -> ShiftState.OFF
        }
        uiState = uiState.copy(shiftState = next)
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        feedbackManager.performKeyFeedback(isSpecialKey = true)
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        feedbackManager.performKeyFeedback(isSpecialKey = true)
        val action = uiState.enterAction
        val performed = when (action) {
            EnterActionType.GO -> ic.performEditorAction(EditorInfo.IME_ACTION_GO)
            EnterActionType.SEARCH -> ic.performEditorAction(EditorInfo.IME_ACTION_SEARCH)
            EnterActionType.SEND -> ic.performEditorAction(EditorInfo.IME_ACTION_SEND)
            EnterActionType.NEXT -> ic.performEditorAction(EditorInfo.IME_ACTION_NEXT)
            EnterActionType.DONE -> ic.performEditorAction(EditorInfo.IME_ACTION_DONE)
            EnterActionType.ENTER -> false
        }
        if (!performed) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun toggleSymbols() {
        feedbackManager.performKeyFeedback(isSpecialKey = true)
        val next = if (uiState.mode == KeyboardMode.ALPHA) {
            KeyboardMode.SYMBOLS_1
        } else {
            KeyboardMode.ALPHA
        }
        uiState = uiState.copy(
            mode = next,
            activeAlternates = emptyList(),
            alternateAnchorLabel = null
        )
    }

    private fun toggleSymbolPage() {
        feedbackManager.performKeyFeedback(isSpecialKey = true)
        val next = if (uiState.mode == KeyboardMode.SYMBOLS_1) {
            KeyboardMode.SYMBOLS_2
        } else {
            KeyboardMode.SYMBOLS_1
        }
        uiState = uiState.copy(mode = next)
    }

    private fun toggleLanguage() {
        feedbackManager.performKeyFeedback(isSpecialKey = true)
        val next = if (uiState.language == KeyboardLanguage.INDONESIAN) {
            KeyboardLanguage.ENGLISH
        } else {
            KeyboardLanguage.INDONESIAN
        }
        uiState = uiState.copy(language = next)
    }

    private fun moveCursorBy(steps: Int) {
        val ic = currentInputConnection ?: return
        val keyCode = if (steps < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        repeat(kotlin.math.abs(steps)) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }
}
