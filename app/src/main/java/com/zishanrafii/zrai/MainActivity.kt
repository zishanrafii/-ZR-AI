package com.zishanrafii.zrai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import java.io.File

class MainActivity : Activity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var engine: InferenceEngine? = null
    private var ready = false

    private lateinit var output: TextView
    private lateinit var input: EditText
    private lateinit var status: TextView
    private lateinit var send: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 24, 18, 18)
            setBackgroundColor(Color.rgb(16, 24, 39))
        }

        val title = TextView(this).apply {
            text = "✦ ZR AI"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        status = TextView(this).apply {
            text = "Local AI • Initializing..."
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(8, 16, 8, 16)
        }

        output = TextView(this).apply {
            text = "Welcome to ZR AI!\n\nSelect a GGUF model to begin."
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(12, 16, 12, 16)
        }

        val scroll = ScrollView(this).apply {
            addView(output)
        }

        val modelButton = Button(this).apply {
            text = "Select Local AI Model (.gguf)"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(intent, 100)
            }
        }

        input = EditText(this).apply {
            hint = "Message ZR AI..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setSingleLine(true)
        }

        send = Button(this).apply {
            text = "Send"
            isEnabled = false
            setOnClickListener { sendMessage() }
        }

        root.addView(title)
        root.addView(status)
        root.addView(modelButton)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(input)
        root.addView(send)

        setContentView(root)

        scope.launch(Dispatchers.IO) {
            try {
                engine = AiChat.getInferenceEngine(applicationContext)
                withContext(Dispatchers.Main) {
                    status.text = "Local AI Engine Ready • Select Model"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    status.text = "Engine Error: ${e.message}"
                }
            }
        }
    }

    @Deprecated("Legacy document picker callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return

            scope.launch {
                try {
                    ready = false
                    send.isEnabled = false
                    status.text = "Copying model..."

                    val modelFile = withContext(Dispatchers.IO) {
                        val folder = File(filesDir, "models")
                        folder.mkdirs()

                        val file = File(folder, "zr-model.gguf")
                        contentResolver.openInputStream(uri)?.use { source ->
                            file.outputStream().use { target ->
                                source.copyTo(target)
                            }
                        } ?: error("Cannot open model file")

                        file
                    }

                    status.text = "Loading Local AI Model..."
                    withContext(Dispatchers.IO) {
                        engine?.loadModel(modelFile.absolutePath)
                            ?: error("Engine not initialized")
                    }

                    ready = true
                    send.isEnabled = true
                    status.text = "Local AI Online • Offline Ready"
                    output.append("\n\nZR AI: Model loaded successfully!")

                } catch (e: Exception) {
                    status.text = "Model Error: ${e.message}"
                }
            }
        }
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isEmpty() || !ready) return

        input.text.clear()
        output.append("\n\nYou: $message\n\nZR AI: ")
        send.isEnabled = false

        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    engine?.sendUserPrompt(message)?.collect { token ->
                        withContext(Dispatchers.Main) {
                            output.append(token)
                        }
                    }
                }
            } catch (e: Exception) {
                output.append("\nError: ${e.message}")
            } finally {
                send.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        engine?.destroy()
        super.onDestroy()
    }
}
