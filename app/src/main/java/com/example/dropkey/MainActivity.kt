package com.example.dropkey

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 40, 40, 40)
        
        val title = Button(this)
        title.text = "DropKey Setup"
        title.isEnabled = false
        layout.addView(title)
        
        val btnEnable = Button(this)
        btnEnable.text = "1. Enable DropKey"
        btnEnable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        layout.addView(btnEnable)
        
        val btnSwitch = Button(this)
        btnSwitch.text = "2. Switch to DropKey"
        btnSwitch.setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        layout.addView(btnSwitch)
        
        setContentView(layout)
    }
}
