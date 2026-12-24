package com.horizon.aiworkstation

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val pageBackground = Color.rgb(12, 18, 30)
    private val panelBackground = Color.rgb(25, 35, 52)
    private val primaryText = Color.rgb(240, 245, 255)
    private val secondaryText = Color.rgb(166, 181, 204)
    private val accent = Color.rgb(91, 157, 255)
    private val messages = JSONArray()
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private lateinit var chatColumn: LinearLayout
    private lateinit var input: EditText
    private lateinit var sendButton: Button
    private lateinit var status: TextView
    private lateinit var chatScroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        addMessage("assistant", "你好！我是 Horizon AI。当前使用免密钥公共云端模型，直接输入问题即可开始聊天。")
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(14))
            setBackgroundColor(pageBackground)
        }
        root.addView(text("HORIZON AI", 12, accent, true))
        root.addView(text("AI 工作站", 27, primaryText, true))
        status = text("云端模型：连接待命 · 无需 API Key", 13, secondaryText)
        root.addView(status)

        chatScroll = ScrollView(this).apply {
            isFillViewport = true
            setPadding(0, dp(12), 0, dp(12))
        }
        chatColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        chatScroll.addView(chatColumn)
        root.addView(chatScroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        input = EditText(this).apply {
            hint = "输入你想问 AI 的问题…"
            textSize = 15f
            setTextColor(primaryText)
            setHintTextColor(secondaryText)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(panelBackground)
            minLines = 1
            maxLines = 4
        }
        composer.addView(input, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        sendButton = Button(this).apply {
            text = "发送"
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener { sendMessage() }
        }
        composer.addView(sendButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)
        ).apply { leftMargin = dp(8) })
        root.addView(composer)

        val footnote = text("公共免费服务可能限速或暂时不可用；请勿发送密码、验证码或隐私资料。", 11, secondaryText)
        root.addView(footnote)
        setContentView(root)
    }

    private fun sendMessage() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty() || sendButton.isEnabled.not()) return
        input.setText("")
        messages.put(JSONObject().put("role", "user").put("content", prompt))
        addMessage("user", prompt)
        setBusy(true, "正在连接公共云端模型…")
        executor.execute {
            val result = requestCloudModel()
            mainHandler.post {
                if (result.first) {
                    messages.put(JSONObject().put("role", "assistant").put("content", result.second))
                    addMessage("assistant", result.second)
                    status.text = "云端模型：已收到回复"
                } else {
                    addMessage("assistant", "连接失败：${result.second}\n\n你可以稍后重试。")
                    status.text = "云端模型：暂时不可用"
                }
                setBusy(false, status.text.toString())
            }
        }
    }

    private fun requestCloudModel(): Pair<Boolean, String> {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL("https://text.pollinations.ai/openai").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 90000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json, text/plain")
            }
            val payload = JSONObject()
                .put("model", "openai-fast")
                .put("messages", messages)
                .toString()
            connection.outputStream.use { it.write(payload.toByteArray(StandardCharsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val detail = body.take(500).ifBlank { "HTTP $code" }
                Pair(false, "服务器返回 HTTP $code：$detail")
            } else {
                val answer = try {
                    val json = JSONObject(body)
                    json.optJSONArray("choices")
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content")
                        ?.takeIf { it.isNotBlank() }
                        ?: json.optString("output").takeIf { it.isNotBlank() }
                        ?: body
                } catch (_: Exception) {
                    body
                }
                Pair(true, answer.trim().ifBlank { "模型返回了空内容，请重试。" })
            }
        } catch (e: Exception) {
            Pair(false, e.localizedMessage ?: e.javaClass.simpleName)
        } finally {
            connection?.disconnect()
        }
    }

    private fun addMessage(role: String, content: String) {
        val isUser = role == "user"
        val bubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(10), dp(13), dp(10))
            setBackgroundColor(if (isUser) Color.rgb(34, 65, 105) else panelBackground)
        }
        bubble.addView(text(if (isUser) "你" else "Horizon AI", 12, if (isUser) Color.rgb(190, 218, 255) else accent, true))
        bubble.addView(text(content, 15, primaryText))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (isUser) Gravity.END else Gravity.START
            addView(bubble, LinearLayout.LayoutParams(
                (resources.displayMetrics.widthPixels * 0.84f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        chatColumn.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(10) })
        chatScroll.post { chatScroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun setBusy(busy: Boolean, label: String) {
        sendButton.isEnabled = !busy
        sendButton.text = if (busy) "等待…" else "发送"
        status.text = label
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(3))
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
