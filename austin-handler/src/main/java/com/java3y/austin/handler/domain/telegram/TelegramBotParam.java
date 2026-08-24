package com.java3y.austin.handler.domain.telegram;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Telegram Bot API sendMessage 请求参数。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TelegramBotParam {

    @JSONField(name = "chat_id")
    private String chatId;

    private String text;

    @JSONField(name = "parse_mode")
    private String parseMode;
}
