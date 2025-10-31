package com.example.mybluetoothkeyboard

object HidKeyCodes {
    // Modifier keys
    const val MODIFIER_LEFT_CTRL: Byte = 0x01
    const val MODIFIER_LEFT_SHIFT: Byte = 0x02
    const val MODIFIER_LEFT_ALT: Byte = 0x04
    const val MODIFIER_LEFT_GUI: Byte = 0x08  // Windows/Command key
    const val MODIFIER_RIGHT_CTRL: Byte = 0x10
    const val MODIFIER_RIGHT_SHIFT: Byte = 0x20
    const val MODIFIER_RIGHT_ALT: Byte = 0x40
    const val MODIFIER_RIGHT_GUI: Byte = 0x80.toByte()

    // Letter keys (a-z)
    const val KEY_A: Byte = 0x04
    const val KEY_B: Byte = 0x05
    const val KEY_C: Byte = 0x06
    const val KEY_D: Byte = 0x07
    const val KEY_E: Byte = 0x08
    const val KEY_F: Byte = 0x09
    const val KEY_G: Byte = 0x0A
    const val KEY_H: Byte = 0x0B
    const val KEY_I: Byte = 0x0C
    const val KEY_J: Byte = 0x0D
    const val KEY_K: Byte = 0x0E
    const val KEY_L: Byte = 0x0F
    const val KEY_M: Byte = 0x10
    const val KEY_N: Byte = 0x11
    const val KEY_O: Byte = 0x12
    const val KEY_P: Byte = 0x13
    const val KEY_Q: Byte = 0x14
    const val KEY_R: Byte = 0x15
    const val KEY_S: Byte = 0x16
    const val KEY_T: Byte = 0x17
    const val KEY_U: Byte = 0x18
    const val KEY_V: Byte = 0x19
    const val KEY_W: Byte = 0x1A
    const val KEY_X: Byte = 0x1B
    const val KEY_Y: Byte = 0x1C
    const val KEY_Z: Byte = 0x1D

    // Number keys (1-9, 0)
    const val KEY_1: Byte = 0x1E
    const val KEY_2: Byte = 0x1F
    const val KEY_3: Byte = 0x20
    const val KEY_4: Byte = 0x21
    const val KEY_5: Byte = 0x22
    const val KEY_6: Byte = 0x23
    const val KEY_7: Byte = 0x24
    const val KEY_8: Byte = 0x25
    const val KEY_9: Byte = 0x26
    const val KEY_0: Byte = 0x27

    // Special keys
    const val KEY_ENTER: Byte = 0x28
    const val KEY_ESCAPE: Byte = 0x29
    const val KEY_BACKSPACE: Byte = 0x2A
    const val KEY_TAB: Byte = 0x2B
    const val KEY_SPACE: Byte = 0x2C
    const val KEY_MINUS: Byte = 0x2D
    const val KEY_EQUAL: Byte = 0x2E
    const val KEY_LEFT_BRACKET: Byte = 0x2F
    const val KEY_RIGHT_BRACKET: Byte = 0x30
    const val KEY_BACKSLASH: Byte = 0x31
    const val KEY_SEMICOLON: Byte = 0x33
    const val KEY_APOSTROPHE: Byte = 0x34
    const val KEY_GRAVE: Byte = 0x35
    const val KEY_COMMA: Byte = 0x36
    const val KEY_PERIOD: Byte = 0x37
    const val KEY_SLASH: Byte = 0x38
    const val KEY_CAPS_LOCK: Byte = 0x39

    // Function keys
    const val KEY_F1: Byte = 0x3A
    const val KEY_F2: Byte = 0x3B
    const val KEY_F3: Byte = 0x3C
    const val KEY_F4: Byte = 0x3D
    const val KEY_F5: Byte = 0x3E
    const val KEY_F6: Byte = 0x3F
    const val KEY_F7: Byte = 0x40
    const val KEY_F8: Byte = 0x41
    const val KEY_F9: Byte = 0x42
    const val KEY_F10: Byte = 0x43
    const val KEY_F11: Byte = 0x44
    const val KEY_F12: Byte = 0x45

    // Control keys
    const val KEY_PRINT_SCREEN: Byte = 0x46
    const val KEY_SCROLL_LOCK: Byte = 0x47
    const val KEY_PAUSE: Byte = 0x48
    const val KEY_INSERT: Byte = 0x49
    const val KEY_HOME: Byte = 0x4A
    const val KEY_PAGE_UP: Byte = 0x4B
    const val KEY_DELETE: Byte = 0x4C
    const val KEY_END: Byte = 0x4D
    const val KEY_PAGE_DOWN: Byte = 0x4E

    // Arrow keys
    const val KEY_RIGHT_ARROW: Byte = 0x4F
    const val KEY_LEFT_ARROW: Byte = 0x50
    const val KEY_DOWN_ARROW: Byte = 0x51
    const val KEY_UP_ARROW: Byte = 0x52

