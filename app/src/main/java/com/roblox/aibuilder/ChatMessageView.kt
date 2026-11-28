package com.roblox.aibuilder

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ChatMessageView(
    context: Context,
    message: ChatMessage
) : LinearLayout(context) {

    init {
        orientation = VERTICAL
        gravity = if (message.isUser) Gravity.END else Gravity.START
        setPadding(8, 6, 8, 6)

        val bubble = LinearLayout(context)
        bubble.orientation = VERTICAL
        bubble.setPadding(16, 12, 16, 12)

        val backgroundShape = GradientDrawable()
        backgroundShape.setColor(
            if (message.isUser) Color.rgb(55, 85, 150)
            else Color.rgb(42, 45, 65)
        )
        backgroundShape.cornerRadius = 20f
        bubble.background = backgroundShape

        val content = TextView(context)
        content.text = message.text
            .replace("**", "")
            .trim()
        content.textSize = 15f
        content.setTextColor(Color.WHITE)
        content.setTextIsSelectable(true)

        bubble.addView(content)

        if (!message.isUser && message.text.contains("```")) {
            val copyButton = Button(context)
            copyButton.text = "Sao chép mã"
            copyButton.textSize = 12f

            copyButton.setOnClickListener {
                val code = Regex(
                    "```(?:\\w+)?\\s*([\\s\\S]*?)```"
                ).findAll(message.text)
                    .joinToString("\n\n") {
                        it.groupValues[1].trim()
                    }

                val clipboard =
                    context.getSystemService(
                        Context.CLIPBOARD_SERVICE
                    ) as android.content.ClipboardManager

                clipboard.setPrimaryClip(
                    android.content.ClipData.newPlainText(
                        "Roblox Lua",
                        code
                    )
                )

                copyButton.text = "Đã sao chép"
            }

            bubble.addView(copyButton)
        }

        addView(
            bubble,
            LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            ).apply {
                width = (resources.displayMetrics.widthPixels * 0.82f).toInt()
            }
        )
    }
}
