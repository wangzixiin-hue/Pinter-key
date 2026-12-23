package com.pintarkey.ime.core

import android.text.InputType
import android.view.inputmethod.EditorInfo

enum class EnterActionType {
    ENTER,
    GO,
    SEARCH,
    SEND,
    NEXT,
    DONE
}

data class InputFieldContext(
    val enterAction: EnterActionType = EnterActionType.ENTER,
    val isPasswordField: Boolean = false,
    val isOtpField: Boolean = false,
    val isIncognitoRequested: Boolean = false,
    val isNumberOnly: Boolean = false
) {
    val isSensitiveField: Boolean
        get() = isPasswordField || isOtpField || isIncognitoRequested
}

object EditorInfoHelper {

    fun parse(info: EditorInfo?): InputFieldContext {
        if (info == null) return InputFieldContext()

        val inputType = info.inputType
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        val isPassword = (inputClass == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            )) || (inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)

        val hintText = listOfNotNull(
            info.hintText?.toString(),
            info.label?.toString(),
            info.fieldName
        ).joinToString(" ").lowercase()

        val isOtp = hintText.contains("otp") ||
            hintText.contains("kode verifikasi") ||
            hintText.contains("verification code") ||
            hintText.contains("one-time") ||
            hintText.contains("pin")

        val isIncognito = (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0

        val isNumberOnly = inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE

        val isMultiline = (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val action = info.imeOptions and EditorInfo.IME_MASK_ACTION
        val enterAction = if (isMultiline && (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            EnterActionType.ENTER
        } else {
            when (action) {
                EditorInfo.IME_ACTION_GO -> EnterActionType.GO
                EditorInfo.IME_ACTION_SEARCH -> EnterActionType.SEARCH
                EditorInfo.IME_ACTION_SEND -> EnterActionType.SEND
                EditorInfo.IME_ACTION_NEXT -> EnterActionType.NEXT
                EditorInfo.IME_ACTION_DONE -> EnterActionType.DONE
                else -> EnterActionType.ENTER
            }
        }

        return InputFieldContext(
            enterAction = enterAction,
            isPasswordField = isPassword,
            isOtpField = isOtp,
            isIncognitoRequested = isIncognito,
            isNumberOnly = isNumberOnly
        )
    }
}
