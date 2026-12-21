package com.binus.legacystore;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class LoggerTest {

    @Test
    void logger_isNotSubtypeOfBaseNotifier() {
        assertFalse(BaseNotifier.class.isAssignableFrom(Logger.class));
    }

    @Test
    void logger_logsFormattedMessagesAndDelegatesToNotifier() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            Logger logger = new Logger("[TEST]");
            logger.log("Order started");
            logger.warn("Low stock");
            boolean sent = logger.sendThroughChannel("CONSOLE", "Alert message");

            assertTrue(sent);
            String output = outContent.toString();
            assertTrue(output.contains("[TEST] Order started"));
            assertTrue(output.contains("[TEST][L2] Low stock"));
            assertTrue(output.contains("[TEST] Alert message"));
            assertTrue(output.contains("Sending via CONSOLE: Alert message"));
        } finally {
            System.setOut(originalOut);
        }
    }
}
