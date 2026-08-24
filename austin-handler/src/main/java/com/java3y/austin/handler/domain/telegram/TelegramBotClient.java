package com.java3y.austin.handler.domain.telegram;

import cn.hutool.http.ContentType;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSON;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Telegram Bot API 客户端。
 */
@Component
@ConditionalOnProperty(name = "austin.telegram.enabled", havingValue = "true")
public class TelegramBotClient {

    private static final String DEFAULT_BASE_URL = "https://api.telegram.org";
    private static final int DEFAULT_TIMEOUT_MS = 2000;

    private final String baseUrl;
    private final int timeoutMs;

    public TelegramBotClient() {
        this(DEFAULT_BASE_URL, DEFAULT_TIMEOUT_MS);
    }

    public TelegramBotClient(String baseUrl, int timeoutMs) {
        this.baseUrl = baseUrl;
        this.timeoutMs = timeoutMs;
    }

    public TelegramBotResult sendMessage(String token, TelegramBotParam param) {
        String endpoint = baseUrl + "/bot" + token + "/sendMessage";
        try (HttpResponse response = HttpRequest.post(endpoint)
                .header(Header.CONTENT_TYPE.getValue(), ContentType.JSON.getValue())
                .body(JSON.toJSONString(param))
                .timeout(timeoutMs)
                .execute()) {
            if (!response.isOk()) {
                throw new TelegramBotClientException("telegram_http_" + response.getStatus());
            }
            TelegramBotResult result = JSON.parseObject(response.body(), TelegramBotResult.class);
            if (result == null) {
                throw new TelegramBotClientException("telegram_invalid_response");
            }
            return result;
        } catch (TelegramBotClientException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new TelegramBotClientException("telegram_request_failed");
        }
    }
}
