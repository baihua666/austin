package com.java3y.austin.handler.domain.telegram;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TelegramBotClientTest {

    private static final String TOKEN = "123456:test-token";
    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void sendMessagePostsOfficialPayloadAndParsesSuccess() throws Exception {
        AtomicReference<String> requestBody = new AtomicReference<>();
        startServer(exchange -> {
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            respond(exchange, 200, "{\"ok\":true,\"result\":{\"message_id\":42}}");
        });
        TelegramBotClient client = new TelegramBotClient(baseUrl(), 1000);

        TelegramBotResult result = client.sendMessage(TOKEN, TelegramBotParam.builder()
                .chatId("-1001234567890")
                .text("order paid")
                .parseMode("HTML")
                .build());

        JSONObject payload = JSON.parseObject(requestBody.get());
        assertEquals("-1001234567890", payload.getString("chat_id"));
        assertEquals("order paid", payload.getString("text"));
        assertEquals("HTML", payload.getString("parse_mode"));
        assertTrue(result.isSuccess());
        assertEquals(42L, result.getMessageId());
    }

    @Test
    void sendMessagePreservesTelegramBusinessError() throws Exception {
        startServer(exchange -> respond(exchange, 200,
                "{\"ok\":false,\"error_code\":429,\"description\":\"Too Many Requests\"}"));
        TelegramBotClient client = new TelegramBotClient(baseUrl(), 1000);

        TelegramBotResult result = client.sendMessage(TOKEN, TelegramBotParam.builder()
                .chatId("-1001234567890")
                .text("order paid")
                .build());

        assertFalse(result.isSuccess());
        assertEquals(429, result.getErrorCode());
    }

    @Test
    void sendMessageSanitizesHttpFailureWithoutLeakingToken() throws Exception {
        startServer(exchange -> respond(exchange, 502, "bad gateway"));
        TelegramBotClient client = new TelegramBotClient(baseUrl(), 1000);

        TelegramBotClientException exception = assertThrows(TelegramBotClientException.class,
                () -> client.sendMessage(TOKEN, TelegramBotParam.builder()
                        .chatId("-1001234567890")
                        .text("order paid")
                        .build()));

        assertFalse(exception.getMessage().contains(TOKEN));
        assertEquals("telegram_http_502", exception.getMessage());
    }

    @Test
    void sendMessageTimesOutWithoutLeakingToken() throws Exception {
        startServer(exchange -> {
            try {
                Thread.sleep(200);
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
            respond(exchange, 200, "{\"ok\":true}");
        });
        TelegramBotClient client = new TelegramBotClient(baseUrl(), 20);

        TelegramBotClientException exception = assertThrows(TelegramBotClientException.class,
                () -> client.sendMessage(TOKEN, TelegramBotParam.builder()
                        .chatId("-1001234567890")
                        .text("order paid")
                        .build()));

        assertFalse(exception.getMessage().contains(TOKEN));
        assertEquals("telegram_request_failed", exception.getMessage());
    }

    private void startServer(ExchangeHandler handler) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/bot" + TOKEN + "/sendMessage", handler::handle);
        server.start();
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    @FunctionalInterface
    private interface ExchangeHandler {
        void handle(HttpExchange exchange) throws IOException;
    }
}
