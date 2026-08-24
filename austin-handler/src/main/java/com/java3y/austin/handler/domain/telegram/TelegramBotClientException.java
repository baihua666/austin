package com.java3y.austin.handler.domain.telegram;

/**
 * Telegram 请求失败。异常只携带稳定错误码，避免 Bot Token 进入日志。
 */
public class TelegramBotClientException extends RuntimeException {

    public TelegramBotClientException(String message) {
        super(message);
    }
}
