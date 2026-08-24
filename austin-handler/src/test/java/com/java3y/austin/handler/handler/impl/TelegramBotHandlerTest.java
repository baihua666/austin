package com.java3y.austin.handler.handler.impl;

import com.java3y.austin.common.domain.TaskInfo;
import com.java3y.austin.common.dto.account.TelegramBotAccount;
import com.java3y.austin.common.dto.model.TelegramBotContentModel;
import com.java3y.austin.common.enums.ChannelType;
import com.java3y.austin.handler.domain.telegram.TelegramBotClient;
import com.java3y.austin.handler.domain.telegram.TelegramBotParam;
import com.java3y.austin.handler.domain.telegram.TelegramBotResult;
import com.java3y.austin.support.utils.AccountUtils;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TelegramBotHandlerTest {

    @Test
    void handlerSendsEachReceiverThroughTelegramClient() {
        AccountUtils accountUtils = mock(AccountUtils.class);
        TelegramBotClient client = mock(TelegramBotClient.class);
        when(accountUtils.getAccountById(7, TelegramBotAccount.class))
                .thenReturn(TelegramBotAccount.builder().token("123456:test-token").build());
        when(client.sendMessage(eq("123456:test-token"), any(TelegramBotParam.class)))
                .thenReturn(TelegramBotResult.success(42L));
        TelegramBotHandler handler = new TelegramBotHandler(accountUtils, client);
        LinkedHashSet<String> receivers = new LinkedHashSet<>(List.of("-1001", "-1002"));

        boolean result = handler.handler(TaskInfo.builder()
                .sendAccount(7)
                .receiver(receivers)
                .contentModel(TelegramBotContentModel.builder()
                        .content("order paid")
                        .parseMode("HTML")
                        .build())
                .build());

        assertTrue(result);
        ArgumentCaptor<TelegramBotParam> captor = ArgumentCaptor.forClass(TelegramBotParam.class);
        verify(client, times(2)).sendMessage(eq("123456:test-token"), captor.capture());
        assertEquals(List.of("-1001", "-1002"),
                captor.getAllValues().stream().map(TelegramBotParam::getChatId).toList());
        assertTrue(captor.getAllValues().stream().allMatch(param -> "order paid".equals(param.getText())));
        assertTrue(captor.getAllValues().stream().allMatch(param -> "HTML".equals(param.getParseMode())));
    }

    @Test
    void handlerReturnsFalseWhenTelegramRejectsMessage() {
        AccountUtils accountUtils = mock(AccountUtils.class);
        TelegramBotClient client = mock(TelegramBotClient.class);
        when(accountUtils.getAccountById(7, TelegramBotAccount.class))
                .thenReturn(TelegramBotAccount.builder().token("123456:test-token").build());
        when(client.sendMessage(eq("123456:test-token"), any(TelegramBotParam.class)))
                .thenReturn(TelegramBotResult.failure(400));
        TelegramBotHandler handler = new TelegramBotHandler(accountUtils, client);

        boolean result = handler.handler(TaskInfo.builder()
                .sendAccount(7)
                .receiver(new LinkedHashSet<>(List.of("-1001")))
                .contentModel(TelegramBotContentModel.builder().content("order paid").build())
                .build());

        assertFalse(result);
    }

    @Test
    void handlerContainsClientFailureWithinTelegramBoundary() {
        AccountUtils accountUtils = mock(AccountUtils.class);
        TelegramBotClient client = mock(TelegramBotClient.class);
        when(accountUtils.getAccountById(7, TelegramBotAccount.class))
                .thenReturn(TelegramBotAccount.builder().token("123456:test-token").build());
        when(client.sendMessage(eq("123456:test-token"), any(TelegramBotParam.class)))
                .thenThrow(new com.java3y.austin.handler.domain.telegram.TelegramBotClientException(
                        "telegram_request_failed"));
        TelegramBotHandler handler = new TelegramBotHandler(accountUtils, client);

        boolean result = handler.handler(TaskInfo.builder()
                .sendAccount(7)
                .receiver(new LinkedHashSet<>(List.of("-1001")))
                .contentModel(TelegramBotContentModel.builder().content("order paid").build())
                .build());

        assertFalse(result);
    }

    @Test
    void channelRegistrationUsesDedicatedContentModel() {
        assertEquals(125, ChannelType.TELEGRAM_BOT.getCode());
        assertEquals("telegram_bot", ChannelType.TELEGRAM_BOT.getCodeEn());
        assertEquals(TelegramBotContentModel.class,
                ChannelType.getChanelModelClassByCode(ChannelType.TELEGRAM_BOT.getCode()));
    }
}
