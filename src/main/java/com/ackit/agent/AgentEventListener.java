package com.ackit.agent;

public interface AgentEventListener {
    AgentEventListener NOOP = new AgentEventListener() {
    };

    default void onToolCallStarted(String name, String callId, String argumentsJson) {
    }

    default void onToolCallSucceeded(String name, String callId, Object result, long durationMs) {
    }

    default void onToolCallFailed(String name, String callId, String errorMessage, long durationMs) {
    }
}
