package com.example.dropkey

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout

class DropKeyService : InputMethodService() {

    private var autoDropEnabled = true
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreateInputView(): View {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(0xFF000000.toInt())
        root.setPadding(10, 10, 10, 10)

        // Top Toggle Button
        val toggleBtn = Button(this)
        toggleBtn.text = "Auto Drop: ON"
        toggleBtn.setTextColor(0xFFFFFFFF.toInt())
        toggleBtn.setBackgroundColor(0xFF222222.toInt())
        toggleBtn.setOnClickListener {
            autoDropEnabled = !autoDropEnabled
            toggleBtn.text = if (autoDropEnabled) "Auto Drop: ON" else "Auto Drop: OFF"
        }
        root.addView(toggleBtn)

        // Keyboard Grid
        val grid = GridLayout(this)
        grid.columnCount = 10

        val keys = listOf(
            "q","w","e","r","t","y","u","i","o","p",
            "a","s","d","f","g","h","j","k","l",
            "z","x","c","v","b","n","m"
        )

        for (key in keys) {
            val btn = Button(this)
            btn.text = key
            btn.textSize = 18f
            btn.setBackgroundColor(0xFF333333.toInt())
            btn.setTextColor(0xFFFFFFFF.toInt())

            val params = GridLayout.LayoutParams()
            params.width = 0
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            params.setMargins(4, 4, 4, 4)
            btn.layoutParams = params

            btn.setOnClickListener {
                sendCharacter(key)
            }
            grid.addView(btn)
        }
        root.addView(grid)

        // Bottom Row
        val bottomRow = LinearLayout(this)
        bottomRow.orientation = LinearLayout.HORIZONTAL

        val spaceBtn = Button(this)
        spaceBtn.text = "space"
        spaceBtn.setTextColor(0xFFFFFFFF.toInt())
        spaceBtn.setBackgroundColor(0xFF333333.toInt())
        spaceBtn.setOnClickListener { sendCharacter(" ") }
        bottomRow.addView(spaceBtn)

        val backBtn = Button(this)
        backBtn.text = "⌫"
        backBtn.setTextColor(0xFFFFFFFF.toInt())
        backBtn.setBackgroundColor(0xFF333333.toInt())
        backBtn.setOnClickListener { deleteCharacter() }
        bottomRow.addView(backBtn)

        root.addView(bottomRow)

        return root
    }

    // Character send karne ka function (Auto Drop ke saath)
    private fun sendCharacter(char: String) {
        val ic = currentInputConnection ?: return

        // Pehle character type karo
        ic.commitText(char, 1)

        // Agar Auto Drop ON hai toh foran Enter/Send bhejo
        if (autoDropEnabled) {
            handler.postDelayed({
                // Method 1: IME_ACTION_SEND
                ic.performEditorAction(EditorInfo.IME_ACTION_SEND)
                
                // Method 2: Enter key event (backup)
                val enterDown = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
                val enterUp = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
                ic.sendKeyEvent(enterDown)
                ic.sendKeyEvent(enterUp)
            }, 120) // 120ms delay
        }
    }

    // Backspace
    private fun deleteCharacter() {
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(1, 0)
    }
}