    // Helper function to convert character to HID key code
    fun charToKeyCode(char: Char): Pair<Byte, Byte> {
        return when (char.lowercaseChar()) {
            'a' -> Pair(KEY_A, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'b' -> Pair(KEY_B, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'c' -> Pair(KEY_C, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'd' -> Pair(KEY_D, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'e' -> Pair(KEY_E, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'f' -> Pair(KEY_F, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'g' -> Pair(KEY_G, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'h' -> Pair(KEY_H, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'i' -> Pair(KEY_I, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'j' -> Pair(KEY_J, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'k' -> Pair(KEY_K, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'l' -> Pair(KEY_L, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'm' -> Pair(KEY_M, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'n' -> Pair(KEY_N, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'o' -> Pair(KEY_O, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'p' -> Pair(KEY_P, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'q' -> Pair(KEY_Q, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'r' -> Pair(KEY_R, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            's' -> Pair(KEY_S, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            't' -> Pair(KEY_T, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'u' -> Pair(KEY_U, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'v' -> Pair(KEY_V, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'w' -> Pair(KEY_W, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'x' -> Pair(KEY_X, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'y' -> Pair(KEY_Y, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            'z' -> Pair(KEY_Z, if (char.isUpperCase()) MODIFIER_LEFT_SHIFT else 0)
            '0' -> Pair(KEY_0, 0)
            '1' -> Pair(KEY_1, 0)
            '2' -> Pair(KEY_2, 0)
            '3' -> Pair(KEY_3, 0)
            '4' -> Pair(KEY_4, 0)
            '5' -> Pair(KEY_5, 0)
            '6' -> Pair(KEY_6, 0)
            '7' -> Pair(KEY_7, 0)
            '8' -> Pair(KEY_8, 0)
            '9' -> Pair(KEY_9, 0)
            ' ' -> Pair(KEY_SPACE, 0)
            '\n' -> Pair(KEY_ENTER, 0)
            '!' -> Pair(KEY_1, MODIFIER_LEFT_SHIFT)
            '@' -> Pair(KEY_2, MODIFIER_LEFT_SHIFT)
            '#' -> Pair(KEY_3, MODIFIER_LEFT_SHIFT)
            '$' -> Pair(KEY_4, MODIFIER_LEFT_SHIFT)
            '%' -> Pair(KEY_5, MODIFIER_LEFT_SHIFT)
            '^' -> Pair(KEY_6, MODIFIER_LEFT_SHIFT)
            '&' -> Pair(KEY_7, MODIFIER_LEFT_SHIFT)
            '*' -> Pair(KEY_8, MODIFIER_LEFT_SHIFT)
            '(' -> Pair(KEY_9, MODIFIER_LEFT_SHIFT)
            ')' -> Pair(KEY_0, MODIFIER_LEFT_SHIFT)
            '-' -> Pair(KEY_MINUS, 0)
            '_' -> Pair(KEY_MINUS, MODIFIER_LEFT_SHIFT)
            '=' -> Pair(KEY_EQUAL, 0)
            '+' -> Pair(KEY_EQUAL, MODIFIER_LEFT_SHIFT)
            '[' -> Pair(KEY_LEFT_BRACKET, 0)
            '{' -> Pair(KEY_LEFT_BRACKET, MODIFIER_LEFT_SHIFT)
            ']' -> Pair(KEY_RIGHT_BRACKET, 0)
            '}' -> Pair(KEY_RIGHT_BRACKET, MODIFIER_LEFT_SHIFT)
            '\\' -> Pair(KEY_BACKSLASH, 0)
            '|' -> Pair(KEY_BACKSLASH, MODIFIER_LEFT_SHIFT)
            ';' -> Pair(KEY_SEMICOLON, 0)
            ':' -> Pair(KEY_SEMICOLON, MODIFIER_LEFT_SHIFT)
            '\'' -> Pair(KEY_APOSTROPHE, 0)
            '"' -> Pair(KEY_APOSTROPHE, MODIFIER_LEFT_SHIFT)
            '`' -> Pair(KEY_GRAVE, 0)
            '~' -> Pair(KEY_GRAVE, MODIFIER_LEFT_SHIFT)
            ',' -> Pair(KEY_COMMA, 0)
            '<' -> Pair(KEY_COMMA, MODIFIER_LEFT_SHIFT)
            '.' -> Pair(KEY_PERIOD, 0)
            '>' -> Pair(KEY_PERIOD, MODIFIER_LEFT_SHIFT)
            '/' -> Pair(KEY_SLASH, 0)
            '?' -> Pair(KEY_SLASH, MODIFIER_LEFT_SHIFT)
            else -> Pair(0, 0)  // Unsupported character
        }
    }
}
