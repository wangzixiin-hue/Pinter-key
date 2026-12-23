package com.pintarkey.ime.core

data class KeySpec(
    val label: String,
    val output: String = label,
    val alternates: List<String> = emptyList(),
    val weight: Float = 1f,
    val type: KeyType = KeyType.CHAR
)

enum class KeyType {
    CHAR,
    SHIFT,
    BACKSPACE,
    SYMBOLS_TOGGLE,
    SYMBOLS_PAGE_TOGGLE,
    SPACE,
    ENTER,
    LANGUAGE
}

object KeyboardLayoutData {

    val qwertyRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("q", alternates = listOf("1")),
            KeySpec("w", alternates = listOf("2")),
            KeySpec("e", alternates = listOf("3", "é", "è", "ê", "ë")),
            KeySpec("r", alternates = listOf("4")),
            KeySpec("t", alternates = listOf("5")),
            KeySpec("y", alternates = listOf("6")),
            KeySpec("u", alternates = listOf("7", "ú", "ù", "û", "ü")),
            KeySpec("i", alternates = listOf("8", "í", "ì", "î", "ï")),
            KeySpec("o", alternates = listOf("9", "ó", "ò", "ô", "ö")),
            KeySpec("p", alternates = listOf("0"))
        ),
        listOf(
            KeySpec("a", alternates = listOf("@", "á", "à", "â", "ä")),
            KeySpec("s", alternates = listOf("#", "ß")),
            KeySpec("d", alternates = listOf("$")),
            KeySpec("f", alternates = listOf("_")),
            KeySpec("g", alternates = listOf("&")),
            KeySpec("h", alternates = listOf("-")),
            KeySpec("j", alternates = listOf("+")),
            KeySpec("k", alternates = listOf("(")),
            KeySpec("l", alternates = listOf(")"))
        ),
        listOf(
            KeySpec(label = "⇧", weight = 1.5f, type = KeyType.SHIFT),
            KeySpec("z", alternates = listOf("*")),
            KeySpec("x", alternates = listOf("\"")),
            KeySpec("c", alternates = listOf("'", "ç")),
            KeySpec("v", alternates = listOf(":")),
            KeySpec("b", alternates = listOf(";")),
            KeySpec("n", alternates = listOf("!", "ñ")),
            KeySpec("m", alternates = listOf("?")),
            KeySpec(label = "⌫", weight = 1.5f, type = KeyType.BACKSPACE)
        ),
        listOf(
            KeySpec(label = "?123", weight = 1.5f, type = KeyType.SYMBOLS_TOGGLE),
            KeySpec(label = ",", alternates = listOf(";", ":"), weight = 1f),
            KeySpec(label = "ID", weight = 1f, type = KeyType.LANGUAGE),
            KeySpec(label = " ", output = " ", weight = 4f, type = KeyType.SPACE),
            KeySpec(label = ".", alternates = listOf(",", "?", "!", "'", "-", "/"), weight = 1f),
            KeySpec(label = "↵", weight = 1.5f, type = KeyType.ENTER)
        )
    )

    val symbolPage1Rows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("1"), KeySpec("2"), KeySpec("3"), KeySpec("4"), KeySpec("5"),
            KeySpec("6"), KeySpec("7"), KeySpec("8"), KeySpec("9"), KeySpec("0")
        ),
        listOf(
            KeySpec("@"), KeySpec("#"), KeySpec("Rp", output = "Rp"), KeySpec("_"), KeySpec("&"),
            KeySpec("-"), KeySpec("+"), KeySpec("("), KeySpec(")"), KeySpec("/")
        ),
        listOf(
            KeySpec(label = "=\\<", weight = 1.5f, type = KeyType.SYMBOLS_PAGE_TOGGLE),
            KeySpec("*"), KeySpec("\""), KeySpec("'"), KeySpec(":"),
            KeySpec(";"), KeySpec("!"), KeySpec("?"),
            KeySpec(label = "⌫", weight = 1.5f, type = KeyType.BACKSPACE)
        ),
        listOf(
            KeySpec(label = "ABC", weight = 1.5f, type = KeyType.SYMBOLS_TOGGLE),
            KeySpec(","),
            KeySpec(label = "ID", weight = 1f, type = KeyType.LANGUAGE),
            KeySpec(label = " ", output = " ", weight = 4f, type = KeyType.SPACE),
            KeySpec("."),
            KeySpec(label = "↵", weight = 1.5f, type = KeyType.ENTER)
        )
    )

    val symbolPage2Rows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("~"), KeySpec("`"), KeySpec("|"), KeySpec("•"), KeySpec("√"),
            KeySpec("π"), KeySpec("÷"), KeySpec("×"), KeySpec("¶"), KeySpec("∆")
        ),
        listOf(
            KeySpec("£"), KeySpec("€"), KeySpec("$"), KeySpec("¢"), KeySpec("^"),
            KeySpec("°"), KeySpec("="), KeySpec("{"), KeySpec("}"), KeySpec("\\")
        ),
        listOf(
            KeySpec(label = "?123", weight = 1.5f, type = KeyType.SYMBOLS_PAGE_TOGGLE),
            KeySpec("%"), KeySpec("©"), KeySpec("®"), KeySpec("™"),
            KeySpec("✓"), KeySpec("["), KeySpec("]"),
            KeySpec(label = "⌫", weight = 1.5f, type = KeyType.BACKSPACE)
        ),
        listOf(
            KeySpec(label = "ABC", weight = 1.5f, type = KeyType.SYMBOLS_TOGGLE),
            KeySpec("<"),
            KeySpec(label = "ID", weight = 1f, type = KeyType.LANGUAGE),
            KeySpec(label = " ", output = " ", weight = 4f, type = KeyType.SPACE),
            KeySpec(">"),
            KeySpec(label = "↵", weight = 1.5f, type = KeyType.ENTER)
        )
    )
}
