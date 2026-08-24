package com.java3y.austin.support.mq.eventbus;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.google.common.eventbus.Subscribe;
import com.java3y.austin.common.domain.RecallTaskInfo;
import com.java3y.austin.common.domain.TaskInfo;
import com.java3y.austin.common.dto.model.TelegramBotContentModel;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBusSendMqServiceImplTest {

    @Test
    void deliversTypedTelegramTaskSerializedBySendPipeline() {
        AtomicReference<List<TaskInfo>> received = new AtomicReference<>();
        EventBusListener listener = new EventBusListener() {
            @Override
            @Subscribe
            public void consume(List<TaskInfo> taskInfos) {
                received.set(taskInfos);
            }

            @Override
            @Subscribe
            public void recall(RecallTaskInfo recallTaskInfo) {
                // This test exercises the send topic only.
            }
        };

        EventBusSendMqServiceImpl service = new EventBusSendMqServiceImpl();
        ReflectionTestUtils.setField(service, "eventBusListener", listener);
        ReflectionTestUtils.setField(service, "sendTopic", "austin-send");
        ReflectionTestUtils.setField(service, "recallTopic", "austin-recall");

        TaskInfo taskInfo = TaskInfo.builder()
                .bizId("telegram-biz")
                .messageId("telegram-message")
                .messageTemplateId(5L)
                .businessId(2000000520260824L)
                .receiver(Collections.singleton("-1000000000000"))
                .idType(110)
                .sendChannel(125)
                .templateType(20)
                .msgType(10)
                .shieldType(10)
                .contentModel(TelegramBotContentModel.builder()
                        .content("Telegram isolation acceptance")
                        .parseMode("HTML")
                        .build())
                .sendAccount(4)
                .build();
        String message = JSON.toJSONString(
                Collections.singletonList(taskInfo), JSONWriter.Feature.WriteClassName);

        service.send("austin-send", message, "austin");

        assertNotNull(received.get());
        assertEquals(1, received.get().size());
        TaskInfo delivered = received.get().get(0);
        assertEquals(2000000520260824L, delivered.getBusinessId());
        assertEquals(Collections.singleton("-1000000000000"), delivered.getReceiver());
        assertTrue(delivered.getContentModel() instanceof TelegramBotContentModel);
        TelegramBotContentModel content = (TelegramBotContentModel) delivered.getContentModel();
        assertEquals("Telegram isolation acceptance", content.getContent());
        assertEquals("HTML", content.getParseMode());
    }
}
