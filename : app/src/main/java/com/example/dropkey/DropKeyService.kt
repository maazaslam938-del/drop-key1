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

        val toggleBtn = Button(this)
        toggleBtn.text = "Auto Drop: ON"
        toggleBtn.setOnClickListener {
            autoDropEnabled = !autoDropEnabled
            toggleBtn.text = if (autoDropEnabled) "Auto Drop: ON" else "Auto Drop: OFF"
        }
        root.addView(toggleBtn)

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

        val bottomRow = LinearLayout(this)
        bottomRow.orientation = LinearLayout.HORIZONTAL

        val spaceBtn = Button(this)
        spaceBtn.text = "space"
        spaceBtn.setOnClickListener { sendCharacter(" ") }
        bottomRow.addView(spaceBtn)

        val backBtn = Button(this)
        backBtn.text = "⌫"
        backBtn.setOnClickListener { deleteCharacter() }
        bottomRow.addView(backBtn)

        root.addView(bottomRow)
        return root
    }

    private fun sendCharacter(char: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(char, 1)
        if (autoDropEnabled) {
            handler.postDelayed({
                ic.performEditorAction(EditorInfo.IME_ACTION_SEND)
                val enterDown = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
                val enterUp = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
                ic.sendKeyEvent(enterDown)
                ic.sendKeyEvent(enterUp)
            }, 120)
        }
    }

    private fun deleteCharacter() {
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(1, 0)
    }
}
