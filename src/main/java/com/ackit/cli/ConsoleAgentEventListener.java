package com.ackit.cli;

import com.ackit.agent.AgentEventListener;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.PrintStream;

public final class ConsoleAgentEventListener implements AgentEventListener {
    private static final String INDENT = "      ";
    private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules();

    private final PrintStream out;

    public ConsoleAgentEventListener(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onToolCallStarted(String name, String callId, String argumentsJson) {
        out.printf("Tool> %s%n", name);
        out.printf("%sargs: %s%n", INDENT, compactJson(argumentsJson));
    }

    @Override
    public void onToolCallSucceeded(String name, String callId, Object result, long durationMs) {
        out.printf("Tool< %s (%d ms)%n", name, durationMs);
        out.printf("%sresult: %s%n", INDENT, toJson(result));
    }

    @Override
    public void onToolCallFailed(String name, String callId, String errorMessage, long durationMs) {
        out.printf("Tool! %s failed (%d ms)%n", name, durationMs);
        out.printf("%serror: %s%n", INDENT, toJson(new ErrorPayload(errorMessage)));
    }

    private static String compactJson(String json) {
        if (json == null || json.isBlank()) {
            return "{}";
        }

        try {
            return JSON.writeValueAsString(JSON.readTree(json));
        } catch (Exception ignored) {
            return json.trim();
        }
    }

    private static String toJson(Object value) {
        try {
            return JSON.writeValueAsString(value);
        } catch (Exception ignored) {
            return String.valueOf(value);
        }
    }

    private record ErrorPayload(String message) {
    }
}
