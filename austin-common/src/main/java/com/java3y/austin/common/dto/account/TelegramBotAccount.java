package com.java3y.austin.common.dto.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Telegram Bot 账号信息。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TelegramBotAccount {

    /**
     * 通过 BotFather 创建机器人后取得的 Bot Token。
     */
    private String token;
}
