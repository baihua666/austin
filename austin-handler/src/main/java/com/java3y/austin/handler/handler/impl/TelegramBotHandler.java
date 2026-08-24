package com.java3y.austin.handler.handler.impl;

import cn.hutool.core.util.StrUtil;
import com.java3y.austin.common.domain.RecallTaskInfo;
import com.java3y.austin.common.domain.TaskInfo;
import com.java3y.austin.common.dto.account.TelegramBotAccount;
import com.java3y.austin.common.dto.model.TelegramBotContentModel;
import com.java3y.austin.common.enums.ChannelType;
import com.java3y.austin.handler.domain.telegram.TelegramBotClient;
import com.java3y.austin.handler.domain.telegram.TelegramBotClientException;
import com.java3y.austin.handler.domain.telegram.TelegramBotParam;
import com.java3y.austin.handler.domain.telegram.TelegramBotResult;
import com.java3y.austin.handler.handler.BaseHandler;
import com.java3y.austin.support.utils.AccountUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Telegram Bot 文本消息处理器。
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "austin.telegram.enabled", havingValue = "true")
public class TelegramBotHandler extends BaseHandler {

    private final AccountUtils accountUtils;
    private final TelegramBotClient telegramBotClient;

    @Autowired
    public TelegramBotHandler(AccountUtils accountUtils, TelegramBotClient telegramBotClient) {
        this.accountUtils = accountUtils;
        this.telegramBotClient = telegramBotClient;
        channelCode = ChannelType.TELEGRAM_BOT.getCode();
    }

    @Override
    public boolean handler(TaskInfo taskInfo) {
        try {
            TelegramBotAccount account = accountUtils.getAccountById(
                    taskInfo.getSendAccount(), TelegramBotAccount.class);
            TelegramBotContentModel contentModel = (TelegramBotContentModel) taskInfo.getContentModel();
            Set<String> receivers = taskInfo.getReceiver();
            if (account == null || StrUtil.isBlank(account.getToken())
                    || contentModel == null || StrUtil.isBlank(contentModel.getContent())
                    || receivers == null || receivers.isEmpty()) {
                log.error("telegram.bot.invalid_config messageId={} businessId={}",
                        taskInfo.getMessageId(), taskInfo.getBusinessId());
                return false;
            }
            for (String chatId : receivers) {
                if (StrUtil.isBlank(chatId)) {
                    return false;
                }
                TelegramBotResult result = telegramBotClient.sendMessage(account.getToken(),
                        TelegramBotParam.builder()
                                .chatId(chatId)
                                .text(contentModel.getContent())
                                .parseMode(emptyToNull(contentModel.getParseMode()))
                                .build());
                if (!result.isSuccess()) {
                    log.error("telegram.bot.rejected messageId={} businessId={} errorCode={}",
                            taskInfo.getMessageId(), taskInfo.getBusinessId(), result.getErrorCode());
                    return false;
                }
            }
            return true;
        } catch (TelegramBotClientException exception) {
            log.error("telegram.bot.send_failed messageId={} businessId={} reason={}",
                    taskInfo.getMessageId(), taskInfo.getBusinessId(), exception.getMessage());
        } catch (Exception exception) {
            log.error("telegram.bot.send_failed messageId={} businessId={} reason=telegram_handler_failed",
                    taskInfo.getMessageId(), taskInfo.getBusinessId());
        }
        return false;
    }

    private String emptyToNull(String value) {
        return StrUtil.isBlank(value) ? null : value;
    }

    /**
     * Telegram Bot MVP 暂不支持撤回。
     */
    @Override
    public void recall(RecallTaskInfo recallTaskInfo) {
    }
}
