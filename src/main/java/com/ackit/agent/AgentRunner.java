package com.ackit.agent;

import com.ackit.config.AppConfig;
import com.ackit.openai.ResponsesService;
import com.ackit.tool.ToolRegistry;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseFunctionToolCall;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AgentRunner {
    private static final Logger log = LoggerFactory.getLogger(AgentRunner.class);

    private final ResponsesService responsesService;
    private final ToolRegistry toolRegistry;
    private final AppConfig config;
    private final AgentEventListener eventListener;

    public AgentRunner(
            ResponsesService responsesService,
            ToolRegistry toolRegistry,
            AppConfig config,
            AgentEventListener eventListener) {
        this.responsesService = responsesService;
        this.toolRegistry = toolRegistry;
        this.config = config;
        this.eventListener = eventListener;
    }

    public AgentResult run(String userInput, ConversationState state) {
        state.addUserMessage(userInput);

        for (int turn = 1; turn <= config.maxTurns(); turn++) {
            Response response = responsesService.create(state.snapshot());
            boolean handledToolCall = false;

            for (var item : response.output()) {
                if (!item.isFunctionCall()) {
                    continue;
                }

                handledToolCall = true;
                ResponseFunctionToolCall functionCall = item.asFunctionCall();
                state.addFunctionCall(functionCall);
                long startedAt = System.nanoTime();
                log.debug("tool_call_start name={} callId={}", functionCall.name(), functionCall.callId());
                eventListener.onToolCallStarted(functionCall.name(), functionCall.callId(), functionCall.arguments());

                Object toolResult;
                try {
                    toolResult = toolRegistry.execute(functionCall);
                    long durationMs = elapsedMillis(startedAt);
                    log.debug(
                            "tool_call_success name={} callId={} durationMs={}",
                            functionCall.name(),
                            functionCall.callId(),
                            durationMs);
                    eventListener.onToolCallSucceeded(
                            functionCall.name(),
                            functionCall.callId(),
                            toolResult,
                            durationMs);
                } catch (RuntimeException error) {
                    long durationMs = elapsedMillis(startedAt);
                    log.debug(
                            "tool_call_failure name={} callId={} durationMs={} error={}",
                            functionCall.name(),
                            functionCall.callId(),
                            durationMs,
                            error.getMessage());
                    eventListener.onToolCallFailed(
                            functionCall.name(),
                            functionCall.callId(),
                            error.getMessage(),
                            durationMs);
                    toolResult = new ToolError(error.getMessage());
                }

                state.addFunctionOutput(functionCall.callId(), toolResult);
            }

            if (!handledToolCall) {
                String text = response.output().stream()
                        .flatMap(item -> item.message().stream())
                        .flatMap(message -> message.content().stream())
                        .flatMap(content -> content.outputText().stream())
                        .map(outputText -> outputText.text())
                        .collect(Collectors.joining("\n"))
                        .trim();
                return new AgentResult(text, turn);
            }
        }

        throw new IllegalStateException("Agent exceeded max turns: " + config.maxTurns());
    }

    private static long elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000L;
    }

    public record ToolError(String message) {
    }
}
