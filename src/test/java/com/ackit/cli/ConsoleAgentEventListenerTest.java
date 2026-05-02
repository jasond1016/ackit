package com.ackit.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.ackit.tool.CurrentTimeTool;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ConsoleAgentEventListenerTest {
    @Test
    void rendersToolLifecycleAsReadableConsoleOutput() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleAgentEventListener listener = new ConsoleAgentEventListener(
                new PrintStream(output, true, StandardCharsets.UTF_8));

        listener.onToolCallStarted("get_current_time", "call_123", "{\n  \"timezone\": \"Asia/Shanghai\"\n}");
        listener.onToolCallSucceeded(
                "get_current_time",
                "call_123",
                new CurrentTimeTool.TimeResult("Asia/Shanghai", "2026-05-02T19:05:32+08:00"),
                12L);
        listener.onToolCallFailed("calculate", "call_456", "Division by zero.", 3L);

        assertEquals(
                """
                Tool> get_current_time
                      args: {"timezone":"Asia/Shanghai"}
                Tool< get_current_time (12 ms)
                      result: {"timezone":"Asia/Shanghai","isoDateTime":"2026-05-02T19:05:32+08:00"}
                Tool! calculate failed (3 ms)
                      error: {"message":"Division by zero."}
                """,
                output.toString(StandardCharsets.UTF_8));
    }
}
