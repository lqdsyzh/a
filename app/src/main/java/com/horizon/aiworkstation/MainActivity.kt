package com.horizon.aiworkstation

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val pageBackground = Color.rgb(12, 18, 30)
    private val panelBackground = Color.rgb(25, 35, 52)
    private val primaryText = Color.rgb(240, 245, 255)
    private val secondaryText = Color.rgb(166, 181, 204)
    private val accent = Color.rgb(91, 157, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(24))
            setBackgroundColor(pageBackground)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }
        root.addView(text("HORIZON AI", 13, accent, true))
        root.addView(text("AI 工作站", 30, primaryText, true))
        root.addView(text("把多个 AI 模型与实用工具集中在一处。", 15, secondaryText))

        val status = panel()
        status.addView(text("开发版本 0.1.0", 13, accent, true))
        status.addView(text("基础 Android 工程已启动", 18, primaryText, true))
        status.addView(text("当前是工程骨架，模型连接、联网 Agent 和插件运行时尚未接入。", 14, secondaryText))
        root.addView(status, marginTop = 26)

        section(root, "工作台", "统一聊天入口、多轮对话与任务记录。")
        section(root, "模型中心", "后续接入用户自行配置的云端模型，以及可选的本地量化模型。")
        section(root, "联网与工具", "后续加入网页检索、文件处理和可审批的工具调用。")
        section(root, "设备自动化", "仅在用户明确授权后启用；支付、密码和验证码操作保留人工确认。")
        root.addView(text("设备目标：Android 8.0+ · 针对 6GB RAM 设备控制本地模型体积与并发。", 12, secondaryText))
        setContentView(scroll)
    }

    private fun section(parent: LinearLayout, title: String, description: String) {
        val card = panel()
        card.addView(text(title, 18, primaryText, true))
        card.addView(text(description, 14, secondaryText))
        parent.addView(card, marginTop = 14)
    }

    private fun panel() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(16), dp(17), dp(16))
        setBackgroundColor(panelBackground)
        elevation = dp(2).toFloat()
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.START
            setPadding(0, dp(5), 0, dp(5))
        }

    private fun LinearLayout.addView(view: View, marginTop: Int) {
        addView(view, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(marginTop) })
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
