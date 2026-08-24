package com.java3y.austin.handler.handler.impl;

import com.java3y.austin.common.domain.TaskInfo;
import com.java3y.austin.common.dto.model.FeiShuRobotContentModel;
import com.java3y.austin.common.enums.SendMessageType;
import com.java3y.austin.handler.domain.feishu.FeiShuRobotParam;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class FeiShuRobotHandlerTest {

    @Test
    void assembleParamBuildsInteractiveCardFromCardJson() throws Exception {
        String cardJson = "{"
                + "\"config\":{\"wide_screen_mode\":true},"
                + "\"header\":{\"title\":{\"tag\":\"plain_text\",\"content\":\"order paid\"},\"template\":\"green\"},"
                + "\"elements\":[{\"tag\":\"div\",\"text\":{\"tag\":\"lark_md\",\"content\":\"amount: 1.00\"}}]"
                + "}";
        FeiShuRobotContentModel contentModel = FeiShuRobotContentModel.builder()
                .sendType(SendMessageType.ACTION_CARD.getCode())
                .cardJson(cardJson)
                .build();
        TaskInfo taskInfo = TaskInfo.builder()
                .contentModel(contentModel)
                .build();

        FeiShuRobotParam param = assemble(taskInfo);

        assertEquals("interactive", param.getMsgType());
        assertNotNull(param.getCard());
        assertEquals("green", param.getCard().getJSONObject("header").getString("template"));
        assertEquals("order paid", param.getCard()
                .getJSONObject("header")
                .getJSONObject("title")
                .getString("content"));
    }

    @Test
    void applySignatureAddsTimestampAndOfficialHmacSignature() {
        FeiShuRobotParam param = FeiShuRobotParam.builder().msgType("text").build();

        FeiShuRobotHandler.applySignature(param, "test-secret", 1599360473L);

        assertEquals(1599360473L, param.getTimestamp());
        assertEquals("wSds2BzzFIIGf/WrhUO+NI1q/9j+FRJd3JNHKAq0NZY=", param.getSign());
    }

    @Test
    void applySignatureLeavesUnsignedRobotPayloadUntouched() {
        FeiShuRobotParam param = FeiShuRobotParam.builder().msgType("text").build();

        FeiShuRobotHandler.applySignature(param, "  ", 1599360473L);

        assertNull(param.getTimestamp());
        assertNull(param.getSign());
    }

    private static FeiShuRobotParam assemble(TaskInfo taskInfo) throws Exception {
        FeiShuRobotHandler handler = new FeiShuRobotHandler();
        Method method = FeiShuRobotHandler.class.getDeclaredMethod("assembleParam", TaskInfo.class);
        method.setAccessible(true);
        return (FeiShuRobotParam) method.invoke(handler, taskInfo);
    }
}
