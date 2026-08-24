package com.java3y.austin.web.aspect;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.java3y.austin.support.domain.ChannelAccount;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AustinAspectTest {

    @Test
    void redactsChannelAccountConfigurationFromRequestLog() throws NoSuchMethodException {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/account/save");
        AustinAspect aspect = new AustinAspect();
        ReflectionTestUtils.setField(aspect, "request", request);
        MethodSignature signature = mock(MethodSignature.class);
        when(signature.getDeclaringTypeName()).thenReturn("ChannelAccountController");
        when(signature.getMethod()).thenReturn(
                AustinAspectTest.class.getDeclaredMethod("redactsChannelAccountConfigurationFromRequestLog"));

        Logger logger = (Logger) LoggerFactory.getLogger(AustinAspect.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            aspect.printRequestLog(signature, new Object[]{ChannelAccount.builder()
                    .name("telegram-test")
                    .sendChannel(125)
                    .accountConfig("{\"token\":\"sensitive-bot-token\"}")
                    .creator("Java3y")
                    .build()});
        } finally {
            logger.detachAppender(appender);
        }

        String logged = appender.list.get(0).getFormattedMessage();
        assertFalse(logged.contains("sensitive-bot-token"));
        assertTrue(logged.contains("[REDACTED]"));
        assertTrue(logged.contains("telegram-test"));
    }
}
