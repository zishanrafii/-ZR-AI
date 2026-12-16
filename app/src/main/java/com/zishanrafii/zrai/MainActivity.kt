package com.zishanrafii.zrai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 16)
            setBackgroundColor(Color.rgb(16, 24, 39))
        }

        val title = TextView(this).apply {
            text = "✦ ZR AI"
            textSize = 27f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(8, 20, 8, 24)
        }

        val status = TextView(this).apply {
            text = "Local AI Assistant • Initial Build"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val chat = TextView(this).apply {
            text = "Welcome to ZR AI!\n\nYour personal AI assistant is being prepared."
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(16, 24, 16, 24)
        }

        val input = EditText(this).apply {
            hint = "Message ZR AI..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(true)
        }

        val send = Button(this).apply {
            text = "Send"
            setOnClickListener {
                val message = input.text.toString().trim()
                if (message.isNotEmpty()) {
                    chat.text = "You: $message\n\nLocal AI engine is not connected yet."
                    input.text.clear()
                }
            }
        }

        root.addView(title)
        root.addView(status)
        root.addView(chat, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))
        root.addView(input)
        root.addView(send)

        setContentView(root)
    }
}
