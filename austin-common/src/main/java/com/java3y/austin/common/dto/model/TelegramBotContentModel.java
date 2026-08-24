package com.java3y.austin.common.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Telegram Bot 文本消息内容。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TelegramBotContentModel extends ContentModel {

    /**
     * 消息正文。
     */
    private String content;

    /**
     * Telegram Bot API parse_mode，可选 HTML 或 MarkdownV2。
     */
    private String parseMode;
}
