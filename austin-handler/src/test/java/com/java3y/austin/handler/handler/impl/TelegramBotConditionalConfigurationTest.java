package com.java3y.austin.handler.handler.impl;

import com.java3y.austin.handler.domain.telegram.TelegramBotClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class TelegramBotConditionalConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TelegramBotHandler.class, TelegramBotClient.class)
            .withBean(HealthyService.class, HealthyService::new);

    @Test
    void missingTelegramConfigurationDoesNotCreateIntegrationBeansOrBreakContext() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(TelegramBotHandler.class);
            assertThat(context).doesNotHaveBean(TelegramBotClient.class);
            assertThat(context).hasSingleBean(HealthyService.class);
        });
    }

    @Test
    void disabledTelegramIgnoresInvalidOptionalConfiguration() {
        contextRunner
                .withPropertyValues(
                        "austin.telegram.enabled=false",
                        "austin.telegram.token=invalid-value-that-must-not-be-read")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(TelegramBotHandler.class);
                    assertThat(context).doesNotHaveBean(TelegramBotClient.class);
                    assertThat(context).hasSingleBean(HealthyService.class);
                });
    }

    private static class HealthyService {
    }
}
