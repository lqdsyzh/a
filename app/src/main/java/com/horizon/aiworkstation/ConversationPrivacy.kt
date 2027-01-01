package com.horizon.aiworkstation

/** Keep snippets returned from local user files out of persisted chat history. */
internal fun redactToolContentForHistory(toolName: String, content: String): String =
    if (toolName == "search_attachments" || toolName == "read_attachment_lines") {
        "[本地附件检索摘录未保存在聊天历史；如需再次查看，请重新导入文件。]"
    } else {
        content
    }
