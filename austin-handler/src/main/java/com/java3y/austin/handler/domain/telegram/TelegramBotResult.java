package com.java3y.austin.handler.domain.telegram;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Telegram Bot API 通用响应。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TelegramBotResult {

    private Boolean ok;

    @JSONField(name = "error_code")
    private Integer errorCode;

    private String description;

    private Message result;

    public boolean isSuccess() {
        return Boolean.TRUE.equals(ok);
    }

    public Long getMessageId() {
        return result == null ? null : result.getMessageId();
    }

    public static TelegramBotResult success(Long messageId) {
        return TelegramBotResult.builder()
                .ok(true)
                .result(Message.builder().messageId(messageId).build())
                .build();
    }

    public static TelegramBotResult failure(Integer errorCode) {
        return TelegramBotResult.builder().ok(false).errorCode(errorCode).build();
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Message {
        @JSONField(name = "message_id")
        private Long messageId;
    }
}
